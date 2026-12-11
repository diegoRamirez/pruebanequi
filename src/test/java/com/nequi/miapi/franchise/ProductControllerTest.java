package com.nequi.miapi.franchise;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private FranchiseRepository franchises;

	@Autowired
	private BranchRepository branches;

	@Autowired
	private ProductRepository products;

	@Test
	void createsProductUnderBranchAndReturns201() throws Exception {
		Long branchId = newBranch().getId();
		String name = "Producto " + UUID.randomUUID();

		this.mockMvc.perform(post("/api/branches/{branchId}/products", branchId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"" + name + "\",\"stock\":10}"))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location",
						matchesPattern("/api/branches/" + branchId + "/products/\\d+")))
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.name").value(name))
				.andExpect(jsonPath("$.stock").value(10))
				.andExpect(jsonPath("$.branchId").value(branchId));
	}

	@Test
	void rejectsBlankName() throws Exception {
		Long branchId = newBranch().getId();

		this.mockMvc.perform(post("/api/branches/{branchId}/products", branchId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"  \",\"stock\":10}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void rejectsNegativeStock() throws Exception {
		Long branchId = newBranch().getId();

		this.mockMvc.perform(post("/api/branches/{branchId}/products", branchId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Producto\",\"stock\":-1}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void returns404WhenBranchDoesNotExist() throws Exception {
		this.mockMvc.perform(post("/api/branches/{branchId}/products", 9_999_999L)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Producto\",\"stock\":10}"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("BRANCH_NOT_FOUND"));
	}

	@Test
	void deletesProductAndReturns204() throws Exception {
		Branch branch = newBranch();
		Product product = this.products.save(new Product("Producto", 5, branch));

		this.mockMvc.perform(delete("/api/products/{productId}", product.getId()))
				.andExpect(status().isNoContent());

		assertFalse(this.products.findById(product.getId()).isPresent());
	}

	@Test
	void returns404WhenDeletingMissingProduct() throws Exception {
		this.mockMvc.perform(delete("/api/products/{productId}", 9_999_999L))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"));
	}

	@Test
	void updatesStockAndReturns200() throws Exception {
		Branch branch = newBranch();
		Product product = this.products.save(new Product("Producto", 5, branch));

		this.mockMvc.perform(patch("/api/products/{productId}/stock", product.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"stock\":42}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(product.getId()))
				.andExpect(jsonPath("$.stock").value(42))
				.andExpect(jsonPath("$.branchId").value(branch.getId()));

		assertEquals(42, this.products.findById(product.getId()).orElseThrow().getStock());
	}

	@Test
	void rejectsNegativeStockOnUpdate() throws Exception {
		Branch branch = newBranch();
		Product product = this.products.save(new Product("Producto", 5, branch));

		this.mockMvc.perform(patch("/api/products/{productId}/stock", product.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"stock\":-1}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void returns404WhenUpdatingMissingProduct() throws Exception {
		this.mockMvc.perform(patch("/api/products/{productId}/stock", 9_999_999L)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"stock\":1}"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"));
	}

	@Test
	void returnsTopStockProductPerBranch() throws Exception {
		Franchise franchise = this.franchises.save(new Franchise("Franchise " + UUID.randomUUID()));
		Branch branchA = this.branches.save(new Branch("A " + UUID.randomUUID(), franchise));
		Branch branchB = this.branches.save(new Branch("B " + UUID.randomUUID(), franchise));
		this.products.save(new Product("A-low", 5, branchA));
		this.products.save(new Product("A-high", 10, branchA));
		this.products.save(new Product("B-only", 7, branchB));

		this.mockMvc.perform(get("/api/franchises/{franchiseId}/top-stock-products", franchise.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].branchId").value(branchA.getId()))
				.andExpect(jsonPath("$[0].productName").value("A-high"))
				.andExpect(jsonPath("$[0].stock").value(10))
				.andExpect(jsonPath("$[1].branchId").value(branchB.getId()))
				.andExpect(jsonPath("$[1].productName").value("B-only"))
				.andExpect(jsonPath("$[1].stock").value(7));
	}

	@Test
	void returnsEmptyTopStockWhenBranchesHaveNoProducts() throws Exception {
		Franchise franchise = this.franchises.save(new Franchise("Franchise " + UUID.randomUUID()));
		this.branches.save(new Branch("Empty " + UUID.randomUUID(), franchise));

		this.mockMvc.perform(get("/api/franchises/{franchiseId}/top-stock-products", franchise.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void returns404WhenTopStockFranchiseDoesNotExist() throws Exception {
		this.mockMvc.perform(get("/api/franchises/{franchiseId}/top-stock-products", 9_999_999L))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("FRANCHISE_NOT_FOUND"));
	}

	@Test
	void renamesProductAndReturns200() throws Exception {
		Branch branch = newBranch();
		Product product = this.products.save(new Product("Producto", 5, branch));
		String newName = "Renombrado " + UUID.randomUUID();

		this.mockMvc.perform(patch("/api/products/{productId}", product.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"" + newName + "\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(product.getId()))
				.andExpect(jsonPath("$.name").value(newName))
				.andExpect(jsonPath("$.stock").value(5))
				.andExpect(jsonPath("$.branchId").value(branch.getId()));

		assertEquals(newName, this.products.findById(product.getId()).orElseThrow().getName());
	}

	@Test
	void rejectsRenameProductToBlankName() throws Exception {
		Branch branch = newBranch();
		Product product = this.products.save(new Product("Producto", 5, branch));

		this.mockMvc.perform(patch("/api/products/{productId}", product.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"  \"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void returns404WhenRenamingMissingProduct() throws Exception {
		this.mockMvc.perform(patch("/api/products/{productId}", 9_999_999L)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"X\"}"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"));
	}

	private Branch newBranch() {
		Franchise franchise = this.franchises.save(new Franchise("Franchise " + UUID.randomUUID()));
		return this.branches.save(new Branch("Branch " + UUID.randomUUID(), franchise));
	}

}

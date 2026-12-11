package com.nequi.miapi.franchise;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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

	private Branch newBranch() {
		Franchise franchise = this.franchises.save(new Franchise("Franchise " + UUID.randomUUID()));
		return this.branches.save(new Branch("Branch " + UUID.randomUUID(), franchise));
	}

}

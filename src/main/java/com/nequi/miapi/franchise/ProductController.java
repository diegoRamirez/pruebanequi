package com.nequi.miapi.franchise;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController {

	private final ProductService products;

	public ProductController(ProductService products) {
		this.products = products;
	}

	@PostMapping("/api/branches/{branchId}/products")
	public ResponseEntity<ProductResponse> create(@PathVariable Long branchId,
			@Valid @RequestBody CreateProductRequest request) {
		ProductResponse created = this.products.create(branchId, request);
		URI location = URI.create("/api/branches/" + branchId + "/products/" + created.id());
		return ResponseEntity.created(location).body(created);
	}

	@GetMapping("/api/franchises/{franchiseId}/top-stock-products")
	public List<BranchTopProductResponse> topStockProducts(@PathVariable Long franchiseId) {
		return this.products.topStockProducts(franchiseId);
	}

	@PatchMapping("/api/products/{productId}")
	public ProductResponse rename(@PathVariable Long productId,
			@Valid @RequestBody UpdateProductNameRequest request) {
		return this.products.rename(productId, request);
	}

	@PatchMapping("/api/products/{productId}/stock")
	public ProductResponse updateStock(@PathVariable Long productId,
			@Valid @RequestBody UpdateStockRequest request) {
		return this.products.updateStock(productId, request);
	}

	@DeleteMapping("/api/products/{productId}")
	public ResponseEntity<Void> delete(@PathVariable Long productId) {
		this.products.delete(productId);
		return ResponseEntity.noContent().build();
	}

}

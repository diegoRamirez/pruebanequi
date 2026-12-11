package com.nequi.miapi.franchise;

import java.net.URI;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/branches/{branchId}/products")
public class ProductController {

	private final ProductService products;

	public ProductController(ProductService products) {
		this.products = products;
	}

	@PostMapping
	public ResponseEntity<ProductResponse> create(@PathVariable Long branchId,
			@Valid @RequestBody CreateProductRequest request) {
		ProductResponse created = this.products.create(branchId, request);
		URI location = URI.create("/api/branches/" + branchId + "/products/" + created.id());
		return ResponseEntity.created(location).body(created);
	}

}

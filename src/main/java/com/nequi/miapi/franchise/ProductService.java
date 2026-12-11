package com.nequi.miapi.franchise;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

	private final ProductRepository products;

	private final BranchRepository branches;

	public ProductService(ProductRepository products, BranchRepository branches) {
		this.products = products;
		this.branches = branches;
	}

	@Transactional
	public ProductResponse create(Long branchId, CreateProductRequest request) {
		Branch branch = this.branches.findById(branchId)
				.orElseThrow(() -> new BranchNotFoundException(branchId));
		String name = request.name().trim();
		Product saved = this.products.save(new Product(name, request.stock(), branch));
		return new ProductResponse(saved.getId(), saved.getName(), saved.getStock(), branch.getId());
	}

	@Transactional
	public ProductResponse updateStock(Long productId, UpdateStockRequest request) {
		Product product = this.products.findById(productId)
				.orElseThrow(() -> new ProductNotFoundException(productId));
		product.setStock(request.stock());
		return new ProductResponse(product.getId(), product.getName(), product.getStock(),
				product.getBranch().getId());
	}

	@Transactional
	public void delete(Long productId) {
		Product product = this.products.findById(productId)
				.orElseThrow(() -> new ProductNotFoundException(productId));
		this.products.delete(product);
	}

}

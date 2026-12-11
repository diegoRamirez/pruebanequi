package com.nequi.miapi.franchise;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

	private final ProductRepository products;

	private final BranchRepository branches;

	private final FranchiseRepository franchises;

	public ProductService(ProductRepository products, BranchRepository branches, FranchiseRepository franchises) {
		this.products = products;
		this.branches = branches;
		this.franchises = franchises;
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
	public ProductResponse rename(Long productId, UpdateProductNameRequest request) {
		Product product = this.products.findById(productId)
				.orElseThrow(() -> new ProductNotFoundException(productId));
		product.setName(request.name().trim());
		return new ProductResponse(product.getId(), product.getName(), product.getStock(),
				product.getBranch().getId());
	}

	@Transactional
	public ProductResponse updateStock(Long productId, UpdateStockRequest request) {
		Product product = this.products.findById(productId)
				.orElseThrow(() -> new ProductNotFoundException(productId));
		product.setStock(request.stock());
		return new ProductResponse(product.getId(), product.getName(), product.getStock(),
				product.getBranch().getId());
	}

	@Transactional(readOnly = true)
	public List<BranchTopProductResponse> topStockProducts(Long franchiseId) {
		if (!this.franchises.existsById(franchiseId)) {
			throw new FranchiseNotFoundException(franchiseId);
		}
		List<Product> products = this.products
				.findByBranch_Franchise_IdOrderByBranch_IdAscStockDescIdAsc(franchiseId);
		Map<Long, Product> topByBranch = new LinkedHashMap<>();
		for (Product product : products) {
			topByBranch.putIfAbsent(product.getBranch().getId(), product);
		}
		return topByBranch.values().stream()
				.map(product -> new BranchTopProductResponse(product.getBranch().getId(),
						product.getBranch().getName(), product.getId(), product.getName(), product.getStock()))
				.toList();
	}

	@Transactional
	public void delete(Long productId) {
		Product product = this.products.findById(productId)
				.orElseThrow(() -> new ProductNotFoundException(productId));
		this.products.delete(product);
	}

}

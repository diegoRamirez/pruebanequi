package com.nequi.miapi.franchise;

public record BranchTopProductResponse(Long branchId, String branchName, Long productId, String productName,
		Integer stock) {
}

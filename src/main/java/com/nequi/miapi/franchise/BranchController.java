package com.nequi.miapi.franchise;

import java.net.URI;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BranchController {

	private final BranchService branches;

	public BranchController(BranchService branches) {
		this.branches = branches;
	}

	@PostMapping("/api/franchises/{franchiseId}/branches")
	public ResponseEntity<BranchResponse> create(@PathVariable Long franchiseId,
			@Valid @RequestBody CreateBranchRequest request) {
		BranchResponse created = this.branches.create(franchiseId, request);
		URI location = URI.create("/api/franchises/" + franchiseId + "/branches/" + created.id());
		return ResponseEntity.created(location).body(created);
	}

	@PatchMapping("/api/branches/{branchId}")
	public BranchResponse rename(@PathVariable Long branchId,
			@Valid @RequestBody UpdateBranchNameRequest request) {
		return this.branches.rename(branchId, request);
	}

}

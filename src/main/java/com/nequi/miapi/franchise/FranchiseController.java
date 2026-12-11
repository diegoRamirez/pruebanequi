package com.nequi.miapi.franchise;

import java.net.URI;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/franchises")
public class FranchiseController {

	private final FranchiseService franchises;

	public FranchiseController(FranchiseService franchises) {
		this.franchises = franchises;
	}

	@PostMapping
	public ResponseEntity<FranchiseResponse> create(@Valid @RequestBody CreateFranchiseRequest request) {
		FranchiseResponse created = this.franchises.create(request);
		return ResponseEntity.created(URI.create("/api/franchises/" + created.id())).body(created);
	}

	@PatchMapping("/{franchiseId}")
	public FranchiseResponse rename(@PathVariable Long franchiseId,
			@Valid @RequestBody UpdateFranchiseNameRequest request) {
		return this.franchises.rename(franchiseId, request);
	}

}

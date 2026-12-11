package com.nequi.miapi.franchise;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FranchiseService {

	private final FranchiseRepository franchises;

	public FranchiseService(FranchiseRepository franchises) {
		this.franchises = franchises;
	}

	@Transactional
	public FranchiseResponse create(CreateFranchiseRequest request) {
		String name = request.name().trim();
		if (this.franchises.existsByNameIgnoreCase(name)) {
			throw new DuplicateFranchiseNameException(name);
		}
		Franchise saved = this.franchises.save(new Franchise(name));
		return new FranchiseResponse(saved.getId(), saved.getName());
	}

	@Transactional
	public FranchiseResponse rename(Long franchiseId, UpdateFranchiseNameRequest request) {
		Franchise franchise = this.franchises.findById(franchiseId)
				.orElseThrow(() -> new FranchiseNotFoundException(franchiseId));
		String name = request.name().trim();
		if (this.franchises.existsByNameIgnoreCaseAndIdNot(name, franchiseId)) {
			throw new DuplicateFranchiseNameException(name);
		}
		franchise.setName(name);
		return new FranchiseResponse(franchise.getId(), franchise.getName());
	}

}

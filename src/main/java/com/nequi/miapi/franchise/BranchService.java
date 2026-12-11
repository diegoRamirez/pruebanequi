package com.nequi.miapi.franchise;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BranchService {

	private final BranchRepository branches;

	private final FranchiseRepository franchises;

	public BranchService(BranchRepository branches, FranchiseRepository franchises) {
		this.branches = branches;
		this.franchises = franchises;
	}

	@Transactional
	public BranchResponse create(Long franchiseId, CreateBranchRequest request) {
		Franchise franchise = this.franchises.findById(franchiseId)
				.orElseThrow(() -> new FranchiseNotFoundException(franchiseId));
		String name = request.name().trim();
		Branch saved = this.branches.save(new Branch(name, franchise));
		return new BranchResponse(saved.getId(), saved.getName(), franchise.getId());
	}

	@Transactional
	public BranchResponse rename(Long branchId, UpdateBranchNameRequest request) {
		Branch branch = this.branches.findById(branchId)
				.orElseThrow(() -> new BranchNotFoundException(branchId));
		branch.setName(request.name().trim());
		return new BranchResponse(branch.getId(), branch.getName(), branch.getFranchise().getId());
	}

}

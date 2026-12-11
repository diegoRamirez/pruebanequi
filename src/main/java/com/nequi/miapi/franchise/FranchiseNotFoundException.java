package com.nequi.miapi.franchise;

public class FranchiseNotFoundException extends RuntimeException {

	public FranchiseNotFoundException(Long id) {
		super("Franchise with id " + id + " was not found");
	}

}

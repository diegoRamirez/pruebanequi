package com.nequi.miapi.franchise;

public class BranchNotFoundException extends RuntimeException {

	public BranchNotFoundException(Long id) {
		super("Branch with id " + id + " was not found");
	}

}

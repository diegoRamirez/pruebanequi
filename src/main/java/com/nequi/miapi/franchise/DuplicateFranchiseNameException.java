package com.nequi.miapi.franchise;

public class DuplicateFranchiseNameException extends RuntimeException {

	public DuplicateFranchiseNameException(String name) {
		super("A franchise named '" + name + "' already exists");
	}

}

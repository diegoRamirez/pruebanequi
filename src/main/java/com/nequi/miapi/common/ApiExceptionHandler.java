package com.nequi.miapi.common;

import com.nequi.miapi.franchise.BranchNotFoundException;
import com.nequi.miapi.franchise.DuplicateFranchiseNameException;
import com.nequi.miapi.franchise.FranchiseNotFoundException;
import com.nequi.miapi.franchise.ProductNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(DuplicateFranchiseNameException.class)
	ProblemDetail duplicateFranchiseName(DuplicateFranchiseNameException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problem.setTitle("Franchise already exists");
		problem.setProperty("code", "FRANCHISE_DUPLICATE_NAME");
		return problem;
	}

	@ExceptionHandler(FranchiseNotFoundException.class)
	ProblemDetail franchiseNotFound(FranchiseNotFoundException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problem.setTitle("Franchise not found");
		problem.setProperty("code", "FRANCHISE_NOT_FOUND");
		return problem;
	}

	@ExceptionHandler(BranchNotFoundException.class)
	ProblemDetail branchNotFound(BranchNotFoundException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problem.setTitle("Branch not found");
		problem.setProperty("code", "BRANCH_NOT_FOUND");
		return problem;
	}

	@ExceptionHandler(ProductNotFoundException.class)
	ProblemDetail productNotFound(ProductNotFoundException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problem.setTitle("Product not found");
		problem.setProperty("code", "PRODUCT_NOT_FOUND");
		return problem;
	}

}

package com.portfolio.ecommerce.shared.exception;

public class NotFoundException extends RuntimeException {

	public NotFoundException(String resource, String id) {
		super(resource + " não encontrado: " + id);
	}

}

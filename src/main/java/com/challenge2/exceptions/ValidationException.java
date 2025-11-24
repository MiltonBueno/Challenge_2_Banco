package com.challenge2.exceptions;

public class ValidationException extends DomainException {
	private static final long serialVersionUID = 1L;

	public ValidationException(String message) {
        super(message);
    }
}

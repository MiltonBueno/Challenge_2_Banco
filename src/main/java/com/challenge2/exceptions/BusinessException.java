package com.challenge2.exceptions;

public class BusinessException extends DomainException {
	private static final long serialVersionUID = 1L;

	public BusinessException(String message) {
        super(message);
    }
}

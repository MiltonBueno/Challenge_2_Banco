package com.challenge2.exceptions;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class ResourceExceptionHandler {

	@ExceptionHandler(DomainNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleDomainNotFound(DomainNotFoundException e, HttpServletRequest request) {
		String error = "Resource not found";
		HttpStatus status = HttpStatus.NOT_FOUND;
		ErrorResponse err = new ErrorResponse(
			LocalDateTime.now(),
			status.value(),
			error,
			e.getMessage(),
			request.getRequestURI()
		);
		return ResponseEntity.status(status).body(err);
	}
	
	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException e, HttpServletRequest request) {
		String error = "Business rule violation";
		HttpStatus status = HttpStatus.BAD_REQUEST;
		ErrorResponse err = new ErrorResponse(
			LocalDateTime.now(),
			status.value(),
			error,
			e.getMessage(),
			request.getRequestURI()
		);
		return ResponseEntity.status(status).body(err);
	}
	
	@ExceptionHandler(InsufficientBalanceException.class)
	public ResponseEntity<ErrorResponse> handleInsufficientBalance(InsufficientBalanceException e, HttpServletRequest request) {
		String error = "Insufficient balance";
		HttpStatus status = HttpStatus.UNPROCESSABLE_ENTITY;
		ErrorResponse err = new ErrorResponse(
			LocalDateTime.now(),
			status.value(),
			error,
			e.getMessage(),
			request.getRequestURI()
		);
		return ResponseEntity.status(status).body(err);
	}
	
	@ExceptionHandler(ValidationException.class)
	public ResponseEntity<ErrorResponse> handleValidationException(ValidationException e, HttpServletRequest request) {
		String error = "Validation error";
		HttpStatus status = HttpStatus.BAD_REQUEST;
		ErrorResponse err = new ErrorResponse(
			LocalDateTime.now(),
			status.value(),
			error,
			e.getMessage(),
			request.getRequestURI()
		);
		return ResponseEntity.status(status).body(err);
	}
	
	@ExceptionHandler(InvalidInputException.class)
	public ResponseEntity<ErrorResponse> handleInvalidInput(InvalidInputException e, HttpServletRequest request) {
		String error = "Invalid input";
		HttpStatus status = HttpStatus.BAD_REQUEST;
		ErrorResponse err = new ErrorResponse(
			LocalDateTime.now(),
			status.value(),
			error,
			e.getMessage(),
			request.getRequestURI()
		);
		return ResponseEntity.status(status).body(err);
	}
	
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException e, HttpServletRequest request) {
		String error = "Invalid argument";
		HttpStatus status = HttpStatus.BAD_REQUEST;
		ErrorResponse err = new ErrorResponse(
			LocalDateTime.now(),
			status.value(),
			error,
			e.getMessage(),
			request.getRequestURI()
		);
		return ResponseEntity.status(status).body(err);
	}
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleGenericException(Exception e, HttpServletRequest request) {
		String error = "Internal server error";
		HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
		ErrorResponse err = new ErrorResponse(
			LocalDateTime.now(),
			status.value(),
			error,
			e.getMessage(),
			request.getRequestURI()
		);
		return ResponseEntity.status(status).body(err);
	}
	
}

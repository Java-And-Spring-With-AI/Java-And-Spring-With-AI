package org.example.supportassistantspringai.controller.advice;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.example.supportassistantspringai.proxy.exceptions.InvalidModelResponseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleInvalidRequest(MethodArgumentNotValidException e) {
		final String errors = e.getBindingResult().getFieldErrors().stream()
				.map(DefaultMessageSourceResolvable::getDefaultMessage)
				.sorted()
				.collect(Collectors.joining(" "));
		return badRequest(errors);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<Map<String, String>> handleInvalidRequest(ConstraintViolationException e) {
		final String errors = e.getConstraintViolations().stream()
				.map(ConstraintViolation::getMessage)
				.sorted()
				.collect(Collectors.joining(" "));
		return badRequest(errors);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, String>> handleUnreadableRequest(HttpMessageNotReadableException e) {
		return badRequest("The request body is missing or is not valid JSON.");
	}

	@ExceptionHandler(InvalidModelResponseException.class)
	public ResponseEntity<Map<String, String>> handleInvalidModelResponse(InvalidModelResponseException e) {
		log.warn("Unusable model response: {}", e.getMessage());
		return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
				.body(Map.of("error", "The AI model returned a response that could not be used."));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, String>> handleGeneralException(Exception e) {
		if (e instanceof ErrorResponse errorResponse) {
			return ResponseEntity.status(errorResponse.getStatusCode())
					.body(Map.of("error", "The request could not be processed."));
		}
		log.error("Unexpected application failure", e);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(Map.of("error", "An unexpected application failure occurred."));
	}

	private static ResponseEntity<Map<String, String>> badRequest(String message) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", message));
	}
}

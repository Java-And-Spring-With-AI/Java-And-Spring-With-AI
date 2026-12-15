package org.example.supportassistantspringai.proxy.exceptions;


public class FactCheckingEvaluationException extends RuntimeException {

	public FactCheckingEvaluationException(String message) {
		super(message);
	}

	public FactCheckingEvaluationException(String message, Throwable cause) {
		super(message, cause);
	}
}

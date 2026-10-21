package org.example.supportassistantspringai.proxy;

/**
 * The model answered, but its answer cannot be used as a {@code SupportAnalysis}: it was not valid JSON, did not
 * match the schema after the allowed correction attempts, or violated the record's constraints.
 */
public class InvalidModelResponseException extends RuntimeException {

	public InvalidModelResponseException(String message) {
		super(message);
	}

	public InvalidModelResponseException(String message, Throwable cause) {
		super(message, cause);
	}
}

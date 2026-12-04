package org.example.supportassistantspringai.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnalyzeSupportRequest(
		@NotBlank(message = "The customer message must not be empty.")
		@Size(max = 10_000, message =
				"""
				The customer message must not exceed {max} characters.
				""")


		String message) {
}

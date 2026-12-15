package org.example.supportassistantspringai.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SupportAnalysis(
		@NotBlank @Size(max = 1_000) String summary,
		@NotNull SupportCategory category,
		@NotNull Urgency urgency,
		@NotBlank @Size(max = 2_000) String suggestedResponse) {
}

package org.example.supportassistantspringai.service;

import io.modelcontextprotocol.spec.McpSchema;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.example.supportassistantspringai.domain.AnalyzeSupportRequest;
import org.example.supportassistantspringai.domain.SupportAnalysis;
import org.example.supportassistantspringai.proxy.SupportRequestProxy;
import org.springframework.ai.document.Document;
import org.springframework.ai.mcp.annotation.McpArg;
import org.springframework.ai.mcp.annotation.McpPrompt;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class SupportRequestService {

	private final SupportRequestProxy proxy;
	private final Validator validator;
	private final KnowledgeBaseService knowledgeBaseService;

	public SupportRequestService(SupportRequestProxy proxy, Validator validator,
			KnowledgeBaseService knowledgeBaseService) {
		this.proxy = proxy;
		this.validator = validator;
		this.knowledgeBaseService = knowledgeBaseService;
	}

	public SupportAnalysis analyzeRequest(AnalyzeSupportRequest request) {
		final var violations = this.validator.validate(request);
		if (!violations.isEmpty()) {
			throw new ConstraintViolationException(violations);
		}
		final List<Document> knowledge = this.knowledgeBaseService.search(request.message());
		return this.proxy.analyzeRequest(request.message(), knowledge);
	}

	@McpPrompt(name = "draftRefundReply",
			description = "Prepares instructions for replying to a customer's refund question.")
	public McpSchema.GetPromptResult draftRefundReply(
			@McpArg(name = "customerMessage", required = true,
					description = "The customer's refund question.") String customerMessage){


		final List<Document> knowledge = this.knowledgeBaseService.search(customerMessage);
		final SupportAnalysis analysis = this.proxy.analyzeRequest(customerMessage, knowledge);

		final McpSchema.PromptMessage message = new McpSchema.PromptMessage(McpSchema.Role.ASSISTANT,
				McpSchema.TextContent.builder(analysis.suggestedResponse()).build());

		return McpSchema.GetPromptResult.builder(List.of(message)).build();
	}
}

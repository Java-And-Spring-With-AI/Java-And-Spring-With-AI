package org.example.supportassistantspringai.service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.example.supportassistantspringai.domain.AnalyzeSupportRequest;
import org.example.supportassistantspringai.domain.SupportAnalysis;
import org.example.supportassistantspringai.proxy.SupportRequestProxy;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class SupportRequestService {

	private final SupportRequestProxy proxy;
	private final Validator validator;

	public SupportRequestService(SupportRequestProxy proxy, Validator validator) {
		this.proxy = proxy;
		this.validator = validator;
	}

	public SupportAnalysis analyzeRequest(AnalyzeSupportRequest request) {
		final Set<ConstraintViolation<AnalyzeSupportRequest>> violations = this.validator.validate(request);
		if (!violations.isEmpty()) {
			throw new ConstraintViolationException(violations);
		}
		return this.proxy.analyzeRequest(request.message());
	}
}

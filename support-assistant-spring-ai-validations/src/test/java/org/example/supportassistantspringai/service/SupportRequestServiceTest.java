package org.example.supportassistantspringai.service;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import org.example.supportassistantspringai.domain.AnalyzeSupportRequest;
import org.example.supportassistantspringai.domain.SupportAnalysis;
import org.example.supportassistantspringai.domain.SupportCategory;
import org.example.supportassistantspringai.domain.Urgency;
import org.example.supportassistantspringai.proxy.SupportRequestProxy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class SupportRequestServiceTest {

	private SupportRequestProxy proxy;
	private SupportRequestService service;

	@BeforeEach
	void setUp() {
		this.proxy = mock(SupportRequestProxy.class);
		this.service = new SupportRequestService(this.proxy,
				Validation.buildDefaultValidatorFactory().getValidator());
	}

	@Test
	void testAnalyzeRequestDelegatesToProxy() {
		final String message = "My account is locked";
		final SupportAnalysis expectedAnalysis = new SupportAnalysis("Account locked", SupportCategory.ACCOUNT,
				Urgency.HIGH, "We will help you unlock it.");
		when(this.proxy.analyzeRequest(message)).thenReturn(expectedAnalysis);

		final SupportAnalysis result = this.service.analyzeRequest(new AnalyzeSupportRequest(message));

		assertEquals(expectedAnalysis, result);
		verify(this.proxy).analyzeRequest(message);
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = {"", "   ", "\t\n"})
	void testBlankMessageIsRejectedBeforeTheProxy(String message) {
		final ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
				() -> this.service.analyzeRequest(new AnalyzeSupportRequest(message)));

		assertEquals("The customer message must not be empty.",
				e.getConstraintViolations().iterator().next().getMessage());
		verifyNoInteractions(this.proxy);
	}

	@Test
	void testOversizedMessageIsRejectedBeforeTheProxy() {
		final AnalyzeSupportRequest request = new AnalyzeSupportRequest("x".repeat(10_001));

		final ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
				() -> this.service.analyzeRequest(request));

		assertEquals("The customer message must not exceed 10000 characters.",
				e.getConstraintViolations().iterator().next().getMessage());
		verifyNoInteractions(this.proxy);
	}

	@Test
	void testMessageAtMaximumLengthIsAccepted() {
		final String message = "x".repeat(10_000);

		this.service.analyzeRequest(new AnalyzeSupportRequest(message));

		verify(this.proxy).analyzeRequest(message);
	}
}

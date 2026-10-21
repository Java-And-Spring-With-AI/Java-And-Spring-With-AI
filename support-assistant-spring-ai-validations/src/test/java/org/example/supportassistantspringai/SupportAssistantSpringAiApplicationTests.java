package org.example.supportassistantspringai;

import org.junit.jupiter.api.Test;
import org.springframework.ai.retry.RetryUtils;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.retry.RetryTemplate;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class SupportAssistantSpringAiApplicationTests {

	@Autowired
	private RetryTemplate retryTemplate;

	@Test
	void contextLoads() {
	}

	@Test
	void transportRetriesDoNotMultiplyModelCalls() {
		// The Ollama chat model wraps each HTTP call in this template; it must try exactly once.
		final AtomicInteger attempts = new AtomicInteger();

		assertThrows(TransientAiException.class, () -> RetryUtils.execute(this.retryTemplate, () -> {
			attempts.incrementAndGet();
			throw new TransientAiException("Ollama is unavailable");
		}));

		assertEquals(1, attempts.get());
	}
}

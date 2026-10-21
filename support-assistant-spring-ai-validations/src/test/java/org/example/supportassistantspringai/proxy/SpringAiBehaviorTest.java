package org.example.supportassistantspringai.proxy;

import org.example.supportassistantspringai.domain.SupportAnalysis;
import org.example.supportassistantspringai.domain.Urgency;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import tools.jackson.core.JacksonException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pins down Spring AI 2.0.1 behavior that SupportRequestProxy is designed around. If an upgrade changes any of
 * these facts, this test fails and the proxy's configuration should be revisited.
 */
class SpringAiBehaviorTest {

	@Test
	void validateSchemaShortcutAllowsFourModelCallsAndThenThrowsJacksonException() {
		final ScriptedChatModel model = new ScriptedChatModel("not JSON at all");

		assertThrows(JacksonException.class, () -> ChatClient.create(model).prompt().user("My account is locked")
				.call().entity(SupportAnalysis.class, spec -> spec.validateSchema()));

		// The shortcut uses the advisor's default of 3 repeat attempts, which exceeds our budget of 3 calls.
		assertEquals(4, model.callCount());
	}

	@Test
	void defaultConverterSilentlyCoercesSchemaInvalidValues() {
		final SupportAnalysis analysis = new BeanOutputConverter<>(SupportAnalysis.class).convert("""
				{"summary":42,"category":"ACCOUNT","urgency":1,"suggestedResponse":"Hi"}""");

		// Both values violate the schema, yet conversion succeeds; hence the proxy's strict mapper.
		assertEquals("42", analysis.summary());
		assertEquals(Urgency.MEDIUM, analysis.urgency());
	}
}

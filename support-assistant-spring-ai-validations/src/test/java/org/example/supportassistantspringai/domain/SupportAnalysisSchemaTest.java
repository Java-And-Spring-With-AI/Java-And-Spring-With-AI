package org.example.supportassistantspringai.domain;

import org.junit.jupiter.api.Test;
import org.springframework.ai.converter.BeanOutputConverter;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Documents the JSON schema Spring AI generates for SupportAnalysis: it is shown to the model and used by the
 * schema validation advisor.
 */
class SupportAnalysisSchemaTest {

	private final JsonNode schema = JsonMapper.builder().build()
			.readTree(new BeanOutputConverter<>(SupportAnalysis.class).getJsonSchema());

	@Test
	void schemaDescribesObjectWithRequiredFieldsTypesAndEnums() {
		assertEquals("object", this.schema.get("type").asString());
		assertFalse(this.schema.get("additionalProperties").asBoolean());
		assertEquals(List.of("category", "suggestedResponse", "summary", "urgency"),
				this.schema.get("required").valueStream().map(JsonNode::asString).sorted().toList());

		final JsonNode properties = this.schema.get("properties");
		assertEquals("string", properties.get("summary").get("type").asString());
		assertEquals("string", properties.get("suggestedResponse").get("type").asString());
		assertEquals(List.of("BILLING", "TECHNICAL", "ACCOUNT", "SUBSCRIPTION", "OTHER"),
				properties.get("category").get("enum").valueStream().map(JsonNode::asString).toList());
		assertEquals(List.of("LOW", "MEDIUM", "HIGH"),
				properties.get("urgency").get("enum").valueStream().map(JsonNode::asString).toList());
	}

	@Test
	void jakartaTextConstraintsAreNotPartOfTheSchema() {
		// @NotBlank and @Size are enforced by Bean Validation after conversion, not by schema validation.
		final JsonNode summary = this.schema.get("properties").get("summary");
		assertFalse(summary.has("minLength"));
		assertFalse(summary.has("maxLength"));
		assertFalse(this.schema.get("properties").get("suggestedResponse").has("maxLength"));
	}
}

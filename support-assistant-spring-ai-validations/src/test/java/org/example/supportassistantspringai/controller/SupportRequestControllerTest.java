package org.example.supportassistantspringai.controller;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import org.example.supportassistantspringai.domain.AnalyzeSupportRequest;
import org.example.supportassistantspringai.domain.SupportAnalysis;
import org.example.supportassistantspringai.domain.SupportCategory;
import org.example.supportassistantspringai.domain.Urgency;
import org.example.supportassistantspringai.proxy.exceptions.InvalidModelResponseException;
import org.example.supportassistantspringai.service.SupportRequestService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SupportRequestController.class)
class SupportRequestControllerTest {

    private static final String URL = "/api/support/requests/analyze";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SupportRequestService service;

    @Autowired
    private ObjectMapper objectMapper;

    private ResultActions postJson(String body) throws Exception {
        return this.mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void testAnalyze() throws Exception {
        final AnalyzeSupportRequest request = new AnalyzeSupportRequest("My account is locked");
        final SupportAnalysis expectedAnalysis = new SupportAnalysis("Account locked", SupportCategory.ACCOUNT,
                Urgency.HIGH, "We will help you unlock it.");

        when(this.service.analyzeRequest(request)).thenReturn(expectedAnalysis);

        postJson(this.objectMapper.writeValueAsString(request))
                .andExpect(status().isOk()).andExpect(jsonPath("$.summary").value("Account locked"))
                .andExpect(jsonPath("$.category").value("ACCOUNT")).andExpect(jsonPath("$.urgency").value("HIGH"))
                .andExpect(jsonPath("$.suggestedResponse").value("We will help you unlock it."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"message\":null}", "{\"message\":\"\"}", "{\"message\":\"   \"}"})
    void testBlankMessageIsBadRequest(String body) throws Exception {
        postJson(body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("The customer message must not be empty."));
        verifyNoInteractions(this.service);
    }

    @Test
    void testOversizedMessageIsBadRequest() throws Exception {
        postJson(this.objectMapper.writeValueAsString(new AnalyzeSupportRequest("x".repeat(10_001))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("The customer message must not exceed 10000 characters."));
        verifyNoInteractions(this.service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{\"message\": \"My account is locked\"", "message=locked"})
    void testMissingOrMalformedBodyIsBadRequest(String body) throws Exception {
        postJson(body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("The request body is missing or is not valid JSON."));
        verifyNoInteractions(this.service);
    }

    @Test
    void testServiceLevelConstraintViolationIsBadRequest() throws Exception {
        final var violations = Validation.buildDefaultValidatorFactory().getValidator()
                .validate(new AnalyzeSupportRequest(""));
        when(this.service.analyzeRequest(any())).thenThrow(new ConstraintViolationException(violations));

        postJson("{\"message\":\"My account is locked\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("The customer message must not be empty."));
    }

    @Test
    void testInvalidModelResponseIsBadGatewayWithoutInternalDetails() throws Exception {
        when(this.service.analyzeRequest(any()))
                .thenThrow(new InvalidModelResponseException("summary must not be blank; raw: {\"summary\":\"\"}"));

        postJson("{\"message\":\"My account is locked\"}")
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("The AI model returned a response that could not be used."))
                .andExpect(content().string(not(containsString("summary must not be blank"))));
    }

    @Test
    void testIllegalArgumentExceptionIsNoLongerReportedAsClientError() throws Exception {
        when(this.service.analyzeRequest(any())).thenThrow(new IllegalArgumentException("internal detail"));

        postJson("{\"message\":\"My account is locked\"}")
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("An unexpected application failure occurred."))
                .andExpect(content().string(not(containsString("internal detail"))));
    }

    @Test
    void testUnsupportedContentTypeKeepsItsStatus() throws Exception {
        this.mockMvc.perform(post(URL).contentType(MediaType.TEXT_PLAIN).content("My account is locked"))
                .andExpect(status().isUnsupportedMediaType());
        verifyNoInteractions(this.service);
    }
}

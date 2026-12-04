package org.example.supportassistantspringai.resources;

import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class RefundPolicyResource {

    @McpResource(
            uri = "billing://policies/refunds",
            name = "refund-policy",
            description = "Refund eligibility rules and processing times.",
            mimeType = "text/plain"
    )
    public String readRefundPolicy() throws IOException {
        var policy = new ClassPathResource("knowledge/refund-policy.txt");
        return policy.getContentAsString(StandardCharsets.UTF_8);
    }
}

package org.example.supportassistantspringlangchain4jmcpclient.proxy;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.McpTextContent;
import dev.langchain4j.mcp.client.McpTextResourceContents;
import dev.langchain4j.mcp.client.transport.http.StreamableHttpMcpTransport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class McpProxy {

    private final McpClient client;

    public McpProxy(@Value("${mcp.server.url}") String url) {
        this.client = new DefaultMcpClient.Builder()
                .transport(new StreamableHttpMcpTransport.Builder().url(url).build())
                .build();
    }

    public String readRefundPolicy() {
        return client.readResource("billing://policies/refunds")
                .contents()
                .stream()
                .map(c -> c instanceof McpTextResourceContents t ? t.text() : "")
                .reduce("", String::concat);
    }

    public String getRefundStatus(String refundId) {
        var request = ToolExecutionRequest.builder()
                .name("getRefundStatus")
                .arguments("""
                        {"refundId": "%s"}
                        """.formatted(refundId))
                .build();
        return client.executeTool(request).resultText();
    }

    public String draftRefundReply(String customerMessage) {
        return client.getPrompt("draftRefundReply", Map.of("customerMessage", customerMessage)).messages().stream()
                .map(m -> m.content() instanceof McpTextContent t ? t.text() : "")
                .reduce("", String::concat);
    }
}

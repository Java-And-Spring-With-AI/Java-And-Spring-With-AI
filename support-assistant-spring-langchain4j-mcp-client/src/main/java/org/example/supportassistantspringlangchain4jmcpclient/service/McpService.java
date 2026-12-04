package org.example.supportassistantspringlangchain4jmcpclient.service;

import org.example.supportassistantspringlangchain4jmcpclient.proxy.McpProxy;
import org.springframework.stereotype.Service;

@Service
public class McpService {

    private final McpProxy proxy;

    public McpService(McpProxy proxy) {
        this.proxy = proxy;
    }

    public String readRefundPolicy() {
        return proxy.readRefundPolicy();
    }

    public String getRefundStatus(String refundId) {
        return proxy.getRefundStatus(refundId);
    }

    public String draftRefundReply(String customerMessage) {
        return proxy.draftRefundReply(customerMessage);
    }
}

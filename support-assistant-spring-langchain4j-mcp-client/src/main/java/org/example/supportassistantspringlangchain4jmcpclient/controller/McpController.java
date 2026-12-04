package org.example.supportassistantspringlangchain4jmcpclient.controller;

import org.example.supportassistantspringlangchain4jmcpclient.service.McpService;
import org.springframework.web.bind.annotation.*;

@RestController
public class McpController {

    private final McpService service;

    public McpController(McpService service) {
        this.service = service;
    }

    @GetMapping("/refund-policy")
    public String refundPolicy() {
        return service.readRefundPolicy();
    }

    @GetMapping("/refunds/{refundId}/status")
    public String refundStatus(@PathVariable String refundId) {
        return service.getRefundStatus(refundId);
    }

    @PostMapping("/refund-reply")
    public String refundReply(@RequestBody String customerMessage) {
        return service.draftRefundReply(customerMessage);
    }
}

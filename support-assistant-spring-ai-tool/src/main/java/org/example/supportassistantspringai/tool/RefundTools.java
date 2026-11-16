package org.example.supportassistantspringai.tool;

import org.example.supportassistantspringai.repository.RefundRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class RefundTools {

	private static final Pattern REFUND_ID = Pattern.compile("(?<![A-Za-z0-9])RF-\\d{4}(?![A-Za-z0-9])");

	private final RefundRepository refundRepository;

	public RefundTools(RefundRepository refundRepository) {
		this.refundRepository = refundRepository;
	}

	@Tool(description = "Looks up one refund only when the customer explicitly supplied a complete case-sensitive ID. "
			+ "Copy the ID verbatim from the customer message. Refund IDs look like RF-1042.")
	public String getRefundStatus(
			@ToolParam(description = "The complete refund ID copied verbatim from the customer message, for example RF-1042.") String refundId) {
		if (refundId == null || !REFUND_ID.matcher(refundId).matches()) {
			return "INVALID_ID";
		}
		return this.refundRepository.findById(refundId)
				.map(refund -> refund.getStatus().name())
				.orElse("NOT_FOUND");
	}

	public static boolean containsRefundId(String message) {
		return message != null && REFUND_ID.matcher(message).find();
	}
}

package org.example.supportassistantspringai.tool;

import org.example.supportassistantspringai.repository.RefundRepository;
import org.example.supportassistantspringai.repository.RefundReviewRequestRepository;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class RefundTools {

	private static final Pattern REFUND_ID = Pattern.compile("(?<![A-Za-z0-9])RF-\\d{4}(?![A-Za-z0-9])");

	private final RefundRepository refundRepository;
	private final RefundReviewRequestRepository reviewRequestRepository;

	public RefundTools(RefundRepository refundRepository, RefundReviewRequestRepository reviewRequestRepository) {
		this.refundRepository = refundRepository;
		this.reviewRequestRepository = reviewRequestRepository;
	}

	@McpTool(name = "getRefundStatus",
			description = """
	                       Looks up one refund only when the customer explicitly supplied a complete case-sensitive ID.
	                       Copy the ID verbatim from the customer message. Refund IDs look like RF-1042.
	                    """)
	public String getRefundStatusMcp(
			@McpToolParam(description = """
		         The complete refund ID copied verbatim from the customer message, for example RF-1042.
		         """) String refundId) {
		return getRefundStatus(refundId);
	}

	@Tool(description = """
	                       Looks up one refund only when the customer explicitly supplied a complete case-sensitive ID.
	                       Copy the ID verbatim from the customer message. Refund IDs look like RF-1042.
	                    """)
	public String getRefundStatus(
			@ToolParam(description = """
		         The complete refund ID copied verbatim from the customer message, for example RF-1042.
		         """) String refundId) {
		if (refundId == null || !REFUND_ID.matcher(refundId).matches()) {
			return "INVALID_ID";
		}
		return this.refundRepository.findById(refundId)
				.map(refund -> refund.getStatus().name())
				.orElse("NOT_FOUND");
	}

	@Tool(name = "requestRefundReview", description = """
			Records a support review only when the customer explicitly asks for one and supplies a complete refund ID.
			Returns the new or existing review ID without changing the refund status or the original review reason.
			""")
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public String requestRefundReview(
			@ToolParam(description = "The complete refund ID copied verbatim from the customer message.") String refundId,
			@ToolParam(description = "The reason copied from the customer message, or null if none was supplied.",
					required = false) String reason) {
		final String status = getRefundStatus(refundId);
		if ("INVALID_ID".equals(status) || "NOT_FOUND".equals(status)) {
			return status;
		}
		this.reviewRequestRepository.insertIfAbsent(refundId, reason);
		final var review = this.reviewRequestRepository.findByRefundId(refundId).orElseThrow();
		return "Support review request " + review.getReviewId() + " has been recorded or already exists for refund "
				+ refundId + ". The refund remains " + status.toLowerCase(Locale.ROOT) + ".";
	}

}

package org.example.supportassistantspringai.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "refund_review_requests")
public class RefundReviewRequest {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "review_id", updatable = false)
	private Long reviewId;

	@Column(name = "refund_id", nullable = false, unique = true, length = 7, updatable = false)
	private String refundId;

	@Column(columnDefinition = "text", updatable = false)
	private String reason;

	protected RefundReviewRequest() {
	}

	public Long getReviewId() {
		return this.reviewId;
	}

	public String getRefundId() {
		return this.refundId;
	}

	public String getReason() {
		return this.reason;
	}
}
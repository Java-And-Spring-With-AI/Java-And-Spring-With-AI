package org.example.supportassistantspringai.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "refunds")
public class Refund {

	@Id
	@Column(name = "refund_id", nullable = false, length = 7, updatable = false)
	private String refundId;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private RefundStatus status;

	protected Refund() {
	}

	public Refund(String refundId, RefundStatus status) {
		this.refundId = refundId;
		this.status = status;
	}

	public String getRefundId() {
		return this.refundId;
	}

	public RefundStatus getStatus() {
		return this.status;
	}
}
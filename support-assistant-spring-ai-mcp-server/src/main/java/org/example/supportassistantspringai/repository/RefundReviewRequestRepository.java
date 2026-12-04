package org.example.supportassistantspringai.repository;

import org.example.supportassistantspringai.domain.RefundReviewRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RefundReviewRequestRepository extends JpaRepository<RefundReviewRequest, Long> {

	@Modifying
	@Query(value = """
			INSERT INTO refund_review_requests (refund_id, reason) VALUES (:refundId, :reason)
			ON CONFLICT (refund_id) DO NOTHING
			""", nativeQuery = true)
	int insertIfAbsent(@Param("refundId") String refundId, @Param("reason") String reason);

	Optional<RefundReviewRequest> findByRefundId(String refundId);
}
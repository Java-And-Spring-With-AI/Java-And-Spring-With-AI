package org.example.supportassistantspringai.tool;

import org.example.supportassistantspringai.domain.Refund;
import org.example.supportassistantspringai.domain.RefundStatus;
import org.example.supportassistantspringai.repository.RefundRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RefundToolsTest {

	private RefundRepository refundRepository;
	private RefundTools refundTools;

	@BeforeEach
	void setUp() {
		this.refundRepository = mock(RefundRepository.class);
		this.refundTools = new RefundTools(this.refundRepository);
	}

	@Test
	void returnsStoredStatus() {
		when(this.refundRepository.findById("RF-1042"))
				.thenReturn(Optional.of(new Refund("RF-1042", RefundStatus.PROCESSING)));

		assertThat(this.refundTools.getRefundStatus("RF-1042")).isEqualTo("PROCESSING");
		verify(this.refundRepository).findById("RF-1042");
	}

	@Test
	void returnsNotFoundForAbsentValidId() {
		when(this.refundRepository.findById("RF-9999")).thenReturn(Optional.empty());

		assertThat(this.refundTools.getRefundStatus("RF-9999")).isEqualTo("NOT_FOUND");
		verify(this.refundRepository).findById("RF-9999");
	}

	@Test
	void rejectsNullWithoutLookup() {
		assertThat(this.refundTools.getRefundStatus(null)).isEqualTo("INVALID_ID");
		verifyNoInteractions(this.refundRepository);
	}

	@Test
	void rejectsEveryMalformedFormWithoutLookup() {
		assertThat(this.refundTools.getRefundStatus("")).isEqualTo("INVALID_ID");
		assertThat(this.refundTools.getRefundStatus(" RF-1042")).isEqualTo("INVALID_ID");
		assertThat(this.refundTools.getRefundStatus("RF-1042 ")).isEqualTo("INVALID_ID");
		assertThat(this.refundTools.getRefundStatus("rf-1042")).isEqualTo("INVALID_ID");
		assertThat(this.refundTools.getRefundStatus("RF-104")).isEqualTo("INVALID_ID");
		assertThat(this.refundTools.getRefundStatus("RF-10420")).isEqualTo("INVALID_ID");
		assertThat(this.refundTools.getRefundStatus("XX-1042")).isEqualTo("INVALID_ID");
		verify(this.refundRepository, never()).findById(org.mockito.ArgumentMatchers.any());
	}

	@Test
	void detectsOnlyCompleteWholeTokenIdsInMessages() {
		assertThat(RefundTools.containsRefundId("Status of RF-1042?")).isTrue();
		assertThat(RefundTools.containsRefundId("Status of RF-10420?")).isFalse();
		assertThat(RefundTools.containsRefundId("Status of XRF-1042?")).isFalse();
		assertThat(RefundTools.containsRefundId("Status of rf-1042?")).isFalse();
		assertThat(RefundTools.containsRefundId(null)).isFalse();
	}
}

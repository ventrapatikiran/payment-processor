package com.hackathon.payment_processor.service;

import com.hackathon.payment_processor.repository.PaymentOutcomeRepository;
import com.hackathon.payment_processor.responseDTO.PaymentSummaryResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentReportServiceTest {

    @Mock
    private PaymentOutcomeRepository paymentOutcomeRepository;

    @InjectMocks
    private PaymentReportService paymentReportService;

    @Test
    void getSummary_shouldReturnAggregatedRepositoryResults() {
        when(paymentOutcomeRepository.getStatusCounts()).thenReturn(List.of(
                statusCount("REJECTED", 1L),
                statusCount("PROCESSED", 2L),
                statusCount("HELD", 3L)
        ));
        when(paymentOutcomeRepository.getTotalAmountProcessed()).thenReturn(new BigDecimal("345.67"));
        when(paymentOutcomeRepository.getStartDate()).thenReturn(OffsetDateTime.parse("2026-05-01T00:00:00Z"));
        when(paymentOutcomeRepository.getEndDate()).thenReturn(OffsetDateTime.parse("2026-05-09T23:59:59Z"));

        PaymentSummaryResponse summary = paymentReportService.getSummary();

        assertEquals(Map.of(
                "HELD", 3L,
                "PROCESSED", 2L,
                "REJECTED", 1L
        ), summary.statusCounts());
        assertEquals(new BigDecimal("345.67"), summary.totalAmountProcessed());
        assertEquals(Instant.parse("2026-05-01T00:00:00Z"), summary.startDate());
        assertEquals(Instant.parse("2026-05-09T23:59:59Z"), summary.endDate());
        verify(paymentOutcomeRepository).getStatusCounts();
        verify(paymentOutcomeRepository).getTotalAmountProcessed();
        verify(paymentOutcomeRepository).getStartDate();
        verify(paymentOutcomeRepository).getEndDate();
    }

    @Test
    void getSummary_shouldReturnDefaults_whenRepositoryHasNoRecords() {
        when(paymentOutcomeRepository.getStatusCounts()).thenReturn(Collections.emptyList());
        when(paymentOutcomeRepository.getTotalAmountProcessed()).thenReturn(null);
        when(paymentOutcomeRepository.getStartDate()).thenReturn(null);
        when(paymentOutcomeRepository.getEndDate()).thenReturn(null);

        PaymentSummaryResponse summary = paymentReportService.getSummary();

        assertEquals(Collections.emptyMap(), summary.statusCounts());
        assertEquals(BigDecimal.ZERO, summary.totalAmountProcessed());
        assertNull(summary.startDate());
        assertNull(summary.endDate());
        verify(paymentOutcomeRepository).getStatusCounts();
        verify(paymentOutcomeRepository).getTotalAmountProcessed();
        verify(paymentOutcomeRepository).getStartDate();
        verify(paymentOutcomeRepository).getEndDate();
    }

    private PaymentOutcomeRepository.PaymentStatusCountView statusCount(String status, Long totalCount) {
        return new PaymentOutcomeRepository.PaymentStatusCountView() {
            @Override
            public String getStatus() {
                return status;
            }

            @Override
            public Long getTotalCount() {
                return totalCount;
            }
        };
    }

}


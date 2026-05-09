package com.hackathon.payment_processor.service;

import com.hackathon.payment_processor.repository.PaymentOutcomeRepository;
import com.hackathon.payment_processor.responseDTO.PaymentSummaryResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PaymentReportService {

    private final PaymentOutcomeRepository paymentOutcomeRepository;

    public PaymentReportService(PaymentOutcomeRepository paymentOutcomeRepository) {
        this.paymentOutcomeRepository = paymentOutcomeRepository;
    }

    public PaymentSummaryResponse getSummary() {
        Map<String, Long> statusCounts = paymentOutcomeRepository.getStatusCounts()
                .stream()
                .sorted(Comparator.comparing(PaymentOutcomeRepository.PaymentStatusCountView::getStatus))
                .collect(Collectors.toMap(
                        PaymentOutcomeRepository.PaymentStatusCountView::getStatus,
                        PaymentOutcomeRepository.PaymentStatusCountView::getTotalCount,
                        (left, right) -> left,
                        LinkedHashMap::new
                ));

        BigDecimal totalAmountProcessed = paymentOutcomeRepository.getTotalAmountProcessed();
        OffsetDateTime startDate = paymentOutcomeRepository.getStartDate();
        OffsetDateTime endDate = paymentOutcomeRepository.getEndDate();

        return new PaymentSummaryResponse(
                statusCounts,
                totalAmountProcessed != null ? totalAmountProcessed : BigDecimal.ZERO,
                toInstant(startDate),
                toInstant(endDate)
        );
    }

    private Instant toInstant(OffsetDateTime value) {
        return value != null ? value.toInstant() : null;
    }
}


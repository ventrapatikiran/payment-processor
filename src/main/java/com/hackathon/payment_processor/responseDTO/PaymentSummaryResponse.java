package com.hackathon.payment_processor.responseDTO;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public record PaymentSummaryResponse(
        Map<String, Long> statusCounts,
        BigDecimal totalAmountProcessed,
        Instant startDate,
        Instant endDate
) {
}


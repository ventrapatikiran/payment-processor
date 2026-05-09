package com.hackathon.payment_processor.entity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity(name = "payment_outcomes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentOutcomes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "PAYMENT_ID", nullable = false, unique = true)
    private String paymentId;
    @Column(name = "DEBIT_ACCOUNT_ID", nullable = false)
    private String debitAccountId;
    @Column(name = "CREDIT_ACCOUNT_ID", nullable = false)
    private String creditAccountId;
    @Column(name = "AMOUNT", nullable = false)
    private BigDecimal amount;
    @Column(name = "CURRENCY", nullable = false)
    private String currency;
    @Column(name = "STATUS", nullable = false)
    private String status;
    @Column(name = "PROCESSED_AT", nullable = false)
    private Instant processedAt;
    @Column(name = "PROCESSING_TIME_MS", nullable = false)
    private Long processingTimeMs;
}
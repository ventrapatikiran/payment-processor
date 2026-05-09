package com.hackathon.payment_processor.service;

import com.hackathon.payment_processor.entity.PaymentOutcomes;
import com.hackathon.payment_processor.repository.PaymentOutcomeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentHistoryServiceTest {

    @Mock
    private PaymentOutcomeRepository paymentOutcomeRepository;

    @InjectMocks
    private PaymentHistoryService paymentHistoryService;

    @Test
    void getPaymentHistory_shouldReturnRepositoryResultsForAccount() {
        List<PaymentOutcomes> expectedHistory = List.of(
                buildPayment("payment-1", "account-1", "account-2", Instant.parse("2026-05-09T10:15:30Z")),
                buildPayment("payment-2", "account-3", "account-1", Instant.parse("2026-05-09T11:15:30Z"))
        );
        when(paymentOutcomeRepository.findByDebitAccountIdOrCreditAccountId("account-1")).thenReturn(expectedHistory);

        List<PaymentOutcomes> actualHistory = paymentHistoryService.getPaymentHistory("account-1");

        assertEquals(expectedHistory, actualHistory);
        verify(paymentOutcomeRepository).findByDebitAccountIdOrCreditAccountId("account-1");
    }

    @Test
    void getPaymentHistory_shouldReturnEmptyList_whenRepositoryHasNoMatches() {
        when(paymentOutcomeRepository.findByDebitAccountIdOrCreditAccountId("missing-account"))
                .thenReturn(Collections.emptyList());

        List<PaymentOutcomes> actualHistory = paymentHistoryService.getPaymentHistory("missing-account");

        assertEquals(Collections.emptyList(), actualHistory);
        verify(paymentOutcomeRepository).findByDebitAccountIdOrCreditAccountId("missing-account");
    }

    @Test
    void getPaymentHistory_shouldPreserveRepositoryOrder() {
        List<PaymentOutcomes> repositoryResults = List.of(
                buildPayment("older-payment", "account-1", "account-2", Instant.parse("2026-05-09T09:15:30Z")),
                buildPayment("newer-payment", "account-3", "account-1", Instant.parse("2026-05-09T12:15:30Z"))
        );
        when(paymentOutcomeRepository.findByDebitAccountIdOrCreditAccountId("account-1")).thenReturn(repositoryResults);

        List<PaymentOutcomes> actualHistory = paymentHistoryService.getPaymentHistory("account-1");

        assertSame(repositoryResults, actualHistory);
        verify(paymentOutcomeRepository).findByDebitAccountIdOrCreditAccountId("account-1");
    }

    private PaymentOutcomes buildPayment(String paymentId,
                                         String debitAccountId,
                                         String creditAccountId,
                                         Instant processedAt) {
        PaymentOutcomes payment = new PaymentOutcomes();
        payment.setPaymentId(paymentId);
        payment.setDebitAccountId(debitAccountId);
        payment.setCreditAccountId(creditAccountId);
        payment.setAmount(BigDecimal.TEN);
        payment.setCurrency("USD");
        payment.setStatus("PROCESSED");
        payment.setProcessedAt(processedAt);
        payment.setProcessingTimeMs(10L);
        return payment;
    }
}


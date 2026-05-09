package com.hackathon.payment_processor.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackathon.payment_processor.entity.PaymentOutcomes;
import com.hackathon.payment_processor.producer.PaymentProducer;
import com.hackathon.payment_processor.repository.PaymentOutcomeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentOutcomeRepository repository;

    @Mock
    private PaymentProducer producer;

    @Mock
    private ObjectMapper objectMapper;

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(repository, producer);
        ReflectionTestUtils.setField(paymentService, "objectMapper", objectMapper);
    }

    @Test
    void processPayment_shouldPersistAndPublishProcessedPayment_whenPaymentIsValid() throws Exception {
        PaymentOutcomes payment = buildPayment("payment-1", "debit-1", "credit-1", "9999.99", "USD");
        when(objectMapper.readValue("valid-message", PaymentOutcomes.class)).thenReturn(payment);

        paymentService.processPayment("valid-message");

        ArgumentCaptor<PaymentOutcomes> paymentCaptor = ArgumentCaptor.forClass(PaymentOutcomes.class);
        verify(repository).save(paymentCaptor.capture());
        verify(producer).sendProcessed("PaymentStatus(paymentId=payment-1, status=PROCESSED)");

        PaymentOutcomes savedPayment = paymentCaptor.getValue();
        assertAll(
                () -> assertEquals("PROCESSED", savedPayment.getStatus()),
                () -> assertNotNull(savedPayment.getProcessedAt()),
                () -> assertNotNull(savedPayment.getProcessingTimeMs()),
                () -> assertTrue(savedPayment.getProcessingTimeMs() >= 0)
        );
    }

    @Test
    void processPayment_shouldMarkPaymentAsHeld_whenAmountExceedsThreshold() throws Exception {
        PaymentOutcomes payment = buildPayment("payment-2", "debit-1", "credit-1", "10000.01", "USD");
        when(objectMapper.readValue("held-message", PaymentOutcomes.class)).thenReturn(payment);

        paymentService.processPayment("held-message");

        ArgumentCaptor<PaymentOutcomes> paymentCaptor = ArgumentCaptor.forClass(PaymentOutcomes.class);
        verify(repository).save(paymentCaptor.capture());
        verify(producer).sendProcessed("PaymentStatus(paymentId=payment-2, status=HELD)");
        assertEquals("HELD", paymentCaptor.getValue().getStatus());
    }

    @Test
    void processPayment_shouldMarkPaymentAsRejected_whenDebitAndCreditAccountsMatch() throws Exception {
        PaymentOutcomes payment = buildPayment("payment-3", "same-account", "same-account", "1000.00", "USD");
        when(objectMapper.readValue("rejected-message", PaymentOutcomes.class)).thenReturn(payment);

        paymentService.processPayment("rejected-message");

        ArgumentCaptor<PaymentOutcomes> paymentCaptor = ArgumentCaptor.forClass(PaymentOutcomes.class);
        verify(repository).save(paymentCaptor.capture());
        verify(producer).sendProcessed("PaymentStatus(paymentId=payment-3, status=REJECTED)");
        assertEquals("REJECTED", paymentCaptor.getValue().getStatus());
    }

    @Test
    void processPayment_shouldNotPersistOrPublish_whenAmountIsZero() throws Exception {
        PaymentOutcomes payment = buildPayment("payment-4", "debit-1", "credit-1", "0.00", "USD");
        when(objectMapper.readValue("invalid-amount", PaymentOutcomes.class)).thenReturn(payment);

        paymentService.processPayment("invalid-amount");

        verify(repository, never()).save(org.mockito.ArgumentMatchers.any(PaymentOutcomes.class));
        verify(producer, never()).sendProcessed(anyString());
    }

    @Test
    void processPayment_shouldNotPersistOrPublish_whenCurrencyIsMissing() throws Exception {
        PaymentOutcomes payment = buildPayment("payment-5", "debit-1", "credit-1", "10.00", "");
        when(objectMapper.readValue("missing-currency", PaymentOutcomes.class)).thenReturn(payment);

        paymentService.processPayment("missing-currency");

        verify(repository, never()).save(org.mockito.ArgumentMatchers.any(PaymentOutcomes.class));
        verify(producer, never()).sendProcessed(anyString());
    }

    @Test
    void processPayment_shouldNotPersistOrPublish_whenDebitAccountIsMissing() throws Exception {
        PaymentOutcomes payment = buildPayment("payment-6", "", "credit-1", "10.00", "USD");
        when(objectMapper.readValue("missing-debit", PaymentOutcomes.class)).thenReturn(payment);

        paymentService.processPayment("missing-debit");

        verify(repository, never()).save(org.mockito.ArgumentMatchers.any(PaymentOutcomes.class));
        verify(producer, never()).sendProcessed(anyString());
    }

    @Test
    void processPayment_shouldNotPersistOrPublish_whenCreditAccountIsMissing() throws Exception {
        PaymentOutcomes payment = buildPayment("payment-7", "debit-1", "", "10.00", "USD");
        when(objectMapper.readValue("missing-credit", PaymentOutcomes.class)).thenReturn(payment);

        paymentService.processPayment("missing-credit");

        verify(repository, never()).save(org.mockito.ArgumentMatchers.any(PaymentOutcomes.class));
        verify(producer, never()).sendProcessed(anyString());
    }

    @Test
    void processPayment_shouldNotPersistOrPublish_whenMessageCannotBeParsed() throws Exception {
        when(objectMapper.readValue(eq("bad-json"), eq(PaymentOutcomes.class)))
                .thenThrow(new JsonProcessingException("Invalid JSON") { });

        paymentService.processPayment("bad-json");

        verify(repository, never()).save(org.mockito.ArgumentMatchers.any(PaymentOutcomes.class));
        verify(producer, never()).sendProcessed(anyString());
    }

    private PaymentOutcomes buildPayment(String paymentId,
                                         String debitAccountId,
                                         String creditAccountId,
                                         String amount,
                                         String currency) {
        PaymentOutcomes payment = new PaymentOutcomes();
        payment.setPaymentId(paymentId);
        payment.setDebitAccountId(debitAccountId);
        payment.setCreditAccountId(creditAccountId);
        payment.setAmount(new BigDecimal(amount));
        payment.setCurrency(currency);
        return payment;
    }
}


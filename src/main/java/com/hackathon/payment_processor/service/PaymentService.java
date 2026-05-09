package com.hackathon.payment_processor.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackathon.payment_processor.PaymentStatus;
import com.hackathon.payment_processor.entity.PaymentOutcomes;
import com.hackathon.payment_processor.exception.InvalidAmountException;
import com.hackathon.payment_processor.exception.MissingCreditAccountException;
import com.hackathon.payment_processor.exception.MissingCurrencyException;
import com.hackathon.payment_processor.exception.MissingDebitAccountException;
import com.hackathon.payment_processor.producer.PaymentProducer;
import com.hackathon.payment_processor.repository.PaymentOutcomeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    @Autowired
    ObjectMapper objectMapper;

    private final PaymentOutcomeRepository repository;
    private final PaymentProducer producer;

    public PaymentService(PaymentOutcomeRepository repository,
                          PaymentProducer producer) {
        this.repository = repository;
        this.producer = producer;
    }

    public void processPayment(String message) {
        try {
            PaymentOutcomes payment = objectMapper.readValue(message, PaymentOutcomes.class);
            long startTime = System.currentTimeMillis();
            validatePayment(payment);
            if(payment.getAmount().compareTo(new java.math.BigDecimal("10000.00")) > 0) {
                payment.setStatus("HELD");
            } else if (payment.getCreditAccountId().equals(payment.getDebitAccountId())) {
                payment.setStatus("REJECTED");
            }else {
                payment.setStatus("PROCESSED");
            }
            long endTime = System.currentTimeMillis();
            payment.setProcessingTimeMs(endTime - startTime);
            payment.setProcessedAt(Instant.ofEpochSecond(System.currentTimeMillis()));
            repository.save(payment);
            PaymentStatus status = new PaymentStatus();
            status.setPaymentId(payment.getPaymentId());
            status.setStatus(payment.getStatus());
            producer.sendProcessed(status.toString());
        } catch (InvalidAmountException e) {
            log.warn("Validation failed [amount]: {}", e.getMessage());
        } catch (MissingCurrencyException e) {
            log.warn("Validation failed [currency]: {}", e.getMessage());
        } catch (MissingDebitAccountException e) {
            log.warn("Validation failed [debit account]: {}", e.getMessage());
        } catch (MissingCreditAccountException e) {
            log.warn("Validation failed [credit account]: {}", e.getMessage());
        } catch (Exception e) {
            log.error("Error processing payment", e);
        }
    }

    private void validatePayment(PaymentOutcomes payment) {
        if (payment.getAmount().compareTo(new java.math.BigDecimal("0.00")) <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero");
        }
        if (payment.getCurrency() == null || payment.getCurrency().isEmpty()) {
            throw new MissingCurrencyException("Currency is required");
        }
        if (payment.getDebitAccountId() == null || payment.getDebitAccountId().isEmpty()) {
            throw new MissingDebitAccountException("Debit account ID is required");
        }
        if (payment.getCreditAccountId() == null || payment.getCreditAccountId().isEmpty()) {
            throw new MissingCreditAccountException("Credit account ID is required");
        }
    }
}

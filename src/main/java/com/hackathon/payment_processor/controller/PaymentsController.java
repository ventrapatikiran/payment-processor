package com.hackathon.payment_processor.controller;

import com.hackathon.payment_processor.entity.PaymentOutcomes;
import com.hackathon.payment_processor.service.PaymentHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PaymentsController {

    @Autowired
    PaymentHistoryService  paymentHistoryService;
    @GetMapping("/accounts/history")
    public ResponseEntity<List<PaymentOutcomes>> getAccountHistory(
            @RequestParam("accountId") String accountId) {
        List<PaymentOutcomes> history = paymentHistoryService.getPaymentHistory(accountId);
        return ResponseEntity.ok(history);
    }
}

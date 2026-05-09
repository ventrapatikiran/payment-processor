package com.hackathon.payment_processor.controller;

import com.hackathon.payment_processor.responseDTO.PaymentSummaryResponse;
import com.hackathon.payment_processor.service.PaymentReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/report")
public class ReportController {

    private final PaymentReportService paymentReportService;

    public ReportController(PaymentReportService paymentReportService) {
        this.paymentReportService = paymentReportService;
    }

    @GetMapping("/summary")
    public ResponseEntity<PaymentSummaryResponse> getSummary() {
        return ResponseEntity.ok(paymentReportService.getSummary());
    }
}


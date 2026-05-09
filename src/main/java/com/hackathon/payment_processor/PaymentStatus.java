package com.hackathon.payment_processor;

import lombok.Data;

@Data
public class PaymentStatus {
    private String paymentId;
    private String status;
}

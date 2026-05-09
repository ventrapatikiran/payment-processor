package com.hackathon.payment_processor.exception;

public class MissingCreditAccountException extends RuntimeException {
    public MissingCreditAccountException(String message) {
        super(message);
    }
}


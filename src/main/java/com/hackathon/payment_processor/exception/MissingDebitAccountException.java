package com.hackathon.payment_processor.exception;

public class MissingDebitAccountException extends RuntimeException {
    public MissingDebitAccountException(String message) {
        super(message);
    }
}


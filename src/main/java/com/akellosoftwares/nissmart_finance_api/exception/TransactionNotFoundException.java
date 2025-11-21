package com.akellosoftwares.nissmart_finance_api.exception;


public class TransactionNotFoundException extends RuntimeException {
    public TransactionNotFoundException(String message) {
        super(message);
    }
}


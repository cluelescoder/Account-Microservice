package com.lloyds.account.exception;

public class CreditCardAccountNotFoundException extends RuntimeException {
    public CreditCardAccountNotFoundException(String message) {
        super(message);
    }
}


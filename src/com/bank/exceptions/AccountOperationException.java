package com.bank.exceptions;

public class AccountOperationException extends BankException {
    public AccountOperationException(String message) {
        super(message);
    }
}

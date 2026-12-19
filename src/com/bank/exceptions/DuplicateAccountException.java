package com.bank.exceptions;

public class DuplicateAccountException extends BankException {
    public DuplicateAccountException(String message) {
        super(message);
    }
}

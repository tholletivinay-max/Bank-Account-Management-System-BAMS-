package com.bank.model;

import java.math.BigDecimal;
import com.bank.exceptions.InsufficientFundsException;

public class CurrentAccount extends BankAccount {

    public CurrentAccount(String accountNumber, String holderName, String email, String phone, BigDecimal initialBalance) {
        super(accountNumber, holderName, email, phone, AccountType.CURRENT, initialBalance);
    }

    @Override
    public void withdraw(BigDecimal amount) throws InsufficientFundsException {
        BigDecimal newBalance = getBalance().subtract(amount);
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientFundsException("Withdrawal rejected. Insufficient funds in Current account.");
        }
        setBalance(newBalance);
    }
}

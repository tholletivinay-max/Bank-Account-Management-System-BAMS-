package com.bank.model;

import java.math.BigDecimal;
import com.bank.exceptions.InsufficientFundsException;
import com.bank.utils.Constants;

public class SavingsAccount extends BankAccount {

    public SavingsAccount(String accountNumber, String holderName, String email, String phone, BigDecimal initialBalance) {
        super(accountNumber, holderName, email, phone, AccountType.SAVINGS, initialBalance);
    }

    @Override
    public void withdraw(BigDecimal amount) throws InsufficientFundsException {
        BigDecimal newBalance = getBalance().subtract(amount);
        if (newBalance.compareTo(Constants.MIN_OPENING_BALANCE) < 0) {
            throw new InsufficientFundsException("Withdrawal rejected. Savings account must maintain minimum balance of ₹" + Constants.MIN_OPENING_BALANCE);
        }
        setBalance(newBalance);
    }
}

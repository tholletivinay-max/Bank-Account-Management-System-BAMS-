package com.bank.interfaces;

import com.bank.model.AccountType;
import com.bank.model.BankAccount;
import com.bank.model.Transaction;
import com.bank.exceptions.BankException;
import java.math.BigDecimal;
import java.util.List;

public interface BankOperations {
    BankAccount createAccount(String holderName, String email, String phone, AccountType accountType, BigDecimal initialDeposit) throws BankException;
    BankAccount getAccount(String accountNumber) throws BankException;
    List<BankAccount> getAllAccounts();
    void updateAccount(String accountNumber, String newName, String newEmail, String newPhone) throws BankException;
    void deleteAccount(String accountNumber) throws BankException;
    void deposit(String accountNumber, BigDecimal amount) throws BankException;
    void withdraw(String accountNumber, BigDecimal amount) throws BankException;
    void transfer(String sourceAccountNum, String destAccountNum, BigDecimal amount) throws BankException;
    BigDecimal checkBalance(String accountNumber) throws BankException;
    List<Transaction> getTransactionHistory(String accountNumber) throws BankException;
    void generateStatement(String accountNumber) throws BankException;
}

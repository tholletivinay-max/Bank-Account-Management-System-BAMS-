package com.bank.interfaces;

import com.bank.model.Transaction;
import com.bank.exceptions.BankException;
import java.util.List;

public interface TransactionRepository {
    void save(Transaction transaction) throws BankException;
    List<Transaction> findByAccountNumber(String accountNumber);
    List<Transaction> findAll();
}

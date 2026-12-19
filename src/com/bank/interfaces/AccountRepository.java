package com.bank.interfaces;

import com.bank.model.BankAccount;
import com.bank.exceptions.BankException;
import java.util.List;
import java.util.Optional;

public interface AccountRepository {
    void save(BankAccount account) throws BankException;
    Optional<BankAccount> findByAccountNumber(String accountNumber);
    List<BankAccount> findAll();
    void update(BankAccount account) throws BankException;
    void delete(String accountNumber) throws BankException;
    boolean exists(String accountNumber);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    void saveAll() throws BankException;
}

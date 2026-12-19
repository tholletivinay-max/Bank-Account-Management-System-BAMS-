package com.bank.service;

import com.bank.interfaces.AccountRepository;
import com.bank.interfaces.BankOperations;
import com.bank.interfaces.TransactionRepository;
import com.bank.model.*;
import com.bank.exceptions.*;
import com.bank.utils.Constants;
import com.bank.utils.DateTimeUtil;
import com.bank.utils.ValidationUtil;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import java.util.concurrent.atomic.AtomicInteger;

public class BankServiceImpl implements BankOperations {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private static final AtomicInteger accountSequence = new AtomicInteger(1000);

    public BankServiceImpl(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        initializeSequence();
    }

    private void initializeSequence() {
        int maxSeq = 1000;
        for (BankAccount acc : accountRepository.findAll()) {
            String accNum = acc.getAccountNumber();
            if (accNum.startsWith("ACC")) {
                try {
                    int seq = Integer.parseInt(accNum.substring(3));
                    if (seq > maxSeq) {
                        maxSeq = seq;
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
        accountSequence.set(maxSeq);
    }

    private synchronized String generateAccountNumber() {
        return "ACC" + accountSequence.incrementAndGet();
    }

    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + (int)(Math.random() * 100);
    }

    @Override
    public BankAccount createAccount(String holderName, String email, String phone, AccountType accountType, BigDecimal initialDeposit) throws BankException {
        if (!ValidationUtil.isValidName(holderName)) {
            throw new InvalidAmountException("Invalid account holder name. Only alphabets and spaces (2-50 characters) allowed.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new InvalidAmountException("Invalid email format.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new InvalidAmountException("Invalid phone number format. Must be a 10-digit Indian mobile number.");
        }
        if (initialDeposit == null || initialDeposit.compareTo(Constants.MIN_OPENING_BALANCE) < 0) {
            throw new InvalidAmountException("Minimum opening balance must be at least ₹" + Constants.MIN_OPENING_BALANCE);
        }

        if (accountRepository.existsByEmail(email)) {
            throw new DuplicateAccountException("An account with email " + email + " already exists.");
        }
        if (accountRepository.existsByPhone(phone)) {
            throw new DuplicateAccountException("An account with phone number " + phone + " already exists.");
        }

        String accountNumber = generateAccountNumber();
        BankAccount account;
        if (accountType == AccountType.SAVINGS) {
            account = new SavingsAccount(accountNumber, holderName, email, phone, initialDeposit);
        } else {
            account = new CurrentAccount(accountNumber, holderName, email, phone, initialDeposit);
        }

        accountRepository.save(account);

        Transaction txn = new Transaction(
                generateTransactionId(),
                accountNumber,
                LocalDateTime.now(),
                TransactionType.DEPOSIT,
                initialDeposit,
                initialDeposit,
                "Initial account opening deposit"
        );
        transactionRepository.save(txn);

        return account;
    }

    @Override
    public BankAccount getAccount(String accountNumber) throws BankException {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account number " + accountNumber + " not found."));
    }

    @Override
    public List<BankAccount> getAllAccounts() {
        return accountRepository.findAll();
    }

    @Override
    public void updateAccount(String accountNumber, String newName, String newEmail, String newPhone) throws BankException {
        BankAccount account = getAccount(accountNumber);

        if (newName != null && !newName.trim().isEmpty()) {
            if (!ValidationUtil.isValidName(newName)) {
                throw new InvalidAmountException("Invalid name format.");
            }
            account.setHolderName(newName.trim());
        }
        if (newEmail != null && !newEmail.trim().isEmpty()) {
            if (!ValidationUtil.isValidEmail(newEmail)) {
                throw new InvalidAmountException("Invalid email format.");
            }
            account.setEmail(newEmail.trim());
        }
        if (newPhone != null && !newPhone.trim().isEmpty()) {
            if (!ValidationUtil.isValidPhone(newPhone)) {
                throw new InvalidAmountException("Invalid phone format.");
            }
            account.setPhone(newPhone.trim());
        }

        accountRepository.update(account);
    }

    @Override
    public void deleteAccount(String accountNumber) throws BankException {
        BankAccount account = getAccount(accountNumber);
        if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new AccountOperationException("Account deletion rejected. Balance must be exactly ₹0.00. Current balance: ₹" + account.getBalance());
        }
        accountRepository.delete(accountNumber);
    }

    @Override
    public void deposit(String accountNumber, BigDecimal amount) throws BankException {
        if (!ValidationUtil.isValidAmount(amount)) {
            throw new InvalidAmountException("Deposit amount must be greater than zero.");
        }
        BankAccount account = getAccount(accountNumber);
        account.deposit(amount);
        accountRepository.update(account);

        Transaction txn = new Transaction(
                generateTransactionId(),
                accountNumber,
                LocalDateTime.now(),
                TransactionType.DEPOSIT,
                amount,
                account.getBalance(),
                "Cash deposit"
        );
        transactionRepository.save(txn);
    }

    @Override
    public void withdraw(String accountNumber, BigDecimal amount) throws BankException {
        if (!ValidationUtil.isValidAmount(amount)) {
            throw new InvalidAmountException("Withdrawal amount must be greater than zero.");
        }
        BankAccount account = getAccount(accountNumber);
        account.withdraw(amount); // Throws InsufficientFundsException if rules violated
        accountRepository.update(account);

        Transaction txn = new Transaction(
                generateTransactionId(),
                accountNumber,
                LocalDateTime.now(),
                TransactionType.WITHDRAWAL,
                amount,
                account.getBalance(),
                "Cash withdrawal"
        );
        transactionRepository.save(txn);
    }

    @Override
    public void transfer(String sourceAccountNum, String destAccountNum, BigDecimal amount) throws BankException {
        if (sourceAccountNum.equals(destAccountNum)) {
            throw new AccountOperationException("Source and destination account numbers cannot be identical.");
        }
        if (!ValidationUtil.isValidAmount(amount)) {
            throw new InvalidAmountException("Transfer amount must be greater than zero.");
        }

        BankAccount sourceAcc = getAccount(sourceAccountNum);
        BankAccount destAcc = getAccount(destAccountNum);

        // Perform withdrawal from source
        sourceAcc.withdraw(amount);
        sourceAcc.deposit(BigDecimal.ZERO); // update check
        accountRepository.update(sourceAcc);

        Transaction outTxn = new Transaction(
                generateTransactionId(),
                sourceAccountNum,
                LocalDateTime.now(),
                TransactionType.TRANSFER_OUT,
                amount,
                sourceAcc.getBalance(),
                "Transfer to " + destAccountNum
        );
        transactionRepository.save(outTxn);

        // Deposit to destination
        destAcc.deposit(amount);
        accountRepository.update(destAcc);

        Transaction inTxn = new Transaction(
                generateTransactionId(),
                destAccountNum,
                LocalDateTime.now(),
                TransactionType.TRANSFER_IN,
                amount,
                destAcc.getBalance(),
                "Transfer from " + sourceAccountNum
        );
        transactionRepository.save(inTxn);
    }

    @Override
    public BigDecimal checkBalance(String accountNumber) throws BankException {
        return getAccount(accountNumber).getBalance();
    }

    @Override
    public List<Transaction> getTransactionHistory(String accountNumber) throws BankException {
        getAccount(accountNumber); // Verify existence
        return transactionRepository.findByAccountNumber(accountNumber);
    }

    @Override
    public void generateStatement(String accountNumber) throws BankException {
        BankAccount account = getAccount(accountNumber);
        List<Transaction> transactions = getTransactionHistory(accountNumber);

        File dir = new File("docs");
        if (!dir.exists()) dir.mkdirs();

        File statementFile = new File(dir, "statement_" + accountNumber + ".txt");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(statementFile))) {
            writer.write("====================================================="); writer.newLine();
            writer.write("           BANK ACCOUNT STATEMENT                    "); writer.newLine();
            writer.write("====================================================="); writer.newLine();
            writer.write("Account Number : " + account.getAccountNumber()); writer.newLine();
            writer.write("Holder Name    : " + account.getHolderName()); writer.newLine();
            writer.write("Account Type   : " + account.getAccountType()); writer.newLine();
            writer.write("Current Balance: ₹" + account.getBalance()); writer.newLine();
            writer.write("Generated On   : " + DateTimeUtil.format(LocalDateTime.now())); writer.newLine();
            writer.write("-----------------------------------------------------"); writer.newLine();
            writer.write(String.format("%-20s %-12s %-12s %-12s %s", "TIMESTAMP", "TYPE", "AMOUNT", "BALANCE", "DESC")); writer.newLine();
            writer.write("-----------------------------------------------------"); writer.newLine();

            for (Transaction t : transactions) {
                writer.write(String.format("%-20s %-12s ₹%-11s ₹%-11s %s",
                        DateTimeUtil.format(t.getTimestamp()),
                        t.getType(),
                        t.getAmount(),
                        t.getBalanceAfter(),
                        t.getDescription()));
                writer.newLine();
            }
            writer.write("====================================================="); writer.newLine();
            System.out.println("Statement generated successfully: " + statementFile.getAbsolutePath());
        } catch (IOException e) {
            throw new BankException("Failed to generate statement file: " + e.getMessage());
        }
    }
}

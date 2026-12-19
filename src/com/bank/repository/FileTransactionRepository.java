package com.bank.repository;

import com.bank.interfaces.TransactionRepository;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.bank.exceptions.BankException;
import com.bank.utils.Constants;
import com.bank.utils.DateTimeUtil;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FileTransactionRepository implements TransactionRepository {
    private final List<Transaction> transactionList = new ArrayList<>();
    private final String filePath;

    public FileTransactionRepository(String filePath) {
        this.filePath = filePath;
        loadTransactionsFromFile();
    }

    public FileTransactionRepository() {
        this(Constants.TRANSACTIONS_FILE);
    }

    private synchronized void loadTransactionsFromFile() {
        File file = new File(filePath);
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length >= 7) {
                    String transactionId = parts[0].trim();
                    String accountNumber = parts[1].trim();
                    LocalDateTime timestamp = DateTimeUtil.parse(parts[2].trim());
                    TransactionType type = TransactionType.valueOf(parts[3].trim());
                    BigDecimal amount = new BigDecimal(parts[4].trim());
                    BigDecimal balanceAfter = new BigDecimal(parts[5].trim());
                    String description = parts[6].trim();

                    Transaction txn = new Transaction(transactionId, accountNumber, timestamp, type, amount, balanceAfter, description);
                    transactionList.add(txn);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading transactions file: " + e.getMessage());
        }
    }

    @Override
    public synchronized void save(Transaction transaction) throws BankException {
        transactionList.add(transaction);
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        boolean appendHeader = !file.exists() || file.length() == 0;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            if (appendHeader) {
                writer.write("transactionId,accountNumber,timestamp,type,amount,balanceAfter,description");
                writer.newLine();
            }

            String line = String.format("%s,%s,%s,%s,%s,%s,%s",
                    transaction.getTransactionId(),
                    transaction.getAccountNumber(),
                    DateTimeUtil.format(transaction.getTimestamp()),
                    transaction.getType(),
                    transaction.getAmount().toString(),
                    transaction.getBalanceAfter().toString(),
                    transaction.getDescription()
            );
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            throw new BankException("Failed to save transaction record: " + e.getMessage());
        }
    }

    @Override
    public List<Transaction> findByAccountNumber(String accountNumber) {
        return transactionList.stream()
                .filter(t -> t.getAccountNumber().equals(accountNumber))
                .collect(Collectors.toList());
    }

    @Override
    public List<Transaction> findAll() {
        return new ArrayList<>(transactionList);
    }
}

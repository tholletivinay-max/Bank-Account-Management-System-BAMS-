package com.bank.repository;

import com.bank.interfaces.AccountRepository;
import com.bank.model.AccountType;
import com.bank.model.BankAccount;
import com.bank.model.CurrentAccount;
import com.bank.model.SavingsAccount;
import com.bank.exceptions.BankException;
import com.bank.utils.Constants;
import com.bank.utils.DateTimeUtil;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public class FileAccountRepository implements AccountRepository {
    private final Map<String, BankAccount> accountMap = new HashMap<>();
    private final Set<String> accountNumbers = new HashSet<>();
    private final Set<String> emails = new HashSet<>();
    private final Set<String> phones = new HashSet<>();
    private final String filePath;

    public FileAccountRepository(String filePath) {
        this.filePath = filePath;
        loadAccountsFromFile();
    }

    public FileAccountRepository() {
        this(Constants.ACCOUNTS_FILE);
    }

    private synchronized void loadAccountsFromFile() {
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
                if (parts.length >= 8) {
                    String accountNumber = parts[0].trim();
                    String holderName = parts[1].trim();
                    String email = parts[2].trim();
                    String phone = parts[3].trim();
                    AccountType accountType = AccountType.valueOf(parts[4].trim());
                    BigDecimal balance = new BigDecimal(parts[5].trim());
                    boolean active = Boolean.parseBoolean(parts[6].trim());
                    LocalDateTime createdAt = DateTimeUtil.parse(parts[7].trim());

                    BankAccount account;
                    if (accountType == AccountType.SAVINGS) {
                        account = new SavingsAccount(accountNumber, holderName, email, phone, balance);
                    } else {
                        account = new CurrentAccount(accountNumber, holderName, email, phone, balance);
                    }
                    account.setActive(active);
                    account.setCreatedAt(createdAt);

                    accountMap.put(accountNumber, account);
                    accountNumbers.add(accountNumber);
                    emails.add(email.toLowerCase());
                    phones.add(phone);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading accounts file: " + e.getMessage());
        }
    }

    @Override
    public synchronized void save(BankAccount account) throws BankException {
        accountMap.put(account.getAccountNumber(), account);
        accountNumbers.add(account.getAccountNumber());
        emails.add(account.getEmail().toLowerCase());
        phones.add(account.getPhone());
        saveAll();
    }

    @Override
    public Optional<BankAccount> findByAccountNumber(String accountNumber) {
        return Optional.ofNullable(accountMap.get(accountNumber));
    }

    @Override
    public List<BankAccount> findAll() {
        return new ArrayList<>(accountMap.values());
    }

    @Override
    public synchronized void update(BankAccount account) throws BankException {
        accountMap.put(account.getAccountNumber(), account);
        saveAll();
    }

    @Override
    public synchronized void delete(String accountNumber) throws BankException {
        BankAccount account = accountMap.get(accountNumber);
        if (account != null) {
            emails.remove(account.getEmail().toLowerCase());
            phones.remove(account.getPhone());
        }
        accountMap.remove(accountNumber);
        accountNumbers.remove(accountNumber);
        saveAll();
    }

    @Override
    public boolean exists(String accountNumber) {
        return accountNumbers.contains(accountNumber);
    }

    @Override
    public boolean existsByEmail(String email) {
        return emails.contains(email.toLowerCase());
    }

    @Override
    public boolean existsByPhone(String phone) {
        return phones.contains(phone);
    }

    @Override
    public synchronized void saveAll() throws BankException {
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("accountNumber,holderName,email,phone,accountType,balance,status,createdAt");
            writer.newLine();

            for (BankAccount account : accountMap.values()) {
                String line = String.format("%s,%s,%s,%s,%s,%s,%s,%s",
                        account.getAccountNumber(),
                        account.getHolderName(),
                        account.getEmail(),
                        account.getPhone(),
                        account.getAccountType(),
                        account.getBalance().toString(),
                        account.isActive(),
                        DateTimeUtil.format(account.getCreatedAt())
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new BankException("Failed to persist accounts to file: " + e.getMessage());
        }
    }
}

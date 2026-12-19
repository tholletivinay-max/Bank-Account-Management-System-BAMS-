package com.bank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.bank.exceptions.InsufficientFundsException;

public abstract class BankAccount {
    private String accountNumber;
    private String holderName;
    private String email;
    private String phone;
    private AccountType accountType;
    private BigDecimal balance;
    private boolean active;
    private LocalDateTime createdAt;

    public BankAccount(String accountNumber, String holderName, String email, String phone,
                       AccountType accountType, BigDecimal initialBalance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.email = email;
        this.phone = phone;
        this.accountType = accountType;
        this.balance = initialBalance;
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public String getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public AccountType getAccountType() { return accountType; }
    public BigDecimal getBalance() { return balance; }
    protected void setBalance(BigDecimal balance) { this.balance = balance; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public void deposit(BigDecimal amount) {
        this.balance = this.balance.add(amount);
    }

    public abstract void withdraw(BigDecimal amount) throws InsufficientFundsException;

    @Override
    public String toString() {
        return String.format("Account[%s | %s | %s | %s]", accountNumber, holderName, accountType, balance);
    }
}

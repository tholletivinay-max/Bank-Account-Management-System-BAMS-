package com.bank;

import com.bank.interfaces.AccountRepository;
import com.bank.interfaces.BankOperations;
import com.bank.interfaces.TransactionRepository;
import com.bank.model.AccountType;
import com.bank.model.BankAccount;
import com.bank.model.Transaction;
import com.bank.repository.FileAccountRepository;
import com.bank.repository.FileTransactionRepository;
import com.bank.service.BankServiceImpl;
import com.bank.threads.BackupService;
import com.bank.utils.ConsoleReader;

import java.math.BigDecimal;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=====================================================");
        System.out.println("    BANK ACCOUNT MANAGEMENT SYSTEM (JAVA CLI)        ");
        System.out.println("    6-Week Internship Final Evaluation Project       ");
        System.out.println("=====================================================");

        AccountRepository accountRepo = new FileAccountRepository();
        TransactionRepository transactionRepo = new FileTransactionRepository();
        BankOperations bankService = new BankServiceImpl(accountRepo, transactionRepo);

        // Start background multithreaded backup daemon (every 60 seconds)
        BackupService backupService = new BackupService();
        backupService.startAutoBackup(10, 60);

        // Add shutdown hook to stop scheduler cleanly
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n[System] Saving state and shutting down gracefully...");
            backupService.stop();
            System.out.println("[System] Shutdown complete.");
        }));

        boolean running = true;
        while (running) {
            printMenu();
            int choice = ConsoleReader.readInt("Enter your choice (1-12)");

            try {
                switch (choice) {
                    case 1:
                        handleCreateAccount(bankService);
                        break;
                    case 2:
                        handleViewAllAccounts(bankService);
                        break;
                    case 3:
                        handleSearchAccount(bankService);
                        break;
                    case 4:
                        handleUpdateAccount(bankService);
                        break;
                    case 5:
                        handleDeleteAccount(bankService);
                        break;
                    case 6:
                        handleDeposit(bankService);
                        break;
                    case 7:
                        handleWithdraw(bankService);
                        break;
                    case 8:
                        handleTransfer(bankService);
                        break;
                    case 9:
                        handleBalanceEnquiry(bankService);
                        break;
                    case 10:
                        handleTransactionHistory(bankService);
                        break;
                    case 11:
                        handleGenerateStatement(bankService);
                        break;
                    case 12:
                        backupService.triggerManualBackup();
                        System.out.println("Exiting application. Thank you for using Bank Account Management System!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice! Please enter a number between 1 and 12.");
                }
            } catch (Exception e) {
                System.out.println("[Error] " + e.getMessage());
            }

            if (running) {
                System.out.println("\nPress Enter to continue...");
                // new java.util.Scanner(System.in).nextLine();
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=================== MAIN MENU ===================");
        System.out.println("1.  Create Account");
        System.out.println("2.  View All Accounts");
        System.out.println("3.  Search Account by Number");
        System.out.println("4.  Update Account Information");
        System.out.println("5.  Delete Account (Zero Balance Required)");
        System.out.println("6.  Deposit Money");
        System.out.println("7.  Withdraw Money");
        System.out.println("8.  Transfer Funds");
        System.out.println("9.  Check Balance");
        System.out.println("10. View Transaction History");
        System.out.println("11. Generate Account Statement File");
        System.out.println("12. Exit & Backup");
        System.out.println("=================================================");
    }

    private static void handleCreateAccount(BankOperations service) throws Exception {
        System.out.println("\n--- Create New Bank Account ---");
        String name = ConsoleReader.readString("Enter Account Holder Name");
        String email = ConsoleReader.readString("Enter Email Address");
        String phone = ConsoleReader.readString("Enter 10-digit Phone Number");

        System.out.println("Select Account Type: 1. Savings (Min ₹500 balance)  2. Current");
        int typeChoice = ConsoleReader.readInt("Enter type choice (1 or 2)");
        AccountType type = (typeChoice == 1) ? AccountType.SAVINGS : AccountType.CURRENT;

        double depositVal = ConsoleReader.readDouble("Enter Initial Opening Deposit (₹)");
        BigDecimal deposit = new BigDecimal(Double.toString(depositVal));

        BankAccount account = service.createAccount(name, email, phone, type, deposit);
        System.out.println("Success! Account created with Account Number: " + account.getAccountNumber());
    }

    private static void handleViewAllAccounts(BankOperations service) {
        System.out.println("\n--- All Bank Accounts ---");
        List<BankAccount> accounts = service.getAllAccounts();
        if (accounts.isEmpty()) {
            System.out.println("No accounts found in the system.");
            return;
        }

        System.out.printf("%-12s %-20s %-10s %-15s %-12s\n", "ACC NUM", "HOLDER NAME", "TYPE", "BALANCE (₹)", "STATUS");
        System.out.println("------------------------------------------------------------------");
        for (BankAccount acc : accounts) {
            System.out.printf("%-12s %-20s %-10s ₹%-14.2f %-12s\n",
                    acc.getAccountNumber(),
                    acc.getHolderName(),
                    acc.getAccountType(),
                    acc.getBalance(),
                    acc.isActive() ? "ACTIVE" : "INACTIVE");
        }
    }

    private static void handleSearchAccount(BankOperations service) throws Exception {
        System.out.println("\n--- Search Account ---");
        String accNum = ConsoleReader.readString("Enter Account Number (e.g., ACC1001)");
        BankAccount acc = service.getAccount(accNum);
        System.out.println("----------------------------------------");
        System.out.println("Account Number : " + acc.getAccountNumber());
        System.out.println("Holder Name    : " + acc.getHolderName());
        System.out.println("Email          : " + acc.getEmail());
        System.out.println("Phone          : " + acc.getPhone());
        System.out.println("Account Type   : " + acc.getAccountType());
        System.out.println("Balance        : ₹" + acc.getBalance());
        System.out.println("Status         : " + (acc.isActive() ? "ACTIVE" : "INACTIVE"));
        System.out.println("Created At     : " + acc.getCreatedAt());
        System.out.println("----------------------------------------");
    }

    private static void handleUpdateAccount(BankOperations service) throws Exception {
        System.out.println("\n--- Update Account Information ---");
        String accNum = ConsoleReader.readString("Enter Account Number to update");
        service.getAccount(accNum); // Verify exists

        String name = ConsoleReader.readString("Enter new Name (or press Enter to skip)");
        String email = ConsoleReader.readString("Enter new Email (or press Enter to skip)");
        String phone = ConsoleReader.readString("Enter new Phone (or press Enter to skip)");

        service.updateAccount(accNum,
                name.isEmpty() ? null : name,
                email.isEmpty() ? null : email,
                phone.isEmpty() ? null : phone);
        System.out.println("Success! Account updated successfully.");
    }

    private static void handleDeleteAccount(BankOperations service) throws Exception {
        System.out.println("\n--- Delete Bank Account ---");
        String accNum = ConsoleReader.readString("Enter Account Number to delete");
        String confirm = ConsoleReader.readString("Are you sure you want to delete " + accNum + "? (Y/N)");
        if (confirm.equalsIgnoreCase("Y")) {
            service.deleteAccount(accNum);
            System.out.println("Success! Account " + accNum + " deleted permanently.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private static void handleDeposit(BankOperations service) throws Exception {
        System.out.println("\n--- Deposit Money ---");
        String accNum = ConsoleReader.readString("Enter Account Number");
        double amtVal = ConsoleReader.readDouble("Enter amount to deposit (₹)");
        BigDecimal amount = new BigDecimal(Double.toString(amtVal));

        service.deposit(accNum, amount);
        System.out.println("Success! Deposited ₹" + amount + " into " + accNum);
    }

    private static void handleWithdraw(BankOperations service) throws Exception {
        System.out.println("\n--- Withdraw Money ---");
        String accNum = ConsoleReader.readString("Enter Account Number");
        double amtVal = ConsoleReader.readDouble("Enter amount to withdraw (₹)");
        BigDecimal amount = new BigDecimal(Double.toString(amtVal));

        service.withdraw(accNum, amount);
        System.out.println("Success! Withdrew ₹" + amount + " from " + accNum);
    }

    private static void handleTransfer(BankOperations service) throws Exception {
        System.out.println("\n--- Fund Transfer ---");
        String sourceAcc = ConsoleReader.readString("Enter Source Account Number");
        String destAcc = ConsoleReader.readString("Enter Destination Account Number");
        double amtVal = ConsoleReader.readDouble("Enter transfer amount (₹)");
        BigDecimal amount = new BigDecimal(Double.toString(amtVal));

        service.transfer(sourceAcc, destAcc, amount);
        System.out.println("Success! Transferred ₹" + amount + " from " + sourceAcc + " to " + destAcc);
    }

    private static void handleBalanceEnquiry(BankOperations service) throws Exception {
        System.out.println("\n--- Balance Enquiry ---");
        String accNum = ConsoleReader.readString("Enter Account Number");
        BigDecimal balance = service.checkBalance(accNum);
        System.out.println("Current Balance for " + accNum + ": ₹" + balance);
    }

    private static void handleTransactionHistory(BankOperations service) throws Exception {
        System.out.println("\n--- Transaction History ---");
        String accNum = ConsoleReader.readString("Enter Account Number");
        List<Transaction> txns = service.getTransactionHistory(accNum);

        if (txns.isEmpty()) {
            System.out.println("No transactions recorded for " + accNum);
            return;
        }

        System.out.printf("%-20s %-14s %-12s %-12s %s\n", "TIMESTAMP", "TYPE", "AMOUNT(₹)", "BALANCE(₹)", "DESCRIPTION");
        System.out.println("----------------------------------------------------------------------------------");
        for (Transaction t : txns) {
            System.out.printf("%-20s %-14s ₹%-11.2f ₹%-11.2f %s\n",
                    t.getTimestamp(),
                    t.getType(),
                    t.getAmount(),
                    t.getBalanceAfter(),
                    t.getDescription());
        }
    }

    private static void handleGenerateStatement(BankOperations service) throws Exception {
        System.out.println("\n--- Generate Statement ---");
        String accNum = ConsoleReader.readString("Enter Account Number");
        service.generateStatement(accNum);
    }
}

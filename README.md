# Bank Account Management System (BAMS)
**6-Week Java Development Internship — Final Capstone Project**

## Project Overview
The **Bank Account Management System** is a production-grade, console-based Java application designed to simulate robust banking operations with strict financial precision, defensive error handling, file persistence, and automated background backups.

---

## Technical Stack & Architecture
- **Language:** Core Java (JDK 17+)
- **Architecture:** Layered Architecture (Model, Repository, Service, Exceptions, Threads, Utils, Main)
- **Financial Precision:** `java.math.BigDecimal`
- **Collections:** `ArrayList`, `HashSet`, `HashMap` ($O(1)$ lookup cache)
- **File Handling:** CSV flat-file persistence
- **Multithreading:** Automated background backup daemon thread (`ScheduledExecutorService`)

---

## Features
1. Create Bank Accounts (Savings with ₹500 min balance rule, Current accounts)
2. View All Accounts in formatted ASCII tabular view
3. Search Accounts by Account Number
4. Update Account Information (Name, Email, Phone)
5. Delete Account (Enforces zero-balance business rule)
6. Deposit Money with validation
7. Withdraw Money with balance and minimum threshold checks
8. Fund Transfer between accounts
9. Real-time Balance Enquiry
10. Transaction History audit trail
11. Statement Generator (exports formatted text reports to `docs/`)
12. Automated & Manual Backups

---

## How to Compile & Run (Windows 11 & VS Code)

### 1. Compile:
```powershell
javac -d bin -sourcepath src src/com/bank/Main.java
```

### 2. Run:
```powershell
java -cp bin com.bank.Main
```
🤖 Generated with [Claude Code](https://claude.com/claude-code)
Co-Authored-By: Claude Fable 5.2 <noreply@anthropic.com>

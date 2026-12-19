package com.bank.threads;

import com.bank.utils.Constants;
import com.bank.utils.DateTimeUtil;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;

public class BackupTask implements Runnable {

    @Override
    public void run() {
        performBackup();
    }

    public synchronized void performBackup() {
        String timestamp = DateTimeUtil.format(LocalDateTime.now()).replace(":", "-");
        File backupFolder = new File(Constants.BACKUP_DIR, "backup_" + timestamp);

        if (!backupFolder.exists()) {
            backupFolder.mkdirs();
        }

        File accountsSrc = new File(Constants.ACCOUNTS_FILE);
        File transactionsSrc = new File(Constants.TRANSACTIONS_FILE);

        try {
            if (accountsSrc.exists()) {
                File accountsDest = new File(backupFolder, "accounts.csv");
                Files.copy(accountsSrc.toPath(), accountsDest.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            if (transactionsSrc.exists()) {
                File transactionsDest = new File(backupFolder, "transactions.csv");
                Files.copy(transactionsSrc.toPath(), transactionsDest.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            // Silent background backup log
        } catch (IOException e) {
            System.err.println("[BackupService Error] Backup failed: " + e.getMessage());
        }
    }
}

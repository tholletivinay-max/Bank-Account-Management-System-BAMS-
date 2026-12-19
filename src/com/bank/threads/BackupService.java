package com.bank.threads;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class BackupService {
    private final ScheduledExecutorService scheduler;
    private final BackupTask backupTask;

    public BackupService() {
        this.backupTask = new BackupTask();
        // Daemon thread factory so it does not prevent JVM from exiting
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "Backup-Daemon-Thread");
            t.setDaemon(true);
            return t;
        });
    }

    public void startAutoBackup(long initialDelaySeconds, long periodSeconds) {
        scheduler.scheduleAtFixedRate(backupTask, initialDelaySeconds, periodSeconds, TimeUnit.SECONDS);
    }

    public void triggerManualBackup() {
        backupTask.performBackup();
    }

    public void stop() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(2, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}

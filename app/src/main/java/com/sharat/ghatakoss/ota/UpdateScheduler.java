package com.sharat.ghatakoss.ota;

import android.content.Context;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public final class UpdateScheduler {

    private static final String UNIQUE_WORK = "ghatak_update_poll";
    private static final String UNIQUE_NOW = "ghatak_update_now";
    /** WorkManager's minimum periodic interval: checks for new releases at least this often. */
    private static final long CHECK_INTERVAL_MINUTES = 15L;

    private UpdateScheduler() {
    }

    public static void schedule(Context context) {
        try {
            Constraints constraints = new Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build();
            PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                    UpdateWorker.class, CHECK_INTERVAL_MINUTES, TimeUnit.MINUTES)
                    .setConstraints(constraints)
                    .build();
            WorkManager.getInstance(context.getApplicationContext())
                    .enqueueUniquePeriodicWork(UNIQUE_WORK, ExistingPeriodicWorkPolicy.UPDATE, request);
        } catch (Exception ignored) {
        }
    }

    /** Cancels a queued immediate check (used before clearing update data and re-checking). */
    public static void cancelNow(Context context) {
        try {
            WorkManager.getInstance(context.getApplicationContext()).cancelUniqueWork(UNIQUE_NOW);
        } catch (Exception ignored) {
        }
    }

    /** Runs an immediate check (app start, or when auto-update is switched back on). */
    public static void runNow(Context context) {
        try {
            Constraints constraints = new Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build();
            OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(UpdateWorker.class)
                    .setConstraints(constraints)
                    .build();
            WorkManager.getInstance(context.getApplicationContext())
                    .enqueueUniqueWork(UNIQUE_NOW, ExistingWorkPolicy.KEEP, request);
        } catch (Exception ignored) {
        }
    }
}

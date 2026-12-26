package com.sharat.ghatakoss.ota;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public final class UpdateWorker extends Worker {

    public UpdateWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            Context context = getApplicationContext();
            RemoteManifest manifest = NotificationPoller.poll(context);
            AutoUpdater.checkBackground(context, manifest);
            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }
}

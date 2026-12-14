package com.vaymettime.app;

import android.content.Context;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public final class WidgetUpdateScheduler {

    private static final String WORK_NAME = "vaymettime_widget_refresh";

    private WidgetUpdateScheduler() {}

    public static void schedule(Context context) {
        Constraints constraints = new Constraints.Builder()
                .build();

        PeriodicWorkRequest request =
                new PeriodicWorkRequest.Builder(
                        WidgetUpdateWorker.class,
                        15,
                        TimeUnit.MINUTES)
                        .setConstraints(constraints)
                        .build();

        WorkManager.getInstance(context.getApplicationContext())
                .enqueueUniquePeriodicWork(
                        WORK_NAME,
                        ExistingPeriodicWorkPolicy.KEEP,
                        request);
    }
}

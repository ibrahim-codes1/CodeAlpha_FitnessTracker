package com.codealpha.fitnesstracker.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public final class ReminderScheduler {

    private static final String UNIQUE_WORK_NAME = "daily_workout_reminder";
    private static final int REMINDER_HOUR = 20;
    private static final int REMINDER_MINUTE = 0;

    private ReminderScheduler() {
        // Utility class
    }

    public static void scheduleDailyReminder(@NonNull Context context) {
        long initialDelay = calculateInitialDelayMillis();

        PeriodicWorkRequest request =
                new PeriodicWorkRequest.Builder(
                        DailyReminderWorker.class,
                        24,
                        TimeUnit.HOURS
                )
                        .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                        .build();

        WorkManager.getInstance(context.getApplicationContext())
                .enqueueUniquePeriodicWork(
                        UNIQUE_WORK_NAME,
                        ExistingPeriodicWorkPolicy.UPDATE,
                        request
                );
    }

    public static void cancelDailyReminder(@NonNull Context context) {
        WorkManager.getInstance(context.getApplicationContext())
                .cancelUniqueWork(UNIQUE_WORK_NAME);
    }

    private static long calculateInitialDelayMillis() {
        Calendar now = Calendar.getInstance();
        Calendar reminderTime = Calendar.getInstance();

        reminderTime.set(Calendar.HOUR_OF_DAY, REMINDER_HOUR);
        reminderTime.set(Calendar.MINUTE, REMINDER_MINUTE);
        reminderTime.set(Calendar.SECOND, 0);
        reminderTime.set(Calendar.MILLISECOND, 0);

        if (!reminderTime.after(now)) {
            reminderTime.add(Calendar.DAY_OF_YEAR, 1);
        }

        return reminderTime.getTimeInMillis() - now.getTimeInMillis();
    }
}

package com.codealpha.fitnesstracker.worker;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.codealpha.fitnesstracker.MainActivity;
import com.codealpha.fitnesstracker.R;

public class DailyReminderWorker extends Worker {

    public static final String CHANNEL_ID = "daily_fitness_reminders";
    private static final int NOTIFICATION_ID = 1001;

    public DailyReminderWorker(
            @NonNull Context context,
            @NonNull WorkerParameters workerParams
    ) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        showNotification(getApplicationContext());
        return Result.success();
    }

    public static boolean showNotification(@NonNull Context context) {
        Context appContext = context.getApplicationContext();
        ensureNotificationChannel(appContext);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }

        NotificationManagerCompat notificationManager =
                NotificationManagerCompat.from(appContext);

        if (!notificationManager.areNotificationsEnabled()) {
            return false;
        }

        Intent intent = new Intent(appContext, MainActivity.class);
        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        PendingIntent pendingIntent = PendingIntent.getActivity(
                appContext,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder notification =
                new NotificationCompat.Builder(appContext, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_notification_fitness)
                        .setContentTitle(
                                appContext.getString(R.string.reminder_title)
                        )
                        .setContentText(
                                appContext.getString(R.string.reminder_message)
                        )
                        .setStyle(
                                new NotificationCompat.BigTextStyle().bigText(
                                        appContext.getString(R.string.reminder_message)
                                )
                        )
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setCategory(NotificationCompat.CATEGORY_REMINDER)
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);

        try {
            notificationManager.notify(
                    NOTIFICATION_ID,
                    notification.build()
            );
            return true;
        } catch (SecurityException exception) {
            return false;
        }
    }

    public static void ensureNotificationChannel(@NonNull Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }

        Context appContext = context.getApplicationContext();

        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                appContext.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
        );

        channel.setDescription(
                appContext.getString(R.string.reminder_channel_description)
        );

        NotificationManager notificationManager =
                appContext.getSystemService(NotificationManager.class);

        if (notificationManager != null) {
            notificationManager.createNotificationChannel(channel);
        }
    }
}

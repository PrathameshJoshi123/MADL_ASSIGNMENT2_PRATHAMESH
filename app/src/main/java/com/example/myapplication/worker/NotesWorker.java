package com.example.myapplication.worker;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.myapplication.R;
import com.example.myapplication.db.NotesDatabase;

/**
 * WorkManager Worker class for sending periodic notifications about notes.
 * Scheduled to run periodically (every 1 day) using PeriodicWorkRequest.
 * Reads notes summary from database and sends local notification.
 * Persists through app restarts and reboots.
 */
public class NotesWorker extends Worker {

    private static final String NOTIFICATION_CHANNEL_ID = "notes_channel";
    private static final int NOTIFICATION_ID = 1;

    /**
     * Constructor for NotesWorker.
     *
     * @param context the application context
     * @param workerParams the worker parameters
     */
    public NotesWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    /**
     * Performs the periodic background work.
     * Creates a notification channel, reads notes summary from database, and sends notification.
     * Notification text is based on rule (23 % 3 = 2): "Check your notes and stay prepared"
     *
     * @return Result.success() if work completed successfully
     */
    @NonNull
    @Override
    public Result doWork() {
        try {
            // Get application context
            Context context = getApplicationContext();

            // Create notification channel for Android 8.0+
            createNotificationChannel(context);

            // Get notes summary from database
            NotesDatabase notesDB = new NotesDatabase(context);
            String noteSummary = notesDB.getNoteSummary();
            int notesCount = notesDB.getNotesCount();

            // Build notification with summary content
            // Notification text based on rule (23 % 3 = 2)
            String notificationTitle = "Notes Reminder";
            String notificationText = "Check your notes and stay prepared";
            String contentText = notificationText + " (" + notesCount + " notes)";

            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle(notificationTitle)
                    .setContentText(contentText)
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .bigText(noteSummary))
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true);

            // Send notification
            NotificationManager notificationManager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

            if (notificationManager != null) {
                notificationManager.notify(NOTIFICATION_ID, builder.build());
            }

            return Result.success();

        } catch (Exception e) {
            // Log the error and retry
            e.printStackTrace();
            return Result.retry();
        }
    }

    /**
     * Creates a notification channel for Android 8.0 and above.
     * Required for sending notifications on Android 8.0+.
     *
     * @param context the application context
     */
    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Notes Notifications";
            String description = "Notifications for notes reminders";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;

            NotificationChannel channel = new NotificationChannel(
                    NOTIFICATION_CHANNEL_ID,
                    name,
                    importance
            );
            channel.setDescription(description);

            NotificationManager notificationManager =
                    context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
}

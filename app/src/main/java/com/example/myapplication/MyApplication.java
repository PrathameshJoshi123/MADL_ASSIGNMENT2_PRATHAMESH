package com.example.myapplication;

import android.app.Application;
import android.content.Context;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.myapplication.worker.NotesWorker;

import java.util.concurrent.TimeUnit;

/**
 * Application class for the Notes App.
 * Handles initialization of WorkManager for periodic notifications.
 * Sets up background tasks that persist through app restarts and reboots.
 */
public class MyApplication extends Application {

    private static final String PERIODIC_WORK_TAG = "notes_work_periodic";

    /**
     * Called when the application is created.
     * Initializes WorkManager for periodic background tasks.
     */
    @Override
    public void onCreate() {
        super.onCreate();

        // Setup WorkManager for periodic notifications
        setupWorkerManager();
    }

    /**
     * Sets up WorkManager to schedule periodic notifications.
     * The worker runs every 1 day and sends a notification with notes summary.
     * Minimum interval for periodic work is 15 minutes as per Android guidelines.
     */
    private void setupWorkerManager() {
        try {
            // Create a periodic work request for 1 day (24 hours)
            // Note: WorkManager enforces a minimum interval of 15 minutes for periodic work
            PeriodicWorkRequest notesPeriodicWork = new PeriodicWorkRequest.Builder(
                    NotesWorker.class,
                    24,
                    TimeUnit.HOURS
            )
                    .addTag(PERIODIC_WORK_TAG)
                    .build();

            // Enqueue the work with existing policy to prevent duplicate work
            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                    PERIODIC_WORK_TAG,
                    ExistingPeriodicWorkPolicy.KEEP,
                    notesPeriodicWork
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Gets the WorkManager instance for this application.
     *
     * @return the WorkManager instance
     */
    public static WorkManager getWorkManager(Context context) {
        return WorkManager.getInstance(context);
    }
}

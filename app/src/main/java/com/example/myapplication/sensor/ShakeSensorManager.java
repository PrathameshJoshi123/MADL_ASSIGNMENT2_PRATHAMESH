package com.example.myapplication.sensor;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.widget.Toast;

/**
 * Manages accelerometer sensor for shake detection.
 * Detects device motion/shake events using SensorManager and SensorEventListener.
 * On shake detection, triggers a callback to refresh notes list.
 */
public class ShakeSensorManager implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private OnShakeDetectedListener shakeListener;

    // Shake detection parameters
    private static final float SHAKE_THRESHOLD = 15f; // Threshold for shake detection
    private static final int SHAKE_TIME_THRESHOLD = 500; // Time window in milliseconds
    private long lastShakeTime = 0;
    private float lastX = 0, lastY = 0, lastZ = 0;

    /**
     * Interface for shake detection callback.
     */
    public interface OnShakeDetectedListener {
        /**
         * Called when shake is detected.
         */
        void onShakeDetected();
    }

    /**
     * Constructor for ShakeSensorManager.
     *
     * @param sensorManager the system SensorManager
     * @param listener the callback listener for shake detection
     */
    public ShakeSensorManager(SensorManager sensorManager, OnShakeDetectedListener listener) {
        this.sensorManager = sensorManager;
        this.shakeListener = listener;
        this.accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    }

    /**
     * Starts listening for accelerometer events.
     * Should be called in onResume().
     */
    public void startListening() {
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    /**
     * Stops listening for accelerometer events.
     * Should be called in onPause().
     */
    public void stopListening() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    /**
     * Called when sensor accuracy changes.
     *
     * @param sensor the sensor
     * @param accuracy the new accuracy
     */
    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // No action needed for this implementation
    }

    /**
     * Called when sensor values change.
     * Detects shake motion by calculating acceleration magnitude.
     *
     * @param event the sensor event containing acceleration data
     */
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            // Get acceleration values
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            // Calculate change in acceleration
            float deltaX = x - lastX;
            float deltaY = y - lastY;
            float deltaZ = z - lastZ;

            // Calculate magnitude of acceleration
            float acceleration = (float) Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);

            // Check if acceleration exceeds threshold
            if (acceleration > SHAKE_THRESHOLD) {
                long currentTime = System.currentTimeMillis();

                // Check if enough time has passed since last shake
                if (currentTime - lastShakeTime > SHAKE_TIME_THRESHOLD) {
                    lastShakeTime = currentTime;

                    // Trigger shake callback
                    if (shakeListener != null) {
                        shakeListener.onShakeDetected();
                    }
                }
            }

            // Update last values
            lastX = x;
            lastY = y;
            lastZ = z;
        }
    }
}

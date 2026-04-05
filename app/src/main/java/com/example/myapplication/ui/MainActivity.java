package com.example.myapplication.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.animation.PathInterpolatorCompat;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.example.myapplication.R;
import com.example.myapplication.db.Note;
import com.example.myapplication.db.NotesDatabase;
import com.example.myapplication.sensor.ShakeSensorManager;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * MainActivity - Main screen for creating and managing notes.
 * Allows users to:
 * - Enter note title and description
 * - Capture image from camera or select from gallery
 * - Save note to SQLite database
 * - View all saved notes in a list
 * Includes accelerometer shake detection to refresh notes list.
 */
public class MainActivity extends AppCompatActivity implements ShakeSensorManager.OnShakeDetectedListener {

    // UI Components
    private EditText titleEditText;
    private EditText descriptionEditText;
    private EditText categoryEditText;
    private ImageView imagePreview;
    private TextView mediaPlusIcon;
    private android.view.View mediaEmptyState;
    private ImageView removeMediaButton;
    private Button captureImageButton;
    private Button selectGalleryButton;
    private Button saveNoteButton;
    private android.view.View viewNotesButton;
    
    // Labels for floating animation
    private TextView labelTitle;
    private TextView labelDescription;
    private TextView labelCategory;

    // Database
    private NotesDatabase notesDB;

    // Image handling
    private String currentImagePath;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;

    // Sensor management
    private SensorManager sensorManager;
    private ShakeSensorManager shakeSensorManager;
    
    // Haptic feedback
    private Vibrator vibrator;

    // Permission constants
    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final int CAMERA_PERMISSION = 1;
    private static final int STORAGE_PERMISSION = 2;
    private static final int NOTIFICATION_PERMISSION = 3;

    /**
     * Called when the activity is created.
     * Initializes UI components, database, permissions, and sensor listeners.
     *
     * @param savedInstanceState the saved instance state
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Enable edge-to-edge by disabling default fitting; we handle insets manually below
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        // Create notification channel
        NotificationHelper.createNotificationChannel(this);
        setContentView(R.layout.activity_main);

        // Apply system bar padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI components
        initializeViews();

        // Initialize database
        notesDB = new NotesDatabase(this);

        // Initialize sensors
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        shakeSensorManager = new ShakeSensorManager(sensorManager, this);

        // Request permissions
        requestPermissions();

        // Setup activity result launchers
        setupActivityResultLaunchers();

        // Setup button click listeners
        setupButtonListeners();
        
        // Setup focus listeners for dimming effect
        setupFocusListeners();
    }

    /**
     * Initializes all UI components from the layout.
     */
    private void initializeViews() {
        titleEditText = findViewById(R.id.title_input);
        descriptionEditText = findViewById(R.id.description_input);
        categoryEditText = findViewById(R.id.category_input);
        imagePreview = findViewById(R.id.image_preview);
        mediaPlusIcon = findViewById(R.id.media_plus_icon);
        mediaEmptyState = findViewById(R.id.media_empty_state);
        removeMediaButton = findViewById(R.id.remove_media_button);
        captureImageButton = findViewById(R.id.capture_image_button);
        selectGalleryButton = findViewById(R.id.select_gallery_button);
        saveNoteButton = findViewById(R.id.save_note_button);
        viewNotesButton = findViewById(R.id.view_notes_button);
        
        // Initialize labels
        labelTitle = findViewById(R.id.label_title);
        labelDescription = findViewById(R.id.label_description);
        labelCategory = findViewById(R.id.label_category);
        
        // Initialize vibrator for haptic feedback
        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
    }

    /**
     * Requests necessary permissions for camera, storage, and notifications.
     */
    private void requestPermissions() {
        // Request camera permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION);
        }

        // Request storage permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    STORAGE_PERMISSION);
        }

        // Request notification permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION);
            }
        }
    }

    /**
     * Handles permission request results.
     *
     * @param requestCode the request code
     * @param permissions the requested permissions
     * @param grantResults the grant results
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        for (int i = 0; i < permissions.length; i++) {
            if (grantResults[i] == PackageManager.PERMISSION_DENIED) {
                Toast.makeText(this, "Permission denied: " + permissions[i], Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Sets up activity result launchers for camera and gallery.
     */
    private void setupActivityResultLaunchers() {
        // Camera launcher
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bundle extras = result.getData().getExtras();
                        if (extras != null) {
                            Bitmap imageBitmap = (Bitmap) extras.get("data");
                            if (imageBitmap != null) {
                                displayImageWithAnimation(imageBitmap);
                                currentImagePath = saveImageToFile(imageBitmap);
                            }
                        }
                    }
                });

        // Gallery launcher
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            imagePreview.setImageURI(selectedImageUri);
                            displayImageContainerWithAnimation();
                            currentImagePath = selectedImageUri.getPath();
                        }
                    }
                });
    }

    /**
     * Sets up focus listeners for all edit text fields.
     * Implements dimming of other fields and floating label animation.
     */
    private void setupFocusListeners() {
        titleEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                hapticFeedback(titleEditText);
                dimOtherFields(titleEditText);
                titleEditText.setBackground(getDrawable(R.drawable.glassmorphic_input_focused));
            } else {
                restoreFieldOpacity();
                titleEditText.setBackground(getDrawable(R.drawable.glassmorphic_input));
            }
        });

        descriptionEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                hapticFeedback(descriptionEditText);
                dimOtherFields(descriptionEditText);
                descriptionEditText.setBackground(getDrawable(R.drawable.glassmorphic_input_focused));
            } else {
                restoreFieldOpacity();
                descriptionEditText.setBackground(getDrawable(R.drawable.glassmorphic_input));
            }
        });

        categoryEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                hapticFeedback(categoryEditText);
                dimOtherFields(categoryEditText);
                categoryEditText.setBackground(getDrawable(R.drawable.glassmorphic_input_focused));
            } else {
                restoreFieldOpacity();
                categoryEditText.setBackground(getDrawable(R.drawable.glassmorphic_input));
            }
        });

        // Add text watchers for floating labels
        titleEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0 && labelTitle.getAlpha() == 1f) {
                    labelTitle.animate().alpha(0.7f).setDuration(200).start();
                } else if (s.length() == 0) {
                    labelTitle.animate().alpha(1f).setDuration(200).start();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        descriptionEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0 && labelDescription.getAlpha() == 1f) {
                    labelDescription.animate().alpha(0.7f).setDuration(200).start();
                } else if (s.length() == 0) {
                    labelDescription.animate().alpha(1f).setDuration(200).start();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    /**
     * Dims other fields except the focused one to 60% opacity.
     *
     * @param focusedField the currently focused field
     */
    private void dimOtherFields(EditText focusedField) {
        if (focusedField != titleEditText) {
            titleEditText.setAlpha(0.6f);
            labelTitle.setAlpha(0.6f);
        }
        if (focusedField != descriptionEditText) {
            descriptionEditText.setAlpha(0.6f);
            labelDescription.setAlpha(0.6f);
        }
        if (focusedField != categoryEditText) {
            categoryEditText.setAlpha(0.6f);
            labelCategory.setAlpha(0.6f);
        }
    }

    /**
     * Restores all fields to full opacity (100%).
     */
    private void restoreFieldOpacity() {
        titleEditText.setAlpha(1f);
        descriptionEditText.setAlpha(1f);
        categoryEditText.setAlpha(1f);
        labelTitle.setAlpha(1f);
        labelDescription.setAlpha(1f);
        labelCategory.setAlpha(1f);
    }

    /**
     * Provides haptic feedback when user interacts with UI.
     * Creates a subtle "tap" sensation on compatible devices.
     * Uses view-based haptic feedback (no permission required) with Vibrator fallback.
     *
     * @param view the view triggering the haptic feedback
     */
    private void hapticFeedback(android.view.View view) {
        // Primary method: Use view's built-in haptic feedback (works on most modern Android versions)
        if (view != null) {
            view.performHapticFeedback(android.view.HapticFeedbackConstants.CONFIRM);
        }
        
        // Fallback: Use Vibrator service for deeper haptic control (requires VIBRATE permission)
        if (vibrator != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    vibrator.vibrate(VibrationEffect.createPredefined(
                            VibrationEffect.EFFECT_TICK));
                } else {
                    vibrator.vibrate(20);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Sets up button click listeners.
     */
    private void setupButtonListeners() {
        captureImageButton.setOnClickListener(v -> {
            hapticFeedback(v);
            captureImageFromCamera();
        });
        
        selectGalleryButton.setOnClickListener(v -> {
            hapticFeedback(v);
            selectImageFromGallery();
        });
        
        saveNoteButton.setOnClickListener(v -> {
            hapticFeedback(v);
            springAnimateButton(v);
            saveNote();
        });
        
        viewNotesButton.setOnClickListener(v -> {
            hapticFeedback(v);
            viewNotes();
        });
        
        if (removeMediaButton != null) {
            removeMediaButton.setOnClickListener(v -> {
                hapticFeedback(v);
                clearImagePreview();
            });
        }
    }
    
    /**
     * Applies spring animation to button on press.
     * Creates visual feedback with scale shrinking.
     *
     * @param button the button to animate
     */
    private void springAnimateButton(android.view.View button) {
        button.setScaleX(0.95f);
        button.setScaleY(0.95f);
        button.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(150)
                .setInterpolator(new FastOutSlowInInterpolator())
                .start();
    }
    
    /**
     * Clears the image preview and shows the empty state.
     */
    private void clearImagePreview() {
        imagePreview.setImageBitmap(null);
        imagePreview.setVisibility(android.view.View.GONE);
        mediaPlusIcon.setVisibility(android.view.View.GONE);
        if (mediaEmptyState != null) {
            mediaEmptyState.setAlpha(1f);
            mediaEmptyState.setVisibility(android.view.View.VISIBLE);
        }
        if (removeMediaButton != null) {
            removeMediaButton.setVisibility(android.view.View.GONE);
        }
        currentImagePath = null;
    }

    /**
     * Launches camera intent to capture image.
     */
    private void captureImageFromCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cameraLauncher.launch(cameraIntent);
        } else {
            Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Launches gallery intent to select image.
     */
    private void selectImageFromGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(galleryIntent);
    }

    /**
     * Saves the captured/selected image to file system.
     *
     * @param bitmap the bitmap to save
     * @return the file path where image is saved
     */
    private String saveImageToFile(Bitmap bitmap) {
        try {
            File imagesDir = new File(getFilesDir(), "notes_images");
            if (!imagesDir.exists()) {
                imagesDir.mkdirs();
            }

            long timestamp = System.currentTimeMillis();
            File imageFile = new File(imagesDir, "image_" + timestamp + ".jpg");

            FileOutputStream fos = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.close();

            // Hide the plus icon when image is loaded
            mediaPlusIcon.animate().alpha(0f).setDuration(200).start();
            mediaPlusIcon.setClickable(false);

            return imageFile.getAbsolutePath();
        } catch (Exception e) {
            Toast.makeText(this, "Error saving image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Saves a new note to the database.
     */
    private void saveNote() {
        String title = titleEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();
        String category = categoryEditText.getText().toString().trim();

        // Validate input
        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(category)) {
            Toast.makeText(this, "Please enter a category", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get current date
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        String date = sdf.format(new Date());

        // Create note object
        Note note = new Note(title, description, currentImagePath, date, category);

        // Insert into database
        long result = notesDB.insertNote(note);

        if (result != -1) {
            Toast.makeText(this, "Note saved successfully!", Toast.LENGTH_SHORT).show();
            clearInputs();
            // Show a quick notification to confirm save
            NotificationHelper.showNoteSavedNotification(this, "Reminder", "Check your notes and stay prepared: \"" + title + "\"");
        } else {
            Toast.makeText(this, "Error saving note", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Displays image with spring animation and hides empty state.
     * Creates smooth expansion effect when image loads.
     *
     * @param bitmap the image bitmap to display
     */
    private void displayImageWithAnimation(Bitmap bitmap) {
        imagePreview.setImageBitmap(bitmap);
        displayImageContainerWithAnimation();
    }

    /**
     * Animates the image container and hides the empty state.
     * Uses spring-like animation for "pop" effect.
     */
    private void displayImageContainerWithAnimation() {
        // Hide empty state with fade
        if (mediaEmptyState != null) {
            mediaEmptyState.animate()
                    .alpha(0f)
                    .setDuration(200)
                    .withEndAction(() -> mediaEmptyState.setVisibility(android.view.View.GONE))
                    .start();
        }

        // Show image with scale animation
        if (imagePreview != null) {
            imagePreview.setAlpha(0f);
            imagePreview.setVisibility(android.view.View.VISIBLE);
            imagePreview.setScaleX(0.95f);
            imagePreview.setScaleY(0.95f);
            imagePreview.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(300)
                    .setInterpolator(new FastOutSlowInInterpolator())
                    .start();
        }

        // Hide media plus icon
        if (mediaPlusIcon != null) {
            mediaPlusIcon.setVisibility(android.view.View.GONE);
        }
        
        // Show remove media button
        if (removeMediaButton != null) {
            removeMediaButton.setAlpha(0f);
            removeMediaButton.setVisibility(android.view.View.VISIBLE);
            removeMediaButton.animate()
                    .alpha(0.5f)
                    .setDuration(300)
                    .start();
        }
    }

    /**
     * Clears all input fields and resets to default state.
     */
    private void clearInputs() {
        titleEditText.setText("");
        descriptionEditText.setText("");
        categoryEditText.setText("");
        imagePreview.setImageBitmap(null);
        imagePreview.setVisibility(android.view.View.GONE);
        mediaPlusIcon.setVisibility(android.view.View.GONE);
        if (mediaEmptyState != null) {
            mediaEmptyState.setAlpha(1f);
            mediaEmptyState.setVisibility(android.view.View.VISIBLE);
        }
        currentImagePath = null;
        restoreFieldOpacity();
    }

    /**
     * Opens the notes list activity.
     */
    private void viewNotes() {
        Intent intent = new Intent(MainActivity.this, NotesListActivity.class);
        startActivity(intent);
    }

    /**
     * Called when shake is detected by accelerometer sensor.
     * Refreshes notes list or shows toast.
     */
    @Override
    public void onShakeDetected() {
        runOnUiThread(() -> {
            Toast.makeText(MainActivity.this, "Device motion detected", Toast.LENGTH_SHORT).show();
            // Could also refresh notes list here
            viewNotes();
        });
    }

    /**
     * Called when the activity is resumed.
     * Registers sensor listener for shake detection.
     */
    @Override
    protected void onResume() {
        super.onResume();
        if (shakeSensorManager != null) {
            shakeSensorManager.startListening();
        }
    }

    /**
     * Called when the activity is paused.
     * Unregisters sensor listener.
     */
    @Override
    protected void onPause() {
        super.onPause();
        if (shakeSensorManager != null) {
            shakeSensorManager.stopListening();
        }
    }

    /**
     * Called when the activity is destroyed.
     * Closes database connection.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (notesDB != null) {
            notesDB.close();
        }
    }
}

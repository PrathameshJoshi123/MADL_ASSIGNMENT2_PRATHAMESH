package com.example.myapplication.ui;

import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.R;
import com.example.myapplication.db.Note;
import com.example.myapplication.db.NotesDatabase;
import com.google.android.material.button.MaterialButton;

import java.io.File;

/**
 * NoteDetailActivity - Displays full details of a single note.
 * Shows the note's title, description, image, category, and date.
 * Allows users to edit, delete, or go back to the notes list.
 */
public class NoteDetailActivity extends AppCompatActivity {

    private Note currentNote;
    private NotesDatabase notesDB;

    // UI Components
    private ImageView noteDetailImage;
    private TextView noteDetailTitle;
    private TextView noteDetailDescription;
    private TextView noteDetailCategory;
    private TextView noteDetailDate;
    private MaterialButton editButton;
    private MaterialButton deleteButton;
    private MaterialButton backButton;

    /**
     * Called when the activity is created.
     * Retrieves note data from intent and displays it.
     *
     * @param savedInstanceState the saved instance state
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_detail);

        // Apply system bar padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_detail), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize database
        notesDB = new NotesDatabase(this);

        // Initialize UI components
        initializeViews();

        // Get note data from intent
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("note")) {
            currentNote = (Note) intent.getSerializableExtra("note");

            if (currentNote != null) {
                displayNoteDetails();
            } else {
                Toast.makeText(this, "Error loading note", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Toast.makeText(this, "Note data not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Set toolbar title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Note Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    /**
     * Initializes all UI view references.
     */
    private void initializeViews() {
        noteDetailImage = findViewById(R.id.note_detail_image);
        noteDetailTitle = findViewById(R.id.note_detail_title);
        noteDetailDescription = findViewById(R.id.note_detail_description);
        noteDetailCategory = findViewById(R.id.note_detail_category);
        noteDetailDate = findViewById(R.id.note_detail_date);
        editButton = findViewById(R.id.btn_edit_note);
        deleteButton = findViewById(R.id.btn_delete_note);
        backButton = findViewById(R.id.btn_back);

        // Setup button listeners
        editButton.setOnClickListener(v -> editNote());
        deleteButton.setOnClickListener(v -> deleteNote());
        backButton.setOnClickListener(v -> navigateBack());
    }

    /**
     * Displays all note details in the UI.
     * Loads and displays the image, sets text fields, and styles the category.
     */
    private void displayNoteDetails() {
        // Display title
        noteDetailTitle.setText(currentNote.getTitle());

        // Display description (full text, not truncated)
        String description = currentNote.getDescription();
        if (description == null || description.isEmpty()) {
            noteDetailDescription.setText("No description provided");
            noteDetailDescription.setAlpha(0.5f);
        } else {
            noteDetailDescription.setText(description);
        }

        // Display date
        noteDetailDate.setText("Date: " + currentNote.getDate());

        // Display and style category
        String category = currentNote.getCategory();
        if (category != null && !category.isEmpty()) {
            noteDetailCategory.setText(category);
            applyCategoryStyle(category);
        } else {
            noteDetailCategory.setText("Uncategorized");
            noteDetailCategory.setBackgroundResource(R.drawable.edit_text_background);
        }

        // Load and display image
        loadNoteImage();
    }

    /**
     * Loads the note's image from file path and displays it.
     * Shows a placeholder if no image is available.
     */
    private void loadNoteImage() {
        String imagePath = currentNote.getImagePath();

        if (imagePath != null && !imagePath.isEmpty()) {
            File imageFile = new File(imagePath);

            if (imageFile.exists()) {
                try {
                    noteDetailImage.setImageBitmap(
                            BitmapFactory.decodeFile(imageFile.getAbsolutePath())
                    );
                } catch (Exception e) {
                    Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
                    noteDetailImage.setImageResource(R.drawable.ic_launcher_background);
                }
            } else {
                // Image file doesn't exist
                noteDetailImage.setImageResource(R.drawable.ic_launcher_background);
            }
        } else {
            // No image path set
            noteDetailImage.setImageResource(R.drawable.ic_launcher_background);
        }
    }

    /**
     * Applies Material Design 3 styling to category chip based on category name.
     *
     * @param category the category name
     */
    private void applyCategoryStyle(String category) {
        switch (category.toLowerCase()) {
            case "work":
                noteDetailCategory.setBackgroundResource(R.drawable.chip_work);
                break;
            case "college":
                noteDetailCategory.setBackgroundResource(R.drawable.chip_college);
                break;
            case "personal":
                noteDetailCategory.setBackgroundResource(R.drawable.chip_personal);
                break;
            case "ideas":
                noteDetailCategory.setBackgroundResource(R.drawable.chip_ideas);
                break;
            default:
                noteDetailCategory.setBackgroundResource(R.drawable.edit_text_background);
        }
    }

    /**
     * Handles edit button click.
     * Could launch MainActivity with note data for editing.
     */
    private void editNote() {
        // Future implementation: Launch MainActivity with note data to edit
        Intent editIntent = new Intent(this, MainActivity.class);
        editIntent.putExtra("note_to_edit", currentNote);
        startActivity(editIntent);
        finish();
    }

    /**
     * Handles delete button click.
     * Deletes the note from database and navigates back.
     */
    private void deleteNote() {
        int result = notesDB.deleteNote(currentNote.getId());

        if (result > 0) {
            Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Error deleting note", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Navigates back to the notes list.
     */
    private void navigateBack() {
        finish();
    }

    /**
     * Handles the back button in the action bar.
     */
    @Override
    public boolean onSupportNavigateUp() {
        navigateBack();
        return true;
    }
}

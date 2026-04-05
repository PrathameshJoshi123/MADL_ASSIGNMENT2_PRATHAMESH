package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.NotesAdapter;
import com.example.myapplication.db.Note;
import com.example.myapplication.db.NotesDatabase;

import java.util.List;

/**
 * NotesListActivity - Displays all saved notes in a RecyclerView.
 * Shows note title, description, category, date, and thumbnail image.
 * Allows users to delete notes.
 */
public class NotesListActivity extends AppCompatActivity implements NotesAdapter.OnNoteClickListener {

    private RecyclerView notesRecyclerView;
    private NotesAdapter notesAdapter;
    private NotesDatabase notesDB;
    private List<Note> notesList;

    /**
     * Called when the activity is created.
     * Initializes the RecyclerView and loads notes from database.
     *
     * @param savedInstanceState the saved instance state
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes_list);

        // Apply system bar padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize database
        notesDB = new NotesDatabase(this);

        // Initialize RecyclerView with 2-column grid layout (Mosaic Gallery)
        notesRecyclerView = findViewById(R.id.notes_recycler_view);
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 2);
        notesRecyclerView.setLayoutManager(gridLayoutManager);

        // Load notes and setup adapter
        loadNotes();

        // Set title
        setTitle("My Notes");
    }

    /**
     * Loads all notes from database and displays them in RecyclerView.
     */
    private void loadNotes() {
        notesList = notesDB.getAllNotes();

        if (notesList.isEmpty()) {
            Toast.makeText(this, "No notes found", Toast.LENGTH_SHORT).show();
        }

        notesAdapter = new NotesAdapter(notesList, this);
        notesRecyclerView.setAdapter(notesAdapter);
    }

    /**
     * Called when a note item is clicked.
     * Launches NoteDetailActivity to display full note details.
     *
     * @param note the note that was clicked
     * @param position the position of the note in the list
     */
    @Override
    public void onNoteClick(Note note, int position) {
        // Launch NoteDetailActivity with the selected note
        Intent detailIntent = new Intent(this, NoteDetailActivity.class);
        detailIntent.putExtra("note", note);
        startActivity(detailIntent);
    }

    /**
     * Called when delete button is clicked on a note.
     * Removes the note from database and updates adapter.
     *
     * @param note the note to delete
     * @param position the position of the note in the list
     */
    @Override
    public void onNoteDelete(Note note, int position) {
        int result = notesDB.deleteNote(note.getId());
        if (result > 0) {
            notesAdapter.removeNote(position);
            Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error deleting note", Toast.LENGTH_SHORT).show();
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

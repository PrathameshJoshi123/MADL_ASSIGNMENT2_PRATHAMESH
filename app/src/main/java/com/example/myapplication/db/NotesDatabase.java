package com.example.myapplication.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * SQLiteOpenHelper subclass for managing the Notes database.
 * Handles database creation, upgrades, and CRUD operations for notes.
 * Database Name: NotesDB_23
 * Table Name: notes_23
 */
public class NotesDatabase extends SQLiteOpenHelper {

    /**
     * Constructor for NotesDatabase.
     *
     * @param context the application context
     */
    public NotesDatabase(Context context) {
        super(context, NotesContract.DATABASE_NAME, null, NotesContract.DATABASE_VERSION);
    }

    /**
     * Called when the database is being created for the first time.
     * Creates the notes table with all required columns.
     *
     * @param db the database instance
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(NotesContract.NotesEntry.SQL_CREATE_ENTRIES);
    }

    /**
     * Called when the database needs to be upgraded.
     * Handles schema modifications when the database version changes.
     *
     * @param db the database instance
     * @param oldVersion the old database version
     * @param newVersion the new database version
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // For version 1, we delete and recreate the table
        db.execSQL(NotesContract.NotesEntry.SQL_DELETE_ENTRIES);
        onCreate(db);
    }

    /**
     * Inserts a new note into the database.
     *
     * @param note the Note object to insert
     * @return the row ID of the newly inserted note, or -1 on error
     */
    public long insertNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(NotesContract.NotesEntry.COLUMN_TITLE, note.getTitle());
        values.put(NotesContract.NotesEntry.COLUMN_DESCRIPTION, note.getDescription());
        values.put(NotesContract.NotesEntry.COLUMN_IMAGE_PATH, note.getImagePath());
        values.put(NotesContract.NotesEntry.COLUMN_DATE, note.getDate());
        values.put(NotesContract.NotesEntry.COLUMN_CATEGORY, note.getCategory());

        long result = db.insert(NotesContract.NotesEntry.TABLE_NAME, null, values);
        db.close();
        return result;
    }

    /**
     * Retrieves all notes from the database.
     *
     * @return a list of all Note objects in the database
     */
    public List<Note> getAllNotes() {
        List<Note> noteList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                NotesContract.NotesEntry.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                NotesContract.NotesEntry.COLUMN_DATE + " DESC"
        );

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(NotesContract.NotesEntry.COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(NotesContract.NotesEntry.COLUMN_TITLE));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(NotesContract.NotesEntry.COLUMN_DESCRIPTION));
                String imagePath = cursor.getString(cursor.getColumnIndexOrThrow(NotesContract.NotesEntry.COLUMN_IMAGE_PATH));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(NotesContract.NotesEntry.COLUMN_DATE));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(NotesContract.NotesEntry.COLUMN_CATEGORY));

                Note note = new Note(id, title, description, imagePath, date, category);
                noteList.add(note);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return noteList;
    }

    /**
     * Retrieves a specific note by its ID.
     *
     * @param id the ID of the note to retrieve
     * @return the Note object if found, null otherwise
     */
    public Note getNoteById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                NotesContract.NotesEntry.TABLE_NAME,
                null,
                NotesContract.NotesEntry.COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );

        Note note = null;
        if (cursor.moveToFirst()) {
            long noteId = cursor.getLong(cursor.getColumnIndexOrThrow(NotesContract.NotesEntry.COLUMN_ID));
            String title = cursor.getString(cursor.getColumnIndexOrThrow(NotesContract.NotesEntry.COLUMN_TITLE));
            String description = cursor.getString(cursor.getColumnIndexOrThrow(NotesContract.NotesEntry.COLUMN_DESCRIPTION));
            String imagePath = cursor.getString(cursor.getColumnIndexOrThrow(NotesContract.NotesEntry.COLUMN_IMAGE_PATH));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(NotesContract.NotesEntry.COLUMN_DATE));
            String category = cursor.getString(cursor.getColumnIndexOrThrow(NotesContract.NotesEntry.COLUMN_CATEGORY));

            note = new Note(noteId, title, description, imagePath, date, category);
        }

        cursor.close();
        db.close();
        return note;
    }

    /**
     * Updates an existing note in the database.
     *
     * @param note the Note object with updated values
     * @return the number of rows affected
     */
    public int updateNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(NotesContract.NotesEntry.COLUMN_TITLE, note.getTitle());
        values.put(NotesContract.NotesEntry.COLUMN_DESCRIPTION, note.getDescription());
        values.put(NotesContract.NotesEntry.COLUMN_IMAGE_PATH, note.getImagePath());
        values.put(NotesContract.NotesEntry.COLUMN_DATE, note.getDate());
        values.put(NotesContract.NotesEntry.COLUMN_CATEGORY, note.getCategory());

        int result = db.update(
                NotesContract.NotesEntry.TABLE_NAME,
                values,
                NotesContract.NotesEntry.COLUMN_ID + " = ?",
                new String[]{String.valueOf(note.getId())}
        );

        db.close();
        return result;
    }

    /**
     * Deletes a note from the database by its ID.
     *
     * @param id the ID of the note to delete
     * @return the number of rows affected
     */
    public int deleteNote(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(
                NotesContract.NotesEntry.TABLE_NAME,
                NotesContract.NotesEntry.COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
        db.close();
        return result;
    }

    /**
     * Gets the count of total notes in the database.
     *
     * @return the number of notes
     */
    public int getNotesCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT (*) FROM " + NotesContract.NotesEntry.TABLE_NAME, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    /**
     * Gets a summary string of notes for use in notifications.
     *
     * @return a summary string including note count
     */
    public String getNoteSummary() {
        int count = getNotesCount();
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        String currentDate = sdf.format(new Date());
        return "You have " + count + " notes. Last checked: " + currentDate;
    }
}

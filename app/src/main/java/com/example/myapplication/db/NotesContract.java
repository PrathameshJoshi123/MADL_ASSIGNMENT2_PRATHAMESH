package com.example.myapplication.db;

import android.provider.BaseColumns;

/**
 * Contract class defining the database schema for the Notes application.
 * Contains constants for table and column names used in SQLite database.
 */
public class NotesContract {

    // Database configuration
    public static final String DATABASE_NAME = "NotesDB_23";
    public static final int DATABASE_VERSION = 1;

    /**
     * Inner class defining the notes table structure and column names.
     */
    public static class NotesEntry implements BaseColumns {
        // Table name
        public static final String TABLE_NAME = "notes_23";

        // Column names
        public static final String COLUMN_TITLE = "title";
        public static final String COLUMN_DESCRIPTION = "description";
        public static final String COLUMN_IMAGE_PATH = "image_path";
        public static final String COLUMN_DATE = "date";
        public static final String COLUMN_CATEGORY = "category";
        public static final String COLUMN_ID = "_id";

        // SQL statement to create the table
        public static final String SQL_CREATE_ENTRIES =
                "CREATE TABLE " + TABLE_NAME + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_TITLE + " TEXT NOT NULL," +
                COLUMN_DESCRIPTION + " TEXT," +
                COLUMN_IMAGE_PATH + " TEXT," +
                COLUMN_DATE + " TEXT," +
                COLUMN_CATEGORY + " TEXT)";

        // SQL statement to delete the table
        public static final String SQL_DELETE_ENTRIES =
                "DROP TABLE IF EXISTS " + TABLE_NAME;
    }
}

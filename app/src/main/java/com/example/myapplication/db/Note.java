package com.example.myapplication.db;

import java.io.Serializable;

/**
 * Model class representing a Note object.
 * Contains all relevant fields for a note including title, description, image path, date, and category.
 */
public class Note implements Serializable {
    private long id;
    private String title;
    private String description;
    private String imagePath;
    private String date;
    private String category;

    /**
     * Constructor for creating a new Note.
     *
     * @param id the unique identifier for the note
     * @param title the title of the note
     * @param description the detailed description of the note
     * @param imagePath the file path to the associated image
     * @param date the date when the note was created/modified
     * @param category the category/classification of the note
     */
    public Note(long id, String title, String description, String imagePath, String date, String category) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.imagePath = imagePath;
        this.date = date;
        this.category = category;
    }

    /**
     * Constructor for creating a new Note without ID (used for new notes).
     */
    public Note(String title, String description, String imagePath, String date, String category) {
        this.title = title;
        this.description = description;
        this.imagePath = imagePath;
        this.date = date;
        this.category = category;
    }

    // Getters
    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getDate() {
        return date;
    }

    public String getCategory() {
        return category;
    }

    // Setters
    public void setId(long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    @Override
    public String toString() {
        return "Note{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", imagePath='" + imagePath + '\'' +
                ", date='" + date + '\'' +
                ", category='" + category + '\'' +
                '}';
    }
}

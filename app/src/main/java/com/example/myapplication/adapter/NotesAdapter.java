package com.example.myapplication.adapter;

import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.db.Note;

import java.io.File;
import java.util.List;

/**
 * RecyclerView Adapter for displaying notes in a list.
 * Shows note title, description, category, date, and thumbnail image.
 */
public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

    private List<Note> notesList;
    private OnNoteClickListener clickListener;

    /**
     * Interface for note item click events.
     */
    public interface OnNoteClickListener {
        /**
         * Called when a note item is clicked.
         *
         * @param note the note that was clicked
         * @param position the position of the note in the list
         */
        void onNoteClick(Note note, int position);

        /**
         * Called when delete button is clicked on a note.
         *
         * @param note the note to delete
         * @param position the position of the note in the list
         */
        void onNoteDelete(Note note, int position);
    }

    /**
     * Constructor for NotesAdapter.
     *
     * @param notesList the list of notes to display
     * @param clickListener the click listener for note interactions
     */
    public NotesAdapter(List<Note> notesList, OnNoteClickListener clickListener) {
        this.notesList = notesList;
        this.clickListener = clickListener;
    }

    /**
     * ViewHolder class for note items.
     */
    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView titleView;
        TextView descriptionView;
        TextView categoryView;
        TextView dateView;
        ImageView thumbnailView;
        ImageView deleteButton;

        /**
         * Constructor for NoteViewHolder.
         *
         * @param itemView the view for a note item
         */
        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            titleView = itemView.findViewById(R.id.note_title);
            descriptionView = itemView.findViewById(R.id.note_description);
            categoryView = itemView.findViewById(R.id.note_category);
            dateView = itemView.findViewById(R.id.note_date);
            // layout uses `note_header_image` for the note image
            thumbnailView = itemView.findViewById(R.id.note_header_image);
            deleteButton = itemView.findViewById(R.id.delete_button);
        }
    }

    /**
     * Creates a new ViewHolder when needed.
     *
     * @param parent the parent ViewGroup
     * @param viewType the view type
     * @return a new NoteViewHolder
     */
    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_note, parent, false);
        return new NoteViewHolder(view);
    }

    /**
     * Binds data to a ViewHolder.
     *
     * @param holder the ViewHolder
     * @param position the position of the item
     */
    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notesList.get(position);

        holder.titleView.setText(note.getTitle());
        holder.descriptionView.setText(note.getDescription());
        holder.categoryView.setText("Category: " + note.getCategory());
        holder.dateView.setText("Date: " + note.getDate());

        // Load thumbnail image if present
        if (note.getImagePath() != null && !note.getImagePath().isEmpty()) {
            File imgFile = new File(note.getImagePath());
            if (imgFile.exists()) {
                holder.thumbnailView.setImageBitmap(
                        BitmapFactory.decodeFile(imgFile.getAbsolutePath())
                );
            }
        }

        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onNoteClick(note, position);
            }
        });

        holder.deleteButton.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onNoteDelete(note, position);
            }
        });
    }

    /**
     * Returns the total number of items.
     *
     * @return the number of notes
     */
    @Override
    public int getItemCount() {
        return notesList.size();
    }

    /**
     * Updates the notes list.
     *
     * @param newList the new list of notes
     */
    public void updateNotes(List<Note> newList) {
        this.notesList = newList;
        notifyDataSetChanged();
    }

    /**
     * Removes a note from the list.
     *
     * @param position the position of the note to remove
     */
    public void removeNote(int position) {
        notesList.remove(position);
        notifyItemRemoved(position);
    }
}

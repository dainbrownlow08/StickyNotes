package com.stickynotes.ui;

import com.stickynotes.model.Note;
import com.stickynotes.storage.NoteRepository;

import java.util.ArrayList;
import java.util.List;

public class NoteManager {
    private final NoteRepository repository;
    private final List<StickyNoteWindow> windows;

    public NoteManager(NoteRepository repository) {
        this.repository = repository;
        this.windows = new ArrayList<>();
    }

    public void loadAndDisplayNotes() {
        List<Note> notes = repository.loadAllNotes();
        if (notes.isEmpty()) {
            createNewNote();
        } else {
            for (Note note : notes) {
                displayNote(note);
            }
        }
    }

    public void createNewNote() {
        Note note = repository.createNote();
        if (!windows.isEmpty()) {
            StickyNoteWindow lastWindow = windows.get(windows.size() - 1);
            note.setX(lastWindow.getX() + 30);
            note.setY(lastWindow.getY() + 30);
            repository.saveNote(note);
        }
        displayNote(note);
    }

    private void displayNote(Note note) {
        StickyNoteWindow window = new StickyNoteWindow(note, repository, this);
        windows.add(window);
        window.setVisible(true);
    }

    public void removeWindow(StickyNoteWindow window) {
        windows.remove(window);
        if (windows.isEmpty()) {
            System.exit(0);
        }
    }

    public void showAllNotes() {
        for (StickyNoteWindow window : windows) {
            window.setVisible(true);
            window.toFront();
        }
    }

    public void hideAllNotes() {
        for (StickyNoteWindow window : windows) {
            window.setVisible(false);
        }
    }

    public int getNoteCount() { return windows.size(); }
    public NoteRepository getRepository() { return repository; }
}

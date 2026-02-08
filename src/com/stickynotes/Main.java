package com.stickynotes;

import com.stickynotes.storage.NoteRepository;
import com.stickynotes.ui.NoteManager;
import com.stickynotes.ui.SystemTrayManager;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Use default
        }

        SwingUtilities.invokeLater(() -> {
            NoteRepository repository = new NoteRepository();
            NoteManager noteManager = new NoteManager(repository);
            SystemTrayManager trayManager = new SystemTrayManager(noteManager);
            trayManager.initialize();
            noteManager.loadAndDisplayNotes();
        });
    }
}

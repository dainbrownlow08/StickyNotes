package com.stickynotes.storage;

import com.stickynotes.model.Note;

import java.awt.Color;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class NoteRepository {
    private final Path storageDir;
    private static final String META_PREFIX = "##META:";

    public NoteRepository() {
        String userHome = System.getProperty("user.home");
        this.storageDir = Paths.get(userHome, ".stickynotes");
        ensureStorageDirectoryExists();
    }

    private void ensureStorageDirectoryExists() {
        try {
            if (!Files.exists(storageDir)) {
                Files.createDirectories(storageDir);
            }
        } catch (IOException e) {
            System.err.println("Failed to create storage directory: " + e.getMessage());
        }
    }

    public List<Note> loadAllNotes() {
        List<Note> notes = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(storageDir, "*.txt")) {
            for (Path file : stream) {
                Note note = loadNote(file);
                if (note != null) {
                    notes.add(note);
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to load notes: " + e.getMessage());
        }
        return notes;
    }

    private Note loadNote(Path file) {
        try {
            List<String> lines = Files.readAllLines(file);
            if (lines.isEmpty()) return null;

            String fileName = file.getFileName().toString();
            String id = fileName.substring(0, fileName.length() - 4);

            String firstLine = lines.get(0);
            int x = 100, y = 100, width = 250, height = 200;
            Color color = new Color(255, 255, 153);

            if (firstLine.startsWith(META_PREFIX)) {
                String metaData = firstLine.substring(META_PREFIX.length());
                String[] parts = metaData.split(",");
                if (parts.length >= 5) {
                    x = Integer.parseInt(parts[0].trim());
                    y = Integer.parseInt(parts[1].trim());
                    width = Integer.parseInt(parts[2].trim());
                    height = Integer.parseInt(parts[3].trim());
                    color = Color.decode(parts[4].trim());
                }
                StringBuilder content = new StringBuilder();
                for (int i = 1; i < lines.size(); i++) {
                    if (i > 1) content.append("\n");
                    content.append(lines.get(i));
                }
                return new Note(id, content.toString(), x, y, width, height, color);
            } else {
                String content = String.join("\n", lines);
                return new Note(id, content, x, y, width, height, color);
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Failed to load note from " + file + ": " + e.getMessage());
            return null;
        }
    }

    public void saveNote(Note note) {
        Path filePath = storageDir.resolve(note.getFileName());
        String colorHex = String.format("#%06X", note.getColor().getRGB() & 0xFFFFFF);
        String metaLine = META_PREFIX + note.getX() + "," + note.getY() + "," +
                note.getWidth() + "," + note.getHeight() + "," + colorHex;

        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write(metaLine);
            writer.newLine();
            writer.write(note.getContent());
        } catch (IOException e) {
            System.err.println("Failed to save note: " + e.getMessage());
        }
    }

    public void deleteNote(Note note) {
        Path filePath = storageDir.resolve(note.getFileName());
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            System.err.println("Failed to delete note: " + e.getMessage());
        }
    }

    public Note createNote() {
        Note note = new Note();
        saveNote(note);
        return note;
    }

    public Path getStorageDir() {
        return storageDir;
    }
}

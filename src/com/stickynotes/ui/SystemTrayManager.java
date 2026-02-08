package com.stickynotes.ui;

import java.awt.*;
import java.awt.image.BufferedImage;

public class SystemTrayManager {
    private final NoteManager noteManager;
    private TrayIcon trayIcon;

    public SystemTrayManager(NoteManager noteManager) {
        this.noteManager = noteManager;
    }

    public boolean initialize() {
        if (!SystemTray.isSupported()) {
            return false;
        }

        Image icon = createTrayIcon();
        PopupMenu popup = createPopupMenu();
        trayIcon = new TrayIcon(icon, "Sticky Notes", popup);
        trayIcon.setImageAutoSize(true);
        trayIcon.addActionListener(e -> noteManager.showAllNotes());

        try {
            SystemTray.getSystemTray().add(trayIcon);
            return true;
        } catch (AWTException e) {
            return false;
        }
    }

    private Image createTrayIcon() {
        int size = 16;
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(255, 255, 153));
        g.fillRoundRect(1, 1, size - 2, size - 2, 3, 3);
        g.setColor(new Color(200, 200, 100));
        g.drawRoundRect(1, 1, size - 3, size - 3, 3, 3);
        g.setColor(new Color(150, 150, 100));
        g.drawLine(4, 5, 11, 5);
        g.drawLine(4, 8, 10, 8);
        g.drawLine(4, 11, 8, 11);
        g.dispose();
        return image;
    }

    private PopupMenu createPopupMenu() {
        PopupMenu popup = new PopupMenu();

        MenuItem newNoteItem = new MenuItem("New Note");
        newNoteItem.addActionListener(e -> noteManager.createNewNote());
        popup.add(newNoteItem);

        MenuItem showAllItem = new MenuItem("Show All Notes");
        showAllItem.addActionListener(e -> noteManager.showAllNotes());
        popup.add(showAllItem);

        MenuItem hideAllItem = new MenuItem("Hide All Notes");
        hideAllItem.addActionListener(e -> noteManager.hideAllNotes());
        popup.add(hideAllItem);

        popup.addSeparator();

        MenuItem openFolderItem = new MenuItem("Open Notes Folder");
        openFolderItem.addActionListener(e -> {
            try {
                Desktop.getDesktop().open(noteManager.getRepository().getStorageDir().toFile());
            } catch (Exception ex) {
                System.err.println("Failed to open folder: " + ex.getMessage());
            }
        });
        popup.add(openFolderItem);

        popup.addSeparator();

        MenuItem exitItem = new MenuItem("Exit");
        exitItem.addActionListener(e -> {
            SystemTray.getSystemTray().remove(trayIcon);
            System.exit(0);
        });
        popup.add(exitItem);

        return popup;
    }
}

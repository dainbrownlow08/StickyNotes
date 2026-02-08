package com.stickynotes.ui;

import com.stickynotes.model.Note;
import com.stickynotes.storage.NoteRepository;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Line2D;

public class StickyNoteWindow extends JFrame {
    private final Note note;
    private final NoteRepository repository;
    private final NoteManager noteManager;
    private final JTextArea textArea;
    private Timer saveTimer;
    private Point dragOffset;

    private static final int TITLE_BAR_HEIGHT = 25;
    private static final int RESIZE_MARGIN = 6;
    private static final int MIN_WIDTH = 150;
    private static final int MIN_HEIGHT = 100;

    private static final int RESIZE_NONE = 0;
    private static final int RESIZE_N = 1;
    private static final int RESIZE_S = 2;
    private static final int RESIZE_E = 4;
    private static final int RESIZE_W = 8;

    private int resizeDirection = RESIZE_NONE;
    private Point resizeStartPoint;
    private Rectangle resizeStartBounds;

    public StickyNoteWindow(Note note, NoteRepository repository, NoteManager noteManager) {
        this.note = note;
        this.repository = repository;
        this.noteManager = noteManager;

        setUndecorated(true);
        setSize(note.getWidth(), note.getHeight());
        setLocation(note.getX(), note.getY());
        setType(Type.UTILITY);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        addWindowFocusListener(new WindowFocusListener() {
            public void windowGainedFocus(WindowEvent e) { toFront(); }
            public void windowLostFocus(WindowEvent e) {}
        });

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        mainPanel.setBackground(note.getColor());

        JPanel titleBar = createTitleBar();
        mainPanel.add(titleBar, BorderLayout.NORTH);

        textArea = new JTextArea(note.getContent());
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setBackground(note.getColor());
        textArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        textArea.setBorder(BorderFactory.createEmptyBorder(5, 8, 8, 8));

        setupAutoSave();

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(null);
        scrollPane.setBackground(note.getColor());
        scrollPane.getViewport().setBackground(note.getColor());
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        setContentPane(mainPanel);
        setupEdgeResizing();

        addComponentListener(new ComponentAdapter() {
            public void componentMoved(ComponentEvent e) {
                note.setX(getX());
                note.setY(getY());
                scheduleSave();
            }
            public void componentResized(ComponentEvent e) {
                note.setWidth(getWidth());
                note.setHeight(getHeight());
                scheduleSave();
            }
        });
    }

    private void setupEdgeResizing() {
        JPanel glassPane = new JPanel() {
            protected void paintComponent(Graphics g) {}
        };
        glassPane.setOpaque(false);
        glassPane.setLayout(null);
        setGlassPane(glassPane);
        glassPane.setVisible(true);

        glassPane.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                int dir = getResizeDirection(e.getPoint());
                if (dir != RESIZE_NONE) {
                    resizeDirection = dir;
                    resizeStartPoint = e.getLocationOnScreen();
                    resizeStartBounds = getBounds();
                } else {
                    redispatchToContent(e);
                }
            }
            public void mouseReleased(MouseEvent e) {
                if (resizeDirection != RESIZE_NONE) {
                    resizeDirection = RESIZE_NONE;
                    resizeStartPoint = null;
                    resizeStartBounds = null;
                } else {
                    redispatchToContent(e);
                }
            }
            public void mouseClicked(MouseEvent e) { redispatchToContent(e); }
        });

        glassPane.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                int dir = getResizeDirection(e.getPoint());
                glassPane.setCursor(getCursorForDirection(dir));
                if (dir == RESIZE_NONE) redispatchToContent(e);
            }
            public void mouseDragged(MouseEvent e) {
                if (resizeDirection != RESIZE_NONE && resizeStartPoint != null) {
                    performResize(e.getLocationOnScreen());
                } else {
                    redispatchToContent(e);
                }
            }
        });
    }

    private int getResizeDirection(Point p) {
        int dir = RESIZE_NONE;
        if (p.x < RESIZE_MARGIN) dir |= RESIZE_W;
        if (p.x > getWidth() - RESIZE_MARGIN) dir |= RESIZE_E;
        if (p.y < RESIZE_MARGIN) dir |= RESIZE_N;
        if (p.y > getHeight() - RESIZE_MARGIN) dir |= RESIZE_S;
        return dir;
    }

    private Cursor getCursorForDirection(int dir) {
        switch (dir) {
            case RESIZE_N: return Cursor.getPredefinedCursor(Cursor.N_RESIZE_CURSOR);
            case RESIZE_S: return Cursor.getPredefinedCursor(Cursor.S_RESIZE_CURSOR);
            case RESIZE_E: return Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR);
            case RESIZE_W: return Cursor.getPredefinedCursor(Cursor.W_RESIZE_CURSOR);
            case RESIZE_N | RESIZE_E: return Cursor.getPredefinedCursor(Cursor.NE_RESIZE_CURSOR);
            case RESIZE_N | RESIZE_W: return Cursor.getPredefinedCursor(Cursor.NW_RESIZE_CURSOR);
            case RESIZE_S | RESIZE_E: return Cursor.getPredefinedCursor(Cursor.SE_RESIZE_CURSOR);
            case RESIZE_S | RESIZE_W: return Cursor.getPredefinedCursor(Cursor.SW_RESIZE_CURSOR);
            default: return Cursor.getDefaultCursor();
        }
    }

    private void performResize(Point screenPoint) {
        int deltaX = screenPoint.x - resizeStartPoint.x;
        int deltaY = screenPoint.y - resizeStartPoint.y;
        int newX = resizeStartBounds.x, newY = resizeStartBounds.y;
        int newW = resizeStartBounds.width, newH = resizeStartBounds.height;

        if ((resizeDirection & RESIZE_W) != 0) { newX += deltaX; newW -= deltaX; }
        if ((resizeDirection & RESIZE_E) != 0) { newW += deltaX; }
        if ((resizeDirection & RESIZE_N) != 0) { newY += deltaY; newH -= deltaY; }
        if ((resizeDirection & RESIZE_S) != 0) { newH += deltaY; }

        if (newW < MIN_WIDTH) {
            if ((resizeDirection & RESIZE_W) != 0) newX = resizeStartBounds.x + resizeStartBounds.width - MIN_WIDTH;
            newW = MIN_WIDTH;
        }
        if (newH < MIN_HEIGHT) {
            if ((resizeDirection & RESIZE_N) != 0) newY = resizeStartBounds.y + resizeStartBounds.height - MIN_HEIGHT;
            newH = MIN_HEIGHT;
        }
        setBounds(newX, newY, newW, newH);
    }

    private void redispatchToContent(MouseEvent e) {
        Point glassPanePoint = e.getPoint();
        Container contentPane = getContentPane();
        Point contentPanePoint = SwingUtilities.convertPoint(getGlassPane(), glassPanePoint, contentPane);
        Component component = SwingUtilities.getDeepestComponentAt(contentPane, contentPanePoint.x, contentPanePoint.y);
        if (component != null) {
            Point componentPoint = SwingUtilities.convertPoint(contentPane, contentPanePoint, component);
            component.dispatchEvent(new MouseEvent(component, e.getID(), e.getWhen(), e.getModifiersEx(),
                    componentPoint.x, componentPoint.y, e.getClickCount(), e.isPopupTrigger(), e.getButton()));
        }
    }

    private JPanel createTitleBar() {
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(darken(note.getColor(), 0.1f));
        titleBar.setPreferredSize(new Dimension(getWidth(), TITLE_BAR_HEIGHT));

        titleBar.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { dragOffset = e.getPoint(); }
        });
        titleBar.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                Point loc = getLocation();
                setLocation(loc.x + e.getX() - dragOffset.x, loc.y + e.getY() - dragOffset.y);
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 2));
        buttonPanel.setOpaque(false);

        IconButton colorBtn = new IconButton(IconButton.IconType.COLOR);
        colorBtn.addActionListener(e -> chooseColor());
        buttonPanel.add(colorBtn);

        IconButton newBtn = new IconButton(IconButton.IconType.NEW);
        newBtn.addActionListener(e -> noteManager.createNewNote());
        buttonPanel.add(newBtn);

        IconButton closeBtn = new IconButton(IconButton.IconType.CLOSE);
        closeBtn.addActionListener(e -> closeNote());
        buttonPanel.add(closeBtn);

        titleBar.add(buttonPanel, BorderLayout.EAST);
        return titleBar;
    }

    private static class IconButton extends JButton {
        enum IconType { CLOSE, NEW, COLOR }
        private final IconType iconType;
        private static final int SIZE = 20;

        public IconButton(IconType type) {
            this.iconType = type;
            setPreferredSize(new Dimension(SIZE, SIZE));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isRollover()) {
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillRoundRect(0, 0, SIZE, SIZE, 4, 4);
            }
            g2.setColor(new Color(80, 80, 80));
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int padding = 5, innerSize = SIZE - padding * 2;
            switch (iconType) {
                case CLOSE:
                    g2.draw(new Line2D.Float(padding, padding, padding + innerSize, padding + innerSize));
                    g2.draw(new Line2D.Float(padding + innerSize, padding, padding, padding + innerSize));
                    break;
                case NEW:
                    int mid = SIZE / 2;
                    g2.draw(new Line2D.Float(mid, padding, mid, SIZE - padding));
                    g2.draw(new Line2D.Float(padding, mid, SIZE - padding, mid));
                    break;
                case COLOR:
                    g2.setColor(new Color(100, 100, 100));
                    g2.fillOval(padding, padding, innerSize, innerSize);
                    g2.setColor(new Color(60, 60, 60));
                    g2.drawOval(padding, padding, innerSize, innerSize);
                    break;
            }
            g2.dispose();
        }
    }

    private void setupAutoSave() {
        saveTimer = new Timer(500, e -> {
            note.setContent(textArea.getText());
            repository.saveNote(note);
            saveTimer.stop();
        });
        saveTimer.setRepeats(false);
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { scheduleSave(); }
            public void removeUpdate(DocumentEvent e) { scheduleSave(); }
            public void changedUpdate(DocumentEvent e) { scheduleSave(); }
        });
    }

    private void scheduleSave() { saveTimer.restart(); }

    private void chooseColor() {
        Color newColor = JColorChooser.showDialog(this, "Choose Note Color", note.getColor());
        if (newColor != null) {
            note.setColor(newColor);
            updateColors(newColor);
            repository.saveNote(note);
        }
    }

    private void updateColors(Color color) {
        textArea.setBackground(color);
        getContentPane().setBackground(color);
        for (Component c : getContentPane().getComponents()) {
            if (c instanceof JPanel) c.setBackground(color);
        }
        repaint();
    }

    private void closeNote() {
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this note?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            repository.deleteNote(note);
            noteManager.removeWindow(this);
            dispose();
        }
    }

    private Color darken(Color color, float factor) {
        return new Color(
            Math.max(0, (int)(color.getRed() * (1 - factor))),
            Math.max(0, (int)(color.getGreen() * (1 - factor))),
            Math.max(0, (int)(color.getBlue() * (1 - factor)))
        );
    }

    public Note getNote() { return note; }
}

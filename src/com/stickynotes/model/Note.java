package com.stickynotes.model;

import java.awt.Color;
import java.util.UUID;

public class Note {
    private String id;
    private String content;
    private int x;
    private int y;
    private int width;
    private int height;
    private Color color;

    private static final int DEFAULT_WIDTH = 250;
    private static final int DEFAULT_HEIGHT = 200;
    private static final Color DEFAULT_COLOR = new Color(255, 255, 153);

    public Note() {
        this.id = UUID.randomUUID().toString();
        this.content = "";
        this.x = 100;
        this.y = 100;
        this.width = DEFAULT_WIDTH;
        this.height = DEFAULT_HEIGHT;
        this.color = DEFAULT_COLOR;
    }

    public Note(String id, String content, int x, int y, int width, int height, Color color) {
        this.id = id;
        this.content = content;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.color = color;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }
    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }
    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }
    public String getFileName() { return id + ".txt"; }
}

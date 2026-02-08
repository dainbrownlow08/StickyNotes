package com.stickynotes;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class IconGenerator {
    public static void main(String[] args) throws Exception {
        int size = 512;
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Shadow
        g.setColor(new Color(0, 0, 0, 40));
        g.fillRoundRect(20, 25, size - 30, size - 30, 40, 40);

        // Yellow background
        g.setColor(new Color(255, 245, 120));
        g.fillRoundRect(10, 10, size - 40, size - 40, 40, 40);

        // Corner fold
        int foldSize = 80;
        int[] xPoints = {size - 30 - foldSize, size - 30, size - 30};
        int[] yPoints = {10, 10, 10 + foldSize};
        g.setColor(new Color(230, 220, 100));
        g.fillPolygon(xPoints, yPoints, 3);

        // Fold line
        g.setColor(new Color(200, 190, 80));
        g.setStroke(new BasicStroke(2));
        g.drawLine(size - 30 - foldSize, 10, size - 30, 10 + foldSize);

        // Border
        g.drawRoundRect(10, 10, size - 40, size - 40, 40, 40);

        // Text lines
        g.setColor(new Color(120, 110, 60));
        g.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int lineY = 140, lineSpacing = 70, marginLeft = 60, marginRight = 100;
        g.drawLine(marginLeft, lineY, size - marginRight, lineY);
        g.drawLine(marginLeft, lineY + lineSpacing, size - marginRight - 40, lineY + lineSpacing);
        g.drawLine(marginLeft, lineY + lineSpacing * 2, size - marginRight + 20, lineY + lineSpacing * 2);
        g.drawLine(marginLeft, lineY + lineSpacing * 3, size - marginRight - 80, lineY + lineSpacing * 3);
        g.drawLine(marginLeft, lineY + lineSpacing * 4, size - marginRight - 20, lineY + lineSpacing * 4);

        g.dispose();

        File outputFile = new File("icon.png");
        ImageIO.write(image, "PNG", outputFile);
        System.out.println("Icon saved to: " + outputFile.getAbsolutePath());
    }
}

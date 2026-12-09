package client;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.Arrays;
import java.util.Locale;

import static client.UITheme.*;

public class RoundedPanel extends JPanel {
    private int radius;
    private Color fill;
    private Color stroke;
    private Color leftAccent;
    private int leftAccentWidth = 0;

    public RoundedPanel(int radius, Color fill, Color stroke) {
        this.radius = radius;
        this.fill = fill;
        this.stroke = stroke;
        setOpaque(false);
    }

    public void setColors(Color fill, Color stroke) {
        this.fill = fill;
        this.stroke = stroke;
        repaint();
    }

    public void setLeftAccent(Color color, int width) {
        this.leftAccent = color;
        this.leftAccentWidth = width;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        Shape clip = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, radius, radius);
        if (fill != null) {
            g2.setColor(fill);
            g2.fill(clip);
        }
        if (leftAccent != null && leftAccentWidth > 0) {
            Shape oldClip = g2.getClip();
            g2.setClip(clip);
            g2.setColor(leftAccent);
            g2.fillRect(0, 0, leftAccentWidth, h);
            g2.setClip(oldClip);
        }
        if (stroke != null) {
            g2.setColor(stroke);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(clip);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

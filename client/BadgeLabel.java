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

public class BadgeLabel extends JLabel {
    private BadgeColors colors;

    public BadgeLabel(String text, BadgeColors colors) {
        super(text, SwingConstants.CENTER);
        this.colors = colors;
        setOpaque(false);
        setFont(font(Font.BOLD, 11));
        setBorder(new EmptyBorder(4, 10, 4, 10));
        updateColors(colors);
    }

    public void updateBadge(String text, BadgeColors colors) {
        setText(text);
        updateColors(colors);
        repaint();
    }

    private void updateColors(BadgeColors colors) {
        this.colors = colors;
        setForeground(colors.fg());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        Shape pill = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, h - 1f, h - 1f);
        g2.setColor(colors.bg());
        g2.fill(pill);
        g2.setColor(colors.border());
        g2.setStroke(new BasicStroke(1f));
        g2.draw(pill);
        g2.dispose();
        super.paintComponent(g);
    }
}

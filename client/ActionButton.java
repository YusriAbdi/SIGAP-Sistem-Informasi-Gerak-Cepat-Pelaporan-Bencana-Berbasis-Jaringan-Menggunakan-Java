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

public class ActionButton extends JButton {
    private final ButtonVariant variant;
    private final int radius;
    private boolean hovered = false;
    private boolean pressed = false;

    public ActionButton(String text, ButtonVariant variant) {
        this(text, null, variant, 8);
    }

    public ActionButton(String text, Icon icon, ButtonVariant variant) {
        this(text, icon, variant, 8);
    }

    public ActionButton(String text, Icon icon, ButtonVariant variant, int radius) {
        super(text, icon);
        this.variant = variant;
        this.radius = radius;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setIconTextGap(8);
        setFont(font(Font.BOLD, 12));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(9, 16, 9, 16));
        updateForeground();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    hovered = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    pressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    private void updateForeground() {
        switch (variant) {
            case PRIMARY, DANGER -> setForeground(Color.WHITE);
            case SECONDARY -> setForeground(TEXT);
            case GHOST -> setForeground(TEXT_SECONDARY);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        Color bg = null;
        Color border = null;

        if (!isEnabled()) {
            bg = SURFACE_MUTED;
            border = BORDER;
            setForeground(MUTED);
        } else {
            updateForeground();
            switch (variant) {
                case PRIMARY -> bg = pressed ? PRIMARY_PRESS : (hovered ? PRIMARY_HOVER : PRIMARY);
                case DANGER -> bg = pressed ? DANGER_SOLID_HOVER : (hovered ? DANGER_SOLID_HOVER : DANGER_SOLID);
                case SECONDARY -> {
                    bg = pressed ? SURFACE_MUTED : (hovered ? SURFACE_SUBTLE : SURFACE);
                    border = hovered ? BORDER_STRONG : BORDER;
                }
                case GHOST -> bg = pressed ? SURFACE_MUTED : (hovered ? SURFACE_MUTED : null);
            }
        }

        RoundRectangle2D shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, radius, radius);
        if (bg != null) {
            g2.setColor(bg);
            g2.fill(shape);
        }
        if (border != null) {
            g2.setColor(border);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(shape);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

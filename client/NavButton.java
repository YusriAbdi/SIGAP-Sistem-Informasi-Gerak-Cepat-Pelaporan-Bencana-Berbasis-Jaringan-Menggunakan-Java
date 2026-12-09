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

public class NavButton extends JButton {
    private final VectorIcon.Kind iconKind;
    private boolean active = false;
    private boolean hovered = false;
    private int badgeCount = 0;

    public NavButton(String label, VectorIcon.Kind iconKind) {
        super(label);
        this.iconKind = iconKind;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setHorizontalAlignment(SwingConstants.LEFT);
        setFont(font(Font.PLAIN, 13));
        setForeground(SIDEBAR_TEXT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(10, 14, 10, 14));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        setPreferredSize(new Dimension(210, 42));
        setIconTextGap(12);
        updateIcon();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public void setActive(boolean active) {
        this.active = active;
        setFont(font(active ? Font.BOLD : Font.PLAIN, 13));
        setForeground(active ? Color.WHITE : SIDEBAR_TEXT);
        updateIcon();
        repaint();
    }

    public void setBadgeCount(int count) {
        this.badgeCount = Math.max(0, count);
        repaint();
    }

    private void updateIcon() {
        setIcon(new VectorIcon(iconKind, 16, active ? Color.WHITE : SIDEBAR_MUTED));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        if (active || hovered) {
            g2.setColor(active ? SIDEBAR_ACTIVE : SIDEBAR_HOVER);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 8, 8));
        }
        if (active) {
            g2.setColor(new Color(59, 130, 246));
            g2.fill(new RoundRectangle2D.Float(0, 8, 3.5f, h - 16, 3, 3));
        }
        g2.dispose();
        super.paintComponent(g);

        if (badgeCount > 0) {
            Graphics2D gb = (Graphics2D) g.create();
            gb.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            String text = badgeCount > 99 ? "99+" : String.valueOf(badgeCount);
            gb.setFont(font(Font.BOLD, 10));
            FontMetrics fm = gb.getFontMetrics();
            int bw = Math.max(20, fm.stringWidth(text) + 12);
            int bh = 18;
            int bx = w - bw - 10;
            int by = (h - bh) / 2;
            gb.setColor(DANGER_SOLID);
            gb.fill(new RoundRectangle2D.Float(bx, by, bw, bh, bh, bh));
            gb.setColor(Color.WHITE);
            gb.drawString(text, bx + (bw - fm.stringWidth(text)) / 2,
                    by + ((bh - fm.getHeight()) / 2) + fm.getAscent());
            gb.dispose();
        }
    }
}

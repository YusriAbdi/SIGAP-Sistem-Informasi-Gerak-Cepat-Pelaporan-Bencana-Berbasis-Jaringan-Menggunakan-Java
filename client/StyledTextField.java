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

public class StyledTextField extends JTextField {
    private final String placeholder;
    private boolean focused = false;

    public StyledTextField(String placeholder) {
        this.placeholder = placeholder;
        setOpaque(false);
        setFont(font(Font.PLAIN, 13));
        setForeground(TEXT);
        setCaretColor(PRIMARY);
        setBorder(new EmptyBorder(9, 12, 9, 12));
        setPreferredSize(new Dimension(260, 40));
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                focused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                focused = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Shape box = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 8, 8);
        g2.setColor(isEnabled() ? SURFACE : SURFACE_MUTED);
        g2.fill(box);
        g2.setColor(focused ? PRIMARY : BORDER_STRONG);
        g2.setStroke(new BasicStroke(focused ? 1.5f : 1f));
        g2.draw(box);
        g2.dispose();

        super.paintComponent(g);

        if (placeholder != null && !placeholder.isEmpty() && getText().isEmpty()) {
            Graphics2D gp = (Graphics2D) g.create();
            gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            gp.setColor(MUTED);
            gp.setFont(getFont());
            Insets in = getInsets();
            FontMetrics fm = gp.getFontMetrics();
            int y = in.top + ((getHeight() - in.top - in.bottom - fm.getHeight()) / 2) + fm.getAscent();
            gp.drawString(placeholder, in.left, y);
            gp.dispose();
        }
    }
}

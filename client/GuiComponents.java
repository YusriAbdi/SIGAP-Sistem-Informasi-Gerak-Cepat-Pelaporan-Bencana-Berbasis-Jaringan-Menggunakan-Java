package client;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import client.UITheme.BadgeColors;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import data.LocalStorage;
import java.nio.charset.StandardCharsets;

import static client.UITheme.*;

final class GuiComponents {
    private GuiComponents() {}
    static GridBagConstraints row(GridBagConstraints base, int y) {
        base.gridy = y;
        base.weighty = 0;
        base.fill = GridBagConstraints.HORIZONTAL;
        return base;
    }

    static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT_SECONDARY);
        l.setFont(font(Font.BOLD, 12));
        return l;
    }

    static JLabel inlineAlertLabel() {
        JLabel l = new JLabel();
        l.setOpaque(true);
        l.setBackground(DANGER_BG);
        l.setForeground(DANGER_FG);
        l.setFont(font(Font.PLAIN, 12));
        l.setBorder(new CompoundBorder(new LineBorder(DANGER_BORDER, 1), new EmptyBorder(8, 12, 8, 12)));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        l.setVisible(false);
        return l;
    }

    static void showInlineError(JLabel lbl, String msg) {
        lbl.setText("<html>" + msg + "</html>");
        lbl.setVisible(true);
        lbl.revalidate();
    }

    static void hideInlineError(JLabel lbl) {
        lbl.setVisible(false);
    }

    static JPanel statCard(String title, JLabel value, VectorIcon.Kind icon, Color fg, Color bg, Color border) {
        RoundedPanel p = new RoundedPanel(12, SURFACE, BORDER);
        p.setLayout(new BorderLayout(10, 8));
        p.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setForeground(MUTED);
        t.setFont(font(Font.BOLD, 10));

        RoundedPanel badge = new RoundedPanel(8, bg, border);
        badge.setPreferredSize(new Dimension(30, 30));
        badge.setLayout(new GridBagLayout());
        badge.add(new JLabel(new VectorIcon(icon, 15, fg)));

        top.add(t, BorderLayout.WEST);
        top.add(badge, BorderLayout.EAST);

        value.setForeground(TEXT);
        value.setFont(font(Font.BOLD, 28));
        p.add(top, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    static JPanel actionTile(String title, String sub, VectorIcon.Kind icon, Runnable action) {
        RoundedPanel p = new RoundedPanel(12, SURFACE, BORDER);
        p.setLayout(new BorderLayout(14, 0));
        p.setBorder(new EmptyBorder(18, 20, 18, 20));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        RoundedPanel ic = new RoundedPanel(8, PRIMARY_SOFT, PRIMARY_BORDER);
        ic.setPreferredSize(new Dimension(40, 40));
        ic.setLayout(new GridBagLayout());
        ic.add(new JLabel(new VectorIcon(icon, 18, PRIMARY)));
        JPanel icWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        icWrap.setOpaque(false);
        icWrap.add(ic);

        JPanel words = new JPanel();
        words.setOpaque(false);
        words.setLayout(new BoxLayout(words, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setForeground(TEXT);
        t.setFont(font(Font.BOLD, 14));
        JLabel d = new JLabel("<html>" + sub + "</html>");
        d.setForeground(MUTED);
        d.setFont(font(Font.PLAIN, 12));
        words.add(t);
        words.add(Box.createVerticalStrut(4));
        words.add(d);

        p.add(icWrap, BorderLayout.WEST);
        p.add(words, BorderLayout.CENTER);
        p.add(new JLabel(new VectorIcon(VectorIcon.Kind.CHEVRON_RIGHT, 16, MUTED)), BorderLayout.EAST);

        p.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                p.setColors(PRIMARY_SOFT, PRIMARY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                p.setColors(SURFACE, BORDER);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });
        return p;
    }

    static void styleTable(JTable table) {
        table.setRowHeight(42);
        table.setFont(font(Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setBackground(SURFACE);
        table.setGridColor(new Color(241, 245, 249));
        table.setSelectionBackground(PRIMARY_SOFT);
        table.setSelectionForeground(TEXT);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r,
                    int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                l.setBackground(SURFACE_SUBTLE);
                l.setForeground(MUTED);
                l.setFont(font(Font.BOLD, 11));
                l.setHorizontalAlignment(c == 4 ? SwingConstants.CENTER : SwingConstants.LEFT);
                l.setBorder(new CompoundBorder(
                        new MatteBorder(0, 0, 1, 0, BORDER),
                        new EmptyBorder(0, 12, 0, 12)));
                return l;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r,
                    int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                l.setBackground(sel ? PRIMARY_SOFT : (r % 2 == 1 ? new Color(250, 251, 253) : SURFACE));
                l.setForeground(c == 0 ? PRIMARY_HOVER : TEXT);
                l.setFont(c == 0 ? mono(Font.BOLD, 12) : font(Font.PLAIN, 13));
                return l;
            }
        };

        for (int i = 0; i < 6; i++) {
            if (i == 4) {
                table.getColumnModel().getColumn(i).setCellRenderer(new StatusPillCellRenderer());
            } else {
                table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
            }
        }
        table.getColumnModel().getColumn(0).setPreferredWidth(85);
        table.getColumnModel().getColumn(0).setMaxWidth(105);
        table.getColumnModel().getColumn(4).setPreferredWidth(145);
        table.getColumnModel().getColumn(5).setPreferredWidth(145);
    }

    static Map<String, String> parseKeyValues(String block) {
        Map<String, String> values = new LinkedHashMap<>();
        if (block == null)
            return values;
        for (String line : block.split("\\R")) {
            int ix = line.indexOf(':');
            if (ix > 0) {
                values.put(line.substring(0, ix).trim(), line.substring(ix + 1).trim());
            }
        }
        return values;
    }

    private static class StatusPillCellRenderer extends DefaultTableCellRenderer {
        private final JPanel container = new JPanel(new GridBagLayout());
        private final BadgeLabel pill = new BadgeLabel("", badgeForStatus(""));

        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
            String raw = String.valueOf(val);
            pill.updateBadge(formatStatusLabel(raw), badgeForStatus(raw));
            container.removeAll();
            container.add(pill);
            container.setBackground(sel ? PRIMARY_SOFT : (r % 2 == 1 ? new Color(250, 251, 253) : SURFACE));
            return container;
        }
    }
}

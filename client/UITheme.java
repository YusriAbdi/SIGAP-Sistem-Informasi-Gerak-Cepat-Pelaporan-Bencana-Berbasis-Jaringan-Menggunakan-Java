package client;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.Arrays;
import java.util.Locale;

public final class UITheme {
    private UITheme() {
    }

    // --- Palet warna utama ---
    public static final Color BG = new Color(246, 248, 250);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SURFACE_SUBTLE = new Color(248, 250, 252);
    public static final Color SURFACE_MUTED = new Color(241, 245, 249);

    public static final Color SIDEBAR = new Color(15, 23, 42);
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);
    public static final Color SIDEBAR_ACTIVE = new Color(30, 41, 59);
    public static final Color SIDEBAR_DIVIDER = new Color(38, 50, 72);
    public static final Color SIDEBAR_TEXT = new Color(203, 213, 225);
    public static final Color SIDEBAR_MUTED = new Color(148, 163, 184);

    public static final Color TEXT = new Color(15, 23, 42);
    public static final Color TEXT_SECONDARY = new Color(71, 85, 105);
    public static final Color MUTED = new Color(100, 116, 139);

    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color BORDER_STRONG = new Color(203, 213, 225);

    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color PRIMARY_HOVER = new Color(29, 78, 216);
    public static final Color PRIMARY_PRESS = new Color(30, 64, 175);
    public static final Color PRIMARY_SOFT = new Color(239, 246, 255);
    public static final Color PRIMARY_BORDER = new Color(191, 219, 254);

    public static final Color SUCCESS_FG = new Color(4, 120, 87);
    public static final Color SUCCESS_BG = new Color(236, 253, 245);
    public static final Color SUCCESS_BORDER = new Color(167, 243, 208);

    public static final Color INFO_FG = new Color(29, 78, 216);
    public static final Color INFO_BG = new Color(239, 246, 255);
    public static final Color INFO_BORDER = new Color(191, 219, 254);

    public static final Color WARNING_FG = new Color(180, 83, 9);
    public static final Color WARNING_BG = new Color(255, 251, 235);
    public static final Color WARNING_BORDER = new Color(253, 230, 138);

    public static final Color ORANGE_FG = new Color(194, 65, 12);
    public static final Color ORANGE_BG = new Color(255, 247, 237);
    public static final Color ORANGE_BORDER = new Color(254, 215, 170);

    public static final Color DANGER_FG = new Color(185, 28, 28);
    public static final Color DANGER_BG = new Color(254, 242, 242);
    public static final Color DANGER_BORDER = new Color(254, 202, 202);
    public static final Color DANGER_SOLID = new Color(220, 38, 38);
    public static final Color DANGER_SOLID_HOVER = new Color(185, 28, 28);

    private static final String SANS_FAMILY = pickFontFamily("Segoe UI", "Inter", "SansSerif");
    private static final String MONO_FAMILY = pickFontFamily("Consolas", "JetBrains Mono", "Monospaced");

    private static String pickFontFamily(String... candidates) {
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String c : candidates) {
            if (Arrays.asList(available).contains(c))
                return c;
        }
        return candidates[candidates.length - 1];
    }

    public static Font font(int style, int size) {
        return new Font(SANS_FAMILY, style, size);
    }

    public static Font mono(int style, int size) {
        return new Font(MONO_FAMILY, style, size);
    }

    public record BadgeColors(Color fg, Color bg, Color border) {
    }

    public static BadgeColors badgeForStatus(String status) {
        String s = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        return switch (s) {
            case "SELESAI", "TERHUBUNG", "AKTIF" -> new BadgeColors(SUCCESS_FG, SUCCESS_BG, SUCCESS_BORDER);
            case "PROSES_VERIFIKASI", "INFORMASI" -> new BadgeColors(INFO_FG, INFO_BG, INFO_BORDER);
            case "MENUNGGU", "WASPADA" -> new BadgeColors(WARNING_FG, WARNING_BG, WARNING_BORDER);
            case "SEDANG_DITANGANI", "SIAGA" -> new BadgeColors(ORANGE_FG, ORANGE_BG, ORANGE_BORDER);
            case "DITOLAK", "AWAS", "TERPUTUS" -> new BadgeColors(DANGER_FG, DANGER_BG, DANGER_BORDER);
            default -> new BadgeColors(TEXT_SECONDARY, SURFACE_MUTED, BORDER);
        };
    }

    public static String formatStatusLabel(String status) {
        if (status == null || status.isBlank())
            return "-";
        return switch (status.trim().toUpperCase(Locale.ROOT)) {
            case "MENUNGGU" -> "Menunggu";
            case "PROSES_VERIFIKASI" -> "Proses Verifikasi";
            case "SEDANG_DITANGANI" -> "Sedang Ditangani";
            case "SELESAI" -> "Selesai";
            case "DITOLAK" -> "Ditolak";
            default -> status;
        };
    }

    // --- Panel dengan sudut membulat & anti-aliasing ---


    // --- Tombol kustom konsisten ---

    // --- Tombol navigasi sidebar ---


    // --- Badge status / tag pill ---


    // --- Input teks dengan placeholder & focus border ---

    public static void styleTextArea(JTextArea area, JScrollPane scroll) {
        area.setFont(font(Font.PLAIN, 13));
        area.setForeground(TEXT);
        area.setCaretColor(PRIMARY);
        area.setBackground(SURFACE);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(10, 12, 10, 12));

        Border normalBorder = new LineBorder(BORDER_STRONG, 1, false);
        Border focusBorder = new LineBorder(PRIMARY, 2, false);
        scroll.setBorder(normalBorder);
        scroll.getViewport().setBackground(SURFACE);
        styleScrollPane(scroll);
        area.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                scroll.setBorder(focusBorder);
            }

            @Override
            public void focusLost(FocusEvent e) {
                scroll.setBorder(normalBorder);
            }
        });
    }

    public static void styleComboBox(JComboBox<String> combo) {
        combo.setFont(font(Font.PLAIN, 13));
        combo.setForeground(TEXT);
        combo.setBackground(SURFACE);
        combo.setPreferredSize(new Dimension(260, 40));
        combo.setBorder(new LineBorder(BORDER_STRONG, 1, false));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setBorder(new EmptyBorder(6, 10, 6, 10));
                l.setFont(font(Font.PLAIN, 13));
                if (isSelected) {
                    l.setBackground(PRIMARY_SOFT);
                    l.setForeground(PRIMARY_HOVER);
                } else {
                    l.setBackground(SURFACE);
                    l.setForeground(TEXT);
                }
                return l;
            }
        });
    }

    public static void styleScrollPane(JScrollPane sp) {
        sp.getVerticalScrollBar().setUI(new ThinScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new ThinScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 8));
    }

    private static class ThinScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(203, 213, 225);
            trackColor = SURFACE_SUBTLE;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private JButton zeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(SURFACE_SUBTLE);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled())
                return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isDragging || isThumbRollover() ? MUTED : thumbColor);
            g2.fill(new RoundRectangle2D.Float(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 6, 6));
            g2.dispose();
        }
    }

    // --- Ikon vektor anti-aliased ---


    // --- Dialog kustom pengganti JOptionPane standar ---
    public static void showFeedback(Component parent, String title, String message, boolean error) {
        JDialog d = createModal(parent, title, 440);
        JPanel root = dialogSurface();
        root.setLayout(new BorderLayout(0, 16));

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        RoundedPanel iconBox = new RoundedPanel(10, error ? DANGER_BG : SUCCESS_BG,
                error ? DANGER_BORDER : SUCCESS_BORDER);
        iconBox.setLayout(new GridBagLayout());
        iconBox.setPreferredSize(new Dimension(42, 42));
        iconBox.add(new JLabel(new VectorIcon(error ? VectorIcon.Kind.ALERT : VectorIcon.Kind.CHECK, 20,
                error ? DANGER_FG : SUCCESS_FG)));
        JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        iconWrap.setOpaque(false);
        iconWrap.add(iconBox);

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(font(Font.BOLD, 15));
        t.setForeground(TEXT);
        JTextArea msg = messageArea(message);
        textCol.add(t);
        textCol.add(Box.createVerticalStrut(6));
        textCol.add(msg);

        body.add(iconWrap, BorderLayout.WEST);
        body.add(textCol, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        ActionButton ok = new ActionButton("Tutup", ButtonVariant.PRIMARY);
        ok.addActionListener(e -> d.dispose());
        footer.add(ok);

        root.add(body, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        d.setContentPane(root);
        d.getRootPane().setDefaultButton(ok);
        bindEscape(d);
        d.pack();
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
    }

    public static boolean showConfirm(Component parent, String title, String message, String confirmLabel,
            boolean danger) {
        final boolean[] accepted = { false };
        JDialog d = createModal(parent, title, 450);
        JPanel root = dialogSurface();
        root.setLayout(new BorderLayout(0, 18));

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        RoundedPanel iconBox = new RoundedPanel(10, danger ? WARNING_BG : PRIMARY_SOFT,
                danger ? WARNING_BORDER : PRIMARY_BORDER);
        iconBox.setLayout(new GridBagLayout());
        iconBox.setPreferredSize(new Dimension(42, 42));
        iconBox.add(new JLabel(new VectorIcon(danger ? VectorIcon.Kind.ALERT : VectorIcon.Kind.INFO, 20,
                danger ? WARNING_FG : PRIMARY)));
        JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        iconWrap.setOpaque(false);
        iconWrap.add(iconBox);

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(font(Font.BOLD, 15));
        t.setForeground(TEXT);
        JTextArea msg = messageArea(message);
        textCol.add(t);
        textCol.add(Box.createVerticalStrut(6));
        textCol.add(msg);

        body.add(iconWrap, BorderLayout.WEST);
        body.add(textCol, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        ActionButton cancel = new ActionButton("Batal", ButtonVariant.SECONDARY);
        cancel.addActionListener(e -> d.dispose());
        ActionButton confirm = new ActionButton(confirmLabel, danger ? ButtonVariant.DANGER : ButtonVariant.PRIMARY);
        confirm.addActionListener(e -> {
            accepted[0] = true;
            d.dispose();
        });
        footer.add(cancel);
        footer.add(confirm);

        root.add(body, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        d.setContentPane(root);
        d.getRootPane().setDefaultButton(confirm);
        bindEscape(d);
        d.pack();
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
        return accepted[0];
    }

    public static void showAlertPopup(Component parent, String title, String message, String level) {
        JDialog d = createModal(parent, title, 480);
        BadgeColors bc = badgeForStatus(level);
        RoundedPanel root = new RoundedPanel(12, SURFACE, BORDER);
        root.setLeftAccent(bc.fg(), 5);
        root.setBorder(new EmptyBorder(20, 24, 18, 22));
        root.setLayout(new BorderLayout(0, 14));

        JPanel head = new JPanel(new BorderLayout(10, 0));
        head.setOpaque(false);
        JPanel titleLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleLeft.setOpaque(false);
        titleLeft.add(new JLabel(new VectorIcon(VectorIcon.Kind.BELL, 18, bc.fg())));
        JLabel t = new JLabel(title);
        t.setFont(font(Font.BOLD, 15));
        t.setForeground(TEXT);
        titleLeft.add(t);
        head.add(titleLeft, BorderLayout.WEST);
        if (level != null && !level.isBlank()) {
            head.add(new BadgeLabel(level, bc), BorderLayout.EAST);
        }

        JTextArea msg = messageArea(message);
        msg.setFont(font(Font.PLAIN, 13));
        msg.setForeground(TEXT);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        ActionButton ok = new ActionButton("Saya Mengerti", ButtonVariant.PRIMARY);
        ok.addActionListener(e -> d.dispose());
        footer.add(ok);

        root.add(head, BorderLayout.NORTH);
        root.add(msg, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        d.setContentPane(root);
        d.getRootPane().setDefaultButton(ok);
        bindEscape(d);
        d.pack();
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
    }

    public static String showStatusPicker(Component parent, String reportId, String currentStatus) {
        final String[] selected = { null };
        final String[] current = { currentStatus == null ? "MENUNGGU" : currentStatus };
        String[] statuses = Arrays.stream(model.StatusLaporan.values()).map(Enum::name).toArray(String[]::new);

        JDialog d = createModal(parent, "Perbarui Status Laporan", 430);
        JPanel root = dialogSurface();
        root.setLayout(new BorderLayout(0, 16));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("Perbarui Status " + reportId);
        t.setFont(font(Font.BOLD, 16));
        t.setForeground(TEXT);
        JLabel sub = new JLabel("Pilih status penanganan terbaru untuk laporan ini.");
        sub.setFont(font(Font.PLAIN, 12));
        sub.setForeground(MUTED);
        head.add(t);
        head.add(Box.createVerticalStrut(4));
        head.add(sub);

        JPanel options = new JPanel();
        options.setOpaque(false);
        options.setLayout(new BoxLayout(options, BoxLayout.Y_AXIS));

        RoundedPanel[] rows = new RoundedPanel[statuses.length];
        for (int i = 0; i < statuses.length; i++) {
            String st = statuses[i];
            BadgeColors bc = badgeForStatus(st);
            RoundedPanel row = new RoundedPanel(8, SURFACE, BORDER);
            row.setLayout(new BorderLayout(10, 0));
            row.setBorder(new EmptyBorder(10, 12, 10, 12));
            row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

            BadgeLabel pill = new BadgeLabel(formatStatusLabel(st), bc);
            JLabel code = new JLabel(st);
            code.setFont(mono(Font.PLAIN, 11));
            code.setForeground(MUTED);

            row.add(pill, BorderLayout.WEST);
            row.add(code, BorderLayout.EAST);
            rows[i] = row;

            row.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    current[0] = st;
                    refreshStatusRows(rows, statuses, current[0]);
                }
            });
            options.add(row);
            if (i < statuses.length - 1)
                options.add(Box.createVerticalStrut(8));
        }
        refreshStatusRows(rows, statuses, current[0]);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        ActionButton cancel = new ActionButton("Batal", ButtonVariant.SECONDARY);
        cancel.addActionListener(e -> d.dispose());
        ActionButton save = new ActionButton("Simpan Perubahan", ButtonVariant.PRIMARY);
        save.addActionListener(e -> {
            selected[0] = current[0];
            d.dispose();
        });
        footer.add(cancel);
        footer.add(save);

        root.add(head, BorderLayout.NORTH);
        root.add(options, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        d.setContentPane(root);
        d.getRootPane().setDefaultButton(save);
        bindEscape(d);
        d.pack();
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
        return selected[0];
    }

    private static void refreshStatusRows(RoundedPanel[] rows, String[] statuses, String active) {
        for (int i = 0; i < rows.length; i++) {
            boolean isSel = statuses[i].equals(active);
            rows[i].setColors(isSel ? PRIMARY_SOFT : SURFACE, isSel ? PRIMARY : BORDER);
        }
    }

    private static JDialog createModal(Component parent, String title, int width) {
        Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        d.setResizable(false);
        d.setMinimumSize(new Dimension(width, 100));
        return d;
    }

    private static JPanel dialogSurface() {
        JPanel p = new JPanel();
        p.setBackground(SURFACE);
        p.setBorder(new EmptyBorder(22, 24, 18, 24));
        return p;
    }

    private static JTextArea messageArea(String message) {
        JTextArea area = new JTextArea(message);
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(font(Font.PLAIN, 13));
        area.setForeground(TEXT_SECONDARY);
        area.setBorder(null);
        area.setColumns(32);
        return area;
    }

    private static void bindEscape(JDialog d) {
        d.getRootPane().registerKeyboardAction(e -> d.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }
}

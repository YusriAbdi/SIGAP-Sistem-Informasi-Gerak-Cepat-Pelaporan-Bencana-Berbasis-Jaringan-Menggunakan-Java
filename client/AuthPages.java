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

import static client.GuiComponents.*;
import client.BencanaGUI.ReportRow;
final class AuthPages {
    static void showWelcome(BencanaGUI gui) {
        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(BG);

        RoundedPanel shell = new RoundedPanel(14, SURFACE, BORDER);
        shell.setLayout(new BorderLayout());
        shell.setPreferredSize(new Dimension(860, 510));

        // Panel kiri: identitas ringkas
        JPanel hero = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SIDEBAR);
                g2.fillRoundRect(0, 0, getWidth() + 14, getHeight(), 14, 14);
                g2.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setPreferredSize(new Dimension(350, 510));
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBorder(new EmptyBorder(38, 36, 32, 36));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedPanel logoBadge = new RoundedPanel(10, new Color(30, 41, 59), new Color(51, 65, 85));
        logoBadge.setPreferredSize(new Dimension(40, 40));
        logoBadge.setLayout(new GridBagLayout());
        logoBadge.add(new JLabel(new VectorIcon(VectorIcon.Kind.SHIELD, 20, new Color(96, 165, 250))));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel brandName = new JLabel("SIGAP");
        brandName.setForeground(Color.WHITE);
        brandName.setFont(font(Font.BOLD, 20));
        JLabel brandSub = new JLabel("Sistem Informasi Gerak Cepat Pelaporan Bencana");
        brandSub.setForeground(SIDEBAR_MUTED);
        brandSub.setFont(font(Font.PLAIN, 11));
        brandText.add(brandName);
        brandText.add(brandSub);
        brandRow.add(logoBadge);
        brandRow.add(brandText);

        JLabel heroTitle = new JLabel("<html>Pelaporan kejadian<br>dan peringatan dini<br>dalam satu portal.</html>");
        heroTitle.setForeground(Color.WHITE);
        heroTitle.setFont(font(Font.BOLD, 24));
        heroTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heroDesc = new JLabel(
                "<html>Masyarakat dapat melaporkan kejadian di sekitar dan menerima peringatan aktif. Petugas BPBD mengelola verifikasi serta distribusi informasi darurat.</html>");
        heroDesc.setForeground(SIDEBAR_MUTED);
        heroDesc.setFont(font(Font.PLAIN, 12));
        heroDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel serverInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        serverInfo.setOpaque(false);
        serverInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        serverInfo.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, SIDEBAR_DIVIDER),
                new EmptyBorder(16, 0, 0, 0)));
        // JLabel endpoint = new JLabel("Server tujuan: " + HOST + ":" + TCP_PORT);
        // endpoint.setForeground(SIDEBAR_MUTED);
        // endpoint.setFont(mono(Font.PLAIN, 11));
        // serverInfo.add(endpoint);

        hero.add(brandRow);
        hero.add(Box.createVerticalGlue());
        hero.add(heroTitle);
        hero.add(Box.createVerticalStrut(14));
        hero.add(heroDesc);
        hero.add(Box.createVerticalGlue());
        // hero.add(serverInfo);

        // Panel kanan: pilihan peran & form login inline
        gui.authCards = new CardLayout();
        gui.authPanel = new JPanel(gui.authCards);
        gui.authPanel.setOpaque(false);
        gui.authPanel.add(gui.buildRoleChooserCard(), "roles");
        gui.authPanel.add(gui.buildOfficerLoginCard(), "login");

        shell.add(hero, BorderLayout.WEST);
        shell.add(gui.authPanel, BorderLayout.CENTER);

        page.add(shell);
        gui.setContentPane(page);
        gui.revalidate();
        gui.repaint();
    }

    static JPanel buildRoleChooserCard(BencanaGUI gui) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(42, 42, 36, 42));

        JLabel title = new JLabel("Masuk ke Aplikasi");
        title.setFont(font(Font.BOLD, 22));
        title.setForeground(TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Pilih akses sesuai peran Anda");
        sub.setFont(font(Font.PLAIN, 13));
        sub.setForeground(MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        gui.welcomeErrorLabel = inlineAlertLabel();
        gui.welcomeErrorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel citizenCard = gui.roleOptionCard(
                "Masyarakat",
                "Kirim laporan bencana, cek progres status, dan terima peringatan dini.",
                VectorIcon.Kind.USER,
                () -> gui.connectAs("MASYARAKAT"));

        JPanel officerCard = gui.roleOptionCard(
                "Petugas BPBD",
                "Verifikasi laporan masuk, perbarui status, dan kirim peringatan ke warga.",
                VectorIcon.Kind.SHIELD,
                () -> gui.connectAs("PETUGAS"));

        p.add(title);
        p.add(Box.createVerticalStrut(6));
        p.add(sub);
        p.add(Box.createVerticalStrut(18));
        p.add(gui.welcomeErrorLabel);
        p.add(Box.createVerticalStrut(10));
        p.add(citizenCard);
        p.add(Box.createVerticalStrut(14));
        p.add(officerCard);
        p.add(Box.createVerticalGlue());
        return p;
    }

    static JPanel roleOptionCard(BencanaGUI gui, String title, String desc, VectorIcon.Kind iconKind, Runnable onClick) {
        RoundedPanel card = new RoundedPanel(10, SURFACE, BORDER);
        card.setLayout(new BorderLayout(14, 0));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        RoundedPanel iconBox = new RoundedPanel(8, PRIMARY_SOFT, PRIMARY_BORDER);
        iconBox.setPreferredSize(new Dimension(40, 40));
        iconBox.setLayout(new GridBagLayout());
        iconBox.add(new JLabel(new VectorIcon(iconKind, 18, PRIMARY)));
        JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        iconWrap.setOpaque(false);
        iconWrap.add(iconBox);

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(font(Font.BOLD, 14));
        t.setForeground(TEXT);
        JLabel d = new JLabel("<html>" + desc + "</html>");
        d.setFont(font(Font.PLAIN, 12));
        d.setForeground(MUTED);
        textCol.add(t);
        textCol.add(Box.createVerticalStrut(4));
        textCol.add(d);

        JLabel arrow = new JLabel(new VectorIcon(VectorIcon.Kind.CHEVRON_RIGHT, 18, MUTED));

        card.add(iconWrap, BorderLayout.WEST);
        card.add(textCol, BorderLayout.CENTER);
        card.add(arrow, BorderLayout.EAST);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setColors(PRIMARY_SOFT, PRIMARY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setColors(SURFACE, BORDER);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.run();
            }
        });
        return card;
    }

    static JPanel buildOfficerLoginCard(BencanaGUI gui) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(34, 42, 36, 42));

        ActionButton backBtn = new ActionButton("Ganti peran",
                new VectorIcon(VectorIcon.Kind.ARROW_LEFT, 14, TEXT_SECONDARY), ButtonVariant.GHOST);
        backBtn.setBorder(new EmptyBorder(6, 10, 6, 12));
        backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backBtn.addActionListener(e -> {
            gui.closeNetworkSilently();
            gui.role = "";
            hideInlineError(gui.loginErrorLabel);
            gui.authCards.show(gui.authPanel, "roles");
        });

        JLabel title = new JLabel("Login Petugas BPBD");
        title.setFont(font(Font.BOLD, 22));
        title.setForeground(TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Masukkan username dan password akun petugas.");
        sub.setFont(font(Font.PLAIN, 13));
        sub.setForeground(MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        gui.loginErrorLabel = inlineAlertLabel();
        gui.loginErrorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel uLabel = fieldLabel("Username");
        uLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        gui.loginUserField = new StyledTextField("Masukkan username");
        gui.loginUserField.setText("admin");
        gui.loginUserField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        gui.loginUserField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel pLabel = fieldLabel("Password");
        pLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        gui.loginPassField = new StyledPasswordField("Masukkan password");
        gui.loginPassField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        gui.loginPassField.setAlignmentX(Component.LEFT_ALIGNMENT);

        gui.loginSubmitBtn = new ActionButton("Masuk", ButtonVariant.PRIMARY);
        gui.loginSubmitBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        gui.loginSubmitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        ActionListener submitLogin = e -> gui.performOfficerLogin();
        gui.loginSubmitBtn.addActionListener(submitLogin);
        gui.loginPassField.addActionListener(submitLogin);
        gui.loginUserField.addActionListener(e -> gui.loginPassField.requestFocusInWindow());

        p.add(backBtn);
        p.add(Box.createVerticalStrut(18));
        p.add(title);
        p.add(Box.createVerticalStrut(6));
        p.add(sub);
        p.add(Box.createVerticalStrut(14));
        p.add(gui.loginErrorLabel);
        p.add(Box.createVerticalStrut(10));
        p.add(uLabel);
        p.add(Box.createVerticalStrut(6));
        p.add(gui.loginUserField);
        p.add(Box.createVerticalStrut(14));
        p.add(pLabel);
        p.add(Box.createVerticalStrut(6));
        p.add(gui.loginPassField);
        p.add(Box.createVerticalStrut(22));
        p.add(gui.loginSubmitBtn);
        p.add(Box.createVerticalGlue());
        return p;
    }
}

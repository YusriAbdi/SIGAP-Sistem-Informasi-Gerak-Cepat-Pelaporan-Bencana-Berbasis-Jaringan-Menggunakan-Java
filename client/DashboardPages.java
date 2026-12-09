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
final class DashboardPages {
    static void showDashboard(BencanaGUI gui) {
        // navButtons.clear();
        // pageTitles.clear();
        gui.totalAlertsReceived = 0;
        gui.unreadAlerts = 0;
        // sessionReportIds.clear();
        // allReports.clear();
        // filteredReports.clear();
        gui.selectedReport = null;

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);

        gui.contentCards = new CardLayout();
        gui.content = new JPanel(gui.contentCards);
        gui.content.setBackground(BG);

        if (gui.role.equals("PETUGAS")) {
            gui.pageTitles.put("home", "Ringkasan Sistem");
            gui.pageTitles.put("reports", "Daftar Laporan Bencana");
            gui.pageTitles.put("alert", "Kirim Peringatan Dini");
            gui.pageTitles.put("clients", "Client Aktif");

            gui.content.add(gui.buildOfficerHome(), "home");
            gui.content.add(gui.buildReportsPage(), "reports");
            gui.content.add(gui.buildAlertPage(), "alert");
            gui.content.add(gui.buildClientsPage(), "clients");
        } else {
            gui.pageTitles.put("home", "Beranda Masyarakat");
            gui.pageTitles.put("submit", "Kirim Laporan Bencana");
            gui.pageTitles.put("status", "Cek Status Laporan");
            gui.pageTitles.put("alerts", "Riwayat Peringatan Dini");

            // Muat riwayat kode laporan dari penyimpanan lokal
            gui.loadSavedReportIds();

            gui.content.add(gui.buildCitizenHome(), "home");
            gui.content.add(gui.buildSubmitPage(), "submit");
            gui.content.add(gui.buildStatusPage(), "status");
            gui.content.add(gui.buildCitizenAlertsPage(), "alerts");

            // Perbarui tampilan riwayat laporan
            gui.updateSessionReportChips();
            // loadDashboardAlerts();
        }

        root.add(gui.buildSidebar(), BorderLayout.WEST);
        main.add(gui.buildTopbar(), BorderLayout.NORTH);
        main.add(gui.content, BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);

        gui.setContentPane(root);
        gui.navigateTo("home");

        if (gui.role.equals("PETUGAS")) {
            gui.refreshReports();
            gui.refreshCounts();
        }
        gui.revalidate();
        gui.repaint();
    }

    static JPanel buildSidebar(BencanaGUI gui) {
        JPanel side = new JPanel();
        side.setBackground(SIDEBAR);
        side.setPreferredSize(new Dimension(244, 0));
        side.setBorder(new EmptyBorder(22, 14, 18, 14));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedPanel logoBadge = new RoundedPanel(8, new Color(30, 41, 59), new Color(51, 65, 85));
        logoBadge.setPreferredSize(new Dimension(34, 34));
        logoBadge.setLayout(new GridBagLayout());
        logoBadge.add(new JLabel(new VectorIcon(VectorIcon.Kind.SHIELD, 17, new Color(96, 165, 250))));

        JPanel bt = new JPanel();
        bt.setOpaque(false);
        bt.setLayout(new BoxLayout(bt, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel("SIGAP");
        logo.setForeground(Color.WHITE);
        logo.setFont(font(Font.BOLD, 17));
        JLabel portal = new JLabel(gui.role.equals("PETUGAS") ? "Portal Petugas" : "Portal Masyarakat");
        portal.setForeground(SIDEBAR_MUTED);
        portal.setFont(font(Font.PLAIN, 11));
        bt.add(logo);
        bt.add(portal);
        brandRow.add(logoBadge);
        brandRow.add(bt);

        side.add(brandRow);
        side.add(Box.createVerticalStrut(20));

        JSeparator sep = new JSeparator();
        sep.setForeground(SIDEBAR_DIVIDER);
        sep.setBackground(SIDEBAR_DIVIDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        side.add(sep);
        side.add(Box.createVerticalStrut(18));

        JLabel section = new JLabel("NAVIGASI");
        section.setForeground(SIDEBAR_MUTED);
        section.setFont(font(Font.BOLD, 10));
        section.setBorder(new EmptyBorder(0, 10, 8, 0));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(section);

        if (gui.role.equals("PETUGAS")) {
            gui.addNavItem(side, "Ringkasan", VectorIcon.Kind.HOME, "home");
            gui.addNavItem(side, "Daftar Laporan", VectorIcon.Kind.LIST, "reports");
            gui.addNavItem(side, "Kirim Peringatan", VectorIcon.Kind.BELL, "alert");
            gui.addNavItem(side, "Client Aktif", VectorIcon.Kind.USERS, "clients");
        } else {
            gui.addNavItem(side, "Beranda", VectorIcon.Kind.HOME, "home");
            gui.addNavItem(side, "Kirim Laporan", VectorIcon.Kind.PLUS, "submit");
            gui.addNavItem(side, "Cek Status", VectorIcon.Kind.SEARCH, "status");
            gui.addNavItem(side, "Peringatan Dini", VectorIcon.Kind.BELL, "alerts");
        }

        side.add(Box.createVerticalGlue());

        RoundedPanel profileCard = new RoundedPanel(10, new Color(24, 34, 54), SIDEBAR_DIVIDER);
        profileCard.setLayout(new BorderLayout(10, 0));
        profileCard.setBorder(new EmptyBorder(10, 12, 10, 12));
        profileCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        profileCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedPanel avatar = new RoundedPanel(8, PRIMARY, null);
        avatar.setPreferredSize(new Dimension(34, 34));
        avatar.setLayout(new GridBagLayout());
        JLabel avText = new JLabel(gui.role.equals("PETUGAS") ? "P" : "M");
        avText.setForeground(Color.WHITE);
        avText.setFont(font(Font.BOLD, 14));
        avatar.add(avText);

        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        JLabel nm = new JLabel(gui.role.equals("PETUGAS") ? gui.username : "Masyarakat");
        nm.setForeground(Color.WHITE);
        nm.setFont(font(Font.BOLD, 12));
        JLabel rl = new JLabel(gui.role.equals("PETUGAS") ? "Petugas BPBD" : "Akses Publik");
        rl.setForeground(SIDEBAR_MUTED);
        rl.setFont(font(Font.PLAIN, 10));
        names.add(nm);
        names.add(rl);

        profileCard.add(avatar, BorderLayout.WEST);
        profileCard.add(names, BorderLayout.CENTER);
        side.add(profileCard);
        side.add(Box.createVerticalStrut(10));

        JButton logout = new JButton(gui.role.equals("PETUGAS") ? "Logout" : "Keluar Sesi",
                new VectorIcon(VectorIcon.Kind.LOGOUT, 15, SIDEBAR_TEXT)) {
            private boolean hovered = false;
            {
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setOpaque(false);
                setHorizontalAlignment(SwingConstants.LEFT);
                setIconTextGap(10);
                setFont(font(Font.BOLD, 12));
                setForeground(SIDEBAR_TEXT);
                setBorder(new EmptyBorder(10, 14, 10, 14));
                setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
                setAlignmentX(Component.LEFT_ALIGNMENT);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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

            @Override
            protected void paintComponent(Graphics g) {
                if (hovered) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(SIDEBAR_HOVER);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        logout.addActionListener(e -> gui.disconnectAndWelcome());
        side.add(logout);
        return side;
    }

    static void addNavItem(BencanaGUI gui, JPanel side, String label, VectorIcon.Kind icon, String key) {
        NavButton btn = new NavButton(label, icon);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> gui.navigateTo(key));
        gui.navButtons.put(key, btn);
        side.add(btn);
        side.add(Box.createVerticalStrut(4));
    }

    static void navigateTo(BencanaGUI gui, String key) {
        gui.currentPage = key;
        gui.contentCards.show(gui.content, key);
        gui.navButtons.forEach((k, btn) -> btn.setActive(k.equals(key)));
        if (gui.topbarTitleLabel != null) {
            gui.topbarTitleLabel.setText(gui.pageTitles.getOrDefault(key, "SIGAP"));
        }
        if (key.equals("alerts")) {
            gui.unreadAlerts = 0;
            NavButton alertBtn = gui.navButtons.get("alerts");
            if (alertBtn != null)
                alertBtn.setBadgeCount(0);
        }
        if (key.equals("reports"))
            gui.refreshReports();
        if (key.equals("clients"))
            gui.refreshCounts();
        if (key.equals("home") && gui.role.equals("PETUGAS")) {
            gui.refreshReports();
            gui.refreshCounts();
        }
    }

    static JPanel buildTopbar(BencanaGUI gui) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(SURFACE);
        bar.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(14, 28, 14, 28)));

        gui.topbarTitleLabel = new JLabel("Ringkasan");
        gui.topbarTitleLabel.setFont(font(Font.BOLD, 17));
        gui.topbarTitleLabel.setForeground(TEXT);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        gui.connectionBadge = new BadgeLabel("Terhubung", badgeForStatus("TERHUBUNG"));
        BadgeLabel roleBadge = new BadgeLabel(
                gui.role.equals("PETUGAS") ? "Petugas BPBD" : "Masyarakat",
                new BadgeColors(TEXT_SECONDARY, SURFACE_MUTED, BORDER));
        right.add(gui.connectionBadge);
        right.add(roleBadge);

        bar.add(gui.topbarTitleLabel, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    static JPanel buildStatusbar(BencanaGUI gui) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(SURFACE);
        p.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER),
                new EmptyBorder(7, 24, 7, 24)));
        gui.statusBar = new JLabel("Siap");
        gui.statusBar.setForeground(MUTED);
        gui.statusBar.setFont(font(Font.PLAIN, 11));

        String endpoint = gui.HOST + ":" + gui.TCP_PORT + (gui.udpPort > 0 ? "  •  UDP :" + gui.udpPort : "");
        JLabel tech = new JLabel(endpoint);
        tech.setForeground(MUTED);
        tech.setFont(mono(Font.PLAIN, 11));
        p.add(gui.statusBar, BorderLayout.WEST);
        p.add(tech, BorderLayout.EAST);
        return p;
    }

    static JPanel pageShell(BencanaGUI gui, String subtitle, JComponent headerAction) {
        JPanel p = new JPanel(new BorderLayout(0, 18));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(22, 28, 22, 28));
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        JLabel s = new JLabel(subtitle);
        s.setFont(font(Font.PLAIN, 13));
        s.setForeground(MUTED);
        top.add(s, BorderLayout.WEST);
        if (headerAction != null)
            top.add(headerAction, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);
        return p;
    }
}

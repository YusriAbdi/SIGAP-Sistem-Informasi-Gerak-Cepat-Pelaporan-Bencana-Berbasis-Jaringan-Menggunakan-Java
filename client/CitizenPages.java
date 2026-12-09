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
final class CitizenPages {
    static JPanel buildCitizenHome(BencanaGUI gui) {
        JPanel p = gui.pageShell("Laporkan kejadian darurat dan pantau peringatan resmi dari BPBD.", null);
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        // Banner utama bersih
        RoundedPanel banner = new RoundedPanel(12, SIDEBAR, null);
        banner.setLayout(new BorderLayout(20, 0));
        banner.setBorder(new EmptyBorder(24, 28, 24, 28));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 124));
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel bText = new JPanel();
        bText.setOpaque(false);
        bText.setLayout(new BoxLayout(bText, BoxLayout.Y_AXIS));
        JLabel bTitle = new JLabel("Ada kejadian darurat di sekitar Anda?");
        bTitle.setForeground(Color.WHITE);
        bTitle.setFont(font(Font.BOLD, 19));
        JLabel bSub = new JLabel(
                "Kirim laporan disertai lokasi dan keterangan agar petugas dapat segera menindaklanjuti.");
        bSub.setForeground(SIDEBAR_MUTED);
        bSub.setFont(font(Font.PLAIN, 12));
        bText.add(bTitle);
        bText.add(Box.createVerticalStrut(6));
        bText.add(bSub);

        ActionButton createBtn = new ActionButton("Buat Laporan",
                new VectorIcon(VectorIcon.Kind.PLUS, 15, Color.WHITE), ButtonVariant.PRIMARY);
        createBtn.addActionListener(e -> gui.navigateTo("submit"));
        JPanel btnWrap = new JPanel(new GridBagLayout());
        btnWrap.setOpaque(false);
        btnWrap.add(createBtn);

        banner.add(bText, BorderLayout.CENTER);
        banner.add(btnWrap, BorderLayout.EAST);

        // Dua kartu aksi
        JPanel tiles = new JPanel(new GridLayout(1, 2, 16, 0));
        tiles.setOpaque(false);
        tiles.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
        tiles.setAlignmentX(Component.LEFT_ALIGNMENT);
        tiles.add(actionTile("Kirim Laporan Bencana", "Isi formulir kejadian untuk mendapatkan kode laporan yang digunakan untuk memantau status penanganan.",
                VectorIcon.Kind.PLUS, () -> gui.navigateTo("submit")));
        tiles.add(actionTile("Cek Status Laporan", "Masukkan kode laporan untuk melihat tahap penanganan.",
                VectorIcon.Kind.SEARCH, () -> gui.navigateTo("status")));

        // Status penerima UDP
        RoundedPanel udpCard = new RoundedPanel(12, SURFACE, BORDER);
        udpCard.setLayout(new BorderLayout(14, 0));
        udpCard.setBorder(new EmptyBorder(16, 20, 16, 20));
        udpCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        udpCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedPanel bellBox = new RoundedPanel(8, SUCCESS_BG, SUCCESS_BORDER);
        bellBox.setPreferredSize(new Dimension(40, 40));
        bellBox.setLayout(new GridBagLayout());
        bellBox.add(new JLabel(new VectorIcon(VectorIcon.Kind.BELL, 18, SUCCESS_FG)));

        JPanel udpText = new JPanel();
        udpText.setOpaque(false);
        udpText.setLayout(new BoxLayout(udpText, BoxLayout.Y_AXIS));
        gui.citizenAlertSummaryLabel = new JLabel(gui.udpPort > 0 ? "Penerima Peringatan Dini Aktif" : "Penerima Peringatan Tidak Aktif");
        gui.citizenAlertSummaryLabel.setFont(font(Font.BOLD, 14));
        gui.citizenAlertSummaryLabel.setForeground(TEXT);
        gui.citizenUdpInfoLabel = new JLabel(gui.udpPort > 0 ? "Menerima peringatan melalui UDP Broadcast." : "Periksa port UDP dan firewall.");
        gui.citizenUdpInfoLabel.setFont(font(Font.PLAIN, 12));
        gui.citizenUdpInfoLabel.setForeground(MUTED);
        udpText.add(gui.citizenAlertSummaryLabel);
        udpText.add(Box.createVerticalStrut(3));
        udpText.add(gui.citizenUdpInfoLabel);

        ActionButton viewAlerts = new ActionButton("Lihat Riwayat", ButtonVariant.SECONDARY);
        viewAlerts.addActionListener(e -> gui.navigateTo("alerts"));
        JPanel vaWrap = new JPanel(new GridBagLayout());
        vaWrap.setOpaque(false);
        vaWrap.add(viewAlerts);

        udpCard.add(bellBox, BorderLayout.WEST);
        udpCard.add(udpText, BorderLayout.CENTER);
        udpCard.add(vaWrap, BorderLayout.EAST);

        // Laporan sesi ini (muncul jika warga sudah mengirim laporan)
        gui.homeRecentIdsWrap = new RoundedPanel(12, SURFACE, BORDER);
        gui.homeRecentIdsWrap.setLayout(new BorderLayout(10, 8));
        gui.homeRecentIdsWrap.setBorder(new EmptyBorder(14, 20, 14, 20));
        gui.homeRecentIdsWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        gui.homeRecentIdsWrap.setVisible(true);

        // JLabel recTitle = new JLabel("Bencana yang sedang terjadi!!!");
        // recTitle.setFont(font(Font.BOLD, 12));
        // recTitle.setForeground(TEXT_SECONDARY);

        // activeAlertsPanel = new JPanel();
        // activeAlertsPanel.setLayout(new BoxLayout(activeAlertsPanel, BoxLayout.Y_AXIS));
        // activeAlertsPanel.setOpaque(false);

        // homeRecentIdsWrap.add(recTitle, BorderLayout.NORTH);
        // homeRecentIdsWrap.add(activeAlertsPanel, BorderLayout.CENTER);

        body.add(banner);
        body.add(Box.createVerticalStrut(16));
        body.add(tiles);
        body.add(Box.createVerticalStrut(16));
        body.add(udpCard);
        body.add(Box.createVerticalStrut(16));
        // body.add(homeRecentIdsWrap);
        // body.add(Box.createVerticalGlue());

        p.add(body, BorderLayout.CENTER);
        return p;
    }

    static JPanel buildSubmitPage(BencanaGUI gui) {
        JPanel p = gui.pageShell("Lengkapi data kejadian dengan jelas agar petugas dapat merespons cepat.", null);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);

        RoundedPanel form = new RoundedPanel(12, SURFACE, BORDER);
        form.setLayout(new GridBagLayout());
        form.setBorder(new EmptyBorder(24, 28, 24, 28));
        form.setMaximumSize(new Dimension(760, Integer.MAX_VALUE));

        gui.nameField = new StyledTextField("Contoh: Budi Santoso");
        gui.typeCombo = new JComboBox<>(new String[] {
                "Banjir", "Gempa bumi", "Tanah longsor", "Kebakaran",
                "Angin kencang / puting beliung", "Pohon tumbang", "Lainnya"
        });
        styleComboBox(gui.typeCombo);
        gui.locationField = new StyledTextField("Contoh: Jl. Dago No. 42, Kec. Coblong");
        gui.descriptionArea = new JTextArea(5, 30);
        JScrollPane descScroll = new JScrollPane(gui.descriptionArea);
        styleTextArea(gui.descriptionArea, descScroll);

        gui.submitErrorLabel = inlineAlertLabel();

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 0, 5, 0);

        // Baris 0: error inline
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.weightx = 1;
        form.add(gui.submitErrorLabel, c);

        // Baris 1-2: Nama + Jenis (2 kolom)
        c.gridwidth = 1;
        c.weightx = 0.52;
        c.insets = new Insets(6, 0, 4, 12);
        c.gridx = 0;
        c.gridy = 1;
        form.add(fieldLabel("Nama Pelapor"), c);
        c.gridx = 0;
        c.gridy = 2;
        form.add(gui.nameField, c);

        c.weightx = 0.48;
        c.insets = new Insets(6, 12, 4, 0);
        c.gridx = 1;
        c.gridy = 1;
        form.add(fieldLabel("Jenis Bencana"), c);
        c.gridx = 1;
        c.gridy = 2;
        form.add(gui.typeCombo, c);

        // Baris 3-4: Lokasi (full width)
        c.gridwidth = 2;
        c.weightx = 1;
        c.insets = new Insets(10, 0, 4, 0);
        c.gridx = 0;
        c.gridy = 3;
        form.add(fieldLabel("Lokasi Kejadian"), c);
        c.gridx = 0;
        c.gridy = 4;
        form.add(gui.locationField, c);

        // Baris 5-6: Keterangan
        c.gridx = 0;
        c.gridy = 5;
        form.add(fieldLabel("Keterangan Kejadian"), c);
        c.gridx = 0;
        c.gridy = 6;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        form.add(descScroll, c);

        // Baris 7: Footer aksi
        c.gridy = 7;
        c.weighty = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(14, 0, 0, 0);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel note = new JLabel("Kode laporan dibuat otomatis setelah pengiriman berhasil.");
        note.setFont(font(Font.PLAIN, 11));
        note.setForeground(MUTED);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);
        ActionButton clear = new ActionButton("Bersihkan", ButtonVariant.SECONDARY);
        clear.addActionListener(e -> {
            gui.nameField.setText("");
            gui.locationField.setText("");
            gui.descriptionArea.setText("");
            hideInlineError(gui.submitErrorLabel);
        });
        ActionButton submit = new ActionButton("Kirim Laporan",
                new VectorIcon(VectorIcon.Kind.SEND, 14, Color.WHITE), ButtonVariant.PRIMARY);
        submit.addActionListener(e -> gui.submitReport());
        btns.add(clear);
        btns.add(submit);

        footer.add(note, BorderLayout.WEST);
        footer.add(btns, BorderLayout.EAST);
        form.add(footer, c);

        centerWrap.add(form, BorderLayout.NORTH);
        p.add(centerWrap, BorderLayout.CENTER);
        return p;
    }

    static JPanel buildStatusPage(BencanaGUI gui) {
        JPanel p = gui.pageShell("Masukkan kode laporan yang diberikan (misalnya SIG-K8MP-7X2A) untuk melihat detail dan status terkini.", null);
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);

        RoundedPanel searchCard = new RoundedPanel(12, SURFACE, BORDER);
        searchCard.setLayout(new BorderLayout(12, 10));
        searchCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel inputRow = new JPanel(new BorderLayout(12, 0));
        inputRow.setOpaque(false);
        gui.statusIdField = new StyledTextField("Masukkan kode laporan, contoh: SIG-K8MP-7X2A");
        gui.statusIdField.addActionListener(e -> gui.checkStatus());
        ActionButton checkBtn = new ActionButton("Cari Status",
                new VectorIcon(VectorIcon.Kind.SEARCH, 14, Color.WHITE), ButtonVariant.PRIMARY);
        checkBtn.setPreferredSize(new Dimension(130, 40));
        checkBtn.addActionListener(e -> gui.checkStatus());
        inputRow.add(gui.statusIdField, BorderLayout.CENTER);
        inputRow.add(checkBtn, BorderLayout.EAST);

        gui.statusChipsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        gui.statusChipsRow.setOpaque(false);
        gui.statusChipsRow.setVisible(false);

        searchCard.add(fieldLabel("Kode Laporan"), BorderLayout.NORTH);
        searchCard.add(inputRow, BorderLayout.CENTER);
        searchCard.add(gui.statusChipsRow, BorderLayout.SOUTH);

        gui.statusResultHost = new JPanel(new BorderLayout());
        gui.statusResultHost.setOpaque(false);
        gui.showStatusEmptyState("Masukkan kode laporan pada kolom di atas untuk memeriksa status.");

        body.add(searchCard, BorderLayout.NORTH);
        body.add(gui.statusResultHost, BorderLayout.CENTER);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    static void showStatusEmptyState(BencanaGUI gui, String message) {
        gui.statusResultHost.removeAll();
        RoundedPanel empty = new RoundedPanel(12, SURFACE, BORDER);
        empty.setLayout(new GridBagLayout());
        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        JLabel ic = new JLabel(new VectorIcon(VectorIcon.Kind.SEARCH, 28, BORDER_STRONG));
        ic.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel txt = new JLabel(message);
        txt.setFont(font(Font.PLAIN, 13));
        txt.setForeground(MUTED);
        txt.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(ic);
        inner.add(Box.createVerticalStrut(10));
        inner.add(txt);
        empty.add(inner);
        gui.statusResultHost.add(empty, BorderLayout.CENTER);
        gui.statusResultHost.revalidate();
        gui.statusResultHost.repaint();
    }

    static void renderStatusResult(BencanaGUI gui, String raw) {
        Map<String, String> map = parseKeyValues(raw);
        if (!map.containsKey("ID")) {
            gui.showStatusEmptyState(raw);
            return;
        }

        gui.statusResultHost.removeAll();
        RoundedPanel card = new RoundedPanel(12, SURFACE, BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 24, 22, 24));

        // Header: ID + Waktu + Badge Status
        JPanel head = new JPanel(new BorderLayout(12, 0));
        head.setOpaque(false);
        head.setAlignmentX(Component.LEFT_ALIGNMENT);
        head.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        JLabel idLbl = new JLabel(map.get("ID"));
        idLbl.setFont(mono(Font.BOLD, 18));
        idLbl.setForeground(TEXT);
        JLabel timeLbl = new JLabel("•  " + map.getOrDefault("Waktu", "-"));
        timeLbl.setFont(font(Font.PLAIN, 12));
        timeLbl.setForeground(MUTED);
        left.add(idLbl);
        left.add(timeLbl);

        String status = map.getOrDefault("Status", "MENUNGGU");
        BadgeLabel badge = new BadgeLabel(formatStatusLabel(status), badgeForStatus(status));
        head.add(left, BorderLayout.WEST);
        head.add(badge, BorderLayout.EAST);

        // Progress stepper
        JPanel stepper = gui.buildStatusStepper(status);
        stepper.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Detail grid
        RoundedPanel infoGrid = new RoundedPanel(10, SURFACE_SUBTLE, BORDER);
        infoGrid.setLayout(new GridBagLayout());
        infoGrid.setBorder(new EmptyBorder(16, 18, 16, 18));
        infoGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(5, 0, 5, 16);

        gui.addMetaRow(infoGrid, g, 0, "Pelapor", map.getOrDefault("Pelapor", "-"));
        gui.addMetaRow(infoGrid, g, 1, "Jenis Bencana", map.getOrDefault("Jenis bencana", "-"));
        gui.addMetaRow(infoGrid, g, 2, "Lokasi", map.getOrDefault("Lokasi", "-"));
        gui.addMetaRow(infoGrid, g, 3, "Keterangan", map.getOrDefault("Keterangan", "-"));

        card.add(head);
        card.add(Box.createVerticalStrut(18));
        card.add(stepper);
        card.add(Box.createVerticalStrut(18));
        card.add(infoGrid);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(card, BorderLayout.NORTH);
        gui.statusResultHost.add(wrap, BorderLayout.CENTER);
        gui.statusResultHost.revalidate();
        gui.statusResultHost.repaint();
    }

    static JPanel buildStatusStepper(BencanaGUI gui, String status) {
        String s = status.trim().toUpperCase(Locale.ROOT);
        if (s.equals("DITOLAK")) {
            RoundedPanel rej = new RoundedPanel(8, DANGER_BG, DANGER_BORDER);
            rej.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
            rej.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            rej.add(new JLabel(new VectorIcon(VectorIcon.Kind.ALERT, 16, DANGER_FG)));
            JLabel lbl = new JLabel("Laporan ditolak oleh petugas BPBD.");
            lbl.setFont(font(Font.BOLD, 12));
            lbl.setForeground(DANGER_FG);
            rej.add(lbl);
            return rej;
        }

        String[] steps = { "MENUNGGU", "PROSES_VERIFIKASI", "SEDANG_DITANGANI", "SELESAI" };
        int activeIdx = 0;
        for (int i = 0; i < steps.length; i++) {
            if (steps[i].equals(s)) {
                activeIdx = i;
                break;
            }
        }

        JPanel bar = new JPanel(new GridLayout(1, 4, 10, 0));
        bar.setOpaque(false);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        for (int i = 0; i < steps.length; i++) {
            boolean passed = i <= activeIdx;
            Color bg = passed ? (i == activeIdx ? PRIMARY_SOFT : SUCCESS_BG) : SURFACE_SUBTLE;
            Color br = passed ? (i == activeIdx ? PRIMARY_BORDER : SUCCESS_BORDER) : BORDER;
            Color fg = passed ? (i == activeIdx ? PRIMARY_HOVER : SUCCESS_FG) : MUTED;

            RoundedPanel step = new RoundedPanel(8, bg, br);
            step.setLayout(new BorderLayout(6, 0));
            step.setBorder(new EmptyBorder(8, 10, 8, 10));
            JLabel num = new JLabel((i + 1) + ". " + formatStatusLabel(steps[i]));
            num.setFont(font(passed ? Font.BOLD : Font.PLAIN, 12));
            num.setForeground(fg);
            step.add(num, BorderLayout.CENTER);
            bar.add(step);
        }
        return bar;
    }

    static void addMetaRow(BencanaGUI gui, JPanel panel, GridBagConstraints g, int row, String label, String value) {
        g.gridy = row;
        g.gridx = 0;
        g.weightx = 0;
        g.fill = GridBagConstraints.NONE;
        JLabel l = new JLabel(label);
        l.setFont(font(Font.BOLD, 12));
        l.setForeground(MUTED);
        l.setPreferredSize(new Dimension(120, 20));
        panel.add(l, g);

        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        JTextArea v = new JTextArea(value);
        v.setEditable(false);
        v.setOpaque(false);
        v.setLineWrap(true);
        v.setWrapStyleWord(true);
        v.setFont(font(Font.PLAIN, 13));
        v.setForeground(TEXT);
        v.setBorder(null);
        panel.add(v, g);
    }

    static JPanel buildCitizenAlertsPage(BencanaGUI gui) {
        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topRight.setOpaque(false);
        gui.alertCountLabel = new JLabel("0 peringatan");
        gui.alertCountLabel.setFont(font(Font.BOLD, 12));
        gui.alertCountLabel.setForeground(TEXT_SECONDARY);
        gui.clearAlertsBtn = new ActionButton("Bersihkan Riwayat", ButtonVariant.SECONDARY);
        gui.clearAlertsBtn.setEnabled(false);
        gui.clearAlertsBtn.addActionListener(e -> gui.clearAlertFeed());
        topRight.add(gui.alertCountLabel);
        topRight.add(gui.clearAlertsBtn);

        JPanel p = gui.pageShell("Peringatan darurat yang diterima selama aplikasi terhubung ke server.", topRight);

        gui.alertFeedPanel = new JPanel();
        gui.alertFeedPanel.setBackground(BG);
        gui.alertFeedPanel.setLayout(
            new BoxLayout(gui.alertFeedPanel, BoxLayout.Y_AXIS)
        );

        gui.loadSavedAlertFeed();

        JScrollPane scroll = new JScrollPane(gui.alertFeedPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        styleScrollPane(scroll);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    static void showEmptyAlertFeed(BencanaGUI gui) {
        gui.alertFeedPanel.removeAll();
        RoundedPanel empty = new RoundedPanel(12, SURFACE, BORDER);
        empty.setLayout(new GridBagLayout());
        empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        empty.setPreferredSize(new Dimension(400, 240));

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        JLabel ic = new JLabel(new VectorIcon(VectorIcon.Kind.BELL, 30, BORDER_STRONG));
        ic.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel t = new JLabel("Belum ada peringatan yang diterima");
        t.setFont(font(Font.BOLD, 14));
        t.setForeground(TEXT);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel s = new JLabel("Biarkan aplikasi tetap terbuka agar dapat menerima siaran UDP dari BPBD.");
        s.setFont(font(Font.PLAIN, 12));
        s.setForeground(MUTED);
        s.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(ic);
        inner.add(Box.createVerticalStrut(10));
        inner.add(t);
        inner.add(Box.createVerticalStrut(4));
        inner.add(s);
        empty.add(inner);
        gui.alertFeedPanel.add(empty);
        gui.alertFeedPanel.revalidate();
        gui.alertFeedPanel.repaint();
    }

    static void clearAlertFeed(BencanaGUI gui) {
        if (!LocalStorage.clear("peringatan.txt")) {
            showFeedback(gui, "Gagal", "Riwayat tidak dapat dihapus.", true);
            return;
        }
        gui.totalAlertsReceived = 0;
        gui.unreadAlerts = 0;
        if (gui.alertCountLabel != null)
            gui.alertCountLabel.setText("0 peringatan");
        if (gui.clearAlertsBtn != null)
            gui.clearAlertsBtn.setEnabled(false);
        NavButton b = gui.navButtons.get("alerts");
        if (b != null)
            b.setBadgeCount(0);
        gui.showEmptyAlertFeed();
    }
}

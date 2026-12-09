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
final class OfficerPages {
    static JPanel buildOfficerHome(BencanaGUI gui) {
        ActionButton refreshAll = new ActionButton("Perbarui Data",
                new VectorIcon(VectorIcon.Kind.REFRESH, 14, TEXT), ButtonVariant.SECONDARY);
        refreshAll.addActionListener(e -> {
            gui.refreshReports();
            gui.refreshCounts();
        });

        JPanel p = gui.pageShell("Pantau laporan masyarakat yang masuk dan status koneksi aktif.", refreshAll);
        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);

        JPanel kpis = new JPanel(new GridLayout(1, 4, 14, 0));
        kpis.setOpaque(false);
        gui.kpiTotalLabel = new JLabel("0");
        gui.kpiPendingLabel = new JLabel("0");
        gui.kpiProgressLabel = new JLabel("0");
        gui.kpiActiveLabel = new JLabel("0");
        kpis.add(statCard("TOTAL LAPORAN", gui.kpiTotalLabel, VectorIcon.Kind.LIST, PRIMARY, PRIMARY_SOFT, PRIMARY_BORDER));
        kpis.add(statCard("MENUNGGU", gui.kpiPendingLabel, VectorIcon.Kind.CLOCK, WARNING_FG, WARNING_BG, WARNING_BORDER));
        kpis.add(statCard("DITANGANI", gui.kpiProgressLabel, VectorIcon.Kind.ALERT, ORANGE_FG, ORANGE_BG, ORANGE_BORDER));
        kpis.add(statCard("CLIENT AKTIF", gui.kpiActiveLabel, VectorIcon.Kind.USERS, SUCCESS_FG, SUCCESS_BG,
                SUCCESS_BORDER));
        body.add(kpis, BorderLayout.NORTH);

        JPanel split = new JPanel(new BorderLayout(16, 0));
        split.setOpaque(false);

        RoundedPanel recentCard = new RoundedPanel(12, SURFACE, BORDER);
        recentCard.setLayout(new BorderLayout(0, 12));
        recentCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        JPanel rcHead = new JPanel(new BorderLayout());
        rcHead.setOpaque(false);
        JLabel rcTitle = new JLabel("Laporan Terbaru");
        rcTitle.setFont(font(Font.BOLD, 15));
        rcTitle.setForeground(TEXT);
        ActionButton viewAll = new ActionButton("Lihat Semua",
                new VectorIcon(VectorIcon.Kind.CHEVRON_RIGHT, 14, TEXT_SECONDARY), ButtonVariant.GHOST);
        viewAll.setHorizontalTextPosition(SwingConstants.LEFT);
        viewAll.addActionListener(e -> gui.navigateTo("reports"));
        rcHead.add(rcTitle, BorderLayout.WEST);
        rcHead.add(viewAll, BorderLayout.EAST);

        gui.recentReportsList = new JPanel();
        gui.recentReportsList.setOpaque(false);
        gui.recentReportsList.setLayout(new BoxLayout(gui.recentReportsList, BoxLayout.Y_AXIS));
        JScrollPane rcScroll = new JScrollPane(gui.recentReportsList);
        rcScroll.setBorder(null);
        rcScroll.getViewport().setBackground(SURFACE);
        styleScrollPane(rcScroll);

        recentCard.add(rcHead, BorderLayout.NORTH);
        recentCard.add(rcScroll, BorderLayout.CENTER);

        RoundedPanel quickCard = new RoundedPanel(12, SURFACE, BORDER);
        quickCard.setPreferredSize(new Dimension(280, 0));
        quickCard.setLayout(new BoxLayout(quickCard, BoxLayout.Y_AXIS));
        quickCard.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel qTitle = new JLabel("Aksi Cepat");
        qTitle.setFont(font(Font.BOLD, 15));
        qTitle.setForeground(TEXT);
        qTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel qSub = new JLabel("Akses langsung ke tugas utama petugas.");
        qSub.setFont(font(Font.PLAIN, 12));
        qSub.setForeground(MUTED);
        qSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        quickCard.add(qTitle);
        quickCard.add(Box.createVerticalStrut(4));
        quickCard.add(qSub);
        quickCard.add(Box.createVerticalStrut(16));
        quickCard.add(gui.quickActionRow("Kelola Laporan", "Verifikasi & ubah status", VectorIcon.Kind.LIST,
                () -> gui.navigateTo("reports")));
        quickCard.add(Box.createVerticalStrut(10));
        quickCard.add(gui.quickActionRow("Kirim Peringatan", "Kirim informasi peringatan kepada masyarakat.", VectorIcon.Kind.BELL,
                () -> gui.navigateTo("alert")));
        quickCard.add(Box.createVerticalStrut(10));
        quickCard.add(gui.quickActionRow("Client Aktif", "Pantau pengguna terhubung", VectorIcon.Kind.USERS,
                () -> gui.navigateTo("clients")));
        quickCard.add(Box.createVerticalGlue());

        split.add(recentCard, BorderLayout.CENTER);
        split.add(quickCard, BorderLayout.EAST);
        body.add(split, BorderLayout.CENTER);

        p.add(body, BorderLayout.CENTER);
        return p;
    }

    static JPanel quickActionRow(BencanaGUI gui, String title, String sub, VectorIcon.Kind icon, Runnable action) {
        RoundedPanel row = new RoundedPanel(8, SURFACE_SUBTLE, BORDER);
        row.setLayout(new BorderLayout(10, 0));
        row.setBorder(new EmptyBorder(11, 12, 11, 12));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel ic = new JLabel(new VectorIcon(icon, 16, PRIMARY));
        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(font(Font.BOLD, 13));
        t.setForeground(TEXT);
        JLabel d = new JLabel(sub);
        d.setFont(font(Font.PLAIN, 11));
        d.setForeground(MUTED);
        txt.add(t);
        txt.add(d);

        row.add(ic, BorderLayout.WEST);
        row.add(txt, BorderLayout.CENTER);
        row.add(new JLabel(new VectorIcon(VectorIcon.Kind.CHEVRON_RIGHT, 14, MUTED)), BorderLayout.EAST);

        row.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                row.setColors(PRIMARY_SOFT, PRIMARY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                row.setColors(SURFACE_SUBTLE, BORDER);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });
        return row;
    }

    static JPanel buildReportsPage(BencanaGUI gui) {
        JPanel p = gui.pageShell("Klik baris laporan untuk melihat keterangan lengkap atau memperbarui status.", null);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);

        // Toolbar filter
        RoundedPanel toolbar = new RoundedPanel(10, SURFACE, BORDER);
        toolbar.setLayout(new BorderLayout(12, 0));
        toolbar.setBorder(new EmptyBorder(12, 14, 12, 14));

        gui.reportSearchField = new StyledTextField("Cari kode, nama pelapor, jenis, atau lokasi...");
        gui.reportSearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                gui.applyReportFilters();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                gui.applyReportFilters();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                gui.applyReportFilters();
            }
        });

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightTools.setOpaque(false);
        gui.reportStatusFilter = new JComboBox<>(
                new String[] { "Semua Status", "MENUNGGU", "PROSES_VERIFIKASI", "SEDANG_DITANGANI", "SELESAI", "DITOLAK" });
        styleComboBox(gui.reportStatusFilter);
        gui.reportStatusFilter.setPreferredSize(new Dimension(180, 40));
        gui.reportStatusFilter.addActionListener(e -> gui.applyReportFilters());

        ActionButton refresh = new ActionButton("Perbarui",
                new VectorIcon(VectorIcon.Kind.REFRESH, 14, TEXT), ButtonVariant.SECONDARY);
        refresh.setPreferredSize(new Dimension(115, 40));
        refresh.addActionListener(e -> gui.refreshReports());

        rightTools.add(gui.reportStatusFilter);
        rightTools.add(refresh);
        toolbar.add(gui.reportSearchField, BorderLayout.CENTER);
        toolbar.add(rightTools, BorderLayout.EAST);

        // Tabel laporan
        RoundedPanel tableCard = new RoundedPanel(12, SURFACE, BORDER);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(6, 6, 6, 6));

        String[] cols = { "ID", "Pelapor", "Jenis Bencana", "Lokasi", "Status", "Waktu" };
        gui.reportModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        gui.reportTable = new JTable(gui.reportModel);
        styleTable(gui.reportTable);
        gui.reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        gui.reportTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                gui.updateDetailPanelFromSelection();
        });
        gui.reportTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && gui.reportTable.getSelectedRow() >= 0) {
                    gui.updateSelectedReport();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(gui.reportTable);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(SURFACE);
        styleScrollPane(scroll);
        tableCard.add(scroll, BorderLayout.CENTER);

        // Panel detail laporan terpilih
        RoundedPanel detailCard = new RoundedPanel(12, SURFACE, BORDER);
        detailCard.setLayout(new BorderLayout(16, 10));
        detailCard.setBorder(new EmptyBorder(16, 20, 16, 20));
        detailCard.setPreferredSize(new Dimension(0, 165));

        JPanel detailTop = new JPanel(new BorderLayout(10, 0));
        detailTop.setOpaque(false);
        JPanel idGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        idGroup.setOpaque(false);
        gui.detailIdLabel = new JLabel("Pilih laporan pada tabel");
        gui.detailIdLabel.setFont(font(Font.BOLD, 15));
        gui.detailIdLabel.setForeground(TEXT);
        gui.detailStatusBadge = new BadgeLabel("—", badgeForStatus(""));
        gui.detailStatusBadge.setVisible(false);
        idGroup.add(gui.detailIdLabel);
        idGroup.add(gui.detailStatusBadge);

        gui.detailUpdateBtn = new ActionButton("Ubah Status", ButtonVariant.PRIMARY);
        gui.detailUpdateBtn.setEnabled(false);
        gui.detailUpdateBtn.addActionListener(e -> gui.updateSelectedReport());
        detailTop.add(idGroup, BorderLayout.WEST);
        detailTop.add(gui.detailUpdateBtn, BorderLayout.EAST);

        JPanel detailContent = new JPanel(new BorderLayout(0, 6));
        detailContent.setOpaque(false);
        gui.detailMetaLabel = new JLabel("Belum ada laporan yang dipilih.");
        gui.detailMetaLabel.setFont(font(Font.PLAIN, 12));
        gui.detailMetaLabel.setForeground(MUTED);

        gui.detailDescArea = new JTextArea();
        gui.detailDescArea.setEditable(false);
        gui.detailDescArea.setOpaque(false);
        gui.detailDescArea.setLineWrap(true);
        gui.detailDescArea.setWrapStyleWord(true);
        gui.detailDescArea.setFont(font(Font.PLAIN, 13));
        gui.detailDescArea.setForeground(TEXT_SECONDARY);
        JScrollPane descScroll = new JScrollPane(gui.detailDescArea);
        descScroll.setBorder(null);
        descScroll.setOpaque(false);
        descScroll.getViewport().setOpaque(false);
        styleScrollPane(descScroll);

        detailContent.add(gui.detailMetaLabel, BorderLayout.NORTH);
        detailContent.add(descScroll, BorderLayout.CENTER);

        detailCard.add(detailTop, BorderLayout.NORTH);
        detailCard.add(detailContent, BorderLayout.CENTER);

        body.add(toolbar, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        body.add(detailCard, BorderLayout.SOUTH);

        p.add(body, BorderLayout.CENTER);
        return p;
    }

    static JPanel buildAlertPage(BencanaGUI gui) {
        JPanel p = gui.pageShell("Sebarkan peringatan darurat ke seluruh masyarakat yang terhubung.",
                null);

        JPanel split = new JPanel(new GridBagLayout());
        split.setOpaque(false);
        GridBagConstraints sc = new GridBagConstraints();
        sc.fill = GridBagConstraints.BOTH;
        sc.weighty = 1;

        // Kolom kiri: Form peringatan
        RoundedPanel form = new RoundedPanel(12, SURFACE, BORDER);
        form.setLayout(new GridBagLayout());
        form.setBorder(new EmptyBorder(22, 24, 22, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 0, 6, 0);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.gridx = 0;

        gui.alertTypeCombo = new JComboBox<>(new String[] { "Banjir", "Gempa bumi", "Tanah longsor", "Kebakaran",
                "Angin kencang", "Peringatan umum" });
        styleComboBox(gui.alertTypeCombo);
        gui.alertLevelCombo = new JComboBox<>(new String[] { "INFORMASI", "WASPADA", "SIAGA", "AWAS" });
        styleComboBox(gui.alertLevelCombo);
        gui.alertLocationField = new StyledTextField("Contoh: Kec. Coblong, Kota Bandung");
        gui.alertMessageArea = new JTextArea(5, 28);
        JScrollPane sp = new JScrollPane(gui.alertMessageArea);
        styleTextArea(gui.alertMessageArea, sp);

        int y = 0;
        form.add(fieldLabel("Jenis Bencana"), row(c, y++));
        form.add(gui.alertTypeCombo, row(c, y++));
        form.add(fieldLabel("Tingkat Peringatan"), row(c, y++));
        form.add(gui.alertLevelCombo, row(c, y++));
        form.add(fieldLabel("Lokasi Terdampak"), row(c, y++));
        form.add(gui.alertLocationField, row(c, y++));
        form.add(fieldLabel("Pesan / Imbauan kepada Masyarakat"), row(c, y++));

        c.gridy = y++;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        form.add(sp, c);

        c.gridy = y;
        c.weighty = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(12, 0, 0, 0);
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        JLabel note = new JLabel("Pastikan informasi peringatan sudah benar sebelum dikirim.");
        note.setFont(font(Font.PLAIN, 11));
        note.setForeground(MUTED);
        ActionButton send = new ActionButton("Kirim Peringatan",
                new VectorIcon(VectorIcon.Kind.SEND, 14, Color.WHITE), ButtonVariant.PRIMARY);
        send.addActionListener(e -> gui.sendAlert());
        actions.add(note, BorderLayout.WEST);
        actions.add(send, BorderLayout.EAST);
        form.add(actions, c);

        // Kolom kanan: Pratinjau live
        JPanel previewWrap = new JPanel(new BorderLayout(0, 12));
        previewWrap.setOpaque(false);
        previewWrap.setBorder(new EmptyBorder(0, 18, 0, 0));

        RoundedPanel previewBox = new RoundedPanel(12, SURFACE, BORDER);
        previewBox.setLayout(new BorderLayout(0, 14));
        previewBox.setBorder(new EmptyBorder(20, 22, 20, 22));
        JLabel pTitle = new JLabel("Pratinjau Tampilan Warga");
        pTitle.setFont(font(Font.BOLD, 14));
        pTitle.setForeground(TEXT);

        gui.alertPreviewCard = new RoundedPanel(10, SURFACE_SUBTLE, BORDER);
        gui.alertPreviewCard.setLeftAccent(INFO_FG, 4);
        gui.alertPreviewCard.setLayout(new BorderLayout(0, 10));
        gui.alertPreviewCard.setBorder(new EmptyBorder(14, 18, 14, 16));

        JPanel prevHead = new JPanel(new BorderLayout());
        prevHead.setOpaque(false);
        JLabel prevTitle = new JLabel("PERINGATAN BENCANA BPBD");
        prevTitle.setFont(font(Font.BOLD, 12));
        prevTitle.setForeground(TEXT);
        gui.alertPreviewBadge = new BadgeLabel("INFORMASI", badgeForStatus("INFORMASI"));
        prevHead.add(prevTitle, BorderLayout.WEST);
        prevHead.add(gui.alertPreviewBadge, BorderLayout.EAST);

        gui.alertPreviewMeta = new JLabel("Banjir  •  Lokasi belum diisi");
        gui.alertPreviewMeta.setFont(font(Font.BOLD, 12));
        gui.alertPreviewMeta.setForeground(TEXT_SECONDARY);

        gui.alertPreviewBody = new JTextArea("Pratinjau isi peringatan yang akan diterima masyarakat.");
        gui.alertPreviewBody.setEditable(false);
        gui.alertPreviewBody.setOpaque(false);
        gui.alertPreviewBody.setLineWrap(true);
        gui.alertPreviewBody.setWrapStyleWord(true);
        gui.alertPreviewBody.setFont(font(Font.PLAIN, 12));
        gui.alertPreviewBody.setForeground(MUTED);

        JPanel prevContent = new JPanel(new BorderLayout(0, 6));
        prevContent.setOpaque(false);
        prevContent.add(gui.alertPreviewMeta, BorderLayout.NORTH);
        prevContent.add(gui.alertPreviewBody, BorderLayout.CENTER);

        gui.alertPreviewCard.add(prevHead, BorderLayout.NORTH);
        gui.alertPreviewCard.add(prevContent, BorderLayout.CENTER);

        JLabel pFoot = new JLabel(
                "<html>Peringatan akan muncul secara instan sebagai notifikasi pada aplikasi masyarakat yang sedang terhubung.</html>");
        pFoot.setFont(font(Font.PLAIN, 12));
        pFoot.setForeground(MUTED);

        previewBox.add(pTitle, BorderLayout.NORTH);
        previewBox.add(gui.alertPreviewCard, BorderLayout.CENTER);
        previewBox.add(pFoot, BorderLayout.SOUTH);

        previewWrap.add(previewBox, BorderLayout.NORTH);

        // Live preview listeners
        Runnable syncPreview = gui::updateAlertPreview;
        gui.alertTypeCombo.addActionListener(e -> syncPreview.run());
        gui.alertLevelCombo.addActionListener(e -> syncPreview.run());
        DocumentListener dl = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                syncPreview.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                syncPreview.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                syncPreview.run();
            }
        };
        gui.alertLocationField.getDocument().addDocumentListener(dl);
        gui.alertMessageArea.getDocument().addDocumentListener(dl);
        gui.updateAlertPreview();

        sc.gridx = 0;
        sc.weightx = 0.58;
        split.add(form, sc);
        sc.gridx = 1;
        sc.weightx = 0.42;
        split.add(previewWrap, sc);
        p.add(split, BorderLayout.CENTER);
        return p;
    }

    static void updateAlertPreview(BencanaGUI gui) {
        String jenis = String.valueOf(gui.alertTypeCombo.getSelectedItem());
        String level = String.valueOf(gui.alertLevelCombo.getSelectedItem());
        String lokasi = gui.alertLocationField.getText().trim();
        String pesan = gui.alertMessageArea.getText().trim();
        BadgeColors bc = badgeForStatus(level);

        gui.alertPreviewCard.setLeftAccent(bc.fg(), 4);
        gui.alertPreviewBadge.updateBadge(level, bc);
        gui.alertPreviewMeta.setText(jenis + "  •  " + (lokasi.isEmpty() ? "Lokasi belum diisi" : lokasi));
        gui.alertPreviewBody.setText(pesan.isEmpty() ? "Pratinjau isi peringatan yang akan diterima masyarakat" : pesan);
        gui.alertPreviewBody.setForeground(pesan.isEmpty() ? MUTED : TEXT);
    }

    static JPanel buildClientsPage(BencanaGUI gui) {
        ActionButton refresh = new ActionButton("Perbarui Jumlah",
                new VectorIcon(VectorIcon.Kind.REFRESH, 14, TEXT), ButtonVariant.SECONDARY);
        refresh.addActionListener(e -> gui.refreshCounts());

        JPanel p = gui.pageShell("Pantau jumlah pengguna yang sedang terhubung ke sistem.", refresh);
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setOpaque(false);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);

        gui.clientTotalLabel = new JLabel("0");
        gui.clientCitizenLabel = new JLabel("0");
        gui.clientOfficerLabel = new JLabel("0");

        cards.add(statCard("TOTAL CLIENT AKTIF", gui.clientTotalLabel, VectorIcon.Kind.USERS, PRIMARY, PRIMARY_SOFT,
                PRIMARY_BORDER));
        cards.add(statCard("MASYARAKAT", gui.clientCitizenLabel, VectorIcon.Kind.BELL, SUCCESS_FG, SUCCESS_BG,
                SUCCESS_BORDER));
        cards.add(statCard("PETUGAS BPBD", gui.clientOfficerLabel, VectorIcon.Kind.SHIELD, TEXT_SECONDARY, SURFACE_MUTED,
                BORDER));

        RoundedPanel infoCard = new RoundedPanel(12, SURFACE, BORDER);
        infoCard.setLayout(new BorderLayout(14, 0));
        infoCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        infoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
        infoCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedPanel ic = new RoundedPanel(8, PRIMARY_SOFT, PRIMARY_BORDER);
        ic.setPreferredSize(new Dimension(38, 38));
        ic.setLayout(new GridBagLayout());
        ic.add(new JLabel(new VectorIcon(VectorIcon.Kind.INFO, 18, PRIMARY)));
        JPanel icWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        icWrap.setOpaque(false);
        icWrap.add(ic);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel h = new JLabel("Status Koneksi Pengguna");
        h.setFont(font(Font.BOLD, 14));
        h.setForeground(TEXT);
        JLabel d = new JLabel(
                "<html>Menampilkan jumlah pengguna yang sedang terhubung. Pengguna yang keluar atau terputus tidak lagi dihitung sebagai pengguna aktif.</html>");
        d.setFont(font(Font.PLAIN, 12));
        d.setForeground(MUTED);
        text.add(h);
        text.add(Box.createVerticalStrut(4));
        text.add(d);

        infoCard.add(icWrap, BorderLayout.WEST);
        infoCard.add(text, BorderLayout.CENTER);

        body.add(cards);
        body.add(Box.createVerticalStrut(16));
        body.add(infoCard);
        body.add(Box.createVerticalGlue());

        p.add(body, BorderLayout.CENTER);
        return p;
    }
}

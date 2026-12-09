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

/**
 * Antarmuka desktop Java Swing untuk masyarakat dan petugas BPBD.
 */
public class BencanaGUI extends JFrame {
    static final String HOST = config.NetworkConfig.HOST;
    static final int TCP_PORT = config.NetworkConfig.TCP_PORT;

    final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "gui-network-worker");
        t.setDaemon(true);
        return t;
    });

    NetworkClient network;
    UDPAlertReceiver udpReceiver;
    Thread udpThread;
    int udpPort = 0;

    String role = "";
    String username = "";

    // Navigasi & layout utama
    JPanel content;
    CardLayout contentCards;
    final Map<String, NavButton> navButtons = new LinkedHashMap<>();
    final Map<String, String> pageTitles = new LinkedHashMap<>();
    String currentPage = "home";
    JLabel topbarTitleLabel;
    BadgeLabel connectionBadge;
    JLabel statusBar;

    // Welcome & login
    CardLayout authCards;
    JPanel authPanel;
    JLabel welcomeErrorLabel;
    JLabel loginErrorLabel;
    StyledTextField loginUserField;
    StyledPasswordField loginPassField;
    ActionButton loginSubmitBtn;

    // Data laporan petugas
    record ReportRow(String id, String reporter, String type, String location,
            String description, String status, String time) {
    }

    final List<ReportRow> allReports = new ArrayList<>();
    final List<ReportRow> filteredReports = new ArrayList<>();
    DefaultTableModel reportModel;
    JTable reportTable;
    StyledTextField reportSearchField;
    JComboBox<String> reportStatusFilter;
    JLabel detailIdLabel;
    BadgeLabel detailStatusBadge;
    JLabel detailMetaLabel;
    JTextArea detailDescArea;
    ActionButton detailUpdateBtn;
    ReportRow selectedReport;

    // KPI & ringkasan petugas
    JLabel kpiTotalLabel;
    JLabel kpiPendingLabel;
    JLabel kpiProgressLabel;
    JLabel kpiActiveLabel;
    JPanel recentReportsList;
    JLabel clientTotalLabel;
    JLabel clientCitizenLabel;
    JLabel clientOfficerLabel;

    // Form kirim peringatan petugas
    JComboBox<String> alertTypeCombo;
    JComboBox<String> alertLevelCombo;
    StyledTextField alertLocationField;
    JTextArea alertMessageArea;
    RoundedPanel alertPreviewCard;
    BadgeLabel alertPreviewBadge;
    JLabel alertPreviewMeta;
    JTextArea alertPreviewBody;

    // Masyarakat: kirim laporan, cek status, riwayat peringatan
    StyledTextField nameField;
    JComboBox<String> typeCombo;
    StyledTextField locationField;
    JTextArea descriptionArea;
    JLabel submitErrorLabel;
    final List<String> sessionReportIds = new ArrayList<>();
    JPanel homeRecentIdsWrap;
    JPanel homeRecentIdsRow;
    JPanel statusChipsRow;
    JLabel citizenAlertSummaryLabel;
    JLabel citizenUdpInfoLabel;

    StyledTextField statusIdField;
    JPanel statusResultHost;
    JPanel alertFeedPanel;
    JPanel activeAlertsPanel;
    JLabel alertCountLabel;
    ActionButton clearAlertsBtn;
    int totalAlertsReceived = 0;
    int unreadAlerts = 0;

    private BencanaGUI() {
        super("SIGAP — Sistem Informasi Gerak Cepat Pelaporan Bencana Berbasis Jaringan Menggunakan Java");
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1040, 680));
        setSize(1220, 780);
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });
        showWelcome();
    }

    // ==================== WELCOME & LOGIN ====================

    void showWelcome() { AuthPages.showWelcome(this); }

    JPanel buildRoleChooserCard() { return AuthPages.buildRoleChooserCard(this); }

    JPanel roleOptionCard(String title, String desc, VectorIcon.Kind iconKind, Runnable onClick) { return AuthPages.roleOptionCard(this, title, desc, iconKind, onClick); }

    JPanel buildOfficerLoginCard() { return AuthPages.buildOfficerLoginCard(this); }

    void connectAs(String selectedRole) {
        hideInlineError(welcomeErrorLabel);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        worker.submit(() -> {
            try {
                NetworkClient nc = new NetworkClient(HOST, TCP_PORT);
                nc.request("ROLE|" + selectedRole);
                SwingUtilities.invokeLater(() -> {
                    setCursor(Cursor.getDefaultCursor());
                    network = nc;
                    role = selectedRole;
                    if (selectedRole.equals("PETUGAS")) {
                        hideInlineError(loginErrorLabel);
                        loginPassField.setText("");
                        authCards.show(authPanel, "login");
                        loginPassField.requestFocusInWindow();
                    } else {
                        startUdpReceiver();
                        showDashboard();
                        setStatus(udpPort > 0 ? "Terhubung. Penerima UDP aktif." : "Terhubung. Penerima UDP gagal aktif.", udpPort > 0);
                    }
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setCursor(Cursor.getDefaultCursor());
                    showInlineError(welcomeErrorLabel,
                            "Gagal terhubung ke server (" + HOST + ":" + TCP_PORT + "). Pastikan BencanaServer aktif.");
                });
            }
        });
    }

    void performOfficerLogin() {
        String u = loginUserField.getText().trim();
        String p = new String(loginPassField.getPassword());
        if (u.isEmpty() || p.isEmpty()) {
            showInlineError(loginErrorLabel, "Username dan password wajib diisi.");
            return;
        }
        hideInlineError(loginErrorLabel);
        loginSubmitBtn.setEnabled(false);
        loginSubmitBtn.setText("Memverifikasi...");

        worker.submit(() -> {
            try {
                if (network == null) {
                    NetworkClient nc = new NetworkClient(HOST, TCP_PORT);
                    nc.request("ROLE|PETUGAS");
                    network = nc;
                    role = "PETUGAS";
                }
                network.request("LOGIN|" + u + "|" + NetworkClient.encode(p));
                SwingUtilities.invokeLater(() -> {
                    loginSubmitBtn.setEnabled(true);
                    loginSubmitBtn.setText("Masuk");
                    username = u;
                    showDashboard();
                    setStatus("Login berhasil sebagai " + u + ".", true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    loginSubmitBtn.setEnabled(true);
                    loginSubmitBtn.setText("Masuk");
                    showInlineError(loginErrorLabel, ex.getMessage());
                    loginPassField.selectAll();
                    loginPassField.requestFocusInWindow();
                });
            }
        });
    }

    void startUdpReceiver() {
        try {
            udpReceiver = new UDPAlertReceiver(message -> SwingUtilities.invokeLater(() -> onAlertReceived(message)));
            udpThread = new Thread(udpReceiver, "udp-alert-listener");
            udpThread.setDaemon(true);
            udpThread.start();
            udpPort = udpReceiver.getPort();
        } catch (Exception ex) {
            showFeedback(this, "Peringatan UDP", "Gagal mengaktifkan penerima UDP: " + ex.getMessage(), true);
        }
    }

    // ==================== SHELL DASHBOARD ====================

    void showDashboard() { DashboardPages.showDashboard(this); }

    JPanel buildSidebar() { return DashboardPages.buildSidebar(this); }

    void addNavItem(JPanel side, String label, VectorIcon.Kind icon, String key) { DashboardPages.addNavItem(this, side, label, icon, key); }

    void navigateTo(String key) { DashboardPages.navigateTo(this, key); }

    JPanel buildTopbar() { return DashboardPages.buildTopbar(this); }

    JPanel buildStatusbar() { return DashboardPages.buildStatusbar(this); }

    JPanel pageShell(String subtitle, JComponent headerAction) { return DashboardPages.pageShell(this, subtitle, headerAction); }

    // ==================== HALAMAN PETUGAS ====================

    JPanel buildOfficerHome() { return OfficerPages.buildOfficerHome(this); }

    JPanel quickActionRow(String title, String sub, VectorIcon.Kind icon, Runnable action) { return OfficerPages.quickActionRow(this, title, sub, icon, action); }

    JPanel buildReportsPage() { return OfficerPages.buildReportsPage(this); }

    JPanel buildAlertPage() { return OfficerPages.buildAlertPage(this); }

    void updateAlertPreview() { OfficerPages.updateAlertPreview(this); }

    JPanel buildClientsPage() { return OfficerPages.buildClientsPage(this); }

    // ==================== HALAMAN MASYARAKAT ====================

    void loadDashboardAlerts() {
        if (activeAlertsPanel == null) {
            return;
        }

        activeAlertsPanel.removeAll();

        String data = LocalStorage.load("peringatan.txt");

        if (data.trim().isEmpty()) {
            JLabel empty = new JLabel("Belum ada peringatan bencana.");
            empty.setFont(font(Font.PLAIN, 12));
            empty.setForeground(MUTED);

            activeAlertsPanel.add(empty);
        } else {
            String[] records = data.split("\\R");

            int count = 0;

            for (int i = records.length - 1; i >= 0; i--) {
                String record = records[i].trim();

                if (record.isEmpty()) {
                    continue;
                }

                try {
                    String message = new String(
                        Base64.getDecoder().decode(record),
                        StandardCharsets.UTF_8
                    );

                    Map<String, String> parsed = parseKeyValues(message);

                    String level = parsed.getOrDefault(
                        "Tingkat", "INFORMASI"
                    ).toUpperCase(Locale.ROOT);

                    RoundedPanel card = buildAlertFeedCard(
                        "Riwayat tersimpan",
                        level,
                        parsed,
                        message
                    );

                    activeAlertsPanel.add(card);
                    activeAlertsPanel.add(Box.createVerticalStrut(8));

                    count++;

                    // Batasi tampilan dashboard menjadi 3 peringatan terbaru
                    if (count >= 3) {
                        break;
                    }

                } catch (IllegalArgumentException e) {
                    System.out.println("Gagal membaca peringatan dashboard.");
                }
            }

            if (count == 0) {
                activeAlertsPanel.add(new JLabel("Belum ada peringatan bencana."));
            }
        }

        activeAlertsPanel.revalidate();
        activeAlertsPanel.repaint();
    }

    JPanel buildCitizenHome() { return CitizenPages.buildCitizenHome(this); }

    JPanel buildSubmitPage() { return CitizenPages.buildSubmitPage(this); }

    JPanel buildStatusPage() { return CitizenPages.buildStatusPage(this); }

    void showStatusEmptyState(String message) { CitizenPages.showStatusEmptyState(this, message); }

    void renderStatusResult(String raw) { CitizenPages.renderStatusResult(this, raw); }

    JPanel buildStatusStepper(String status) { return CitizenPages.buildStatusStepper(this, status); }

    void addMetaRow(JPanel panel, GridBagConstraints g, int row, String label, String value) { CitizenPages.addMetaRow(this, panel, g, row, label, value); }

    JPanel buildCitizenAlertsPage() { return CitizenPages.buildCitizenAlertsPage(this); }

    void showEmptyAlertFeed() { CitizenPages.showEmptyAlertFeed(this); }

    void clearAlertFeed() { CitizenPages.clearAlertFeed(this); }

    // ==================== KOMPONEN UI BERSAMA ====================

    // ==================== AKSI JARINGAN & LOGIKA ====================

    void loadSavedReportIds() {

        String data = LocalStorage.load("laporan_id.txt");

        if (data.trim().isEmpty()) {
            return;
        }

        String[] ids = data.split("\\R");

        for (String id : ids) {
            id = id.trim();

            if (!id.isEmpty() && !sessionReportIds.contains(id)) {
                sessionReportIds.add(id);
            }
        }
    }

    
void submitReport() {

    String nama = nameField.getText().trim();
    String jenis = String.valueOf(typeCombo.getSelectedItem());
    String lokasi = locationField.getText().trim();
    String ket = descriptionArea.getText().trim();

    if (nama.isEmpty() || lokasi.isEmpty() || ket.isEmpty()) {

        showInlineError(
                submitErrorLabel,
                "Nama pelapor, lokasi kejadian, dan keterangan wajib diisi."
        );

        return;
    }

    hideInlineError(submitErrorLabel);

    String cmd = "SUBMIT|"
            + NetworkClient.encode(nama) + "|"
            + NetworkClient.encode(jenis) + "|"
            + NetworkClient.encode(lokasi) + "|"
            + NetworkClient.encode(ket);

    runRequest(
            "Mengirim laporan...",
            () -> network.request(cmd),
            result -> {

                Matcher idMatch = Pattern.compile(
                        "Kode laporan Anda: "
                        + "(SIG-[A-Z0-9]{4}-[A-Z0-9]{4}|RPT\\d+)"
                ).matcher(result);

                String createdId = null;

                if (idMatch.find()) {

                    createdId = idMatch.group(1);

                    if (!sessionReportIds.contains(createdId)) {

                        sessionReportIds.add(0, createdId);

                        // Simpan kode laporan ke file lokal client
                        LocalStorage.save(
                                "laporan_id.txt",
                                createdId + "\n"
                        );
                    }

                    updateSessionReportChips();

                    if (statusIdField != null) {
                        statusIdField.setText(createdId);
                    }
                }

                // Kosongkan form laporan
                nameField.setText("");
                locationField.setText("");
                descriptionArea.setText("");

                // Tampilkan dialog laporan berhasil
                if (createdId != null) {

                    ReportSuccessDialog.show(this, createdId);

                    // Arahkan pengguna ke halaman pelacakan
                    navigateTo("status");
                    checkStatus();

                } else {

                    // Fallback jika kode laporan tidak ditemukan
                    showFeedback(
                            this,
                            "Laporan Terkirim",
                            result,
                            false
                    );
                }
            }
    );
}


    void updateSessionReportChips() {
        if (statusChipsRow != null) {
            statusChipsRow.removeAll();

            if (!sessionReportIds.isEmpty()) {
                JLabel lbl = new JLabel("Sesi ini:");
                lbl.setFont(font(Font.PLAIN, 11));
                lbl.setForeground(MUTED);

                statusChipsRow.add(lbl);

                for (String id : sessionReportIds) {
                    statusChipsRow.add(reportIdChip(id));
                }
            }

            statusChipsRow.setVisible(!sessionReportIds.isEmpty());
            statusChipsRow.revalidate();
            statusChipsRow.repaint();
        }
    }

    JButton reportIdChip(String id) {
        ActionButton chip = new ActionButton(id, ButtonVariant.SECONDARY);
        chip.setFont(mono(Font.BOLD, 11));
        chip.setBorder(new EmptyBorder(4, 10, 4, 10));
        chip.addActionListener(e -> {
            if (statusIdField != null)
                statusIdField.setText(id);
            navigateTo("status");
            checkStatus();
        });
        return chip;
    }

    void checkStatus() {
        String id = statusIdField.getText().trim();
        if (id.isEmpty()) {
            showFeedback(this, "Kode Diperlukan", "Masukkan kode laporan terlebih dahulu.", true);
            return;
        }
        runRequest("Memeriksa status laporan...", () -> network.request("STATUS|" + id), this::renderStatusResult);
    }

    void refreshReports() {
        if (network == null || !role.equals("PETUGAS"))
            return;
        runRequest("Memuat daftar laporan...", () -> network.request("LIST"), this::populateReports);
    }

    void populateReports(String data) {
        allReports.clear();
        if (!data.startsWith("Belum ada laporan")) {
            String[] blocks = data.split("\\n\\n-+\\n\\n");
            for (String block : blocks) {
                Map<String, String> values = parseKeyValues(block);
                if (values.containsKey("ID")) {
                    allReports.add(new ReportRow(
                            values.get("ID"),
                            values.getOrDefault("Pelapor", "-"),
                            values.getOrDefault("Jenis bencana", "-"),
                            values.getOrDefault("Lokasi", "-"),
                            values.getOrDefault("Keterangan", "-"),
                            values.getOrDefault("Status", "MENUNGGU"),
                            values.getOrDefault("Waktu", "-")));
                }
            }
        }

        int total = allReports.size();
        long pending = allReports.stream().filter(r -> r.status().equalsIgnoreCase("MENUNGGU")).count();
        long progress = allReports.stream().filter(
                r -> r.status().equalsIgnoreCase("PROSES_VERIFIKASI") || r.status().equalsIgnoreCase("SEDANG_DITANGANI"))
                .count();

        if (kpiTotalLabel != null)
            kpiTotalLabel.setText(String.valueOf(total));
        if (kpiPendingLabel != null)
            kpiPendingLabel.setText(String.valueOf(pending));
        if (kpiProgressLabel != null)
            kpiProgressLabel.setText(String.valueOf(progress));

        rebuildRecentReportsPreview();
        applyReportFilters();
        setStatus("Daftar laporan diperbarui: " + total + " laporan.", true);
    }

    void rebuildRecentReportsPreview() {
        if (recentReportsList == null)
            return;
        recentReportsList.removeAll();
        if (allReports.isEmpty()) {
            JLabel empty = new JLabel("Belum ada laporan yang masuk.");
            empty.setFont(font(Font.PLAIN, 13));
            empty.setForeground(MUTED);
            empty.setBorder(new EmptyBorder(18, 4, 18, 4));
            recentReportsList.add(empty);
        } else {
            int start = Math.max(0, allReports.size() - 5);
            for (int i = allReports.size() - 1; i >= start; i--) {
                ReportRow r = allReports.get(i);
                RoundedPanel row = new RoundedPanel(8, SURFACE_SUBTLE, BORDER);
                row.setLayout(new BorderLayout(12, 0));
                row.setBorder(new EmptyBorder(10, 14, 10, 14));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
                row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                JPanel left = new JPanel();
                left.setOpaque(false);
                left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
                JLabel top = new JLabel(r.id() + "  •  " + r.type());
                top.setFont(font(Font.BOLD, 13));
                top.setForeground(TEXT);
                JLabel bot = new JLabel(r.reporter() + "  —  " + r.location());
                bot.setFont(font(Font.PLAIN, 11));
                bot.setForeground(MUTED);
                left.add(top);
                left.add(bot);

                BadgeLabel badge = new BadgeLabel(formatStatusLabel(r.status()), badgeForStatus(r.status()));
                JPanel bWrap = new JPanel(new GridBagLayout());
                bWrap.setOpaque(false);
                bWrap.add(badge);

                row.add(left, BorderLayout.CENTER);
                row.add(bWrap, BorderLayout.EAST);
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
                        navigateTo("reports");
                    }
                });
                recentReportsList.add(row);
                if (i > start)
                    recentReportsList.add(Box.createVerticalStrut(8));
            }
        }
        recentReportsList.revalidate();
        recentReportsList.repaint();
    }

    void applyReportFilters() {
        if (reportModel == null)
            return;
        String query = reportSearchField == null ? "" : reportSearchField.getText().trim().toLowerCase(Locale.ROOT);
        String statusFilter = reportStatusFilter == null ? "Semua Status"
                : String.valueOf(reportStatusFilter.getSelectedItem());

        filteredReports.clear();
        reportModel.setRowCount(0);
        for (ReportRow r : allReports) {
            boolean matchesStatus = statusFilter.equals("Semua Status") || r.status().equalsIgnoreCase(statusFilter);
            boolean matchesQuery = query.isEmpty()
                    || r.id().toLowerCase(Locale.ROOT).contains(query)
                    || r.reporter().toLowerCase(Locale.ROOT).contains(query)
                    || r.type().toLowerCase(Locale.ROOT).contains(query)
                    || r.location().toLowerCase(Locale.ROOT).contains(query);
            if (matchesStatus && matchesQuery) {
                filteredReports.add(r);
                reportModel.addRow(new Object[] { r.id(), r.reporter(), r.type(), r.location(), r.status(), r.time() });
            }
        }
        updateDetailPanelFromSelection();
    }

    void updateDetailPanelFromSelection() {
        if (reportTable == null)
            return;
        int row = reportTable.getSelectedRow();
        if (row < 0 || row >= filteredReports.size()) {
            selectedReport = null;
            detailIdLabel.setText("Pilih laporan pada tabel");
            detailStatusBadge.setVisible(false);
            detailMetaLabel.setText("Klik salah satu baris untuk melihat rincian keterangan dan memperbarui status.");
            detailDescArea.setText("");
            detailUpdateBtn.setEnabled(false);
            return;
        }
        selectedReport = filteredReports.get(row);
        detailIdLabel.setText(selectedReport.id() + "  —  " + selectedReport.type());
        detailStatusBadge.updateBadge(formatStatusLabel(selectedReport.status()),
                badgeForStatus(selectedReport.status()));
        detailStatusBadge.setVisible(true);
        detailMetaLabel.setText("Pelapor: " + selectedReport.reporter() + "   •   Lokasi: " + selectedReport.location()
                + "   •   Waktu: " + selectedReport.time());
        detailDescArea.setText(selectedReport.description());
        detailDescArea.setCaretPosition(0);
        detailUpdateBtn.setEnabled(true);
    }

    void updateSelectedReport() {
        if (selectedReport == null) {
            showFeedback(this, "Pilih Laporan", "Pilih laporan pada tabel terlebih dahulu.", true);
            return;
        }
        String newStatus = showStatusPicker(this, selectedReport.id(), selectedReport.status());
        if (newStatus == null || newStatus.equals(selectedReport.status()))
            return;
        String id = selectedReport.id();
        runRequest("Memperbarui status...", () -> network.request("UPDATE|" + id + "|" + newStatus), result -> {
            showFeedback(this, "Status Diperbarui", result, false);
            refreshReports();
        });
    }

    void sendAlert() {
        String jenis = String.valueOf(alertTypeCombo.getSelectedItem());
        String level = String.valueOf(alertLevelCombo.getSelectedItem());
        String lokasi = alertLocationField.getText().trim();
        String pesan = alertMessageArea.getText().trim();

        if (lokasi.isEmpty() || pesan.isEmpty()) {
            showFeedback(this, "Data Belum Lengkap", "Lokasi terdampak dan pesan peringatan wajib diisi.", true);
            return;
        }

        boolean ok = showConfirm(this, "Konfirmasi Pengiriman Peringatan",
                "Kirim peringatan tingkat " + level + " untuk " + jenis + " di " + lokasi
                        + " kepada seluruh masyarakat yang sedang terhubung?",
                "Kirim Sekarang", level.equals("AWAS") || level.equals("SIAGA"));
        if (!ok)
            return;

        String full = "Jenis bencana : " + jenis + "\nLokasi        : " + lokasi
                + "\nTingkat       : " + level + "\nPesan         : " + pesan;
        runRequest("Mengirim peringatan UDP...", () -> network.request("ALERT|" + NetworkClient.encode(full)),
                result -> {
                    showFeedback(this, "Peringatan Terkirim", result, false);
                    alertMessageArea.setText("");
                });
    }

    void refreshCounts() {
        if (network == null || !role.equals("PETUGAS"))
            return;
        runRequest("Mengambil jumlah client...", () -> network.request("COUNT"), result -> {
            int total = 0;
            int citizen = 0;
            Matcher mTotal = Pattern.compile("Jumlah client aktif: (\\d+)").matcher(result);
            if (mTotal.find())
                total = Integer.parseInt(mTotal.group(1));
            Matcher mCitizen = Pattern.compile("Masyarakat aktif: (\\d+)").matcher(result);
            if (mCitizen.find())
                citizen = Integer.parseInt(mCitizen.group(1));
            int officer = Math.max(0, total - citizen);

            if (kpiActiveLabel != null)
                kpiActiveLabel.setText(String.valueOf(total));
            if (clientTotalLabel != null)
                clientTotalLabel.setText(String.valueOf(total));
            if (clientCitizenLabel != null)
                clientCitizenLabel.setText(String.valueOf(citizen));
            if (clientOfficerLabel != null)
                clientOfficerLabel.setText(String.valueOf(officer));
            setStatus("Client aktif: " + total + " (" + citizen + " masyarakat, " + officer + " petugas).", true);
        });
    }

    void loadSavedAlertFeed() {

        String data = LocalStorage.load("peringatan.txt");

        if (data.trim().isEmpty()) {
            totalAlertsReceived = 0;
            showEmptyAlertFeed();
            return;
        }

        alertFeedPanel.removeAll();
        totalAlertsReceived = 0;

        String[] records = data.split("\\R");

        for (String record : records) {

            if (record.trim().isEmpty()) {
                continue;
            }

            try {
                String message = new String(
                    Base64.getDecoder().decode(record.trim()),
                    StandardCharsets.UTF_8
                );

                Map<String, String> parsed = parseKeyValues(message);

                String level = parsed.getOrDefault(
                    "Tingkat", "INFORMASI"
                ).toUpperCase(Locale.ROOT);

                totalAlertsReceived++;

                RoundedPanel card = buildAlertFeedCard(
                    "Riwayat tersimpan",
                    level,
                    parsed,
                    message
                );

                alertFeedPanel.add(card, 0);
                alertFeedPanel.add(
                    Box.createVerticalStrut(12), 1
                );

            } catch (IllegalArgumentException e) {
                System.out.println(
                    "Gagal membaca salah satu riwayat peringatan."
                );
            }
        }

        if (totalAlertsReceived == 0) {
            showEmptyAlertFeed();
        }

        if (alertCountLabel != null) {
            alertCountLabel.setText(
                totalAlertsReceived + " peringatan"
            );
        }

        if (clearAlertsBtn != null) {
            clearAlertsBtn.setEnabled(totalAlertsReceived > 0);
        }

        alertFeedPanel.revalidate();
        alertFeedPanel.repaint();
    }
    
    void onAlertReceived(String message) {

        // Simpan pesan dalam format Base64 agar satu pesan
        // yang terdiri dari beberapa baris tetap menjadi satu record.
        String encoded = Base64.getEncoder().encodeToString(
            message.getBytes(StandardCharsets.UTF_8)
        );

        LocalStorage.save("peringatan.txt", encoded + "\n");
        loadDashboardAlerts();

        totalAlertsReceived++;

        String time = java.time.LocalTime.now()
                .withNano(0).toString();

        Map<String, String> parsed = parseKeyValues(message);
        String level = parsed.getOrDefault(
            "Tingkat", "INFORMASI"
        ).toUpperCase(Locale.ROOT);

        if (alertFeedPanel != null) {
            if (totalAlertsReceived == 1)
                alertFeedPanel.removeAll();
            RoundedPanel card = buildAlertFeedCard(time, level, parsed, message);
            alertFeedPanel.add(card, 0);
            alertFeedPanel.add(Box.createVerticalStrut(12), 1);
            alertFeedPanel.revalidate();
            alertFeedPanel.repaint();
        }
        if (alertCountLabel != null)
            alertCountLabel.setText(totalAlertsReceived + " peringatan");
        if (clearAlertsBtn != null)
            clearAlertsBtn.setEnabled(true);
        if (citizenAlertSummaryLabel != null) {
            citizenAlertSummaryLabel.setText("Penerima Peringatan Aktif (" + totalAlertsReceived + " diterima)");
        }
        if (!"alerts".equals(currentPage)) {
            unreadAlerts++;
            NavButton b = navButtons.get("alerts");
            if (b != null)
                b.setBadgeCount(unreadAlerts);
        }

        Toolkit.getDefaultToolkit().beep();
        setStatus("Peringatan bencana baru (" + level + ") diterima pukul " + time + ".", false);
        if (isShowing()) {
            showAlertPopup(this, "Peringatan Bencana Diterima", message, level);
        }
    }

    RoundedPanel buildAlertFeedCard(String time, String level, Map<String, String> parsed, String raw) {
        BadgeColors bc = badgeForStatus(level);
        RoundedPanel card = new RoundedPanel(10, SURFACE, BORDER);
        card.setLeftAccent(bc.fg(), 4);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(16, 20, 16, 18));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        String jenis = parsed.getOrDefault("Jenis bencana", "Peringatan Bencana");
        String lokasi = parsed.getOrDefault("Lokasi", "");
        JLabel title = new JLabel(jenis + (lokasi.isEmpty() ? "" : "  •  " + lokasi));
        title.setFont(font(Font.BOLD, 14));
        title.setForeground(TEXT);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JLabel tLbl = new JLabel(time);
        tLbl.setFont(mono(Font.PLAIN, 11));
        tLbl.setForeground(MUTED);
        right.add(tLbl);
        right.add(new BadgeLabel(level, bc));

        head.add(title, BorderLayout.WEST);
        head.add(right, BorderLayout.EAST);

        String bodyText = parsed.containsKey("Pesan") ? parsed.get("Pesan") : raw;
        JTextArea body = new JTextArea(bodyText);
        body.setEditable(false);
        body.setOpaque(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setFont(font(Font.PLAIN, 13));
        body.setForeground(TEXT_SECONDARY);
        body.setBorder(null);

        card.add(head, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    interface Request {
        String run() throws Exception;
    }

    void runRequest(String busy, Request request, java.util.function.Consumer<String> success) {
        setBusy(true, busy);
        worker.submit(() -> {
            try {
                String result = request.run();
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Siap");
                    success.accept(result);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Permintaan gagal");
                    showFeedback(this, "Terjadi Kesalahan", ex.getMessage(), true);
                });
            }
        });
    }

    void setBusy(boolean busy, String message) {
        if (statusBar != null)
            statusBar.setText(message);
        if (connectionBadge != null) {
            if (busy) {
                connectionBadge.updateBadge("Memproses...", badgeForStatus("MENUNGGU"));
            } else {
                connectionBadge.updateBadge("Terhubung", badgeForStatus("TERHUBUNG"));
            }
        }
    }

    void setStatus(String message, boolean good) {
        if (statusBar != null)
            statusBar.setText(message);
        if (connectionBadge != null) {
            connectionBadge.updateBadge(good ? "Terhubung" : "Peringatan Baru",
                    badgeForStatus(good ? "TERHUBUNG" : "SIAGA"));
        }
    }

    void closeNetworkSilently() {
        if (udpReceiver != null) {
            udpReceiver.close();
            udpReceiver = null;
        }
        udpPort = 0;
        if (network != null) {
            NetworkClient closing = network;
            network = null;
            worker.submit(() -> {
                try {
                    closing.request("EXIT");
                } catch (Exception ignored) {
                }
                closing.close();
            });
        }
    }

    void disconnectAndWelcome() {
        closeNetworkSilently();
        role = "";
        username = "";
        showWelcome();
    }

    void exitApplication() {
        if (udpReceiver != null)
            udpReceiver.close();
        if (network != null) {
            try {
                network.request("EXIT");
            } catch (Exception ignored) {
            }
            network.close();
        }
        worker.shutdownNow();
        dispose();
        System.exit(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new BencanaGUI().setVisible(true);
        });
    }
}

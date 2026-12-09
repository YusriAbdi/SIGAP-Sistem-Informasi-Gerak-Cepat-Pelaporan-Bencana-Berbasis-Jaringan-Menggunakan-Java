package server;

import manager.*;
import model.Laporan;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final LaporanManager laporanManager;
    private final AdminManager adminManager;
    private final ClientManager clientManager;
    private final ActivityLogger logger;
    private final UDPAlertSender alertSender;
    private final String clientId = UUID.randomUUID().toString();
    private String role = "UNKNOWN";
    private boolean adminLogin = false;

    public ClientHandler(Socket socket, LaporanManager lm, AdminManager am,
                         ClientManager cm, ActivityLogger logger, UDPAlertSender sender) {
        this.socket = socket; this.laporanManager = lm; this.adminManager = am;
        this.clientManager = cm; this.logger = logger; this.alertSender = sender;
    }

    private String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }
    private String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
    private void reply(PrintWriter out, boolean ok, String message) {
        out.println((ok ? "OK|" : "ERR|") + encode(message));
    }
    private boolean requireAdmin(PrintWriter out) {
        if (!adminLogin) { reply(out, false, "Silakan login sebagai petugas terlebih dahulu."); return false; }
        return true;
    }

    @Override public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            out.println("CONNECTED|" + encode("Terhubung ke Server Sistem Pelaporan Bencana."));
            String line;
            while ((line = in.readLine()) != null) {
                String[] p = line.split("\\|", -1);
                try {
                    switch (p[0]) {
                        case "ROLE" -> handleRole(p, out);
                        case "SUBMIT" -> handleSubmit(p, out);
                        case "STATUS" -> handleStatus(p, out);
                        case "LOGIN" -> handleLogin(p, out);
                        case "LIST" -> handleList(p, out);
                        case "UPDATE" -> handleUpdate(p, out);
                        case "COUNT" -> handleCount(p, out);
                        case "ALERT" -> handleAlert(p, out);
                        case "EXIT" -> { reply(out, true, "Koneksi ditutup. Terima kasih."); return; }
                        default -> reply(out, false, "Perintah tidak dikenal.");
                    }
                } catch (Exception ex) {
                    reply(out, false, "Permintaan gagal diproses: " + ex.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Client terputus: " + e.getMessage());
        } finally {
            clientManager.hapusAktif(clientId);
            try { socket.close(); } catch (IOException ignored) {}
            logger.catat("Client " + clientId + " terputus");
        }
    }


    private void handleRole(String[] p, PrintWriter out) throws Exception {
        if (p.length != 2 || !(p[1].equals("MASYARAKAT") || p[1].equals("PETUGAS"))) { reply(out, false, "Peran tidak valid."); return; }
        adminLogin = false; role = p[1]; clientManager.tambahAktif(clientId, role);
        logger.catat("Client " + clientId + " terhubung sebagai " + role);
        reply(out, true, "Peran " + role + " berhasil dipilih.");
    }

    private void handleSubmit(String[] p, PrintWriter out) throws Exception {
        if (!role.equals("MASYARAKAT") || p.length != 5) { reply(out, false, "Format pengiriman laporan tidak valid."); return; }
        Laporan l = laporanManager.tambah(decode(p[1]), decode(p[2]), decode(p[3]), decode(p[4]));
        logger.catat("Laporan baru " + l.getId() + " dari " + l.getNamaPelapor());
        reply(out, true, "Laporan berhasil dikirim. Kode laporan Anda: " + l.getId() + ". Simpan kode ini untuk mengecek status.");
    }

    private void handleStatus(String[] p, PrintWriter out) throws Exception {
        if (!role.equals("MASYARAKAT") || p.length != 2) { reply(out, false, "Permintaan status tidak valid."); return; }
        Laporan l = laporanManager.cari(p[1]);
        if (l == null) reply(out, false, "Laporan dengan Kode tersebut tidak ditemukan.");
        else reply(out, true, l.toString());
    }

    private void handleLogin(String[] p, PrintWriter out) throws Exception {
        if (!role.equals("PETUGAS") || p.length != 3) { reply(out, false, "Permintaan login tidak valid."); return; }
        adminLogin = adminManager.valid(p[1], decode(p[2]));
        if (adminLogin) { logger.catat("Petugas " + p[1] + " login"); reply(out, true, "Login berhasil. Selamat datang, " + p[1] + "."); }
        else reply(out, false, "Username atau password salah.");
    }

    private void handleList(String[] p, PrintWriter out) throws Exception {
        if (!requireAdmin(out)) return;
        reply(out, true, laporanManager.formatSemua());
    }

    private void handleUpdate(String[] p, PrintWriter out) throws Exception {
        if (!requireAdmin(out)) return;
        if (p.length != 3) { reply(out, false, "Format perubahan status tidak valid."); return; }
        boolean changed = laporanManager.ubahStatus(p[1], p[2]);
        if (changed) { logger.catat("Status laporan " + p[1] + " diubah menjadi " + p[2]); reply(out, true, "Status laporan " + p[1] + " berhasil diperbarui menjadi " + p[2] + "."); }
        else reply(out, false, "Kode laporan tidak ditemukan atau status tidak valid.");
    }

    private void handleCount(String[] p, PrintWriter out) throws Exception {
        if (!requireAdmin(out)) return;
        reply(out, true, "Jumlah client aktif: " + clientManager.jumlahAktif() + "\nMasyarakat aktif: " + clientManager.jumlahMasyarakatAktif());
    }

    private void handleAlert(String[] p, PrintWriter out) throws Exception {
        if (!requireAdmin(out)) return;
        if (p.length != 2) { reply(out, false, "Format peringatan tidak valid."); return; }
        String message = decode(p[1]);
        if (message.isBlank()) { reply(out, false, "Peringatan wajib diisi."); return; }
        alertSender.kirim("PERINGATAN BENCANA BPBD\n" + message);
        logger.catat("Peringatan bencana dikirim melalui UDP Broadcast");
        reply(out, true, "Paket UDP Broadcast dikirim. Penerimaan client belum dapat dipastikan.");
    }
}

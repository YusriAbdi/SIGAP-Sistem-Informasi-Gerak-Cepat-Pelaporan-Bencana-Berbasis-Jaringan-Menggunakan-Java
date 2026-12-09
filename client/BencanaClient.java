package client;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Scanner;

public class BencanaClient {
    private static final String HOST = config.NetworkConfig.HOST;
    private static final int PORT = config.NetworkConfig.TCP_PORT;
    private static final Scanner input = new Scanner(System.in);
    private static NetworkClient network;
    private static UDPAlertReceiver udpReceiver;
    private static Thread udpThread;
    private static String enc(String s) { return NetworkClient.encode(s); }
    private static String request(String command) throws IOException { return network.request(command); }

    private static String ask(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    public static void main(String[] args) {
        try (NetworkClient connection = new NetworkClient(HOST, PORT)) {
            network = connection;
            System.out.println("\n========================================");
            System.out.println(" SISTEM PELAPORAN BENCANA");
            System.out.println("========================================");
            System.out.println("1. Masyarakat");
            System.out.println("2. Petugas BPBD");
            String role = ask("Pilih peran: ");
            if (role.equals("1"))
                menuMasyarakat();
            else if (role.equals("2"))
                menuPetugas();
            else
                System.out.println("Pilihan tidak valid.");
        } catch (Exception e) {
            System.out.println("Tidak dapat terhubung ke server: " + e.getMessage());
        } finally {
            if (udpReceiver != null)
                udpReceiver.close();
        }
    }

    private static void menuMasyarakat() throws Exception {
        System.out.println(request("ROLE|MASYARAKAT"));
        udpReceiver = new UDPAlertReceiver();
        udpThread = new Thread(udpReceiver, "UDP-Alert-Receiver");
        udpThread.setDaemon(true);
        udpThread.start();
        System.out.println("Penerima UDP Broadcast aktif pada port " + udpReceiver.getPort());

        boolean running = true;
        while (running) {
            System.out.println("\n========== MENU MASYARAKAT ==========");
            System.out.println("1. Mengirim laporan bencana");
            System.out.println("2. Melihat status laporan");
            System.out.println("3. Keluar");
            String choice = ask("Pilih menu: ");
            try {
                switch (choice) {
                    case "1" -> {
                        String nama = ask("Nama pelapor       : ");
                        String jenis = ask("Jenis bencana      : ");
                        String lokasi = ask("Lokasi kejadian    : ");
                        String ket = ask("Keterangan         : ");
                        System.out.println(
                                request("SUBMIT|" + enc(nama) + "|" + enc(jenis) + "|" + enc(lokasi) + "|" + enc(ket)));
                    }
                    case "2" -> {
                        String id = ask("Masukkan kode laporan: ");
                        System.out.println("\n" + request("STATUS|" + id));
                    }
                    case "3" -> {
                        System.out.println(request("EXIT"));
                        running = false;
                    }
                    default -> System.out.println("Pilihan tidak tersedia.");
                }
            } catch (IOException e) {
                System.out.println("Gagal: " + e.getMessage());
            }
        }
    }

    private static void menuPetugas() throws Exception {
        System.out.println(request("ROLE|PETUGAS"));
        System.out.println("\n========== LOGIN PETUGAS ==========");
        String username = ask("Username: ");
        String password = ask("Password: ");
        try {
            System.out.println(request("LOGIN|" + username + "|" + enc(password)));
        } catch (IOException e) {
            System.out.println(e.getMessage());
            request("EXIT");
            return;
        }

        boolean running = true;
        while (running) {
            System.out.println("\n========== MENU PETUGAS BPBD ==========");
            System.out.println("1. Melihat daftar laporan");
            System.out.println("2. Memperbarui status laporan");
            System.out.println("3. Mengirim peringatan bencana");
            System.out.println("4. Melihat jumlah client aktif");
            System.out.println("5. Logout");
            String choice = ask("Pilih menu: ");
            try {
                switch (choice) {
                    case "1" -> System.out.println("\n" + request("LIST"));
                    case "2" -> {
                        String id = ask("kode laporan: ");
                        System.out
                                .println("Status tersedia: MENUNGGU, PROSES_VERIFIKASI, SEDANG_DITANGANI, SELESAI, DITOLAK");
                        String status = ask("Status baru: ").toUpperCase();
                        System.out.println(request("UPDATE|" + id + "|" + status));
                    }
                    case "3" -> {
                        String jenis = ask("Jenis bencana : ");
                        String lokasi = ask("Lokasi        : ");
                        String tingkat = ask("Tingkat       : ");
                        String pesan = ask("Pesan/perintah: ");
                        String full = "Jenis bencana : " + jenis + "\nLokasi        : " + lokasi +
                                "\nTingkat       : " + tingkat + "\nPesan          : " + pesan;
                        System.out.println(request("ALERT|" + enc(full)));
                    }
                    case "4" -> System.out.println(request("COUNT"));
                    case "5" -> {
                        System.out.println("Logout berhasil.");
                        request("EXIT");
                        running = false;
                    }
                    default -> System.out.println("Pilihan tidak tersedia.");
                }
            } catch (IOException e) {
                System.out.println("Gagal: " + e.getMessage());
            }
        }
    }
}

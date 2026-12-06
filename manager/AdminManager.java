package manager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.stream.Stream;

// mengelola akun dan memverifikasi proses login admin menggunakan file teks sederhana (data/admin.txt).
public class AdminManager {
    private final Path file = Paths.get("data", "admin.txt");

    // Konstruktor untuk menyiapkan file admin.txt
    // 1. Membuat direktori jika belum ada
    // 2. Membuat file admin.txt dengan akun default jika belum ada
    public AdminManager() {
        try {
            Files.createDirectories(file.getParent()); // Membuat direktori "data" jika belum ada
            if (Files.notExists(file)) { // Jika file admin.txt belum ada, buat file baru dengan akun default
                Files.writeString(file, "admin|admin123" + System.lineSeparator(), StandardCharsets.UTF_8); // Menulis akun default ke dalam file admin.txt
            }
        } catch (IOException e) {
            throw new IllegalStateException("Tidak dapat menyiapkan data/admin.txt", e);
        }
    }

    // Metode untuk memverifikasi kredensial login admin
    // 1. Membaca setiap baris dari file admin.txt
    // 2. Memisahkan username dan password menggunakan delimiter "|"
    public boolean valid(String username, String password) {
        // Membaca isi file baris demi baris secara efisien menggunakan Java Stream (dan otomatis menutup file setelah selesai lewat blok try-with-resources).
        try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
            return lines.map(s -> s.split("\\|", -1))  // Memisahkan setiap baris menjadi array [username, password] menggunakan delimiter "|"
                .anyMatch(p -> p.length == 2 && p[0].equals(username) && p[1].equals(password)); // Mengecek apakah ada baris yang cocok dengan username dan password yang diberikan
        } catch (IOException e) {
            return false;
        }
    }
}

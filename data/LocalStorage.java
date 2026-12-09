package data;

import java.io.IOException; // Untuk menangani kesalahan input/output
import java.nio.charset.StandardCharsets; // Untuk menentukan charset yang digunakan saat membaca/menulis file
import java.nio.file.*; // Untuk bekerja dengan file dan direktori

// Kelas LocalStorage digunakan untuk menyimpan dan memuat data lokal pada sistem file.
public class LocalStorage {
    // Nama folder tempat menyimpan data lokal
    private static final String FOLDER = "client_data"; // 

    // Metode untuk menyimpan konten ke dalam file dengan nama tertentu
    // 1. Membuat direktori jika belum ada
    // 2. Menulis konten ke dalam file, menambahkan jika file sudah ada
    // 3. Menangani kesalahan input/output jika terjadi
    public static synchronized void save(String filename, String content) {
        try {
            Files.createDirectories(Paths.get(FOLDER));

            Files.write(
                Paths.get(FOLDER, filename),
                content.getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, 
                StandardOpenOption.APPEND
            );

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Metode untuk memuat konten dari file dengan nama tertentu
    // 1. Membaca konten dari file jika ada
    // 2. Mengembalikan konten sebagai string
    // 3. Menangani kesalahan input/output jika terjadi
    public static synchronized String load(String filename) {
        try {
            Path path = Paths.get(FOLDER, filename);

            if (!Files.exists(path)) {
                return "";
            }

            return new String(
                Files.readAllBytes(path),
                StandardCharsets.UTF_8
            );

        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }
    public static synchronized boolean clear(String filename) {
        try { Files.deleteIfExists(Paths.get(FOLDER, filename)); return true; }
        catch (IOException e) { System.err.println(e.getMessage()); return false; }
    }
}

package manager;

import model.Laporan;
import model.StatusLaporan;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class LaporanManager {
    private final repository.LaporanRepository repository = new repository.LaporanRepository();
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private static final SecureRandom RANDOM = new SecureRandom();

    private static final String KARAKTER = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private String bersihkan(String value) {
        return value == null ? "" : value.replace('|', '/').replace('\n', ' ').replace('\r', ' ').trim();
    }

    public synchronized List<Laporan> semua() { return repository.semua(); }

    private String idBerikutnya() {
        while (true) {
            StringBuilder acak = new StringBuilder();

            for (int i = 0; i < 8; i++) {
                int index = RANDOM.nextInt(KARAKTER.length());
                acak.append(KARAKTER.charAt(index));
            }

            // Format kode: SIG-XXXX-XXXX
            String kandidat = "SIG-" + acak.substring(0, 4)
                    + "-" + acak.substring(4, 8);

            boolean sudahAda = semua().stream()
                    .anyMatch(l -> l.getId().equals(kandidat));

            if (!sudahAda) {
                return kandidat;
            }
        }
    }

    public synchronized Laporan tambah(String nama, String jenis, String lokasi, String keterangan) {
        if (bersihkan(nama).isEmpty() || bersihkan(jenis).isEmpty() || bersihkan(lokasi).isEmpty() || bersihkan(keterangan).isEmpty())
            throw new IllegalArgumentException("Semua data laporan wajib diisi.");
        String id = idBerikutnya();
        Laporan l = new Laporan(id, bersihkan(nama), bersihkan(jenis), bersihkan(lokasi),
            bersihkan(keterangan), "MENUNGGU", LocalDateTime.now().format(FORMAT));
        repository.tambah(l);
        return l;
    }

    public synchronized Laporan cari(String id) {
        return semua().stream().filter(l -> l.getId().equalsIgnoreCase(id.trim())).findFirst().orElse(null);
    }

    public synchronized boolean ubahStatus(String id, String statusBaru) {
        String status;
        try { status = StatusLaporan.parse(statusBaru).name(); }
        catch (IllegalArgumentException e) { return false; }
        List<Laporan> list = semua();
        Optional<Laporan> target = list.stream().filter(l -> l.getId().equalsIgnoreCase(id.trim())).findFirst();
        if (target.isEmpty()) return false;
        target.get().setStatus(status);
        repository.simpan(list);
        return true;
    }

    public synchronized String formatSemua() {
        List<Laporan> list = semua();
        if (list.isEmpty()) return "Belum ada laporan yang masuk.";
        return list.stream().map(Laporan::toString).collect(Collectors.joining("\n\n------------------------------\n\n"));
    }
}

package repository;
import model.Laporan;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;
public final class LaporanRepository {
    private final Path file = Paths.get("data", "laporan.txt");
    public LaporanRepository() {
        try {
            Files.createDirectories(file.getParent());
            if (Files.notExists(file)) Files.createFile(file);
        } catch (IOException e) {
            throw new IllegalStateException("Tidak dapat menyiapkan data/laporan.txt", e);
        }
    }

    private Laporan parse(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length != 7) throw new IllegalStateException("Format laporan rusak; periksa data/laporan.txt.");
        return new Laporan(p[0], p[1], p[2], p[3], p[4], p[5], p[6]);
    }

    public List<Laporan> semua() {
        try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
            return lines.filter(line -> !line.isBlank()).map(this::parse).collect(Collectors.toList());
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca laporan", e);
        }
    }

    
    public void tambah(Laporan l) {
        String row = String.join("|", l.getId(), l.getNamaPelapor(), l.getJenisBencana(),
            l.getLokasi(), l.getKeterangan(), l.getStatus(), l.getWaktu()) + System.lineSeparator();
        try {
            Files.writeString(file, row, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal menyimpan laporan", e);
        }
    }

    public void simpan(List<Laporan> list) {
        List<String> rows = list.stream().map(l -> String.join("|", l.getId(), l.getNamaPelapor(),
            l.getJenisBencana(), l.getLokasi(), l.getKeterangan(), l.getStatus(), l.getWaktu())).collect(Collectors.toList());
        try {
            Path temp = file.resolveSibling("laporan.tmp");
            Files.write(temp, rows, StandardCharsets.UTF_8);
            try { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException ex) { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException e) {
            throw new IllegalStateException("Gagal memperbarui status laporan", e);
        }
    }

}

package model;

// Kelas untuk merepresentasikan laporan bencana
public class Laporan {
    // Atribut laporan bencana
    private final String id, namaPelapor, jenisBencana, lokasi, keterangan, waktu;
    private String status; // Status dapat berubah, sehingga tidak final

    // Konstruktor untuk inisialisasi laporan bencana
    public Laporan(String id, String namaPelapor, String jenisBencana,
                   String lokasi, String keterangan, String status, String waktu) {
        // Inisialisasi atribut dengan nilai yang diberikan
        this.id = id;
        this.namaPelapor = namaPelapor;
        this.jenisBencana = jenisBencana;
        this.lokasi = lokasi;
        this.keterangan = keterangan;
        this.status = status;
        this.waktu = waktu;
    }

    // Getter untuk setiap atribut
    public String getId() { return id; }
    public String getNamaPelapor() { return namaPelapor; }
    public String getJenisBencana() { return jenisBencana; }
    public String getLokasi() { return lokasi; }
    public String getKeterangan() { return keterangan; }
    public String getStatus() { return status; }
    public String getWaktu() { return waktu; }
    // Setter untuk status, karena status dapat berubah
    public void setStatus(String status) { this.status = status; }

    // Override metode toString untuk menampilkan informasi laporan bencana
    @Override
    public String toString() {
        return "ID             : " + id + "\n" +
               "Pelapor        : " + namaPelapor + "\n" +
               "Jenis bencana  : " + jenisBencana + "\n" +
               "Lokasi         : " + lokasi + "\n" +
               "Keterangan     : " + keterangan + "\n" +
               "Status         : " + status + "\n" +
               "Waktu          : " + waktu;
    }
}

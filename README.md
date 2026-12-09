# SIGAP - Refactoring LAN

Versi ini berasal dari ZIP SIGAP tanggal 9 Desember 2026. Java 17 atau lebih baru, tanpa Maven dan tanpa layanan cloud.

## Compile (PowerShell)

```powershell
powershell -ExecutionPolicy Bypass -File .\compile.ps1
```

## Server

```powershell
java -cp bin server.BencanaServer
```

## Client GUI pada laptop server

```powershell
java -cp bin client.BencanaGUI
```

## Client GUI pada laptop lain dalam LAN

Jalankan `ipconfig` pada laptop server dan cari IPv4 adapter Wi-Fi yang digunakan. Ganti contoh IP berikut dengan IP tersebut.

```powershell
java "-Dsigap.host=192.168.1.10" -cp bin client.BencanaGUI
```

Client terminal: ganti `client.BencanaGUI` dengan `client.BencanaClient`.

TCP 5000, UDP Broadcast 5001. Izinkan Java/TCP 5000 pada firewall server dan Java/UDP 5001 pada firewall client untuk jaringan Private. Jangan menonaktifkan firewall. Wi-Fi dengan client isolation dapat menghalangi komunikasi. Bila broadcast terbatas 255.255.255.255 tidak bekerja, gunakan alamat broadcast subnet yang benar pada server, misalnya `java "-Dsigap.broadcast=192.168.1.255" -cp bin server.BencanaServer` hanya jika subnet memang 192.168.1.0/24. Port dapat diubah lewat sigap.tcp.port dan sigap.udp.port (samakan semua perangkat).

## Penyimpanan dan akun

File laporan, log dan riwayat client dari ZIP dipertahankan. Jangan menyalin data pribadi ke perangkat yang tidak berwenang. Server menyimpan laporan di data/laporan.txt; client_data adalah riwayat lokal masing-masing client. Jalankan hanya satu server per folder data. Format laporan tetap tujuh kolom. Akun pada salinan ini sudah dikonversi ke PBKDF2; username/password tetap sama. File akun lama dengan plaintext akan dimigrasikan otomatis saat server dimulai. Jika admin.txt tidak ada, akun demo admin/admin123 dibuat; ganti sebelum penggunaan di luar demo. Untuk mengganti password secara manual, hentikan server, cadangkan admin.txt, tulis username|password_baru lalu mulai server agar dimigrasikan. Jangan commit file akun atau data pengguna ke Git.

## Perubahan utama

- config/NetworkConfig: host dan port terpusat.
- model/StatusLaporan: enum status yang dipakai manager dan pemilih status GUI.
- repository/LaporanRepository: baca/tulis laporan, mempertahankan format lama dan penggantian file atomik jika didukung.
- ClientHandler: handler terpisah per perintah, reset hak admin saat role berubah.
- UDP: fixed port, tanpa REGISTER_UDP, respons tidak mengklaim jumlah penerima.
- NetworkClient: timeout koneksi/baca; client terminal memakai implementasi TCP yang sama.
- GUI: AuthPages, DashboardPages, CitizenPages, OfficerPages, GuiComponents dan komponen Swing terpisah. BencanaGUI masih memiliki state dan aksi jaringan bersama (package-private); ini refactoring bertahap, bukan MVC penuh.
- LocalStorage: penghapusan riwayat peringatan juga menghapus file lokal.

## Verifikasi

Compile seluruh sumber dengan javac --release 17 berhasil. Pengujian terisolasi: TCP login benar/salah, akses tanpa login ditolak, submit, list, update, status, status invalid, persistensi, reset role; UDP Broadcast diterima pada mesin uji; Java NetworkClient dan UDPAlertReceiver diuji langsung; konstruksi semua halaman Swing diuji melalui Xvfb. Belum diuji pada Windows atau beberapa laptop fisik. UDP tidak menjamin penerimaan; riwayat alert tetap lokal dan tidak ada replay server. TCP belum TLS dan paket UDP belum diautentikasi; gunakan untuk demonstrasi pada LAN tepercaya, bukan sistem darurat produksi. Tidak ada Firebase, Cloudinary atau VPN.

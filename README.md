# TukangKu (Android, Kotlin)

Aplikasi pemesanan tukang. 13 layar sesuai desain Figma, dua peran (Pelanggan dan Tukang), data tersimpan di HP (Room/SQLite).

## Menjalankan di HP Android (kabel USB)

1. Di HP: Pengaturan > Tentang ponsel > ketuk **Nomor build** 7 kali (mengaktifkan Opsi pengembang).
2. Pengaturan > Opsi pengembang > aktifkan **USB debugging**.
3. Colok HP ke laptop dengan kabel USB. Di HP, izinkan "Allow USB debugging".
4. Buka Android Studio > **File > Open** > pilih folder `TukangKu` (folder yang berisi `settings.gradle`).
5. Tunggu **Gradle sync** selesai (bar di bawah layar; pertama kali bisa 10 sampai 30 menit).
6. Pilih nama HP kamu di dropdown perangkat (bagian atas), klik tombol **Run** (segitiga hijau).

## Akun contoh (kata sandi semua: 123456)

| Peran | Email |
|---|---|
| Pelanggan | adelia@mail.com (ada pesanan dan chat contoh) |
| Pelanggan | rina@mail.com, doni@mail.com |
| Tukang | budi@mail.com (punya 3 pesanan masuk) |
| Tukang | andi, dedi, slamet, joko, agus, rudi, hendra, bambang, eko (@mail.com) |

Akun baru bisa dibuat lewat layar Daftar akun.

## Alur layar

Pelanggan: 01 Login > 03 Beranda > 04 Daftar Tukang > 05 Detail > 06 Form Pesanan > 07 Status (08 Ditolak kalau ditolak) > 09 Beri Ulasan (muncul setelah pesanan selesai). Tab bawah: Beranda, Pesanan, Chat (10), Profil.

Tukang: 11 Pesanan Masuk (Terima/Tolak) > 12 Kelola Pesanan (Tandai selesai) > Chat. Tab bawah: Pesanan, Chat, Profil dan Tarif (13).

Untuk melihat alur lengkap: login sebagai budi@mail.com, terima pesanan Rina, lalu tandai selesai pesanan Adelia. Login sebagai adelia@mail.com untuk melihat status berubah dan memberi ulasan.

## Kalau ada error

- **SDK/Platform tidak ditemukan**: klik link "Install" yang muncul di pesan error (Android SDK Platform 34).
- **Gradle JDK / versi AGP**: kalau Android Studio menawarkan "Update", boleh ikuti. Kalau ada error Java, buka Settings > Build Tools > Gradle > Gradle JDK, pilih JDK 17 atau yang bawaan Android Studio.
- **HP tidak terdeteksi**: ganti kabel (harus kabel data), pilih mode "Transfer file" di HP, cek USB debugging.
- Kalau masih error, kirim screenshot bagian bawah (tab Build) ke Claude.

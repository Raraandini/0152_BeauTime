# BeauTime

**Aplikasi Booking dan Antrean Salon Kecantikan**

BeauTime adalah aplikasi Android untuk UMKM salon kecantikan. Pelanggan dapat memilih perawatan, memesan jadwal, dan memperoleh nomor antrean sebelum datang ke salon. E-tiket PDF yang sudah disimpan bisa dibuka tanpa internet. Pembayaran dilakukan langsung di salon.

[Repositori Android](https://github.com/Raraandini/0152_BeauTime) · [Repositori REST API](https://github.com/Raraandini/0152_API_BeauTime) · [Riwayat commit Android](https://github.com/Raraandini/0152_BeauTime/commits/master/)

## 1. Identitas Mahasiswa

| Keterangan | Data |
| --- | --- |
| Nama | Rara Andini Batrisyia |
| NIM | 20240140152 |
| Kelas | E |
| Mata kuliah | Pengembangan Aplikasi Mobile (PAM) 2026 |
| Topik | UMKM salon kecantikan |

## 2. Rancangan Fitur dan Hak Akses

Acuan pengembangan adalah SRS BeauTime versi 0.1, 21 November 2026. CRUDS mencakup operasi tambah, lihat, ubah, hapus, dan cari.

| Fitur | Admin (Stylist) | Pelanggan |
| --- | --- | --- |
| Akun dan sesi | Masuk, mengakses dasbor admin, dan keluar | Mendaftar, masuk, mengakses beranda pelanggan, dan keluar |
| Layanan perawatan | Mengelola katalog layanan dengan CRUDS | Melihat detail layanan dan mencari berdasarkan nama |
| Jadwal operasional | Membuat, melihat, mengubah, menutup atau menghapus slot, serta mencari jadwal berdasarkan tanggal | Memilih tanggal dan melihat jam yang tersedia |
| Reservasi dan antrean | Melihat semua antrean, mencari nama pelanggan atau nomor antrean, dan memperbarui status | Memesan layanan, menerima nomor antrean, melihat dan mencari riwayat pribadi, serta membatalkan reservasi sesuai ketentuan |
| E-tiket | — | Menyimpan PDF ke memori internal serta membuka daftar dan isi tiket tanpa internet |

### Alur Reservasi

1. Admin membuka slot jadwal. Pelanggan memilih layanan, tanggal, dan jam yang tersedia.
2. Server memeriksa ketersediaan slot dan menyimpan reservasi dalam satu transaksi untuk mencegah pemesanan ganda.
3. Setelah pesanan dikonfirmasi, pelanggan menerima nomor antrean. Admin memperbarui status dari `Menunggu` menjadi `Diproses`, lalu `Selesai`.
4. Pelanggan hanya dapat membatalkan reservasi miliknya yang masih berstatus `Menunggu` sebelum jadwal dimulai. Reservasi yang dibatalkan berstatus `Dibatalkan`.
5. Pelanggan dapat menyimpan e-tiket PDF berisi nomor antrean, nama pelanggan, layanan, tanggal, jam, dan status reservasi. Aplikasi menampilkan pesan saat penyimpanan atau pembacaan berkas berhasil maupun gagal.

## 3. Arsitektur dan Teknologi

| Komponen | Teknologi |
| --- | --- |
| Platform | Kotlin, Android 8.0 (API 26) atau lebih baru |
| Antarmuka | Jetpack Compose dan Material 3 tanpa layout XML |
| Navigasi | Navigation Compose |
| Arsitektur | MVVM dengan ViewModel dan Repository |
| Jaringan | Retrofit, OkHttp, Gson |
| Sesi | DataStore dan JWT (access token dan refresh token) |
| Backend | REST API PHP native, PDO, MySQL |
| E-tiket | Berkas PDF di penyimpanan internal Android |

Dalam MVVM, View menampilkan data, ViewModel mengelola keadaan layar, dan Repository mengakses data. Aplikasi tidak menggunakan Room.

Server memeriksa JWT dan hak akses pengguna pada setiap permintaan yang dilindungi. Aplikasi memperbarui access token secara otomatis dengan refresh token dan menghapus token lokal saat pengguna keluar.

## 4. Struktur Basis Data

Basis data MySQL `beautime_db` memiliki empat tabel utama.

| Tabel | Kunci utama | Kolom lainnya |
| --- | --- | --- |
| `user` | `id_user` | `nama`, `email`, `password_hash`, `no_hp`, `role`, `refresh_token` |
| `layanan_treatment` | `id_layanan` | `nama_layanan`, `deskripsi`, `harga`, `durasi_menit` |
| `jadwal_tersedia` | `id_jadwal` | `tanggal`, `jam_mulai`, `jam_selesai`, `status_tersedia` |
| `booking_reservasi` | `id_booking` | `id_user`, `id_layanan`, `id_jadwal`, `nomor_antrean`, `status_booking`, `created_at` |

Setiap baris `booking_reservasi` menghubungkan satu pelanggan, satu layanan, dan satu slot melalui tiga kunci asing. Kolom `nomor_antrean` bersifat unik. Kolom `created_at` digunakan untuk mengurutkan riwayat reservasi.

## 5. Status Pengembangan Android

Daftar ini mengikuti commit frontend hingga 23 Desember 2026.

## 5. Status Pengembangan Android

**Pembaruan 27 Desember 2026**

- [x] Konfigurasi proyek Android dan Jetpack Compose
- [x] Model data, Retrofit, Repository, dan ViewModel
- [x] Penyimpanan sesi pengguna menggunakan DataStore
- [x] Tema Material 3 dan komponen antarmuka
- [x] Halaman login dan registrasi
- [x] Pengelolaan PDF dan halaman arsip E-Tiket
- [x] Halaman profil dan logout
- [x] Halaman antrean dengan pencarian dan filter status
- [x] Dialog reservasi dengan pemilihan tanggal dan jam
- [x] Aset gambar dan halaman beranda
- [x] Navigasi berdasarkan peran Admin dan Pelanggan
- [x] Integrasi MainActivity dengan navigasi aplikasi
- [x] Penyesuaian validasi nomor HP, email, dan kata sandi
- [ ] Penyempurnaan notifikasi operasi E-Tiket
- [ ] Pengujian fungsional akhir sesuai SRS

## 6. Progres Mingguan Pertemuan 9–16

### Rencana Kerja

| Pertemuan | Fokus |
| :---: | --- |
| 9 | Rancangan aplikasi, peran pengguna, dan entitas data |
| 10 | Skema MySQL dan koneksi REST API |
| 11 | Autentikasi JWT dan operasi CRUDS pada API |
| 12 | Konfigurasi Android, navigasi, login, dan registrasi |
| 13 | Integrasi katalog layanan dan jadwal operasional |
| 14 | Reservasi, antrean, dan e-tiket PDF |
| 15 | Pengujian kedua peran, validasi formulir, dan penanganan kesalahan |
| 16 | Perbaikan aplikasi, dokumentasi akhir, dan persiapan demo |

### Realisasi Berdasarkan Tanggal

#### 21 November 2026 — Rancangan awal

- **Dokumentasi proyek** — Menentukan peran pengguna, empat entitas data, teknologi, dan rencana fitur dalam [README awal `dec429e`](https://github.com/Raraandini/0152_BeauTime/commit/dec429e).

#### 23 Desember 2026 — Konfigurasi Android dan REST API

- **Konfigurasi proyek** — Menyiapkan Gradle, Jetpack Compose, izin internet, dan akses emulator ke server lokal melalui `10.0.2.2` pada versi debug.
- **Model data** — Menambahkan `PelangganUi.kt` untuk data pelanggan, layanan, jadwal, dan reservasi.
- **Layanan API** — Mendefinisikan antarmuka Retrofit di `ApiService.kt` untuk berkomunikasi dengan backend PHP.

### 24 Desember 2026 — Implementasi DataStore, Repository, ViewModel, dan Identitas Visual

- **Penyimpanan Sesi Pengguna (`SimpanSesi.kt`)**
  Mengimplementasikan DataStore Preferences untuk mengelola penyimpanan sesi autentikasi pengguna, termasuk access token dan refresh token.

- **Integrasi REST API (`RepositoriBeauTime.kt`)**
  Mengimplementasikan lapisan Repository sebagai penghubung antara ViewModel dan REST API PHP menggunakan Retrofit untuk mengelola pertukaran data aplikasi.

- **Implementasi Arsitektur MVVM (`PelangganViewModel.kt`)**
  Mengimplementasikan ViewModel untuk mengelola state antarmuka dan logika fitur pelanggan, meliputi pengelolaan data layanan, jadwal, reservasi, dan profil pengguna.

- **Pengaturan Identitas Visual (`Color.kt`)**
  Mendefinisikan palet warna aplikasi BeauTime dengan nuansa cokelat, krem, dan warna pendukung untuk menjaga konsistensi tampilan antarmuka berbasis Jetpack Compose.


#### 25 Desember 2026 — Tema Aplikasi, Komponen UI, dan Autentikasi

- **Pengaturan Tipografi** — Menambahkan konfigurasi tipografi pada `Type.kt` untuk mengatur ukuran, ketebalan, dan gaya teks agar konsisten di seluruh halaman aplikasi.
- **Implementasi Tema Material 3** — Menerapkan palet warna dan tipografi melalui `Theme.kt` sesuai dengan identitas visual aplikasi BeauTime.
- **Komponen Antarmuka** — Membuat komponen yang dapat digunakan kembali melalui `BeauTimeComponent.kt`, meliputi panel, judul, indikator status, pencarian, format harga Rupiah, dan dialog konfirmasi.
- **Halaman Autentikasi** — Mengembangkan halaman login dan registrasi pengguna menggunakan Jetpack Compose melalui `AuthScreen.kt` dengan formulir masukan pengguna.

**Pengujian Fungsional pada Emulator**

- Menguji validasi formulir layanan terhadap kolom kosong, harga nol, dan durasi nol.
- Menguji operasi tambah, lihat, ubah, hapus, dan pencarian layanan perawatan.
- Menguji validasi jam operasional serta penambahan dan perubahan jadwal.
- Menguji reservasi pelanggan hingga memperoleh nomor antrean secara otomatis.
- Menguji pencarian reservasi berdasarkan nama pelanggan dan nomor antrean.
- Menguji pembaruan status reservasi oleh Admin serta kesesuaian status pada halaman Pelanggan.

#### 26 Desember 2026 — E-Tiket, Profil, Antrean, dan Reservasi

- **Pengelolaan PDF** — Menambahkan `PengelolaETiket.kt` untuk menyimpan, membaca, dan mendata e-tiket di penyimpanan internal perangkat.
- **Halaman E-Tiket** — Menampilkan antrean aktif, daftar PDF tersimpan, dan pratinjau tiket tanpa koneksi internet melalui `EtiketScreen.kt`.
- **Profil Pengguna** — Menampilkan identitas, peran, dan tombol keluar akun pada `ProfilScreen.kt`.
- **Manajemen Antrean** — Menambahkan pencarian dan filter status pada `AntreanScreen.kt`. Admin dapat memperbarui status antrean, sedangkan pelanggan dapat membatalkan reservasinya sesuai ketentuan.
- **Dialog Reservasi** — Menambahkan kalender dan pilihan jam yang tersedia sesuai durasi layanan pada `DialogReservasi.kt`.

#### 27 Desember 2026 — Beranda, Navigasi, dan Validasi Pengguna

- **Aset aplikasi** — Menambahkan gambar `beautime_salon.png` sebagai aset visual aplikasi.
- **Halaman beranda** — Mengimplementasikan katalog layanan, informasi antrean aktif, serta pengelolaan layanan dan jadwal operasional melalui `HomePelangganScreen.kt`.
- **Navigasi aplikasi** — Mengatur perpindahan halaman berdasarkan status autentikasi dan peran pengguna melalui `HostNavigasi.kt`.
- **Aktivitas utama** — Mengintegrasikan tema BeauTime dan sistem navigasi melalui `MainActivity.kt`.
- **Validasi nomor HP** — Menyesuaikan validasi registrasi dan pembaruan profil dengan ketentuan backend sebanyak 10–15 digit dengan awalan `+` opsional.
- **Validasi autentikasi** — Menyempurnakan validasi email maksimal 100 karakter serta kata sandi minimal 6 karakter dan maksimal 72 byte sesuai ketentuan SRS dan backend.
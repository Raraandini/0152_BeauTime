# BeauTime

**Aplikasi Booking dan Antrean Salon Kecantikan**

BeauTime adalah aplikasi Android untuk UMKM salon kecantikan. Pelanggan dapat memilih perawatan, memesan jadwal, dan memperoleh nomor antrean sebelum datang ke salon. E-tiket PDF yang sudah disimpan bisa dibuka tanpa internet. Pembayaran dilakukan langsung di salon.

[Repositori Android](https://github.com/Raraandini/0152_BeauTime) · [Repositori REST API](https://github.com/Raraandini/0152_API_BeauTime) · [Riwayat commit Android](https://github.com/Raraandini/0152_BeauTime/commits/master/)

[Progres pertemuan 9–16](#6-progres-mingguan-pertemuan-9-16) · [Cara menjalankan](#7-menjalankan-aplikasi-android) · [Hasil uji Android](#8-hasil-pengujian-fungsional)

## 1. Identitas Mahasiswa

| Keterangan | Data |
| --- | --- |
| Nama | Rara Andini Batrisyia |
| NIM | 20240140152 |
| Kelas | E |
| Mata kuliah | Pengembangan Aplikasi Mobile (PAM) 2026 |
| Topik | UMKM salon kecantikan |

## 2. Fitur dan Hak Akses

Acuan pengembangan adalah SRS BeauTime versi 0.1, 21 November 2026. CRUDS mencakup operasi tambah, lihat, ubah, hapus, dan cari.

| Fitur | Admin (Stylist) | Pelanggan |
| --- | --- | --- |
| Akun dan sesi | Masuk, mengakses dasbor admin, dan keluar | Mendaftar, masuk, memperbarui profil, dan keluar |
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

**Dokumentasi diperbarui pada 1 Januari 2027**

- [x] Menyiapkan proyek Kotlin, Jetpack Compose, tema Material 3, dan komponen antarmuka.
- [x] Menghubungkan model data, Retrofit, Repository, dan ViewModel ke API PHP.
- [x] Mengintegrasikan `MainActivity.kt`, aset beranda, dan navigasi sesuai peran.
- [x] Menyediakan registrasi, login, penyuntingan profil, dan validasi nama, nomor HP, email, serta kata sandi.
- [x] Menyimpan sesi di DataStore, memperbarui token secara otomatis, dan menghapus sesi saat logout.
- [x] Menyediakan pencarian dan pengelolaan layanan serta jadwal admin. Isian formulir tetap tersedia saat penyimpanan gagal.
- [x] Menampilkan kalender dan pilihan jam yang sesuai dengan durasi layanan.
- [x] Menampilkan nomor antrean, riwayat, pencarian, filter status, serta konfirmasi pembatalan.
- [x] Menyimpan dan membuka e-tiket PDF dengan notifikasi hasil operasi serta akses arsip luring.
- [x] Menyinkronkan jadwal dan status antrean serta memuat ulang data saat koneksi pulih.
- [x] Membuat APK debug dan menjalankan sembilan skenario pengujian Android pada bagian 8.

## 6. Progres Mingguan Pertemuan 9-16

| Pertemuan | Fokus | Hasil pengembangan |
|:---:|---|---|
| 9 | Analisis kebutuhan | Menetapkan alur pelanggan dan admin, empat entitas, serta batasan aplikasi dalam SRS. |
| 10 | Basis data dan API | Menyiapkan skema MySQL dan koneksi PHP untuk aplikasi Android. |
| 11 | Autentikasi dan CRUDS | Menyiapkan sesi JWT dan operasi layanan, jadwal, serta reservasi sesuai peran. |
| 12 | Aplikasi Android | Menghubungkan Compose, Retrofit, DataStore, serta layar masuk dan daftar. |
| 13 | Katalog dan jadwal | Menampilkan detail layanan, pencarian, formulir admin, dan pilihan jam sesuai durasi. |
| 14 | Reservasi dan e-tiket | Menampilkan nomor antrean, riwayat, pembatalan, dan arsip PDF lokal. |
| 15 | Validasi dan integrasi | Memeriksa masukan pengguna, respons formulir admin, dan perubahan status pada kedua peran. |
| 16 | Pengujian akhir | Menguji pemulihan koneksi, akses PDF luring, dan alur reservasi. Menyusun dokumentasi dan APK debug. |

### Riwayat pengerjaan

<details>
<summary>21 November–27 Desember 2026 · Rancangan dan implementasi awal</summary>

#### 21 November 2026 — Rancangan awal

- **Dokumentasi proyek** — Menentukan peran pengguna, empat entitas data, teknologi, dan rencana fitur dalam [README awal `dec429e`](https://github.com/Raraandini/0152_BeauTime/commit/dec429e).

#### 23 Desember 2026 — Konfigurasi Android dan REST API

- **Konfigurasi proyek** — Menyiapkan Gradle, Jetpack Compose, izin internet, dan akses emulator ke server lokal melalui `10.0.2.2` pada versi debug.
- **Model data** — Menambahkan `PelangganUi.kt` untuk data pelanggan, layanan, jadwal, dan reservasi.
- **Layanan API** — Mendefinisikan antarmuka Retrofit di `ApiService.kt` untuk berkomunikasi dengan backend PHP.

#### 24 Desember 2026 — Penyimpanan sesi, integrasi API, dan tampilan

- `SimpanSesi.kt` menyimpan access token dan refresh token dengan DataStore Preferences.
- `RepositoriBeauTime.kt` menghubungkan ViewModel dengan REST API PHP melalui Retrofit.
- `PelangganViewModel.kt` mengelola keadaan layar, layanan, jadwal, reservasi, dan profil.
- `Color.kt` mendefinisikan palet cokelat, krem, dan warna pendukung antarmuka.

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
- **Validasi autentikasi** — Menyempurnakan validasi email maksimal 100 karakter serta kata sandi minimal 6 karakter dan maksimal 72 byte sesuai validasi aplikasi dan backend.

</details>

#### 30 Desember 2026 — Penyempurnaan dan pengujian Android

Pengujian di emulator mencakup alur admin dan pelanggan, termasuk membuka e-tiket saat perangkat tidak terhubung ke internet. Tabel berikut merangkum lima perubahan pada aplikasi Android.

| Commit | Perubahan |
|---|---|
| [d3fc1b4](https://github.com/Raraandini/0152_BeauTime/commit/d3fc1b4) | Memperbarui token otomatis dan mengelola sesi pengguna. |
| [c7a7bc2](https://github.com/Raraandini/0152_BeauTime/commit/c7a7bc2) | Menjaga isian formulir admin saat penyimpanan gagal. |
| [f05117d](https://github.com/Raraandini/0152_BeauTime/commit/f05117d) | Memeriksa pemilik, waktu, dan status sebelum pembatalan. |
| [b45d55a](https://github.com/Raraandini/0152_BeauTime/commit/b45d55a) | Memperbarui pilihan jadwal dan status antrean secara berkala. |
| [bb7958b](https://github.com/Raraandini/0152_BeauTime/commit/bb7958b) | Menampilkan gangguan koneksi dan memuat ulang data setelah koneksi pulih. |

#### 1 Januari 2027 — Dokumentasi pengujian API

Dua dari 31 endpoint telah diuji melalui Postman. Pemeriksaan koneksi API dan MySQL berhasil. Registrasi menghasilkan `201 Created` dengan peran `pelanggan`. Sepuluh skenario berikutnya, dari login hingga logout pelanggan, masih menunggu konfirmasi hasil.

Lihat [README backend](https://github.com/Raraandini/0152_API_BeauTime#progres-mingguan) untuk rincian pengujian API. Bagian 8 mencatat hasil pengujian aplikasi Android secara terpisah.

## 7. Menjalankan Aplikasi Android

1. Ikuti [panduan backend](https://github.com/Raraandini/0152_API_BeauTime#menjalankan-backend-di-xampp). Pastikan [pemeriksaan API](http://127.0.0.1:8000/api/health.php) menunjukkan koneksi database aktif.
2. Buka folder `0152_BeauTime` di Android Studio. Pilih JDK 21 untuk Gradle dan jalankan Gradle Sync.
3. Untuk Android Emulator, arahkan Retrofit ke `http://10.0.2.2:8000/api/` bila server berjalan di port 8000. Pastikan jalur akhir hanya memuat satu segmen `/api/`.
4. Pilih emulator Android API 26 atau lebih baru, lalu klik **Run**.
5. Daftarkan akun pelanggan. Untuk menguji pengelolaan salon, gunakan akun admin yang sudah tersedia di database lokal.

Untuk membuat APK debug, buka PowerShell di folder utama proyek Android dengan JDK 21 aktif.

```powershell
.\gradlew.bat :app:compileDebugKotlin
.\gradlew.bat :app:assembleDebug
```

APK tersedia di `app/build/outputs/apk/debug/app-debug.apk`.

## 8. Hasil Pengujian Fungsional

Pengujian manual mencakup akun admin dan pelanggan pada emulator Android yang terhubung ke REST API PHP lokal.

| Skenario | Hasil pengamatan | Status |
|---|---|:---:|
| Registrasi dan akun | Nama berupa angka, email terdaftar, dan kata sandi login yang salah ditolak. Perubahan profil, logout, dan login ulang berhasil. | Lulus |
| Hak akses | Pelanggan hanya melihat riwayat miliknya. Admin dapat mengelola katalog, jadwal, dan antrean. | Lulus |
| Layanan | Tambah, lihat, ubah, hapus, dan pencarian berhasil. Harga atau durasi nol ditolak. | Lulus |
| Jadwal | Pengelolaan slot dan filter tanggal berhasil. Jam selesai sebelum jam mulai ditolak. | Lulus |
| Booking | Nomor antrean terbit dan slot terisi tidak bisa dipesan kembali melalui aplikasi. | Lulus |
| Pembatalan | Pembatalan sebelum jadwal dimulai mengembalikan slot yang masih memenuhi syarat. Reservasi yang diproses atau selesai tidak dapat dibatalkan. | Lulus |
| Antrean | Pencarian nama dan nomor berhasil. Pelanggan melihat perubahan dari Menunggu ke Diproses lalu Selesai. | Lulus |
| E-tiket | Notifikasi berhasil muncul saat PDF disimpan dan dibuka. PDF di arsip tetap terbaca tanpa internet. | Lulus |
| Gangguan koneksi | Aplikasi tetap berjalan saat jaringan terputus dan memuat ulang data saat koneksi pulih. | Lulus |

**Akses luring.** Buka **E-Tiket → Arsip E-Tiket → Buka** untuk membaca PDF yang sudah disimpan. Status di PDF menunjukkan kondisi saat berkas dibuat. Gunakan **Perbarui** setelah sinkronisasi untuk menyimpan status terbaru.

**Sinkronisasi.** ViewModel mencoba memperbarui antrean dan jadwal terkait setiap 15 detik selama sesi aktif dan aplikasi tidak sedang memproses tindakan pengguna. Jika hasil pemesanan belum diketahui saat koneksi putus, periksa Antrean sebelum memesan lagi.

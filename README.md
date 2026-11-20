# BeauTime — Aplikasi Booking & Antrean Salon Kecantikan

**BeauTime** merupakan aplikasi mobile berbasis Android yang dirancang untuk membantu pengelolaan operasional reservasi dan antrean salon kecantikan secara digital[cite: 3]. Aplikasi ini memiliki dua jenis pengguna, yaitu **Admin (Stylist)** dan **Pelanggan**[cite: 3]. Admin dapat mengelola data layanan perawatan, mengatur ketersediaan jadwal operasional, serta memantau dan memperbarui status reservasi[cite: 3]. Sementara itu, Pelanggan dapat melihat katalog layanan salon, mencari slot waktu yang kosong, melakukan *booking* perawatan, membatalkan pesanan, serta mengunduh dan membaca e-tiket antrean secara lokal[cite: 3]. Aplikasi ini dikembangkan menggunakan Kotlin dan Jetpack Compose untuk memudahkan pengelolaan antrean salon secara lebih efektif dan terstruktur, sekaligus menghemat waktu pelanggan agar tidak perlu mengantre lama di lokasi[cite: 3].

## Identitas Mahasiswa
* **Nama:** `<Rara Andini Batrisyia>`
* **NIM:** `<20240140152>`
* **Kelas:** E
* **Topik Proyek:** UMKM
* **Mata Kuliah:** Pengembangan Aplikasi Mobile (PAM) 2026

---

## Rancangan Arsitektur & Teknologi
* **Bahasa & UI:** Kotlin Native & 100% Jetpack Compose (Deklaratif, tanpa XML)
* **Arsitektur:** MVVM (*Model-View-ViewModel*)
* **Navigasi:** Navigator Compose (Multi-page app)
* **Backend:** Web API menggunakan Script PHP (REST API JSON)
* **Basis Data:** RDBMS MySQL *(tanpa Room Database)*
* **Keamanan & Otorisasi:** JWT (*Access Token* & *Refresh Token*) + *Role-based UI*
* **Penyimpanan Lokal:** *File Storage* Android (Simpan & Baca E-Tiket `.pdf`/`.txt`)

---

## Rancangan Peran Pengguna (2 Role)
1. **Admin (Stylist):** Mengelola layanan perawatan (CRUDS), mengatur slot jadwal operasional (CRUDS), melihat seluruh antrean harian, mencari data *booking*, serta memperbarui status reservasi (`Menunggu` / `Selesai`).
2. **Pelanggan (User):** Melihat & mencari katalog layanan, mencari slot jadwal kosong, membuat *booking* perawatan, membatalkan pesanan sebelum jadwal tiba, serta mengunduh dan membaca E-Tiket reservasi secara lokal.

---

## Rancangan Basis Data (4 Entitas Utama Berelasi)
1. **`User`**: Menyimpan data akun Admin (Stylist) dan Pelanggan (`id_user`, `nama`, `email`, `password`, `role`).
2. **`Layanan_Treatment`**: Menyimpan katalog menu perawatan salon seperti *Hair Spa, Nail Art, Facial* (`id_layanan`, `nama_layanan`, `deskripsi`, `harga`, `durasi`).
3. **`Jadwal_Tersedia`**: Menyimpan slot tanggal dan jam operasional salon (`id_jadwal`, `tanggal`, `jam_mulai`, `jam_selesai`, `status`).
4. **`Booking_Reservasi`**: Menyimpan transaksi antrean yang menghubungkan `User`, `Layanan_Treatment`, dan `Jadwal_Tersedia` (`id_booking`, `id_user`, `id_layanan`, `id_jadwal`, `nomor_antrean`, `status_booking`).

---

## Status Pengembangan Fitur
- [x] Inisialisasi Repositori & Rancangan Proyek (`README.md`)
- [ ] Perancangan Skema Database MySQL (4 Entitas Relasional
- [ ] Pembuatan Web API PHP (Auth JWT + Endpoint CRUDS)
- [ ] Setup Proyek Jetpack Compose, MVVM & Navigator Compose
- [ ] Fitur Autentikasi (Register, Login, Refresh Token & Role-based UI)
- [ ] Fitur CRUDS Layanan Perawatan (`Layanan_Treatment`)
- [ ] Fitur CRUDS Jadwal Operasional (`Jadwal_Tersedia`)
- [ ] Fitur CRUDS Booking & Antrean (`Booking_Reservasi`)
- [ ] Fitur Simpan & Baca E-Tiket Lokal (*File Storage*)
- [ ] Pengujian Keseluruhan & Perbaikan Bug

---

## Laporan Progres Mingguan (1 Update / Minggu)

| Minggu | Tanggal | Fokus Progres Mingguan | Status |
| :--- | :--- | :--- | :--- |
| **Minggu 1** | 21 Nov 2026 | Inisialisasi repositori GitHub dan penyusunan rancangan aplikasi, role, entitas data, serta daftar fitur pada `README.md`. | Selesai |
| **Minggu 2** | `TBD` | Pembuatan struktur database MySQL (4 entitas berelasi) dan dasar Web API PHP. | Rencana |
| **Minggu 3** | `TBD` | Penyelesaian Web API PHP (Autentikasi JWT Access/Refresh Token dan endpoint CRUDS). | Rencana |
| **Minggu 4** | `TBD` | Inisialisasi proyek Android Studio (Jetpack Compose, MVVM, Navigator Compose) & halaman Login/Register. | Rencana |
| **Minggu 5** | `TBD` | Implementasi fitur CRUDS `Layanan_Treatment` dan `Jadwal_Tersedia`. | Rencana |
| **Minggu 6** | `TBD` | Implementasi fitur CRUDS `Booking_Reservasi` dan simpan/baca E-Tiket lokal. | Rencana |
| **Minggu 7** | `TBD` | Pengujian alur aplikasi, validasi form, *polishing* UI Compose, dan finalisasi dokumentasi. | Rencana |
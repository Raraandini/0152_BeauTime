package com.example.beautime.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.beautime.apiservice.Isian
import com.example.beautime.datastore.SimpanSesi
import com.example.beautime.modeldata.*
import com.example.beautime.repositori.*
import kotlinx.coroutines.*
import java.io.IOException
import java.time.LocalDate

// Data sementara selama proses reservasi
class FormReservasi(
    val layanan: LayananUi,
    val hari: LocalDate? = null,
    val jam: List<Slot>? = null
)

class PelangganViewModel(
    app: Application
) : AndroidViewModel(app) {

    private val repo = RepositoriBeauTime(
        SimpanSesi(app)
    )

    var akun by mutableStateOf<Akun?>(null)
        private set

    var awal by mutableStateOf(true)
        private set

    var sibuk by mutableStateOf(false)
        private set

    private var generasi = 0L

    var koneksiBermasalah by mutableStateOf(false)
        private set

    private fun catatGangguan(e: Exception) {
        koneksiBermasalah = true
        pesanSinkron = when {
            e is IOException -> "Server tidak dapat dijangkau. Data terakhir ditampilkan."
            e is GagalApi && e.kode >= 500 -> "Server sedang bermasalah. Data terakhir ditampilkan."
            else -> "Data belum sinkron. Pembaruan akan dicoba kembali."
        }
    }

    private fun pulih() {
        koneksiBermasalah = false
        pesanSinkron = ""
    }

    var pesanSinkron by mutableStateOf("")
        private set

    var pesan by mutableStateOf("")

    var baruDaftar by mutableStateOf(false)

    var layanan by mutableStateOf(
        listOf<LayananUi>()
    )
        private set

    var slot by mutableStateOf(
        listOf<Slot>()
    )
        private set

    var antrean by mutableStateOf(
        listOf<ReservasiUi>()
    )
        private set

    var filterAdmin by mutableStateOf<LocalDate?>(null)
        private set

    var reservasi by mutableStateOf<FormReservasi?>(null)
        private set

    val admin: Boolean
        get() = akun?.role == "admin"

    val aktif: ReservasiUi?
        get() = antrean
            .filter {

                it.status_booking in listOf(
                    "Menunggu",
                    "Diproses"
                )
            }
            .minByOrNull {

                it.tanggal + it.jam_mulai
            }

    private fun bersih() {

        pulih()
        reservasi = null
        filterAdmin = null
        akun = null
        layanan = emptyList()
        slot = emptyList()
        antrean = emptyList()
        baruDaftar = false
    }

    // Menjalankan proses asynchronous
    private fun kerja(
        aksi: suspend () -> Unit
    ) {

        if (sibuk) return

        generasi++
        sibuk = true
        pesan = ""

        viewModelScope.launch {

            try {

                aksi()

            } catch (e: CancellationException) {

                throw e

            } catch (e: SesiHabis) {

                bersih()

                pesan = "Sesi berakhir. Masuk kembali."

            } catch (e: Exception) {

                if (e is IOException || (e is GagalApi && e.kode >= 500)) catatGangguan(e)
                val info = when (e) {

                    is GagalApi ->
                        e.message ?: "Permintaan ditolak."

                    is IOException ->
                        "Koneksi gagal. Cek server dan muat ulang."

                    else ->
                        "Periksa format respons atau penyimpanan sesi."
                }

                pesan = listOf(
                    pesan,
                    info
                ).filter {
                    it.isNotBlank()
                }.joinToString(" ")

            } finally {

                sibuk = false
                awal = false
            }
        }
    }

    init {

        kerja {

            akun = repo.lokal()

            if (akun != null) {

                bacaData()
            }
        }
    }

    // Polling ringan selama ViewModel aktif; tidak mengubah status loading CRUD.
    init {
        viewModelScope.launch {
            while (isActive) {
                delay(15_000L)
                if (!sibuk && akun != null) sinkronOtomatis()
            }
        }
    }

    private suspend fun sinkronOtomatis() {
        val pengguna = akun ?: return
        val versi = generasi
        fun masihSama() = !sibuk && generasi == versi &&
                akun?.id_user == pengguna.id_user && akun?.role == pengguna.role

        try {
            if (koneksiBermasalah) {
                val profil = repo.profil()
                if (!masihSama()) return
                if (profil.id_user != pengguna.id_user || profil.role != pengguna.role) {
                    throw SesiHabis()
                }
                val katalog = repo.layanan()
                if (!masihSama()) return
                akun = profil
                layanan = katalog
            }
            val semua = repo.booking()
            if (!masihSama()) return
            if (pengguna.role == "pelanggan" && semua.any { it.id_user == null }) {
                throw GagalApi(0, "Respons booking perlu id_user.")
            }
            antrean = semua.filter {
                pengguna.role == "admin" || it.id_user == pengguna.id_user
            }

            if (pengguna.role == "admin") {
                val tanggal = filterAdmin
                val baru = repo.jadwal(tanggal)
                if (!masihSama() || filterAdmin != tanggal) return
                slot = baru
            } else {
                val form = reservasi
                val hari = form?.hari
                if (form != null && hari != null) {
                    val baru = repo.jamTersedia(hari, form.layanan)
                    if (!masihSama() || reservasi !== form) return
                    reservasi = FormReservasi(form.layanan, hari, baru)
                }
            }
            if (masihSama()) pulih()
        } catch (e: CancellationException) {
            throw e
        } catch (e: SesiHabis) {
            if (masihSama()) {
                bersih()
                pesan = "Sesi berakhir. Masuk kembali."
            }
        } catch (e: Exception) {
            if (masihSama()) {
                catatGangguan(e)
            }
        }
    }

    // Memuat data utama aplikasi
    private suspend fun bacaData() {

        val p = repo.profil()

        akun = p

        val gagal = mutableListOf<String>()

        suspend fun ambil(
            nama: String,
            blok: suspend () -> Unit
        ) {

            try {

                blok()

            } catch (e: Exception) {

                if (
                    e is CancellationException ||
                    e is SesiHabis
                ) {
                    throw e
                }

                catatGangguan(e)
                gagal.add(
                    nama + if (e is GagalApi) {
                        " (${e.message})"
                    } else {
                        ""
                    }
                )
            }
        }

        ambil("layanan") {

            layanan = repo.layanan()
        }

        if (admin) {

            ambil("jadwal") {

                slot = repo.jadwal(filterAdmin)
            }
        }

        ambil("reservasi") {

            val semua = repo.booking()

            if (
                p.role == "pelanggan" &&
                semua.any { it.id_user == null }
            ) {

                throw GagalApi(
                    0,
                    "Respons booking perlu id_user."
                )
            }

            antrean = semua.filter {

                p.role == "admin" ||
                        it.id_user == p.id_user
            }
        }

        if (gagal.isEmpty()) {
            val form = reservasi
            val hari = form?.hari
            if (form != null && hari != null) {
                ambil("pilihan jam") {
                    val jam = repo.jamTersedia(hari, form.layanan)
                    reservasi = FormReservasi(form.layanan, hari, jam)
                }
            }
            if (gagal.isEmpty()) pulih()
        }
        if (gagal.isNotEmpty()) {

            pesan += " Gagal memuat ${
                gagal.joinToString()
            }. Coba muat ulang."
        }
    }

    // Pencarian jadwal admin
    fun cariAdmin(
        hari: LocalDate?
    ) = kerja {

        if (!admin) return@kerja

        filterAdmin = hari

        slot = emptyList()

        slot = repo.jadwal(hari)
    }

    // Membuka kalender reservasi
    fun bukaReservasi(
        l: LayananUi
    ) {

        if (
            sibuk ||
            akun?.role != "pelanggan"
        ) return

        pesan = ""

        reservasi = FormReservasi(l)
    }

    // Menutup reservasi
    fun tutupReservasi() {

        if (!sibuk) {

            reservasi = null
        }
    }

    // Mengambil pilihan jam dari backend
    private suspend fun ambilJam(
        l: LayananUi,
        hari: LocalDate
    ) {

        // Menghapus pilihan jam sebelumnya
        reservasi = FormReservasi(
            l,
            hari
        )

        if (hari < sekarang().toLocalDate()) {

            pesan = "Tanggal sudah lewat. Pilih tanggal lain."

            return
        }

        val daftarJam = repo.jamTersedia(
            hari,
            l
        )

        reservasi = FormReservasi(
            l,
            hari,
            daftarJam
        )
    }

    // Dipanggil setelah pelanggan memilih tanggal
    fun cariJam(
        hari: LocalDate
    ) = kerja {

        val l = reservasi?.layanan
            ?: return@kerja

        ambilJam(
            l,
            hari
        )
    }

    // Konfirmasi reservasi pelanggan
    fun konfirmasi(
        id: Int
    ) = kerja {

        if (koneksiBermasalah) {
            pesan = "Tunggu hingga data kembali sinkron."
            return@kerja
        }
        val r = reservasi
            ?: return@kerja

        val hari = r.hari
            ?: return@kerja

        val j = r.jam?.find {

            it.id_jadwal == id
        }

        if (
            j == null ||
            !j.cocok(r.layanan)
        ) {

            pesan = "Jam ini sudah tidak tersedia. Pilih lagi."

            ambilJam(
                r.layanan,
                hari
            )

            return@kerja
        }

        try {

            pesan = repo.pesan(
                r.layanan,
                j
            )

        } catch (e: GagalApi) {

            if (
                e.kode != 409 &&
                e.kode != 404
            ) {

                throw e
            }

            // Slot telah diambil atau berubah
            pesan = e.message
                ?: "Jadwal berubah. Pilih lagi."

            ambilJam(
                r.layanan,
                hari
            )

            return@kerja

        } catch (e: IOException) {

            catatGangguan(e)
            reservasi = null

            pesan = "Hasil pemesanan belum diketahui. " +
                    "Muat ulang Antrean sebelum memesan lagi."

            return@kerja
        }

        reservasi = null

        // Memperbarui daftar antrean
        bacaData()
    }

    fun muat() = kerja {

        bacaData()
    }

    fun cek() = kerja {

        pesan = repo.cek()
    }

    // Digunakan saat registrasi dan saat pelanggan mengubah profil.
    private val polaNomorHp = Regex("[+]?[0-9]{10,15}")

    fun nomorHpValid(hp: String): Boolean {
        return polaNomorHp.matches(hp.trim())
    }

    // Login dan registrasi
    fun autentikasi(
        daftar: Boolean,
        nama: String,
        hp: String,
        email: String,
        sandi: String,
        ulang: String
    ) = kerja {

        val mail = email.trim().lowercase()

        val salah = when {

            mail.length > 100 ->
                "Email maksimal 100 karakter."

            !Patterns.EMAIL_ADDRESS.matcher(mail).matches() ->
                "Format email tidak valid."

            sandi.isBlank() ->
                "Isi kata sandi."

            !daftar -> null

            nama.trim().length !in 1..100 ->
                "Nama wajib diisi, maksimal 100 karakter."

            !Regex("""\p{L}+(?: +\p{L}+)*""").matches(nama.trim()) ->
                "Nama lengkap hanya boleh berisi huruf dan spasi."

            !nomorHpValid(hp) ->
                "Nomor HP harus terdiri dari 10–15 digit dan boleh diawali +."

            sandi.length < 6 ||
                    sandi.toByteArray().size > 72 ->
                "Minimal 6 karakter, maksimal 72 byte."

            sandi != ulang ->
                "Konfirmasi kata sandi berbeda."

            else -> null
        }

        if (salah != null) {

            pesan = salah

        } else if (daftar) {

            repo.daftar(
                mapOf(
                    "nama" to nama.trim(),
                    "no_hp" to hp.trim(),
                    "email" to mail,
                    "password" to sandi
                )
            )

            pesan = "Akun berhasil dibuat. Silakan masuk."

            baruDaftar = true

        } else {

            akun = repo.login(
                mail,
                sandi
            )

            bacaData()
        }
    }

    // Membatalkan reservasi milik pelanggan setelah validasi ulang.
    fun batalkanReservasi(id: Int, berhasil: () -> Unit) = kerja {
        if (koneksiBermasalah) {
            pesan = "Tunggu hingga data kembali sinkron."
            return@kerja
        }
        val pengguna = akun
        val r = antrean.find { it.id_booking == id }
        if (pengguna == null || pengguna.role != "pelanggan" || r == null ||
            r.id_user != pengguna.id_user || !r.bisaBatal
        ) {
            pesan = "Reservasi tidak dapat dibatalkan. Muat ulang Antrean."
            bacaData()
            return@kerja
        }

        val hasil = try {
            repo.tulis("booking", "hapus", mapOf("id_booking" to id))
        } catch (e: GagalApi) {
            pesan = e.message ?: "Pembatalan gagal."
            if (e.kode in listOf(404, 409)) bacaData()
            return@kerja
        } catch (e: IOException) {
            catatGangguan(e)
            pesan = "Hasil pembatalan belum diketahui. Muat ulang Antrean sebelum mencoba lagi."
            bacaData()
            return@kerja
        }
        pesan = hasil.message ?: "Reservasi berhasil dibatalkan."
        berhasil()
        bacaData()
    }

    // Operasi CRUD
    fun tulis(
        bagian: String,
        aksi: String,
        data: Isian,
        berhasil: () -> Unit = {}
    ) = kerja {

        val hasil = try {

            repo.tulis(
                bagian,
                aksi,
                data
            )

        } catch (e: GagalApi) {

            if (
                e.kode == 409 &&
                bagian == "booking"
            ) {

                pesan = e.message
                    ?: "Jadwal berubah."

                bacaData()

                return@kerja
            }

            throw e
        }

        pesan = hasil.message
            ?: "Berhasil disimpan."

        berhasil()
        bacaData()
    }

    // Logout
    fun keluar() = kerja {

        try {

            repo.keluar()

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            pesan = "Aplikasi keluar. Pencabutan sesi " +
                    "di server belum terkonfirmasi."

        } finally {

            bersih()
        }
    }
}

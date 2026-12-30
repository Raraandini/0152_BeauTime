package com.example.beautime.repositori

import com.example.beautime.apiservice.*
import com.example.beautime.datastore.Penyimpanan
import com.example.beautime.modeldata.*
import com.google.gson.*
import java.time.LocalDate
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class GagalApi(
    val kode: Int,
    pesan: String
) : Exception(pesan)

class SesiHabis : Exception(
    "Sesi berakhir. Silakan masuk kembali."
)

class RepositoriBeauTime(
    private val simpan: Penyimpanan,
    private val api: ApiService = ApiConfig.apiService
) {
    private val gson = Gson()

    // Semua instance memakai satu DataStore sesi di proses aplikasi ini.
    private companion object {
        val kunci = Mutex()
    }

    private fun Hasil.isi(): Balasan {
        val b = body() ?: errorBody()?.use {
            runCatching {
                gson.fromJson(it.string(), Balasan::class.java)
            }.getOrNull()
        }

        if (!isSuccessful || b?.success != true) {
            throw GagalApi(
                code(),
                b?.message ?: "Periksa respons API (HTTP ${code()})."
            )
        }

        return b
    }

    private inline fun <reified T> Balasan.objek(): T {
        return gson.fromJson(data, T::class.java)
            ?: throw GagalApi(0, "Data API kosong.")
    }

    private fun Akun?.valid(): Boolean {
        return this != null && id_user > 0 &&
                role in listOf("admin", "pelanggan") &&
                !nama.isNullOrBlank() &&
                !email.isNullOrBlank() &&
                !no_hp.isNullOrBlank()
    }

    suspend fun cek(): String {
        return api.cekKoneksi().isi().message ?: "API merespons."
    }

    suspend fun lokal(): Akun? = kunci.withLock {
        simpan.baca()?.user
    }

    suspend fun daftar(data: Isian) {
        api.daftar(data).isi()
    }

    suspend fun login(email: String, sandi: String): Akun = kunci.withLock {
        val s = api.login(
            mapOf("email" to email, "password" to sandi)
        ).isi().objek<Sesi>()

        if (!s.user.valid() || s.access_token.isNullOrBlank() ||
            s.refresh_token.isNullOrBlank()
        ) {
            throw GagalApi(0, "Respons login tidak memuat sesi yang lengkap.")
        }

        simpan.simpan(s)
        s.user
    }

    private suspend fun habis(): Nothing {
        withContext(NonCancellable) {
            simpan.hapus()
        }
        throw SesiHabis()
    }

    // Dipanggil di dalam kunci sesi. Server mengganti kedua token sekaligus.
    private suspend fun perbaruiSesi(lama: Sesi): Sesi {
        val respons = api.refresh(
            mapOf("refresh_token" to lama.refresh_token)
        )

        if (respons.code() == 401) {
            respons.errorBody()?.close()
            habis()
        }

        val token = respons.isi().objek<Pasangan>()
        if (token.access_token.isNullOrBlank() || token.refresh_token.isNullOrBlank()) {
            throw GagalApi(0, "Pasangan token dari server tidak lengkap.")
        }

        val baru = Sesi(token.access_token, token.refresh_token, lama.user)

        // Setelah rotasi berhasil, token lama sudah tidak dapat dipakai lagi.
        withContext(NonCancellable) {
            simpan.simpan(baru)
        }
        currentCoroutineContext().ensureActive()
        return baru
    }

    // Permintaan dan pembaruan profil harus merujuk pada sesi yang sama.
    private suspend fun <T> denganSesi(
        kirim: suspend (String) -> Hasil,
        proses: suspend (Balasan, Sesi) -> T
    ): T = kunci.withLock {
        val lama = simpan.baca() ?: throw SesiHabis()
        val awal = kirim("Bearer ${lama.access_token}")

        if (awal.code() != 401) {
            return@withLock proses(awal.isi(), lama)
        }

        awal.errorBody()?.close()
        val baru = perbaruiSesi(lama)

        // Ulangi sekali saja agar sesi yang ditolak tidak memicu refresh berulang.
        val ulang = kirim("Bearer ${baru.access_token}")
        if (ulang.code() == 401) {
            ulang.errorBody()?.close()
            habis()
        }

        proses(ulang.isi(), baru)
    }

    private suspend fun aman(
        blok: suspend (String) -> Hasil
    ): Balasan = denganSesi(blok) { hasil, _ -> hasil }

    suspend fun profil(): Akun = denganSesi(
        kirim = { api.profil(it) }
    ) { hasil, sesi ->
        val p = hasil.objek<Akun>()
        if (!p.valid() || p.id_user != sesi.user.id_user) {
            habis()
        }

        simpan.simpan(Sesi(sesi.access_token, sesi.refresh_token, p))
        p
    }

    // Mengubah respons JSON menjadi daftar data
    private inline fun <reified T> Balasan.baris(bagian: String): List<T> {
        val d = data
        val list = when {
            d == null || d.isJsonNull -> return emptyList()
            d.isJsonArray -> d.asJsonArray
            d.isJsonObject -> d.asJsonObject
                .entrySet()
                .map { it.value }
                .firstOrNull { it.isJsonArray }?.asJsonArray
            else -> null
        } ?: throw GagalApi(0, "Format data $bagian tidak sesuai.")

        return list.map {
            if (!it.isJsonObject) {
                throw GagalApi(0, "Baris $bagian tidak valid.")
            }
            gson.fromJson(it, T::class.java)
        }
    }

    // Mengambil katalog layanan
    suspend fun layanan(): List<LayananUi> {
        return aman {
            api.baca(it, "layanan")
        }.baris<LayananUi>("layanan").onEach {
            require(
                it.id_layanan > 0 &&
                        !it.nama_layanan.isNullOrBlank() &&
                        !it.deskripsi.isNullOrBlank()
            )
        }
    }

    // Mengambil jadwal dari backend
    suspend fun jadwal(
        hari: LocalDate? = null,
        tersedia: Boolean = false
    ): List<Slot> {
        val hasil = aman { token ->
            if (hari == null) {
                api.baca(token, "jadwal")
            } else {
                api.cariJadwal(token, hari.toString(), if (tersedia) 1 else 0)
            }
        }

        return hasil
            .baris<Slot>("jadwal")
            .onEach {
                require(
                    it.id_jadwal > 0 &&
                            !it.tanggal.isNullOrBlank() &&
                            !it.jam_mulai.isNullOrBlank() &&
                            !it.jam_selesai.isNullOrBlank()
                )
            }
            .filter { hari == null || it.tanggal == hari.toString() }
            .sortedWith(compareBy({ it.tanggal }, { it.jam_mulai }))
    }

    // Menampilkan jam yang tersedia untuk pelanggan
    suspend fun jamTersedia(
        hari: LocalDate,
        layanan: LayananUi
    ): List<Slot> {
        return jadwal(hari = hari, tersedia = true).filter {
            it.status_tersedia == 1 &&
                    layanan.durasi_menit > 0 &&
                    it.cocok(layanan)
        }.distinctBy { it.id_jadwal }
    }

    // Membuat reservasi
    suspend fun pesan(layanan: LayananUi, slot: Slot): String {
        val hasil = tulis(
            "booking",
            "tambah",
            mapOf(
                "id_layanan" to layanan.id_layanan,
                "id_jadwal" to slot.id_jadwal
            )
        )

        val tiket = hasil.data
            ?.takeIf { it.isJsonObject }
            ?.asJsonObject
            ?.get("nomor_antrean")
            ?.takeIf { it.isJsonPrimitive }
            ?.asString

        return if (tiket.isNullOrBlank()) {
            "Reservasi berhasil. Buka Antrean untuk melihat tiket."
        } else {
            "Reservasi berhasil. Nomor antrean $tiket."
        }
    }

    // Mengambil daftar reservasi
    suspend fun booking(): List<ReservasiUi> {
        return aman {
            api.baca(it, "booking")
        }.baris<ReservasiUi>("booking").onEach {
            require(
                it.id_booking > 0 &&
                        !it.nomor_antrean.isNullOrBlank() &&
                        !it.nama_layanan.isNullOrBlank() &&
                        !it.status_booking.isNullOrBlank() &&
                        !it.tanggal.isNullOrBlank() &&
                        !it.jam_mulai.isNullOrBlank()
            )
        }
    }

    // Menjalankan operasi tambah, ubah, hapus
    suspend fun tulis(
        bagian: String,
        aksi: String,
        data: Isian
    ): Balasan {
        return aman { token ->
            when (aksi) {
                "tambah" -> api.tambah(token, bagian, data)
                "ubah" -> api.ubah(token, bagian, data)
                "hapus" -> api.hapus(token, bagian, data)
                else -> error("Operasi tidak dikenal")
            }
        }
    }

    // Hapus sesi perangkat meski proses logout dibatalkan atau server gagal.
    suspend fun keluar() {
        val refreshToken = withContext(NonCancellable) {
            kunci.withLock {
                try {
                    simpan.baca()?.refresh_token
                } finally {
                    simpan.hapus()
                }
            }
        }

        // Permintaan jaringan tetap bisa dibatalkan.
        currentCoroutineContext().ensureActive()
        if (!refreshToken.isNullOrBlank()) {
            api.logout(mapOf("refresh_token" to refreshToken)).isi()
        }
    }
}

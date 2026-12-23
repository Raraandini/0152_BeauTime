package com.example.beautime.modeldata

import com.google.gson.JsonElement
import java.time.LocalDateTime
import java.time.ZoneId

// Format respons JSON backend
class Balasan(
    val success: Boolean,
    val message: String?,
    val data: JsonElement?
)

// Data pengguna
class Akun(
    val id_user: Int,
    val nama: String,
    val email: String,
    val no_hp: String,
    val role: String
)

// Data hasil login
class Sesi(
    val access_token: String,
    val refresh_token: String,
    val user: Akun
)

// Data hasil refresh token
class Pasangan(
    val access_token: String,
    val refresh_token: String
)

// Waktu Indonesia Barat
fun sekarang(): LocalDateTime {
    return LocalDateTime.now(
        ZoneId.of("Asia/Jakarta")
    )
}

// Data layanan perawatan
class LayananUi(
    val id_layanan: Int,
    val nama_layanan: String,
    val deskripsi: String,
    val harga: Double,
    val durasi_menit: Int
) {

    val nama get() = nama_layanan

    // Menyesuaikan gambar layanan yang sudah tersedia
    val gambar get() = when {

        nama.contains("cream", true) -> 1

        nama.contains("facial", true) -> 2

        nama.contains("nail", true) -> 3

        else -> 0
    }
}

// Data jadwal
class Slot(
    val id_jadwal: Int,
    val tanggal: String,
    val jam_mulai: String,
    val jam_selesai: String,
    val status_tersedia: Int,
    val bisa_dipesan: Int?
) {

    val label get() =
        "$tanggal • ${jam_mulai.take(5)}–${jam_selesai.take(5)} WIB"

    val terbuka get() =
        (bisa_dipesan ?: status_tersedia) == 1

    // Memeriksa kecocokan durasi layanan
    fun cocok(l: LayananUi): Boolean {

        return runCatching {

            val awal = LocalDateTime.parse(
                "${tanggal}T$jam_mulai"
            )

            val akhir = LocalDateTime.parse(
                "${tanggal}T$jam_selesai"
            )

            terbuka &&
                    awal > sekarang() &&
                    awal.plusMinutes(
                        l.durasi_menit.toLong()
                    ) <= akhir

        }.getOrDefault(false)
    }
}

// Data reservasi
class ReservasiUi(
    val id_booking: Int,
    val id_user: Int?,
    val nomor_antrean: String,
    val nama_layanan: String,
    val nama_pelanggan: String?,
    val tanggal: String,
    val jam_mulai: String,
    val status_booking: String,
    val harga: Double?
) {

    val jadwal get() =
        "$tanggal • ${jam_mulai.take(5)} WIB"

    val bisaBatal get() =
        status_booking == "Menunggu" &&
                runCatching {

                    LocalDateTime.parse(
                        "${tanggal}T$jam_mulai"
                    ) > sekarang()

                }.getOrDefault(false)
}
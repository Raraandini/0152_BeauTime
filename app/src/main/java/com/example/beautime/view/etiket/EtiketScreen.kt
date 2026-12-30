package com.example.beautime.view.etiket

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.beautime.modeldata.ReservasiUi
import com.example.beautime.ui.theme.*
import com.example.beautime.utils.PengelolaETiket
import com.example.beautime.view.component.*
import com.example.beautime.viewmodel.PelangganViewModel
import kotlinx.coroutines.*
import java.io.File

private data class HasilPdf(
    val pesan: String,
    val gambar: Bitmap? = null
)

// Penyimpanan yang berhasil tetap dilaporkan jika pratinjau gagal.
private fun simpanDanBuka(
    pdf: PengelolaETiket,
    nama: String,
    reservasi: ReservasiUi,
    perbarui: Boolean
): HasilPdf {
    val file = pdf.simpan(nama, reservasi)
    val hasil = if (perbarui) "diperbarui" else "disimpan"

    return try {
        HasilPdf("PDF berhasil $hasil dan dibuka.", pdf.baca(file))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        HasilPdf("PDF berhasil $hasil, tetapi gagal dibuka.")
    }
}

@Composable
fun EtiketScreen(
    vm: PelangganViewModel,
    kode: String?,
    selesai: () -> Unit
) {
    val pengguna = vm.akun ?: return
    val ctx = LocalContext.current
    val pdf = remember(pengguna.id_user) {
        PengelolaETiket(ctx.applicationContext, pengguna.id_user)
    }

    val scope = rememberCoroutineScope()
    val selesaiTerbaru by rememberUpdatedState(selesai)
    var arsip by remember(pdf) { mutableStateOf(emptyList<File>()) }
    var cari by remember(pdf) { mutableStateOf("") }
    var gambar by remember(pdf) { mutableStateOf<Bitmap?>(null) }
    var hapus by remember(pdf) { mutableStateOf<File?>(null) }
    var sibuk by remember(pdf) { mutableStateOf(false) }
    var gagalArsip by remember(pdf) { mutableStateOf(false) }
    var versiArsip by remember(pdf) { mutableStateOf(0) }

    fun beriPesan(pesan: String) {
        Toast.makeText(ctx, pesan, Toast.LENGTH_SHORT).show()
    }

    // Memuat daftar saat halaman dibuka dan setelah isi folder berubah.
    LaunchedEffect(pdf, versiArsip) {
        try {
            arsip = withContext(Dispatchers.IO) { pdf.daftar() }
            gagalArsip = false
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            gagalArsip = true
            beriPesan("Arsip e-tiket gagal dimuat.")
        }
    }

    fun proses(
        pesanGagal: String,
        ubahArsip: Boolean = false,
        dariAntrean: Boolean = false,
        aksi: () -> HasilPdf
    ) {
        if (sibuk) return
        sibuk = true

        scope.launch {
            try {
                val hasil = withContext(Dispatchers.IO) { aksi() }
                gambar = hasil.gambar
                beriPesan(hasil.pesan)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                beriPesan(pesanGagal)
            } finally {
                sibuk = false
            }

            if (ubahArsip) versiArsip++
            if (dariAntrean) selesaiTerbaru()
        }
    }

    fun simpan(
        reservasi: ReservasiUi,
        perbarui: Boolean = false,
        dariAntrean: Boolean = false
    ) {
        proses(
            pesanGagal = if (perbarui) "PDF gagal diperbarui." else "PDF gagal disimpan.",
            ubahArsip = true,
            dariAntrean = dariAntrean
        ) {
            simpanDanBuka(pdf, pengguna.nama, reservasi, perbarui)
        }
    }

    val terpilih = vm.antrean.find { it.nomor_antrean == kode }
    val aktif = if (kode == null) vm.aktif else terpilih

    // Tunggu sampai data tersedia sebelum menangani kode dari halaman Antrean.
    LaunchedEffect(pdf, kode, terpilih, vm.sibuk, sibuk) {
        if (kode == null || sibuk || vm.sibuk) return@LaunchedEffect

        when {
            terpilih == null -> {
                beriPesan("Reservasi tidak ditemukan. Coba muat ulang Antrean.")
                selesaiTerbaru()
            }
            terpilih.status_booking == "Dibatalkan" -> {
                beriPesan("Reservasi sudah dibatalkan.")
                selesaiTerbaru()
            }
            else -> simpan(terpilih, dariAntrean = true)
        }
    }

    val hasilCari = arsip.filter {
        it.nameWithoutExtension.contains(cari.trim(), ignoreCase = true)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Panel(Beige) {
                Text(
                    text = "Tersimpan di Memori Perangkat",
                    style = MaterialTheme.typography.titleSmall
                )
                Kecil("PDF yang sudah tersimpan dapat dibaca tanpa koneksi internet.")
            }
        }

        if (sibuk) {
            item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
        }

        if (aktif != null) {
            item {
                Panel(Ink) {
                    Kecil("Nomor Antrean", Sand)
                    Text(
                        text = aktif.nomor_antrean,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(text = aktif.nama_layanan)
                    Kecil(aktif.jadwal, Sand)
                    Status(aktif.status_booking)

                    Button(
                        enabled = !sibuk && kode == null &&
                                aktif.status_booking != "Dibatalkan",
                        colors = ButtonDefaults.buttonColors(containerColor = Honey),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { simpan(aktif) }
                    ) {
                        Text("Simpan dan Buka PDF")
                    }
                }
            }
        }

        item {
            Judul("Arsip E-Tiket", "${arsip.size} berkas")
            OutlinedTextField(
                value = cari,
                onValueChange = { cari = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Cari nomor antrean") },
                singleLine = true
            )
        }

        if (gagalArsip) {
            item {
                Kecil("Arsip e-tiket gagal dimuat.", Red)
                TextButton(
                    enabled = !sibuk,
                    onClick = { versiArsip++ }
                ) {
                    Text("Coba lagi")
                }
            }
        } else if (hasilCari.isEmpty() && !sibuk) {
            item {
                Kecil(
                    if (arsip.isEmpty()) "Belum ada e-tiket yang tersimpan."
                    else "Nomor antrean tidak ditemukan."
                )
            }
        }

        if (!gagalArsip) {
            items(hasilCari, key = { it.name }) { file ->
                Panel {
                    Text(text = file.name, style = MaterialTheme.typography.titleSmall)
                    val reservasi = vm.antrean.find {
                        it.nomor_antrean == file.nameWithoutExtension
                    }
                    reservasi?.let {
                        Kecil("Status terakhir • ${it.status_booking}")
                    }

                    Row {
                        TextButton(
                            enabled = !sibuk,
                            onClick = {
                                proses("PDF gagal dibuka. Periksa berkas e-tiket.") {
                                    HasilPdf("PDF berhasil dibuka.", pdf.baca(file))
                                }
                            }
                        ) {
                            Text("Buka")
                        }

                        if (reservasi != null) {
                            TextButton(
                                enabled = !sibuk,
                                onClick = { simpan(reservasi, perbarui = true) }
                            ) {
                                Text("Perbarui")
                            }
                        }

                        TextButton(
                            enabled = !sibuk,
                            onClick = { hapus = file }
                        ) {
                            Text("Hapus", color = Red)
                        }
                    }
                }
            }
        }
    }

    hapus?.let { file ->
        Konfirmasi(
            "Hapus PDF?",
            "Reservasi tetap ada di server.",
            "Hapus",
            { hapus = null }
        ) {
            hapus = null
            proses("PDF gagal dihapus.", ubahArsip = true) {
                check(file.delete())
                HasilPdf("PDF berhasil dihapus.")
            }
        }
    }

    gambar?.let { bitmap ->
        AlertDialog(
            onDismissRequest = { gambar = null },
            title = { Text("E-Tiket Offline") },
            text = {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Tiket salon",
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = { gambar = null }) {
                    Text("Tutup")
                }
            }
        )
    }
}

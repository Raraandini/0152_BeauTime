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
import com.example.beautime.ui.theme.*
import com.example.beautime.utils.PengelolaETiket
import com.example.beautime.view.component.*
import com.example.beautime.viewmodel.PelangganViewModel
import kotlinx.coroutines.*
import java.io.File

@Composable
fun EtiketScreen(
    vm: PelangganViewModel,
    kode: String?,
    selesai: () -> Unit
) {

    val pengguna = vm.akun ?: return

    val ctx = LocalContext.current

    val pdf = remember(pengguna.id_user) {

        PengelolaETiket(
            ctx.applicationContext,
            pengguna.id_user
        )
    }

    val scope = rememberCoroutineScope()

    var arsip by remember {
        mutableStateOf(listOf<File>())
    }

    var cari by remember {
        mutableStateOf("")
    }

    var gambar by remember {
        mutableStateOf<Bitmap?>(null)
    }

    var hapus by remember {
        mutableStateOf<File?>(null)
    }

    var sibuk by remember {
        mutableStateOf(false)
    }

    // Menjalankan operasi file lokal
    fun proses(
        info: String,
        aksi: () -> Bitmap?
    ) {

        if (sibuk) return

        sibuk = true

        scope.launch {

            try {

                gambar = withContext(
                    Dispatchers.IO
                ) {

                    aksi()
                }

                if (info.isNotEmpty()) {

                    Toast.makeText(
                        ctx,
                        info,
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Toast.makeText(
                    ctx,
                    "Operasi PDF gagal.",
                    Toast.LENGTH_SHORT
                ).show()

            } finally {

                arsip = withContext(
                    Dispatchers.IO
                ) {

                    pdf.daftar()
                }

                sibuk = false
            }
        }
    }

    val terpilih = vm.antrean.find {

        it.nomor_antrean == kode
    }

    val aktif = terpilih ?: vm.aktif

    // Membuka tiket dari halaman antrean
    LaunchedEffect(kode) {

        if (
            terpilih != null &&
            terpilih.status_booking != "Dibatalkan"
        ) {

            proses("E-Tiket berhasil disimpan") {

                pdf.baca(
                    pdf.simpan(
                        pengguna.nama,
                        terpilih
                    )
                )
            }

            selesai()

        } else {

            arsip = withContext(
                Dispatchers.IO
            ) {

                pdf.daftar()
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        item {

            Panel(Beige) {

                Text(
                    text = "Tersimpan di Memori Perangkat",
                    style = MaterialTheme.typography.titleSmall
                )

                Kecil(
                    "PDF yang sudah tersimpan dapat dibaca tanpa koneksi internet."
                )
            }
        }

        if (sibuk) {

            item {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (aktif != null) {

            item {

                Panel(Ink) {

                    Kecil(
                        "Nomor Antrean",
                        Sand
                    )

                    Text(
                        text = aktif.nomor_antrean,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = aktif.nama_layanan
                    )

                    Kecil(
                        aktif.jadwal,
                        Sand
                    )

                    Status(
                        aktif.status_booking
                    )

                    Button(

                        enabled =
                            !sibuk &&
                                    aktif.status_booking != "Dibatalkan",

                        colors = ButtonDefaults.buttonColors(
                            containerColor = Honey
                        ),

                        modifier = Modifier.fillMaxWidth(),

                        onClick = {

                            proses(
                                "PDF berhasil disimpan"
                            ) {

                                pdf.baca(
                                    pdf.simpan(
                                        pengguna.nama,
                                        aktif
                                    )
                                )
                            }
                        }
                    ) {

                        Text("Simpan dan Buka PDF")
                    }
                }
            }
        }

        item {

            Judul(
                "Arsip E-Tiket",
                "${arsip.size} berkas"
            )

            OutlinedTextField(
                value = cari,

                onValueChange = {
                    cari = it
                },

                modifier = Modifier.fillMaxWidth(),

                label = {
                    Text("Cari nomor antrean")
                },

                singleLine = true
            )
        }

        if (arsip.isEmpty()) {

            item {

                Kecil(
                    "Belum ada E-Tiket yang tersimpan."
                )
            }
        }

        items(
            arsip.filter {

                it.name.contains(
                    cari.trim(),
                    ignoreCase = true
                )
            }
        ) { file ->

            Panel {

                Text(
                    text = file.name,
                    style = MaterialTheme.typography.titleSmall
                )

                val reservasi = vm.antrean.find {

                    it.nomor_antrean ==
                            file.nameWithoutExtension
                }

                reservasi?.let {

                    Kecil(
                        "Status terakhir • ${it.status_booking}"
                    )
                }

                Row {

                    TextButton(
                        enabled = !sibuk,

                        onClick = {

                            proses("PDF dibuka") {

                                pdf.baca(file)
                            }
                        }
                    ) {

                        Text("Buka")
                    }

                    if (reservasi != null) {

                        TextButton(
                            enabled = !sibuk,

                            onClick = {

                                proses(
                                    "PDF berhasil diperbarui"
                                ) {

                                    pdf.baca(
                                        pdf.simpan(
                                            pengguna.nama,
                                            reservasi
                                        )
                                    )
                                }
                            }
                        ) {

                            Text("Perbarui")
                        }
                    }

                    TextButton(
                        enabled = !sibuk,

                        onClick = {
                            hapus = file
                        }
                    ) {

                        Text(
                            "Hapus",
                            color = Red
                        )
                    }
                }
            }
        }
    }

    // Konfirmasi hapus arsip
    hapus?.let { file ->

        Konfirmasi(
            "Hapus PDF?",

            "Reservasi tetap ada di server.",

            "Hapus",

            { hapus = null }

        ) {

            hapus = null

            proses("PDF berhasil dihapus") {

                check(file.delete())

                null
            }
        }
    }

    // Preview E-Tiket
    gambar?.let { bitmap ->

        AlertDialog(

            onDismissRequest = {
                gambar = null
            },

            title = {

                Text("E-Tiket Offline")
            },

            text = {

                Image(
                    bitmap = bitmap.asImageBitmap(),

                    contentDescription = "Tiket salon",

                    modifier = Modifier.fillMaxWidth()
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        gambar = null
                    }
                ) {

                    Text("Tutup")
                }
            }
        )
    }
}
package com.example.beautime.view.booking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import com.example.beautime.modeldata.*
import com.example.beautime.view.component.*
import com.example.beautime.ui.theme.*
import com.example.beautime.viewmodel.PelangganViewModel

@Composable
fun AntreanScreen(
    vm: PelangganViewModel,
    tiket: (String) -> Unit
) {

    var cari by remember {
        mutableStateOf("")
    }

    var filter by remember {
        mutableStateOf("Semua")
    }

    var batal by remember {
        mutableStateOf<ReservasiUi?>(null)
    }

    val hasil = vm.antrean.filter {

        (filter == "Semua" ||
                filter == it.status_booking) &&

                (
                        "${it.nomor_antrean} " +
                                "${it.nama_pelanggan.orEmpty()} " +
                                it.nama_layanan
                        ).contains(
                        cari.trim(),
                        ignoreCase = true
                    )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {

            Pencarian(
                "Cari nomor, nama atau layanan",

                listOf(
                    "Semua",
                    "Menunggu",
                    "Diproses",
                    "Selesai",
                    "Dibatalkan"
                ),

                cari,
                filter,
                { cari = it },
                { filter = it }
            )
        }

        item {

            Judul(
                if (vm.admin) {
                    "Antrean Salon"
                } else {
                    "Riwayat Reservasi"
                },

                "${hasil.size} reservasi"
            )
        }

        if (hasil.isEmpty()) {

            item {

                Kecil(
                    "Belum ada reservasi yang cocok."
                )
            }
        }

        items(hasil) { r ->

            Panel {

                Judul(r.nomor_antrean)

                Status(r.status_booking)

                if (vm.admin) {

                    Text(
                        r.nama_pelanggan
                            ?: "Pelanggan #${r.id_user}"
                    )
                }

                Text(
                    text = r.nama_layanan,
                    style = MaterialTheme.typography.titleMedium
                )

                Kecil(r.jadwal)

                r.harga?.let {

                    Kecil(
                        rupiah(it.toInt()),
                        Honey
                    )
                }

                HorizontalDivider(
                    color = Line
                )

                if (vm.admin) {

                    val berikut = when (
                        r.status_booking
                    ) {

                        "Menunggu" -> "Diproses"

                        "Diproses" -> "Selesai"

                        else -> null
                    }

                    if (berikut != null) {

                        Button(
                            enabled = !vm.sibuk,

                            onClick = {

                                vm.tulis(
                                    "booking",
                                    "ubah",

                                    mapOf(
                                        "id_booking" to
                                                r.id_booking,

                                        "status_booking" to
                                                berikut
                                    )
                                )
                            }
                        ) {

                            Text("Ubah ke $berikut")
                        }
                    }

                } else if (
                    r.status_booking != "Dibatalkan"
                ) {

                    Row {

                        if (r.bisaBatal) {

                            TextButton(
                                enabled = !vm.sibuk,

                                onClick = {
                                    batal = r
                                }
                            ) {

                                Text(
                                    "Batalkan",
                                    color = Red
                                )
                            }
                        }

                        Button(
                            onClick = {
                                tiket(r.nomor_antrean)
                            }
                        ) {

                            Text("Buka E-Tiket")
                        }
                    }
                }
            }
        }
    }

    batal?.let { r ->

        Konfirmasi(
            "Batalkan pesanan?",

            "${r.nomor_antrean} • ${r.jadwal}",

            "Ya, batalkan",

            { batal = null }

        ) {

            vm.tulis(
                "booking",
                "hapus",

                mapOf(
                    "id_booking" to r.id_booking
                )
            )

            batal = null
        }
    }
}
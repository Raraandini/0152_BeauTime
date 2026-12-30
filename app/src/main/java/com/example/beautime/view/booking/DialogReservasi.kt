package com.example.beautime.view.booking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.beautime.modeldata.sekarang
import com.example.beautime.ui.theme.*
import com.example.beautime.view.component.*
import com.example.beautime.viewmodel.PelangganViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val formatHari = DateTimeFormatter.ofPattern(
    "EEEE, d MMMM yyyy",
    Locale.forLanguageTag("id-ID")
)

private const val SATU_HARI = 86_400_000L

// Kalender pemilihan tanggal
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KalenderSalon(
    awal: LocalDate?,
    riwayat: Boolean = false,
    tutup: () -> Unit,
    pilih: (LocalDate) -> Unit
) {

    val kini = sekarang().toLocalDate()

    val tanggal = awal?.takeIf {

        riwayat || it >= kini

    } ?: kini

    // Pelanggan tidak dapat memilih tanggal lampau
    val aturan = remember(kini, riwayat) {

        object : SelectableDates {

            override fun isSelectableDate(
                utcTimeMillis: Long
            ): Boolean {

                return riwayat ||
                        utcTimeMillis >=
                        kini.toEpochDay() * SATU_HARI
            }

            override fun isSelectableYear(
                year: Int
            ): Boolean {

                return riwayat ||
                        year >= kini.year
            }
        }
    }

    val state = rememberDatePickerState(

        initialSelectedDateMillis =
            tanggal.toEpochDay() * SATU_HARI,

        selectableDates = aturan
    )

    val hari = state.selectedDateMillis?.let {

        LocalDate.ofEpochDay(
            Math.floorDiv(
                it,
                SATU_HARI
            )
        )
    }

    DatePickerDialog(

        onDismissRequest = tutup,

        confirmButton = {

            TextButton(

                enabled = hari != null &&
                        (riwayat || hari >= kini),

                onClick = {

                    hari?.let(pilih)
                }

            ) {

                Text("Pilih tanggal")
            }
        },

        dismissButton = {

            TextButton(
                onClick = tutup
            ) {

                Text("Batal")
            }
        }

    ) {

        DatePicker(

            state = state,

            // Menonaktifkan mode mengetik tanggal
            showModeToggle = false,

            title = null
        )
    }
}

// Dialog pemilihan jam reservasi
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DialogReservasi(
    vm: PelangganViewModel
) {

    val r = vm.reservasi ?: return

    val l = r.layanan

    val hari = r.hari

    var kalender by remember(l.id_layanan, hari) {

        mutableStateOf(false)
    }

    var id by remember(l.id_layanan, hari) {

        mutableStateOf<Int?>(null)
    }

    // Menampilkan kalender terlebih dahulu
    if (hari == null || kalender) {

        KalenderSalon(

            awal = hari,

            tutup = {

                if (hari == null) {

                    vm.tutupReservasi()

                } else {

                    kalender = false
                }
            },

            pilih = {

                kalender = false
                id = null
                vm.cariJam(it)
            }
        )

        return
    }

    // Memeriksa kembali ketersediaan jam
    val jam = r.jam.orEmpty().filter {

        it.cocok(l)
    }

    val pilihan = jam.find {

        it.id_jadwal == id
    }

    LaunchedEffect(jam.map { it.id_jadwal }, id) {
        if (id != null && jam.none { it.id_jadwal == id }) id = null
    }

    AlertDialog(

        onDismissRequest = vm::tutupReservasi,

        containerColor = Cream,

        title = {

            Text(
                text = l.nama,
                color = Ink,
                style = MaterialTheme.typography.titleLarge
            )
        },

        text = {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(
                        rememberScrollState()
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(10.dp)

            ) {

                // Informasi layanan
                Kecil(
                    "${l.durasi_menit} menit • ${
                        rupiah(l.harga.toInt())
                    }",
                    Honey
                )

                HorizontalDivider(
                    color = Line
                )

                Text(
                    text = "Tanggal perawatan",
                    style = MaterialTheme.typography.titleSmall,
                    color = Ink
                )

                // Tombol untuk mengganti tanggal
                OutlinedButton(

                    onClick = {

                        kalender = true
                    },

                    enabled = !vm.sibuk,

                    modifier = Modifier.fillMaxWidth(),

                    shape = sudut

                ) {

                    Icon(
                        imageVector = Icons.Outlined.DateRange,
                        contentDescription = "Ganti tanggal"
                    )

                    Spacer(
                        Modifier.width(8.dp)
                    )

                    Text(
                        text = hari.format(formatHari)
                    )
                }

                if (vm.pesanSinkron.isNotBlank()) {
                    Kecil(vm.pesanSinkron, Red)
                }

                // Pesan kesalahan
                if (vm.pesan.isNotBlank()) {

                    Kecil(
                        vm.pesan,
                        Red
                    )
                }

                // Loading saat mengambil data
                if (vm.sibuk) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = if (r.jam == null) {

                            "Mencari jam tersedia…"

                        } else {

                            "Menyimpan reservasi…"
                        }
                    )

                } else {

                    if (jam.isEmpty()) {

                        if (r.jam != null) {

                            Panel(Beige) {

                                Text(
                                    text = "Jadwal belum tersedia",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Ink
                                )

                                Kecil(
                                    "Tidak ada slot untuk " +
                                            "${l.durasi_menit} menit. " +
                                            "Silakan pilih tanggal lain."
                                )
                            }
                        }

                    } else {

                        Text(
                            text = "Pilih jam mulai (WIB)",
                            style = MaterialTheme.typography.titleSmall,
                            color = Ink
                        )

                        Kecil(
                            "${jam.size} pilihan jam tersedia"
                        )

                        // Pilihan jam berbentuk tombol
                        FlowRow(

                            modifier = Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(4.dp)

                        ) {

                            jam.forEach { j ->

                                FilterChip(

                                    selected =
                                        j.id_jadwal == id,

                                    onClick = {

                                        id = j.id_jadwal
                                    },

                                    label = {

                                        Text(
                                            text = j.jam_mulai.take(5)
                                        )
                                    },

                                    colors =
                                        FilterChipDefaults.filterChipColors(

                                            selectedContainerColor = Ink,

                                            selectedLabelColor = Color.White,

                                            containerColor = Color.White,

                                            labelColor = Ink
                                        )
                                )
                            }
                        }

                        // Ringkasan pesanan
                        pilihan?.let {

                            val mulai = LocalTime.parse(
                                it.jam_mulai
                            )

                            val akhir = mulai.plusMinutes(
                                l.durasi_menit.toLong()
                            )

                            HorizontalDivider(
                                color = Line
                            )

                            Panel(Beige) {

                                Text(
                                    text = "Ringkasan reservasi",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Ink
                                )

                                Kecil(
                                    "Layanan"
                                )

                                Text(
                                    text = l.nama
                                )

                                Kecil(
                                    "Waktu perawatan"
                                )

                                Text(
                                    text = "${
                                        mulai.toString().take(5)
                                    } – ${
                                        akhir.toString().take(5)
                                    } WIB"
                                )

                                Kecil(
                                    "Total pembayaran"
                                )

                                Text(
                                    text = rupiah(
                                        l.harga.toInt()
                                    ),
                                    color = Honey,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Kecil(
                                    "Pembayaran dilakukan di salon."
                                )
                            }
                        }
                    }

                    TextButton(

                        onClick = {

                            vm.cariJam(hari)
                        }

                    ) {

                        Text("Muat ulang jam")
                    }
                }
            }
        },

        confirmButton = {

            Button(

                enabled = pilihan != null &&
                        !vm.sibuk && !vm.koneksiBermasalah,

                shape = sudut,

                colors = ButtonDefaults.buttonColors(
                    containerColor = Ink
                ),

                onClick = {

                    pilihan?.let {

                        vm.konfirmasi(
                            it.id_jadwal
                        )
                    }
                }

            ) {

                Text("Konfirmasi Pesanan")
            }
        },

        dismissButton = {

            TextButton(

                enabled = !vm.sibuk,

                onClick = vm::tutupReservasi

            ) {

                Text("Batal")
            }
        }
    )
}

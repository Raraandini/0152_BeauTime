package com.example.beautime.view.pelanggan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.beautime.view.booking.DialogReservasi
import com.example.beautime.view.booking.KalenderSalon
import com.example.beautime.view.component.*
import com.example.beautime.ui.theme.*
import com.example.beautime.viewmodel.PelangganViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun HomePelangganScreen(
    vm: PelangganViewModel,
    jadwal: Boolean,
    antrean: () -> Unit
) {

    var cari by remember {

        mutableStateOf("")
    }

    var kalender by remember {

        mutableStateOf(false)
    }

    var edit by remember {

        mutableStateOf<Int?>(null)
    }

    var hapus by remember {

        mutableStateOf<Int?>(null)
    }

    val bagian = if (jadwal) {

        "jadwal"

    } else {

        "layanan"
    }

    val daftar = vm.layanan.filter {

        it.nama.contains(
            cari.trim(),
            ignoreCase = true
        )
    }

    val jam = vm.slot

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        contentPadding = PaddingValues(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(14.dp)

    ) {

        // Kartu antrean aktif pelanggan
        if (!vm.admin) {

            vm.aktif?.let { r ->

                item {

                    Panel(Ink) {

                        Kecil(
                            "Antrean aktif",
                            Sand
                        )

                        Text(
                            text = r.nomor_antrean,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            text = r.nama_layanan +
                                    " • " +
                                    r.jadwal
                        )

                        Status(
                            r.status_booking
                        )

                        OutlinedButton(

                            onClick = antrean,

                            shape = sudut

                        ) {

                            Text(
                                text = "Lihat antrean",
                                color = Sand
                            )
                        }
                    }
                }
            }
        }

        // Judul dan pencarian
        item {

            Judul(

                if (jadwal) {

                    "Jadwal operasional"

                } else {

                    "Katalog Perawatan"
                },

                if (jadwal) {

                    "${jam.size} jadwal"

                } else {

                    "${daftar.size} layanan"
                }
            )

            Spacer(
                Modifier.height(12.dp)
            )

            if (jadwal) {

                Row(

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)

                ) {

                    OutlinedButton(

                        onClick = {

                            kalender = true
                        },

                        enabled = !vm.sibuk,

                        shape = sudut

                    ) {

                        Text(
                            vm.filterAdmin?.toString()
                                ?: "Cari tanggal"
                        )
                    }

                    if (vm.filterAdmin != null) {

                        TextButton(

                            onClick = {

                                vm.cariAdmin(null)
                            },

                            enabled = !vm.sibuk

                        ) {

                            Text("Semua tanggal")
                        }
                    }
                }

            } else {

                OutlinedTextField(

                    value = cari,

                    onValueChange = {

                        cari = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    singleLine = true,

                    label = {

                        Text("Cari layanan")
                    },

                    shape = sudut
                )
            }

            // Tombol tambah khusus admin
            if (vm.admin) {

                Spacer(
                    Modifier.height(12.dp)
                )

                Button(

                    onClick = {

                        edit = 0
                    },

                    enabled = !vm.sibuk,

                    shape = sudut

                ) {

                    Text("Tambah $bagian")
                }
            }
        }

        // Daftar jadwal admin
        if (jadwal) {

            if (!vm.sibuk && jam.isEmpty()) {

                item {

                    Kecil(
                        "Tidak ada jadwal yang cocok."
                    )
                }
            }

            items(
                items = jam,
                key = { it.id_jadwal }
            ) { j ->

                Panel {

                    Text(
                        text = j.label,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Kecil(

                        if (j.terbuka) {

                            "Tersedia"

                        } else {

                            "Tidak tersedia"
                        }
                    )

                    AksiAdmin(

                        id = j.id_jadwal,

                        ubah = {

                            edit = it
                        },

                        hapus = {

                            hapus = it
                        }
                    )
                }
            }

        } else {

            // Daftar katalog layanan
            if (
                !vm.sibuk &&
                daftar.isEmpty()
            ) {

                item {

                    Kecil(
                        "Belum ada layanan yang cocok."
                    )
                }
            }

            items(
                items = daftar,
                key = { it.id_layanan }
            ) { l ->

                Panel(
                    padding = 0
                ) {

                    FotoLayanan(l)

                    Column(

                        modifier = Modifier.padding(14.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)

                    ) {

                        Judul(

                            l.nama,

                            rupiah(
                                l.harga.toInt()
                            )
                        )

                        Kecil(
                            "${l.durasi_menit} menit"
                        )

                        Text(
                            text = l.deskripsi,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        HorizontalDivider(
                            color = Line
                        )

                        if (vm.admin) {

                            AksiAdmin(

                                id = l.id_layanan,

                                ubah = {

                                    edit = it
                                },

                                hapus = {

                                    hapus = it
                                }
                            )

                        } else {

                            // Membuka kalender reservasi
                            Button(

                                onClick = {

                                    vm.bukaReservasi(l)
                                },

                                modifier = Modifier.fillMaxWidth(),

                                enabled = !vm.sibuk,

                                shape = sudut,

                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Ink
                                )

                            ) {

                                Text("Pilih Jadwal")
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog reservasi khusus pelanggan
    if (!vm.admin) {

        DialogReservasi(vm)
    }

    // Kalender pencarian jadwal admin
    if (kalender && vm.admin) {

        KalenderSalon(

            awal = vm.filterAdmin,

            riwayat = true,

            tutup = {

                kalender = false
            },

            pilih = {

                kalender = false

                vm.cariAdmin(it)
            }
        )
    }

    // Form CRUD admin
    if (vm.admin) {

        edit?.let { id ->

            FormAdmin(
                vm = vm,
                jadwal = jadwal,
                id = id,
                tutup = {

                    edit = null
                }
            )
        }

        hapus?.let { id ->

            Konfirmasi(

                "Hapus $bagian?",

                "Data ini akan dihapus dari salon.",

                "Hapus",

                {

                    hapus = null
                }

            ) {

                vm.tulis(
                    bagian,
                    "hapus",
                    mapOf(
                        "id_$bagian" to id
                    )
                )

                hapus = null
            }
        }
    }
}

// Tombol ubah dan hapus admin
@Composable
private fun AksiAdmin(
    id: Int,
    ubah: (Int) -> Unit,
    hapus: (Int) -> Unit
) {

    Row {

        TextButton(

            onClick = {

                ubah(id)
            }

        ) {

            Text("Ubah")
        }

        TextButton(

            onClick = {

                hapus(id)
            }

        ) {

            Text(
                text = "Hapus",
                color = Red
            )
        }
    }
}

// Form tambah dan edit layanan atau jadwal
@Composable
private fun FormAdmin(
    vm: PelangganViewModel,
    jadwal: Boolean,
    id: Int,
    tutup: () -> Unit
) {

    val j = vm.slot.find {

        it.id_jadwal == id
    }

    val l = vm.layanan.find {

        it.id_layanan == id
    }

    val kolom = if (jadwal) {

        listOf(
            "Tanggal",
            "Jam mulai HH:mm",
            "Jam selesai HH:mm"
        )

    } else {

        listOf(
            "Nama layanan",
            "Deskripsi",
            "Harga",
            "Durasi menit"
        )
    }

    val nilai = remember {

        if (jadwal) {

            mutableStateListOf(

                j?.tanggal
                    ?: vm.filterAdmin?.toString().orEmpty(),

                j?.jam_mulai.orEmpty(),

                j?.jam_selesai.orEmpty()
            )

        } else {

            mutableStateListOf(

                l?.nama.orEmpty(),

                l?.deskripsi.orEmpty(),

                l?.harga?.toString().orEmpty(),

                l?.durasi_menit?.toString().orEmpty()
            )
        }
    }

    var kalender by remember {

        mutableStateOf(false)
    }

    var buka by remember {

        mutableStateOf(
            j?.status_tersedia != 0
        )
    }

    var galat by remember {

        mutableStateOf("")
    }

    var sudahKirim by remember { mutableStateOf(false) }

    val modul = if (jadwal) {

        "jadwal"

    } else {

        "layanan"
    }

    fun simpan() {
        if (vm.sibuk) return
        galat = ""
        sudahKirim = false

        val data = mutableMapOf<String, Any>()

        if (id > 0) {

            data["id_$modul"] = id
        }

        if (nilai.any { it.isBlank() }) {

            galat = "Lengkapi semua kolom."

            return
        }

        if (jadwal) {

            val hari = runCatching {

                LocalDate.parse(
                    nilai[0].trim()
                )

            }.getOrNull()

            val a = runCatching {

                LocalTime.parse(
                    nilai[1].trim()
                )

            }.getOrNull()

            val b = runCatching {

                LocalTime.parse(
                    nilai[2].trim()
                )

            }.getOrNull()

            if (
                hari == null ||
                a == null ||
                b == null ||
                b <= a
            ) {

                galat = "Periksa tanggal dan jam. " +
                        "Jam selesai harus setelah jam mulai."

                return
            }

            val format = DateTimeFormatter.ofPattern(
                "HH:mm:ss"
            )

            data["tanggal"] = hari.toString()

            data["jam_mulai"] = a.format(format)

            data["jam_selesai"] = b.format(format)

            data["status_tersedia"] = if (buka) {
                1
            } else {
                0
            }

        } else {

            val harga = nilai[2]
                .trim()
                .toDoubleOrNull()

            val menit = nilai[3]
                .trim()
                .toIntOrNull()

            if (
                harga == null ||
                !harga.isFinite() ||
                harga <= 0 ||
                menit == null ||
                menit <= 0
            ) {

                galat = "Harga dan durasi harus positif."

                return
            }

            data["nama_layanan"] = nilai[0].trim()

            data["deskripsi"] = nilai[1].trim()

            data["harga"] = harga

            data["durasi_menit"] = menit
        }

        sudahKirim = true
        vm.tulis(
            bagian = modul,
            aksi = if (id == 0) "tambah" else "ubah",
            data = data,
            berhasil = { tutup() }
        )
    }

    // Kalender untuk admin saat menambah jadwal
    if (kalender) {

        KalenderSalon(

            awal = runCatching {

                LocalDate.parse(nilai[0])

            }.getOrNull(),

            tutup = {

                kalender = false
            },

            pilih = {

                nilai[0] = it.toString()

                kalender = false
            }
        )

        return
    }

    AlertDialog(

        onDismissRequest = { if (!vm.sibuk) tutup() },

        containerColor = Cream,

        title = {

            Text(

                if (id == 0) {

                    "Tambah $modul"

                } else {

                    "Ubah $modul"
                }
            )
        },

        text = {

            Column(

                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                ),

                verticalArrangement =
                    Arrangement.spacedBy(10.dp)

            ) {

                kolom.forEachIndexed { i, k ->

                    if (
                        jadwal &&
                        i == 0
                    ) {

                        OutlinedButton(

                            onClick = {

                                kalender = true
                            },

                            modifier = Modifier.fillMaxWidth(),
                            enabled = !vm.sibuk,
                            shape = sudut

                        ) {

                            Text(
                                nilai[0].ifBlank {

                                    "Pilih tanggal"
                                }
                            )
                        }

                    } else {

                        OutlinedTextField(

                            value = nilai[i],

                            onValueChange = {

                                nilai[i] = it
                            },

                            label = {

                                Text(k)
                            },

                            modifier = Modifier.fillMaxWidth(),

                            shape = sudut,

                            enabled = !vm.sibuk,
                            singleLine = jadwal || i != 1
                        )
                    }
                }

                if (jadwal) {

                    Row {

                        Checkbox(

                            checked = buka,
                            enabled = !vm.sibuk,

                            onCheckedChange = {

                                buka = it
                            }
                        )

                        Text(
                            text = "Buka slot",
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }

                if (vm.sibuk && sudahKirim) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Kecil("Sedang menyimpan data...")
                } else if (galat.isNotBlank()) {
                    Kecil(galat, Red)
                } else if (sudahKirim && vm.pesan.isNotBlank()) {
                    Kecil(vm.pesan, Red)
                }
            }
        },

        confirmButton = {

            Button(

                onClick = {

                    simpan()
                },

                enabled = !vm.sibuk,

                shape = sudut

            ) {

                Text("Simpan")
            }
        },

        dismissButton = {

            TextButton(

                onClick = tutup,
                enabled = !vm.sibuk

            ) {

                Text("Batal")
            }
        }
    )
}

package com.example.beautime.view.profil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.beautime.view.component.*
import com.example.beautime.ui.theme.*
import com.example.beautime.viewmodel.PelangganViewModel

@Composable
fun ProfilScreen(
    vm: PelangganViewModel
) {

    val pengguna = vm.akun ?: return

    var nama by remember(pengguna.nama) {
        mutableStateOf(pengguna.nama)
    }

    var hp by remember(pengguna.no_hp) {
        mutableStateOf(pengguna.no_hp)
    }

    var konfirmasi by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        // Informasi akun
        Panel {

            Judul(pengguna.nama)

            Status(
                if (vm.admin) {
                    "Admin"
                } else {
                    "Pelanggan"
                }
            )

            Text(pengguna.email)

            Text(pengguna.no_hp)
        }

        if (!vm.admin) {

            Panel(Beige) {

                Kecil("Total Reservasi")

                Text(
                    text = vm.antrean.size.toString(),
                    style = MaterialTheme.typography.titleLarge
                )
            }

            val namaBersih = nama.trim()
            val hpBersih = hp.trim()

            val pesanNama = when {
                namaBersih.isEmpty() ->
                    "Nama lengkap wajib diisi."

                namaBersih.codePointCount(0, namaBersih.length) > 100 ->
                    "Nama lengkap maksimal 100 karakter."

                !Regex("""\p{L}+(?: +\p{L}+)*""").matches(namaBersih) ->
                    "Nama lengkap hanya boleh berisi huruf dan spasi."

                else -> null
            }

            val pesanHp = when {
                hpBersih.isEmpty() ->
                    "Nomor HP wajib diisi."

                !vm.nomorHpValid(hpBersih) ->
                    "Gunakan 10–15 digit. Tanda + boleh di awal."

                else -> null
            }

            val bisaSimpan = !vm.sibuk && pesanNama == null && pesanHp == null

            // Form edit profil
            Panel {

                Judul("Ubah Data Profil")

                OutlinedTextField(
                    value = nama,

                    onValueChange = {
                        nama = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text("Nama lengkap")
                    },

                    isError = pesanNama != null,
                    supportingText = if (pesanNama != null) {
                        { Text(text = pesanNama, color = Red) }
                    } else null,

                    singleLine = true
                )

                OutlinedTextField(
                    value = hp,

                    onValueChange = {
                        hp = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text("Nomor HP")
                    },

                    isError = pesanHp != null,
                    supportingText = if (pesanHp != null) {
                        { Text(text = pesanHp, color = Red) }
                    } else null,

                    singleLine = true
                )

                Button(

                    enabled = bisaSimpan,

                    onClick = {

                        vm.tulis(
                            "user",
                            "ubah",

                            mapOf(
                                "nama" to namaBersih,
                                "email" to pengguna.email,
                                "no_hp" to hpBersih
                            )
                        )
                    },

                    modifier = Modifier.fillMaxWidth(),

                    shape = sudut
                ) {


                    Text("Simpan Profil")
                }
            }

            Panel(Beige) {

                Judul("Panduan Booking Salon")

                Kecil(
                    "Pilih layanan dan jadwal di Beranda. " +
                            "Konfirmasi pesanan, lalu buka Antrean " +
                            "untuk menyimpan e-tiket. " +
                            "Pembayaran dilakukan di salon."
                )
            }
        }

        OutlinedButton(
            onClick = {
                konfirmasi = true
            },

            enabled = !vm.sibuk,

            modifier = Modifier.fillMaxWidth(),

            shape = sudut
        ) {

            Text(
                "Keluar dari Akun",
                color = Red
            )
        }
    }

    if (konfirmasi) {

        Konfirmasi(
            "Keluar dari akun?",

            "Sesi di perangkat akan dihapus.",

            "Keluar",

            { konfirmasi = false }
        ) {

            konfirmasi = false

            vm.keluar()
        }
    }
}

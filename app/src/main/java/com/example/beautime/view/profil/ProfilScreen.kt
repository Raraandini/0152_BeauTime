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

            val hpValid = vm.nomorHpValid(hp)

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

                    isError = hp.isNotEmpty() && !hpValid,
                    singleLine = true
                )

                if (hp.isNotEmpty() && !hpValid) {
                    Text(
                        text = "Nomor HP harus terdiri dari 10–15 digit dan boleh diawali +.",
                        color = Red
                    )
                }

                Button(

                    enabled =
                        !vm.sibuk &&
                                nama.trim().length in 1..100 &&
                                hpValid,

                    onClick = {

                        vm.tulis(
                            "user",
                            "ubah",

                            mapOf(
                                "nama" to nama.trim(),
                                "email" to pengguna.email,
                                "no_hp" to hp.trim()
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

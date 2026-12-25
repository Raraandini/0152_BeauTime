package com.example.beautime.view.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import com.example.beautime.ui.theme.*
import com.example.beautime.view.component.*
import com.example.beautime.viewmodel.PelangganViewModel

@Composable
fun AuthScreen(
    vm: PelangganViewModel,
    daftar: Boolean,
    ganti: () -> Unit
) {

    var nama by rememberSaveable {
        mutableStateOf("")
    }

    var hp by rememberSaveable {
        mutableStateOf("")
    }

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var sandi by remember {
        mutableStateOf("")
    }

    var ulang by remember {
        mutableStateOf("")
    }

    var lihat by remember {
        mutableStateOf(false)
    }

    val mode = if (lihat) {
        VisualTransformation.None
    } else {
        PasswordVisualTransformation()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Icon(
            imageVector = Icons.Outlined.Spa,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = Honey
        )

        Text(
            text = "BeauTime Salon",
            style = MaterialTheme.typography.titleLarge
        )

        Kecil(
            if (daftar) {
                "Buat akun pelanggan untuk memesan perawatan."
            } else {
                "Masuk untuk melihat jadwal dan antreanmu."
            }
        )

        Panel {

            Judul(
                if (daftar) {
                    "Daftar akun"
                } else {
                    "Selamat datang"
                }
            )

            if (daftar) {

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
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone
                    )
                )
            }

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text("Email")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                )
            )

            OutlinedTextField(
                value = sandi,
                onValueChange = {
                    sandi = it
                },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text("Kata sandi")
                },
                singleLine = true,
                visualTransformation = mode,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                trailingIcon = {

                    TextButton(
                        onClick = {
                            lihat = !lihat
                        }
                    ) {

                        Text(
                            if (lihat) "Tutup" else "Lihat"
                        )
                    }
                }
            )

            if (daftar) {

                OutlinedTextField(
                    value = ulang,
                    onValueChange = {
                        ulang = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Konfirmasi kata sandi")
                    },
                    singleLine = true,
                    visualTransformation = mode,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    )
                )
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Button(
                onClick = {

                    vm.autentikasi(
                        daftar,
                        nama,
                        hp,
                        email,
                        sandi,
                        ulang
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !vm.sibuk,
                shape = sudut
            ) {

                Text(
                    if (daftar) "Daftar" else "Masuk"
                )
            }
        }

        TextButton(
            onClick = ganti,
            enabled = !vm.sibuk
        ) {

            Text(
                if (daftar) {
                    "Sudah punya akun? Masuk"
                } else {
                    "Belum punya akun? Daftar"
                }
            )
        }

        // Hanya tampil pada build debug
        if (com.example.beautime.BuildConfig.DEBUG) {

            TextButton(
                onClick = vm::cek,
                enabled = !vm.sibuk
            ) {

                Text("Cek koneksi API")
            }
        }
    }
}
package com.example.beautime.view.auth

import android.util.Patterns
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import com.example.beautime.ui.theme.*
import com.example.beautime.view.component.*
import com.example.beautime.viewmodel.PelangganViewModel

private data class KesalahanAuth(
    val nama: String?,
    val hp: String?,
    val email: String?,
    val sandi: String?,
    val ulang: String?
) {
    val valid: Boolean
        get() = nama == null && hp == null && email == null &&
                sandi == null && ulang == null
}

// Kolom khusus registrasi tidak ikut menentukan validitas form login.
private fun validasiAuth(
    daftar: Boolean,
    nama: String,
    hp: String,
    email: String,
    sandi: String,
    ulang: String,
    nomorHpValid: (String) -> Boolean
): KesalahanAuth {
    val mail = email.trim().lowercase()

    return KesalahanAuth(
        nama = when {
            !daftar -> null
            nama.isBlank() -> "Nama lengkap wajib diisi."
            nama.trim().length > 100 ->
                "Nama lengkap maksimal 100 karakter."
            !Regex("""\p{L}+(?: +\p{L}+)*""").matches(nama.trim()) ->
                "Nama lengkap hanya boleh berisi huruf dan spasi."
            else -> null
        },
        hp = when {
            !daftar -> null
            hp.isBlank() -> "Nomor HP wajib diisi."
            !nomorHpValid(hp) -> "Gunakan 10–15 digit. Tanda + boleh di awal."
            else -> null
        },
        email = when {
            mail.isEmpty() -> "Email wajib diisi."
            mail.length > 100 -> "Email maksimal 100 karakter."
            !Patterns.EMAIL_ADDRESS.matcher(mail).matches() ->
                "Format email tidak valid."
            else -> null
        },
        sandi = when {
            sandi.isBlank() -> "Kata sandi wajib diisi."
            '\u0000' in sandi -> "Kata sandi mengandung karakter tidak valid."
            daftar && sandi.codePointCount(0, sandi.length) < 6 ->
                "Kata sandi minimal 6 karakter."
            sandi.toByteArray().size > 72 -> "Kata sandi maksimal 72 byte."
            else -> null
        },
        ulang = when {
            !daftar -> null
            ulang.isBlank() -> "Konfirmasi kata sandi wajib diisi."
            sandi != ulang -> "Konfirmasi kata sandi berbeda."
            else -> null
        }
    )
}

@Composable
private fun KolomAuth(
    label: String,
    nilai: String,
    pesan: String?,
    aktif: Boolean,
    ubah: (String) -> Unit,
    jenis: KeyboardType = KeyboardType.Text,
    mode: VisualTransformation = VisualTransformation.None,
    ikon: @Composable (() -> Unit)? = null
) {
    var fokus by remember { mutableStateOf(false) }
    var disentuh by remember { mutableStateOf(false) }

    // Jangan tampilkan peringatan pada kolom kosong saat layar baru dibuka.
    val peringatan = if (disentuh || nilai.isNotEmpty()) pesan else null

    OutlinedTextField(
        value = nilai,
        onValueChange = {
            disentuh = true
            ubah(it)
        },
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged {
                if (fokus && !it.isFocused) disentuh = true
                fokus = it.isFocused
            },
        enabled = aktif,
        label = { Text(label) },
        isError = peringatan != null,
        supportingText = if (peringatan != null) {
            { Text(text = peringatan, color = Red) }
        } else null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = jenis),
        visualTransformation = mode,
        trailingIcon = ikon
    )
}

@Composable
fun AuthScreen(
    vm: PelangganViewModel,
    daftar: Boolean,
    ganti: () -> Unit
) {
    var nama by rememberSaveable(daftar) { mutableStateOf("") }
    var hp by rememberSaveable(daftar) { mutableStateOf("") }
    var email by rememberSaveable(daftar) { mutableStateOf("") }

    // Hindari menyimpan kata sandi ke saved instance state.
    var sandi by remember(daftar) { mutableStateOf("") }
    var ulang by remember(daftar) { mutableStateOf("") }
    var lihat by remember(daftar) { mutableStateOf(false) }

    val mode = if (lihat) {
        VisualTransformation.None
    } else {
        PasswordVisualTransformation()
    }

    val salah = validasiAuth(
        daftar, nama, hp, email, sandi, ulang, vm::nomorHpValid
    )
    val siap = !vm.sibuk
    // HostNavigasi menampilkan vm.pesan untuk respons API dan gangguan koneksi.
    val emailTerdaftar = daftar && vm.pesan.trim().removeSuffix(".")
        .equals("Email sudah terdaftar", ignoreCase = true)
    val bisaKirim = siap && salah.valid && !emailTerdaftar

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))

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
            if (daftar) "Buat akun pelanggan untuk memesan perawatan."
            else "Masuk untuk melihat jadwal dan antreanmu."
        )

        Panel {
            Judul(if (daftar) "Daftar akun" else "Selamat datang")
            Kecil("Semua kolom wajib diisi.")

            if (daftar) {
                KolomAuth(
                    label = "Nama lengkap",
                    nilai = nama,
                    pesan = salah.nama,
                    aktif = siap,
                    ubah = { nama = it }
                )

                KolomAuth(
                    label = "Nomor HP",
                    nilai = hp,
                    pesan = salah.hp,
                    aktif = siap,
                    ubah = { hp = it },
                    jenis = KeyboardType.Phone
                )
            }

            KolomAuth(
                label = "Email",
                nilai = email,
                pesan = salah.email ?: if (emailTerdaftar) {
                    "Email sudah terdaftar. Gunakan email lain atau masuk."
                } else null,
                aktif = siap,
                ubah = {
                    if (emailTerdaftar) vm.pesan = ""
                    email = it
                },
                jenis = KeyboardType.Email
            )

            KolomAuth(
                label = "Kata sandi",
                nilai = sandi,
                pesan = salah.sandi,
                aktif = siap,
                ubah = { sandi = it },
                jenis = KeyboardType.Password,
                mode = mode,
                ikon = {
                    TextButton(
                        enabled = siap,
                        onClick = { lihat = !lihat }
                    ) {
                        Text(if (lihat) "Tutup" else "Lihat")
                    }
                }
            )

            if (daftar) {
                KolomAuth(
                    label = "Konfirmasi kata sandi",
                    nilai = ulang,
                    pesan = salah.ulang,
                    aktif = siap,
                    ubah = { ulang = it },
                    jenis = KeyboardType.Password,
                    mode = mode
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    vm.autentikasi(daftar, nama, hp, email, sandi, ulang)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = bisaKirim,
                shape = sudut
            ) {
                Text(
                    when {
                        vm.sibuk -> "Memproses…"
                        daftar -> "Daftar"
                        else -> "Masuk"
                    }
                )
            }
        }

        TextButton(
            onClick = ganti,
            enabled = siap
        ) {
            Text(
                if (daftar) "Sudah punya akun? Masuk"
                else "Belum punya akun? Daftar"
            )
        }

        if (com.example.beautime.BuildConfig.DEBUG) {
            TextButton(
                onClick = vm::cek,
                enabled = siap
            ) {
                Text("Cek koneksi API")
            }
        }
    }
}

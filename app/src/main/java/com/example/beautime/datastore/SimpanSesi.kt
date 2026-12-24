package com.example.beautime.datastore

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.beautime.modeldata.Sesi
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.sesiStore by preferencesDataStore(
    name = "beautime_sesi"
)

interface Penyimpanan {

    suspend fun baca(): Sesi?

    suspend fun simpan(sesi: Sesi)

    suspend fun hapus()
}

class SimpanSesi(
    context: Context
) : Penyimpanan {

    private val store =
        context.applicationContext.sesiStore

    private val pref =
        stringPreferencesKey("sesi")

    private val alias = "beautime_sesi_v1"

    // Mengambil atau membuat kunci penyimpanan
    private fun kunci(): SecretKey {

        val ks = KeyStore
            .getInstance("AndroidKeyStore")
            .apply {
                load(null)
            }

        (ks.getKey(alias, null) as? SecretKey)?.let {
            return it
        }

        val generator = KeyGenerator.getInstance(
            "AES",
            "AndroidKeyStore"
        )

        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or
                        KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(
                    KeyProperties.BLOCK_MODE_GCM
                )
                .setEncryptionPaddings(
                    KeyProperties.ENCRYPTION_PADDING_NONE
                )
                .build()
        )

        return generator.generateKey()
    }

    // Menyimpan sesi login
    override suspend fun simpan(sesi: Sesi) {

        val teks = withContext(Dispatchers.IO) {

            val cipher = Cipher.getInstance(
                "AES/GCM/NoPadding"
            )

            cipher.init(
                Cipher.ENCRYPT_MODE,
                kunci()
            )

            val isi = cipher.doFinal(
                Gson().toJson(sesi).toByteArray()
            )

            Base64.encodeToString(
                cipher.iv + isi,
                Base64.NO_WRAP
            )
        }

        store.edit {
            it[pref] = teks
        }
    }

    // Membaca sesi login
    override suspend fun baca(): Sesi? {

        val teks = store.data.first()[pref]
            ?: return null

        return withContext(Dispatchers.IO) {

            val data = Base64.decode(
                teks,
                Base64.NO_WRAP
            )

            val cipher = Cipher.getInstance(
                "AES/GCM/NoPadding"
            )

            cipher.init(
                Cipher.DECRYPT_MODE,
                kunci(),
                GCMParameterSpec(
                    128,
                    data,
                    0,
                    12
                )
            )

            val hasil = cipher.doFinal(
                data,
                12,
                data.size - 12
            )

            Gson().fromJson(
                String(hasil, Charsets.UTF_8),
                Sesi::class.java
            )
        }
    }

    // Menghapus sesi ketika logout
    override suspend fun hapus() {

        store.edit {
            it.remove(pref)
        }
    }
}
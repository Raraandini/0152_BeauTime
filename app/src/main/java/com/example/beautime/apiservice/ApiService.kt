package com.example.beautime.apiservice

import com.example.beautime.modeldata.Balasan
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

typealias Hasil = Response<Balasan>

typealias Isian = Map<String, @JvmSuppressWildcards Any>

interface ApiService {

    // Cek koneksi API
    @GET("health.php")
    suspend fun cekKoneksi(): Hasil

    // Registrasi
    @POST("auth/register.php")
    suspend fun daftar(
        @Body data: Isian
    ): Hasil

    // Login
    @POST("auth/login.php")
    suspend fun login(
        @Body data: Isian
    ): Hasil

    // Refresh token
    @POST("auth/refresh.php")
    suspend fun refresh(
        @Body data: Isian
    ): Hasil

    // Logout
    @POST("auth/logout.php")
    suspend fun logout(
        @Body data: Isian
    ): Hasil

    // Profil pengguna
    @GET("auth/me.php")
    suspend fun profil(
        @Header("Authorization") token: String
    ): Hasil

    // Membaca data
    @GET("{bagian}/read.php")
    suspend fun baca(
        @Header("Authorization") token: String,
        @Path("bagian") bagian: String
    ): Hasil

    // Mencari jadwal berdasarkan tanggal
    @GET("jadwal/search.php")
    suspend fun cariJadwal(
        @Header("Authorization") token: String,
        @Query("tanggal") tanggal: String,
        @Query("tersedia_saja") tersedia: Int
    ): Hasil

    // Menambahkan data
    @POST("{bagian}/create.php")
    suspend fun tambah(
        @Header("Authorization") token: String,
        @Path("bagian") bagian: String,
        @Body data: Isian
    ): Hasil

    // Mengubah data
    @PUT("{bagian}/update.php")
    suspend fun ubah(
        @Header("Authorization") token: String,
        @Path("bagian") bagian: String,
        @Body data: Isian
    ): Hasil

    // Menghapus data
    @HTTP(
        method = "DELETE",
        path = "{bagian}/delete.php",
        hasBody = true
    )
    suspend fun hapus(
        @Header("Authorization") token: String,
        @Path("bagian") bagian: String,
        @Body data: Isian
    ): Hasil
}

object ApiConfig {

    val apiService: ApiService by lazy {

        val client = OkHttpClient.Builder()
            .callTimeout(10, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .build()

        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8000/api/")
            .client(client)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(ApiService::class.java)
    }
}
package com.example.ternakku.data.remote

import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * RetrofitClient: pembuat instance Retrofit (dipakai bersama / singleton).
 *
 * Urutan interceptor pada setiap request:
 *   Retrofit -> AuthInterceptor (tempel token) -> HttpLoggingInterceptor (log) -> server
 *
 * Alamat server diambil dari [ApiConfig.BASE_URL].
 */
object RetrofitClient {

    /**
     * Instance tunggal AuthInterceptor. Dipakai juga oleh AuthRepository
     * untuk mengisi/menghapus token saat login dan logout.
     */
    val authInterceptor = AuthInterceptor()

    // Log isi request & response ke Logcat (berguna saat demo ke dosen)
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(ApiConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(ApiConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(ApiConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    private val gson = GsonBuilder().create()

    /** Instance ApiService yang siap dipakai seluruh repository */
    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }
}

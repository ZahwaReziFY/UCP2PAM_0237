package com.example.ternakku.repositori

import android.app.Application
import android.content.Context
import com.example.ternakku.apiservice.ServiceApiTernak
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val preferensiSesi: PreferensiSesi
    val repositoryAuth: RepositoryAuth
    val repositoryDataHewan: RepositoryDataHewan
}

class DefaultContainerApp(context: Context) : ContainerApp {

    // Emulator  : 10.0.2.2 = localhost laptop
    // HP fisik  : ganti dengan IP laptop, contoh "http://192.168.1.10:3000/api/v1/"
    private val baseUrl = "http://172.16.8.34:3000/api/v1/"

    override val preferensiSesi: PreferensiSesi = PreferensiSesi(context)

    // Tambahkan header "Authorization: Bearer <token>" ke semua request kecuali /auth
    private val interceptorToken = Interceptor { chain ->
        val requestAsli = chain.request()
        if (requestAsli.url.encodedPath.contains("/auth/")) {
            return@Interceptor chain.proceed(requestAsli)
        }
        val token = preferensiSesi.tokenSaatIni
            ?: runBlocking { preferensiSesi.muatSesi() }

        val requestBaru = if (token.isNullOrBlank()) {
            requestAsli
        } else {
            requestAsli.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        chain.proceed(requestBaru)
    }

    // Menampilkan request & response di Logcat (untuk debugging)
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(interceptorToken)
        .addInterceptor(logging)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true      // abaikan createdAt, updatedAt, dll
        isLenient = true
        coerceInputValues = true      // null dari server -> pakai nilai default
        encodeDefaults = true         // kirim tanggal_lahir: null saat dikosongkan
    }

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .client(klien)
        .build()

    private val retrofitService: ServiceApiTernak by lazy {
        retrofit.create(ServiceApiTernak::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(retrofitService, preferensiSesi)
    }

    override val repositoryDataHewan: RepositoryDataHewan by lazy {
        JaringanRepositoryDataHewan(retrofitService)
    }
}

class AplikasiTernak : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}
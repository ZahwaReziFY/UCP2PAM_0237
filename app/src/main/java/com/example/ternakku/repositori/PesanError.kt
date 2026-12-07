package com.example.ternakku.repositori

import com.example.ternakku.modeldata.ResponseError
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

private val jsonError = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

// Token tidak ada / tidak valid / kadaluarsa (401 & 403) -> harus login ulang
class SesiBerakhirException(pesan: String) : Exception(pesan)

// Error lain dari backend (400, 404, 500, ...)
class ApiException(val kode: Int, pesan: String) : Exception(pesan)

// Ambil pesan error dari body backend, contoh: {"message":"Hewan tidak ditemukan"}
fun Response<*>.bacaPesanError(): String {
    val isi = try {
        errorBody()?.string()
    } catch (e: IOException) {
        null
    }

    val pesanServer = isi?.let {
        try {
            val error = jsonError.decodeFromString(ResponseError.serializer(), it)
            error.errors.firstOrNull()?.msg?.takeIf { msg -> msg.isNotBlank() }
                ?: error.message
        } catch (e: Exception) {
            null
        }
    }

    return pesanServer ?: when (code()) {
        400 -> "Data yang dikirim tidak valid"
        401 -> "Akses ditolak, silakan login"
        403 -> "Sesi berakhir, silakan login ulang"
        404 -> "Data tidak ditemukan"
        in 500..599 -> "Terjadi kesalahan pada server"
        else -> "Terjadi kesalahan (kode ${code()})"
    }
}

// Kalau sukses ambil body-nya, kalau gagal lempar exception berisi pesan yang jelas.
// cekSesi = false untuk login/register, karena 401 di sana artinya password salah, bukan sesi habis.
fun <T> Response<T>.ambilBodyAtauError(cekSesi: Boolean = true): T {
    if (isSuccessful) {
        return body() ?: throw ApiException(code(), "Respons server kosong")
    }
    val pesan = bacaPesanError()
    if (cekSesi && (code() == 401 || code() == 403)) {
        throw SesiBerakhirException(pesan)
    }
    throw ApiException(code(), pesan)
}

// Ubah exception menjadi kalimat yang ditampilkan di layar
fun Throwable.kePesanUser(): String = when (this) {
    is SesiBerakhirException -> message ?: "Sesi berakhir, silakan login ulang"
    is ApiException -> message ?: "Terjadi kesalahan"
    is IOException -> "Tidak dapat terhubung ke server. Pastikan backend menyala dan koneksi aktif."
    is HttpException -> "Terjadi kesalahan (kode ${code()})"
    else -> message ?: "Terjadi kesalahan tidak diketahui"
}
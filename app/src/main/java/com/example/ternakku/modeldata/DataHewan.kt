package com.example.ternakku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data hewan dari backend (tabel hewans)
@Serializable
data class DataHewan(
    val id: Int = 0,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

// Body untuk POST & PUT /hewan
@Serializable
data class RequestHewan(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String
)

// Bungkus respons backend: { success, message, data }
@Serializable
data class ResponseApi<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T? = null
)

// ---------- State untuk form di UI ----------
data class DetailHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia"
)

// Pesan error per field (null = tidak ada error)
data class ErrorHewan(
    val nama: String? = null,
    val jenis: String? = null,
    val tanggalLahir: String? = null,
    val harga: String? = null
) {
    val adaError: Boolean
        get() = listOf(nama, jenis, tanggalLahir, harga).any { it != null }
}

data class UIStateHewan(
    val detailHewan: DetailHewan = DetailHewan(),
    val errorHewan: ErrorHewan = ErrorHewan(),
    val isEntryValid: Boolean = false
)

fun DetailHewan.toRequestHewan(): RequestHewan = RequestHewan(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir.trim().ifBlank { null },
    harga = harga.toIntOrNull() ?: 0,
    status = status
)

fun DataHewan.toDetailHewan(): DetailHewan = DetailHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir ?: "",
    harga = harga.toString(),
    status = status
)

// Buat UI state sekaligus menghitung validasinya
fun DetailHewan.toUIStateHewan(): UIStateHewan {
    val error = validasi()
    return UIStateHewan(
        detailHewan = this,
        errorHewan = error,
        isEntryValid = nama.isNotBlank() && jenis.isNotBlank() &&
                harga.isNotBlank() && !error.adaError
    )
}

fun DataHewan.toUIStateHewan(): UIStateHewan = toDetailHewan().toUIStateHewan()
package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.RequestHewan

interface RepositoryDataHewan {
    suspend fun getDataHewan(): List<DataHewan>
    suspend fun getSatuHewan(id: Int): DataHewan
    suspend fun postDataHewan(request: RequestHewan): String
    suspend fun editSatuHewan(id: Int, request: RequestHewan): String
    suspend fun hapusSatuHewan(id: Int): String
}

class JaringanRepositoryDataHewan(
    private val serviceApi: ServiceApiTernak
) : RepositoryDataHewan {

    override suspend fun getDataHewan(): List<DataHewan> =
        serviceApi.getHewan().ambilBodyAtauError().data ?: emptyList()

    override suspend fun getSatuHewan(id: Int): DataHewan =
        serviceApi.getSatuHewan(id).ambilBodyAtauError().data
            ?: throw ApiException(404, "Hewan tidak ditemukan")

    // Fungsi di bawah mengembalikan pesan sukses dari backend
    override suspend fun postDataHewan(request: RequestHewan): String =
        serviceApi.postHewan(request).ambilBodyAtauError().message

    override suspend fun editSatuHewan(id: Int, request: RequestHewan): String =
        serviceApi.editSatuHewan(id, request).ambilBodyAtauError().message

    override suspend fun hapusSatuHewan(id: Int): String =
        serviceApi.hapusSatuHewan(id).ambilBodyAtauError().message
}
package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.RequestLogin
import com.example.ternakku.modeldata.RequestRegister
import com.example.ternakku.modeldata.ResponseLogin
import com.example.ternakku.modeldata.ResponseRegister
import kotlinx.coroutines.flow.Flow

interface RepositoryAuth {
    val username: Flow<String?>
    suspend fun login(request: RequestLogin): ResponseLogin
    suspend fun register(request: RequestRegister): ResponseRegister
    suspend fun cekSesi(): Boolean
    suspend fun logout()
}

class JaringanRepositoryAuth(
    private val serviceApi: ServiceApiTernak,
    private val preferensiSesi: PreferensiSesi
) : RepositoryAuth {

    override val username: Flow<String?> = preferensiSesi.username

    override suspend fun login(request: RequestLogin): ResponseLogin {
        val hasil = serviceApi.login(request).ambilBodyAtauError(cekSesi = false)
        if (hasil.token.isBlank()) {
            throw ApiException(500, "Token tidak diterima dari server")
        }
        preferensiSesi.simpanSesi(
            token = hasil.token,
            username = hasil.user?.username ?: ""
        )
        return hasil
    }

    override suspend fun register(request: RequestRegister): ResponseRegister =
        serviceApi.register(request).ambilBodyAtauError(cekSesi = false)

    override suspend fun cekSesi(): Boolean =
        !preferensiSesi.muatSesi().isNullOrBlank()

    override suspend fun logout() {
        preferensiSesi.hapusSesi()
    }
}
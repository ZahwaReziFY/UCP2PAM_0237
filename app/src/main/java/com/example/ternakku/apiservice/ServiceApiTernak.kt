package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.RequestHewan
import com.example.ternakku.modeldata.RequestLogin
import com.example.ternakku.modeldata.RequestRegister
import com.example.ternakku.modeldata.ResponseApi
import com.example.ternakku.modeldata.ResponseLogin
import com.example.ternakku.modeldata.ResponseRegister
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ServiceApiTernak {

    // ---------- Auth (tanpa token) ----------
    @POST("auth/register")
    suspend fun register(@Body request: RequestRegister): Response<ResponseRegister>

    @POST("auth/login")
    suspend fun login(@Body request: RequestLogin): Response<ResponseLogin>

    // ---------- Hewan (token ditambahkan otomatis oleh interceptor) ----------
    @GET("hewan")
    suspend fun getHewan(): Response<ResponseApi<List<DataHewan>>>

    @GET("hewan/{id}")
    suspend fun getSatuHewan(@Path("id") id: Int): Response<ResponseApi<DataHewan>>

    @POST("hewan")
    suspend fun postHewan(@Body request: RequestHewan): Response<ResponseApi<DataHewan>>

    @PUT("hewan/{id}")
    suspend fun editSatuHewan(
        @Path("id") id: Int,
        @Body request: RequestHewan
    ): Response<ResponseApi<DataHewan>>

    // Respons hapus tidak punya "data", jadi data akan bernilai null
    @DELETE("hewan/{id}")
    suspend fun hapusSatuHewan(@Path("id") id: Int): Response<ResponseApi<DataHewan>>
}
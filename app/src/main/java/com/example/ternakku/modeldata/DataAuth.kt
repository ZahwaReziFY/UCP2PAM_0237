package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

// ---------- Request ----------
@Serializable
data class RequestLogin(
    val email: String,
    val password: String
)

@Serializable
data class RequestRegister(
    val username: String,
    val email: String,
    val password: String
)

// ---------- Response ----------
@Serializable
data class DataUser(
    val id: String,
    val username: String,
    val email: String = ""
)

// { message, token, user }
@Serializable
data class ResponseLogin(
    val message: String = "",
    val token: String = "",
    val user: DataUser? = null
)

// { message, data }
@Serializable
data class ResponseRegister(
    val message: String = "",
    val data: DataUser? = null
)

// Error dari backend: { message } atau { success, errors: [{ msg, path }] }
@Serializable
data class ResponseError(
    val success: Boolean = false,
    val message: String? = null,
    val errors: List<DetailError> = emptyList()
)

@Serializable
data class DetailError(
    val msg: String = "",
    val path: String = ""
)

// ---------- State form Login ----------
data class DetailLogin(
    val email: String = "",
    val password: String = ""
)

data class ErrorLogin(
    val email: String? = null
)

data class UIStateLogin(
    val detailLogin: DetailLogin = DetailLogin(),
    val errorLogin: ErrorLogin = ErrorLogin(),
    val isEntryValid: Boolean = false
)

// ---------- State form Register ----------
data class DetailRegister(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val konfirmasiPassword: String = ""
)

data class ErrorRegister(
    val username: String? = null,
    val email: String? = null,
    val password: String? = null,
    val konfirmasiPassword: String? = null
) {
    val adaError: Boolean
        get() = listOf(username, email, password, konfirmasiPassword).any { it != null }
}

data class UIStateRegister(
    val detailRegister: DetailRegister = DetailRegister(),
    val errorRegister: ErrorRegister = ErrorRegister(),
    val isEntryValid: Boolean = false
)
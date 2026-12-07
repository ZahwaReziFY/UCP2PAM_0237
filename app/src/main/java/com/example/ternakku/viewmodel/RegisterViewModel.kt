package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DetailRegister
import com.example.ternakku.modeldata.RequestRegister
import com.example.ternakku.modeldata.UIStateRegister
import com.example.ternakku.modeldata.toUIStateRegister
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.kePesanUser
import kotlinx.coroutines.launch

sealed interface StatusRegister {
    object Idle : StatusRegister
    object Loading : StatusRegister
    data class Sukses(val pesan: String) : StatusRegister
    data class Error(val pesan: String) : StatusRegister
}

class RegisterViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiStateRegister by mutableStateOf(UIStateRegister())
        private set

    var statusRegister: StatusRegister by mutableStateOf(StatusRegister.Idle)
        private set

    fun updateUiState(detailRegister: DetailRegister) {
        uiStateRegister = detailRegister.toUIStateRegister()
        if (statusRegister is StatusRegister.Error) statusRegister = StatusRegister.Idle
    }

    fun register() {
        if (!uiStateRegister.isEntryValid || statusRegister is StatusRegister.Loading) return
        viewModelScope.launch {
            statusRegister = StatusRegister.Loading
            statusRegister = try {
                val detail = uiStateRegister.detailRegister
                val hasil = repositoryAuth.register(
                    RequestRegister(
                        username = detail.username.trim(),
                        email = detail.email.trim().lowercase(),
                        password = detail.password
                    )
                )
                StatusRegister.Sukses(hasil.message.ifBlank { "Registrasi berhasil" })
            } catch (e: Exception) {
                StatusRegister.Error(e.kePesanUser())
            }
        }
    }

    fun resetStatus() {
        statusRegister = StatusRegister.Idle
    }
}
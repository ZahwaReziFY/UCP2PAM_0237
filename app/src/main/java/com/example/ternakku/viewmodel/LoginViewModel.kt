package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DetailLogin
import com.example.ternakku.modeldata.RequestLogin
import com.example.ternakku.modeldata.UIStateLogin
import com.example.ternakku.modeldata.toUIStateLogin
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.kePesanUser
import kotlinx.coroutines.launch

sealed interface StatusLogin {
    object Idle : StatusLogin
    object Loading : StatusLogin
    object Sukses : StatusLogin
    data class Error(val pesan: String) : StatusLogin
}

class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiStateLogin by mutableStateOf(UIStateLogin())
        private set

    var statusLogin: StatusLogin by mutableStateOf(StatusLogin.Idle)
        private set

    // null = sedang dicek, true = token masih tersimpan, false = harus login
    var sudahLogin by mutableStateOf<Boolean?>(null)
        private set

    init {
        cekSesi()
    }

    private fun cekSesi() {
        viewModelScope.launch {
            sudahLogin = try {
                repositoryAuth.cekSesi()
            } catch (e: Exception) {
                false
            }
        }
    }

    fun updateUiState(detailLogin: DetailLogin) {
        uiStateLogin = detailLogin.toUIStateLogin()
        if (statusLogin is StatusLogin.Error) statusLogin = StatusLogin.Idle
    }

    fun login() {
        if (!uiStateLogin.isEntryValid || statusLogin is StatusLogin.Loading) return
        viewModelScope.launch {
            statusLogin = StatusLogin.Loading
            statusLogin = try {
                val detail = uiStateLogin.detailLogin
                repositoryAuth.login(
                    RequestLogin(
                        email = detail.email.trim().lowercase(),
                        password = detail.password
                    )
                )
                StatusLogin.Sukses
            } catch (e: Exception) {
                StatusLogin.Error(e.kePesanUser())
            }
        }
    }

    fun resetStatus() {
        statusLogin = StatusLogin.Idle
    }
}
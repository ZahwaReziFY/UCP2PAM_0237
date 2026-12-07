package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.RepositoryDataHewan
import com.example.ternakku.repositori.SesiBerakhirException
import com.example.ternakku.repositori.kePesanUser
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface StatusUiHewan {
    data class Success(val hewan: List<DataHewan> = listOf()) : StatusUiHewan
    data class Error(val pesan: String) : StatusUiHewan
    object Loading : StatusUiHewan
}

class HomeViewModel(
    private val repositoryDataHewan: RepositoryDataHewan,
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var listHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    // Fitur Search (huruf "S" pada CRUDS): cari berdasarkan nama atau jenis
    var kataKunci by mutableStateOf("")
        private set

    // Pesan singkat untuk Snackbar (misal: "Data hewan berhasil dihapus")
    var pesanSnackbar by mutableStateOf<String?>(null)
        private set

    // true jika token kadaluarsa -> layar akan kembali ke Login
    var sesiBerakhir by mutableStateOf(false)
        private set

    val username: StateFlow<String> = repositoryAuth.username
        .map { it.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    fun loadHewan() {
        viewModelScope.launch {
            listHewan = StatusUiHewan.Loading
            listHewan = try {
                StatusUiHewan.Success(repositoryDataHewan.getDataHewan())
            } catch (e: SesiBerakhirException) {
                sesiBerakhir = true
                StatusUiHewan.Error(e.kePesanUser())
            } catch (e: Exception) {
                StatusUiHewan.Error(e.kePesanUser())
            }
        }
    }

    fun updateKataKunci(kata: String) {
        kataKunci = kata
    }

    fun saringHewan(daftar: List<DataHewan>): List<DataHewan> {
        val kunci = kataKunci.trim()
        if (kunci.isEmpty()) return daftar
        return daftar.filter {
            it.nama.contains(kunci, ignoreCase = true) ||
                    it.jenis.contains(kunci, ignoreCase = true)
        }
    }

    fun hapusHewan(id: Int) {
        viewModelScope.launch {
            try {
                pesanSnackbar = repositoryDataHewan.hapusSatuHewan(id)
                loadHewan()
            } catch (e: SesiBerakhirException) {
                sesiBerakhir = true
            } catch (e: Exception) {
                pesanSnackbar = e.kePesanUser()
            }
        }
    }

    fun pesanSudahDitampilkan() {
        pesanSnackbar = null
    }

    fun logout(onSelesai: () -> Unit) {
        viewModelScope.launch {
            repositoryAuth.logout()
            onSelesai()
        }
    }
}
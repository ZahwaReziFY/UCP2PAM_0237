package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.toRequestHewan
import com.example.ternakku.modeldata.toUIStateHewan
import com.example.ternakku.repositori.RepositoryDataHewan
import com.example.ternakku.repositori.kePesanUser
import kotlinx.coroutines.launch

// Dipakai bersama oleh Entry, Edit, dan Detail (hapus)
sealed interface StatusSimpan {
    object Idle : StatusSimpan
    object Loading : StatusSimpan
    data class Sukses(val pesan: String) : StatusSimpan
    data class Error(val pesan: String) : StatusSimpan
}

class EntryViewModel(private val repositoryDataHewan: RepositoryDataHewan) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var statusSimpan: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = detailHewan.toUIStateHewan()
        if (statusSimpan is StatusSimpan.Error) statusSimpan = StatusSimpan.Idle
    }

    fun simpanHewan() {
        // Validasi ulang tepat sebelum dikirim
        val stateTerbaru = uiStateHewan.detailHewan.toUIStateHewan()
        uiStateHewan = stateTerbaru
        if (!stateTerbaru.isEntryValid || statusSimpan is StatusSimpan.Loading) return

        viewModelScope.launch {
            statusSimpan = StatusSimpan.Loading
            statusSimpan = try {
                val pesan = repositoryDataHewan.postDataHewan(
                    stateTerbaru.detailHewan.toRequestHewan()
                )
                StatusSimpan.Sukses(pesan)
            } catch (e: Exception) {
                StatusSimpan.Error(e.kePesanUser())
            }
        }
    }

    fun resetStatus() {
        statusSimpan = StatusSimpan.Idle
    }
}
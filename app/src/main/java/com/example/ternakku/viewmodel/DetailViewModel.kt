package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryDataHewan
import com.example.ternakku.repositori.kePesanUser
import com.example.ternakku.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface StatusUIDetail {
    data class Success(val satuHewan: DataHewan) : StatusUIDetail
    data class Error(val pesan: String) : StatusUIDetail
    object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataHewan: RepositoryDataHewan
) : ViewModel() {

    // id diambil dari route "detail_hewan/{idHewan}"
    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    var statusHapus: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    fun getSatuHewan() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetail.Loading
            statusUIDetail = try {
                StatusUIDetail.Success(repositoryDataHewan.getSatuHewan(idHewan))
            } catch (e: Exception) {
                StatusUIDetail.Error(e.kePesanUser())
            }
        }
    }

    fun hapusHewan() {
        if (statusHapus is StatusSimpan.Loading) return
        viewModelScope.launch {
            statusHapus = StatusSimpan.Loading
            statusHapus = try {
                StatusSimpan.Sukses(repositoryDataHewan.hapusSatuHewan(idHewan))
            } catch (e: Exception) {
                StatusSimpan.Error(e.kePesanUser())
            }
        }
    }

    fun resetStatusHapus() {
        statusHapus = StatusSimpan.Idle
    }
}
package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.toRequestHewan
import com.example.ternakku.modeldata.toUIStateHewan
import com.example.ternakku.repositori.RepositoryDataHewan
import com.example.ternakku.repositori.kePesanUser
import com.example.ternakku.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataHewan: RepositoryDataHewan
) : ViewModel() {

    // id diambil dari route "edit_hewan/{idHewan}"
    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var sedangMemuat by mutableStateOf(true)
        private set

    var pesanErrorMuat by mutableStateOf<String?>(null)
        private set

    var statusSimpan: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    init {
        muatData()
    }

    // Ambil data lama dari backend lalu isi ke form
    fun muatData() {
        viewModelScope.launch {
            sedangMemuat = true
            pesanErrorMuat = null
            try {
                uiStateHewan = repositoryDataHewan.getSatuHewan(idHewan).toUIStateHewan()
            } catch (e: Exception) {
                pesanErrorMuat = e.kePesanUser()
            } finally {
                sedangMemuat = false
            }
        }
    }

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = detailHewan.toUIStateHewan()
        if (statusSimpan is StatusSimpan.Error) statusSimpan = StatusSimpan.Idle
    }

    fun simpanPerubahan() {
        val stateTerbaru = uiStateHewan.detailHewan.toUIStateHewan()
        uiStateHewan = stateTerbaru
        if (!stateTerbaru.isEntryValid || statusSimpan is StatusSimpan.Loading) return

        viewModelScope.launch {
            statusSimpan = StatusSimpan.Loading
            statusSimpan = try {
                val pesan = repositoryDataHewan.editSatuHewan(
                    idHewan,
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
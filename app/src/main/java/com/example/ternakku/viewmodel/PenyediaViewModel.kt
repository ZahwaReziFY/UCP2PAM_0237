package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.repositori.AplikasiTernak

fun CreationExtras.aplikasiTernak(): AplikasiTernak =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernak)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            LoginViewModel(aplikasiTernak().container.repositoryAuth)
        }
        initializer {
            RegisterViewModel(aplikasiTernak().container.repositoryAuth)
        }
        initializer {
            HomeViewModel(
                aplikasiTernak().container.repositoryDataHewan,
                aplikasiTernak().container.repositoryAuth
            )
        }
        initializer {
            EntryViewModel(aplikasiTernak().container.repositoryDataHewan)
        }
        initializer {
            DetailViewModel(
                this.createSavedStateHandle(),
                aplikasiTernak().container.repositoryDataHewan
            )
        }
        initializer {
            EditViewModel(
                this.createSavedStateHandle(),
                aplikasiTernak().container.repositoryDataHewan
            )
        }
    }
}
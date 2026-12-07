package com.example.ternakku.repositori

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStoreSesi: DataStore<Preferences> by preferencesDataStore(
    name = "sesi_ternakku"
)

class PreferensiSesi(private val context: Context) {

    companion object {
        private val KUNCI_TOKEN = stringPreferencesKey("token")
        private val KUNCI_USERNAME = stringPreferencesKey("username")
    }

    // Salinan token di memori, dibaca interceptor di setiap request
    @Volatile
    var tokenSaatIni: String? = null
        private set

    val token: Flow<String?> = context.dataStoreSesi.data.map { it[KUNCI_TOKEN] }
    val username: Flow<String?> = context.dataStoreSesi.data.map { it[KUNCI_USERNAME] }

    // Baca token dari DataStore ke memori (dipanggil saat aplikasi dibuka)
    suspend fun muatSesi(): String? {
        tokenSaatIni = token.first()
        return tokenSaatIni
    }

    suspend fun simpanSesi(token: String, username: String) {
        tokenSaatIni = token
        context.dataStoreSesi.edit {
            it[KUNCI_TOKEN] = token
            it[KUNCI_USERNAME] = username
        }
    }

    suspend fun hapusSesi() {
        tokenSaatIni = null
        context.dataStoreSesi.edit { it.clear() }
    }
}
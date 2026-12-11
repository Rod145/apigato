package com.example.elgato.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "session")

class TokenManager(private val context: Context) {
    private val TOKEN = stringPreferencesKey("token")
    private val NOMBRE = stringPreferencesKey("nombre")

    val token: Flow<String?> = context.dataStore.data.map { it[TOKEN] }
    val nombre: Flow<String?> = context.dataStore.data.map { it[NOMBRE] }

    suspend fun save(token: String, nombre: String) {
        context.dataStore.edit {
            it[TOKEN] = token
            it[NOMBRE] = nombre
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}

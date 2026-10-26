package br.com.medmanutencao.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "preferencias_usuario")

class PreferencesRepository(private val context: Context) {
    private val darkKey = booleanPreferencesKey("tema_escuro")
    val temaEscuro: Flow<Boolean> = context.dataStore.data.map { it[darkKey] ?: false }

    suspend fun salvarTemaEscuro(ativo: Boolean) {
        context.dataStore.edit { it[darkKey] = ativo }
    }
}

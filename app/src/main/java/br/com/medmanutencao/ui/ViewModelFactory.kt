package br.com.medmanutencao.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import br.com.medmanutencao.data.*

class MedViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext
    private val database = AppDatabase.get(appContext)
    private val repository = MedRepository(database.equipamentoDao(), database.manutencaoDao(), ApiClient.service)
    private val preferences = PreferencesRepository(appContext)

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MedViewModel::class.java)) return MedViewModel(repository, preferences) as T
        throw IllegalArgumentException("ViewModel desconhecida")
    }
}

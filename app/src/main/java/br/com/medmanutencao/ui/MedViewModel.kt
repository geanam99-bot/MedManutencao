package br.com.medmanutencao.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.medmanutencao.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

class MedViewModel(
    private val repository: MedRepository,
    private val preferences: PreferencesRepository
) : ViewModel() {
    val equipamentos = repository.equipamentos().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val manutencoes = repository.manutencoes().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val total = repository.totalEquipamentos().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val temaEscuro = preferences.temaEscuro.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _apiState = MutableStateFlow<ApiUiState>(ApiUiState.Loading)
    val apiState: StateFlow<ApiUiState> = _apiState.asStateFlow()

    init { carregarApi() }

    fun salvarEquipamento(item: Equipamento, onDone: () -> Unit = {}) = viewModelScope.launch {
        repository.salvar(item)
        onDone()
    }

    fun excluirEquipamento(item: Equipamento) = viewModelScope.launch { repository.excluir(item) }

    fun registrarManutencao(item: Manutencao) = viewModelScope.launch { repository.registrar(item) }

    fun alterarTema(ativo: Boolean) = viewModelScope.launch { preferences.salvarTemaEscuro(ativo) }

    fun carregarApi() = viewModelScope.launch {
        _apiState.value = ApiUiState.Loading
        _apiState.value = try {
            ApiUiState.Success(repository.buscarConteudoApi().take(5))
        } catch (e: IOException) {
            ApiUiState.Error("Sem conexão. Verifique a internet e tente novamente.")
        } catch (e: Exception) {
            ApiUiState.Error("Não foi possível carregar os dados. Tente novamente.")
        }
    }
}

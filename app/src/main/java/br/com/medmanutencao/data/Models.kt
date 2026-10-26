package br.com.medmanutencao.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "equipamentos")
data class Equipamento(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val patrimonio: String,
    val fabricante: String,
    val localizacao: String,
    val ultimaManutencao: String,
    val proximaManutencao: String,
    val observacoes: String = ""
)

@Entity(tableName = "manutencoes")
data class Manutencao(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val equipamentoId: Long,
    val descricao: String,
    val data: String,
    val responsavel: String,
    val status: String = "Concluída"
)

data class ApiPost(val userId: Int, val id: Int, val title: String, val body: String)

sealed interface ApiUiState {
    data object Loading : ApiUiState
    data class Success(val items: List<ApiPost>) : ApiUiState
    data class Error(val message: String) : ApiUiState
}

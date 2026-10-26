package br.com.medmanutencao.data

import kotlinx.coroutines.flow.Flow

class MedRepository(
    private val equipamentoDao: EquipamentoDao,
    private val manutencaoDao: ManutencaoDao,
    private val api: DemoApi
) {
    fun equipamentos(): Flow<List<Equipamento>> = equipamentoDao.observarTodos()
    fun manutencoes(): Flow<List<Manutencao>> = manutencaoDao.observarTodas()
    fun totalEquipamentos(): Flow<Int> = equipamentoDao.contar()
    suspend fun salvar(item: Equipamento) {
        if (item.id == 0L) equipamentoDao.inserir(item) else equipamentoDao.atualizar(item)
    }
    suspend fun excluir(item: Equipamento) {
        manutencaoDao.excluirDoEquipamento(item.id)
        equipamentoDao.excluir(item)
    }
    suspend fun registrar(item: Manutencao) = manutencaoDao.inserir(item)
    suspend fun buscarConteudoApi(): List<ApiPost> = api.obterPosts()
}

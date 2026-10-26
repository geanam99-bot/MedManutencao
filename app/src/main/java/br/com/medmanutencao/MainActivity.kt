package br.com.medmanutencao

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import br.com.medmanutencao.data.*
import br.com.medmanutencao.ui.*

class MainActivity : ComponentActivity() {
    private val vm: MedViewModel by viewModels { MedViewModelFactory(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val dark by vm.temaEscuro.collectAsStateWithLifecycle()
            MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
                MedApp(vm, dark)
            }
        }
    }
}

private sealed class Route(val path: String, val label: String) {
    data object Painel : Route("painel", "Painel")
    data object Equipamentos : Route("equipamentos", "Equipamentos")
    data object Historico : Route("historico", "Manutenções")
    data object Api : Route("api", "API")
    data object Form : Route("form?itemId={itemId}", "Cadastro")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MedApp(vm: MedViewModel, dark: Boolean) {
    val nav = rememberNavController()
    var excluir by remember { mutableStateOf<Equipamento?>(null) }
    var mostrarPreferencias by rememberSaveable { mutableStateOf(false) }
    val equipamentos by vm.equipamentos.collectAsStateWithLifecycle()
    val manutencoes by vm.manutencoes.collectAsStateWithLifecycle()
    val total by vm.total.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MedManutenção", fontWeight = FontWeight.Bold) },
                actions = { IconButton(onClick = { mostrarPreferencias = true }) { Icon(Icons.Default.Settings, "Preferências") } }
            )
        },
        bottomBar = {
            NavigationBar {
                listOf(Route.Painel, Route.Equipamentos, Route.Historico, Route.Api).forEach { route ->
                    val selected = nav.currentBackStackEntryAsState().value?.destination?.route?.startsWith(route.path) == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = { nav.navigate(route.path) { launchSingleTop = true; popUpTo("painel") { saveState = true }; restoreState = true } },
                        icon = {
                            Icon(when (route) {
                                Route.Painel -> Icons.Default.Dashboard
                                Route.Equipamentos -> Icons.Default.MedicalServices
                                Route.Historico -> Icons.Default.History
                                else -> Icons.Default.Cloud
                            }, route.label)
                        },
                        label = { Text(route.label) }
                    )
                }
            }
        },
        floatingActionButton = {
            val current = nav.currentBackStackEntryAsState().value?.destination?.route
            if (current?.startsWith("equipamentos") == true) {
                FloatingActionButton(onClick = { nav.navigate("form") }) { Icon(Icons.Default.Add, "Adicionar equipamento") }
            }
        }
    ) { padding ->
        NavHost(navController = nav, startDestination = "painel", modifier = Modifier.padding(padding)) {
            composable("painel") {
                PainelScreen(total, equipamentos, manutencoes, onEquipamentos = { nav.navigate("equipamentos") })
            }
            composable("equipamentos") {
                EquipamentosScreen(
                    equipamentos,
                    onNovo = { nav.navigate("form") },
                    onEditar = { nav.navigate("form?itemId=${it.id}") },
                    onExcluir = { excluir = it }
                )
            }
            composable("form?itemId={itemId}", arguments = listOf(navArgument("itemId") {
                type = NavType.LongType; defaultValue = 0L
            })) { entry ->
                val id = entry.arguments?.getLong("itemId") ?: 0L
                val atual = equipamentos.firstOrNull { it.id == id }
                FormScreen(
                    item = atual,
                    onSalvar = { vm.salvarEquipamento(it) { nav.popBackStack() } },
                    onCancelar = { nav.popBackStack() }
                )
            }
            composable("historico") {
                HistoricoScreen(equipamentos, manutencoes, onRegistrar = { equipamento ->
                    nav.navigate("manutencao/${equipamento.id}")
                })
            }
            composable("manutencao/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val eq = equipamentos.firstOrNull { it.id == id }
                ManutencaoFormScreen(eq, onSalvar = { descricao, data, responsavel ->
                    vm.registrarManutencao(Manutencao(equipamentoId = id, descricao = descricao, data = data, responsavel = responsavel))
                    nav.popBackStack()
                }, onCancelar = { nav.popBackStack() })
            }
            composable("api") { ApiScreen(vm) }
        }
    }

    if (excluir != null) {
        AlertDialog(
            onDismissRequest = { excluir = null },
            title = { Text("Excluir equipamento?") },
            text = { Text("O equipamento e seu histórico de manutenções serão removidos. Esta ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = { excluir?.let(vm::excluirEquipamento); excluir = null }) { Text("Excluir") }
            },
            dismissButton = { TextButton(onClick = { excluir = null }) { Text("Cancelar") }
            }
        )
    }

    if (mostrarPreferencias) {
        AlertDialog(
            onDismissRequest = { mostrarPreferencias = false },
            title = { Text("Preferências") },
            text = {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Tema escuro")
                    Switch(checked = dark, onCheckedChange = vm::alterarTema)
                }
            },
            confirmButton = { TextButton(onClick = { mostrarPreferencias = false }) { Text("Fechar") } }
        )
    }
}

@Composable
private fun PainelScreen(
    total: Int,
    equipamentos: List<Equipamento>,
    manutencoes: List<Manutencao>,
    onEquipamentos: () -> Unit
) {
    val hoje = remember { java.time.LocalDate.now() }
    val vencidas = equipamentos.count {
        runCatching { java.time.LocalDate.parse(it.proximaManutencao).isBefore(hoje) }.getOrDefault(false)
    }
    val proximas = equipamentos.count {
        runCatching {
            val data = java.time.LocalDate.parse(it.proximaManutencao)
            !data.isBefore(hoje) && !data.isAfter(hoje.plusDays(30))
        }.getOrDefault(false)
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Visão geral", style = MaterialTheme.typography.headlineMedium)
        Text("Acompanhe a situação das manutenções da sua unidade.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Equipamentos", total.toString(), Modifier.weight(1f))
            StatCard("Vencidas", vencidas.toString(), Modifier.weight(1f))
        }
        StatCard("Próximos 30 dias", proximas.toString(), Modifier.fillMaxWidth())
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Últimas manutenções", style = MaterialTheme.typography.titleMedium)
                if (manutencoes.isEmpty()) Text("Nenhuma manutenção registrada.")
                else manutencoes.take(3).forEach { Text("• ${it.descricao} — ${it.data}") }
            }
        }
        Button(onClick = onEquipamentos, modifier = Modifier.fillMaxWidth()) { Text("Gerenciar equipamentos") }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    ElevatedCard(modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(value, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EquipamentosScreen(
    equipamentos: List<Equipamento>,
    onNovo: () -> Unit,
    onEditar: (Equipamento) -> Unit,
    onExcluir: (Equipamento) -> Unit
) {
    var filtro by rememberSaveable { mutableStateOf("") }
    val filtrados = equipamentos.filter { it.nome.contains(filtro, true) || it.patrimonio.contains(filtro, true) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Equipamentos", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(filtro, { filtro = it }, label = { Text("Buscar por nome ou patrimônio") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        if (filtrados.isEmpty()) {
            Text(if (equipamentos.isEmpty()) "Nenhum equipamento cadastrado. Use + para adicionar." else "Nenhum resultado para essa busca.", modifier = Modifier.padding(12.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtrados, key = { it.id }) { item ->
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(item.nome, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Patrimônio: ${item.patrimonio}")
                            Text("Local: ${item.localizacao}")
                            Text("Próxima manutenção: ${item.proximaManutencao}")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { onEditar(item) }) { Text("Editar") }
                                TextButton(onClick = { onExcluir(item) }) { Text("Excluir") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormScreen(item: Equipamento?, onSalvar: (Equipamento) -> Unit, onCancelar: () -> Unit) {
    var nome by rememberSaveable(item?.id) { mutableStateOf(item?.nome.orEmpty()) }
    var patrimonio by rememberSaveable(item?.id) { mutableStateOf(item?.patrimonio.orEmpty()) }
    var fabricante by rememberSaveable(item?.id) { mutableStateOf(item?.fabricante.orEmpty()) }
    var local by rememberSaveable(item?.id) { mutableStateOf(item?.localizacao.orEmpty()) }
    var ultima by rememberSaveable(item?.id) { mutableStateOf(item?.ultimaManutencao ?: java.time.LocalDate.now().toString()) }
    var proxima by rememberSaveable(item?.id) { mutableStateOf(item?.proximaManutencao ?: java.time.LocalDate.now().plusMonths(6).toString()) }
    var obs by rememberSaveable(item?.id) { mutableStateOf(item?.observacoes.orEmpty()) }
    var erro by rememberSaveable { mutableStateOf(false) }
    var descartar by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(if (item == null) "Cadastrar equipamento" else "Editar equipamento", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(nome, { nome = it }, label = { Text("Nome do equipamento *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(patrimonio, { patrimonio = it }, label = { Text("Patrimônio / identificação *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(fabricante, { fabricante = it }, label = { Text("Fabricante e modelo") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(local, { local = it }, label = { Text("Localização *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(ultima, { ultima = it }, label = { Text("Última manutenção (AAAA-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(proxima, { proxima = it }, label = { Text("Próxima manutenção (AAAA-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(obs, { obs = it }, label = { Text("Observações") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
        if (erro) Text("Preencha nome, patrimônio e localização. Use datas no formato AAAA-MM-DD.", color = MaterialTheme.colorScheme.error)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { descartar = true }, modifier = Modifier.weight(1f)) { Text("Cancelar") }
            Button(onClick = {
                val datasValidas = runCatching { java.time.LocalDate.parse(ultima); java.time.LocalDate.parse(proxima) }.isSuccess
                erro = nome.isBlank() || patrimonio.isBlank() || local.isBlank() || !datasValidas
                if (!erro) onSalvar(Equipamento(item?.id ?: 0, nome.trim(), patrimonio.trim(), fabricante.trim(), local.trim(), ultima, proxima, obs.trim()))
            }, modifier = Modifier.weight(1f)) { Text("Salvar") }
        }
    }
    if (descartar) AlertDialog(
        onDismissRequest = { descartar = false },
        title = { Text("Descartar alterações?") },
        text = { Text("As alterações não salvas serão perdidas.") },
        confirmButton = { TextButton(onClick = { descartar = false; onCancelar() }) { Text("Descartar") } },
        dismissButton = { TextButton(onClick = { descartar = false }) { Text("Continuar editando") } }
    )
}

@Composable
private fun HistoricoScreen(
    equipamentos: List<Equipamento>,
    manutencoes: List<Manutencao>,
    onRegistrar: (Equipamento) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Manutenções", style = MaterialTheme.typography.headlineMedium)
        Text("Selecione um equipamento para registrar um serviço.")
        if (equipamentos.isEmpty()) Text("Cadastre um equipamento antes de registrar uma manutenção.", modifier = Modifier.padding(vertical = 12.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(equipamentos, key = { it.id }) { eq ->
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(eq.nome, fontWeight = FontWeight.SemiBold)
                            Text("Próxima: ${eq.proximaManutencao}")
                        }
                        TextButton(onClick = { onRegistrar(eq) }) { Text("Registrar") }
                    }
                }
            }
        }
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        Text("Histórico registrado", style = MaterialTheme.typography.titleLarge)
        if (manutencoes.isEmpty()) Text("Ainda não há serviços registrados.")
        else LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(manutencoes, key = { it.id }) { m ->
                ListItem(
                    headlineContent = { Text(m.descricao) },
                    supportingContent = { Text("${equipamentos.firstOrNull { it.id == m.equipamentoId }?.nome ?: "Equipamento"} • ${m.data} • ${m.responsavel}") },
                    trailingContent = { Text(m.status) }
                )
            }
        }
    }
}

@Composable
private fun ManutencaoFormScreen(
    equipamento: Equipamento?,
    onSalvar: (String, String, String) -> Unit,
    onCancelar: () -> Unit
) {
    var descricao by rememberSaveable { mutableStateOf("") }
    var data by rememberSaveable { mutableStateOf(java.time.LocalDate.now().toString()) }
    var responsavel by rememberSaveable { mutableStateOf("") }
    var erro by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Registrar manutenção", style = MaterialTheme.typography.headlineMedium)
        Text("Equipamento: ${equipamento?.nome ?: "não encontrado"}")
        OutlinedTextField(descricao, { descricao = it }, label = { Text("Serviço realizado *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(data, { data = it }, label = { Text("Data (AAAA-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(responsavel, { responsavel = it }, label = { Text("Responsável *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        if (erro) Text("Informe o serviço, uma data válida e o responsável.", color = MaterialTheme.colorScheme.error)
        Button(onClick = {
            val valid = runCatching { java.time.LocalDate.parse(data) }.isSuccess
            erro = descricao.isBlank() || responsavel.isBlank() || !valid || equipamento == null
            if (!erro) onSalvar(descricao.trim(), data, responsavel.trim())
        }, modifier = Modifier.fillMaxWidth()) { Text("Salvar manutenção") }
        OutlinedButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
    }
}

@Composable
private fun ApiScreen(vm: MedViewModel) {
    val state by vm.apiState.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Integração REST", style = MaterialTheme.typography.headlineMedium)
        Text("Tela de demonstração do consumo assíncrono de uma API pública. Os dados abaixo são exemplos e não são dados médicos.")
        when (val s = state) {
            ApiUiState.Loading -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
            is ApiUiState.Error -> {
                Text(s.message, color = MaterialTheme.colorScheme.error)
                Button(onClick = vm::carregarApi) { Text("Tentar novamente") }
            }
            is ApiUiState.Success -> {
                if (s.items.isEmpty()) Text("A API não retornou itens.")
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(s.items, key = { it.id }) { post ->
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text(post.title, style = MaterialTheme.typography.titleMedium)
                                Text(post.body)
                            }
                        }
                    }
                }
                OutlinedButton(onClick = vm::carregarApi, modifier = Modifier.fillMaxWidth()) { Text("Atualizar") }
            }
        }
    }
}

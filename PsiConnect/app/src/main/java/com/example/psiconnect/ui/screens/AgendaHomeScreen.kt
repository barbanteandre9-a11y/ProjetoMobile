package com.example.psiconnect.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.psiconnect.data.domain.StatusConsulta
import com.example.psiconnect.ui.components.*
import com.example.psiconnect.ui.viewmodel.AbaAgenda
import com.example.psiconnect.ui.viewmodel.AgendaHomeViewModel
import com.example.psiconnect.ui.viewmodel.AvisosAgenda

@Composable
fun AgendaHomeScreen(profissional: Boolean, onNovo: () -> Unit, onSair: () -> Unit, vm: AgendaHomeViewModel) {
    val state by vm.uiState.collectAsState()
    val ocupado by vm.ocupado.collectAsState()
    val erro by vm.erro.collectAsState()
    val erroAtualizacao by vm.erroAtualizacao.collectAsState()
    val aviso by AvisosAgenda.mensagem.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(vm, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { vm.acompanharAgenda() }
    }
    LaunchedEffect(aviso) {
        aviso?.let { mensagem -> snackbar.showSnackbar(mensagem); AvisosAgenda.consumir(mensagem) }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (profissional) "Painel profissional" else "Olá, estudante!", style = MaterialTheme.typography.titleLarge)
                TextButton(enabled = !ocupado, onClick = { vm.deslogar(); onSair() }) { Text("Sair") }
            }
            BotaoPrincipal(if (profissional) "Disponibilizar horário de consulta" else "Agendar consulta", { if (!ocupado) onNovo() })
            AbasAgenda(profissional, state.filtros.aba, vm::selecionarAba)
            FiltrosAgenda(state.filtros.data, state.filtros.status, state.statusOpcoes,
                vm::alterarFiltroData, vm::alterarFiltroStatus, vm::limparFiltros)
            if (ocupado) LinearProgressIndicator(Modifier.fillMaxWidth())
            erroAtualizacao?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
            if (state.filtros.aba == AbaAgenda.HORARIOS) {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (state.horarios.isEmpty()) item { Text("Nenhum horário encontrado.") }
                    items(state.horarios, key = { it.horario.idDisponibilidade }) { CardHorario(it) }
                }
            } else {
                LazyColumn(Modifier.weight(1f)) {
                    if (state.consultas.isEmpty()) item { Text("Nenhuma consulta encontrada.") }
                    items(state.consultas, key = { it.consulta.idAgendamento }) { item ->
                        val c = item.consulta
                        CardConsulta(
                            nome = if (profissional) c.pacienteNome else c.profissionalNome,
                            data = c.data, horario = c.horario, status = c.status,
                            perfil = if (profissional) "Profissional" else "Aluno", linkMeet = c.linkMeet,
                            onDisponibilizarMeet = { vm.disponibilizarReuniao(c.idAgendamento) },
                            onMarcarAtendido = { vm.alterarStatus(c.idAgendamento, StatusConsulta.ATENDIDO) },
                            onMarcarFaltou = { vm.alterarStatus(c.idAgendamento, StatusConsulta.FALTA) },
                            onCancelar = { vm.cancelar(c.idAgendamento) }, onExcluir = { vm.excluir(c.idAgendamento) },
                            ocupado = ocupado, futuro = item.futuro, iniciado = item.iniciado
                        )
                    }
                }
            }
        }
    }
    erro?.let { msg -> AlertDialog(onDismissRequest = vm::fecharErro, title = { Text("Não foi possível concluir") }, text = { Text(msg) }, confirmButton = { TextButton(onClick = vm::fecharErro) { Text("OK") } }) }
}

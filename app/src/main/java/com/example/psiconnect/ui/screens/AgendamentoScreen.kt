package com.example.psiconnect.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.psiconnect.data.session.SessionManager
import com.example.psiconnect.ui.components.BotaoPrincipal
import com.example.psiconnect.ui.theme.AzulVioleta
import com.example.psiconnect.ui.theme.TextoSecundario
import com.example.psiconnect.ui.theme.Vermelho
import com.example.psiconnect.ui.viewmodel.AgendamentoViewModel

@Composable
fun AgendamentoScreen(
    onVoltar: () -> Unit,
    vm: AgendamentoViewModel
) {
    val isProfissional = SessionManager.sessaoAtual?.perfil == "Profissional"
    val disponibilidades by vm.disponibilidadesAbertas.collectAsState()

    // Para o aluno, se a data atual não tiver horários mas existirem outras datas, sugere a primeira data com horários livres
    LaunchedEffect(disponibilidades) {
        if (!isProfissional && disponibilidades.isNotEmpty()) {
            val datasComHorario = disponibilidades.map { it.data }.distinct()
            if (!datasComHorario.contains(vm.dataSelecionada) && datasComHorario.isNotEmpty()) {
                vm.onDataChange(datasComHorario.first())
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            if (isProfissional) "Disponibilizar consulta" else "Agendar consulta",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text("Selecione uma data")

        OutlinedTextField(
            value = vm.dataSelecionada,
            onValueChange = vm::onDataChange,
            label = { Text("Data (ex: 26/11/2026)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            if (isProfissional) "Horários para disponibilizar" else "Horários disponíveis",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (isProfissional) {
            // O profissional seleciona um dos horários padrão para ofertar aos alunos
            vm.horariosPadraoProfissional.chunked(2).forEach { linha ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    linha.forEach { horario ->
                        FilterChip(
                            selected = vm.horarioSelecionado == horario,
                            onClick = {
                                vm.onHorarioChange(horario)
                            },
                            label = { Text(horario) }
                        )
                    }
                }
            }
        } else {
            // O aluno vê os horários reais que foram cadastrados pelos profissionais
            val slotsDoDia = disponibilidades.filter { it.data == vm.dataSelecionada.trim() }

            if (slotsDoDia.isEmpty()) {
                val datasComHorarios = disponibilidades.map { it.data }.distinct()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (disponibilidades.isEmpty())
                        "Nenhum horário livre cadastrado por profissionais no momento."
                    else
                        "Nenhum horário livre nesta data.",
                    color = TextoSecundario,
                    style = MaterialTheme.typography.bodyMedium
                )
                if (datasComHorarios.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Datas disponíveis: " + datasComHorarios.joinToString(", "),
                        color = AzulVioleta,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                slotsDoDia.chunked(2).forEach { linha ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        linha.forEach { item ->
                            val rotulo = "${item.horaInicio} (${item.profissionalNome})"
                            FilterChip(
                                selected = vm.horarioSelecionado == item.horaInicio,
                                onClick = {
                                    vm.onHorarioChange(item.horaInicio)
                                },
                                label = { Text(rotulo) }
                            )
                        }
                    }
                }
            }
        }

        vm.erro?.let { msg ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = msg,
                color = Vermelho,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        BotaoPrincipal(
            texto = if (isProfissional) "Confirmar horário" else "Confirmar agendamento",
            aoClicar = {
                vm.confirmar {
                    onVoltar()
                }
            }
        )

        TextButton(
            onClick = {
                vm.limpar()
                onVoltar()
            }
        ) {
            Text("Cancelar")
        }
    }
}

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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.Calendar
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendamentoScreen(
    onVoltar: () -> Unit,
    vm: AgendamentoViewModel
) {
    val isProfissional = SessionManager.sessaoAtual?.perfil == "Profissional"
    val disponibilidades by vm.disponibilidadesAbertas.collectAsState()
    androidx.compose.runtime.LaunchedEffect(Unit) { vm.atualizarHorariosAgenda() }

    var agora by remember {
        mutableStateOf(System.currentTimeMillis())
    }

    LaunchedEffect(Unit) {
        while (true) {
            agora = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val disponibilidadesValidas = disponibilidades.filter {
        it.disponivel &&
                vm.horarioFuturo(
                    horario = it.horaInicio,
                    data = it.data,
                    agora = agora
                )
    }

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

        var mostrarCalendario by remember {
            mutableStateOf(false)
        }

        OutlinedButton(
            onClick = { mostrarCalendario = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Data: ${vm.dataSelecionada}")
        }

        if (mostrarCalendario) {

            val formato = SimpleDateFormat(
                "dd/MM/yyyy", Locale("pt", "BR")
            ).apply {
                timeZone = TimeZone.getTimeZone("UTC")
                isLenient = false
            }

            val hoje = Calendar.getInstance()

            val hojeUTC = Calendar.getInstance(
                TimeZone.getTimeZone("UTC")
            ).apply {
                clear()
                set(
                    hoje.get(Calendar.YEAR),
                    hoje.get(Calendar.MONTH),
                    hoje.get(Calendar.DAY_OF_MONTH)
                )
            }.timeInMillis

            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = runCatching {
                    formato.parse(vm.dataSelecionada)?.time
                }.getOrNull()?.takeIf { it >= hojeUTC },

                selectableDates = object : SelectableDates {

                    override fun isSelectableDate(
                        utcTimeMillis: Long
                    ): Boolean {
                        return utcTimeMillis >= hojeUTC
                    }

                    override fun isSelectableYear(
                        year: Int
                    ): Boolean {
                        return year >= hoje.get(Calendar.YEAR)
                    }
                }
            )

            DatePickerDialog(
                onDismissRequest = {
                    mostrarCalendario = false
                },
                confirmButton = {
                    TextButton(
                        enabled = datePickerState.selectedDateMillis != null,
                        onClick = {
                            datePickerState.selectedDateMillis?.let {
                                vm.onDataChange(
                                    formato.format(Date(it))
                                )
                            }

                            mostrarCalendario = false
                        }
                    ) {
                        Text("Confirmar")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            mostrarCalendario = false
                        }
                    ) {
                        Text("Cancelar")
                    }
                }
            ) {
                DatePicker(
                    state = datePickerState,
                    showModeToggle = false
                )
            }
        }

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
                            enabled = vm.horarioFuturo(horario),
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
            val slotsDoDia = disponibilidadesValidas.filter { it.data == vm.dataSelecionada.trim() }

            if (slotsDoDia.isEmpty()) {
                val datasComHorarios = disponibilidadesValidas.map { it.data }.distinct()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (disponibilidadesValidas.isEmpty())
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
                                selected = vm.idDisponibilidadeSelecionada == item.idDisponibilidade,
                                enabled = item.disponivel,
                                onClick = {
                                    vm.onDisponibilidadeChange(item)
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
                    com.example.psiconnect.ui.viewmodel.AvisosAgenda.publicar(
                        if (isProfissional) "Horário disponibilizado com sucesso!" else "Consulta agendada com sucesso!"
                    )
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

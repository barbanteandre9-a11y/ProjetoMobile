package com.example.psiconnect.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.psiconnect.ui.components.BotaoPrincipal
import com.example.psiconnect.ui.viewmodel.AgendamentoViewModel

@Composable
fun AgendamentoScreen(
    onVoltar: () -> Unit,
    vm: AgendamentoViewModel = viewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Agendar consulta",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text("Selecione uma data")

        OutlinedTextField(
            value = vm.dataSelecionada,
            onValueChange = vm::onDataChange,
            label = { Text("Data") }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            "Horários disponíveis",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        vm.horarios.chunked(2).forEach { linha ->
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

        Spacer(modifier = Modifier.height(24.dp))

        BotaoPrincipal(
            texto = "Confirmar agendamento",
            aoClicar = onVoltar
        )

        TextButton(onClick = onVoltar) {
            Text("Cancelar")
        }
    }
}
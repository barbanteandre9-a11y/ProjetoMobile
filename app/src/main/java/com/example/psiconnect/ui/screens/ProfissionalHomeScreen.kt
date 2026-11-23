package com.example.psiconnect.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.psiconnect.ui.components.BotaoPrincipal
import com.example.psiconnect.ui.components.CardConsulta
import com.example.psiconnect.ui.viewmodel.ProfissionalHomeViewModel

@Composable
fun ProfissionalHomeScreen(
    onDisponibilizar: () -> Unit,
    onSair: () -> Unit,
    vm: ProfissionalHomeViewModel
) {
    val consultas by vm.consultas.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Painel profissional",
                style = MaterialTheme.typography.headlineMedium
            )

            TextButton(
                onClick = {
                    vm.deslogar()
                    onSair()
                }
            ) {
                Text("Sair")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Acompanhe seus atendimentos.")

        Spacer(modifier = Modifier.height(20.dp))

        BotaoPrincipal(
            texto = "Disponibilizar horário de consulta",
            aoClicar = onDisponibilizar
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            "Agenda de consultas",
            style = MaterialTheme.typography.titleLarge
        )

        LazyColumn {
            items(consultas) { consulta ->
                CardConsulta(
                    nome = consulta.pacienteNome,
                    data = consulta.data,
                    horario = consulta.horario,
                    status = consulta.status,
                    perfil = "Profissional",
                    linkMeet = consulta.linkMeet,
                    onDisponibilizarMeet = {
                        vm.disponibilizarReuniao(consulta.idAgendamento)
                    },
                    onMarcarAtendido = {
                        vm.alterarStatus(consulta.idAgendamento, "ATENDIDO")
                    },
                    onMarcarFaltou = {
                        vm.alterarStatus(consulta.idAgendamento, "FALTOU")
                    }
                )
            }
        }
    }
}

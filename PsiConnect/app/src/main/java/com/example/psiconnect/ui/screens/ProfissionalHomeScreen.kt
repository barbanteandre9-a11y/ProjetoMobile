package com.example.psiconnect.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.psiconnect.ui.components.CardConsulta
import com.example.psiconnect.ui.viewmodel.ProfissionalHomeViewModel

@Composable
fun ProfissionalHomeScreen(
    onSair: () -> Unit,
    vm: ProfissionalHomeViewModel = viewModel()
) {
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

            TextButton(onClick = onSair) {
                Text("Sair")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Acompanhe seus atendimentos.")

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            "Agenda de consultas",
            style = MaterialTheme.typography.titleLarge
        )

        LazyColumn {
            items(vm.consultas) { consulta ->
                CardConsulta(
                    nome = consulta.nome,
                    data = consulta.data,
                    horario = consulta.horario,
                    status = consulta.status
                )
            }
        }
    }
}
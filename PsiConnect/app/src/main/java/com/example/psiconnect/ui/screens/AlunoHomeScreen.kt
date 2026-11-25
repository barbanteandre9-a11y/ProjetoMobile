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
import com.example.psiconnect.ui.components.*
import com.example.psiconnect.ui.theme.*
import com.example.psiconnect.ui.viewmodel.AlunoHomeViewModel

@Composable
fun AlunoHomeScreen(
    onAgendar: () -> Unit,
    onSair: () -> Unit,
    vm: AlunoHomeViewModel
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
                "Olá, estudante!",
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

        Text(
            "Bem-vindo ao PsiConnect",
            color = TextoSecundario
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = AzulVioleta
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "Cuide da sua saúde mental.",
                    color = Branco,
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    "Encontre horários e acompanhe suas consultas.",
                    color = Branco
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        BotaoPrincipal(
            texto = "Agendar consulta",
            aoClicar = onAgendar
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            "Minhas consultas",
            style = MaterialTheme.typography.titleLarge
        )

        LazyColumn {
            items(consultas) { consulta ->
                CardConsulta(
                    nome = consulta.profissionalNome,
                    data = consulta.data,
                    horario = consulta.horario,
                    status = consulta.status,
                    perfil = "Aluno",
                    linkMeet = consulta.linkMeet
                )
            }
        }
    }
}

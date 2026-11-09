package com.example.psiconnect.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.psiconnect.ui.theme.*

@Composable
fun CardConsulta(
    nome: String,
    data: String,
    horario: String,
    status: String
) {
    val cor = when (status) {
        "Disponível" -> Verde
        "Aguardando" -> Amarelo
        "Falta" -> Vermelho
        else -> AzulVioleta
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Branco
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = nome,
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text("Data: $data")
            Text("Horário: $horario")

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = status,
                color = cor
            )
        }
    }
}
package com.example.psiconnect.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.psiconnect.ui.theme.*

@Composable
fun CardConsulta(
    nome: String,
    data: String,
    horario: String,
    status: String,
    perfil: String = "Aluno",
    linkMeet: String? = "https://meet.google.com/psi-conn-ect",
    onDisponibilizarMeet: (() -> Unit)? = null,
    onMarcarAtendido: (() -> Unit)? = null,
    onMarcarFaltou: (() -> Unit)? = null
) {
    val context = LocalContext.current

    val cor = when {
        status.contains("Disponível", ignoreCase = true) || status.contains("DISPONIVEL", ignoreCase = true) -> Verde
        status.contains("Aguardando", ignoreCase = true) || status.contains("AGUARDANDO", ignoreCase = true) -> Amarelo
        status.contains("Falta", ignoreCase = true) || status.contains("FALTOU", ignoreCase = true) -> Vermelho
        status.contains("Atendido", ignoreCase = true) || status.contains("ATENDIDO", ignoreCase = true) -> Verde
        else -> AzulVioleta
    }

    val textoStatus = when {
        status.contains("REUNIAO_DISPONIVEL", ignoreCase = true) -> "Disponível"
        status.contains("AGUARDANDO_PROFISSIONAL", ignoreCase = true) -> "Aguardando"
        status.contains("ATENDIDO", ignoreCase = true) -> "Atendido"
        status.contains("FALTOU", ignoreCase = true) -> "Falta"
        else -> status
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
                text = textoStatus,
                color = cor
            )

            if (perfil == "Aluno") {
                val liberado = status.contains("Disponível", ignoreCase = true) ||
                        status.contains("DISPONIVEL", ignoreCase = true)

                val textoBotao = when {
                    status.contains("Atendido", ignoreCase = true) || status.contains("ATENDIDO", ignoreCase = true) -> "Consulta finalizada"
                    status.contains("Falta", ignoreCase = true) || status.contains("FALTOU", ignoreCase = true) -> "Falta registrada"
                    liberado -> "Reunião disponível"
                    else -> "Aguardando profissional"
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val uri = Uri.parse(linkMeet ?: "https://meet.google.com/psi-conn-ect")
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        context.startActivity(intent)
                    },
                    enabled = liberado,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(textoBotao)
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onDisponibilizarMeet?.invoke() },
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Text("Liberar Meet")
                    }

                    OutlinedButton(
                        onClick = { onMarcarAtendido?.invoke() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Atendido")
                    }

                    OutlinedButton(
                        onClick = { onMarcarFaltou?.invoke() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Faltou")
                    }
                }
            }
        }
    }
}

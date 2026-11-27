package com.example.psiconnect.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.psiconnect.data.domain.StatusConsulta
import com.example.psiconnect.ui.theme.*

@Composable
fun CardConsulta(
    nome: String, data: String, horario: String, status: String,
    perfil: String = "Aluno", linkMeet: String? = null,
    onDisponibilizarMeet: (() -> Unit)? = null,
    onMarcarAtendido: (() -> Unit)? = null,
    onMarcarFaltou: (() -> Unit)? = null,
    onCancelar: (() -> Unit)? = null,
    onExcluir: (() -> Unit)? = null,
    ocupado: Boolean = false,
    futuro: Boolean = false,
    iniciado: Boolean = false
) {
    val context = LocalContext.current
    var confirmar by remember { mutableStateOf<String?>(null) }
    var erroLink by remember { mutableStateOf(false) }
    val ativo = status in listOf(StatusConsulta.AGUARDANDO, StatusConsulta.DISPONIVEL)
    val finalizado = status in listOf(StatusConsulta.ATENDIDO, StatusConsulta.FALTA)
    val cor = when (status) {
        StatusConsulta.AGUARDANDO -> Amarelo
        StatusConsulta.DISPONIVEL, StatusConsulta.ATENDIDO -> Verde
        StatusConsulta.FALTA -> Vermelho
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(nome, style = MaterialTheme.typography.titleMedium)
            Text("Data: $data • Horário: $horario")
            Text(status, color = cor)
            if (perfil == "Aluno" && ativo) {
                if (status == StatusConsulta.DISPONIVEL) {
                    Button(onClick = {
                        val uri = Uri.parse(linkMeet.orEmpty())
                        if (uri.scheme == "https" && uri.host == "meet.google.com" && !uri.path.isNullOrBlank()) {
                            erroLink = runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }.isFailure
                        } else erroLink = true
                    }, enabled = !ocupado && !linkMeet.isNullOrBlank(), modifier = Modifier.fillMaxWidth()) { Text("Abrir reunião") }
                    if (erroLink) Text("Não foi possível abrir o link.", color = MaterialTheme.colorScheme.error)
                }
                if (onCancelar != null) {
                    OutlinedButton(
                        onClick = { confirmar = "Cancelar consulta" },
                        enabled = !ocupado && futuro,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Cancelar consulta") }
                    if (!futuro) Text("Cancelamento disponível somente antes do horário da consulta.", style = MaterialTheme.typography.bodySmall)
                }
            } else if (perfil == "Profissional") {
                if (ativo) {
                    if (status == StatusConsulta.AGUARDANDO && onDisponibilizarMeet != null) {
                        Button(onClick = { confirmar = "Liberar Meet" }, enabled = !ocupado, modifier = Modifier.fillMaxWidth()) { Text("Liberar Meet") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { confirmar = "Atendido" }, enabled = !ocupado && iniciado && onMarcarAtendido != null, modifier = Modifier.weight(1f)) { Text("Atendido") }
                        OutlinedButton(onClick = { confirmar = "Falta" }, enabled = !ocupado && iniciado && onMarcarFaltou != null, modifier = Modifier.weight(1f)) { Text("Faltou") }
                    }
                    if (!iniciado) Text("Finalização disponível a partir do horário da consulta.", style = MaterialTheme.typography.bodySmall)
                } else if (finalizado && onExcluir != null) {
                    OutlinedButton(onClick = { confirmar = "Excluir atendimento" }, enabled = !ocupado, modifier = Modifier.fillMaxWidth()) { Text("Excluir atendimento", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
    confirmar?.let { acao ->
        AlertDialog(
            onDismissRequest = { confirmar = null }, title = { Text(acao) },
            text = { Text(when (acao) {
                "Cancelar consulta" -> "Cancelar a consulta de $data às $horario? O horário voltará a ficar disponível."
                "Excluir atendimento" -> "Excluir definitivamente este atendimento do histórico de ambos os usuários?"
                "Liberar Meet" -> "Deseja liberar a reunião para o aluno?"
                else -> "Confirmar o status $acao? Esta alteração não poderá ser desfeita."
            }) },
            confirmButton = { TextButton(enabled = !ocupado && (acao != "Cancelar consulta" || futuro), onClick = {
                confirmar = null
                when (acao) {
                    "Cancelar consulta" -> onCancelar?.invoke()
                    "Excluir atendimento" -> onExcluir?.invoke()
                    "Liberar Meet" -> onDisponibilizarMeet?.invoke()
                    "Atendido" -> onMarcarAtendido?.invoke()
                    "Falta" -> onMarcarFaltou?.invoke()
                }
            }) { Text("Confirmar") } },
            dismissButton = { TextButton(onClick = { confirmar = null }) { Text("Voltar") } }
        )
    }
}

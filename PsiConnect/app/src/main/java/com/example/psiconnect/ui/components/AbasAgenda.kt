package com.example.psiconnect.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.example.psiconnect.ui.viewmodel.AbaAgenda

@Composable
fun AbasAgenda(profissional: Boolean, selecionada: AbaAgenda, onSelecionar: (AbaAgenda) -> Unit) {
    val abas = if (profissional) listOf(AbaAgenda.AGENDA, AbaAgenda.HORARIOS, AbaAgenda.HISTORICO)
        else listOf(AbaAgenda.AGENDA, AbaAgenda.HISTORICO)
    TabRow(selectedTabIndex = abas.indexOf(selecionada).coerceAtLeast(0)) {
        abas.forEach { aba ->
            val texto = when (aba) {
                AbaAgenda.AGENDA -> if (profissional) "Agenda" else "Consultas"
                AbaAgenda.HORARIOS -> "Horários"
                AbaAgenda.HISTORICO -> "Histórico"
            }
            Tab(selected = aba == selecionada, onClick = { onSelecionar(aba) }, text = { Text(texto) })
        }
    }
}

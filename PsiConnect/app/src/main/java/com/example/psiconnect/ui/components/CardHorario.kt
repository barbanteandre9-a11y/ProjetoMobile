package com.example.psiconnect.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.psiconnect.ui.viewmodel.HorarioAgendaItem

@Composable
fun CardHorario(item: HorarioAgendaItem) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("${item.horario.data} às ${item.horario.horaInicio}")
            Text(item.status.rotulo, style = MaterialTheme.typography.titleMedium)
        }
    }
}

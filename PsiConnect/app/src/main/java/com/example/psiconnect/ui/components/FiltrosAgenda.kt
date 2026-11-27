package com.example.psiconnect.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltrosAgenda(
    data: String, status: String, opcoes: List<String>,
    onDataChange: (Long) -> Unit, onStatusChange: (String) -> Unit,
    onLimpar: () -> Unit
) {
    var calendario by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { calendario = true }, modifier = Modifier.weight(1f)) {
            Text(data.ifBlank { "Todas as datas" })
        }
        TextButton(onClick = onLimpar) { Text("Limpar") }
    }
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        opcoes.forEach { s -> FilterChip(selected = status == s, onClick = { onStatusChange(s) }, label = { Text(s) }) }
    }
    if (calendario) {
        val state = rememberDatePickerState()
        DatePickerDialog(onDismissRequest = { calendario = false }, confirmButton = {
            TextButton(enabled = state.selectedDateMillis != null, onClick = {
                state.selectedDateMillis?.let(onDataChange)
                calendario = false
            }) { Text("Confirmar") }
        }, dismissButton = { TextButton(onClick = { calendario = false }) { Text("Cancelar") } }) {
            DatePicker(state = state, showModeToggle = false)
        }
    }
}

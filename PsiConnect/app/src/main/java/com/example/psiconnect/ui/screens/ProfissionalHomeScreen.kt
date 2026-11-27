package com.example.psiconnect.ui.screens
import androidx.compose.runtime.Composable
import com.example.psiconnect.ui.viewmodel.ProfissionalHomeViewModel
@Composable
fun ProfissionalHomeScreen(onDisponibilizar: () -> Unit, onSair: () -> Unit, vm: ProfissionalHomeViewModel) {
    AgendaHomeScreen(true, onDisponibilizar, onSair, vm)
}

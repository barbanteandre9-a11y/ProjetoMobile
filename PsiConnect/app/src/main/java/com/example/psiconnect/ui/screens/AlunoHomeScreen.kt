package com.example.psiconnect.ui.screens
import androidx.compose.runtime.Composable
import com.example.psiconnect.ui.viewmodel.AlunoHomeViewModel
@Composable
fun AlunoHomeScreen(onAgendar: () -> Unit, onSair: () -> Unit, vm: AlunoHomeViewModel) {
    AgendaHomeScreen(false, onAgendar, onSair, vm)
}

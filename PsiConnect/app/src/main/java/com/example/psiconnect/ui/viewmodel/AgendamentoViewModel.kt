package com.example.psiconnect.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class AgendamentoViewModel : ViewModel() {

    var dataSelecionada by mutableStateOf("12/11/2026")
        private set

    var horarioSelecionado by mutableStateOf("")
        private set

    val horarios = listOf(
        "08:00",
        "09:00",
        "10:00",
        "13:00",
        "14:00",
        "15:00"
    )

    fun onDataChange(valor: String) {
        dataSelecionada = valor
    }

    fun onHorarioChange(valor: String) {
        horarioSelecionado = valor
    }
}
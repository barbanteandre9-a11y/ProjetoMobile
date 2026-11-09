package com.example.psiconnect.ui.viewmodel

import androidx.lifecycle.ViewModel

class ProfissionalHomeViewModel : ViewModel() {

    val consultas = listOf(
        Consulta(
            1,
            "Ana Souza",
            "12/11/2026",
            "14:00",
            "Disponível"
        ),
        Consulta(
            2,
            "Carlos Lima",
            "12/11/2026",
            "15:00",
            "Aguardando"
        ),
        Consulta(
            3,
            "Julia Costa",
            "13/11/2026",
            "09:00",
            "Falta"
        )
    )
}
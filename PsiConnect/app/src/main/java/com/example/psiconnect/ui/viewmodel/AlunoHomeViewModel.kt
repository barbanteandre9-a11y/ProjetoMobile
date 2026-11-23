package com.example.psiconnect.ui.viewmodel

import androidx.lifecycle.ViewModel

data class Consulta(
    val id: Long,
    val nome: String,
    val data: String,
    val horario: String,
    val status: String
)

class AlunoHomeViewModel : ViewModel() {

    val consultas = listOf(
        Consulta(
            1,
            "Dr. João Silva",
            "12/11/2026",
            "14:00",
            "Disponível"
        ),
        Consulta(
            2,
            "Dra. Maria Oliveira",
            "15/11/2026",
            "10:00",
            "Aguardando"
        ),
        Consulta(
            3,
            "Dr. Pedro Santos",
            "18/11/2026",
            "09:00",
            "Disponível"
        )
    )
}
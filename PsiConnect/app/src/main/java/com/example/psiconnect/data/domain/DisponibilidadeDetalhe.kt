package com.example.psiconnect.data.domain

data class DisponibilidadeDetalhe(
    val idDisponibilidade: Long,
    val idProfissional: Long,
    val profissionalNome: String,
    val data: String,
    val horaInicio: String,
    val horaFim: String,
    val disponivel: Boolean
)

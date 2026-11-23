package com.example.psiconnect.data.domain

data class ConsultaDetalhe(
    val idAgendamento: Long,
    val idPaciente: Long,
    val pacienteNome: String,
    val pacienteProntuario: String,
    val idProfissional: Long,
    val profissionalNome: String,
    val data: String,
    val horario: String,
    val status: String,
    val linkMeet: String?
)

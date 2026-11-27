package com.example.psiconnect.data.domain

import com.example.psiconnect.util.DataHoraUtils

enum class StatusHorario(val rotulo: String) {
    LIVRE("Livre"), RESERVADO("Reservado"), VENCIDO("Vencido"),
    OCUPADO("Ocupado"), INVALIDO("Inválido");

    companion object {
        fun classificar(horario: DisponibilidadeDetalhe, agora: Long): StatusHorario {
            val momento = DataHoraUtils.instante(horario.data, horario.horaInicio) ?: return INVALIDO
            return when {
                horario.disponivel && momento > agora -> LIVRE
                horario.disponivel -> VENCIDO
                momento > agora -> RESERVADO
                else -> OCUPADO
            }
        }
    }
}

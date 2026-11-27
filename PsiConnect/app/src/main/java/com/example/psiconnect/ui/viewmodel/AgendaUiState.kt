package com.example.psiconnect.ui.viewmodel

import com.example.psiconnect.data.domain.ConsultaDetalhe
import com.example.psiconnect.data.domain.DisponibilidadeDetalhe
import com.example.psiconnect.data.domain.StatusHorario
import com.example.psiconnect.data.domain.StatusConsulta
import com.example.psiconnect.util.DataHoraUtils

enum class AbaAgenda { AGENDA, HORARIOS, HISTORICO }

data class FiltrosAgenda(
    val aba: AbaAgenda = AbaAgenda.AGENDA,
    val status: String = "Todos",
    val data: String = ""
)

data class ConsultaAgendaItem(
    val consulta: ConsultaDetalhe,
    val futuro: Boolean,
    val iniciado: Boolean
)

data class HorarioAgendaItem(
    val horario: DisponibilidadeDetalhe,
    val status: StatusHorario
)

data class AgendaUiState(
    val filtros: FiltrosAgenda = FiltrosAgenda(),
    val statusOpcoes: List<String> = listOf("Todos", StatusConsulta.AGUARDANDO, StatusConsulta.DISPONIVEL),
    val consultas: List<ConsultaAgendaItem> = emptyList(),
    val horarios: List<HorarioAgendaItem> = emptyList()
)


internal fun montarAgenda(
    consultas: List<ConsultaDetalhe>,
    horarios: List<DisponibilidadeDetalhe>,
    filtros: FiltrosAgenda,
    agora: Long
): AgendaUiState {
    val finalizados = setOf(StatusConsulta.ATENDIDO, StatusConsulta.FALTA, StatusConsulta.CANCELADO)
    val historico = filtros.aba == AbaAgenda.HISTORICO
    val opcoes = when (filtros.aba) {
        AbaAgenda.HORARIOS -> listOf("Todos") + StatusHorario.entries.map { it.rotulo }
        AbaAgenda.HISTORICO -> listOf("Todos", StatusConsulta.ATENDIDO, StatusConsulta.FALTA, StatusConsulta.CANCELADO)
        AbaAgenda.AGENDA -> listOf("Todos", StatusConsulta.AGUARDANDO, StatusConsulta.DISPONIVEL)
    }

    val consultasVisiveis = if (filtros.aba == AbaAgenda.HORARIOS) emptyList() else consultas
        .filter { (it.status in finalizados) == historico &&
                (filtros.status == "Todos" || it.status == filtros.status) &&
                (filtros.data.isBlank() || it.data == filtros.data) }
        .let { lista ->
            if (historico) lista.sortedByDescending { DataHoraUtils.instante(it.data, it.horario) ?: Long.MIN_VALUE }
            else lista.sortedBy { DataHoraUtils.instante(it.data, it.horario) ?: Long.MAX_VALUE }
        }.map { consulta ->
            val momento = DataHoraUtils.instante(consulta.data, consulta.horario)
            ConsultaAgendaItem(consulta, momento != null && momento > agora, momento != null && momento <= agora)
        }

    val horariosVisiveis = if (filtros.aba != AbaAgenda.HORARIOS) emptyList() else horarios
        .map { HorarioAgendaItem(it, StatusHorario.classificar(it, agora)) }
        .filter { (filtros.data.isBlank() || it.horario.data == filtros.data) &&
                (filtros.status == "Todos" || it.status.rotulo == filtros.status) }
        .sortedBy { DataHoraUtils.instante(it.horario.data, it.horario.horaInicio) ?: Long.MAX_VALUE }
    return AgendaUiState(filtros, opcoes, consultasVisiveis, horariosVisiveis)
}

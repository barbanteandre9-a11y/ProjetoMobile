package com.example.psiconnect.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.psiconnect.data.domain.DisponibilidadeDetalhe
import com.example.psiconnect.data.repository.PsiConnectRepository
import com.example.psiconnect.data.session.SessionManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AgendamentoViewModel(
    private val repository: PsiConnectRepository
) : ViewModel() {

    var dataSelecionada by mutableStateOf("26/11/2026")
        private set

    var horarioSelecionado by mutableStateOf("")
        private set

    var erro by mutableStateOf<String?>(null)
        private set

    val horariosPadraoProfissional = listOf(
        "08:00",
        "09:00",
        "10:00",
        "11:00",
        "13:00",
        "14:00",
        "15:00",
        "16:00"
    )

    val disponibilidadesAbertas: StateFlow<List<DisponibilidadeDetalhe>> =
        repository.observarDisponibilidadesAbertas().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onDataChange(valor: String) {
        dataSelecionada = valor
        horarioSelecionado = ""
        erro = null
    }

    fun onHorarioChange(valor: String) {
        horarioSelecionado = valor
        erro = null
    }

    fun limpar() {
        horarioSelecionado = ""
        erro = null
    }

    fun confirmar(onSucesso: () -> Unit) {
        if (horarioSelecionado.isBlank()) {
            erro = "Selecione um horário."
            return
        }

        val sessao = SessionManager.sessaoAtual
        if (sessao == null) {
            erro = "Nenhum usuário logado."
            return
        }

        viewModelScope.launch {
            try {
                if (sessao.perfil.equals("Profissional", ignoreCase = true)) {
                    val hora = horarioSelecionado.split(":").firstOrNull()?.toIntOrNull() ?: 8
                    val horaFim = String.format("%02d:00", hora + 1)

                    repository.criarDisponibilidade(
                        idProfissional = sessao.id,
                        data = dataSelecionada.trim(),
                        horaInicio = horarioSelecionado.trim(),
                        horaFim = horaFim
                    )
                    limpar()
                    onSucesso()
                } else {
                    val abertas = disponibilidadesAbertas.value.ifEmpty {
                        repository.observarDisponibilidadesAbertas().first()
                    }
                    val disp = abertas.firstOrNull {
                        it.data == dataSelecionada.trim() &&
                                (it.horaInicio.startsWith(horarioSelecionado.trim()) ||
                                        horarioSelecionado.trim().startsWith(it.horaInicio) ||
                                        "${it.horaInicio} - ${it.horaFim}" == horarioSelecionado.trim())
                    } ?: abertas.firstOrNull {
                        it.horaInicio.startsWith(horarioSelecionado.trim()) ||
                                horarioSelecionado.trim().startsWith(it.horaInicio)
                    }

                    if (disp != null) {
                        repository.agendarConsulta(
                            idPaciente = sessao.id,
                            idDisponibilidade = disp.idDisponibilidade
                        )
                        limpar()
                        onSucesso()
                    } else {
                        erro = "Este horário não está disponível para esta data."
                    }
                }
            } catch (e: Exception) {
                erro = e.message ?: "Erro ao confirmar."
            }
        }
    }
}

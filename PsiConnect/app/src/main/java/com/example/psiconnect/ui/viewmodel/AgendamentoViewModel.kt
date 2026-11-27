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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import com.example.psiconnect.util.DataHoraUtils

class AgendamentoViewModel(
    private val repository: PsiConnectRepository
) : ViewModel() {

    var dataSelecionada by mutableStateOf("26/11/2026")
        private set

    var idDisponibilidadeSelecionada by mutableStateOf<Long?>(null)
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
        "16:00",
        "17:00",
        "18:00",
        "19:00",
        "20:00",
        "21:00"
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
        idDisponibilidadeSelecionada = null
        erro = null
    }

    fun onHorarioChange(valor: String) {
        horarioSelecionado = valor
        erro = null
    }

    // função para quando selecionar um horário de disponibilidade de um profissional que seja o mesmo do outro, não selecionar o outro, mas só o que você clicou.
    fun onDisponibilidadeChange(item: DisponibilidadeDetalhe) {
        idDisponibilidadeSelecionada = item.idDisponibilidade
        horarioSelecionado = item.horaInicio
        erro = null
    }

    fun limpar() {
        horarioSelecionado = ""
        idDisponibilidadeSelecionada = null
        erro = null
    }

    fun horarioFuturo(
        horario: String,
        data: String = dataSelecionada,
        agora: Long = System.currentTimeMillis()
    ): Boolean {
        return DataHoraUtils.horarioFuturo(data, horario, agora)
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

                    if(!horarioFuturo(horarioSelecionado)) {
                        erro = "Não é possível disponibilizar horários passados ou iguais ao horário atual."
                        return@launch
                    }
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
                    val idSelecionado = idDisponibilidadeSelecionada

                    if (idSelecionado == null) {
                        erro = "Selecione um profissional e um horário."
                        return@launch
                    }

                    val abertas = disponibilidadesAbertas.value.ifEmpty {
                        repository.observarDisponibilidadesAbertas().first()
                    }

                    val disp = abertas.firstOrNull {
                        it.idDisponibilidade == idSelecionado &&
                                it.data == dataSelecionada.trim() &&
                                it.disponivel
                    }

                    if (disp == null) {
                        erro = "Este horário não está mais disponível."
                        return@launch
                    }

                    repository.agendarConsulta(
                        idPaciente = sessao.id,
                        idDisponibilidade = disp.idDisponibilidade
                    )

                    limpar()
                    onSucesso()
                }
            } catch (e: Exception) {
                erro = e.message ?: "Erro ao confirmar."
            }
        }
    }

    fun atualizarHorariosAgenda() {
        viewModelScope.launch {
            try { repository.sincronizarHorarios() }
            catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (e: Exception) { erro = "Não foi possível atualizar os horários." }
        }
    }
}

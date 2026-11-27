package com.example.psiconnect.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.psiconnect.data.domain.ConsultaDetalhe
import com.example.psiconnect.data.domain.DisponibilidadeDetalhe
import com.example.psiconnect.data.repository.PsiConnectRepository
import com.example.psiconnect.data.session.SessionManager
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import com.example.psiconnect.util.DataHoraUtils

object AvisosAgenda {
    private val _mensagem = MutableStateFlow<String?>(null)
    val mensagem = _mensagem.asStateFlow()
    fun publicar(texto: String) { _mensagem.value = texto }
    fun consumir(texto: String) { _mensagem.compareAndSet(texto, null) }
    fun limpar() { _mensagem.value = null }
}

@OptIn(ExperimentalCoroutinesApi::class)
open class AgendaHomeViewModel(
    private val repository: PsiConnectRepository,
    private val perfil: String
) : ViewModel() {
    private val consultas: StateFlow<List<ConsultaDetalhe>> = snapshotFlow { SessionManager.sessaoAtual }
        .flatMapLatest { u ->
            if (u?.perfil != perfil) flowOf(emptyList())
            else if (perfil == "Aluno") repository.observarConsultasAluno(u.id)
            else repository.observarConsultasProfissional(u.id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val horarios: StateFlow<List<DisponibilidadeDetalhe>> = snapshotFlow { SessionManager.sessaoAtual }
        .flatMapLatest { u ->
            if (perfil == "Profissional" && u?.perfil == perfil)
                repository.observarDisponibilidadesProfissional(u.id)
            else flowOf(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val filtros = MutableStateFlow(FiltrosAgenda())
    private val agora = MutableStateFlow(System.currentTimeMillis())
    val uiState = combine(consultas, horarios, filtros, agora, ::montarAgenda)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AgendaUiState())

    fun selecionarAba(aba: AbaAgenda) {
        if (aba == AbaAgenda.HORARIOS && perfil != "Profissional") return
        filtros.value = FiltrosAgenda(aba = aba)
    }
    fun alterarFiltroStatus(status: String) { filtros.update { it.copy(status = status) } }
    fun alterarFiltroData(millis: Long) {
        filtros.update { it.copy(data = DataHoraUtils.formatarDataCalendario(millis)) }
    }
    fun limparFiltros() { filtros.update { FiltrosAgenda(aba = it.aba) } }

    // Executado apenas enquanto a tela esta ativa; cancelamento estruturado.
    suspend fun acompanharAgenda(): Unit = coroutineScope {
        launch {
            while (true) {
                agora.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
        while (true) {
            atualizar()
            delay(15000L)
        }
    }

    private val sincronizacao = Mutex()
    private val _ocupado = MutableStateFlow(false)
    val ocupado = _ocupado.asStateFlow()
    private val _erro = MutableStateFlow<String?>(null)
    val erro = _erro.asStateFlow()
    private val _erroAtualizacao = MutableStateFlow<String?>(null)
    val erroAtualizacao = _erroAtualizacao.asStateFlow()

    fun fecharErro() { _erro.value = null }
    private suspend fun atualizar() {
        if (_ocupado.value || SessionManager.sessaoAtual?.perfil != perfil || !sincronizacao.tryLock()) return
        try {
            repository.sincronizarConsultas()
            repository.sincronizarHorarios()
            _erroAtualizacao.value = null
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { _erroAtualizacao.value = "Não foi possível atualizar a agenda. Os dados podem estar desatualizados." }
        finally { sincronizacao.unlock() }
    }
    private fun executar(mensagem: String, acao: suspend () -> Unit) {
        if (!_ocupado.compareAndSet(false, true)) return
        _erro.value = null
        viewModelScope.launch {
            try {
                acao()
                AvisosAgenda.publicar(mensagem)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _erro.value = e.message ?: "Não foi possível concluir a operação." }
            finally { _ocupado.value = false }
            atualizar()
        }
    }
    fun cancelar(id: Long) = executar("Consulta cancelada com sucesso!") {
        repository.cancelarConsulta(id)
    }
    fun disponibilizarReuniao(idAgendamento: Long) = executar("Reunião liberada com sucesso!") {
        repository.disponibilizarReuniao(idAgendamento)
    }
    fun alterarStatus(idAgendamento: Long, novoStatus: String) = executar("Status atualizado com sucesso!") {
        repository.atualizarStatusConsulta(idAgendamento, novoStatus)
    }
    fun excluir(id: Long) = executar("Atendimento excluído com sucesso!") {
        repository.excluirConsulta(id)
    }
    fun deslogar() { filtros.value = FiltrosAgenda(); AvisosAgenda.limpar(); _erro.value = null; _erroAtualizacao.value = null; SessionManager.limparSessao() }
}

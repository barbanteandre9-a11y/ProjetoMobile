package com.example.psiconnect.ui.viewmodel

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.psiconnect.data.domain.ConsultaDetalhe
import com.example.psiconnect.data.repository.PsiConnectRepository
import com.example.psiconnect.data.session.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class AlunoHomeViewModel(
    private val repository: PsiConnectRepository
) : ViewModel() {

    val consultas: StateFlow<List<ConsultaDetalhe>> = snapshotFlow { SessionManager.sessaoAtual }
        .flatMapLatest { usuario ->
            if (usuario != null && usuario.perfil == "Aluno") {
                repository.observarConsultasAluno(usuario.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun deslogar() {
        SessionManager.limparSessao()
    }
}

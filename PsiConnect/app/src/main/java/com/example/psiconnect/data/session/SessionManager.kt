package com.example.psiconnect.data.session
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.psiconnect.data.domain.UsuarioSessao
object SessionManager {
    var sessaoAtual by mutableStateOf<UsuarioSessao?>(null)
        private set
    var accessToken by mutableStateOf<String?>(null)
        private set
    fun definirSessao(sessao: UsuarioSessao?, token: String? = null) {
        sessaoAtual = sessao
        if (token != null) {
            accessToken = token
        }
    }
    fun limparSessao() {
        sessaoAtual = null
        accessToken = null
    }
}
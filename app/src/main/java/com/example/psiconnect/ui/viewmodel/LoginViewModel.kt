package com.example.psiconnect.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.psiconnect.data.repository.PsiConnectRepository
import com.example.psiconnect.data.session.SessionManager
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: PsiConnectRepository
) : ViewModel() {

    var perfil by mutableStateOf("Aluno")
        private set

    var prontuario by mutableStateOf("")
        private set

    var senha by mutableStateOf("")
        private set

    var erroLogin by mutableStateOf<String?>(null)
        private set

    fun onPerfilChange(valor: String) {
        perfil = valor
        erroLogin = null
    }

    fun onProntuarioChange(valor: String) {
        prontuario = valor
        erroLogin = null
    }

    fun onSenhaChange(valor: String) {
        senha = valor
        erroLogin = null
    }

    fun limparCampos() {
        prontuario = ""
        senha = ""
        erroLogin = null
    }

    fun fazerLogin(onSucesso: (perfil: String) -> Unit) {
        if (prontuario.isBlank() || senha.isBlank()) {
            erroLogin = "Preencha o prontuário e a senha."
            return
        }

        viewModelScope.launch {
            try {
                val usuario = repository.autenticar(
                    prontuario = prontuario,
                    senha = senha,
                    perfil = perfil
                )

                if (usuario != null) {
                    SessionManager.definirSessao(usuario)
                    limparCampos()
                    onSucesso(usuario.perfil)
                } else {
                    erroLogin = "Prontuário ou senha inválidos para o perfil selecionado."
                }
            } catch (e: Exception) {
                erroLogin = "Erro na autenticação: ${e.message}"
            }
        }
    }
}

package com.example.psiconnect.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.psiconnect.data.repository.PsiConnectRepository
import kotlinx.coroutines.launch

class CadastroViewModel(
    private val repository: PsiConnectRepository
) : ViewModel() {

    var perfil by mutableStateOf("Aluno")
        private set

    var nome by mutableStateOf("")
        private set

    var prontuario by mutableStateOf("")
        private set

    var email by mutableStateOf("")
        private set

    var senha by mutableStateOf("")
        private set

    var confirmarSenha by mutableStateOf("")
        private set

    var erroCadastro by mutableStateOf<String?>(null)
        private set

    fun onPerfilChange(valor: String) {
        perfil = valor
        erroCadastro = null
    }

    fun onNomeChange(valor: String) {
        nome = valor
        erroCadastro = null
    }

    fun onProntuarioChange(valor: String) {
        prontuario = valor
        erroCadastro = null
    }

    fun onEmailChange(valor: String) {
        email = valor
        erroCadastro = null
    }

    fun onSenhaChange(valor: String) {
        senha = valor
        erroCadastro = null
    }

    fun onConfirmarSenhaChange(valor: String) {
        confirmarSenha = valor
        erroCadastro = null
    }

    fun limparCampos() {
        nome = ""
        prontuario = ""
        email = ""
        senha = ""
        confirmarSenha = ""
        erroCadastro = null
        perfil = "Aluno"
    }

    fun fazerCadastro(onSucesso: () -> Unit) {
        if (nome.isBlank() || prontuario.isBlank() || senha.isBlank()) {
            erroCadastro = "Preencha todos os campos obrigatórios."
            return
        }

        if (senha != confirmarSenha) {
            erroCadastro = "As senhas não coincidem."
            return
        }

        viewModelScope.launch {
            try {
                if (perfil.equals("Aluno", ignoreCase = true)) {
                    repository.cadastrarPaciente(
                        nome = nome,
                        prontuario = prontuario,
                        email = email,
                        senha = senha
                    )
                } else {
                    repository.cadastrarProfissional(
                        nome = nome,
                        prontuario = prontuario,
                        email = email,
                        senha = senha,
                        tipo = "PROFISSIONAL"
                    )
                }

                limparCampos()
                onSucesso()
            } catch (e: Exception) {
                erroCadastro = e.message ?: "Erro ao cadastrar usuário."
            }
        }
    }
}

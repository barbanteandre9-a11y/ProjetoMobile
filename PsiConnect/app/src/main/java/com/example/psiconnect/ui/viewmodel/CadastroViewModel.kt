package com.example.psiconnect.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class CadastroViewModel : ViewModel() {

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

    fun onNomeChange(valor: String) {
        nome = valor
    }

    fun onProntuarioChange(valor: String) {
        prontuario = valor
    }

    fun onEmailChange(valor: String) {
        email = valor
    }

    fun onSenhaChange(valor: String) {
        senha = valor
    }

    fun onConfirmarSenhaChange(valor: String) {
        confirmarSenha = valor
    }
}
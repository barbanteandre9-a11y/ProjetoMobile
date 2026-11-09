package com.example.psiconnect.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class LoginViewModel : ViewModel() {

    var perfil by mutableStateOf("Aluno")
        private set

    var prontuario by mutableStateOf("")
        private set

    var senha by mutableStateOf("")
        private set

    fun onPerfilChange(valor: String) {
        perfil = valor
    }

    fun onProntuarioChange(valor: String) {
        prontuario = valor
    }

    fun onSenhaChange(valor: String) {
        senha = valor
    }
}
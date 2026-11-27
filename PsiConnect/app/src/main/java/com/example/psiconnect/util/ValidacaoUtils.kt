package com.example.psiconnect.util

import android.util.Patterns

object ValidacaoUtils {

    fun filtrarNome(valor: String): String {
        return valor.filter {
            it.isLetter() ||
                    it == ' ' ||
                    it == '-' ||
                    it == '\'' ||
                    it == '’' ||
                    it == '.'
        }.take(150)
    }

    fun filtrarProntuario(valor: String): String {
        return valor.uppercase().filter {
            it in 'A'..'Z' || it in '0'..'9'
        }.take(50)
    }

    fun filtrarEmail(valor: String): String {
        return valor.filterNot {
            it.isWhitespace()
        }.take(150)
    }

    fun nomeValido(nome: String): Boolean {
        return nome.trim().length >= 3 &&
                nome.any { it.isLetter() } &&
                nome == filtrarNome(nome)
    }

    fun prontuarioValido(prontuario: String): Boolean {
        return prontuario.matches(
            Regex("[A-Z0-9]{1,50}")
        )
    }

    fun emailValido(email: String): Boolean {
        return email.length <= 150 &&
                Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun senhaValida(senha: String): Boolean {
        return senha.length >= 8 &&
                senha.any { it.isUpperCase() } &&
                senha.any { it.isLowerCase() } &&
                senha.any { it.isDigit() } &&
                senha.any { !it.isLetterOrDigit() && !it.isWhitespace() }
    }
}
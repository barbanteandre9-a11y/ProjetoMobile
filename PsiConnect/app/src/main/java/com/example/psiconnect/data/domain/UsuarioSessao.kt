package com.example.psiconnect.data.domain

data class UsuarioSessao(
    val id: Long,
    val nome: String,
    val prontuario: String,
    val perfil: String, // "Aluno" ou "Profissional"
    val email: String? = null
)

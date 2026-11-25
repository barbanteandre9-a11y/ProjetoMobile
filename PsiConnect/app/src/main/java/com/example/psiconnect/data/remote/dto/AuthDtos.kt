package com.example.psiconnect.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val prontuario: String,
    val senha: String,
    val perfil: String
)

data class UsuarioDto(
    val id: Long,
    val nome: String,
    val prontuario: String,
    val email: String,
    val perfil: String,
    val especialidade: String? = null
)

data class LoginResponse(
    @SerializedName("access_token")
    val accessToken: String,
    val usuario: UsuarioDto
)

data class CadastroRequest(
    val nome: String,
    val prontuario: String,
    val email: String,
    val senha: String,
    val perfil: String,
    val especialidade: String? = null
)

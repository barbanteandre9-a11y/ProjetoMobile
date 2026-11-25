package com.example.psiconnect.data.remote.dto

import com.google.gson.annotations.SerializedName

data class HorarioDto(
    val id: Long,
    @SerializedName("profissional_id")
    val profissionalId: Long,
    @SerializedName("profissional_nome")
    val profissionalNome: String? = null,
    val especialidade: String? = null,
    val data: String,
    val horario: String,
    val disponivel: Int = 1
)

data class NovoHorarioRequest(
    val data: String,
    val horario: String
)

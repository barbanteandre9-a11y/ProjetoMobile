package com.example.psiconnect.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ConsultaDto(
    val id: Long,
    @SerializedName("aluno_id")
    val alunoId: Long,
    @SerializedName("aluno_nome")
    val alunoNome: String? = null,
    @SerializedName("profissional_id")
    val profissionalId: Long,
    @SerializedName("profissional_nome")
    val profissionalNome: String? = null,
    @SerializedName("horario_id")
    val horarioId: Long? = null,
    val data: String,
    val horario: String,
    val status: String,
    @SerializedName("link_meet")
    val linkMeet: String? = null
)

data class NovaConsultaRequest(
    @SerializedName("horario_id")
    val horarioId: Long? = null,
    @SerializedName("profissional_id")
    val profissionalId: Long? = null,
    val data: String? = null,
    val horario: String? = null,
    @SerializedName("link_meet")
    val linkMeet: String? = null
)

data class AtualizarStatusRequest(
    val status: String,
    @SerializedName("link_meet")
    val linkMeet: String? = null
)

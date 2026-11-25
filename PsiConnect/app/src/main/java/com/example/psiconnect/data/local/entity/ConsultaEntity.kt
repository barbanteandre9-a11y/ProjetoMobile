package com.example.psiconnect.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "consulta")
data class ConsultaEntity(
    @PrimaryKey
    val id: Long,
    @ColumnInfo(name = "aluno_id")
    val alunoId: Long,
    @ColumnInfo(name = "aluno_nome")
    val alunoNome: String? = null,
    @ColumnInfo(name = "profissional_id")
    val profissionalId: Long,
    @ColumnInfo(name = "profissional_nome")
    val profissionalNome: String? = null,
    @ColumnInfo(name = "horario_id")
    val horarioId: Long? = null,
    val data: String,
    val horario: String,
    val status: String = "Aguardando", // 'Aguardando', 'Disponível', 'Atendido', 'Falta'
    @ColumnInfo(name = "link_meet")
    val linkMeet: String? = null
)

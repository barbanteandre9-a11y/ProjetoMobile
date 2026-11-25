package com.example.psiconnect.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "horario")
data class HorarioEntity(
    @PrimaryKey
    val id: Long,
    @ColumnInfo(name = "profissional_id")
    val profissionalId: Long,
    @ColumnInfo(name = "profissional_nome")
    val profissionalNome: String? = null,
    val especialidade: String? = null,
    val data: String,
    val horario: String,
    val disponivel: Int = 1 // 1 = livre, 0 = ocupado
)

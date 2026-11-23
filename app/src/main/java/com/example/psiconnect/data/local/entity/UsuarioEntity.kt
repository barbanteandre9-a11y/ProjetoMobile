package com.example.psiconnect.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "usuario",
    indices = [Index(value = ["prontuario"], unique = true)]
)
data class UsuarioEntity(
    @PrimaryKey
    val id: Long,
    val nome: String,
    val prontuario: String,
    val email: String,
    val senha: String = "",
    val perfil: String, // 'Aluno' ou 'Profissional'
    val especialidade: String? = null
)

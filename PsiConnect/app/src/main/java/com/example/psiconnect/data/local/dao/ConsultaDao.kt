package com.example.psiconnect.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.psiconnect.data.domain.ConsultaDetalhe
import com.example.psiconnect.data.local.entity.ConsultaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConsultaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun inserir(consulta: ConsultaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun inserirTodos(consultas: List<ConsultaEntity>): List<Long>

    @Query("SELECT * FROM consulta WHERE id = :id LIMIT 1")
    fun buscarPorId(id: Long): ConsultaEntity?

    @Query("""
        SELECT 
            c.id AS idAgendamento,
            c.aluno_id AS idPaciente,
            COALESCE(a.nome, c.aluno_nome, 'Aluno #' || c.aluno_id) AS pacienteNome,
            COALESCE(a.prontuario, '') AS pacienteProntuario,
            c.profissional_id AS idProfissional,
            COALESCE(p.nome, c.profissional_nome, 'Profissional #' || c.profissional_id) AS profissionalNome,
            c.data AS data,
            c.horario AS horario,
            c.status AS status,
            c.link_meet AS linkMeet
        FROM consulta c
        LEFT JOIN usuario a ON a.id = c.aluno_id
        LEFT JOIN usuario p ON p.id = c.profissional_id
        WHERE c.aluno_id = :alunoId
        ORDER BY c.data ASC, c.horario ASC
    """)
    fun listarPorAluno(alunoId: Long): Flow<List<ConsultaDetalhe>>

    @Query("""
        SELECT 
            c.id AS idAgendamento,
            c.aluno_id AS idPaciente,
            COALESCE(a.nome, c.aluno_nome, 'Aluno #' || c.aluno_id) AS pacienteNome,
            COALESCE(a.prontuario, '') AS pacienteProntuario,
            c.profissional_id AS idProfissional,
            COALESCE(p.nome, c.profissional_nome, 'Profissional #' || c.profissional_id) AS profissionalNome,
            c.data AS data,
            c.horario AS horario,
            c.status AS status,
            c.link_meet AS linkMeet
        FROM consulta c
        LEFT JOIN usuario a ON a.id = c.aluno_id
        LEFT JOIN usuario p ON p.id = c.profissional_id
        WHERE c.profissional_id = :profissionalId
        ORDER BY c.data ASC, c.horario ASC
    """)
    fun listarPorProfissional(profissionalId: Long): Flow<List<ConsultaDetalhe>>

    @Query("UPDATE consulta SET status = :status WHERE id = :id")
    fun atualizarStatus(id: Long, status: String): Int

    @Query("UPDATE consulta SET status = :status, link_meet = :linkMeet WHERE id = :id")
    fun atualizarStatusEMeet(id: Long, status: String, linkMeet: String): Int

    @Query("DELETE FROM consulta WHERE id = :id")
    fun deletarPorId(id: Long): Int

    @Query("DELETE FROM consulta")
    fun limpar(): Int

    @Query("DELETE FROM consulta WHERE aluno_id = :id")
    fun limparPorAluno(id: Long): Int

    @Query("DELETE FROM consulta WHERE profissional_id = :id")
    fun limparPorProfissional(id: Long): Int

    @Transaction
    fun substituirPorUsuario(id: Long, perfil: String, dados: List<ConsultaEntity>) {
        if (perfil == "Aluno") limparPorAluno(id) else limparPorProfissional(id)
        inserirTodos(dados)
    }
}

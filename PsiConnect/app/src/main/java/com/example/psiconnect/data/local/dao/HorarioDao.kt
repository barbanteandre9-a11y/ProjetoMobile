package com.example.psiconnect.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.psiconnect.data.domain.DisponibilidadeDetalhe
import com.example.psiconnect.data.local.entity.HorarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HorarioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun inserir(horario: HorarioEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun inserirTodos(horarios: List<HorarioEntity>): List<Long>

    @Query("SELECT * FROM horario WHERE id = :id LIMIT 1")
    fun buscarPorId(id: Long): HorarioEntity?

    @Query("""
        SELECT 
            h.id AS idDisponibilidade,
            h.profissional_id AS idProfissional,
            COALESCE(u.nome, h.profissional_nome, 'Profissional #' || h.profissional_id) AS profissionalNome,
            h.data AS data,
            h.horario AS horaInicio,
            '' AS horaFim,
            (h.disponivel == 1) AS disponivel
        FROM horario h
        LEFT JOIN usuario u ON u.id = h.profissional_id
        WHERE h.disponivel = 1
        ORDER BY h.data ASC, h.horario ASC
    """)

    fun listarDisponiveis(): Flow<List<DisponibilidadeDetalhe>>

    @Query("""
        SELECT 
            h.id AS idDisponibilidade,
            h.profissional_id AS idProfissional,
            COALESCE(u.nome, h.profissional_nome, 'Profissional #' || h.profissional_id) AS profissionalNome,
            h.data AS data,
            h.horario AS horaInicio,
            '' AS horaFim,
            (h.disponivel == 1) AS disponivel
        FROM horario h
        LEFT JOIN usuario u ON u.id = h.profissional_id
        WHERE h.profissional_id = :profissionalId
        ORDER BY h.data ASC, h.horario ASC
    """)
    fun listarPorProfissional(profissionalId: Long): Flow<List<DisponibilidadeDetalhe>>

    @Query("UPDATE horario SET disponivel = :disponivel WHERE id = :id")
    fun atualizarDisponibilidade(id: Long, disponivel: Int): Int

    @Query("DELETE FROM horario WHERE id = :id")
    fun deletarPorId(id: Long): Int

    @Query("DELETE FROM horario")
    fun limpar(): Int

    @Transaction
    fun substituirTodos(dados: List<HorarioEntity>) {
        limpar()
        inserirTodos(dados)
    }
}

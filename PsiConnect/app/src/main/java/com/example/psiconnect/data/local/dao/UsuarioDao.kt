package com.example.psiconnect.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.psiconnect.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun inserir(usuario: UsuarioEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun inserirTodos(usuarios: List<UsuarioEntity>): List<Long>

    @Query("SELECT * FROM usuario WHERE prontuario = :prontuario COLLATE NOCASE LIMIT 1")
    fun buscarPorProntuario(prontuario: String): UsuarioEntity?

    @Query("SELECT * FROM usuario WHERE prontuario = :prontuario AND senha = :senha AND perfil = :perfil LIMIT 1")
    fun autenticar(prontuario: String, senha: String, perfil: String): UsuarioEntity?

    @Query("SELECT * FROM usuario WHERE id = :id LIMIT 1")
    fun buscarPorId(id: Long): UsuarioEntity?

    @Query("SELECT * FROM usuario WHERE perfil = :perfil ORDER BY nome ASC")
    fun listarPorPerfil(perfil: String): Flow<List<UsuarioEntity>>

    @Query("SELECT COUNT(*) FROM usuario")
    fun contar(): Int

    @Query("DELETE FROM usuario WHERE id = :id")
    fun deletarPorId(id: Long): Int

    @Query("DELETE FROM usuario")
    fun limpar(): Int
}

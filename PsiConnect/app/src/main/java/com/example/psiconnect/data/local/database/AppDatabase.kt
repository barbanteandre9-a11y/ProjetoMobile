package com.example.psiconnect.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.psiconnect.data.local.dao.ConsultaDao
import com.example.psiconnect.data.local.dao.HorarioDao
import com.example.psiconnect.data.local.dao.UsuarioDao
import com.example.psiconnect.data.local.entity.ConsultaEntity
import com.example.psiconnect.data.local.entity.HorarioEntity
import com.example.psiconnect.data.local.entity.UsuarioEntity

@Database(
    entities = [
        UsuarioEntity::class,
        HorarioEntity::class,
        ConsultaEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun horarioDao(): HorarioDao
    abstract fun consultaDao(): ConsultaDao
}

package com.example.psiconnect.data.local.database

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile
    private var db: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return db ?: synchronized(this) {
            db ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "psiconnect_database"
            )
                .fallbackToDestructiveMigration()
                .build()
                .also { instance ->
                    db = instance
                }
        }
    }
}

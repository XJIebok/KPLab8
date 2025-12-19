package com.example.kplab8.data.db

import android.content.Context
import androidx.room.*
import com.example.kplab8.data.db.dao.*
import com.example.kplab8.data.db.entity.*

@Database(entities = [Patient::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun patientsDao(): PatientsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            // Реализация Singleton
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "my_database.db"          // имя файла БД
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
package com.example.kplab8.data.db.entity

import androidx.room.*

@Entity(tableName = "patients")
data class Patient(
    @PrimaryKey(autoGenerate = true) val id: Int = 0, // первичный ключ
    val name: String,
    val hospitalWard: Int,
    val photo: String?
)

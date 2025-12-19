package com.example.kplab8.data.db.dao

import androidx.room.*
import com.example.kplab8.data.db.entity.Patient

@Dao
interface PatientsDao{
    @Query("SELECT * FROM patients")
    suspend fun getAll(): List<Patient>
    @Query("SELECT * FROM patients WHERE id = :patientId LIMIT 1")
    suspend fun getPatientById(patientId: Int): Patient?

    @Insert
    suspend fun insertPatient(patient: Patient): Long

    @Update
    suspend fun updatePatient(patient: Patient)

    @Delete
    suspend fun deletePatient(patient: Patient)
}

package com.example.kplab8.data.repository

import com.example.kplab8.data.db.dao.*
import com.example.kplab8.data.db.entity.*

class PatientsRepository(private val dao: PatientsDao) {

    suspend fun insertPatient(patient: Patient): Long {
        return dao.insertPatient(patient)
    }
    suspend fun getAll(): List<Patient> {
        return dao.getAll()
    }

    suspend fun getPatientById(id: Int): Patient? {
        return dao.getPatientById(id)
    }
    suspend fun delete(patient: Patient) = dao.deletePatient(patient)
    suspend fun update(patient: Patient) = dao.updatePatient(patient)

//    suspend fun addPatient(patient: Patient) {
//        dao.insertPatient(patient)
//    }
}
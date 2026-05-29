package com.example.data

import kotlinx.coroutines.flow.Flow

class FitnessRepository(private val fitnessDao: FitnessDao) {
    val allLogs: Flow<List<FitnessLog>> = fitnessDao.getAllLogs()

    suspend fun getLogByDate(date: String): FitnessLog? {
        return fitnessDao.getLogByDate(date)
    }

    suspend fun insertLog(log: FitnessLog) {
        fitnessDao.insertLog(log)
    }

    suspend fun deleteLogById(id: Int) {
        fitnessDao.deleteLogById(id)
    }
}

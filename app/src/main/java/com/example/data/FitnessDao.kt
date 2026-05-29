package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FitnessDao {
    @Query("SELECT * FROM fitness_logs ORDER BY date DESC")
    fun getAllLogs(): Flow<List<FitnessLog>>

    @Query("SELECT * FROM fitness_logs WHERE date = :date LIMIT 1")
    suspend fun getLogByDate(date: String): FitnessLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: FitnessLog)

    @Query("DELETE FROM fitness_logs WHERE id = :id")
    suspend fun deleteLogById(id: Int)
}

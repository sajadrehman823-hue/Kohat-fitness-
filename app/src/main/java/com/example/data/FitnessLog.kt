package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fitness_logs")
data class FitnessLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,             // Format: YYYY-MM-DD
    val steps: Int,               // Number of daily steps
    val caloriesBurned: Int,      // Daily calories burned
    val weight: Double,           // Bodyweight in kg
    val waterIntakeMl: Int,       // Water consumed in milliliters
    val activeMinutes: Int        // Minutes of physical training
)

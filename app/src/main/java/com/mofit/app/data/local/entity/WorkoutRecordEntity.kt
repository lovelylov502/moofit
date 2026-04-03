package com.mofit.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_record")
data class WorkoutRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val exerciseType: String,
    val totalSets: Int,
    val totalReps: Int,
    val weightKg: Double,
    val durationSec: Int,
    val restSec: Int,
    val isManual: Boolean,
    val createdAt: Long
)

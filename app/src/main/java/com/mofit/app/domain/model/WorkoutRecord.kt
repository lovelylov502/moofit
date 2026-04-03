package com.mofit.app.domain.model

data class WorkoutRecord(
    val id: Long = 0,
    val date: String,
    val exerciseType: String,
    val totalSets: Int,
    val totalReps: Int,
    val weightKg: Double,
    val durationSec: Int,
    val restSec: Int,
    val isManual: Boolean,
    val createdAt: Long = System.currentTimeMillis(),
    val sets: List<SetRecord> = emptyList()
)

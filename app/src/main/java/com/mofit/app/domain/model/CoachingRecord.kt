package com.mofit.app.domain.model

data class CoachingRecord(
    val id: Long = 0,
    val date: String,
    val type: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

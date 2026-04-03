package com.mofit.app.domain.model

data class UserProfile(
    val gender: String,
    val height: Int,
    val weight: Int,
    val bodyType: String,
    val goal: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

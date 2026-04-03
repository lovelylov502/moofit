package com.mofit.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val gender: String,
    val height: Int,
    val weight: Int,
    val bodyType: String,
    val goal: String,
    val createdAt: Long,
    val updatedAt: Long
)

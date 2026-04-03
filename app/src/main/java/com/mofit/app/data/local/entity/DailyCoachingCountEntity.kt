package com.mofit.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_coaching_count")
data class DailyCoachingCountEntity(
    @PrimaryKey val date: String,
    val preCount: Int = 0,
    val postCount: Int = 0
)

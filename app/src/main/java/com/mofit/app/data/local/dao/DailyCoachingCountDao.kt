package com.mofit.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mofit.app.data.local.entity.DailyCoachingCountEntity

@Dao
interface DailyCoachingCountDao {

    @Query("SELECT * FROM daily_coaching_count WHERE date = :date")
    suspend fun getByDate(date: String): DailyCoachingCountEntity?

    @Upsert
    suspend fun upsert(count: DailyCoachingCountEntity)
}

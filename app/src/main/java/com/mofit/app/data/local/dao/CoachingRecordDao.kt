package com.mofit.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.mofit.app.data.local.entity.CoachingRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CoachingRecordDao {

    @Query("SELECT * FROM coaching_record ORDER BY createdAt DESC")
    fun getAll(): Flow<List<CoachingRecordEntity>>

    @Query("SELECT * FROM coaching_record WHERE date = :date ORDER BY createdAt DESC")
    fun getByDate(date: String): Flow<List<CoachingRecordEntity>>

    @Insert
    suspend fun insert(record: CoachingRecordEntity)
}

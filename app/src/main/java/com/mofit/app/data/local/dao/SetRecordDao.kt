package com.mofit.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.mofit.app.data.local.entity.SetRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SetRecordDao {

    @Query("SELECT * FROM set_record WHERE workoutId = :workoutId ORDER BY setNumber")
    fun getByWorkoutId(workoutId: Long): Flow<List<SetRecordEntity>>

    @Insert
    suspend fun insertAll(sets: List<SetRecordEntity>)

    @Query("DELETE FROM set_record WHERE workoutId = :workoutId")
    suspend fun deleteByWorkoutId(workoutId: Long)
}

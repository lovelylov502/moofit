package com.mofit.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mofit.app.data.local.entity.WorkoutRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutRecordDao {

    @Query("SELECT * FROM workout_record WHERE date = :date ORDER BY createdAt DESC")
    fun getByDate(date: String): Flow<List<WorkoutRecordEntity>>

    @Query("SELECT * FROM workout_record WHERE date >= date('now', '-' || :days || ' days') ORDER BY date DESC, createdAt DESC")
    fun getRecent(days: Int): Flow<List<WorkoutRecordEntity>>

    @Query("SELECT * FROM workout_record WHERE id = :id")
    fun getById(id: Long): Flow<WorkoutRecordEntity?>

    @Query("SELECT * FROM workout_record ORDER BY date DESC, createdAt DESC")
    fun getAll(): Flow<List<WorkoutRecordEntity>>

    @Query("SELECT DISTINCT date FROM workout_record WHERE date LIKE :yearMonth || '%'")
    fun getWorkoutDatesByMonth(yearMonth: String): Flow<List<String>>

    @Insert
    suspend fun insert(record: WorkoutRecordEntity): Long

    @Update
    suspend fun update(record: WorkoutRecordEntity)

    @Query("DELETE FROM workout_record WHERE id = :id")
    suspend fun delete(id: Long)
}

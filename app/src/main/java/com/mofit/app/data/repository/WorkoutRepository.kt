package com.mofit.app.data.repository

import androidx.room.withTransaction
import com.mofit.app.data.local.dao.SetRecordDao
import com.mofit.app.data.local.dao.WorkoutRecordDao
import com.mofit.app.data.local.entity.SetRecordEntity
import com.mofit.app.data.local.entity.WorkoutRecordEntity
import com.mofit.app.data.local.MofitDatabase
import com.mofit.app.domain.model.SetRecord
import com.mofit.app.domain.model.WorkoutRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface WorkoutRepository {
    fun getById(id: Long): Flow<WorkoutRecord?>
    fun getByDate(date: String): Flow<List<WorkoutRecord>>
    fun getAll(): Flow<List<WorkoutRecord>>
    fun getRecent(days: Int): Flow<List<WorkoutRecord>>
    suspend fun save(record: WorkoutRecord): Long
    suspend fun delete(id: Long)
    fun getTotalWorkoutDays(): Flow<Int>
    fun getAverageVolume(): Flow<Double>
    fun getWorkoutDatesByMonth(yearMonth: String): Flow<List<String>>
}

@Singleton
class WorkoutRepositoryImpl @Inject constructor(
    private val database: MofitDatabase,
    private val workoutDao: WorkoutRecordDao,
    private val setDao: SetRecordDao
) : WorkoutRepository {

    override fun getById(id: Long): Flow<WorkoutRecord?> =
        combine(
            workoutDao.getById(id),
            setDao.getByWorkoutId(id)
        ) { entity, setEntities ->
            entity?.toDomain()?.copy(
                sets = setEntities.map { it.toDomain() }
            )
        }

    override fun getByDate(date: String): Flow<List<WorkoutRecord>> =
        workoutDao.getByDate(date).map { list -> list.map { it.toDomain() } }

    override fun getAll(): Flow<List<WorkoutRecord>> =
        workoutDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun getRecent(days: Int): Flow<List<WorkoutRecord>> =
        workoutDao.getRecent(days).map { list -> list.map { it.toDomain() } }

    override suspend fun save(record: WorkoutRecord): Long {
        return database.withTransaction {
            val workoutId = workoutDao.insert(record.toEntity())
            if (record.sets.isNotEmpty()) {
                setDao.insertAll(record.sets.map { it.toEntity(workoutId) })
            }
            workoutId
        }
    }

    override suspend fun delete(id: Long) {
        workoutDao.delete(id)
    }

    override fun getTotalWorkoutDays(): Flow<Int> =
        workoutDao.getAll().map { list -> list.map { it.date }.distinct().size }

    override fun getAverageVolume(): Flow<Double> =
        workoutDao.getAll().map { list ->
            if (list.isEmpty()) 0.0
            else list.sumOf { it.totalReps * it.weightKg } / list.size
        }

    override fun getWorkoutDatesByMonth(yearMonth: String): Flow<List<String>> =
        workoutDao.getWorkoutDatesByMonth(yearMonth)

    private fun WorkoutRecordEntity.toDomain() = WorkoutRecord(
        id = id,
        date = date,
        exerciseType = exerciseType,
        totalSets = totalSets,
        totalReps = totalReps,
        weightKg = weightKg,
        durationSec = durationSec,
        restSec = restSec,
        isManual = isManual,
        createdAt = createdAt
    )

    private fun WorkoutRecord.toEntity() = WorkoutRecordEntity(
        id = if (id == 0L) 0 else id,
        date = date,
        exerciseType = exerciseType,
        totalSets = totalSets,
        totalReps = totalReps,
        weightKg = weightKg,
        durationSec = durationSec,
        restSec = restSec,
        isManual = isManual,
        createdAt = createdAt
    )

    private fun SetRecordEntity.toDomain() = SetRecord(
        setNumber = setNumber,
        reps = reps,
        durationSec = durationSec,
        restSec = restSec
    )

    private fun SetRecord.toEntity(workoutId: Long) = SetRecordEntity(
        workoutId = workoutId,
        setNumber = setNumber,
        reps = reps,
        durationSec = durationSec,
        restSec = restSec
    )
}

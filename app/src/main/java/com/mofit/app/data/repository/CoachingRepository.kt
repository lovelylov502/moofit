package com.mofit.app.data.repository

import com.mofit.app.data.local.dao.CoachingRecordDao
import com.mofit.app.data.local.dao.DailyCoachingCountDao
import com.mofit.app.data.local.entity.CoachingRecordEntity
import com.mofit.app.data.local.entity.DailyCoachingCountEntity
import com.mofit.app.domain.model.CoachingRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface CoachingRepository {
    fun getAll(): Flow<List<CoachingRecord>>
    suspend fun save(record: CoachingRecord)
    suspend fun canRequestCoaching(date: String, type: String): Boolean
}

@Singleton
class CoachingRepositoryImpl @Inject constructor(
    private val coachingDao: CoachingRecordDao,
    private val countDao: DailyCoachingCountDao
) : CoachingRepository {

    override fun getAll(): Flow<List<CoachingRecord>> =
        coachingDao.getAll().map { list -> list.map { it.toDomain() } }

    override suspend fun save(record: CoachingRecord) {
        coachingDao.insert(record.toEntity())
        val date = record.date
        val current = countDao.getByDate(date) ?: DailyCoachingCountEntity(date = date)
        val updated = when (record.type) {
            "pre" -> current.copy(preCount = current.preCount + 1)
            "post" -> current.copy(postCount = current.postCount + 1)
            else -> current
        }
        countDao.upsert(updated)
    }

    override suspend fun canRequestCoaching(date: String, type: String): Boolean {
        val count = countDao.getByDate(date) ?: return true
        return when (type) {
            "pre" -> count.preCount < 1
            "post" -> count.postCount < 1
            else -> false
        }
    }

    private fun CoachingRecordEntity.toDomain() = CoachingRecord(
        id = id,
        date = date,
        type = type,
        content = content,
        createdAt = createdAt
    )

    private fun CoachingRecord.toEntity() = CoachingRecordEntity(
        date = date,
        type = type,
        content = content,
        createdAt = createdAt
    )
}

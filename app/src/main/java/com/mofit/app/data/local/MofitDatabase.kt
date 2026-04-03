package com.mofit.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mofit.app.data.local.dao.CoachingRecordDao
import com.mofit.app.data.local.dao.DailyCoachingCountDao
import com.mofit.app.data.local.dao.SetRecordDao
import com.mofit.app.data.local.dao.UserProfileDao
import com.mofit.app.data.local.dao.WorkoutRecordDao
import com.mofit.app.data.local.entity.CoachingRecordEntity
import com.mofit.app.data.local.entity.DailyCoachingCountEntity
import com.mofit.app.data.local.entity.SetRecordEntity
import com.mofit.app.data.local.entity.UserProfileEntity
import com.mofit.app.data.local.entity.WorkoutRecordEntity

@Database(
    entities = [
        UserProfileEntity::class,
        WorkoutRecordEntity::class,
        SetRecordEntity::class,
        CoachingRecordEntity::class,
        DailyCoachingCountEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MofitDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun workoutRecordDao(): WorkoutRecordDao
    abstract fun setRecordDao(): SetRecordDao
    abstract fun coachingRecordDao(): CoachingRecordDao
    abstract fun dailyCoachingCountDao(): DailyCoachingCountDao
}

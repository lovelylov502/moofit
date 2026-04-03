package com.mofit.app.di

import android.content.Context
import androidx.room.Room
import com.mofit.app.data.local.MofitDatabase
import com.mofit.app.data.local.dao.CoachingRecordDao
import com.mofit.app.data.local.dao.DailyCoachingCountDao
import com.mofit.app.data.local.dao.SetRecordDao
import com.mofit.app.data.local.dao.UserProfileDao
import com.mofit.app.data.local.dao.WorkoutRecordDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MofitDatabase =
        Room.databaseBuilder(context, MofitDatabase::class.java, "mofit.db")
            .build()

    @Provides
    fun provideUserProfileDao(db: MofitDatabase): UserProfileDao = db.userProfileDao()

    @Provides
    fun provideWorkoutRecordDao(db: MofitDatabase): WorkoutRecordDao = db.workoutRecordDao()

    @Provides
    fun provideSetRecordDao(db: MofitDatabase): SetRecordDao = db.setRecordDao()

    @Provides
    fun provideCoachingRecordDao(db: MofitDatabase): CoachingRecordDao = db.coachingRecordDao()

    @Provides
    fun provideDailyCoachingCountDao(db: MofitDatabase): DailyCoachingCountDao = db.dailyCoachingCountDao()
}

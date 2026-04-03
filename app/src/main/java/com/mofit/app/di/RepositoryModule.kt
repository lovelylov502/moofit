package com.mofit.app.di

import com.mofit.app.data.repository.CoachingRepository
import com.mofit.app.data.repository.CoachingRepositoryImpl
import com.mofit.app.data.repository.UserRepository
import com.mofit.app.data.repository.UserRepositoryImpl
import com.mofit.app.data.repository.WorkoutRepository
import com.mofit.app.data.repository.WorkoutRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    abstract fun bindWorkoutRepository(impl: WorkoutRepositoryImpl): WorkoutRepository

    @Binds
    abstract fun bindCoachingRepository(impl: CoachingRepositoryImpl): CoachingRepository
}

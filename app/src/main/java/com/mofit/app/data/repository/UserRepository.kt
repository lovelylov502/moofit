package com.mofit.app.data.repository

import com.mofit.app.data.local.dao.UserProfileDao
import com.mofit.app.data.local.entity.UserProfileEntity
import com.mofit.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface UserRepository {
    fun getProfile(): Flow<UserProfile?>
    suspend fun saveProfile(profile: UserProfile)
    suspend fun hasProfile(): Boolean
}

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val dao: UserProfileDao
) : UserRepository {

    override fun getProfile(): Flow<UserProfile?> =
        dao.getProfile().map { it?.toDomain() }

    override suspend fun saveProfile(profile: UserProfile) {
        dao.upsert(profile.toEntity())
    }

    override suspend fun hasProfile(): Boolean = dao.exists()

    private fun UserProfileEntity.toDomain() = UserProfile(
        gender = gender,
        height = height,
        weight = weight,
        bodyType = bodyType,
        goal = goal,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun UserProfile.toEntity() = UserProfileEntity(
        id = 1,
        gender = gender,
        height = height,
        weight = weight,
        bodyType = bodyType,
        goal = goal,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

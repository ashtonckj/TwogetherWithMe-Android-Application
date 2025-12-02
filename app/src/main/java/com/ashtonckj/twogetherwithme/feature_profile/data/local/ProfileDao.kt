package com.ashtonckj.twogetherwithme.feature_profile.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity)

    @Update
    suspend fun updateProfile(profile: ProfileEntity)

    @Delete
    suspend fun deleteProfile(profile: ProfileEntity)

    @Query("SELECT * FROM profiles WHERE phone = :phone")
    suspend fun getProfile(phone: String): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE phone = :phone")
    fun getProfileFlow(phone: String): Flow<ProfileEntity?>

    @Query("SELECT * FROM profiles")
    fun getAllProfiles(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingSync(): List<ProfileEntity>

    @Query("UPDATE profiles SET syncStatus = 'SYNCED' WHERE phone = :phone")
    suspend fun markAsSynced(phone: String)

    @Query("DELETE FROM profiles WHERE phone = :phone")
    suspend fun deleteByPhone(phone: String)
}
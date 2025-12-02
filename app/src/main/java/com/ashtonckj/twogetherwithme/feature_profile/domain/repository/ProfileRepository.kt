package com.ashtonckj.twogetherwithme.feature_profile.domain.repository

import com.ashtonckj.twogetherwithme.feature_profile.domain.model.AuthResult
import com.ashtonckj.twogetherwithme.feature_profile.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    // Session Management
    fun getCurrentPhoneNumber(): String?

    fun getLinkedPhoneNumber(): String?

    fun updateSessionAfterLogin(phone: String, userType: String)

    fun clearSession()

    // Profile CRUD
    suspend fun createProfile(profile: UserProfile): AuthResult

    suspend fun getProfile(phone: String): UserProfile?

    fun getProfileFlow(phone: String): Flow<UserProfile?>

    suspend fun updateProfile(profile: UserProfile): AuthResult

    suspend fun deleteProfile(phone: String): AuthResult

    // Authentication
    suspend fun login(phone: String, password: String): AuthResult

    suspend fun changePassword(
        phone: String,
        oldPassword: String,
        newPassword: String
    ): AuthResult

    suspend fun resetPassword(phone: String, newPassword: String): AuthResult

    // Profile Image
    suspend fun updateProfileImage(phone: String, imageKey: String): AuthResult

    suspend fun getProfileImageKey(phone: String): String

    // Linked Account
    suspend fun linkAccount(phone: String, linkedPhone: String): AuthResult

    suspend fun unlinkAccount(phone: String): AuthResult

    suspend fun getLinkedAccountStatus(phone: String): Pair<Boolean, String?>

    // IC and Demographics
    suspend fun saveIC(phone: String, icNumber: String): AuthResult

    suspend fun calculateAgeAndGender(phone: String, icNumber: String): Pair<Int, String>?

    // Network
    fun isNetworkAvailable(): Boolean

    // Email OTP (Future Implementation)
    suspend fun sendEmailOTP(email: String): AuthResult

    suspend fun verifyEmailOTP(email: String, otp: String): AuthResult
}
package com.ashtonckj.twogetherwithme.feature_profile.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.ashtonckj.twogetherwithme.core.utils.SessionManager
import com.ashtonckj.twogetherwithme.feature_profile.data.local.ProfileDao
import com.ashtonckj.twogetherwithme.feature_profile.data.mapper.toDomain
import com.ashtonckj.twogetherwithme.feature_profile.data.mapper.toDto
import com.ashtonckj.twogetherwithme.feature_profile.data.mapper.toEntity
import com.ashtonckj.twogetherwithme.feature_profile.data.remote.ProfileDto
import com.ashtonckj.twogetherwithme.feature_profile.domain.model.AuthResult
import com.ashtonckj.twogetherwithme.feature_profile.domain.model.UserProfile
import com.ashtonckj.twogetherwithme.feature_profile.domain.repository.ProfileRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val profileDao: ProfileDao,
    private val firestore: FirebaseFirestore,
    private val sessionManager: SessionManager,
    @ApplicationContext private val context: Context
) : ProfileRepository {
    
    // Session Management
    override fun getCurrentPhoneNumber(): String? {
        return sessionManager.getCurrentPhoneNumber()
    }

    override fun getLinkedPhoneNumber(): String? {
        return sessionManager.getLinkedPhoneNumber()
    }

    override fun updateSessionAfterLogin(phone: String, userType: String) {
        sessionManager.saveUserSession(phone, userType)
    }

    override fun clearSession() {
        sessionManager.clearSession()
    }

    // Profile CRUD
    override suspend fun createProfile(profile: UserProfile): AuthResult {
        return try {
            val hashedProfile = profile.copy(
                passwordHash = hashPassword(profile.passwordHash),
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            profileDao.insertProfile(hashedProfile.toEntity())

            if (isNetworkAvailable()) {
                firestore.collection("users")
                    .document(profile.phone)
                    .collection("profile")
                    .document("info")
                    .set(hashedProfile.toDto())
                    .await()

                profileDao.markAsSynced(profile.phone)
            }

            Log.d("ProfileRepository", "Profile created: ${profile.phone}")
            AuthResult.Success
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Error creating profile", e)
            AuthResult.Error(e.message ?: "Failed to create profile")
        }
    }

    override suspend fun getProfile(phone: String): UserProfile? {
        return try {
            val localProfile = profileDao.getProfile(phone)?.toDomain()

            if (localProfile == null && isNetworkAvailable()) {
                val snapshot = firestore.collection("users")
                    .document(phone)
                    .collection("profile")
                    .document("info")
                    .get()
                    .await()

                if (snapshot.exists()) {
                    val dto = snapshot.toObject(ProfileDto::class.java)
                    val profile = dto?.toDomain()

                    profile?.let {
                        profileDao.insertProfile(it.toEntity())
                    }
                    return profile
                }
            }

            localProfile
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Error getting profile", e)
            null
        }
    }

    override fun getProfileFlow(phone: String): Flow<UserProfile?> {
        return profileDao.getProfileFlow(phone).map { it?.toDomain() }
    }

    override suspend fun updateProfile(profile: UserProfile): AuthResult {
        return try {
            val updatedProfile = profile.copy(updatedAt = System.currentTimeMillis())

            profileDao.updateProfile(updatedProfile.toEntity(syncStatus = "PENDING_UPDATE"))

            if (isNetworkAvailable()) {
                firestore.collection("users")
                    .document(profile.phone)
                    .collection("profile")
                    .document("info")
                    .set(updatedProfile.toDto(), SetOptions.merge())
                    .await()

                profileDao.markAsSynced(profile.phone)
            }

            Log.d("ProfileRepository", "Profile updated: ${profile.phone}")
            AuthResult.Success
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Error updating profile", e)
            AuthResult.Error(e.message ?: "Failed to update profile")
        }
    }

    override suspend fun deleteProfile(phone: String): AuthResult {
        return try {
            profileDao.deleteByPhone(phone)

            if (isNetworkAvailable()) {
                firestore.collection("users")
                    .document(phone)
                    .collection("profile")
                    .document("info")
                    .delete()
                    .await()

                firestore.collection("users")
                    .document(phone)
                    .delete()
                    .await()
            }

            // Clear session after deleting profile
            sessionManager.clearSession()

            Log.d("ProfileRepository", "Profile deleted: $phone")
            AuthResult.Success
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Error deleting profile", e)
            AuthResult.Error(e.message ?: "Failed to delete profile")
        }
    }

    // Authentication
    override suspend fun login(phone: String, password: String): AuthResult {
        return try {
            val profile = getProfile(phone)

            if (profile == null) {
                return AuthResult.Error("User not found")
            }

            val hashedInput = hashPassword(password)
            if (hashedInput != profile.passwordHash) {
                return AuthResult.Error("Invalid phone or password")
            }

            // Update session after successful login
            sessionManager.saveUserSession(phone, profile.userType.name)

            // Update linked account in session if exists
            if (profile.linkedAccountPhone.isNotEmpty()) {
                val linkedProfile = getProfile(profile.linkedAccountPhone)
                linkedProfile?.let {
                    sessionManager.updateLinkedAccount(
                        linkedPhone = it.phone,
                        linkedUserType = it.userType.name
                    )
                }
            }

            Log.d("ProfileRepository", "Login successful: $phone")
            AuthResult.Success
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Error during login", e)
            AuthResult.Error(e.message ?: "Login failed")
        }
    }

    override suspend fun changePassword(
        phone: String,
        oldPassword: String,
        newPassword: String
    ): AuthResult {
        return try {
            val profile = getProfile(phone) ?: return AuthResult.Error("User not found")

            if (hashPassword(oldPassword) != profile.passwordHash) {
                return AuthResult.Error("Current password is incorrect")
            }

            if (!isPasswordSecure(newPassword)) {
                return AuthResult.Error("Password does not meet security requirements")
            }

            val updatedProfile = profile.copy(
                passwordHash = hashPassword(newPassword),
                updatedAt = System.currentTimeMillis()
            )

            updateProfile(updatedProfile)
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Error changing password", e)
            AuthResult.Error(e.message ?: "Failed to change password")
        }
    }

    override suspend fun resetPassword(phone: String, newPassword: String): AuthResult {
        return try {
            val profile = getProfile(phone) ?: return AuthResult.Error("User not found")

            if (!isPasswordSecure(newPassword)) {
                return AuthResult.Error("Password does not meet security requirements")
            }

            val updatedProfile = profile.copy(
                passwordHash = hashPassword(newPassword),
                updatedAt = System.currentTimeMillis()
            )

            updateProfile(updatedProfile)
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Error resetting password", e)
            AuthResult.Error(e.message ?: "Failed to reset password")
        }
    }

    // Profile Image
    override suspend fun updateProfileImage(phone: String, imageKey: String): AuthResult {
        return try {
            val profile = getProfile(phone) ?: return AuthResult.Error("User not found")
            val updatedProfile = profile.copy(
                profileImageKey = imageKey,
                updatedAt = System.currentTimeMillis()
            )
            updateProfile(updatedProfile)
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Error updating profile image", e)
            AuthResult.Error(e.message ?: "Failed to update profile image")
        }
    }

    override suspend fun getProfileImageKey(phone: String): String {
        return getProfile(phone)?.profileImageKey ?: "default"
    }

    // Linked Account (Repository handles SessionManager updates)
    override suspend fun linkAccount(phone: String, linkedPhone: String): AuthResult {
        return try {
            val profile = getProfile(phone) ?: return AuthResult.Error("User not found")
            val linkedProfile = getProfile(linkedPhone) ?: return AuthResult.Error("Linked account not found")

            // Update both profiles
            updateProfile(profile.copy(linkedAccountPhone = linkedPhone))
            updateProfile(linkedProfile.copy(linkedAccountPhone = phone))

            // Update session - Repository responsibility!
            sessionManager.updateLinkedAccount(
                linkedPhone = linkedPhone,
                linkedUserType = linkedProfile.userType.name
            )

            Log.d("ProfileRepository", "Accounts linked: $phone <-> $linkedPhone")
            AuthResult.Success
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Error linking accounts", e)
            AuthResult.Error(e.message ?: "Failed to link accounts")
        }
    }

    override suspend fun unlinkAccount(phone: String): AuthResult {
        return try {
            val profile = getProfile(phone) ?: return AuthResult.Error("User not found")

            if (profile.linkedAccountPhone.isNotEmpty()) {
                val linkedProfile = getProfile(profile.linkedAccountPhone)
                linkedProfile?.let {
                    updateProfile(it.copy(linkedAccountPhone = ""))
                }
            }

            updateProfile(profile.copy(linkedAccountPhone = ""))

            // Clear from session - Repository responsibility!
            sessionManager.clearLinkedAccount()

            Log.d("ProfileRepository", "Account unlinked: $phone")
            AuthResult.Success
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Error unlinking account", e)
            AuthResult.Error(e.message ?: "Failed to unlink account")
        }
    }

    override suspend fun getLinkedAccountStatus(phone: String): Pair<Boolean, String?> {
        return try {
            val profile = getProfile(phone)
            val linkedPhone = profile?.linkedAccountPhone

            if (linkedPhone.isNullOrEmpty()) {
                return Pair(false, null)
            }

            val linkedProfile = getProfile(linkedPhone)
            val isMutual = linkedProfile?.linkedAccountPhone == phone

            Pair(isMutual, linkedPhone)
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Error checking linked account status", e)
            Pair(false, null)
        }
    }

    // IC and Demographics
    override suspend fun saveIC(phone: String, icNumber: String): AuthResult {
        return try {
            val profile = getProfile(phone) ?: return AuthResult.Error("User not found")

            val (age, gender) = calculateAgeAndGender(phone, icNumber)
                ?: return AuthResult.Error("Invalid IC number")

            val updatedProfile = profile.copy(
                icNum = icNumber,
                age = age,
                gender = gender,
                updatedAt = System.currentTimeMillis()
            )

            updateProfile(updatedProfile)
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Error saving IC", e)
            AuthResult.Error(e.message ?: "Failed to save IC")
        }
    }

    override suspend fun calculateAgeAndGender(phone: String, icNumber: String): Pair<Int, String>? {
        return try {
            val cleanIC = icNumber.replace("-", "")
            if (cleanIC.length < 12) return null

            val yearPart = cleanIC.substring(0, 2).toInt()
            val monthPart = cleanIC.substring(2, 4).toInt()
            val dayPart = cleanIC.substring(4, 6).toInt()

            val currentYear = Calendar.getInstance().get(Calendar.YEAR) % 100
            val century = if (yearPart <= currentYear) 2000 else 1900
            val birthYear = century + yearPart

            val today = Calendar.getInstance()
            val birthDate = Calendar.getInstance().apply {
                set(birthYear, monthPart - 1, dayPart)
            }

            var age = today.get(Calendar.YEAR) - birthDate.get(Calendar.YEAR)
            if (today.get(Calendar.DAY_OF_YEAR) < birthDate.get(Calendar.DAY_OF_YEAR)) {
                age -= 1
            }

            val genderDigit = cleanIC[11].toString().toIntOrNull() ?: 0
            val gender = if (genderDigit % 2 == 0) "Female" else "Male"

            Pair(age, gender)
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Error calculating age and gender", e)
            null
        }
    }

    // Network
    override fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    // Email OTP (stubs)
    override suspend fun sendEmailOTP(email: String): AuthResult {
        Log.d("ProfileRepository", "sendEmailOTP called for: $email (not yet implemented)")
        return AuthResult.Error("Email OTP not yet implemented")
    }

    override suspend fun verifyEmailOTP(email: String, otp: String): AuthResult {
        Log.d("ProfileRepository", "verifyEmailOTP called for: $email (not yet implemented)")
        return AuthResult.Error("Email OTP verification not yet implemented")
    }

    // Helper Functions
    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun isPasswordSecure(password: String): Boolean {
        val passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@\$!%*?&])[A-Za-z\\d@\$!%*?&]{8,}$"
        return Regex(passwordPattern).matches(password)
    }
}
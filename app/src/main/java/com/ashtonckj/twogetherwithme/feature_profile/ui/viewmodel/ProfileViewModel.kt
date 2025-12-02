package com.ashtonckj.twogetherwithme.feature_profile.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashtonckj.twogetherwithme.core.ui.theme.UserType
import com.ashtonckj.twogetherwithme.feature_profile.domain.model.AuthResult
import com.ashtonckj.twogetherwithme.feature_profile.domain.model.UserProfile
import com.ashtonckj.twogetherwithme.feature_profile.domain.repository.ProfileRepository
import com.ashtonckj.twogetherwithme.feature_profile.ui.uistate.ProfileScreenUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.security.MessageDigest
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileScreenUiState())
    val uiState: StateFlow<ProfileScreenUiState> = _uiState.asStateFlow()

    // Profile Management
    fun loadProfile(phone: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val profile = repository.getProfile(phone)
                _uiState.value = _uiState.value.copy(
                    currentProfile = profile,
                    isLoading = false,
                    error = if (profile == null) "Profile not found" else null
                )

                if (profile != null) {
                    loadLinkedAccountStatus(phone)
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error loading profile", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load profile: ${e.message}"
                )
            }
        }
    }

    fun loadCurrentUserProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val phone = repository.getCurrentPhoneNumber()
                if (phone != null) {
                    loadProfile(phone)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "No user logged in"
                    )
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error loading current user profile", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load profile: ${e.message}"
                )
            }
        }
    }

    fun createProfile(
        phone: String,
        password: String,
        userType: UserType,
        name: String = "",
        email: String = ""
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val profile = UserProfile(
                    phone = phone,
                    email = email,
                    name = name,
                    passwordHash = password,
                    userType = userType
                )

                when (val result = repository.createProfile(profile)) {
                    is AuthResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            currentProfile = profile,
                            isLoading = false,
                            successMessage = "Profile created successfully"
                        )
                    }
                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error creating profile", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to create profile: ${e.message}"
                )
            }
        }
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                when (val result = repository.updateProfile(profile)) {
                    is AuthResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            currentProfile = profile,
                            isLoading = false,
                            successMessage = "Profile updated successfully"
                        )
                    }
                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error updating profile", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to update profile: ${e.message}"
                )
            }
        }
    }

    fun deleteProfile(phone: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                when (val result = repository.deleteProfile(phone)) {
                    is AuthResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            currentProfile = null,
                            isLoading = false,
                            isLoggedIn = false,
                            successMessage = "Profile deleted successfully"
                        )
                    }
                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error deleting profile", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to delete profile: ${e.message}"
                )
            }
        }
    }

    // Authentication
    fun login(phone: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                when (val result = repository.login(phone, password)) {
                    is AuthResult.Success -> {
                        val profile = repository.getProfile(phone)
                        _uiState.value = _uiState.value.copy(
                            currentProfile = profile,
                            isLoading = false,
                            isLoggedIn = true,
                            successMessage = "Login successful"
                        )
                    }
                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error during login", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Login failed: ${e.message}"
                )
            }
        }
    }

    fun logout() {
        repository.clearSession()
        _uiState.value = ProfileScreenUiState()
    }

    fun changePassword(phone: String, oldPassword: String, newPassword: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                when (val result = repository.changePassword(phone, oldPassword, newPassword)) {
                    is AuthResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            successMessage = "Password changed successfully"
                        )
                    }
                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error changing password", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to change password: ${e.message}"
                )
            }
        }
    }

    fun resetPassword(phone: String, newPassword: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                when (val result = repository.resetPassword(phone, newPassword)) {
                    is AuthResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            successMessage = "Password reset successfully"
                        )
                    }
                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error resetting password", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to reset password: ${e.message}"
                )
            }
        }
    }
    
    // Profile Image
    fun updateProfileImage(phone: String, imageKey: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                when (val result = repository.updateProfileImage(phone, imageKey)) {
                    is AuthResult.Success -> {
                        val updatedProfile = _uiState.value.currentProfile?.copy(
                            profileImageKey = imageKey
                        )
                        _uiState.value = _uiState.value.copy(
                            currentProfile = updatedProfile,
                            isLoading = false,
                            successMessage = "Profile image updated"
                        )
                    }
                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error updating profile image", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to update profile image: ${e.message}"
                )
            }
        }
    }

    // Linked Account
    fun linkAccount(phone: String, linkedPhone: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                when (val result = repository.linkAccount(phone, linkedPhone)) {
                    is AuthResult.Success -> {
                        loadLinkedAccountStatus(phone)
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            successMessage = "Account linked successfully"
                        )
                    }
                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error linking account", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to link account: ${e.message}"
                )
            }
        }
    }

    fun unlinkAccount(phone: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                when (val result = repository.unlinkAccount(phone)) {
                    is AuthResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            linkedAccountStatus = Pair(false, null),
                            isLoading = false,
                            successMessage = "Account unlinked successfully"
                        )
                    }
                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error unlinking account", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to unlink account: ${e.message}"
                )
            }
        }
    }

    private fun loadLinkedAccountStatus(phone: String) {
        viewModelScope.launch {
            try {
                val status = repository.getLinkedAccountStatus(phone)
                _uiState.value = _uiState.value.copy(linkedAccountStatus = status)
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error loading linked account status", e)
            }
        }
    }

    // IC Management
    fun saveIC(phone: String, icNumber: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                when (val result = repository.saveIC(phone, icNumber)) {
                    is AuthResult.Success -> {
                        loadProfile(phone)
                        _uiState.value = _uiState.value.copy(
                            successMessage = "IC saved successfully"
                        )
                    }
                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error saving IC", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to save IC: ${e.message}"
                )
            }
        }
    }

    fun verifyPasswordAndSaveIC(phone: String, password: String, icNumber: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val profile = repository.getProfile(phone)
                if (profile == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Profile not found"
                    )
                    return@launch
                }

                val hashedInput = hashPassword(password)
                if (hashedInput != profile.passwordHash) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Incorrect password"
                    )
                    return@launch
                }

                when (val result = repository.saveIC(phone, icNumber)) {
                    is AuthResult.Success -> {
                        loadProfile(phone)
                        _uiState.value = _uiState.value.copy(
                            successMessage = "IC number updated successfully"
                        )
                    }
                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error verifying password and saving IC", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to update IC: ${e.message}"
                )
            }
        }
    }

    // UI State Management
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }

    // Helper Functions
    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
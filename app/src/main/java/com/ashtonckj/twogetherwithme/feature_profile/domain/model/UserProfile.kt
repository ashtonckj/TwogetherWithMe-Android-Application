package com.ashtonckj.twogetherwithme.feature_profile.domain.model

import com.ashtonckj.twogetherwithme.core.ui.theme.UserType

data class UserProfile(
    val phone: String = "",
    val email: String = "", // For future email OTP
    val name: String = "",
    val age: Int = -1,
    val gender: String = "",
    val icNum: String = "",
    val address: String = "",
    val passwordHash: String = "",
    val userType: UserType = UserType.ELDERLY,
    val linkedAccountPhone: String = "",
    val profileImageKey: String = "default",

    // Medical Information
    val medicalCondition: String = "",
    val allergies: String = "",
    val bloodType: String = "",
    val insurance: String = "",
    val emergencyContact: String = "",
    val emergencyContactName: String = "",

    // Metadata
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val emailVerified: Boolean = false // For future email verification
)

fun UserProfile.isComplete(): Boolean {
    return name.isNotEmpty() &&
            icNum.isNotEmpty() &&
            passwordHash.isNotEmpty()
}
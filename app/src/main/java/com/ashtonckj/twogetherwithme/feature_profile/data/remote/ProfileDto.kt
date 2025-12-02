package com.ashtonckj.twogetherwithme.feature_profile.data.remote

data class ProfileDto(
    val phone: String = "",
    val email: String = "",
    val name: String = "",
    val age: Int = 0,
    val gender: String = "",
    val icNum: String = "",
    val address: String = "",
    val password: String = "", // Hashed
    val userType: String = "Elderly",
    val linkedAccount: String = "",
    val profileImage: String = "default",
    val medicalCondition: String = "",
    val allergies: String = "",
    val bloodType: String = "",
    val insurance: String = "",
    val emergencyContact: String = "",
    val emergencyContactName: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val emailVerified: Boolean = false
)
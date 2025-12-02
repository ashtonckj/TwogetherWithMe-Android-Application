package com.ashtonckj.twogetherwithme.feature_profile.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey
    val phone: String,
    val email: String,
    val name: String,
    val age: Int,
    val gender: String,
    val icNum: String,
    val address: String,
    val passwordHash: String,
    val userType: String,
    val linkedAccountPhone: String,
    val profileImageKey: String,
    val medicalCondition: String,
    val allergies: String,
    val bloodType: String,
    val insurance: String,
    val emergencyContact: String,
    val emergencyContactName: String,
    val createdAt: Long,
    val updatedAt: Long,
    val emailVerified: Boolean,
    val syncStatus: String = "SYNCED" // SYNCED, PENDING_UPLOAD, PENDING_UPDATE
)
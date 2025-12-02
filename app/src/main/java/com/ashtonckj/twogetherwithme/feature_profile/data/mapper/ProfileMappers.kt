package com.ashtonckj.twogetherwithme.feature_profile.data.mapper

import com.ashtonckj.twogetherwithme.core.ui.theme.UserType
import com.ashtonckj.twogetherwithme.feature_profile.data.local.ProfileEntity
import com.ashtonckj.twogetherwithme.feature_profile.data.remote.ProfileDto
import com.ashtonckj.twogetherwithme.feature_profile.domain.model.UserProfile

// Domain to DTO
fun UserProfile.toDto(): ProfileDto {
    return ProfileDto(
        phone = phone,
        email = email,
        name = name,
        age = age,
        gender = gender,
        icNum = icNum,
        address = address,
        password = passwordHash,
        userType = userType.name.lowercase().replaceFirstChar { it.uppercase() },
        linkedAccount = linkedAccountPhone,
        profileImage = profileImageKey,
        medicalCondition = medicalCondition,
        allergies = allergies,
        bloodType = bloodType,
        insurance = insurance,
        emergencyContact = emergencyContact,
        emergencyContactName = emergencyContactName,
        createdAt = createdAt,
        updatedAt = updatedAt,
        emailVerified = emailVerified
    )
}

// DTO to Domain
fun ProfileDto.toDomain(): UserProfile {
    return UserProfile(
        phone = phone,
        email = email,
        name = name,
        age = age,
        gender = gender,
        icNum = icNum,
        address = address,
        passwordHash = password,
        userType = UserType.fromString(userType),
        linkedAccountPhone = linkedAccount,
        profileImageKey = profileImage,
        medicalCondition = medicalCondition,
        allergies = allergies,
        bloodType = bloodType,
        insurance = insurance,
        emergencyContact = emergencyContact,
        emergencyContactName = emergencyContactName,
        createdAt = createdAt,
        updatedAt = updatedAt,
        emailVerified = emailVerified
    )
}

// Domain to Entity
fun UserProfile.toEntity(syncStatus: String = "SYNCED"): ProfileEntity {
    return ProfileEntity(
        phone = phone,
        email = email,
        name = name,
        age = age,
        gender = gender,
        icNum = icNum,
        address = address,
        passwordHash = passwordHash,
        userType = userType.name,
        linkedAccountPhone = linkedAccountPhone,
        profileImageKey = profileImageKey,
        medicalCondition = medicalCondition,
        allergies = allergies,
        bloodType = bloodType,
        insurance = insurance,
        emergencyContact = emergencyContact,
        emergencyContactName = emergencyContactName,
        createdAt = createdAt,
        updatedAt = updatedAt,
        emailVerified = emailVerified,
        syncStatus = syncStatus
    )
}

// Entity to Domain
fun ProfileEntity.toDomain(): UserProfile {
    return UserProfile(
        phone = phone,
        email = email,
        name = name,
        age = age,
        gender = gender,
        icNum = icNum,
        address = address,
        passwordHash = passwordHash,
        userType = UserType.fromString(userType),
        linkedAccountPhone = linkedAccountPhone,
        profileImageKey = profileImageKey,
        medicalCondition = medicalCondition,
        allergies = allergies,
        bloodType = bloodType,
        insurance = insurance,
        emergencyContact = emergencyContact,
        emergencyContactName = emergencyContactName,
        createdAt = createdAt,
        updatedAt = updatedAt,
        emailVerified = emailVerified
    )
}
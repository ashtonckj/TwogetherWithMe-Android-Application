package com.ashtonckj.twogetherwithme.feature_appointment.data.remote

import com.google.firebase.firestore.PropertyName

data class AppointmentDto(
    @PropertyName("id")
    val id: String = "",

    @PropertyName("elderlyPhone")
    val elderlyPhone: String = "",

    @PropertyName("childrenPhone")
    val childrenPhone: String = "",

    @PropertyName("hospital")
    val hospital: String = "",

    @PropertyName("medicalSpeciality")
    val medicalSpeciality: String = "",

    @PropertyName("doctorName")
    val doctorName: String? = null,

    @PropertyName("notes")
    val notes: String? = null,

    @PropertyName("scheduledAt")
    val scheduledAt: Long = 0L,

    @PropertyName("status")
    val status: String = "UPCOMING",

    // Status-specific fields
    @PropertyName("completedAt")
    val completedAt: Long? = null,

    @PropertyName("cancelledAt")
    val cancelledAt: Long? = null,

    @PropertyName("cancelledBy")
    val cancelledBy: String? = null,

    @PropertyName("cancelledReason")
    val cancelledReason: String? = null,

    // Rebooking fields
    @PropertyName("originalAppointmentId")
    val originalAppointmentId: String? = null,

    @PropertyName("isRebooking")
    val isRebooking: Boolean = false,

    // Metadata
    @PropertyName("createdAt")
    val createdAt: Long = System.currentTimeMillis(),

    @PropertyName("updatedAt")
    val updatedAt: Long = System.currentTimeMillis()
)
package com.ashtonckj.twogetherwithme.feature_appointment.ui.uistate

import java.util.UUID

data class AppointmentUiState(
    val id: String = UUID.randomUUID().toString(),
    val elderlyPhone: String,
    val childrenPhone: String,
    val hospital: String,
    val medicalSpeciality: String,
    val doctorName: String? = "N/A",
    val notes: String? = null,
    val scheduledAt: Long,
    val status: String,
    val syncStatus: String = "SYNCED", // SYNCED, PENDING_READ, PENDING_SEND

    // Status-specific fields (nullable for flexibility)
    val completedAt: Long? = null,
    val cancelledAt: Long? = null,
    val cancelledBy: String? = null, // "Child", "Hospital", etc.
    val cancelledReason: String? = null,

    // Rebooking tracking
    val originalAppointmentId: String? = null, // If this is a rebooked appointment
    val isRebooking: Boolean = false,

    val formattedFullTimestamp: String
)
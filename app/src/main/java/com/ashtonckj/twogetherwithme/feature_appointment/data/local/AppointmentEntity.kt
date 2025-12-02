package com.ashtonckj.twogetherwithme.feature_appointment.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ashtonckj.twogetherwithme.feature_appointment.domain.model.AppointmentStatus
import java.util.UUID

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val elderlyPhone: String = "",
    val childrenPhone: String = "",
    val hospital: String = "",
    val medicalSpeciality: String = "",
    val doctorName: String? = "N/A",
    val notes: String? = null,
    val scheduledAt: Long = 0L,
    val status: AppointmentStatus = AppointmentStatus.UPCOMING,
    val syncStatus: String = "SYNCED", // SYNCED, PENDING_READ, PENDING_SEND
    val locallyModified: Boolean = false,

    // Status-specific fields
    val completedAt: Long? = null,
    val cancelledAt: Long? = null,
    val cancelledBy: String? = null,
    val cancelledReason: String? = null,

    // Rebooking
    val originalAppointmentId: String? = null,
    val isRebooking: Boolean = false
)
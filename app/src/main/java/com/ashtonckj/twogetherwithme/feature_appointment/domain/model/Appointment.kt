package com.ashtonckj.twogetherwithme.feature_appointment.domain.model

import java.util.UUID

data class Appointment(
    val id: String = UUID.randomUUID().toString(),
    val elderlyPhone: String = "",
    val childrenPhone: String = "",
    val hospital: String = "",
    val medicalSpeciality: String = "",
    val doctorName: String? = null,
    val notes: String? = null,
    val scheduledAt: Long = 0L,
    val status: AppointmentStatus = AppointmentStatus.UPCOMING,

    // Status-specific fields
    val completedAt: Long? = null,
    val cancelledAt: Long? = null,
    val cancelledBy: String? = null, // Phone number of who cancelled
    val cancelledReason: String? = null,

    // Rebooking functionality
    val originalAppointmentId: String? = null, // References the original appointment if this is a rebooking
    val isRebooking: Boolean = false
) {

    /**
     * Checks if this appointment can be cancelled
     */
    fun canBeCancelled(): Boolean {
        return status == AppointmentStatus.UPCOMING && scheduledAt > System.currentTimeMillis()
    }

    /**
     * Checks if this appointment can be completed
     */
    fun canBeCompleted(): Boolean {
        return status == AppointmentStatus.UPCOMING
    }

    /**
     * Checks if this appointment can be rescheduled
     */
    fun canBeRescheduled(): Boolean {
        return status == AppointmentStatus.UPCOMING
    }

    /**
     * Checks if this appointment is overdue
     */
    fun isOverdue(): Boolean {
        return status == AppointmentStatus.UPCOMING && scheduledAt < System.currentTimeMillis()
    }

    /**
     * Returns a display-friendly status text
     */
    fun getStatusDisplayText(): String {
        return when (status) {
            AppointmentStatus.UPCOMING -> if (isOverdue()) "Overdue" else "Upcoming"
            AppointmentStatus.COMPLETED -> "Completed"
            AppointmentStatus.CANCELLED -> "Cancelled"
            AppointmentStatus.MISSED -> "Missed"
        }
    }
}
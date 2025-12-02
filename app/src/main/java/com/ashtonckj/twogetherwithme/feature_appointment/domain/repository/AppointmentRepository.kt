package com.ashtonckj.twogetherwithme.feature_appointment.domain.repository

import com.ashtonckj.twogetherwithme.feature_appointment.data.local.AppointmentEntity
import com.ashtonckj.twogetherwithme.feature_appointment.domain.model.AppointmentStatus
import kotlinx.coroutines.flow.Flow

interface AppointmentRepository {

    // Initialization and cleanup
    fun initialize(userPhone: String)
    fun cleanup()

    // Network status
    fun isNetworkAvailable(): Boolean

    // Main data flow
    fun getAppointmentsFlow(userPhone: String): Flow<List<AppointmentEntity>>

    // Local data access
    suspend fun getLocalAppointments(userPhone: String): List<AppointmentEntity>

    // CRUD operations
    suspend fun addAppointment(appointment: AppointmentEntity): Result<Long>

    suspend fun updateAppointmentStatus(
        appointmentId: String,
        newStatus: AppointmentStatus
    ): Result<Unit>

    suspend fun rebookAppointment(
        appointmentId: String,
        newScheduledTime: Long,
        hospital: String,
        medicalSpeciality: String,
        originalAppointmentId: String? = null
    ): Result<Unit>

    // Convenience status update methods
    suspend fun markAppointmentCompleted(appointmentId: String): Result<Unit>
    suspend fun markAppointmentCancelled(appointmentId: String): Result<Unit>
    suspend fun markAppointmentMissed(appointmentId: String): Result<Unit>

    // Query methods
    suspend fun getExpiredUpcomingAppointments(userPhone: String): Result<List<AppointmentEntity>>

    suspend fun getUpcomingAppointmentsForReminders(userPhone: String): Result<List<AppointmentEntity>>

    suspend fun getAppointmentById(appointmentId: String): Result<AppointmentEntity?>

    // Statistics and counts
    fun getAppointmentCountByStatusFlow(
        userPhone: String,
        status: AppointmentStatus
    ): Flow<Int>

    // Refresh functionality
    suspend fun refreshAppointments(userPhone: String): Boolean
}
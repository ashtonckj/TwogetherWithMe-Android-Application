package com.ashtonckj.twogetherwithme.feature_appointment.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.ashtonckj.twogetherwithme.feature_appointment.domain.model.AppointmentStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {

    // Core CRUD operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: AppointmentEntity): Long

    // Get all appointments for a user
    @Query("SELECT * FROM appointments WHERE elderlyPhone = :userPhone OR childrenPhone = :userPhone ORDER BY scheduledAt DESC")
    fun getAllAppointments(userPhone: String): Flow<List<AppointmentEntity>>

    // Get appointments by type/status in date range - ONE function for all 4 types
    @Query("SELECT * FROM appointments WHERE (elderlyPhone = :userPhone OR childrenPhone = :userPhone) AND status = :status AND scheduledAt BETWEEN :startDate AND :endDate ORDER BY scheduledAt ASC")
    fun getAppointmentsByTypeInDateRange(
        userPhone: String,
        status: AppointmentStatus,
        startDate: Long,
        endDate: Long
    ): Flow<List<AppointmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplaceAppointments(appointments: List<AppointmentEntity>)

    @Query("DELETE FROM appointments WHERE elderlyPhone = :userPhone AND id NOT IN (:keepIds)")
    suspend fun deleteAppointmentsNotInList(userPhone: String, keepIds: List<String>)

    @Transaction
    suspend fun syncAppointmentsForUser(userPhone: String, newAppointments: List<AppointmentEntity>) {
        insertOrReplaceAppointments(newAppointments)

        val keepIds = newAppointments.map { it.id }
        deleteAppointmentsNotInList(userPhone, keepIds)
    }

    @Query("SELECT * FROM appointments WHERE elderlyPhone = :userPhone OR childrenPhone = :userPhone ORDER BY scheduledAt DESC")
    suspend fun getAllAppointmentsList(userPhone: String): List<AppointmentEntity>

    // Get appointments by status only (useful for filtering)
    @Query("SELECT * FROM appointments WHERE (elderlyPhone = :userPhone OR childrenPhone = :userPhone) AND status = :status ORDER BY scheduledAt ASC")
    fun getAppointmentsByStatus(userPhone: String, status: AppointmentStatus): Flow<List<AppointmentEntity>>

    // Get single appointment by ID (for updates and status changes)
    @Query("SELECT * FROM appointments WHERE id = :appointmentId LIMIT 1")
    suspend fun getAppointmentById(appointmentId: String): AppointmentEntity?

    // Status transition operations
    @Query("UPDATE appointments SET status = :newStatus WHERE id = :appointmentId")
    suspend fun updateAppointmentStatus(appointmentId: String, newStatus: AppointmentStatus)

    // For rebooking - update appointment details and status to UPCOMING
    @Query("UPDATE appointments SET status = :newStatus, scheduledAt = :newScheduledAt, hospital = :hospital, medicalSpeciality = :medicalSpeciality, originalAppointmentId = :originalId WHERE id = :appointmentId")
    suspend fun rebookAppointment(
        appointmentId: String,
        newStatus: AppointmentStatus,
        newScheduledAt: Long,
        hospital: String,
        medicalSpeciality: String,
        originalId: String?
    )

    // Get appointments that should be automatically marked as missed
    @Query("SELECT * FROM appointments WHERE (elderlyPhone = :userPhone OR childrenPhone = :userPhone) AND status = :upcomingStatus AND scheduledAt < :currentTime")
    suspend fun getExpiredUpcomingAppointments(
        userPhone: String,
        upcomingStatus: AppointmentStatus = AppointmentStatus.UPCOMING,
        currentTime: Long
    ): List<AppointmentEntity>

    // NEW - get all upcoming appointments within 1 hour for this user
    @Query("SELECT * FROM appointments WHERE (elderlyPhone = :userPhone OR childrenPhone = :userPhone) AND status = :status AND scheduledAt BETWEEN :currentTime AND (:currentTime + 3600000)")
    suspend fun getUpcomingAppointmentsInRange(
        userPhone: String,
        status: AppointmentStatus = AppointmentStatus.UPCOMING,
        currentTime: Long
    ): List<AppointmentEntity>

    // Get appointment count by status (for dashboard/stats)
    @Query("SELECT COUNT(*) FROM appointments WHERE (elderlyPhone = :userPhone OR childrenPhone = :userPhone) AND status = :status")
    fun getAppointmentCountByStatus(userPhone: String, status: AppointmentStatus): Flow<Int>

    @Query("SELECT * FROM appointments WHERE childrenPhone = :userPhone ORDER BY scheduledAt DESC")
    suspend fun getAppointmentsList(userPhone: String): List<AppointmentEntity>

    @Query("DELETE FROM appointments WHERE childrenPhone = :userPhone AND syncStatus = 'SYNCED'")
    suspend fun clearSyncedAppointments(userPhone: String)

    @Query("SELECT * FROM appointments WHERE syncStatus IN ('PENDING_CREATE', 'PENDING_UPDATE')")
    suspend fun getPendingSync(): List<AppointmentEntity>

    @Query("UPDATE appointments SET syncStatus = 'SYNCED' WHERE id = :appointmentId")
    suspend fun markAsSynced(appointmentId: String)

    @Query("UPDATE appointments SET status = :newStatus, syncStatus = 'PENDING_UPDATE' WHERE id = :appointmentId")
    suspend fun updateAppointmentStatusOffline(appointmentId: String, newStatus: AppointmentStatus)

    @Query("UPDATE appointments SET status = :newStatus, scheduledAt = :newScheduledAt, hospital = :hospital, medicalSpeciality = :medicalSpeciality, originalAppointmentId = :originalId, syncStatus = 'PENDING_UPDATE' WHERE id = :appointmentId")
    suspend fun rebookAppointmentOffline(appointmentId: String, newStatus: AppointmentStatus, newScheduledAt: Long, hospital: String, medicalSpeciality: String, originalId: String?)
}
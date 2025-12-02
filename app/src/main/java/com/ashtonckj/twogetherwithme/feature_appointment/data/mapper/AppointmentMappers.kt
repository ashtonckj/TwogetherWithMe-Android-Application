package com.ashtonckj.twogetherwithme.feature_appointment.data.mapper

import com.ashtonckj.twogetherwithme.feature_appointment.data.local.AppointmentEntity
import com.ashtonckj.twogetherwithme.feature_appointment.data.remote.AppointmentDto
import com.ashtonckj.twogetherwithme.feature_appointment.domain.model.Appointment
import com.ashtonckj.twogetherwithme.feature_appointment.domain.model.AppointmentStatus

// Domain Model -> Entity (for local storage)
fun Appointment.toEntity(): AppointmentEntity {
    return AppointmentEntity(
        id = this.id,
        elderlyPhone = this.elderlyPhone,
        childrenPhone = this.childrenPhone,
        hospital = this.hospital,
        medicalSpeciality = this.medicalSpeciality,
        doctorName = this.doctorName,
        notes = this.notes,
        scheduledAt = this.scheduledAt,
        status = this.status,
        syncStatus = "SYNCED", // Default to synced when converting from domain
        locallyModified = false,
        completedAt = this.completedAt,
        cancelledAt = this.cancelledAt,
        cancelledBy = this.cancelledBy,
        cancelledReason = this.cancelledReason,
        originalAppointmentId = this.originalAppointmentId,
        isRebooking = this.isRebooking
    )
}

// Entity -> Domain Model
fun AppointmentEntity.toDomain(): Appointment {
    return Appointment(
        id = this.id,
        elderlyPhone = this.elderlyPhone,
        childrenPhone = this.childrenPhone,
        hospital = this.hospital,
        medicalSpeciality = this.medicalSpeciality,
        doctorName = this.doctorName,
        notes = this.notes,
        scheduledAt = this.scheduledAt,
        status = this.status,
        completedAt = this.completedAt,
        cancelledAt = this.cancelledAt,
        cancelledBy = this.cancelledBy,
        cancelledReason = this.cancelledReason,
        originalAppointmentId = this.originalAppointmentId,
        isRebooking = this.isRebooking
    )
}

// Domain Model -> DTO (for remote storage)
fun Appointment.toDto(): AppointmentDto {
    return AppointmentDto(
        id = this.id,
        elderlyPhone = this.elderlyPhone,
        childrenPhone = this.childrenPhone,
        hospital = this.hospital,
        medicalSpeciality = this.medicalSpeciality,
        doctorName = this.doctorName,
        notes = this.notes,
        scheduledAt = this.scheduledAt,
        status = this.status.name, // Convert enum to string
        completedAt = this.completedAt,
        cancelledAt = this.cancelledAt,
        cancelledBy = this.cancelledBy,
        cancelledReason = this.cancelledReason,
        originalAppointmentId = this.originalAppointmentId,
        isRebooking = this.isRebooking,
        updatedAt = System.currentTimeMillis()
    )
}

// DTO -> Domain Model
fun AppointmentDto.toDomain(): Appointment {
    return Appointment(
        id = this.id,
        elderlyPhone = this.elderlyPhone,
        childrenPhone = this.childrenPhone,
        hospital = this.hospital,
        medicalSpeciality = this.medicalSpeciality,
        doctorName = this.doctorName,
        notes = this.notes,
        scheduledAt = this.scheduledAt,
        status = try {
            AppointmentStatus.valueOf(this.status)
        } catch (e: IllegalArgumentException) {
            AppointmentStatus.UPCOMING // Default fallback
        },
        completedAt = this.completedAt,
        cancelledAt = this.cancelledAt,
        cancelledBy = this.cancelledBy,
        cancelledReason = this.cancelledReason,
        originalAppointmentId = this.originalAppointmentId,
        isRebooking = this.isRebooking
    )
}

// Entity -> DTO (for syncing local changes to remote)
fun AppointmentEntity.toDto(): AppointmentDto {
    return AppointmentDto(
        id = this.id,
        elderlyPhone = this.elderlyPhone,
        childrenPhone = this.childrenPhone,
        hospital = this.hospital,
        medicalSpeciality = this.medicalSpeciality,
        doctorName = this.doctorName,
        notes = this.notes,
        scheduledAt = this.scheduledAt,
        status = this.status.name,
        completedAt = this.completedAt,
        cancelledAt = this.cancelledAt,
        cancelledBy = this.cancelledBy,
        cancelledReason = this.cancelledReason,
        originalAppointmentId = this.originalAppointmentId,
        isRebooking = this.isRebooking,
        updatedAt = System.currentTimeMillis()
    )
}

// DTO -> Entity (for caching remote data locally)
fun AppointmentDto.toEntity(
    syncStatus: String = "SYNCED",
    locallyModified: Boolean = false
): AppointmentEntity {
    return AppointmentEntity(
        id = this.id,
        elderlyPhone = this.elderlyPhone,
        childrenPhone = this.childrenPhone,
        hospital = this.hospital,
        medicalSpeciality = this.medicalSpeciality,
        doctorName = this.doctorName,
        notes = this.notes,
        scheduledAt = this.scheduledAt,
        status = try {
            AppointmentStatus.valueOf(this.status)
        } catch (e: IllegalArgumentException) {
            AppointmentStatus.UPCOMING
        },
        syncStatus = syncStatus,
        locallyModified = locallyModified,
        completedAt = this.completedAt,
        cancelledAt = this.cancelledAt,
        cancelledBy = this.cancelledBy,
        cancelledReason = this.cancelledReason,
        originalAppointmentId = this.originalAppointmentId,
        isRebooking = this.isRebooking
    )
}
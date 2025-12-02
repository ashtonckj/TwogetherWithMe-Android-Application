package com.ashtonckj.twogetherwithme.feature_home.ui.utils

import java.time.*

object AppointmentUtils {

    fun isToday(timestamp: Long): Boolean {
        val appointmentDate = Instant.ofEpochMilli(timestamp)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        return appointmentDate == LocalDate.now()
    }

    fun getTimeUntilAppointment(scheduledAt: Long): String {
        val appointmentDateTime = Instant.ofEpochMilli(scheduledAt)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()

        val now = LocalDateTime.now()
        val duration = Duration.between(now, appointmentDateTime)

        return when {
            duration.isNegative -> "Appointment has passed"
            duration.toDays() > 0 -> {
                val days = duration.toDays()
                val hours = duration.toHours() % 24
                when {
                    days > 1 && hours > 0 -> "in $days days, $hours hours"
                    days > 1 -> "in $days days"
                    hours > 0 -> "in 1 day, $hours hours"
                    else -> "in 1 day"
                }
            }
            duration.toHours() > 0 -> {
                val hours = duration.toHours()
                val minutes = duration.toMinutes() % 60
                when {
                    hours > 1 && minutes > 0 -> "in $hours hours, $minutes min"
                    hours > 1 -> "in $hours hours"
                    minutes > 0 -> "in 1 hour, $minutes min"
                    else -> "in 1 hour"
                }
            }
            duration.toMinutes() > 15 -> {
                val minutes = duration.toMinutes()
                "in $minutes minutes"
            }
            duration.toMinutes() > 0 -> {
                val minutes = duration.toMinutes()
                "in $minutes minutes"
            }
            else -> "Soon"
        }
    }

    // Maybe can be used to do notifications before appointment
    fun isAppointmentSoon(scheduledAt: Long): Boolean {
        val appointmentDateTime = Instant.ofEpochMilli(scheduledAt)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()

        val now = LocalDateTime.now()
        val duration = Duration.between(now, appointmentDateTime)

        return !duration.isNegative && duration.toHours() < 1
    }
}
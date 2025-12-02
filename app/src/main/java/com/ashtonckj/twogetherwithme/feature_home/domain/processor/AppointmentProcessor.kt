package com.ashtonckj.twogetherwithme.feature_home.domain.processor

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Today
import com.ashtonckj.twogetherwithme.feature_appointment.domain.model.Appointment
import com.ashtonckj.twogetherwithme.feature_home.ui.model.AppointmentDisplayData
import com.ashtonckj.twogetherwithme.feature_home.ui.model.AppointmentSummaryInfo
import com.ashtonckj.twogetherwithme.feature_home.ui.model.NextAppointmentInfo
import com.ashtonckj.twogetherwithme.feature_home.ui.utils.AppointmentUtils
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

class AppointmentProcessor {

    fun processAppointmentsForDisplay(
        appointments: List<Appointment>,
        isLoading: Boolean
    ): AppointmentDisplayData {
        if (isLoading) {
            return AppointmentDisplayData(
                hasAppointments = false,
                isLoading = true,
                nextAppointmentInfo = null,
                summaryInfo = AppointmentSummaryInfo(
                    text = "Loading appointments...",
                    icon = Icons.Default.Schedule
                )
            )
        }

        if (appointments.isEmpty()) {
            return AppointmentDisplayData(
                hasAppointments = false,
                isLoading = false,
                nextAppointmentInfo = null,
                summaryInfo = AppointmentSummaryInfo(
                    text = "No appointments scheduled",
                    icon = Icons.Default.DateRange
                )
            )
        }

        val nextAppointment = appointments.firstOrNull()
        val today = LocalDate.now()
        val todayAppointments = getTodayAppointments(appointments, today)

        return AppointmentDisplayData(
            hasAppointments = true,
            isLoading = false,
            nextAppointmentInfo = nextAppointment?.let {
                createNextAppointmentInfo(it, today)
            },
            summaryInfo = createSummaryInfo(
                nextAppointment,
                todayAppointments.size,
                today
            )
        )
    }

    private fun getTodayAppointments(appointments: List<Appointment>, today: LocalDate): List<Appointment> {
        return appointments.filter { appointment ->
            val appointmentDate = Instant.ofEpochMilli(appointment.scheduledAt)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            appointmentDate == today
        }
    }

    private fun createNextAppointmentInfo(
        appointment: Appointment,
        today: LocalDate
    ): NextAppointmentInfo {
        val dateTime = Instant.ofEpochMilli(appointment.scheduledAt)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()

        val appointmentDate = dateTime.toLocalDate()
        val appointmentTime = dateTime.format(DateTimeFormatter.ofPattern("h:mm a"))

        val dateText = when {
            appointmentDate == today -> "Today at $appointmentTime"
            appointmentDate == today.plusDays(1) -> "Tomorrow at $appointmentTime"
            appointmentDate.isAfter(today) && appointmentDate.isBefore(today.plusWeeks(1)) -> {
                "${appointmentDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())} at $appointmentTime"
            }
            else -> "${appointmentDate.format(DateTimeFormatter.ofPattern("MMM d"))} at $appointmentTime"
        }

        val doctorText = if (appointment.doctorName != null && appointment.doctorName != "Doctor not available") {
            "${appointment.doctorName} - ${appointment.hospital}"
        } else {
            "${appointment.medicalSpeciality} - ${appointment.hospital}"
        }

        val timeUntilText = if (appointmentDate == today) {
            AppointmentUtils.getTimeUntilAppointment(appointment.scheduledAt)
        } else null

        return NextAppointmentInfo(
            dateText = "Next: $dateText",
            doctorText = doctorText,
            timeUntilText = timeUntilText
        )
    }

    private fun createSummaryInfo(
        nextAppointment: Appointment?,
        todayAppointmentCount: Int,
        today: LocalDate
    ): AppointmentSummaryInfo {
        if (nextAppointment == null) {
            return AppointmentSummaryInfo(
                text = "All caught up! 😊",
                icon = Icons.Default.DateRange
            )
        }

        val appointmentDate = Instant.ofEpochMilli(nextAppointment.scheduledAt)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        val (summaryText, icon) = when {
            todayAppointmentCount > 1 -> {
                Pair("$todayAppointmentCount appointments today", Icons.Default.Today)
            }
            todayAppointmentCount == 1 && appointmentDate == today -> {
                val timeUntil = AppointmentUtils.getTimeUntilAppointment(nextAppointment.scheduledAt)
                Pair("Only appointment today - $timeUntil", Icons.Default.Today)
            }
            appointmentDate == today.plusDays(1) -> {
                Pair("Next appointment tomorrow", Icons.Default.DateRange)
            }
            else -> {
                val daysUntil = ChronoUnit.DAYS.between(today, appointmentDate)
                val text = when {
                    daysUntil <= 7 -> "In $daysUntil days"
                    daysUntil <= 30 -> "In ${daysUntil / 7} weeks"
                    else -> "In ${daysUntil / 30} months"
                }
                Pair(text, Icons.Default.Schedule)
            }
        }

        return AppointmentSummaryInfo(
            text = summaryText,
            icon = icon,
            showTimeUntil = appointmentDate == today && todayAppointmentCount == 1
        )
    }
}
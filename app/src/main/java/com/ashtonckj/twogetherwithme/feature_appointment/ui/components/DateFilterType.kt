package com.ashtonckj.twogetherwithme.feature_appointment.ui.components

import java.time.LocalDate
import java.time.format.DateTimeFormatter

sealed class DateFilterType {
    abstract val displayName: String

    object All : DateFilterType() {
        override val displayName: String = "All Time"
    }

    object Today : DateFilterType() {
        override val displayName: String = "Today"
    }

    object ThisWeek : DateFilterType() {
        override val displayName: String = "This Week"
    }

    object ThisMonth : DateFilterType() {
        override val displayName: String = "This Month"
    }

    data class CustomRange(
        val startDate: LocalDate,
        val endDate: LocalDate
    ) : DateFilterType() {
        override val displayName: String
            get() = "${startDate.format(DateTimeFormatter.ofPattern("MMM dd"))} - ${endDate.format(DateTimeFormatter.ofPattern("MMM dd"))}"
    }

    fun shouldIncludeAppointment(appointmentDate: LocalDate): Boolean {
        val today = LocalDate.now()
        return when (this) {
            is All -> true
            is Today -> appointmentDate.isEqual(today)
            is ThisWeek -> {
                val startOfWeek = today.minusDays(today.dayOfWeek.value - 1L)
                val endOfWeek = startOfWeek.plusDays(6)
                appointmentDate.isAfter(startOfWeek.minusDays(1)) &&
                        appointmentDate.isBefore(endOfWeek.plusDays(1))
            }
            is ThisMonth -> {
                appointmentDate.year == today.year &&
                        appointmentDate.month == today.month
            }
            is CustomRange -> {
                appointmentDate.isAfter(startDate.minusDays(1)) &&
                        appointmentDate.isBefore(endDate.plusDays(1))
            }
        }
    }
}
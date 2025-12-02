package com.ashtonckj.twogetherwithme.feature_notification.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.ui.graphics.vector.ImageVector
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Date Filter Types
sealed class NotificationDateFilterType {
    abstract val displayName: String

    object All : NotificationDateFilterType() {
        override val displayName: String = "All Time"
    }

    object ThisMonth : NotificationDateFilterType() {
        override val displayName: String = "This Month"
    }

    data class CustomRange(
        val startDate: LocalDate,
        val endDate: LocalDate
    ) : NotificationDateFilterType() {
        override val displayName: String
            get() = "${startDate.format(DateTimeFormatter.ofPattern("MMM dd"))} - ${endDate.format(DateTimeFormatter.ofPattern("MMM dd"))}"
    }

    fun shouldIncludeNotification(notificationTimestamp: Long): Boolean {
        val notificationDate = java.time.Instant.ofEpochMilli(notificationTimestamp)
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDate()
        val today = LocalDate.now()

        return when (this) {
            is All -> true
            is ThisMonth -> {
                notificationDate.year == today.year &&
                        notificationDate.month == today.month
            }
            is CustomRange -> {
                notificationDate.isAfter(startDate.minusDays(1)) &&
                        notificationDate.isBefore(endDate.plusDays(1))
            }
        }
    }
}

// Notification Type Filter
sealed class NotificationTypeFilter {
    abstract val displayName: String
    abstract val icon: ImageVector

    object All : NotificationTypeFilter() {
        override val displayName: String = "All Types"
        override val icon: ImageVector = Icons.Default.CalendarToday
    }

    object Medication : NotificationTypeFilter() {
        override val displayName: String = "Medication"
        override val icon: ImageVector = Icons.Default.CalendarToday // Replace with medication icon
    }

    object Appointment : NotificationTypeFilter() {
        override val displayName: String = "Appointment"
        override val icon: ImageVector = Icons.Default.DateRange
    }

    object General : NotificationTypeFilter() {
        override val displayName: String = "General"
        override val icon: ImageVector = Icons.Default.CalendarToday
    }

    fun shouldIncludeNotification(notificationType: String): Boolean {
        return when (this) {
            is All -> true
            is Medication -> notificationType.lowercase() == "medication"
            is Appointment -> notificationType.lowercase() == "appointment"
            is General -> notificationType.lowercase() == "general" ||
                    notificationType.lowercase() == "default" ||
                    !listOf("medication", "appointment").contains(notificationType.lowercase())
        }
    }
}

// Filter Option for UI
data class NotificationFilterOption<T>(
    val filter: T,
    val title: String,
    val icon: ImageVector,
    val description: String = ""
)

// Pagination State
data class PaginationState(
    val currentPage: Int = 1,
    val itemsPerPage: Int = 20,
    val totalItems: Int = 0
) {
    val totalPages: Int = if (totalItems == 0) 1 else (totalItems + itemsPerPage - 1) / itemsPerPage
    val hasNextPage: Boolean = currentPage < totalPages
    val hasPreviousPage: Boolean = currentPage > 1
    val startIndex: Int = (currentPage - 1) * itemsPerPage
    val endIndex: Int = minOf(startIndex + itemsPerPage, totalItems)
}

// Combined Filter State
data class NotificationFilters(
    val dateFilter: NotificationDateFilterType = NotificationDateFilterType.ThisMonth,
    val typeFilter: NotificationTypeFilter = NotificationTypeFilter.All
)
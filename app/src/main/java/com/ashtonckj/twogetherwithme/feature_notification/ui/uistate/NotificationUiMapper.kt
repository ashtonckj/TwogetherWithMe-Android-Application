package com.ashtonckj.twogetherwithme.feature_notification.ui.uistate

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme

object NotificationUiMapper {
    @Composable
    fun getNotificationBackground(type: String): Color {
        return when (type.lowercase()) {
            "appointment" -> AppTheme.appointmentBackground
            "medication" -> AppTheme.medicationBackground
            "emergency" -> AppTheme.emergencyBackground
            else -> AppTheme.appointmentBackground
        }
    }

    @Composable
    fun getNotificationTextColor(type: String): Color {
        return when (type.lowercase()) {
            "appointment" -> AppTheme.appointmentText
            "medication" -> AppTheme.medicationText
            "emergency" -> AppTheme.emergencyText
            else -> AppTheme.appointmentText
        }
    }

    @Composable
    fun getNotificationIcon(type: String): ImageVector {
        return when (type.lowercase()) {
            "appointment" -> Icons.Default.DateRange
            "medication" -> Icons.Default.Notifications
            "emergency" -> Icons.Default.Warning
            else -> Icons.Default.Info
        }
    }

    @Composable
    fun getNotificationDisplayName(type: String): String {
        return when (type.lowercase()) {
            "appointment" -> "Appointment"
            "medication" -> "Medication"
            "emergency" -> "Emergency"
            "profile" -> "Profile"
            else -> "General"
        }
    }
}
package com.ashtonckj.twogetherwithme.feature_home.ui.model

import androidx.compose.ui.graphics.vector.ImageVector

data class AppointmentDisplayData(
    val hasAppointments: Boolean,
    val isLoading: Boolean,
    val nextAppointmentInfo: NextAppointmentInfo?,
    val summaryInfo: AppointmentSummaryInfo
)

data class NextAppointmentInfo(
    val dateText: String,
    val doctorText: String,
    val timeUntilText: String? = null
)

data class AppointmentSummaryInfo(
    val text: String,
    val icon: ImageVector,
    val showTimeUntil: Boolean = false
)
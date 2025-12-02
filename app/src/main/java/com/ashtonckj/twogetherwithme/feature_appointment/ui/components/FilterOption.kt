package com.ashtonckj.twogetherwithme.feature_appointment.ui.components

import androidx.compose.ui.graphics.vector.ImageVector

data class FilterOption(
    val filter: DateFilterType,
    val title: String,
    val icon: ImageVector,
    val description: String
)
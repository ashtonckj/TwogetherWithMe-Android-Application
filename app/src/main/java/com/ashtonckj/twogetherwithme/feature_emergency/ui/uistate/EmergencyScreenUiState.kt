package com.ashtonckj.twogetherwithme.feature_emergency.ui.uistate

data class EmergencyScreenUiState(
    val isLoading: Boolean = false,
    val isNotificationSent: Boolean = false,
    val error: String? = null
)
package com.ashtonckj.twogetherwithme.feature_appointment.ui.uistate

data class AppointmentScreenUiState(
    val appointments: List<AppointmentUiState> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isRefreshing: Boolean = false,
    val isOnline: Boolean = true
)
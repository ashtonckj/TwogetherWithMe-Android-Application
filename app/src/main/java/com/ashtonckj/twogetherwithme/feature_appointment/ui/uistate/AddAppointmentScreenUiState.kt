package com.ashtonckj.twogetherwithme.feature_appointment.ui.uistate

data class AddAppointmentScreenUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val message: String? = null,
    val error: String? = null
)
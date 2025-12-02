package com.ashtonckj.twogetherwithme.feature_appointment.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashtonckj.twogetherwithme.core.utils.SessionManager
import com.ashtonckj.twogetherwithme.feature_appointment.data.local.AppointmentEntity
import com.ashtonckj.twogetherwithme.feature_appointment.domain.repository.AppointmentRepository
import com.ashtonckj.twogetherwithme.feature_appointment.ui.uistate.AddAppointmentScreenUiState
import com.ashtonckj.twogetherwithme.feature_notification.domain.model.Notification
import com.ashtonckj.twogetherwithme.feature_notification.domain.model.NotificationType
import com.ashtonckj.twogetherwithme.feature_notification.domain.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AddAppointmentViewModel @Inject constructor(
    private val appointmentRepository: AppointmentRepository,
    private val notificationRepository: NotificationRepository,
    val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddAppointmentScreenUiState())
    val uiState: StateFlow<AddAppointmentScreenUiState> = _uiState.asStateFlow()

    fun addAppointment(
        appointment: AppointmentEntity,
        childPhone: String,
        elderlyPhone: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                Log.d("AddAppointmentViewModel", "=== STARTING APPOINTMENT CREATION ===")
                Log.d("AddAppointmentViewModel", "Child: $childPhone, Elderly: $elderlyPhone")
                Log.d("AddAppointmentViewModel", "Appointment: ${appointment.hospital}, ${appointment.medicalSpeciality}")

                appointmentRepository.addAppointment(appointment).fold(
                    onSuccess = { id ->
                        Log.d("AddAppointmentViewModel", "Appointment saved successfully with ID: $id")

                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isSuccess = true,
                            message = "Appointment scheduled successfully"
                        )

                        // Send notification AFTER success state is set
                        try {
                            sendAddAppointmentNotification(
                                appointment = appointment,
                                childPhone = childPhone,
                                elderlyPhone = elderlyPhone
                            )
                            Log.d("AddAppointmentViewModel", "Notification sent successfully")
                        } catch (notifError: Exception) {
                            // Don't fail the whole operation if notification fails
                            Log.e("AddAppointmentViewModel", "Notification failed but appointment saved: ${notifError.message}")
                        }
                    },
                    onFailure = { error ->
                        Log.e("AddAppointmentViewModel", "Failed to save appointment: ${error.message}")
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to schedule appointment"
                        )
                    }
                )
            } catch (e: Exception) {
                Log.e("AddAppointmentViewModel", "Unexpected error: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "An unexpected error occurred: ${e.message}"
                )
            }
        }
    }

    fun rebookAppointment(
        appointmentId: String,
        newScheduledTime: Long,
        hospital: String,
        medicalSpeciality: String,
        originalAppointmentId: String? = null,
        childPhone: String,
        elderlyPhone: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                appointmentRepository.rebookAppointment(
                    appointmentId = appointmentId,
                    newScheduledTime = newScheduledTime,
                    hospital = hospital,
                    medicalSpeciality = medicalSpeciality,
                    originalAppointmentId = originalAppointmentId
                ).fold(
                    onSuccess = {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isSuccess = true,
                            message = "Appointment rescheduled successfully"
                        )

                        // Child is always the one rebooking, elderly receives notification
                        sendRebookAppointmentNotification(
                            appointmentId = appointmentId,
                            newScheduledTime = newScheduledTime,
                            hospital = hospital,
                            medicalSpeciality = medicalSpeciality,
                            childPhone = childPhone,
                            elderlyPhone = elderlyPhone
                        )
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Failed to reschedule appointment: ${error.message}"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "An unexpected error occurred: ${e.message}"
                )
            }
        }
    }

    private fun sendAddAppointmentNotification(
        appointment: AppointmentEntity,
        childPhone: String,
        elderlyPhone: String
    ) {
        viewModelScope.launch {
            try {
                val title = "New Appointment Scheduled"
                val message = "Your child has scheduled a new appointment for you on ${formatFullTimestamp(appointment.scheduledAt)} " +
                        "at ${appointment.hospital} (${appointment.medicalSpeciality})"

                notificationRepository.sendNotification(
                    Notification(
                        id = "",
                        title = title,
                        message = message,
                        timestamp = System.currentTimeMillis(),
                        readStatus = false,
                        readAt = null,
                        senderPhone = childPhone,
                        receiverPhone = elderlyPhone,
                        type = NotificationType.APPOINTMENT,
                        actionRequired = false,
                        syncStatus = "PENDING_SEND",
                        locallyModified = false
                    )
                )
                Log.d("AddAppointmentViewModel", "Appointment notification sent from child ($childPhone) to elderly ($elderlyPhone)")
            } catch (e: Exception) {
                Log.e("AddAppointmentViewModel", "Failed to send appointment notification: ${e.message}")
            }
        }
    }

    private fun sendRebookAppointmentNotification(
        appointmentId: String,
        newScheduledTime: Long,
        hospital: String,
        medicalSpeciality: String,
        childPhone: String,
        elderlyPhone: String
    ) {
        viewModelScope.launch {
            try {
                val title = "Appointment Rescheduled"
                val message = "Your child has rescheduled your appointment to ${formatFullTimestamp(newScheduledTime)} " +
                        "at $hospital ($medicalSpeciality)"

                notificationRepository.sendNotification(
                    Notification(
                        id = "",
                        title = title,
                        message = message,
                        timestamp = System.currentTimeMillis(),
                        readStatus = false,
                        readAt = null,
                        senderPhone = childPhone,
                        receiverPhone = elderlyPhone,
                        type = NotificationType.APPOINTMENT,
                        actionRequired = false,
                        syncStatus = "PENDING_SEND",
                        locallyModified = false
                    )
                )
                Log.d("AddAppointmentViewModel", "Rebook notification sent from child ($childPhone) to elderly ($elderlyPhone)")
            } catch (e: Exception) {
                Log.e("AddAppointmentViewModel", "Failed to send rebook notification: ${e.message}")
            }
        }
    }

    // Helper functions
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun resetSuccessState() {
        _uiState.value = _uiState.value.copy(isSuccess = false)
    }

    fun clearState() {
        _uiState.value = AddAppointmentScreenUiState()
    }

    fun resetMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    private fun formatFullTimestamp(timestamp: Long): String {
        val date = Date(timestamp)
        return SimpleDateFormat("MMM dd, yyyy 'at' h:mm a", Locale.getDefault()).format(date)
    }
}
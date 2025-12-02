package com.ashtonckj.twogetherwithme.feature_appointment.ui.viewmodel

import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashtonckj.twogetherwithme.core.ui.theme.UserType
import com.ashtonckj.twogetherwithme.core.utils.SessionManager
import com.ashtonckj.twogetherwithme.feature_appointment.data.local.AppointmentEntity
import com.ashtonckj.twogetherwithme.feature_appointment.data.remote.AppointmentDto
import com.ashtonckj.twogetherwithme.feature_appointment.domain.model.Appointment
import com.ashtonckj.twogetherwithme.feature_appointment.domain.model.AppointmentStatus
import com.ashtonckj.twogetherwithme.feature_appointment.domain.repository.AppointmentRepository
import com.ashtonckj.twogetherwithme.feature_appointment.ui.components.DateFilterType
import com.ashtonckj.twogetherwithme.feature_appointment.ui.uistate.AppointmentScreenUiState
import com.ashtonckj.twogetherwithme.feature_appointment.ui.uistate.AppointmentUiState
import com.ashtonckj.twogetherwithme.feature_home.domain.processor.AppointmentProcessor
import com.ashtonckj.twogetherwithme.feature_home.ui.model.AppointmentDisplayData
import com.ashtonckj.twogetherwithme.feature_home.ui.model.AppointmentSummaryInfo
import com.ashtonckj.twogetherwithme.feature_notification.domain.model.Notification
import com.ashtonckj.twogetherwithme.feature_notification.domain.model.NotificationType
import com.ashtonckj.twogetherwithme.feature_notification.domain.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AppointmentViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val appointmentRepository: AppointmentRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val appointmentProcessor = AppointmentProcessor()

    private val _currentDateFilter = MutableStateFlow<DateFilterType>(DateFilterType.ThisWeek)
    private val _uiState = MutableStateFlow(AppointmentScreenUiState())
    val uiState: StateFlow<AppointmentScreenUiState> = _uiState.asStateFlow()

    val currentDateFilter: StateFlow<DateFilterType> = _currentDateFilter.asStateFlow()

    // Get user phone from session manager
    val userPhone: String?
        get() = sessionManager.getCurrentPhoneNumber()

    // Get current user phone as non-null with fallback
    private val currentUserPhone: String
        get() = sessionManager.getCurrentPhoneNumber() ?: ""

    // Get user type from session manager
    val userType: UserType
        get() = when {
            sessionManager.isElderly() -> UserType.ELDERLY
            sessionManager.isChildren() -> UserType.CHILDREN
            else -> UserType.ELDERLY
        }

    private val _allAppointmentsFlow = MutableStateFlow<Flow<List<AppointmentEntity>>?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val upcomingAppointments: StateFlow<List<AppointmentEntity>> = _allAppointmentsFlow
        .filterNotNull()
        .flatMapLatest { it }
        .map { appointments ->
            Log.d("UpcomingAppointments", "Processing ${appointments.size} appointments")

            val result = appointments
                .filter { apt ->
                    val isUpcoming = apt.status == AppointmentStatus.UPCOMING
                    Log.d("UpcomingAppointments", "Appointment ${apt.id} status: ${apt.status}, isUpcoming: $isUpcoming")
                    isUpcoming
                }
                .sortedBy { it.scheduledAt }

            Log.d("UpcomingAppointments", "Final result: ${result.size} appointments")
            result
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val appointmentDisplayData: StateFlow<AppointmentDisplayData> = combine(
        upcomingAppointments,
        uiState
    ) { appointments, state ->
        val domainAppointments = appointments.map { entity ->
            Appointment(
                id = entity.id,
                elderlyPhone = entity.elderlyPhone,
                childrenPhone = entity.childrenPhone,
                hospital = entity.hospital,
                medicalSpeciality = entity.medicalSpeciality,
                doctorName = entity.doctorName,
                scheduledAt = entity.scheduledAt,
                status = entity.status,
                notes = entity.notes
            )
        }

        appointmentProcessor.processAppointmentsForDisplay(
            appointments = domainAppointments,
            isLoading = state.isLoading
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppointmentDisplayData(
            hasAppointments = false,
            isLoading = true,
            nextAppointmentInfo = null,
            summaryInfo = AppointmentSummaryInfo(
                text = "Loading appointments...",
                icon = Icons.Default.Schedule
            )
        )
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val completedAppointments: StateFlow<List<AppointmentEntity>> = combine(
        _allAppointmentsFlow.filterNotNull().flatMapLatest { it },
        _currentDateFilter
    ) { appointments, filter ->
        appointments
            .filter { it.status == AppointmentStatus.COMPLETED }
            .filter { appointment ->
                val appointmentDate = Instant.ofEpochMilli(appointment.scheduledAt)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                filter.shouldIncludeAppointment(appointmentDate)
            }
            .sortedByDescending { it.scheduledAt }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val missedAppointments: StateFlow<List<AppointmentEntity>> = combine(
        _allAppointmentsFlow.filterNotNull().flatMapLatest { it },
        _currentDateFilter
    ) { appointments, filter ->
        appointments
            .filter { it.status == AppointmentStatus.MISSED }
            .filter { appointment ->
                val appointmentDate = Instant.ofEpochMilli(appointment.scheduledAt)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                filter.shouldIncludeAppointment(appointmentDate)
            }
            .sortedByDescending { it.scheduledAt }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val cancelledAppointments: StateFlow<List<AppointmentEntity>> = combine(
        _allAppointmentsFlow.filterNotNull().flatMapLatest { it },
        _currentDateFilter
    ) { appointments, filter ->
        appointments
            .filter { it.status == AppointmentStatus.CANCELLED }
            .filter { appointment ->
                val appointmentDate = Instant.ofEpochMilli(appointment.scheduledAt)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                filter.shouldIncludeAppointment(appointmentDate)
            }
            .sortedByDescending { it.scheduledAt }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        Log.d("AppointmentViewModel", "=== VIEWMODEL INITIALIZING ===")
        refreshFromSession()
    }

    // Refresh data from session (call this after toggling accounts)
    fun refreshFromSession() {
        val phone = currentUserPhone
        if (phone.isEmpty()) {
            Log.e("AppointmentViewModel", "No user phone found in session")
            return
        }

        Log.d("AppointmentViewModel", "Refreshing appointments for user: $phone")
        appointmentRepository.initialize(phone)
        setupAppointmentFlow(phone)
        checkForMissedAppointments()
    }

    private fun setupAppointmentFlow(userPhone: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                _allAppointmentsFlow.value = appointmentRepository.getAppointmentsFlow(userPhone)
                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load appointments: ${e.message}"
                )
            }
        }
    }

    fun setDateFilter(filter: DateFilterType) {
        _currentDateFilter.value = filter
    }

    fun markAppointmentCancelled(appointmentId: String, cancelledReason: String?) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                appointmentRepository.markAppointmentCancelled(appointmentId).fold(
                    onSuccess = {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                        )
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Failed to cancel appointment: ${error.message}"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to cancel appointment: ${e.message}"
                )
            }
        }
    }

    fun markAppointmentCompleted(appointmentId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                appointmentRepository.markAppointmentCompleted(appointmentId).fold(
                    onSuccess = {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                        )
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Failed to complete appointment: ${error.message}"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to complete appointment: ${e.message}"
                )
            }
        }
    }

    fun markAppointmentMissed(appointmentId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                appointmentRepository.markAppointmentMissed(appointmentId).fold(
                    onSuccess = {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                        )
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Failed to miss appointment: ${error.message}"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to miss appointment: ${e.message}"
                )
            }
        }
    }

    fun checkForMissedAppointments() {
        viewModelScope.launch(Dispatchers.IO) {
            appointmentRepository.getExpiredUpcomingAppointments(currentUserPhone).fold(
                onSuccess = { overdueAppointments ->
                    if (overdueAppointments.isNotEmpty()) {
                        overdueAppointments.forEach { appointment ->
                            appointmentRepository.markAppointmentMissed(appointment.id).fold(
                                onSuccess = {
                                    // Send to elderly
                                    sendAppointmentNotification(
                                        receiverPhone = appointment.elderlyPhone,
                                        senderPhone = appointment.childrenPhone,
                                        title = "Missed Appointment",
                                        message = "You missed your appointment at ${appointment.hospital}. Please contact your family or reschedule."
                                    )
                                    // Send to child
                                    sendAppointmentNotification(
                                        receiverPhone = appointment.childrenPhone,
                                        senderPhone = appointment.elderlyPhone,
                                        title = "Elderly Missed Appointment",
                                        message = "Your elderly missed the appointment at ${appointment.hospital} scheduled for ${formatFullTimestamp(appointment.scheduledAt)}"
                                    )
                                },
                                onFailure = { /* Handle error silently */ }
                            )
                        }
                    }
                },
                onFailure = { /* Handle error silently */ }
            )
        }
    }

    // Check for appointment reminders (1 hour before)
    fun checkForAppointmentReminders() {
        viewModelScope.launch(Dispatchers.IO) {
            appointmentRepository.getUpcomingAppointmentsForReminders(currentUserPhone).fold(
                onSuccess = { upcomingAppointments ->
                    upcomingAppointments.forEach { appointment ->
                        // Determine if current user is child or elderly
                        val isChild = appointment.childrenPhone == currentUserPhone

                        if (isChild) {
                            // Child sends reminder to elderly
                            sendAppointmentNotification(
                                receiverPhone = appointment.elderlyPhone,
                                senderPhone = appointment.childrenPhone,
                                title = "Appointment Reminder ⏰",
                                message = "Don't forget! You have an appointment at ${appointment.hospital} in 1 hour (${formatTime(appointment.scheduledAt)})"
                            )
                        } else {
                            // Elderly receives the reminder (read-only, just shows up)
                            // No action needed - they'll see it in received notifications
                        }
                    }
                },
                onFailure = { /* Handle error silently */ }
            )
        }
    }

    // Manual refresh
    fun refreshAppointments() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val success = appointmentRepository.refreshAppointments(currentUserPhone)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Refresh failed: ${e.message}"
                )
            }
        }
    }

    private fun sendAppointmentNotification(
        receiverPhone: String,
        senderPhone: String,
        title: String,
        message: String
    ) {
        viewModelScope.launch {
            // Using your existing notification system
            notificationRepository.sendNotification(
                Notification(
                    id = "",
                    title = title,
                    message = message,
                    timestamp = System.currentTimeMillis(),
                    readStatus = false,
                    readAt = null,
                    senderPhone = senderPhone,
                    receiverPhone = receiverPhone,
                    type = NotificationType.APPOINTMENT,
                    actionRequired = false,
                    syncStatus = "PENDING_SEND",
                    locallyModified = false
                )
            )
        }
    }

    private fun AppointmentDto.toUiState(): AppointmentUiState {
        Log.d("AppointmentViewModel", "Converting UI State: Appointment (${this.id})")
        return AppointmentUiState(
            id = this.id,
            elderlyPhone = this.elderlyPhone,
            childrenPhone = this.childrenPhone,
            hospital = this.hospital,
            medicalSpeciality = this.medicalSpeciality,
            doctorName = this.doctorName,
            notes = this.notes,
            scheduledAt = this.scheduledAt,
            status = this.status,

            completedAt = this.completedAt,
            cancelledAt = this.cancelledAt,
            cancelledBy = this.cancelledBy,
            cancelledReason = this.cancelledReason,

            originalAppointmentId = this.originalAppointmentId,
            isRebooking = this.isRebooking,

            formattedFullTimestamp = formatFullTimestamp(this.scheduledAt)
        )
    }

    fun formatFullTimestamp(timestamp: Long): String {
        val date = Date(timestamp)
        return SimpleDateFormat("MMM dd, yyyy 'at' h:mm a", Locale.getDefault()).format(date)
    }

    private fun formatTime(timestamp: Long): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
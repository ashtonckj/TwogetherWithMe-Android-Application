package com.ashtonckj.twogetherwithme.feature_notification.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashtonckj.twogetherwithme.core.ui.theme.UserType
import com.ashtonckj.twogetherwithme.core.utils.SessionManager
import com.ashtonckj.twogetherwithme.feature_notification.domain.model.Notification
import com.ashtonckj.twogetherwithme.feature_notification.domain.repository.NotificationRepository
import com.ashtonckj.twogetherwithme.feature_notification.ui.components.NotificationDateFilterType
import com.ashtonckj.twogetherwithme.feature_notification.ui.components.NotificationFilters
import com.ashtonckj.twogetherwithme.feature_notification.ui.components.NotificationTypeFilter
import com.ashtonckj.twogetherwithme.feature_notification.ui.components.PaginationState
import com.ashtonckj.twogetherwithme.feature_notification.ui.uistate.NotificationScreenUiState
import com.ashtonckj.twogetherwithme.feature_notification.ui.uistate.NotificationUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val notificationRepository: NotificationRepository,
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)

    private val _uiState = MutableStateFlow(NotificationScreenUiState())
    val uiState: StateFlow<NotificationScreenUiState> = _uiState.asStateFlow()

    private val _filters = MutableStateFlow(NotificationFilters())
    val filters: StateFlow<NotificationFilters> = _filters.asStateFlow()

    private val _sentPagination = MutableStateFlow(PaginationState())
    val sentPagination: StateFlow<PaginationState> = _sentPagination.asStateFlow()

    private val _receivedPagination = MutableStateFlow(PaginationState())
    val receivedPagination: StateFlow<PaginationState> = _receivedPagination.asStateFlow()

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

    // Cache filtered results to reduce computation
    private var cachedSentNotifications: List<NotificationUiState> = emptyList()
    private var cachedReceivedNotifications: List<NotificationUiState> = emptyList()
    private var lastAppliedFilters = NotificationFilters()

    private val _isOptimisticallyUpdating = MutableStateFlow(false)
    private val _optimisticNotificationId = MutableStateFlow<String?>(null)

    init {
        Log.d("NotificationViewModel", "=== VIEWMODEL INITIALIZING ===")
        refreshFromSession()
    }

    // Refresh data from session (call this after toggling accounts)
    fun refreshFromSession() {
        val phone = currentUserPhone
        if (phone.isEmpty()) {
            Log.e("NotificationViewModel", "No user phone found in session")
            return
        }

        Log.d("NotificationViewModel", "=== REFRESH FROM SESSION START ===")
        Log.d("NotificationViewModel", "Current phone: $phone")
        Log.d("NotificationViewModel", "Linked phone: ${sessionManager.getLinkedPhoneNumber()}")

        _filters.value = NotificationFilters()
        clearFilterCache()
        resetPagination()

        Log.d("NotificationViewModel", "Calling repository.cleanup()")
        notificationRepository.cleanup()

        Log.d("NotificationViewModel", "Calling repository.initialize($phone)")
        notificationRepository.initialize(phone)

        Log.d("NotificationViewModel", "Calling loadNotifications()")
        loadNotifications()

        Log.d("NotificationViewModel", "=== REFRESH FROM SESSION COMPLETE ===")
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("NotificationViewModel", "ViewModel cleared - cleaning up")
        notificationRepository.cleanup()
    }

    private fun loadNotifications() {
        val phone = currentUserPhone
        if (phone.isEmpty()) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                delay(100)

                combine(
                    notificationRepository.getSentNotificationsFlow(phone),
                    notificationRepository.getReceivedNotificationsFlow(phone),
                    _filters,
                    _isOptimisticallyUpdating,
                    _optimisticNotificationId
                ) { sentNotifications, receivedNotifications, currentFilters, isOptimistic, optimisticId ->

                    // Apply optimistic read status if we're in the middle of an update
                    val receivedWithOptimistic = if (isOptimistic && optimisticId != null) {
                        receivedNotifications.map { notification ->
                            if (notification.id == optimisticId) {
                                notification.copy(
                                    readStatus = true,
                                    readAt = System.currentTimeMillis()
                                )
                            } else {
                                notification
                            }
                        }
                    } else {
                        receivedNotifications
                    }

                    val sentUiNotifications = sentNotifications.map { it.toUiState(phone) }
                    val receivedUiNotifications = receivedWithOptimistic.map { it.toUiState(phone) }

                    val filteredSent = if (currentFilters != lastAppliedFilters || cachedSentNotifications.isEmpty()) {
                        applyFilters(sentUiNotifications, currentFilters).also {
                            cachedSentNotifications = it
                        }
                    } else cachedSentNotifications

                    val filteredReceived = if (currentFilters != lastAppliedFilters || cachedReceivedNotifications.isEmpty()) {
                        applyFilters(receivedUiNotifications, currentFilters).also {
                            cachedReceivedNotifications = it
                        }
                    } else cachedReceivedNotifications

                    lastAppliedFilters = currentFilters

                    _sentPagination.value = _sentPagination.value.copy(totalItems = filteredSent.size)
                    _receivedPagination.value = _receivedPagination.value.copy(totalItems = filteredReceived.size)

                    val paginatedSent = applyPagination(filteredSent, _sentPagination.value)
                    val paginatedReceived = applyPagination(filteredReceived, _receivedPagination.value)

                    val unreadReceived = filteredReceived.filter { !it.readStatus }
                        .sortedByDescending { it.timestamp }
                    val readReceived = filteredReceived.filter { it.readStatus }
                        .sortedByDescending { it.readAt ?: it.timestamp }

                    NotificationScreenUiState(
                        sentNotifications = paginatedSent.sortedByDescending { it.timestamp },
                        receivedNotifications = paginatedReceived.sortedByDescending { it.timestamp },
                        unreadReceivedNotifications = unreadReceived,
                        readReceivedNotifications = readReceived,
                        isLoading = false,
                        error = null,
                        isRefreshing = _isRefreshing.value,
                        isOnline = notificationRepository.isNetworkAvailable(),
                        totalCount = sentUiNotifications.size + receivedUiNotifications.size,
                        unreadCount = unreadReceived.size,
                        filteredSentCount = filteredSent.size,
                        filteredReceivedCount = filteredReceived.size,
                        totalSentCount = sentUiNotifications.size,
                        totalReceivedCount = receivedUiNotifications.size
                    )
                }
                    .catch { exception ->
                        Log.e("NotificationViewModel", "Error in notifications flow: ${exception.message}")
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Failed to load notifications: ${exception.message}"
                        )
                    }
                    .collect { newUiState ->
                        _uiState.value = newUiState
                    }
            } catch (e: Exception) {
                Log.e("NotificationViewModel", "Error in loadNotifications: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load notifications: ${e.message}"
                )
            }
        }
    }

    private fun applyFilters(
        notifications: List<NotificationUiState>,
        filters: NotificationFilters
    ): List<NotificationUiState> {
        return notifications.filter { notification ->
            val passesDateFilter = when (filters.dateFilter) {
                is NotificationDateFilterType.All -> true
                is NotificationDateFilterType.ThisMonth -> {
                    val notificationDate = java.time.Instant.ofEpochMilli(notification.timestamp)
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDate()
                    val today = java.time.LocalDate.now()
                    notificationDate.year == today.year && notificationDate.month == today.month
                }
                is NotificationDateFilterType.CustomRange -> {
                    val notificationDate = java.time.Instant.ofEpochMilli(notification.timestamp)
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDate()
                    notificationDate.isAfter(filters.dateFilter.startDate.minusDays(1)) &&
                            notificationDate.isBefore(filters.dateFilter.endDate.plusDays(1))
                }
            }

            val passesTypeFilter = when (filters.typeFilter) {
                is NotificationTypeFilter.All -> true
                is NotificationTypeFilter.Medication -> notification.type.lowercase() == "medication"
                is NotificationTypeFilter.Appointment -> notification.type.lowercase() == "appointment"
                is NotificationTypeFilter.General -> {
                    val type = notification.type.lowercase()
                    type == "general" || type == "default" ||
                            !listOf("medication", "appointment").contains(type)
                }
            }

            passesDateFilter && passesTypeFilter
        }
    }

    private fun applyPagination(
        notifications: List<NotificationUiState>,
        pagination: PaginationState
    ): List<NotificationUiState> {
        val startIndex = pagination.startIndex
        val endIndex = minOf(startIndex + pagination.itemsPerPage, notifications.size)

        return if (startIndex < notifications.size) {
            notifications.subList(startIndex, endIndex)
        } else {
            emptyList()
        }
    }

    fun updateDateFilter(dateFilter: NotificationDateFilterType) {
        _filters.value = _filters.value.copy(dateFilter = dateFilter)
        clearFilterCache()
        resetPagination()
    }

    fun updateTypeFilter(typeFilter: NotificationTypeFilter) {
        _filters.value = _filters.value.copy(typeFilter = typeFilter)
        clearFilterCache()
        resetPagination()
    }

    private fun clearFilterCache() {
        cachedSentNotifications = emptyList()
        cachedReceivedNotifications = emptyList()
    }

    fun updateSentPage(page: Int) {
        _sentPagination.value = _sentPagination.value.copy(currentPage = page)
    }

    fun updateReceivedPage(page: Int) {
        _receivedPagination.value = _receivedPagination.value.copy(currentPage = page)
    }

    private fun resetPagination() {
        _sentPagination.value = PaginationState()
        _receivedPagination.value = PaginationState()
    }

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            try {
                // Set flag to prevent flow from overwriting
                _isOptimisticallyUpdating.value = true
                _optimisticNotificationId.value = notificationId

                // Update the repository immediately (this updates Room)
                val success = notificationRepository.markAsRead(currentUserPhone, notificationId)

                if (!success) {
                    _uiState.value = _uiState.value.copy(error = "Failed to mark notification as read")
                }

                // Give Room a moment to emit the updated data
                delay(100)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            } finally {
                // Reset the flag
                _isOptimisticallyUpdating.value = false
                _optimisticNotificationId.value = null
            }
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            try {
                // Set flag to prevent flow from overwriting
                _isOptimisticallyUpdating.value = true

                // Update the repository immediately (this updates Room)
                val success = notificationRepository.markAllAsRead(currentUserPhone)

                if (!success) {
                    _uiState.value = _uiState.value.copy(error = "Failed to mark all notifications as read")
                }

                // Give Room a moment to emit the updated data
                delay(150)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            } finally {
                // Reset the flag
                _isOptimisticallyUpdating.value = false
            }
        }
    }


    fun getUnreadCount(): StateFlow<Int> {
        return notificationRepository.getUnreadCount(currentUserPhone)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0
            )
    }

    fun refreshNotifications() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _uiState.value = _uiState.value.copy(isRefreshing = true, error = null)

            try {
                // Clean up old listeners first
                notificationRepository.cleanup()

                notificationRepository.initialize(currentUserPhone)

                val success = notificationRepository.refreshNotifications(currentUserPhone)
                clearFilterCache()

                if (!success && !notificationRepository.isNetworkAvailable()) {
                    _uiState.value = _uiState.value.copy(
                        error = "Offline - showing local notifications"
                    )
                    delay(3000)
                    clearError()
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Refresh failed: ${e.message}"
                )
            } finally {
                _isRefreshing.value = false
                _uiState.value = _uiState.value.copy(isRefreshing = false)
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun Notification.toUiState(currentUserPhone: String): NotificationUiState {
        val isSentByCurrentUser = this.senderPhone == currentUserPhone
        val canMarkAsRead = this.receiverPhone == currentUserPhone && !this.readStatus

        return NotificationUiState(
            id = this.id,
            title = this.title,
            message = this.message,
            timestamp = this.timestamp,
            readStatus = this.readStatus,
            readAt = this.readAt,
            senderPhone = this.senderPhone,
            receiverPhone = this.receiverPhone,
            type = this.type.name,
            actionRequired = this.actionRequired,
            formattedTimestamp = formatTimestamp(this.timestamp),
            formattedFullTimestamp = formatFullTimestamp(this.timestamp),
            isSentByCurrentUser = isSentByCurrentUser,
            canMarkAsRead = canMarkAsRead
        )
    }

    private fun formatTimestamp(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp

        return when {
            diff < 60_000 -> "Just now"
            diff < 3600_000 -> "${diff / 60_000}m ago"
            diff < 86400_000 -> "${diff / 3600_000}h ago"
            diff < 604800_000 -> "${diff / 86400_000}d ago"
            else -> {
                val date = Date(timestamp)
                SimpleDateFormat("MMM dd", Locale.getDefault()).format(date)
            }
        }
    }

    private fun formatFullTimestamp(timestamp: Long): String {
        val date = Date(timestamp)
        return SimpleDateFormat("MMM dd, yyyy 'at' h:mm a", Locale.getDefault()).format(date)
    }
}
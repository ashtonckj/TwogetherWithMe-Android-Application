package com.ashtonckj.twogetherwithme.feature_notification.ui.uistate

data class NotificationScreenUiState(
    val sentNotifications: List<NotificationUiState> = emptyList(),
    val receivedNotifications: List<NotificationUiState> = emptyList(),
    val unreadReceivedNotifications: List<NotificationUiState> = emptyList(),
    val readReceivedNotifications: List<NotificationUiState> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isRefreshing: Boolean = false,
    val isOnline: Boolean = true,
    val totalCount: Int = 0,
    val unreadCount: Int = 0,
    // New fields for filtering and pagination
    val filteredSentCount: Int = 0,
    val filteredReceivedCount: Int = 0,
    val totalSentCount: Int = 0,
    val totalReceivedCount: Int = 0
)
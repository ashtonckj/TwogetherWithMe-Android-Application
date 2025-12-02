package com.ashtonckj.twogetherwithme.feature_notification.ui.uistate

data class NotificationUiState(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: Long = 0L,
    val readStatus: Boolean = false,
    val readAt: Long? = null,
    val senderPhone: String = "",
    val receiverPhone: String = "",
    val type: String = "GENERAL",
    val actionRequired: Boolean = false,
    val formattedTimestamp: String = "",
    val formattedFullTimestamp: String = "",
    val isSentByCurrentUser: Boolean = false, // Helper for UI
    val canMarkAsRead: Boolean = false // Helper for UI - only receiver can mark as read
)
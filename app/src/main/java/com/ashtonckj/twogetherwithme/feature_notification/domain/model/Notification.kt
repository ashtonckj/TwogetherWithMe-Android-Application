package com.ashtonckj.twogetherwithme.feature_notification.domain.model

data class Notification(
    val id: String = "",
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val readStatus: Boolean = false,
    val readAt: Long? = null,
    val senderPhone: String,
    val receiverPhone: String,
    val type: NotificationType,
    val actionRequired: Boolean = false,
    val syncStatus: String = "SYNCED",
    val locallyModified: Boolean = false
)
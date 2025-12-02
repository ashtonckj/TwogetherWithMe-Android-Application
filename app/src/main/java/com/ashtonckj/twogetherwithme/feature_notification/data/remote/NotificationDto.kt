package com.ashtonckj.twogetherwithme.feature_notification.data.remote

data class NotificationDto(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: Long = 0L,
    val readStatus: Boolean = false,
    val readAt: Long? = null,
    val senderPhone: String = "",
    val receiverPhone: String = "",
    val type: String = "GENERAL", // String for Firestore
    val actionRequired: Boolean = false,
    val syncStatus: String = "SYNCED",
    val locallyModified: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
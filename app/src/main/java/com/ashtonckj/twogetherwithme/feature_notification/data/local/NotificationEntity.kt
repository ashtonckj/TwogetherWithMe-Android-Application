package com.ashtonckj.twogetherwithme.feature_notification.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ashtonckj.twogetherwithme.feature_notification.domain.model.NotificationType

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val timestamp: Long,
    val readStatus: Boolean,
    val readAt: Long?,
    val senderPhone: String,
    val receiverPhone: String,
    val type: NotificationType,
    val actionRequired: Boolean,
    val syncStatus: String = "SYNCED", // SYNCED, PENDING_READ, PENDING_SEND
    val locallyModified: Boolean = false // Track if modified offline
)
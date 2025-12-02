package com.ashtonckj.twogetherwithme.feature_notification.data.mapper

import com.ashtonckj.twogetherwithme.feature_notification.data.local.NotificationEntity
import com.ashtonckj.twogetherwithme.feature_notification.data.remote.NotificationDto
import com.ashtonckj.twogetherwithme.feature_notification.domain.model.Notification
import com.ashtonckj.twogetherwithme.feature_notification.domain.model.NotificationType

// Domain -> Entity (Room)
fun Notification.toEntity(): NotificationEntity =
    NotificationEntity(
        id = id,
        title = title,
        message = message,
        timestamp = timestamp,
        readStatus = readStatus,
        readAt = readAt,
        senderPhone = senderPhone,
        receiverPhone = receiverPhone,
        type = type, // enum works directly
        actionRequired = actionRequired,
        syncStatus = syncStatus,
        locallyModified = locallyModified
    )

// Entity -> Domain
fun NotificationEntity.toDomain(): Notification =
    Notification(
        id = id,
        title = title,
        message = message,
        timestamp = timestamp,
        readStatus = readStatus,
        readAt = readAt,
        senderPhone = senderPhone,
        receiverPhone = receiverPhone,
        type = type,
        actionRequired = actionRequired,
        syncStatus = syncStatus,
        locallyModified = locallyModified
    )

// Domain -> DTO (Firestore)
fun Notification.toDto(): NotificationDto =
    NotificationDto(
        id = id,
        title = title,
        message = message,
        timestamp = timestamp,
        readStatus = readStatus,
        readAt = readAt,
        senderPhone = senderPhone,
        receiverPhone = receiverPhone,
        type = type.name, // enum -> String
        actionRequired = actionRequired,
        syncStatus = syncStatus,
        locallyModified = locallyModified,
        updatedAt = System.currentTimeMillis()
    )

// DTO -> Domain
fun NotificationDto.toDomain(): Notification =
    Notification(
        id = id,
        title = title,
        message = message,
        timestamp = timestamp,
        readStatus = readStatus,
        readAt = readAt,
        senderPhone = senderPhone,
        receiverPhone = receiverPhone,
        type = try {
            NotificationType.valueOf(type.uppercase())
        } catch (e: IllegalArgumentException) {
            NotificationType.GENERAL
        },
        actionRequired = actionRequired,
        syncStatus = syncStatus,
        locallyModified = locallyModified
    )

// DTO -> Entity (for caching remote data locally)
fun NotificationDto.toEntity(
    syncStatus: String = "SYNCED",
    locallyModified: Boolean = false
): NotificationEntity =
    NotificationEntity(
        id = id,
        title = title,
        message = message,
        timestamp = timestamp,
        readStatus = readStatus,
        readAt = readAt,
        senderPhone = senderPhone,
        receiverPhone = receiverPhone,
        type = try {
            NotificationType.valueOf(type.uppercase())
        } catch (e: IllegalArgumentException) {
            NotificationType.GENERAL
        },
        actionRequired = actionRequired,
        syncStatus = syncStatus,
        locallyModified = locallyModified
    )

// Entity -> DTO (for pushing local data to remote)
fun NotificationEntity.toDto(): NotificationDto =
    NotificationDto(
        id = id,
        title = title,
        message = message,
        timestamp = timestamp,
        readStatus = readStatus,
        readAt = readAt,
        senderPhone = senderPhone,
        receiverPhone = receiverPhone,
        type = type.name,
        actionRequired = actionRequired,
        syncStatus = syncStatus,
        locallyModified = locallyModified,
        updatedAt = System.currentTimeMillis()
    )
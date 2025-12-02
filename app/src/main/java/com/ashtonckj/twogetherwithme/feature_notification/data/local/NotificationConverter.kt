package com.ashtonckj.twogetherwithme.feature_notification.data.local

import androidx.room.TypeConverter
import com.ashtonckj.twogetherwithme.feature_notification.domain.model.NotificationType

class NotificationConverter {
    @TypeConverter
    fun fromNotificationType(type: NotificationType): String {
        return type.name
    }

    @TypeConverter
    fun toNotificationType(type: String): NotificationType {
        return NotificationType.valueOf(type)
    }
}
package com.ashtonckj.twogetherwithme.feature_notification.domain.repository

import com.ashtonckj.twogetherwithme.feature_notification.domain.model.Notification
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun initialize(userPhone: String)
    suspend fun getLocalNotifications(userPhone: String): List<Notification>

    // New methods for sent/received
    suspend fun getSentNotifications(userPhone: String): List<Notification>
    suspend fun getReceivedNotifications(userPhone: String): List<Notification>
    fun getSentNotificationsFlow(userPhone: String): Flow<List<Notification>>
    fun getReceivedNotificationsFlow(userPhone: String): Flow<List<Notification>>

    fun getNotificationsFlow(userPhone: String): Flow<List<Notification>>
    suspend fun sendNotification(notification: Notification): Boolean
    suspend fun markAsRead(userPhone: String, notificationId: String): Boolean
    suspend fun markAllAsRead(userPhone: String): Boolean
    fun getUnreadCount(userPhone: String): Flow<Int>
    suspend fun refreshNotifications(userPhone: String): Boolean
    suspend fun clearLocalAndRefresh(userPhone: String): Boolean
    fun cleanup()
    fun isNetworkAvailable(): Boolean
}
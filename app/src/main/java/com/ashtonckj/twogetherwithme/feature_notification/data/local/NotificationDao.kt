package com.ashtonckj.twogetherwithme.feature_notification.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {

    // ===== UPDATED METHODS FOR SENDER/RECEIVER PATTERN =====
    @Query("""
        SELECT * FROM notifications 
        WHERE (senderPhone = :userPhone OR receiverPhone = :userPhone)
        ORDER BY timestamp DESC
    """)
    fun getNotificationsFlow(userPhone: String): Flow<List<NotificationEntity>>

    @Query("""
        SELECT COUNT(*) FROM notifications 
        WHERE receiverPhone = :userPhone 
        AND readStatus = 0
    """)
    fun getUnreadCountFlow(userPhone: String): Flow<Int>

    // ===== NEW METHODS FOR 3-DAY FILTERING WITH SENDER/RECEIVER =====
    @Query("""
        SELECT * FROM notifications 
        WHERE (senderPhone = :userPhone OR receiverPhone = :userPhone)
        AND timestamp > :cutoffTime 
        ORDER BY timestamp DESC
    """)
    fun getNotificationsFlowWithinDays(userPhone: String, cutoffTime: Long): Flow<List<NotificationEntity>>

    @Query("""
        SELECT COUNT(*) FROM notifications 
        WHERE receiverPhone = :userPhone 
        AND readStatus = 0 
        AND timestamp > :cutoffTime
    """)
    fun getUnreadCountFlowWithinDays(userPhone: String, cutoffTime: Long): Flow<Int>

    @Query("""
        SELECT * FROM notifications 
        WHERE (senderPhone = :userPhone OR receiverPhone = :userPhone)
        AND timestamp > :cutoffTime 
        ORDER BY timestamp DESC
    """)
    suspend fun getNotificationsListWithinDays(userPhone: String, cutoffTime: Long): List<NotificationEntity>

    // ===== SENT/RECEIVED SPECIFIC QUERIES =====
    @Query("""
        SELECT * FROM notifications 
        WHERE senderPhone = :userPhone 
        AND timestamp > :cutoffTime
        ORDER BY timestamp DESC
    """)
    suspend fun getSentNotifications(userPhone: String, cutoffTime: Long): List<NotificationEntity>

    @Query("""
        SELECT * FROM notifications 
        WHERE receiverPhone = :userPhone 
        AND timestamp > :cutoffTime
        ORDER BY timestamp DESC
    """)
    suspend fun getReceivedNotifications(userPhone: String, cutoffTime: Long): List<NotificationEntity>

    @Query("""
        SELECT * FROM notifications 
        WHERE senderPhone = :userPhone 
        AND timestamp > :cutoffTime
        ORDER BY timestamp DESC
    """)
    fun getSentNotificationsFlow(userPhone: String, cutoffTime: Long): Flow<List<NotificationEntity>>

    @Query("""
        SELECT * FROM notifications 
        WHERE receiverPhone = :userPhone 
        AND timestamp > :cutoffTime
        ORDER BY timestamp DESC
    """)
    fun getReceivedNotificationsFlow(userPhone: String, cutoffTime: Long): Flow<List<NotificationEntity>>

    // ===== INSERT METHODS =====
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notifications: List<NotificationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity)

    // ===== DELETION METHODS (UPDATED) =====
    @Query("""
        DELETE FROM notifications 
        WHERE (senderPhone = :userPhone OR receiverPhone = :userPhone)
        AND id NOT IN (:keepIds)
    """)
    suspend fun deleteNotificationsNotInList(userPhone: String, keepIds: List<String>)

    @Query("DELETE FROM notifications WHERE timestamp < :cutoffTime")
    suspend fun deleteOldNotifications(cutoffTime: Long): Int

    @Query("""
        DELETE FROM notifications 
        WHERE (senderPhone = :userPhone OR receiverPhone = :userPhone)
    """)
    suspend fun clearAllNotifications(userPhone: String)

    // ===== ENHANCED SYNC METHOD (UPDATED) =====
    @Transaction
    suspend fun syncNotificationsForUser(
        userPhone: String,
        newNotifications: List<NotificationEntity>,
        cutoffTime: Long
    ) {
        insertAll(newNotifications)

        val firebaseIds = newNotifications.map { it.id }
        if (firebaseIds.isNotEmpty()) {
            deleteNotificationsNotInFirebaseResult(userPhone, firebaseIds, cutoffTime)
        } else {
            deleteAllWithinTimeframe(userPhone, cutoffTime)
        }

        deleteOldNotifications(cutoffTime)
    }

    @Query("""
        DELETE FROM notifications 
        WHERE (senderPhone = :userPhone OR receiverPhone = :userPhone)
        AND timestamp > :cutoffTime 
        AND id NOT IN (:firebaseIds)
        AND syncStatus = 'SYNCED'
    """)
    suspend fun deleteNotificationsNotInFirebaseResult(
        userPhone: String,
        firebaseIds: List<String>,
        cutoffTime: Long
    )

    @Query("""
        DELETE FROM notifications 
        WHERE (senderPhone = :userPhone OR receiverPhone = :userPhone)
        AND timestamp > :cutoffTime 
        AND syncStatus = 'SYNCED'
    """)
    suspend fun deleteAllWithinTimeframe(userPhone: String, cutoffTime: Long)

    // ===== READ STATUS METHODS (UPDATED - ONLY RECEIVER CAN MARK AS READ) =====
    @Query("""
        UPDATE notifications 
        SET readStatus = 1, readAt = :readAt, syncStatus = :syncStatus, locallyModified = 1 
        WHERE id = :notificationId 
        AND receiverPhone = :userPhone
    """)
    suspend fun markAsReadOffline(notificationId: String, userPhone: String, readAt: Long, syncStatus: String = "PENDING_READ")

    @Query("""
        UPDATE notifications 
        SET readStatus = 1, readAt = :readAt 
        WHERE id = :notificationId 
        AND receiverPhone = :userPhone
    """)
    suspend fun markAsRead(notificationId: String, userPhone: String, readAt: Long)

    @Query("""
        UPDATE notifications 
        SET readStatus = 1, readAt = :readAt, syncStatus = :syncStatus, locallyModified = 1 
        WHERE receiverPhone = :userPhone 
        AND readStatus = 0
    """)
    suspend fun markAllAsReadOffline(userPhone: String, readAt: Long, syncStatus: String = "PENDING_READ")

    @Query("""
        UPDATE notifications 
        SET readStatus = 1, readAt = :readAt 
        WHERE receiverPhone = :userPhone 
        AND readStatus = 0
    """)
    suspend fun markAllAsRead(userPhone: String, readAt: Long)

    // ===== SYNC METHODS =====
    @Query("SELECT * FROM notifications WHERE syncStatus = 'PENDING_READ' OR syncStatus = 'PENDING_SEND'")
    suspend fun getPendingSync(): List<NotificationEntity>

    @Query("UPDATE notifications SET syncStatus = 'SYNCED', locallyModified = 0 WHERE id = :id")
    suspend fun markAsSynced(id: String)

    @Query("DELETE FROM notifications WHERE timestamp < :cutoffTime AND syncStatus = 'SYNCED'")
    suspend fun deleteOldSyncedNotifications(cutoffTime: Long)

    @Query("""
        DELETE FROM notifications 
        WHERE (senderPhone = :userPhone OR receiverPhone = :userPhone)
        AND syncStatus = 'SYNCED' 
        AND locallyModified = 0
    """)
    suspend fun clearSyncedNotifications(userPhone: String)

    // ===== DEBUG METHODS (UPDATED) =====
    @Query("""
        SELECT COUNT(*) FROM notifications 
        WHERE (senderPhone = :userPhone OR receiverPhone = :userPhone)
    """)
    suspend fun getTotalCount(userPhone: String): Int

    @Query("""
        SELECT * FROM notifications 
        WHERE (senderPhone = :userPhone OR receiverPhone = :userPhone)
        ORDER BY timestamp DESC LIMIT 5
    """)
    suspend fun getRecentNotifications(userPhone: String): List<NotificationEntity>

    @Query("""
        SELECT * FROM notifications 
        WHERE (senderPhone = :userPhone OR receiverPhone = :userPhone)
        ORDER BY timestamp DESC
    """)
    suspend fun getNotificationsList(userPhone: String): List<NotificationEntity>
}
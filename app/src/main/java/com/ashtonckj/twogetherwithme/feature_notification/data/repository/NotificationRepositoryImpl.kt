package com.ashtonckj.twogetherwithme.feature_notification.data.repository

import android.content.Context
import android.util.Log
import com.ashtonckj.twogetherwithme.core.network.NetworkMonitor
import com.ashtonckj.twogetherwithme.core.utils.SessionManager
import com.ashtonckj.twogetherwithme.feature_notification.data.local.NotificationDao
import com.ashtonckj.twogetherwithme.feature_notification.data.mapper.toDomain
import com.ashtonckj.twogetherwithme.feature_notification.data.mapper.toDto
import com.ashtonckj.twogetherwithme.feature_notification.data.mapper.toEntity
import com.ashtonckj.twogetherwithme.feature_notification.data.remote.NotificationDto
import com.ashtonckj.twogetherwithme.feature_notification.domain.model.Notification
import com.ashtonckj.twogetherwithme.feature_notification.domain.repository.NotificationRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val notificationDao: NotificationDao,
    private val sessionManager: SessionManager,
    @ApplicationContext private val context: Context
) : NotificationRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val networkMonitor = NetworkMonitor(context)
    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private var currentUserPhone: String = ""
    private var firestoreListeners: MutableList<ListenerRegistration> = mutableListOf()
    private var isInitializing = false  // ADD THIS FLAG

    companion object {
        private const val THREE_DAYS_MILLIS = 3 * 24 * 60 * 60 * 1000L
    }

    override fun initialize(userPhone: String) {
        // ADD THIS CHECK
        if (isInitializing) {
            Log.d("NotificationRepository", "Already initializing - skipping duplicate call")
            return
        }

        isInitializing = true
        currentUserPhone = userPhone
        networkMonitor.startMonitoring()
        Log.d("NotificationRepository", "Initialized with userPhone: $userPhone")

        // Setup Firestore real-time listeners
        setupFirestoreListeners(userPhone)

        // Monitor network changes and sync when online
        repositoryScope.launch {
            var previousState: Boolean? = null

            networkMonitor.isAvailable.collect { isAvailable ->
                Log.d("NotificationRepository", "Network status changed: $isAvailable")

                when {
                    isAvailable && previousState == false && currentUserPhone.isNotEmpty() -> {
                        Log.d("NotificationRepository", "Network came back online - syncing pending changes")
                        try {
                            syncPendingChanges()
                            cleanupOldNotifications()
                        } catch (e: Exception) {
                            Log.e("NotificationRepository", "Auto-sync failed: ${e.message}")
                        }
                    }
                    !isAvailable && previousState == true -> {
                        Log.d("NotificationRepository", "Network went offline - switching to offline mode")
                        try {
                            cleanupOldNotifications()
                        } catch (e: Exception) {
                            Log.e("NotificationRepository", "Error in offline mode: ${e.message}")
                        }
                    }
                    isAvailable && previousState == null && currentUserPhone.isNotEmpty() -> {
                        Log.d("NotificationRepository", "Initial network check - online, syncing")
                        try {
                            syncPendingChanges()
                            cleanupOldNotifications()
                        } catch (e: Exception) {
                            Log.e("NotificationRepository", "Initial sync failed: ${e.message}")
                        }
                    }
                    !isAvailable && previousState == null -> {
                        Log.d("NotificationRepository", "Initial network check - offline")
                        cleanupOldNotifications()
                    }
                }
                previousState = isAvailable
            }
        }

        isInitializing = false
    }

    // NEW: Setup Firestore real-time snapshot listeners
    private fun setupFirestoreListeners(userPhone: String) {
        Log.d("NotificationRepository", "=== SETTING UP LISTENERS ===")
        Log.d("NotificationRepository", "User: $userPhone")
        Log.d("NotificationRepository", "Linked: ${sessionManager.getLinkedPhoneNumber()}")
        Log.d("NotificationRepository", "Existing listeners before cleanup: ${firestoreListeners.size}")

        removeFirestoreListeners()

        if (!isNetworkAvailable()) {
            Log.d("NotificationRepository", "Offline - skipping listener setup")
            return
        }

        val threeDaysAgo = System.currentTimeMillis() - THREE_DAYS_MILLIS
        val linkedPhone = sessionManager.getLinkedPhoneNumber()

        // Listener 1: Current user's notifications
        val currentUserListener = firestore.collection("users")
            .document(userPhone)
            .collection("notifications")
            .whereGreaterThan("timestamp", threeDaysAgo)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("NotificationRepository", "Listener error (current user): ${error.message}")
                    return@addSnapshotListener
                }

                snapshot?.let { querySnapshot ->
                    repositoryScope.launch {
                        try {
                            val notifications = querySnapshot.documents.mapNotNull { doc ->
                                try {
                                    doc.toObject(NotificationDto::class.java)?.copy(id = doc.id)
                                } catch (e: Exception) {
                                    Log.e("NotificationRepository", "Parse error: ${e.message}")
                                    null
                                }
                            }

                            val entities = notifications.map {
                                it.toEntity(syncStatus = "SYNCED", locallyModified = false)
                            }

                            // Insert/update in local database
                            entities.forEach { notificationDao.insert(it) }
                            cleanupOldNotifications()

                            Log.d("NotificationRepository", "Real-time update: ${entities.size} notifications from current user")
                        } catch (e: Exception) {
                            Log.e("NotificationRepository", "Error processing snapshot: ${e.message}")
                        }
                    }
                }
            }
        firestoreListeners.add(currentUserListener)

        // Listener 2: Linked user's notifications (if exists)
        if (!linkedPhone.isNullOrEmpty()) {
            val linkedUserListener = firestore.collection("users")
                .document(linkedPhone)
                .collection("notifications")
                .whereGreaterThan("timestamp", threeDaysAgo)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("NotificationRepository", "Listener error (linked user): ${error.message}")
                        return@addSnapshotListener
                    }

                    snapshot?.let { querySnapshot ->
                        repositoryScope.launch {
                            try {
                                val notifications = querySnapshot.documents.mapNotNull { doc ->
                                    try {
                                        val dto = doc.toObject(NotificationDto::class.java)?.copy(id = doc.id)
                                        // Only include if current user is sender or receiver
                                        if (dto != null && (dto.senderPhone == userPhone || dto.receiverPhone == userPhone)) {
                                            dto
                                        } else null
                                    } catch (e: Exception) {
                                        Log.e("NotificationRepository", "Parse error: ${e.message}")
                                        null
                                    }
                                }

                                val entities = notifications.map {
                                    it.toEntity(syncStatus = "SYNCED", locallyModified = false)
                                }

                                // Insert/update in local database
                                entities.forEach { notificationDao.insert(it) }
                                cleanupOldNotifications()

                                Log.d("NotificationRepository", "Real-time update: ${entities.size} notifications from linked user")
                            } catch (e: Exception) {
                                Log.e("NotificationRepository", "Error processing snapshot: ${e.message}")
                            }
                        }
                    }
                }
            firestoreListeners.add(linkedUserListener)
        }

        Log.d("NotificationRepository", "Firestore listeners setup complete (${firestoreListeners.size} listeners)")
    }

    private fun removeFirestoreListeners() {
        Log.d("NotificationRepository", "=== REMOVING ${firestoreListeners.size} LISTENERS ===")
        firestoreListeners.forEach { it.remove() }
        firestoreListeners.clear()
        Log.d("NotificationRepository", "Listeners cleared. Count now: ${firestoreListeners.size}")
    }

    override suspend fun getLocalNotifications(userPhone: String): List<Notification> {
        return try {
            cleanupOldNotifications()
            val entities = notificationDao.getNotificationsListWithinDays(
                userPhone,
                System.currentTimeMillis() - THREE_DAYS_MILLIS
            )
            entities.map { it.toDomain() }
        } catch (e: Exception) {
            Log.e("NotificationRepository", "Error getting local notifications: ${e.message}")
            emptyList()
        }
    }

    override suspend fun getSentNotifications(userPhone: String): List<Notification> {
        return try {
            cleanupOldNotifications()
            val entities = notificationDao.getSentNotifications(
                userPhone,
                System.currentTimeMillis() - THREE_DAYS_MILLIS
            )
            entities.map { it.toDomain() }
        } catch (e: Exception) {
            Log.e("NotificationRepository", "Error getting sent notifications: ${e.message}")
            emptyList()
        }
    }

    override suspend fun getReceivedNotifications(userPhone: String): List<Notification> {
        return try {
            cleanupOldNotifications()
            val entities = notificationDao.getReceivedNotifications(
                userPhone,
                System.currentTimeMillis() - THREE_DAYS_MILLIS
            )
            entities.map { it.toDomain() }
        } catch (e: Exception) {
            Log.e("NotificationRepository", "Error getting received notifications: ${e.message}")
            emptyList()
        }
    }

    override fun getSentNotificationsFlow(userPhone: String): Flow<List<Notification>> {
        return notificationDao.getSentNotificationsFlow(
            userPhone,
            System.currentTimeMillis() - THREE_DAYS_MILLIS
        )
            .map { entities -> entities.map { it.toDomain() } }
            .catch { exception ->
                Log.e("NotificationRepository", "Sent flow error: ${exception.message}")
                emit(emptyList())
            }
    }

    override fun getReceivedNotificationsFlow(userPhone: String): Flow<List<Notification>> {
        return notificationDao.getReceivedNotificationsFlow(
            userPhone,
            System.currentTimeMillis() - THREE_DAYS_MILLIS
        )
            .map { entities -> entities.map { it.toDomain() } }
            .catch { exception ->
                Log.e("NotificationRepository", "Received flow error: ${exception.message}")
                emit(emptyList())
            }
    }

    override fun cleanup() {
        isInitializing = false
        removeFirestoreListeners()
        networkMonitor.stopMonitoring()
    }

    override fun isNetworkAvailable(): Boolean = networkMonitor.isAvailable.value

    override fun getNotificationsFlow(userPhone: String): Flow<List<Notification>> {
        return combine(
            notificationDao.getNotificationsFlowWithinDays(
                userPhone,
                System.currentTimeMillis() - THREE_DAYS_MILLIS
            ),
            networkMonitor.isAvailable
        ) { entities, isOnline ->
            entities.map { it.toDomain() }
        }.catch { exception ->
            Log.e("NotificationRepository", "Flow error: ${exception.message}")
            emit(emptyList())
        }
    }

    private suspend fun cleanupOldNotifications() {
        try {
            val threeDaysAgo = System.currentTimeMillis() - THREE_DAYS_MILLIS
            val deletedCount = notificationDao.deleteOldNotifications(threeDaysAgo)
            if (deletedCount > 0) {
                Log.d("NotificationRepository", "Cleaned up $deletedCount old notifications")
            }
        } catch (e: Exception) {
            Log.e("NotificationRepository", "Cleanup error: ${e.message}")
        }
    }

    override suspend fun markAsRead(userPhone: String, notificationId: String): Boolean {
        return try {
            val readAt = System.currentTimeMillis()

            // UPDATE LOCAL DATABASE FIRST (immediate UI update)
            notificationDao.markAsRead(notificationId, userPhone, readAt)

            // THEN sync to Firestore in background
            if (isNetworkAvailable()) {
                try {
                    val linkedPhone = sessionManager.getLinkedPhoneNumber()
                    val updateData = mapOf(
                        "readStatus" to true,
                        "readAt" to readAt
                    )

                    // Update in current user's collection
                    firestore.collection("users")
                        .document(userPhone)
                        .collection("notifications")
                        .document(notificationId)
                        .update(updateData)
                        .await()

                    // Update in linked user's collection if exists
                    if (!linkedPhone.isNullOrEmpty()) {
                        firestore.collection("users")
                            .document(linkedPhone)
                            .collection("notifications")
                            .document(notificationId)
                            .update(updateData)
                            .await()
                    }

                    Log.d("NotificationRepository", "Marked as read in Firestore: $notificationId")
                } catch (e: Exception) {
                    Log.e("NotificationRepository", "Firebase update failed, marked offline: ${e.message}")
                    // Already updated locally, mark for sync later
                    notificationDao.markAsReadOffline(notificationId, userPhone, readAt)
                }
            } else {
                // Mark for sync when online
                notificationDao.markAsReadOffline(notificationId, userPhone, readAt)
            }
            true
        } catch (e: Exception) {
            Log.e("NotificationRepository", "Mark as read error: ${e.message}")
            false
        }
    }

    override suspend fun markAllAsRead(userPhone: String): Boolean {
        val readAt = System.currentTimeMillis()
        return try {
            // UPDATE LOCAL DATABASE FIRST (immediate UI update)
            notificationDao.markAllAsRead(userPhone, readAt)

            // THEN sync to Firestore in background
            if (isNetworkAvailable()) {
                try {
                    val threeDaysAgo = System.currentTimeMillis() - THREE_DAYS_MILLIS
                    val linkedPhone = sessionManager.getLinkedPhoneNumber()

                    // Query unread notifications from current user
                    val currentUserQuery = firestore.collection("users")
                        .document(userPhone)
                        .collection("notifications")
                        .whereEqualTo("readStatus", false)
                        .whereEqualTo("receiverPhone", userPhone)
                        .whereGreaterThan("timestamp", threeDaysAgo)
                        .get()
                        .await()

                    val batch = firestore.batch()
                    val updateData = mapOf("readStatus" to true, "readAt" to readAt)

                    currentUserQuery.documents.forEach { doc ->
                        batch.update(doc.reference, updateData)
                    }

                    // Update in linked user's collection if exists
                    if (!linkedPhone.isNullOrEmpty()) {
                        val linkedUserQuery = firestore.collection("users")
                            .document(linkedPhone)
                            .collection("notifications")
                            .whereEqualTo("readStatus", false)
                            .whereEqualTo("receiverPhone", userPhone)
                            .whereGreaterThan("timestamp", threeDaysAgo)
                            .get()
                            .await()

                        linkedUserQuery.documents.forEach { doc ->
                            batch.update(doc.reference, updateData)
                        }
                    }

                    if (currentUserQuery.documents.isNotEmpty()) {
                        batch.commit().await()
                    }

                    Log.d("NotificationRepository", "Marked all as read in Firestore")
                } catch (e: Exception) {
                    Log.e("NotificationRepository", "Batch update failed, marked offline: ${e.message}")
                    // Already updated locally, mark for sync later
                    notificationDao.markAllAsReadOffline(userPhone, readAt)
                }
            } else {
                notificationDao.markAllAsReadOffline(userPhone, readAt)
            }
            true
        } catch (e: Exception) {
            Log.e("NotificationRepository", "Mark all as read error: ${e.message}")
            false
        }
    }

    private suspend fun syncPendingChanges() {
        if (!isNetworkAvailable() || currentUserPhone.isEmpty()) return

        try {
            val pendingNotifications = notificationDao.getPendingSync()
            Log.d("NotificationRepository", "Syncing ${pendingNotifications.size} pending notifications")

            val linkedPhone = sessionManager.getLinkedPhoneNumber()

            for (notification in pendingNotifications) {
                try {
                    if (notification.senderPhone.isEmpty() || notification.receiverPhone.isEmpty()) {
                        Log.e("NotificationRepository", "Skipping invalid notification ${notification.id} - empty phone")
                        notificationDao.markAsSynced(notification.id)  // Mark as synced to avoid retry loop
                        continue
                    }

                    when (notification.syncStatus) {
                        "PENDING_READ" -> {
                            val updateData = mapOf(
                                "readStatus" to notification.readStatus,
                                "readAt" to notification.readAt
                            )

                            // Update current user
                            firestore.collection("users")
                                .document(currentUserPhone)
                                .collection("notifications")
                                .document(notification.id)
                                .update(updateData)
                                .await()

                            // Update linked user if exists
                            if (!linkedPhone.isNullOrEmpty()) {
                                firestore.collection("users")
                                    .document(linkedPhone)
                                    .collection("notifications")
                                    .document(notification.id)
                                    .update(updateData)
                                    .await()
                            }

                            notificationDao.markAsSynced(notification.id)
                        }
                        "PENDING_SEND" -> {
                            val dto = notification.toDto()

                            // Store in sender's collection
                            firestore.collection("users")
                                .document(notification.senderPhone)
                                .collection("notifications")
                                .document(notification.id)
                                .set(dto)
                                .await()

                            // Store in receiver's collection
                            firestore.collection("users")
                                .document(notification.receiverPhone)
                                .collection("notifications")
                                .document(notification.id)
                                .set(dto)
                                .await()

                            notificationDao.markAsSynced(notification.id)
                        }
                    }
                } catch (e: Exception) {
                    Log.e("NotificationRepository", "Failed to sync ${notification.id}: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e("NotificationRepository", "Sync error: ${e.message}")
        }
    }

    override suspend fun sendNotification(notification: Notification): Boolean {
        return try {
            val notificationId = UUID.randomUUID().toString()
            val notificationWithId = notification.copy(
                id = notificationId,
                timestamp = System.currentTimeMillis()
            )

            if (isNetworkAvailable()) {
                try {
                    val dto = notificationWithId.toDto()

                    // Store in both sender and receiver collections
                    firestore.collection("users")
                        .document(notification.senderPhone)
                        .collection("notifications")
                        .document(notificationId)
                        .set(dto)
                        .await()

                    firestore.collection("users")
                        .document(notification.receiverPhone)
                        .collection("notifications")
                        .document(notificationId)
                        .set(dto)
                        .await()

                    val entity = notificationWithId.toEntity()
                    notificationDao.insert(entity)
                } catch (e: Exception) {
                    Log.e("NotificationRepository", "Send failed, storing offline: ${e.message}")
                    val entity = notificationWithId.toEntity().copy(syncStatus = "PENDING_SEND")
                    notificationDao.insert(entity)
                }
            } else {
                val entity = notificationWithId.toEntity().copy(syncStatus = "PENDING_SEND")
                notificationDao.insert(entity)
            }
            true
        } catch (e: Exception) {
            Log.e("NotificationRepository", "Send notification error: ${e.message}")
            false
        }
    }

    override fun getUnreadCount(userPhone: String): Flow<Int> {
        return notificationDao.getUnreadCountFlowWithinDays(
            userPhone,
            System.currentTimeMillis() - THREE_DAYS_MILLIS
        )
    }

    override suspend fun refreshNotifications(userPhone: String): Boolean {
        return try {
            if (!isNetworkAvailable()) {
                Log.d("NotificationRepository", "Offline - cannot refresh")
                return false
            }

            Log.d("NotificationRepository", "=== MANUAL REFRESH START ===")
            val threeDaysAgo = System.currentTimeMillis() - THREE_DAYS_MILLIS
            val linkedPhone = sessionManager.getLinkedPhoneNumber()
            val allNotifications = mutableListOf<NotificationDto>()

            // Query current user's collection
            val currentUserSnapshot = firestore.collection("users")
                .document(userPhone)
                .collection("notifications")
                .whereGreaterThan("timestamp", threeDaysAgo)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()

            allNotifications.addAll(
                currentUserSnapshot.documents.mapNotNull { doc ->
                    try {
                        doc.toObject(NotificationDto::class.java)?.copy(id = doc.id)
                    } catch (e: Exception) {
                        Log.e("NotificationRepository", "Parse error: ${e.message}")
                        null
                    }
                }
            )

            // Query linked user's collection if exists
            if (!linkedPhone.isNullOrEmpty()) {
                val linkedUserSnapshot = firestore.collection("users")
                    .document(linkedPhone)
                    .collection("notifications")
                    .whereGreaterThan("timestamp", threeDaysAgo)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .get()
                    .await()

                allNotifications.addAll(
                    linkedUserSnapshot.documents.mapNotNull { doc ->
                        try {
                            val dto = doc.toObject(NotificationDto::class.java)?.copy(id = doc.id)
                            // Only include if current user is sender or receiver
                            if (dto != null && (dto.senderPhone == userPhone || dto.receiverPhone == userPhone)) {
                                dto
                            } else null
                        } catch (e: Exception) {
                            Log.e("NotificationRepository", "Parse error: ${e.message}")
                            null
                        }
                    }
                )
            }

            // Deduplicate by ID
            val uniqueNotifications = allNotifications.distinctBy { it.id }
            Log.d("NotificationRepository", "Manual refresh fetched ${uniqueNotifications.size} notifications")

            // Convert to entities
            val entities = uniqueNotifications.map {
                it.toEntity(syncStatus = "SYNCED", locallyModified = false)
            }

            // Sync with local database
            notificationDao.syncNotificationsForUser(userPhone, entities, threeDaysAgo)
            cleanupOldNotifications()

            Log.d("NotificationRepository", "=== MANUAL REFRESH COMPLETE ===")
            true
        } catch (e: Exception) {
            Log.e("NotificationRepository", "Manual refresh error: ${e.message}")
            false
        }
    }

    override suspend fun clearLocalAndRefresh(userPhone: String): Boolean {
        return try {
            if (!isNetworkAvailable()) {
                Log.w("NotificationRepository", "Cannot refresh - offline")
                return false
            }

            Log.d("NotificationRepository", "Clearing local data")
            notificationDao.clearAllNotifications(userPhone)
            cleanupOldNotifications()

            // Listeners will automatically repopulate data
            Log.d("NotificationRepository", "Clear complete - listeners will sync data")
            true
        } catch (e: Exception) {
            Log.e("NotificationRepository", "Clear and refresh error: ${e.message}")
            false
        }
    }
}
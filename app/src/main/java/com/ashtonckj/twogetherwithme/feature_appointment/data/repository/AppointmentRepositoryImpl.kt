package com.ashtonckj.twogetherwithme.feature_appointment.data.repository

import android.content.Context
import android.util.Log
import com.ashtonckj.twogetherwithme.core.network.NetworkMonitor
import com.ashtonckj.twogetherwithme.core.utils.SessionManager
import com.ashtonckj.twogetherwithme.feature_appointment.data.local.AppointmentDao
import com.ashtonckj.twogetherwithme.feature_appointment.data.local.AppointmentEntity
import com.ashtonckj.twogetherwithme.feature_appointment.domain.model.AppointmentStatus
import com.ashtonckj.twogetherwithme.feature_appointment.domain.repository.AppointmentRepository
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
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppointmentRepositoryImpl @Inject constructor(
    private val appointmentDao: AppointmentDao,
    private val sessionManager: SessionManager,
    @ApplicationContext private val context: Context
) : AppointmentRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val networkMonitor = NetworkMonitor(context)
    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private var currentUserPhone: String = ""
    private var firestoreListeners: MutableList<ListenerRegistration> = mutableListOf()
    private var isInitializing = false

    override fun initialize(userPhone: String) {
        if (isInitializing) {
            Log.d("AppointmentRepository", "Already initializing - skipping")
            return
        }

        isInitializing = true
        currentUserPhone = userPhone
        networkMonitor.startMonitoring()
        Log.d("AppointmentRepository", "Initialized with userPhone: $userPhone")

        // Setup Firestore real-time listeners
        setupFirestoreListeners(userPhone)

        // Monitor network changes
        repositoryScope.launch {
            var previousState: Boolean? = null

            networkMonitor.isAvailable.collect { isAvailable ->
                Log.d("AppointmentRepository", "Network status changed: $isAvailable")

                when {
                    isAvailable && previousState == false && currentUserPhone.isNotEmpty() -> {
                        Log.d("AppointmentRepository", "Network came back online - syncing")
                        try {
                            syncPendingChanges()
                        } catch (e: Exception) {
                            Log.e("AppointmentRepository", "Auto-sync failed: ${e.message}")
                        }
                    }
                    isAvailable && previousState == null && currentUserPhone.isNotEmpty() -> {
                        Log.d("AppointmentRepository", "Initial network check - online, syncing")
                        try {
                            syncPendingChanges()
                        } catch (e: Exception) {
                            Log.e("AppointmentRepository", "Initial sync failed: ${e.message}")
                        }
                    }
                }
                previousState = isAvailable
            }
        }

        isInitializing = false
    }

    // NEW: Setup Firestore real-time snapshot listeners
    private fun setupFirestoreListeners(userPhone: String) {
        removeFirestoreListeners()

        if (!isNetworkAvailable()) {
            Log.d("AppointmentRepository", "Offline - skipping listener setup")
            return
        }

        val linkedPhone = sessionManager.getLinkedPhoneNumber()

        // Listener 1: Current user's appointments
        val currentUserListener = firestore.collection("users")
            .document(userPhone)
            .collection("appointments")
            .orderBy("scheduledAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("AppointmentRepository", "Listener error (current): ${error.message}")
                    return@addSnapshotListener
                }

                snapshot?.let { querySnapshot ->
                    repositoryScope.launch {
                        try {
                            val appointments = querySnapshot.documents.mapNotNull { doc ->
                                try {
                                    doc.toObject(AppointmentEntity::class.java)?.copy(
                                        id = doc.id,
                                        syncStatus = "SYNCED",
                                        locallyModified = false
                                    )
                                } catch (e: Exception) {
                                    Log.e("AppointmentRepository", "Parse error: ${e.message}")
                                    null
                                }
                            }

                            appointments.forEach { appointmentDao.insertAppointment(it) }
                            Log.d("AppointmentRepository", "Real-time update: ${appointments.size} appointments from current user")
                        } catch (e: Exception) {
                            Log.e("AppointmentRepository", "Error processing snapshot: ${e.message}")
                        }
                    }
                }
            }
        firestoreListeners.add(currentUserListener)

        // Listener 2: Linked user's appointments (if exists)
        if (!linkedPhone.isNullOrEmpty()) {
            val linkedUserListener = firestore.collection("users")
                .document(linkedPhone)
                .collection("appointments")
                .orderBy("scheduledAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("AppointmentRepository", "Listener error (linked): ${error.message}")
                        return@addSnapshotListener
                    }

                    snapshot?.let { querySnapshot ->
                        repositoryScope.launch {
                            try {
                                val appointments = querySnapshot.documents.mapNotNull { doc ->
                                    try {
                                        val apt = doc.toObject(AppointmentEntity::class.java)?.copy(
                                            id = doc.id,
                                            syncStatus = "SYNCED",
                                            locallyModified = false
                                        )
                                        // Only include if current user is elderly or children in this appointment
                                        if (apt != null && (apt.elderlyPhone == userPhone || apt.childrenPhone == userPhone)) {
                                            apt
                                        } else null
                                    } catch (e: Exception) {
                                        Log.e("AppointmentRepository", "Parse error: ${e.message}")
                                        null
                                    }
                                }

                                appointments.forEach { appointmentDao.insertAppointment(it) }
                                Log.d("AppointmentRepository", "Real-time update: ${appointments.size} appointments from linked user")
                            } catch (e: Exception) {
                                Log.e("AppointmentRepository", "Error processing snapshot: ${e.message}")
                            }
                        }
                    }
                }
            firestoreListeners.add(linkedUserListener)
        }

        Log.d("AppointmentRepository", "Firestore listeners setup complete (${firestoreListeners.size} listeners)")
    }

    private fun removeFirestoreListeners() {
        Log.d("AppointmentRepository", "=== REMOVING ${firestoreListeners.size} LISTENERS ===")
        firestoreListeners.forEach { it.remove() }
        firestoreListeners.clear()
    }

    override fun cleanup() {
        isInitializing = false
        removeFirestoreListeners()
        networkMonitor.stopMonitoring()
    }

    override fun isNetworkAvailable(): Boolean = networkMonitor.isAvailable.value

    override suspend fun getLocalAppointments(userPhone: String): List<AppointmentEntity> {
        return try {
            appointmentDao.getAllAppointmentsList(userPhone)
        } catch (e: Exception) {
            Log.e("AppointmentRepository", "Error getting local appointments: ${e.message}")
            emptyList()
        }
    }

    override fun getAppointmentsFlow(userPhone: String): Flow<List<AppointmentEntity>> {
        return combine(
            appointmentDao.getAllAppointments(userPhone),
            networkMonitor.isAvailable
        ) { appointments, isOnline ->
            appointments
        }.catch { exception ->
            Log.e("AppointmentRepository", "Flow error: ${exception.message}")
            emit(emptyList())
        }
    }

    // ROLE-BASED: Only children can add appointments
    override suspend fun addAppointment(appointment: AppointmentEntity): Result<Long> {
        return try {
            // ADD THIS LOGGING
            Log.d("AppointmentRepository", "=== ADD APPOINTMENT CALLED ===")
            Log.d("AppointmentRepository", "Current user is children: ${sessionManager.isChildren()}")
            Log.d("AppointmentRepository", "Appointment: elderlyPhone=${appointment.elderlyPhone}, childrenPhone=${appointment.childrenPhone}")

            // Validate that current user is children
            if (!sessionManager.isChildren()) {
                Log.e("AppointmentRepository", "BLOCKED: User is not children")
                return Result.failure(Exception("Only children can create appointments"))
            }

            if (appointment.elderlyPhone.isEmpty() || appointment.childrenPhone.isEmpty()) {
                return Result.failure(Exception("Invalid phone numbers"))
            }

            Log.d("AppointmentRepository", "Adding appointment: ${appointment.id}")

            if (isNetworkAvailable()) {
                try {
                    // Store in BOTH collections
                    firestore.collection("users")
                        .document(appointment.elderlyPhone)
                        .collection("appointments")
                        .document(appointment.id)
                        .set(appointment.copy(syncStatus = "SYNCED"))
                        .await()

                    firestore.collection("users")
                        .document(appointment.childrenPhone)
                        .collection("appointments")
                        .document(appointment.id)
                        .set(appointment.copy(syncStatus = "SYNCED"))
                        .await()

                    val id = appointmentDao.insertAppointment(appointment.copy(syncStatus = "SYNCED"))
                    Log.d("AppointmentRepository", "Appointment saved to Firebase and locally")
                    Result.success(id)
                } catch (e: Exception) {
                    Log.e("AppointmentRepository", "Firebase save failed: ${e.message}")
                    val id = appointmentDao.insertAppointment(appointment.copy(syncStatus = "PENDING_CREATE"))
                    Result.success(id)
                }
            } else {
                val id = appointmentDao.insertAppointment(appointment.copy(syncStatus = "PENDING_CREATE"))
                Log.d("AppointmentRepository", "Appointment stored offline")
                Result.success(id)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ROLE-BASED: Only children can update status
    override suspend fun updateAppointmentStatus(appointmentId: String, newStatus: AppointmentStatus): Result<Unit> {
        return try {
            // Validate that current user is children
            if (!sessionManager.isChildren()) {
                return Result.failure(Exception("Only children can update appointment status"))
            }

            Log.d("AppointmentRepository", "Updating status: $appointmentId to $newStatus")

            if (isNetworkAvailable()) {
                try {
                    val appointment = appointmentDao.getAppointmentById(appointmentId)
                    appointment?.let {
                        val linkedPhone = sessionManager.getLinkedPhoneNumber()

                        val updateData = mapOf("status" to newStatus.name)

                        // Update in current user's collection
                        firestore.collection("users")
                            .document(currentUserPhone)
                            .collection("appointments")
                            .document(appointmentId)
                            .update(updateData)
                            .await()

                        // Update in linked user's collection
                        if (!linkedPhone.isNullOrEmpty()) {
                            firestore.collection("users")
                                .document(linkedPhone)
                                .collection("appointments")
                                .document(appointmentId)
                                .update(updateData)
                                .await()
                        }

                        appointmentDao.updateAppointmentStatus(appointmentId, newStatus)
                    }
                } catch (e: Exception) {
                    Log.e("AppointmentRepository", "Firebase update failed: ${e.message}")
                    appointmentDao.updateAppointmentStatusOffline(appointmentId, newStatus)
                }
            } else {
                appointmentDao.updateAppointmentStatusOffline(appointmentId, newStatus)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ROLE-BASED: Only children can rebook
    override suspend fun rebookAppointment(
        appointmentId: String,
        newScheduledTime: Long,
        hospital: String,
        medicalSpeciality: String,
        originalAppointmentId: String?
    ): Result<Unit> {
        return try {
            // Validate that current user is children
            if (!sessionManager.isChildren()) {
                return Result.failure(Exception("Only children can rebook appointments"))
            }

            if (isNetworkAvailable()) {
                try {
                    val appointment = appointmentDao.getAppointmentById(appointmentId)
                    appointment?.let {
                        val linkedPhone = sessionManager.getLinkedPhoneNumber()

                        val updateData = mapOf(
                            "status" to AppointmentStatus.UPCOMING.name,
                            "scheduledAt" to newScheduledTime,
                            "hospital" to hospital,
                            "medicalSpeciality" to medicalSpeciality,
                            "originalAppointmentId" to originalAppointmentId
                        )

                        // Update in both collections
                        firestore.collection("users")
                            .document(currentUserPhone)
                            .collection("appointments")
                            .document(appointmentId)
                            .update(updateData)
                            .await()

                        if (!linkedPhone.isNullOrEmpty()) {
                            firestore.collection("users")
                                .document(linkedPhone)
                                .collection("appointments")
                                .document(appointmentId)
                                .update(updateData)
                                .await()
                        }

                        appointmentDao.rebookAppointment(
                            appointmentId, AppointmentStatus.UPCOMING,
                            newScheduledTime, hospital, medicalSpeciality, originalAppointmentId
                        )
                    }
                } catch (e: Exception) {
                    Log.e("AppointmentRepository", "Firebase rebook failed: ${e.message}")
                    appointmentDao.rebookAppointmentOffline(
                        appointmentId, AppointmentStatus.UPCOMING,
                        newScheduledTime, hospital, medicalSpeciality, originalAppointmentId
                    )
                }
            } else {
                appointmentDao.rebookAppointmentOffline(
                    appointmentId, AppointmentStatus.UPCOMING,
                    newScheduledTime, hospital, medicalSpeciality, originalAppointmentId
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun syncPendingChanges() {
        if (!isNetworkAvailable() || currentUserPhone.isEmpty()) return

        try {
            val pendingAppointments = appointmentDao.getPendingSync()
            Log.d("AppointmentRepository", "Syncing ${pendingAppointments.size} pending appointments")

            val linkedPhone = sessionManager.getLinkedPhoneNumber()

            for (appointment in pendingAppointments) {
                try {
                    // Validate phone numbers
                    if (appointment.elderlyPhone.isEmpty() || appointment.childrenPhone.isEmpty()) {
                        Log.e("AppointmentRepository", "Skipping invalid appointment ${appointment.id}")
                        appointmentDao.markAsSynced(appointment.id)
                        continue
                    }

                    when (appointment.syncStatus) {
                        "PENDING_CREATE" -> {
                            val aptData = appointment.copy(syncStatus = "SYNCED")

                            // Store in both collections
                            firestore.collection("users")
                                .document(appointment.elderlyPhone)
                                .collection("appointments")
                                .document(appointment.id)
                                .set(aptData)
                                .await()

                            firestore.collection("users")
                                .document(appointment.childrenPhone)
                                .collection("appointments")
                                .document(appointment.id)
                                .set(aptData)
                                .await()

                            appointmentDao.markAsSynced(appointment.id)
                        }
                        "PENDING_UPDATE" -> {
                            val updateData = mapOf(
                                "status" to appointment.status.name,
                                "scheduledAt" to appointment.scheduledAt,
                                "hospital" to appointment.hospital,
                                "medicalSpeciality" to appointment.medicalSpeciality
                            )

                            // Update in both collections
                            firestore.collection("users")
                                .document(appointment.elderlyPhone)
                                .collection("appointments")
                                .document(appointment.id)
                                .update(updateData)
                                .await()

                            firestore.collection("users")
                                .document(appointment.childrenPhone)
                                .collection("appointments")
                                .document(appointment.id)
                                .update(updateData)
                                .await()

                            appointmentDao.markAsSynced(appointment.id)
                        }
                    }
                } catch (e: Exception) {
                    Log.e("AppointmentRepository", "Failed to sync ${appointment.id}: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e("AppointmentRepository", "Sync error: ${e.message}")
        }
    }

    override suspend fun markAppointmentCompleted(appointmentId: String): Result<Unit> =
        updateAppointmentStatus(appointmentId, AppointmentStatus.COMPLETED)

    override suspend fun markAppointmentCancelled(appointmentId: String): Result<Unit> =
        updateAppointmentStatus(appointmentId, AppointmentStatus.CANCELLED)

    override suspend fun markAppointmentMissed(appointmentId: String): Result<Unit> =
        updateAppointmentStatus(appointmentId, AppointmentStatus.MISSED)

    override suspend fun getExpiredUpcomingAppointments(userPhone: String): Result<List<AppointmentEntity>> = try {
        val currentTime = System.currentTimeMillis()
        val appointments = appointmentDao.getExpiredUpcomingAppointments(userPhone, AppointmentStatus.UPCOMING, currentTime)
        Result.success(appointments)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun getUpcomingAppointmentsForReminders(userPhone: String): Result<List<AppointmentEntity>> = try {
        val currentTime = System.currentTimeMillis()
        val appointments = appointmentDao.getUpcomingAppointmentsInRange(userPhone, AppointmentStatus.UPCOMING, currentTime)
        Result.success(appointments)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun getAppointmentCountByStatusFlow(userPhone: String, status: AppointmentStatus): Flow<Int> =
        appointmentDao.getAppointmentCountByStatus(userPhone, status)

    override suspend fun refreshAppointments(userPhone: String): Boolean {
        return try {
            if (isNetworkAvailable()) {
                Log.d("AppointmentRepository", "Manual refresh - listeners will handle updates")
                true
            } else {
                Log.d("AppointmentRepository", "Offline - cannot refresh")
                false
            }
        } catch (e: Exception) {
            Log.e("AppointmentRepository", "Refresh error: ${e.message}")
            false
        }
    }

    override suspend fun getAppointmentById(appointmentId: String): Result<AppointmentEntity?> = try {
        val appointment = appointmentDao.getAppointmentById(appointmentId)
        Result.success(appointment)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
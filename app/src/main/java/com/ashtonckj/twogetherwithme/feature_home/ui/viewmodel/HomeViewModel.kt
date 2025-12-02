package com.ashtonckj.twogetherwithme.feature_home.ui.viewmodel

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashtonckj.twogetherwithme.core.navigation.ScreenNavigation
import com.ashtonckj.twogetherwithme.core.ui.theme.UserType
import com.ashtonckj.twogetherwithme.core.utils.SessionManager
import com.ashtonckj.twogetherwithme.feature_home.ui.uistate.HomeUiState
import com.ashtonckj.twogetherwithme.feature_home.ui.uistate.WelcomeData
import com.ashtonckj.twogetherwithme.feature_home.ui.uistate.AppointmentData
import com.ashtonckj.twogetherwithme.feature_home.ui.uistate.MedicationData
import com.ashtonckj.twogetherwithme.feature_home.ui.uistate.ProfileData
import com.ashtonckj.twogetherwithme.feature_medication.domain.model.Medication
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(
        // Get user type from session manager instead of hardcoding
        userType = getUserTypeFromSession()
    ))

    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _navigation = MutableSharedFlow<ScreenNavigation>()
    val navigation: SharedFlow<ScreenNavigation> = _navigation

    // Helper function to get user type from session
    private fun getUserTypeFromSession(): UserType {
        return when {
            sessionManager.isElderly() -> UserType.ELDERLY
            sessionManager.isChildren() -> UserType.CHILDREN
            else -> UserType.ELDERLY // Default fallback
        }
    }

    fun refreshFromSession() {
        val userType = when {
            sessionManager.isElderly() -> UserType.ELDERLY
            sessionManager.isChildren() -> UserType.CHILDREN
            else -> UserType.ELDERLY
        }
        updateUserType(userType)
        updateWelcomeData("User", userType) // You can get username from session too
    }


    // Initialize the ViewModel with user data
    fun initialize(username: String, userType: UserType) {
        updateUserType(userType)
        updateWelcomeData(username, userType)
        updateProfileData(username)
    }

    // Update welcome data
    fun updateWelcomeData(username: String, userType: UserType) {
        val greeting = "${getGreeting()}, $username"
        val subtitle = when (userType) {
            UserType.ELDERLY -> "How are you feeling today?"
            UserType.CHILDREN -> "Managing care for your loved ones"
        }

        _uiState.value = _uiState.value.copy(
            welcomeData = WelcomeData(
                greeting = greeting,
                subtitle = subtitle,
                icon = Icons.Default.Person
            )
        )
    }

    // Update appointment data
    fun updateAppointmentData(
        hasUpcoming: Boolean,
        title: String = "Appointments",
        subtitle: String = "No upcoming appointments",
        description: String = "",
        nextAppointmentDate: String? = null,
        doctorName: String? = null
    ) {
        _uiState.value = _uiState.value.copy(
            appointmentData = AppointmentData(
                hasUpcoming = hasUpcoming,
                title = title,
                subtitle = subtitle,
                description = description,
                nextAppointmentDate = nextAppointmentDate,
                doctorName = doctorName
            )
        )
    }

    // Update medication data
    fun updateMedicationData(
        todayMedications: List<Medication>,
        completedCount: Int,
        totalCount: Int,
        nextMedicationTime: String? = null
    ) {
        _uiState.value = _uiState.value.copy(
            medicationData = MedicationData(
                todayMedications = todayMedications,
                completedCount = completedCount,
                totalCount = totalCount,
                nextMedicationTime = nextMedicationTime
            )
        )
    }

    // Update profile data
    fun updateProfileData(username: String) {
        _uiState.value = _uiState.value.copy(
            profileData = ProfileData(username = username)
        )
    }

    // Update user type
    fun updateUserType(userType: UserType) {
        _uiState.value = _uiState.value.copy(userType = userType)
    }

    // Update loading state
    fun setLoading(isLoading: Boolean) {
        _uiState.value = _uiState.value.copy(isLoading = isLoading)
    }

    // Update multiple fields at once
    fun updateHomeData(
        username: String,
        userType: UserType,
        medications: List<Medication> = emptyList(),
        completedMedications: Int = 0,
        totalMedications: Int = 0,
        hasUpcomingAppointments: Boolean = false,
        nextAppointmentInfo: String? = null
    ) {
        val greeting = "${getGreeting()}, $username"
        val welcomeSubtitle = when (userType) {
            UserType.ELDERLY -> "How are you feeling today?"
            UserType.CHILDREN -> "Managing care for your loved ones"
        }

        val appointmentSubtitle = if (hasUpcomingAppointments) {
            nextAppointmentInfo ?: "You have upcoming appointments"
        } else {
            "No upcoming appointments"
        }

        _uiState.value = _uiState.value.copy(
            userType = userType,
            welcomeData = WelcomeData(
                greeting = greeting,
                subtitle = welcomeSubtitle,
                icon = Icons.Default.Person
            ),
            appointmentData = AppointmentData(
                hasUpcoming = hasUpcomingAppointments,
                subtitle = appointmentSubtitle
            ),
            medicationData = MedicationData(
                todayMedications = medications,
                completedCount = completedMedications,
                totalCount = totalMedications
            ),
            profileData = ProfileData(username = username)
        )
    }

    private fun getGreeting(): String {
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (currentHour) {
            in 0..4 -> "Good Night"       // 12am–4am
            in 5..11 -> "Good Morning"    // 5am–11am
            in 12..16 -> "Good Afternoon" // 12pm–4pm
            in 17..20 -> "Good Evening"   // 5pm–8pm
            else -> "Good Night"          // 9pm–11pm
        }
    }

    // Action handlers
    fun onHomeClicked() {
        println("Home clicked - navigating to home screen")
        viewModelScope.launch {
            _navigation.emit(ScreenNavigation.Home)
        }
    }

    fun onEmergencyClicked() {
        println("Emergency clicked - navigating to emergency screen")
        viewModelScope.launch {
            _navigation.emit(ScreenNavigation.Emergency)
        }
    }

    fun onNotificationClicked() {
        println("Notification clicked - navigating to notification screen")
        viewModelScope.launch {
            _navigation.emit(ScreenNavigation.Notification)
        }
    }

    fun onAppointmentClicked() {
        println("Appointment clicked - navigating to appointments screen")
        viewModelScope.launch {
            _navigation.emit(ScreenNavigation.Appointment)
        }
    }

    fun onAddAppointmentClicked() {
        println("Add Appointment clicked - navigating to add appointments screen")
        viewModelScope.launch {
            _navigation.emit(ScreenNavigation.AddAppointment)
        }
    }

    fun onMedicationClicked() {
        println("Medication clicked - navigating to medications screen")
        viewModelScope.launch {
            _navigation.emit(ScreenNavigation.Medication)
        }
    }

    fun onBookAppointmentClicked() {
        println("Book appointment clicked - navigating to book appointment screen")
        viewModelScope.launch {
            _navigation.emit(ScreenNavigation.AddAppointment)
        }
    }

    fun onAddMedicationClicked() {
        println("Add medication clicked - navigating to add medication screen")
        viewModelScope.launch {
            _navigation.emit(ScreenNavigation.AddMedication)
        }
    }

    fun onProfileClicked() {
        println("Profile clicked - navigating to profile screen")
        viewModelScope.launch {
            _navigation.emit(ScreenNavigation.Profile)
        }
    }
}
package com.ashtonckj.twogetherwithme.feature_home.ui.uistate

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.ashtonckj.twogetherwithme.core.ui.theme.UserType
import com.ashtonckj.twogetherwithme.feature_medication.domain.model.Medication

data class HomeUiState(
    val welcomeData: WelcomeData = WelcomeData(),
    val appointmentData: AppointmentData = AppointmentData(),
    val medicationData: MedicationData = MedicationData(),
    val profileData: ProfileData = ProfileData(),
    val userType: UserType,
    val isLoading: Boolean = false
)

data class WelcomeData(
    val greeting: String = "",
    val subtitle: String = "",
    val icon: ImageVector = Icons.Default.Person
)

data class AppointmentData(
    val hasUpcoming: Boolean = false,
    val title: String = "Appointments",
    val subtitle: String = "No upcoming appointments",
    val description: String = "",
    val nextAppointmentDate: String? = null,
    val doctorName: String? = null
)

data class MedicationData(
    val todayMedications: List<Medication> = emptyList(),
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val nextMedicationTime: String? = null
)

data class ProfileData(
    val username : String = "User"
)
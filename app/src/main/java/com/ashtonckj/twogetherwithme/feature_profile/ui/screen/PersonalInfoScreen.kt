package com.ashtonckj.twogetherwithme.feature_profile.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ashtonckj.twogetherwithme.core.ui.sidebar.DrawerWrapper
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.ui.topbar.TopBar
import com.ashtonckj.twogetherwithme.core.ui.topbar.TopBarConfigurations
import com.ashtonckj.twogetherwithme.feature_profile.ui.viewmodel.ProfileViewModel

@Composable
fun PersonalInfoScreen(
    navController: NavController,
    profileViewModel: ProfileViewModel
) {
    val uiState by profileViewModel.uiState.collectAsState()

    // Load current user's profile when screen opens
    LaunchedEffect(Unit) {
        profileViewModel.loadCurrentUserProfile()
    }

    val profile = uiState.currentProfile

    if (uiState.isLoading || profile == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = AppTheme.primary)
        }
        return
    }

    DrawerWrapper(
        enableSwipeGesture = true
    ) { drawerState, scope ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.screenBackground)
        ) {
            TopBar(
                config = TopBarConfigurations.getPersonalInfoTopBarConfig(),
                onLeftIconClick = {
                    navController.popBackStack()
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppTheme.screenBackground)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                SectionTitle("Personal Information")

                InfoCard(
                    icon = Icons.Default.Person,
                    label = "Name",
                    value = profile.name.ifEmpty { "Not Set" },
                    iconTint = AppTheme.primary
                )

                InfoCard(
                    icon = Icons.Default.Phone,
                    label = "Phone",
                    value = profile.phone,
                    iconTint = AppTheme.primary
                )

                InfoCard(
                    icon = Icons.Default.Email,
                    label = "Email",
                    value = profile.email.ifEmpty { "Not Set" },
                    iconTint = AppTheme.primary
                )

                InfoCard(
                    icon = Icons.Default.Home,
                    label = "Address",
                    value = profile.address.ifEmpty { "Not Set" },
                    iconTint = AppTheme.primary
                )

                InfoCard(
                    icon = Icons.Default.CreditCard,
                    label = "IC Number",
                    value = profile.icNum.ifEmpty { "Not Set" },
                    iconTint = AppTheme.primary
                )

                InfoCard(
                    icon = Icons.Default.Cake,
                    label = "Age",
                    value = if (profile.age > 0) profile.age.toString() else "Not Set",
                    iconTint = AppTheme.primary
                )

                InfoCard(
                    icon = Icons.Default.Wc,
                    label = "Gender",
                    value = profile.gender.ifEmpty { "Not Set" },
                    iconTint = AppTheme.primary
                )

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = AppTheme.border, thickness = 1.dp)
                Spacer(modifier = Modifier.height(16.dp))

                SectionTitle("Emergency Medical Information")

                InfoCard(
                    icon = Icons.Default.MedicalServices,
                    label = "Medical Condition",
                    value = profile.medicalCondition.ifEmpty { "None" },
                    iconTint = AppTheme.primary
                )

                InfoCard(
                    icon = Icons.Default.Warning,
                    label = "Allergies",
                    value = profile.allergies.ifEmpty { "None" },
                    iconTint = AppTheme.primary
                )

                InfoCard(
                    icon = Icons.Default.Bloodtype,
                    label = "Blood Type",
                    value = profile.bloodType.ifEmpty { "Not Set" },
                    iconTint = AppTheme.primary
                )

                InfoCard(
                    icon = Icons.Default.Assignment,
                    label = "Insurance",
                    value = profile.insurance.ifEmpty { "None" },
                    iconTint = AppTheme.primary
                )

                InfoCard(
                    icon = Icons.Default.Phone,
                    label = "Emergency Contact",
                    value = profile.emergencyContact.ifEmpty { "Not Set" },
                    iconTint = AppTheme.primary
                )

                InfoCard(
                    icon = Icons.Default.Person,
                    label = "Emergency Contact Name",
                    value = profile.emergencyContactName.ifEmpty { "Not Set" },
                    iconTint = AppTheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = AppTheme.textPrimary,
        modifier = Modifier.padding(vertical = 12.dp)
    )
}

@Composable
private fun InfoCard(
    icon: ImageVector,
    label: String,
    value: String,
    iconTint: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = AppTheme.cardBackground
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        iconTint.copy(alpha = 0.1f),
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    color = AppTheme.textSecondary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    fontSize = 16.sp,
                    color = AppTheme.textPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
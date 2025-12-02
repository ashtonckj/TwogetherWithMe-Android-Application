package com.ashtonckj.twogetherwithme.core.ui.topbar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme

data class TopBarConfig(
    val appTitle: String,
    val backgroundColor: Color,
    val textColor: Color,
    val notificationRed: Color,
    val cornerRadius: Dp = 20.dp, // Default corner radius
    val elevation: Dp = 4.dp, // Default elevation
    val leftIcon: ImageVector? = Icons.Filled.Menu, // Made nullable
    val rightIcon: ImageVector? = Icons.Filled.Notifications, // Made nullable
    val showNotificationBadge: Boolean = true
)

object TopBarConfigurations {

    // Default Screen Top Bars
    @Composable
    fun getElderlyDefaultTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = stringResource(R.string.elderly_home_title),
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 20.dp,
            elevation = 4.dp,
            leftIcon = Icons.Filled.Menu,
            rightIcon = Icons.Filled.Notifications,
            showNotificationBadge = true
        )
    }

    @Composable
    fun getChildrenDefaultTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = stringResource(R.string.children_home_title),
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 20.dp,
            elevation = 4.dp,
            leftIcon = Icons.Filled.Menu,
            rightIcon = Icons.Filled.Notifications,
            showNotificationBadge = true
        )
    }

    // Notification Screen Top Bars
    @Composable
    fun getElderlyNotificationTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = stringResource(R.string.notifications),
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 20.dp,
            elevation = 4.dp,
            leftIcon = Icons.Filled.ArrowBack,
            rightIcon = Icons.Filled.Refresh,
            showNotificationBadge = false
        )
    }

    @Composable
    fun getChildrenNotificationTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = stringResource(R.string.notifications),
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 20.dp,
            elevation = 4.dp,
            leftIcon = Icons.Filled.ArrowBack,
            rightIcon = Icons.Filled.Refresh,
            showNotificationBadge = false
        )
    }

    // Appointment Screen Top Bars
    @Composable
    fun getElderlyAppointmentTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = stringResource(R.string.elderly_sidebar_appointments),
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 0.dp,
            elevation = 0.dp,
            leftIcon = Icons.Filled.Menu,
            rightIcon = Icons.Filled.Notifications,
            showNotificationBadge = true
        )
    }

    @Composable
    fun getChildrenAppointmentTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = stringResource(R.string.children_sidebar_appointments),
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 0.dp,
            elevation = 0.dp,
            leftIcon = Icons.Filled.Menu,
            rightIcon = Icons.Filled.Notifications,
            showNotificationBadge = true
        )
    }

    @Composable
    fun getChildrenAddAppointmentTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = stringResource(R.string.top_bar_add_new_appointment),
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 20.dp,
            elevation = 4.dp,
            leftIcon = Icons.Default.ArrowBack,
            rightIcon = null,
            showNotificationBadge = false
        )
    }

    @Composable
    fun getChildrenRebookAppointmentTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = stringResource(R.string.appointment_drop_down_button_rebook),
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 20.dp,
            elevation = 4.dp,
            leftIcon = Icons.Default.ArrowBack,
            rightIcon = null,
            showNotificationBadge = false
        )
    }

    @Composable
    fun getElderlyMedicationTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = stringResource(R.string.elderly_sidebar_medication),
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 0.dp,
            elevation = 0.dp,
            leftIcon = Icons.Filled.Menu,
            rightIcon = Icons.Filled.Notifications,
            showNotificationBadge = true
        )
    }

    @Composable
    fun getChildrenMedicationTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = stringResource(R.string.children_sidebar_medication),
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 0.dp,
            elevation = 0.dp,
            leftIcon = Icons.Filled.Menu,
            rightIcon = Icons.Filled.Notifications,
            showNotificationBadge = true
        )
    }

    @Composable
    fun getChildrenAddMedicationTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = stringResource(R.string.top_bar_add_new_medication),
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 20.dp,
            elevation = 4.dp,
            leftIcon = Icons.Default.ArrowBack,
            rightIcon = null,
            showNotificationBadge = false
        )
    }

    @Composable
    fun getElderlyMedicationHistoryTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = stringResource(R.string.top_bar_medication_history),
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 20.dp,
            elevation = 4.dp,
            leftIcon = Icons.Default.ArrowBack,
            rightIcon = null,
            showNotificationBadge = false
        )
    }

    @Composable
    fun getChildrenMedicationHistoryTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = stringResource(R.string.top_bar_medication_history),
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 20.dp,
            elevation = 4.dp,
            leftIcon = Icons.Default.ArrowBack,
            rightIcon = null,
            showNotificationBadge = false
        )
    }

    @Composable
    fun getProfileMainTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = "Profile",
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 20.dp,
            elevation = 4.dp,
            leftIcon = Icons.Filled.Menu,
            rightIcon = Icons.Filled.Notifications,
            showNotificationBadge = true
        )
    }

    @Composable
    fun getEditProfileTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = "Edit Profile",
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 20.dp,
            elevation = 4.dp,
            leftIcon = Icons.Filled.ArrowBack,
            rightIcon = null,
            showNotificationBadge = false
        )
    }

    @Composable
    fun getChangePasswordTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = "Change Password",
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 20.dp,
            elevation = 4.dp,
            leftIcon = Icons.Filled.ArrowBack,
            rightIcon = null,
            showNotificationBadge = false
        )
    }

    @Composable
    fun getPersonalInfoTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = "Personal Information",
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 20.dp,
            elevation = 4.dp,
            leftIcon = Icons.Filled.ArrowBack,
            rightIcon = null,
            showNotificationBadge = false
        )
    }

    @Composable
    fun getLinkedAccountTopBarConfig(): TopBarConfig {
        return TopBarConfig(
            appTitle = "Linked Account",
            backgroundColor = AppTheme.topBarBackground,
            textColor = AppTheme.topBarText,
            notificationRed = AppTheme.error,
            cornerRadius = 20.dp,
            elevation = 4.dp,
            leftIcon = Icons.Filled.ArrowBack,
            rightIcon = null,
            showNotificationBadge = false
        )
    }
}
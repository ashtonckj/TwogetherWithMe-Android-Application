package com.ashtonckj.twogetherwithme.core.ui.theme

import androidx.compose.ui.graphics.Color

// Enums for theme selection
enum class UserType {
    ELDERLY, CHILDREN;

    companion object {
        fun fromString(value: String): UserType {
            return when (value.lowercase()) {
                "elderly" -> ELDERLY
                "children" -> CHILDREN
                else -> ELDERLY
            }
        }
    }
}

// App Theme Data Class (unified for both user types)
data class AppThemes(
    val appointmentBackground: Color,
    val appointmentText: Color,
    val emergencyBackground: Color,
    val emergencyText: Color,
    val medicationBackground: Color,
    val medicationText: Color,
    val profileBackground: Color,
    val profileText: Color,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val screenBackground: Color,
    val cardBackground: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val dialogCardBackground: Color,
    val topBarBackground: Color,     // NEW: TopBar background color
    val topBarText: Color,          // NEW: TopBar text color
    val border: Color,
    val error: Color,
    val dateTimeColor: Color,
    val completedStatusColor: Color,
    val cancelledStatusColor: Color,
    val missedStatusColor: Color,
    val upcomingStatusColor: Color
)

// Elderly Theme Instances
val ElderlyThemeLight = AppThemes(
    appointmentBackground = ElderlyColorsBlueLight.appointmentBackground,
    appointmentText = ElderlyColorsBlueLight.appointmentText,
    emergencyBackground = ElderlyColorsBlueLight.emergencyBackground,
    emergencyText = ElderlyColorsBlueLight.emergencyText,
    medicationBackground = ElderlyColorsBlueLight.medicationBackground,
    medicationText = ElderlyColorsBlueLight.medicationText,
    profileBackground = ElderlyColorsBlueLight.profileBackground,
    profileText = ElderlyColorsBlueLight.profileText,
    primary = ElderlyColorsBlueLight.mainBlue,
    secondary = ElderlyColorsBlueLight.lightBlue,
    accent = ElderlyColorsBlueLight.accentCyan,
    screenBackground = ElderlyColorsBlueLight.screenBackground,
    cardBackground = ElderlyColorsBlueLight.cardBackground,
    textPrimary = ElderlyColorsBlueLight.textPrimary,
    textSecondary = ElderlyColorsBlueLight.textSecondary,
    dialogCardBackground = ElderlyColorsBlueLight.dialogCardBackground,
    topBarBackground = ElderlyColorsBlueLight.topBarBackground,
    topBarText = ElderlyColorsBlueLight.topBarText,
    border = ElderlyColorsBlueLight.borderLight,
    error = ElderlyColorsBlueLight.errorRed,
    dateTimeColor = ElderlyColorsBlueLight.dateTimeColor,
    completedStatusColor = ElderlyColorsBlueLight.completedStatusColor,
    cancelledStatusColor = ElderlyColorsBlueLight.cancelledStatusColor,
    missedStatusColor = ElderlyColorsBlueLight.missedStatusColor,
    upcomingStatusColor = ElderlyColorsBlueLight.upcomingStatusColor
)

val ElderlyThemeDark = AppThemes(
    appointmentBackground = ElderlyColorsBlueDark.appointmentBackground,
    appointmentText = ElderlyColorsBlueDark.appointmentText,
    emergencyBackground = ElderlyColorsBlueDark.emergencyBackground,
    emergencyText = ElderlyColorsBlueDark.emergencyText,
    medicationBackground = ElderlyColorsBlueDark.medicationBackground,
    medicationText = ElderlyColorsBlueDark.medicationText,
    profileBackground = ElderlyColorsBlueDark.profileBackground,
    profileText = ElderlyColorsBlueDark.profileText,
    primary = ElderlyColorsBlueDark.mainBlue,
    secondary = ElderlyColorsBlueDark.lightBlue,
    accent = ElderlyColorsBlueDark.accentCyan,
    screenBackground = ElderlyColorsBlueDark.screenBackground,
    cardBackground = ElderlyColorsBlueDark.cardBackground,
    textPrimary = ElderlyColorsBlueDark.textPrimary,
    textSecondary = ElderlyColorsBlueDark.textSecondary,
    dialogCardBackground = ElderlyColorsBlueDark.dialogCardBackground,
    topBarBackground = ElderlyColorsBlueDark.topBarBackground,
    topBarText = ElderlyColorsBlueDark.topBarText,
    border = ElderlyColorsBlueDark.borderLight,
    error = ElderlyColorsBlueDark.errorRed,
    dateTimeColor = ElderlyColorsBlueDark.dateTimeColor,
    completedStatusColor = ElderlyColorsBlueDark.completedStatusColor,
    cancelledStatusColor = ElderlyColorsBlueDark.cancelledStatusColor,
    missedStatusColor = ElderlyColorsBlueDark.missedStatusColor,
    upcomingStatusColor = ElderlyColorsBlueDark.upcomingStatusColor
)

// Children Theme Instances
val ChildrenThemeLight = AppThemes(
    appointmentBackground = ChildColorsOrangeLight.appointmentBackground,
    appointmentText = ChildColorsOrangeLight.appointmentText,
    emergencyBackground = ChildColorsOrangeLight.emergencyBackground,
    emergencyText = ChildColorsOrangeLight.emergencyText,
    medicationBackground = ChildColorsOrangeLight.medicationBackground,
    medicationText = ChildColorsOrangeLight.medicationText,
    profileBackground = ChildColorsOrangeLight.profileBackground,
    profileText = ChildColorsOrangeLight.profileText,
    primary = ChildColorsOrangeLight.mainOrange,
    secondary = ChildColorsOrangeLight.lightOrange,
    accent = ChildColorsOrangeLight.accentAmber,
    screenBackground = ChildColorsOrangeLight.screenBackground,
    cardBackground = ChildColorsOrangeLight.cardBackground,
    textPrimary = ChildColorsOrangeLight.textPrimary,
    textSecondary = ChildColorsOrangeLight.textSecondary,
    dialogCardBackground = ChildColorsOrangeLight.dialogCardBackground,
    topBarBackground = ChildColorsOrangeLight.topBarBackground,
    topBarText = ChildColorsOrangeLight.topBarText,
    border = ChildColorsOrangeLight.borderLight,
    error = ChildColorsOrangeLight.errorRed,
    dateTimeColor = ChildColorsOrangeLight.dateTimeColor,
    completedStatusColor = ChildColorsOrangeLight.completedStatusColor,
    cancelledStatusColor = ChildColorsOrangeLight.cancelledStatusColor,
    missedStatusColor = ChildColorsOrangeLight.missedStatusColor,
    upcomingStatusColor = ChildColorsOrangeLight.upcomingStatusColor
)

val ChildrenThemeDark = AppThemes(
    appointmentBackground = ChildColorsOrangeDark.appointmentBackground,
    appointmentText = ChildColorsOrangeDark.appointmentText,
    emergencyBackground = ChildColorsOrangeDark.emergencyBackground,
    emergencyText = ChildColorsOrangeDark.emergencyText,
    medicationBackground = ChildColorsOrangeDark.medicationBackground,
    medicationText = ChildColorsOrangeDark.medicationText,
    profileBackground = ChildColorsOrangeDark.profileBackground,
    profileText = ChildColorsOrangeDark.profileText,
    primary = ChildColorsOrangeDark.mainOrange,
    secondary = ChildColorsOrangeDark.lightOrange,
    accent = ChildColorsOrangeDark.accentAmber,
    screenBackground = ChildColorsOrangeDark.screenBackground,
    cardBackground = ChildColorsOrangeDark.cardBackground,
    textPrimary = ChildColorsOrangeDark.textPrimary,
    textSecondary = ChildColorsOrangeDark.textSecondary,
    dialogCardBackground = ChildColorsOrangeDark.dialogCardBackground,
    topBarBackground = ChildColorsOrangeDark.topBarBackground,
    topBarText = ChildColorsOrangeDark.topBarText,
    border = ChildColorsOrangeDark.borderLight,
    error = ChildColorsOrangeDark.errorRed,
    dateTimeColor = ChildColorsOrangeDark.dateTimeColor,
    completedStatusColor = ChildColorsOrangeDark.completedStatusColor,
    cancelledStatusColor = ChildColorsOrangeDark.cancelledStatusColor,
    missedStatusColor = ChildColorsOrangeDark.missedStatusColor,
    upcomingStatusColor = ChildColorsOrangeDark.upcomingStatusColor
)

// Helper function to get theme based on user type and dark mode
fun getAppTheme(userType: UserType, isDark: Boolean): AppThemes {
    return when (userType) {
        UserType.ELDERLY -> if (isDark) ElderlyThemeDark else ElderlyThemeLight
        UserType.CHILDREN -> if (isDark) ChildrenThemeDark else ChildrenThemeLight
    }
}
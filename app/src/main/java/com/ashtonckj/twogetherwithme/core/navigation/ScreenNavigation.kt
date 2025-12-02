package com.ashtonckj.twogetherwithme.core.navigation

sealed class ScreenNavigation(val route: String) {
    object Home : ScreenNavigation(Screen.HOME.route)
    object Notification : ScreenNavigation(Screen.NOTIFICATION.route)
    object Emergency : ScreenNavigation(Screen.EMERGENCY.route)
    object Appointment : ScreenNavigation(Screen.APPOINTMENT.route)
    object AddAppointment : ScreenNavigation(Screen.ADDAPPOINTMENT.route)
    object Medication : ScreenNavigation(Screen.MEDICATION.route)
    object AddMedication : ScreenNavigation(Screen.ADDMEDICATION.route)

    object Profile : ScreenNavigation(Screen.PROFILE.route)
    object EditProfile : ScreenNavigation(Screen.EDITPROFILE.route)
    object ChangePassword : ScreenNavigation(Screen.CHANGEPASSWORD.route)
    object ProfileInfo : ScreenNavigation(Screen.PROFILEINFO.route)
    object LoginProfile : ScreenNavigation(Screen.LOGINPROFILE.route)
    object RegisterProfile : ScreenNavigation(Screen.REGISTERPROFILE.route)
    object LinkedAccount : ScreenNavigation(Screen.LINKEDACCOUNT.route)
}

enum class Screen(val route: String) {
    HOME("home"),
    NOTIFICATION("notification"),
    EMERGENCY("emergency"),
    APPOINTMENT("appointment"),
    ADDAPPOINTMENT("addAppointment"),
    MEDICATION("medication"),
    ADDMEDICATION("addMedication"),
    PROFILE("profile"),
    EDITPROFILE("editProfile"),
    CHANGEPASSWORD("changePassword"),
    PROFILEINFO("profileInfo"),
    LOGINPROFILE("loginProfile"),
    REGISTERPROFILE("registerProfile"),
    LINKEDACCOUNT("linkedAccount")
}
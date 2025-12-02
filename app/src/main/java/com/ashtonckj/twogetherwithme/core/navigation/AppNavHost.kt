package com.ashtonckj.twogetherwithme.core.navigation

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ashtonckj.twogetherwithme.feature_appointment.ui.screen.AddAppointmentScreen
import com.ashtonckj.twogetherwithme.feature_appointment.ui.screen.AppointmentScreen
import com.ashtonckj.twogetherwithme.feature_appointment.ui.viewmodel.AddAppointmentViewModel
import com.ashtonckj.twogetherwithme.feature_appointment.ui.viewmodel.AppointmentViewModel
import com.ashtonckj.twogetherwithme.feature_emergency.ui.screen.EmergencyScreen
import com.ashtonckj.twogetherwithme.feature_home.ui.screen.HomeScreen
import com.ashtonckj.twogetherwithme.feature_home.ui.viewmodel.HomeViewModel
import com.ashtonckj.twogetherwithme.feature_notification.ui.screen.NotificationsScreen
import com.ashtonckj.twogetherwithme.feature_notification.ui.viewmodel.NotificationViewModel
import com.ashtonckj.twogetherwithme.feature_profile.ui.screen.ChangePasswordScreen
import com.ashtonckj.twogetherwithme.feature_profile.ui.screen.EditProfileScreen
import com.ashtonckj.twogetherwithme.feature_profile.ui.screen.PersonalInfoScreen
import com.ashtonckj.twogetherwithme.feature_profile.ui.screen.ProfileScreen
import com.ashtonckj.twogetherwithme.feature_profile.ui.viewmodel.ProfileViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

/*
* TODO LIST
*  - Remove all the hard coded phone numbers in repositories and viewmodels
*  - Make it so welcome card will take from the session manager or profile viewmodel on the user's name and information
*  - Make other screens like Appointment and Notification Screen to take the phone number from the session manager or profile viewmodel
*  - Make it so that the notifications arent hard coded phone numbers and take the linkedPhoneNumber
*  - Make it so that theres a new login page
*  - Maybe try to fix the issue where on loading the app, the screen is plain white...
*  - Make Settings functional where it can toggle the dark mode and light mode
*  - Test Profile Screens cuz I didn't test it yet and just pasted it, theres also a few more other profile screens which needs to be implemented from the old code
*  - Make Forgot Password Screen functional
*
*  I debug the app, if you search "Appointment notification sent from child" then you will find out that child and elderly phone isnt registered... remember to fix that
* */

@Composable
fun AppNavHost(
    context: Context
) {
    val navController = rememberNavController()

    HideSystemBarsWithSwipeAccess()

    // ViewModels for app screens
    val homeViewModel: HomeViewModel = hiltViewModel()
    val appointmentViewModel: AppointmentViewModel = hiltViewModel()
    val profileViewModel: ProfileViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = ScreenNavigation.Home.route
    ) {
        composable(ScreenNavigation.Home.route) {
            val notificationViewModel: NotificationViewModel = hiltViewModel()

            LaunchedEffect(homeViewModel) {
                homeViewModel.navigation.collect { event ->
                    when (event) {
                        is ScreenNavigation.Home -> navController.navigate(ScreenNavigation.Home.route)
                        is ScreenNavigation.Emergency -> navController.navigate(
                            ScreenNavigation.Emergency.route)
                        is ScreenNavigation.Notification -> navController.navigate(
                            ScreenNavigation.Notification.route)
                        is ScreenNavigation.Appointment -> navController.navigate(
                            ScreenNavigation.Appointment.route)
                        is ScreenNavigation.AddAppointment -> navController.navigate(
                            ScreenNavigation.AddAppointment.route)
                        is ScreenNavigation.Medication -> navController.navigate(
                            ScreenNavigation.Medication.route)
                        is ScreenNavigation.AddMedication -> navController.navigate(
                            ScreenNavigation.AddMedication.route)
                        is ScreenNavigation.ChangePassword -> navController.navigate(
                            ScreenNavigation.ChangePassword.route)
                        is ScreenNavigation.EditProfile -> navController.navigate(
                            ScreenNavigation.EditProfile.route)
                        is ScreenNavigation.Profile -> navController.navigate(
                            ScreenNavigation.Profile.route)
                        is ScreenNavigation.ProfileInfo -> navController.navigate(
                            ScreenNavigation.ProfileInfo.route)
                        is ScreenNavigation.LoginProfile -> navController.navigate(
                            ScreenNavigation.LoginProfile.route)
                        is ScreenNavigation.RegisterProfile -> navController.navigate(
                            ScreenNavigation.RegisterProfile.route)
                        is ScreenNavigation.LinkedAccount -> navController.navigate(
                            ScreenNavigation.LinkedAccount.route)
                    }
                }
            }

            HomeScreen(
                navController = navController,
                homeViewModel = homeViewModel,
                notificationViewModel = notificationViewModel,
                appointmentViewModel = appointmentViewModel,
                context = context,
            )
        }

        composable(ScreenNavigation.Notification.route) {
            val notificationViewModel: NotificationViewModel = hiltViewModel()

            NotificationsScreen(
                notificationViewModel = notificationViewModel,
                navController = navController,
                onMarkAllAsRead = { /* ViewModel handles this */ },
                onNotificationClick = { notification ->
                    if (!notification.readStatus) {
                        notificationViewModel.markAsRead(notification.id)
                    }
                },
                onMarkAsRead = { id -> notificationViewModel.markAsRead(id) },
                onReturnHomeClick = {
                    navController.navigate(ScreenNavigation.Home.route) {
                        popUpTo(ScreenNavigation.Notification.route) { inclusive = true }
                    }
                }
            )
        }

        composable(ScreenNavigation.Emergency.route) {
            EmergencyScreen(
                onCancel = { navController.navigate(ScreenNavigation.Home.route) },
                onConfirmEmergency = { navController.navigate(ScreenNavigation.Home.route) },
                profileViewModel = profileViewModel
            )
        }

        composable(ScreenNavigation.Appointment.route) {
            val notificationViewModel: NotificationViewModel = hiltViewModel()

            val currentUser = Firebase.auth.currentUser
            val userPhone = currentUser?.phoneNumber ?: "+60123456789"

            AppointmentScreen(
                notificationViewModel = notificationViewModel,
                appointmentViewModel = appointmentViewModel,
                onAddAppointmentClick = {
                    navController.navigate(
                        ScreenNavigation.AddAppointment.route +
                                "?isRebook=false" +
                                "&hospital=" +
                                "&medicalSpeciality=" +
                                "&doctorName=" +
                                "&originalScheduledAt=0" +
                                "&originalNotes=" +
                                "&originalAppointmentId="
                    )
                },
                onReturnHomeClick = {
                    navController.navigate(ScreenNavigation.Home.route) {
                        popUpTo(ScreenNavigation.Home.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                navController = navController
            )
        }

        composable(
            route = ScreenNavigation.AddAppointment.route +
                    "?isRebook={isRebook}" +
                    "&hospital={hospital}" +
                    "&medicalSpeciality={medicalSpeciality}" +
                    "&doctorName={doctorName}" +
                    "&originalScheduledAt={originalScheduledAt}" +
                    "&originalNotes={originalNotes}" +
                    "&originalAppointmentId={originalAppointmentId}",
            arguments = listOf(
                navArgument("isRebook") { type = NavType.BoolType; defaultValue = false },
                navArgument("hospital") { type = NavType.StringType; defaultValue = "" },
                navArgument("medicalSpeciality") { type = NavType.StringType; defaultValue = "" },
                navArgument("doctorName") { type = NavType.StringType; defaultValue = "" },
                navArgument("originalScheduledAt") { type = NavType.LongType; defaultValue = 0L },
                navArgument("originalNotes") { type = NavType.StringType; defaultValue = "" },
                navArgument("originalAppointmentId") { type = NavType.StringType; defaultValue = "" }
            )
        ) { backStackEntry ->
            val addAppointmentViewModel: AddAppointmentViewModel = hiltViewModel()
            AddAppointmentScreen(
                navController = navController,
                isRebook = backStackEntry.arguments?.getBoolean("isRebook") ?: false,
                hospital = backStackEntry.arguments?.getString("hospital") ?: "",
                medicalSpeciality = backStackEntry.arguments?.getString("medicalSpeciality") ?: "",
                doctorName = backStackEntry.arguments?.getString("doctorName") ?: "",
                originalScheduledAt = backStackEntry.arguments?.getLong("originalScheduledAt"),
                originalNotes = backStackEntry.arguments?.getString("originalNotes"),
                originalAppointmentId = backStackEntry.arguments?.getString("originalAppointmentId"),
                addAppointmentViewModel = addAppointmentViewModel,
                profileViewModel = profileViewModel
            )
        }

        composable(ScreenNavigation.Profile.route) {
            val notificationViewModel: NotificationViewModel = hiltViewModel()

            ProfileScreen(
                navController = navController,
                profileViewModel = profileViewModel,
                notificationViewModel = notificationViewModel
            )
        }

        composable(ScreenNavigation.EditProfile.route) {
            EditProfileScreen(
                navController = navController,
                profileViewModel = profileViewModel
            )
        }

        composable(ScreenNavigation.ChangePassword.route) {
            ChangePasswordScreen(
                navController = navController,
                profileViewModel = profileViewModel
            )
        }

        composable(ScreenNavigation.ProfileInfo.route) {
            PersonalInfoScreen(
                navController = navController,
                profileViewModel = profileViewModel
            )
        }

        composable(ScreenNavigation.LoginProfile.route) {

        }

        composable(ScreenNavigation.RegisterProfile.route) {

        }
    }
}

@Composable
fun HideSystemBarsWithSwipeAccess() {
    val view = LocalView.current

    DisposableEffect(Unit) {
        val window = (view.context as ComponentActivity).window
        val windowInsetsController = WindowCompat.getInsetsController(window, view)

        // Hide system bars but allow swipe access
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        onDispose {
            // Keep hidden behavior when leaving screen
        }
    }
}
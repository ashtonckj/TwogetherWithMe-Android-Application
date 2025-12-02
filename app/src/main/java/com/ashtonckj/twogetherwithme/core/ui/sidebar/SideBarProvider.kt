package com.ashtonckj.twogetherwithme.core.ui.sidebar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.navigation.ScreenNavigation

object SideBarProvider {

    @Composable
    private fun buildElderlySideBarItemUiState(): List<SideBarItemUiState> {
        return listOf(
            SideBarItemUiState(
                id = "home",
                title = stringResource(R.string.elderly_sidebar_home),
                contentDescription = stringResource(R.string.home_desc),
                icon = Icons.Default.Home
            ),
            SideBarItemUiState(
                id = "appointment",
                title = stringResource(R.string.elderly_sidebar_appointments),
                contentDescription = stringResource(R.string.appointment_desc),
                icon = Icons.Default.DateRange
            ),
            SideBarItemUiState(
                id = "medication",
                title = stringResource(R.string.elderly_sidebar_medication),
                contentDescription = stringResource(R.string.medication_desc),
                icon = Icons.Default.Close //LocalHospital
            ),
            SideBarItemUiState(
                id = "settings",
                title = stringResource(R.string.elderly_sidebar_settings),
                contentDescription = stringResource(R.string.settings_desc),
                icon = Icons.Default.Settings
            ),
            SideBarItemUiState(
                id = "profile",
                title = stringResource(R.string.elderly_sidebar_profile),
                contentDescription = stringResource(R.string.profile_desc),
                icon = Icons.Default.Person
            )
        )
    }

    val elderlySideBarItemUiState: List<SideBarItemUiState> @Composable get() = buildElderlySideBarItemUiState()

    @Composable
    private fun buildChildrenSideBarItemUiState(): List<SideBarItemUiState> {
        return listOf(
            SideBarItemUiState(
                id = "home",
                title = stringResource(R.string.children_sidebar_home),
                contentDescription = stringResource(R.string.home_desc),
                icon = Icons.Default.Home
            ),
            SideBarItemUiState(
                id = "bookappointment",
                title = stringResource(R.string.children_sidebar_book_appointments),
                contentDescription = stringResource(R.string.book_appointment_desc),
                icon = Icons.Default.DateRange
            ),
            SideBarItemUiState(
                id = "appointment",
                title = stringResource(R.string.children_sidebar_appointments),
                contentDescription = stringResource(R.string.appointment_desc),
                icon = Icons.Default.DateRange
            ),
            SideBarItemUiState(
                id = "missedappointment",
                title = stringResource(R.string.children_sidebar_missed_appointments),
                contentDescription = stringResource(R.string.missed_appointment_desc),
                icon = Icons.Default.Close //EventBusy
            ),
            SideBarItemUiState(
                id = "medication",
                title = stringResource(R.string.children_sidebar_medication),
                contentDescription = stringResource(R.string.medication_desc),
                icon = Icons.Default.Close //LocalHospital
            ),
            SideBarItemUiState(
                id = "settings",
                title = stringResource(R.string.children_sidebar_settings),
                contentDescription = stringResource(R.string.settings_desc),
                icon = Icons.Default.Settings
            ),
            SideBarItemUiState(
                id = "profile",
                title = stringResource(R.string.children_sidebar_profile),
                contentDescription = stringResource(R.string.profile_desc),
                icon = Icons.Default.Person
            )
        )
    }

    val childrenSideBarItemUiState: List<SideBarItemUiState> @Composable get() = buildChildrenSideBarItemUiState()

    fun handleDrawerNavigation(
        item: SideBarItemUiState,
        navController: NavController,
        currentRoute: String? = null
    ) {
        when (item.id) {
            "home" -> {
                if (currentRoute != ScreenNavigation.Home.route) {
                    navController.navigate(ScreenNavigation.Home.route) {
                        popUpTo(ScreenNavigation.Home.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            "appointment" -> {
                if (currentRoute != ScreenNavigation.Appointment.route) {
                    navController.navigate(ScreenNavigation.Appointment.route) {
                        launchSingleTop = true
                    }
                }
            }
            "notification" -> {
                if (currentRoute != ScreenNavigation.Notification.route) {
                    navController.navigate(ScreenNavigation.Notification.route) {
                        launchSingleTop = true
                    }
                }
            }

            "profile" -> {

            }

            "settings" -> {
                // You can either create a dedicated settings screen or redirect to profile
                navController.navigate("settings") {
                    launchSingleTop = true
                }
            }
            "logout" -> {

            }
        }
    }
}
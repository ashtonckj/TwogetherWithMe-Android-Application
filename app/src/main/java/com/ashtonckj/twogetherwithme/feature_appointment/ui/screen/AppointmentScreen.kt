package com.ashtonckj.twogetherwithme.feature_appointment.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.navigation.ScreenNavigation
import com.ashtonckj.twogetherwithme.core.ui.sidebar.DrawerWrapper
import com.ashtonckj.twogetherwithme.core.ui.sidebar.SideBarProvider.handleDrawerNavigation
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.ui.theme.ThemeManager
import com.ashtonckj.twogetherwithme.core.ui.theme.UserType
import com.ashtonckj.twogetherwithme.core.ui.topbar.TopBar
import com.ashtonckj.twogetherwithme.core.ui.topbar.TopBarConfigurations
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.core.utils.getSp
import com.ashtonckj.twogetherwithme.feature_appointment.data.local.AppointmentEntity
import com.ashtonckj.twogetherwithme.feature_appointment.domain.model.AppointmentStatus
import com.ashtonckj.twogetherwithme.feature_appointment.ui.components.dialogs.DateFilterDialog
import com.ashtonckj.twogetherwithme.feature_appointment.ui.components.dialogs.QRCodeDialog
import com.ashtonckj.twogetherwithme.feature_appointment.ui.viewmodel.AppointmentViewModel
import com.ashtonckj.twogetherwithme.feature_notification.ui.viewmodel.NotificationViewModel
import kotlinx.coroutines.launch

@Composable
fun AppointmentScreen(
    notificationViewModel: NotificationViewModel,
    appointmentViewModel: AppointmentViewModel,
    onAddAppointmentClick: () -> Unit = {},
    onReturnHomeClick: () -> Unit = {},
    navController: NavController
) {
    // State from ViewModel
    val upcomingAppointments by appointmentViewModel.upcomingAppointments.collectAsStateWithLifecycle()
    val completedAppointments by appointmentViewModel.completedAppointments.collectAsStateWithLifecycle()
    val missedAppointments by appointmentViewModel.missedAppointments.collectAsStateWithLifecycle()
    val cancelledAppointments by appointmentViewModel.cancelledAppointments.collectAsStateWithLifecycle()
    val uiState by appointmentViewModel.uiState.collectAsStateWithLifecycle()
    val currentDateFilter by appointmentViewModel.currentDateFilter.collectAsStateWithLifecycle()

    // Local state
    var selectedTab by remember { mutableStateOf(AppointmentStatus.UPCOMING) }
    var selectedAppointment by remember { mutableStateOf<AppointmentEntity?>(null) }
    var showDateFilterDialog by remember { mutableStateOf(false) }

    val tabs = listOf(
        AppointmentStatus.UPCOMING,
        AppointmentStatus.COMPLETED,
        AppointmentStatus.MISSED,
        AppointmentStatus.CANCELLED
    )

    val currentRoute = navController.currentDestination?.route

    val userType = appointmentViewModel.userType

    val topBarConfig = when (userType) {
        UserType.ELDERLY -> TopBarConfigurations.getElderlyAppointmentTopBarConfig()
        UserType.CHILDREN -> TopBarConfigurations.getChildrenAppointmentTopBarConfig()
    }

    val isChildrenAccount = when (userType) {
        UserType.ELDERLY -> false
        UserType.CHILDREN -> true
    }

    // Handle UI state messages
    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            appointmentViewModel.clearError()
        }
    }

    DrawerWrapper(
        onDrawerItemClick = { item ->
            handleDrawerNavigation(item, navController, currentRoute)
        },
        enableSwipeGesture = true
    ) { drawerState, scope ->
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            TopBar(
                config = topBarConfig,
                notificationViewModel = notificationViewModel,
                onLeftIconClick = {
                    scope.launch {
                        drawerState.open()
                    }
                },
                onRightIconClick = {
                    navController.navigate(ScreenNavigation.Notification.route)
                }
            )

            // Tab Row
            ScrollableTabRow(
                selectedTabIndex = tabs.indexOf(selectedTab),
                containerColor = AppTheme.topBarBackground,
                contentColor = AppTheme.topBarText,
                edgePadding = 0.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        Modifier
                            .tabIndicatorOffset(tabPositions[tabs.indexOf(selectedTab)])
                            .height(getDp(4f)),
                        color = AppTheme.accent
                    )
                }
            ) {
                tabs.forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(getDp(8f))
                            ) {
                                Text(
                                    text = when (tab) {
                                        AppointmentStatus.UPCOMING -> stringResource(R.string.appointment_status_upcoming)
                                        AppointmentStatus.COMPLETED -> stringResource(R.string.appointment_status_completed)
                                        AppointmentStatus.MISSED -> stringResource(R.string.appointment_status_missed)
                                        AppointmentStatus.CANCELLED -> stringResource(R.string.appointment_status_cancelled)
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = getSp(18f)
                                )

                                // Add count badge based on tab type
                                val count = when (tab) {
                                    AppointmentStatus.UPCOMING -> upcomingAppointments.size
                                    AppointmentStatus.COMPLETED -> completedAppointments.size
                                    AppointmentStatus.MISSED -> missedAppointments.size
                                    AppointmentStatus.CANCELLED -> cancelledAppointments.size
                                }

                                if (count > 0 && tab == AppointmentStatus.UPCOMING) {
                                    CountBadge(
                                        count = count
                                    )
                                }
                            }
                        }
                    )
                }
            }

            // Date Filter and Home Button Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppTheme.screenBackground)
                    .padding(horizontal = getDp(16f), vertical = getDp(8f)),
                horizontalArrangement = Arrangement.spacedBy(getDp(8f))
            ) {
                if (selectedTab != AppointmentStatus.UPCOMING) {
                    // Date Filter Button
                    Button(
                        onClick = { showDateFilterDialog = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppTheme.dateTimeColor
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = stringResource(R.string.date_filter_dialog_title),
                            tint = AppTheme.screenBackground,
                            modifier = Modifier.size(getDp(18f))
                        )
                        Spacer(modifier = Modifier.width(getDp(8f)))
                        Text(
                            text = currentDateFilter.displayName,
                            color = AppTheme.screenBackground,
                            fontSize = getSp(14f),
                            fontWeight = FontWeight.Medium
                        )

                    }
                }

                // Home Button
                Button(
                    onClick = onReturnHomeClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppTheme.primary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = getDp(4f),
                        pressedElevation = 6.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = stringResource(R.string.home_button_text),
                        tint = AppTheme.screenBackground,
                        modifier = Modifier.size(getDp(18f))
                    )
                    Spacer(modifier = Modifier.width(getDp(8f)))
                    Text(
                        text = stringResource(R.string.home_button_text),
                        color = AppTheme.screenBackground,
                        fontSize = getSp(14f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Content based on selected tab
            when (selectedTab) {
                AppointmentStatus.UPCOMING -> {
                    ViewUpcomingAppointments(
                        onAddAppointmentClick = onAddAppointmentClick,
                        onCancelAppointment = { appointment, reason ->
                            appointmentViewModel.markAppointmentCancelled(
                                appointment.id,
                                appointment.cancelledReason
                            )
                        },
                        onCompleteAppointment = { appointment ->
                            appointmentViewModel.markAppointmentCompleted(appointment.id)
                        },
                        onQRCodeClick = { appointment ->
                            selectedAppointment = appointment
                        },
                        appointments = upcomingAppointments,
                        isChildrenAccount = isChildrenAccount,
                        isLoading = uiState.isLoading
                    )
                }

                AppointmentStatus.MISSED -> {
                    ViewMissedAppointments(
                        onRebookAppointment = { appointment ->
                            navController.navigate(
                                "addAppointment?isRebook=true&hospital=${appointment.hospital}&medicalSpeciality=${appointment.medicalSpeciality}&doctorName=${appointment.doctorName}&originalScheduledAt=${appointment.scheduledAt}&originalNotes=${appointment.notes}&originalAppointmentId=${appointment.id}"
                            )
                        },
                        onCompleteAppointment = { appointment ->
                            appointmentViewModel.markAppointmentCompleted(appointment.id)
                        },
                        onCancelAppointment = { appointment, reason ->
                            appointmentViewModel.markAppointmentCancelled(appointment.id, appointment.cancelledReason)
                        },
                        missedAppointments = missedAppointments,
                        isChildrenAccount = isChildrenAccount,
                        isLoading = uiState.isLoading
                    )
                }

                AppointmentStatus.COMPLETED -> {
                    ViewCompletedAppointments(
                        onMissAppointment = { appointment ->
                            appointmentViewModel.markAppointmentMissed(appointment.id)
                        },
                        completedAppointments = completedAppointments,
                        isChildrenAccount = isChildrenAccount,
                        isLoading = uiState.isLoading
                    )
                }

                AppointmentStatus.CANCELLED -> {
                    ViewCancelledAppointments(
                        onRebookAppointment = { appointment ->
                            navController.navigate(
                                "addAppointment?isRebook=true&hospital=${appointment.hospital}&medicalSpeciality=${appointment.medicalSpeciality}&doctorName=${appointment.doctorName}&originalScheduledAt=${appointment.scheduledAt}&originalNotes=${appointment.notes}&originalAppointmentId=${appointment.id}"
                            )
                        },
                        cancelledAppointments = cancelledAppointments,
                        isChildrenAccount = isChildrenAccount,
                        isLoading = uiState.isLoading
                    )
                }
            }
        }

        // QR Code Dialog
        selectedAppointment?.let { appointment ->
            QRCodeDialog(
                appointment = appointment,
                onDismiss = { selectedAppointment = null }
            )
        }

        // Date Filter Dialog
        if (showDateFilterDialog) {
            DateFilterDialog(
                currentFilter = currentDateFilter,
                onFilterSelected = { filter ->
                    appointmentViewModel.setDateFilter(filter)
                    showDateFilterDialog = false
                },
                onDismiss = { showDateFilterDialog = false }
            )
        }

        // Loading indicator
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = AppTheme.primary
                )
            }
        }
    }
}

@Composable
private fun CountBadge(
    count: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = AppTheme.accent,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = getDp(6f), vertical = getDp(2f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = count.toString(),
            color = Color.White,
            fontSize = getSp(10f),
            fontWeight = FontWeight.Bold
        )
    }
}
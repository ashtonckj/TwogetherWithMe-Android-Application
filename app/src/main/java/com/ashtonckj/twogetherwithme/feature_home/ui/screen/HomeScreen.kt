package com.ashtonckj.twogetherwithme.feature_home.ui.screen

import android.app.Activity
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseInCubic
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.ui.sidebar.DrawerWrapper
import com.ashtonckj.twogetherwithme.core.ui.sidebar.SideBarProvider.handleDrawerNavigation
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.ui.theme.ThemeManager
import com.ashtonckj.twogetherwithme.core.ui.theme.UserType
import com.ashtonckj.twogetherwithme.core.ui.topbar.TopBar
import com.ashtonckj.twogetherwithme.core.ui.topbar.TopBarConfigurations
import com.ashtonckj.twogetherwithme.core.utils.TestAccountDebugPanel
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.feature_appointment.ui.viewmodel.AppointmentViewModel
import com.ashtonckj.twogetherwithme.feature_home.ui.components.AddMedicationCard
import com.ashtonckj.twogetherwithme.feature_home.ui.components.AppointmentsCard
import com.ashtonckj.twogetherwithme.feature_home.ui.components.BookAppointmentCard
import com.ashtonckj.twogetherwithme.feature_home.ui.components.EmergencyCard
import com.ashtonckj.twogetherwithme.feature_home.ui.components.MedicationCard
import com.ashtonckj.twogetherwithme.feature_home.ui.components.ProfileCard
import com.ashtonckj.twogetherwithme.feature_home.ui.components.WelcomeCard
import com.ashtonckj.twogetherwithme.feature_home.ui.model.CardUiModel
import com.ashtonckj.twogetherwithme.feature_home.ui.model.CardsProvider
import com.ashtonckj.twogetherwithme.feature_home.ui.uistate.HomeUiState
import com.ashtonckj.twogetherwithme.feature_home.ui.viewmodel.HomeViewModel
import com.ashtonckj.twogetherwithme.feature_notification.ui.viewmodel.NotificationViewModel
import com.ashtonckj.twogetherwithme.feature_profile.domain.repository.ProfileRepository
import com.ashtonckj.twogetherwithme.feature_profile.ui.viewmodel.ProfileViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel,
    notificationViewModel: NotificationViewModel,
    appointmentViewModel: AppointmentViewModel,
    navController: NavController,
    context: Context
) {
    val uiState by homeViewModel.uiState.collectAsState()

    ThemeManager.setUserType(uiState.userType)

    val userType by ThemeManager.currentUserType.collectAsState()

    val topBarConfig = when (userType) {
        UserType.ELDERLY -> TopBarConfigurations.getElderlyDefaultTopBarConfig()
        UserType.CHILDREN -> TopBarConfigurations.getChildrenDefaultTopBarConfig()
    }

    val homeCardItems = when (userType) {
        UserType.ELDERLY -> CardsProvider.elderlyCards
        UserType.CHILDREN -> CardsProvider.childrenCards
    }

    val currentRoute = navController.currentDestination?.route

    LaunchedEffect(uiState) {
        homeViewModel.initialize(uiState.profileData.username, uiState.userType)
    }

    DrawerWrapper(
        onDrawerItemClick = { item ->
            handleDrawerNavigation(item, navController, currentRoute)
        },
        enableSwipeGesture = true
    ) { drawerState, scope ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.screenBackground)
        ) {
            TopBar(
                config = topBarConfig,
                notificationViewModel = notificationViewModel,
                onLeftIconClick = {
                    scope.launch {
                        drawerState.open()
                    }
                },
                onRightIconClick = { homeViewModel.onNotificationClicked() }
            )

            Box(
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(getDp(16f)),
                    verticalArrangement = Arrangement.spacedBy(getDp(16f))
                ) {
                    TestAccountDebugPanel(
                        onAccountChanged = {
                            appointmentViewModel.refreshFromSession()
                            homeViewModel.refreshFromSession()
                        }
                    )

                    WelcomeCard(
                        welcomeData = uiState.welcomeData
                    )

                    when (userType) {
                        UserType.ELDERLY -> {
                            ElderlyHomeGridLayout(
                                homeCardItems = homeCardItems,
                                uiState = uiState,
                                homeViewModel = homeViewModel,
                                appointmentViewModel = appointmentViewModel,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        UserType.CHILDREN -> {
                            ChildrenHomeGridLayout(
                                homeCardItems = homeCardItems,
                                uiState = uiState,
                                homeViewModel = homeViewModel,
                                appointmentViewModel = appointmentViewModel,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                DoubleTapExitHandler(
                    onExitApp = { (context as? Activity)?.finish() }
                )
            }
            HorizontalDivider(
                color = Color.LightGray.copy(alpha = 0.4f),
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = getDp(16f))
            )
            Spacer(Modifier.height(getDp(24f)))
        }
    }

    if (uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

@Composable
fun ElderlyHomeGridLayout(
    homeCardItems: List<CardUiModel>,
    uiState: HomeUiState,
    homeViewModel: HomeViewModel,
    appointmentViewModel: AppointmentViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(getDp(16f), Alignment.Top)
    ) {
        val appointmentCard = homeCardItems[0] as CardUiModel.Data
        // Appointments Card with real data
        AppointmentsCard(
            config = CardUiModel.Data(
                title = uiState.appointmentData.title,
                subtitle = uiState.appointmentData.subtitle,
                description = uiState.appointmentData.description,
                icon = appointmentCard.icon,
                textColor = appointmentCard.textColor,
                backgroundColor = appointmentCard.backgroundColor,
                shadowColor = appointmentCard.shadowColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .heightIn(min = getDp(120f))
                .clickable { homeViewModel.onAppointmentClicked() },
            appointmentViewModel = appointmentViewModel
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(2f),
            horizontalArrangement = Arrangement.spacedBy(getDp(16f))
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(getDp(16f))
            ) {
                // Emergency Card
                EmergencyCard(
                    config = homeCardItems[1] as CardUiModel.Action,
                    onEmergencyClick = { homeViewModel.onEmergencyClicked() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    iconSize = getDp(90f),
                    shadowElevation = getDp(4f)
                )

                // Profile Card
                ProfileCard(
                    config = homeCardItems[3] as CardUiModel.Action,
                    subtitle = uiState.profileData.username,
                    onProfileClick = { homeViewModel.onProfileClicked() },
                    modifier = Modifier.weight(1f),
                    iconSize = getDp(90f),
                    shadowElevation = getDp(4f)
                )
            }

            val medicationCard = homeCardItems[2] as CardUiModel.Data
            // Medication Card with real data
            MedicationCard(
                config = CardUiModel.Data(
                    title = stringResource(R.string.medication_card_title),
                    subtitle = "${uiState.medicationData.completedCount}/${uiState.medicationData.totalCount}" + stringResource(R.string.medication_completed_text),
                    description = stringResource(R.string.next_text) + (uiState.medicationData.nextMedicationTime ?: "None"),
                    icon = medicationCard.icon,
                    textColor = medicationCard.textColor,
                    backgroundColor = medicationCard.backgroundColor,
                    shadowColor = medicationCard.shadowColor
                ),
                medications = uiState.medicationData.todayMedications,
                onMedicationCompleted = { medicationName ->
                    //homeViewModel.onMedicationCompleted(medicationName)
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { homeViewModel.onMedicationClicked() }
            )
        }
    }
}

@Composable
fun ChildrenHomeGridLayout(
    homeCardItems: List<CardUiModel>,
    uiState: HomeUiState,
    homeViewModel: HomeViewModel,
    appointmentViewModel: AppointmentViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(getDp(16f), Alignment.Top)
    ) {
        val appointmentCard = homeCardItems[0] as CardUiModel.Data
        AppointmentsCard(
            config = CardUiModel.Data(
                title = uiState.appointmentData.title,
                subtitle = uiState.appointmentData.subtitle,
                description = uiState.appointmentData.description,
                icon = appointmentCard.icon,
                textColor = appointmentCard.textColor,
                backgroundColor = appointmentCard.backgroundColor,
                shadowColor = appointmentCard.shadowColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .heightIn(min = getDp(120f))
                .clickable { homeViewModel.onAppointmentClicked() },
            appointmentViewModel = appointmentViewModel
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(2f),
            horizontalArrangement = Arrangement.spacedBy(getDp(16f))
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(getDp(16f))
            ) {
                // Book Appointment for children
                BookAppointmentCard(
                    config = homeCardItems[1] as CardUiModel.Action,
                    onBookAppointmentClick = { homeViewModel.onBookAppointmentClicked() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    iconSize = getDp(70f),
                    shadowElevation = getDp(4f)

                )

                ProfileCard(
                    config = homeCardItems[3] as CardUiModel.Action,
                    subtitle = uiState.profileData.username,
                    onProfileClick = { homeViewModel.onProfileClicked() },
                    modifier = Modifier.weight(1f),
                    iconSize = getDp(70f),
                    shadowElevation = getDp(4f)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(getDp(16f))
            ) {
                val medicationCard = homeCardItems[2] as CardUiModel.Data
                // Medication card (smaller for children layout)
                MedicationCard(
                    config = CardUiModel.Data(
                        title = stringResource(R.string.children_sidebar_medication),
                        subtitle = "${uiState.medicationData.completedCount}/${uiState.medicationData.totalCount}",
                        description = uiState.medicationData.nextMedicationTime,
                        icon = medicationCard.icon,
                        textColor = medicationCard.textColor,
                        backgroundColor = medicationCard.backgroundColor,
                        shadowColor = medicationCard.shadowColor
                    ),
                    medications = uiState.medicationData.todayMedications,
                    onMedicationCompleted = { medicationName ->
                        //homeViewModel.onMedicationCompleted(medicationName)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .clickable { homeViewModel.onMedicationClicked() }
                )

                // Add Medication Card
                AddMedicationCard(
                    config = homeCardItems[4] as CardUiModel.Action,
                    onAddMedicationClick = { homeViewModel.onAddMedicationClicked() },
                    modifier = Modifier.weight(1f),
                    iconSize = getDp(70f),
                    shadowElevation = getDp(4f)
                )
            }
        }
    }
}

@Composable
fun DoubleTapExitHandler(
    onExitApp: () -> Unit,
    exitTimeoutMs: Long = 2000L // 2 seconds timeout
) {
    var backPressedTime by remember { mutableLongStateOf(0L) }
    var showExitMessage by remember { mutableStateOf(false) }

    // Auto-hide the "press again to exit" message
    LaunchedEffect(showExitMessage) {
        if (showExitMessage) {
            delay(exitTimeoutMs)
            showExitMessage = false
            backPressedTime = 0L
        }
    }

    BackHandler {
        val currentTime = System.currentTimeMillis()

        if (currentTime - backPressedTime < exitTimeoutMs) {
            // Second press within timeout - exit app
            onExitApp()
        } else {
            // First press - show message and start timer
            backPressedTime = currentTime
            showExitMessage = true
        }
    }
    if (showExitMessage) {
        PressBackAgainToExitOverlay()
    }
}

@Composable
fun PressBackAgainToExitOverlay(
    onDismiss: () -> Unit = {}
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
        // Auto dismiss after 2 seconds
        delay(2000)
        isVisible = false
        delay(200) // Wait for exit animation
        onDismiss()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = isVisible,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(300, easing = EaseOutCubic)
            ) + fadeIn(animationSpec = tween(300)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(200, easing = EaseInCubic)
            ) + fadeOut(animationSpec = tween(200))
        ) {
            Card(
                modifier = Modifier
                    .padding(horizontal = getDp(16f), vertical = getDp(32f)),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Black.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = getDp(20f), vertical = getDp(16f)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(getDp(12f))
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(getDp(24f))
                    )
                    Text(
                        text = stringResource(R.string.exit_text),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
package com.ashtonckj.twogetherwithme.feature_appointment.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.FreeCancellation
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.core.utils.getSp
import com.ashtonckj.twogetherwithme.feature_appointment.data.local.AppointmentEntity
import com.ashtonckj.twogetherwithme.feature_appointment.domain.model.AppointmentStatus
import com.ashtonckj.twogetherwithme.feature_appointment.ui.components.AppointmentCard
import com.ashtonckj.twogetherwithme.feature_appointment.ui.components.MarkAsCancelledDialog
import com.ashtonckj.twogetherwithme.feature_appointment.ui.components.MarkAsCompletedDialog
import com.ashtonckj.twogetherwithme.feature_appointment.ui.components.MarkAsMissedDialog
import com.ashtonckj.twogetherwithme.feature_appointment.ui.components.MenuAction
import com.ashtonckj.twogetherwithme.feature_appointment.ui.components.RebookAppointmentDialog

@Composable
fun ViewAppointments(
    appointments: List<AppointmentEntity>,
    status: AppointmentStatus,
    isChildrenAccount: Boolean,
    isLoading: Boolean,
    onAddAppointmentClick: () -> Unit = {},
    onCancelAppointment: (AppointmentEntity, String) -> Unit = { _, _ -> },
    onCompleteAppointment: (AppointmentEntity) -> Unit = {},
    onMissAppointment: (AppointmentEntity) -> Unit = {},
    onQRCodeClick: (AppointmentEntity) -> Unit = {},
    onRebookAppointment: (AppointmentEntity) -> Unit = {},
    onMenuAction: (AppointmentEntity, MenuAction) -> Unit = { _, _ -> }
) {
    var selectedAppointment by remember { mutableStateOf<AppointmentEntity?>(null) }
    var showMarkCompletedDialog by remember { mutableStateOf(false) }
    var showMarkMissedDialog by remember { mutableStateOf(false) }
    var showMarkCancelledDialog by remember { mutableStateOf(false) }
    var showRebookDialog by remember { mutableStateOf(false) }

    val emptyStateConfig = when (status) {
        AppointmentStatus.UPCOMING -> EmptyStateConfig(
            icon = Icons.Default.EventAvailable,
            title = stringResource(R.string.appointment_empty_state_upcoming_title),
            subtitle = if (isChildrenAccount) {
                stringResource(R.string.appointment_empty_state_upcoming_subtitle_child)
            } else {
                stringResource(R.string.appointment_empty_state_upcoming_subtitle_elderly)
            }
        )
        AppointmentStatus.COMPLETED -> EmptyStateConfig(
            icon = Icons.Default.CheckCircle,
            title = stringResource(R.string.appointment_empty_state_completed_title),
            subtitle = stringResource(R.string.appointment_empty_state_completed_subtitle)
        )
        AppointmentStatus.CANCELLED -> EmptyStateConfig(
            icon = Icons.Default.FreeCancellation,
            title = stringResource(R.string.appointment_empty_state_cancelled_title),
            subtitle = stringResource(R.string.appointment_empty_state_cancelled_subtitle_)
        )
        AppointmentStatus.MISSED -> EmptyStateConfig(
            icon = Icons.Default.EventBusy,
            title = stringResource(R.string.appointment_empty_state_missed_title),
            subtitle = stringResource(R.string.appointment_empty_state_missed_subtitle_)
        )
    }

    Scaffold(
        floatingActionButton = {
            if (status == AppointmentStatus.UPCOMING && isChildrenAccount && !isLoading) {
                FloatingActionButton(
                    onClick = onAddAppointmentClick,
                    containerColor = AppTheme.accent,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.size(getDp(64f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.add_appointment_new_appointment),
                        tint = AppTheme.cardBackground,
                        modifier = Modifier.size(getDp(28f))
                    )
                }
            }
        },
        containerColor = AppTheme.screenBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (appointments.isEmpty() && !isLoading) {
                EmptyState(
                    icon = emptyStateConfig.icon,
                    title = emptyStateConfig.title,
                    subtitle = emptyStateConfig.subtitle,

                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = getDp(16f)),
                    verticalArrangement = Arrangement.spacedBy(getDp(16f)),
                    contentPadding = PaddingValues(
                        bottom = if (status == AppointmentStatus.UPCOMING && isChildrenAccount) getDp(88f) else getDp(16f)
                    )
                ) {
                    items(appointments) { appointment ->
                        AppointmentCard(
                            appointment = appointment,
                            status = status,
                            isChildrenAccount = isChildrenAccount,
                            onQRCodeClick = { onQRCodeClick(appointment) },
                            onCancelClick = { reason -> onCancelAppointment(appointment, reason) },
                            onCompleteClick = { onCompleteAppointment(appointment) },
                            onRebookClick = { onRebookAppointment(appointment) },
                            onMenuActionClick = { action ->
                                selectedAppointment = appointment
                                when (action) {
                                    MenuAction.MARK_COMPLETED -> showMarkCompletedDialog = true
                                    MenuAction.MARK_MISSED -> showMarkMissedDialog = true
                                    MenuAction.MARK_CANCELLED -> showMarkCancelledDialog = true
                                    MenuAction.REBOOK -> showRebookDialog = true
                                }
                            }
                        )
                    }
                }
            }
            // Confirmation Dialogs
            selectedAppointment?.let { appointment ->
                MarkAsCompletedDialog(
                    showDialog = showMarkCompletedDialog,
                    appointmentTitle = appointment.medicalSpeciality,
                    onConfirm = {
                        onCompleteAppointment(appointment)
                        showMarkCompletedDialog = false
                        selectedAppointment = null
                    },
                    onDismiss = {
                        showMarkCompletedDialog = false
                        selectedAppointment = null
                    }
                )

                MarkAsMissedDialog(
                    showDialog = showMarkMissedDialog,
                    appointmentTitle = appointment.medicalSpeciality,
                    onConfirm = {
                        onMissAppointment(appointment)
                        showMarkMissedDialog = false
                        selectedAppointment = null
                    },
                    onDismiss = {
                        showMarkMissedDialog = false
                        selectedAppointment = null
                    }
                )

                MarkAsCancelledDialog(
                    showDialog = showMarkCancelledDialog,
                    appointmentTitle = appointment.medicalSpeciality,
                    onConfirm = {
                        onCompleteAppointment(appointment)
                        showMarkCancelledDialog = false
                        selectedAppointment = null
                    },
                    onDismiss = {
                        showMarkCancelledDialog = false
                        selectedAppointment = null
                    }
                )

                RebookAppointmentDialog(
                    showDialog = showRebookDialog,
                    appointmentTitle = appointment.medicalSpeciality,
                    onConfirm = {
                        onRebookAppointment(appointment)
                        showRebookDialog = false
                        selectedAppointment = null
                    },
                    onDismiss = {
                        showRebookDialog = false
                        selectedAppointment = null
                    }
                )
            }
        }
    }
}

@Composable
fun ViewUpcomingAppointments(
    onAddAppointmentClick: () -> Unit = {},
    onCancelAppointment: (AppointmentEntity, String) -> Unit = { _, _ -> },
    onCompleteAppointment: (AppointmentEntity) -> Unit = {},
    onQRCodeClick: (AppointmentEntity) -> Unit = {},
    onMenuAction: (AppointmentEntity, MenuAction) -> Unit = { _, _ -> },
    appointments: List<AppointmentEntity>,
    isChildrenAccount: Boolean,
    isLoading: Boolean = false
) {
    ViewAppointments(
        appointments = appointments,
        status = AppointmentStatus.UPCOMING,
        isChildrenAccount = isChildrenAccount,
        isLoading = isLoading,
        onAddAppointmentClick = onAddAppointmentClick,
        onCancelAppointment = onCancelAppointment,
        onCompleteAppointment = onCompleteAppointment,
        onQRCodeClick = onQRCodeClick,
        onMenuAction = onMenuAction,

    )
}

@Composable
fun ViewCompletedAppointments(
    onMissAppointment: (AppointmentEntity) -> Unit = {},
    completedAppointments: List<AppointmentEntity>,
    onMenuAction: (AppointmentEntity, MenuAction) -> Unit = { _, _ -> },
    isChildrenAccount: Boolean,
    isLoading: Boolean = false
) {
    ViewAppointments(
        onMissAppointment = onMissAppointment,
        appointments = completedAppointments,
        status = AppointmentStatus.COMPLETED,
        isChildrenAccount = isChildrenAccount,
        isLoading = isLoading,
        onMenuAction = onMenuAction,

    )
}

@Composable
fun ViewCancelledAppointments(
    onRebookAppointment: (AppointmentEntity) -> Unit = {},
    cancelledAppointments: List<AppointmentEntity>,
    onMenuAction: (AppointmentEntity, MenuAction) -> Unit = { _, _ -> },
    isChildrenAccount: Boolean,
    isLoading: Boolean = false
) {
    ViewAppointments(
        onRebookAppointment = onRebookAppointment,
        appointments = cancelledAppointments,
        status = AppointmentStatus.CANCELLED,
        isChildrenAccount = isChildrenAccount,
        isLoading = isLoading,
        onMenuAction = onMenuAction,

    )
}

@Composable
fun ViewMissedAppointments(
    onRebookAppointment: (AppointmentEntity) -> Unit = {},
    onCompleteAppointment: (AppointmentEntity) -> Unit = {},
    onCancelAppointment: (AppointmentEntity, String) -> Unit = { _, _ ->},
    onMenuAction: (AppointmentEntity, MenuAction) -> Unit = { _, _ -> },
    missedAppointments: List<AppointmentEntity>,
    isChildrenAccount: Boolean,
    isLoading: Boolean = false
) {
    ViewAppointments(
        appointments = missedAppointments,
        status = AppointmentStatus.MISSED,
        isChildrenAccount = isChildrenAccount,
        isLoading = isLoading,
        onRebookAppointment = onRebookAppointment,
        onCompleteAppointment = onCompleteAppointment,
        onCancelAppointment = onCancelAppointment,
        onMenuAction = onMenuAction,

    )
}

@Composable
private fun EmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(getDp(16f)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            modifier = Modifier.size(getDp(64f)),
            tint = AppTheme.textSecondary.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(getDp(14f)))
        Text(
            text = title,
            fontSize = getSp(20f),
            color = AppTheme.textSecondary,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = subtitle,
            fontSize = getSp(17f),
            color = AppTheme.textSecondary.copy(alpha = 0.7f)
        )
    }
}

data class EmptyStateConfig(
    val icon: ImageVector,
    val title: String,
    val subtitle: String
)
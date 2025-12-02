package com.ashtonckj.twogetherwithme.feature_appointment.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CancelPresentation
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Upcoming
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.core.utils.getSp
import com.ashtonckj.twogetherwithme.feature_appointment.data.local.AppointmentEntity
import com.ashtonckj.twogetherwithme.feature_appointment.domain.model.AppointmentStatus
import com.ashtonckj.twogetherwithme.feature_appointment.ui.components.dialogs.CancelAppointmentDialog
import com.ashtonckj.twogetherwithme.feature_appointment.ui.components.dialogs.appointmentToQRContent
import com.ashtonckj.twogetherwithme.feature_appointment.ui.components.dialogs.generateQRCode
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun AppointmentCard(
    appointment: AppointmentEntity,
    status: AppointmentStatus,
    isChildrenAccount: Boolean,
    modifier: Modifier = Modifier,
    onQRCodeClick: () -> Unit = {},
    onCancelClick: (String) -> Unit = {},
    onCompleteClick: () -> Unit = {},
    onRebookClick: () -> Unit = {},
    onMenuActionClick: (MenuAction) -> Unit = {}
) {
    var showCancelDialog by remember { mutableStateOf(false) }
    var showMenuDropdown by remember { mutableStateOf(false) }

    val dateTime = Instant.ofEpochMilli(appointment.scheduledAt)
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime()

    val appointmentDate = dateTime.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
    val appointmentTime = dateTime.format(DateTimeFormatter.ofPattern("hh:mm a"))

    // Get status-specific configurations
    val statusConfig = when (status) {
        AppointmentStatus.UPCOMING -> StatusConfig(
            color = AppTheme.upcomingStatusColor,
            text = stringResource(R.string.appointment_status_upcoming),
            icon = Icons.Default.Upcoming,
            borderColor = AppTheme.upcomingStatusColor.copy(alpha = 0.3f)
        )

        AppointmentStatus.COMPLETED -> StatusConfig(
            color = AppTheme.completedStatusColor,
            text = stringResource(R.string.appointment_status_completed),
            icon = Icons.Default.CheckCircle,
            borderColor = AppTheme.completedStatusColor.copy(alpha = 0.3f)
        )

        AppointmentStatus.MISSED -> StatusConfig(
            color = AppTheme.missedStatusColor,
            text = stringResource(R.string.appointment_status_missed),
            icon = Icons.Default.CancelPresentation,
            borderColor = AppTheme.missedStatusColor.copy(alpha = 0.3f)
        )

        AppointmentStatus.CANCELLED -> StatusConfig(
            color = AppTheme.cancelledStatusColor,
            text = stringResource(R.string.appointment_status_cancelled),
            icon = Icons.Default.Cancel,
            borderColor = AppTheme.cancelledStatusColor.copy(alpha = 0.3f)
        )
    }

    val (statusColor, statusText, statusIcon, borderColor) = statusConfig

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = AppTheme.cardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = if (status != AppointmentStatus.UPCOMING) BorderStroke(2.dp, borderColor) else null
    ) {
        Column(
            modifier = Modifier.padding(getDp(20f))
        ) {
            // Status Badge Row (for non-upcoming appointments) or Menu Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = statusColor.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = getDp(12f), vertical = getDp(6f)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        statusIcon?.let { statusIcon ->
                            Icon(
                                imageVector = statusIcon,
                                contentDescription = statusText,
                                tint = statusColor,
                                modifier = Modifier.size(getDp(16f))
                            )
                            Spacer(modifier = Modifier.width(getDp(6f)))
                        }
                        Text(
                            text = statusText,
                            fontSize = getSp(14f),
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }
                }

                // Three Dot Menu (visible for child accounts or specific statuses)
                if (isChildrenAccount) {
                    Box {
                        IconButton(
                            onClick = { showMenuDropdown = true },
                            modifier = Modifier.size(getDp(32f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = stringResource(R.string.appointment_more_options),
                                tint = AppTheme.textSecondary,
                                modifier = Modifier.size(getDp(20f))
                            )
                        }

                        // Dropdown Menu for 3-dot actions
                        DropdownMenu(
                            expanded = showMenuDropdown,
                            onDismissRequest = { showMenuDropdown = false },
                            modifier = Modifier.background(AppTheme.cardBackground)
                        ) {
                            when (status) {
                                AppointmentStatus.UPCOMING -> {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(R.string.appointment_drop_down_button_completed),
                                                color = AppTheme.textPrimary
                                            )
                                        },
                                        onClick = {
                                            onMenuActionClick(MenuAction.MARK_COMPLETED)
                                            showMenuDropdown = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(R.string.appointment_drop_down_button_cancelled),
                                                color = AppTheme.cancelledStatusColor
                                            )
                                        },
                                        onClick = {
                                            showCancelDialog = true
                                            showMenuDropdown = false
                                        }
                                    )
                                }

                                AppointmentStatus.COMPLETED -> {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(R.string.appointment_drop_down_button_missed),
                                                color = AppTheme.missedStatusColor
                                            )
                                        },
                                        onClick = {
                                            onMenuActionClick(MenuAction.MARK_MISSED)
                                            showMenuDropdown = false
                                        }
                                    )
                                }

                                AppointmentStatus.MISSED -> {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(R.string.appointment_drop_down_button_completed),
                                                color = AppTheme.completedStatusColor
                                            )
                                        },
                                        onClick = {
                                            onMenuActionClick(MenuAction.MARK_COMPLETED)
                                            showMenuDropdown = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(R.string.appointment_drop_down_button_rebook),
                                                color = AppTheme.textPrimary
                                            )
                                        },
                                        onClick = {
                                            onMenuActionClick(MenuAction.REBOOK)
                                            showMenuDropdown = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(R.string.appointment_drop_down_button_cancelled),
                                                color = AppTheme.cancelledStatusColor
                                            )
                                        },
                                        onClick = {
                                            onMenuActionClick(MenuAction.MARK_CANCELLED)
                                            showMenuDropdown = false
                                        }
                                    )
                                }

                                AppointmentStatus.CANCELLED -> {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(R.string.appointment_drop_down_button_rebook),
                                                color = AppTheme.textPrimary
                                            )
                                        },
                                        onClick = {
                                            onMenuActionClick(MenuAction.REBOOK)
                                            showMenuDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(getDp(12f)))

            // Date and Time Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = stringResource(R.string.appointment_text_date),
                        tint = AppTheme.dateTimeColor,
                        modifier = Modifier.size(if (status == AppointmentStatus.UPCOMING) getDp(20f) else getDp(18f))
                    )
                    Spacer(modifier = Modifier.width(getDp(8f)))
                    Text(
                        text = appointmentDate,
                        fontSize = if (status == AppointmentStatus.UPCOMING) getSp(18f) else getSp(16f),
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.dateTimeColor
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = stringResource(R.string.appointment_text_time),
                        tint = AppTheme.dateTimeColor,
                        modifier = Modifier.size(if (status == AppointmentStatus.UPCOMING) getDp(18f) else getDp(16f))
                    )
                    Spacer(modifier = Modifier.width(getDp(6f)))
                    Text(
                        text = appointmentTime,
                        fontSize = if (status == AppointmentStatus.UPCOMING) getSp(16f) else getSp(14f),
                        fontWeight = FontWeight.SemiBold,
                        color = AppTheme.dateTimeColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (status == AppointmentStatus.UPCOMING) getDp(16f) else getDp(12f)))

            // Details and QR Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Appointment Details
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // Hospital
                    Row(
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalHospital,
                            contentDescription = stringResource(R.string.appointment_text_hospital),
                            tint = AppTheme.textSecondary,
                            modifier = Modifier
                                .size(
                                    if (status == AppointmentStatus.UPCOMING) getDp(18f) else getDp(16f)
                                )
                                .padding(top = getDp(2f))
                        )
                        Spacer(modifier = Modifier.width(getDp(8f)))
                        Text(
                            text = appointment.hospital,
                            fontSize = if (status == AppointmentStatus.UPCOMING) getSp(16f) else getSp(15f),
                            color = AppTheme.textSecondary,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2
                        )
                    }

                    Spacer(modifier = Modifier.height(if (status == AppointmentStatus.UPCOMING) getDp(8f) else getDp(6f)))

                    // Specialty
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = stringResource(R.string.appointment_text_speciality),
                            tint = AppTheme.primary,
                            modifier = Modifier.size(
                                if (status == AppointmentStatus.UPCOMING) getDp(18f) else getDp(16f)
                            )
                        )
                        Spacer(modifier = Modifier.width(getDp(8f)))
                        Text(
                            text = appointment.medicalSpeciality,
                            fontSize = if (status == AppointmentStatus.UPCOMING) getSp(15f) else getSp(14f),
                            color = AppTheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Doctor Name
                    Row(
                        verticalAlignment = Alignment.CenterVertically)
                    {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = stringResource(R.string.appointment_card_doctor_name),
                            tint = AppTheme.primary,
                            modifier = Modifier.size(
                                if (status == AppointmentStatus.UPCOMING) getDp(18f) else getDp(16f)
                            )
                        )
                        Spacer(modifier = Modifier.width(getDp(8f)))
                        Text(
                            text = appointment.doctorName ?: stringResource(R.string.appointment_text_doctor_not_avail),
                            fontSize = if (status == AppointmentStatus.UPCOMING) getSp(15f) else getSp(14f),
                            color = AppTheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(if (status == AppointmentStatus.UPCOMING) getDp(8f) else getDp(6f)))

                    // Notes if available
                    if (appointment.notes?.isNotEmpty() ?: false) {
                        Spacer(modifier = Modifier.height(getDp(12f)))
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = AppTheme.textSecondary.copy(alpha = 0.1f)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(getDp(12f))
                            ) {
                                Text(
                                    text = stringResource(R.string.appointment_card_notes),
                                    fontSize = getSp(14f),
                                    fontWeight = FontWeight.Bold,
                                    color = AppTheme.textPrimary
                                )
                                Text(
                                    text = appointment.notes,
                                    fontSize = getSp(14f),
                                    color = AppTheme.textSecondary
                                )
                            }
                        }
                    }

                    // Cancellation reason (only for cancelled appointments)
                    if (status == AppointmentStatus.CANCELLED && appointment.cancelledReason?.isNotEmpty() ?: false) {
                        Spacer(modifier = Modifier.height(getDp(8f)))
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = AppTheme.cancelledStatusColor.copy(alpha = 0.3f)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.appointment_card_reason) + appointment.cancelledReason,
                                fontSize = getSp(12f),
                                color = AppTheme.textSecondary,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(getDp(8f))
                            )
                        }
                    }
                }

                // QR Code Section (only for upcoming appointments)
                if (status == AppointmentStatus.UPCOMING) {
                    Spacer(modifier = Modifier.width(getDp(12f)))
                    QRCodeSection(
                        appointment = appointment,
                        onQRCodeClick = onQRCodeClick
                    )
                }
            }

            // Action Buttons (for child accounts)
            if (isChildrenAccount) {
                Spacer(modifier = Modifier.height(getDp(16f)))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(getDp(8f))
                ) {
                    when (status) {
                        AppointmentStatus.MISSED -> {
                            Button(
                                onClick = onRebookClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AppTheme.completedStatusColor
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = stringResource(R.string.appointment_drop_down_button_rebook),
                                    modifier = Modifier.size(getDp(14f))
                                )
                                Spacer(modifier = Modifier.width(getDp(4f)))
                                Text(
                                    text = stringResource(R.string.appointment_drop_down_button_rebook),
                                    fontSize = getSp(12f),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    // Cancel Dialog
    if (showCancelDialog) {
        CancelAppointmentDialog(
            appointment = appointment,
            onDismiss = { showCancelDialog = false },
            onConfirm = { reason ->
                onCancelClick(reason)
                showCancelDialog = false
            }
        )
    }
}

// Helper data class for status configuration
data class StatusConfig(
    val color: Color,
    val text: String,
    val icon: ImageVector?,
    val borderColor: Color
)

// Enum for menu actions
enum class MenuAction {
    MARK_COMPLETED,
    MARK_CANCELLED,
    MARK_MISSED,
    REBOOK
}

@Composable
private fun QRCodeSection(
    appointment: AppointmentEntity,
    onQRCodeClick: () -> Unit
) {
    val qrContent = appointmentToQRContent(appointment)
    val qrBitmap = remember(qrContent) { generateQRCode(qrContent, 300) }

    Card(
        modifier = Modifier
            .clickable { onQRCodeClick() }
            .clip(RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(getDp(8f)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(
                        color = AppTheme.screenBackground,
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = stringResource(R.string.qr_code_dialog_image_QR_Code),
                    modifier = Modifier.size(getDp(85f)) // fit nicely inside card
                )
            }

            Spacer(modifier = Modifier.height(getDp(4f)))

            Text(
                text = stringResource(R.string.appointment_card_view_qr),
                fontSize = getSp(11f),
                color = AppTheme.textSecondary.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AppointmentConfirmationDialog(
    showDialog: Boolean,
    title: String,
    message: String,
    confirmText: String,
    confirmColor: Color,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = title,
                    color = AppTheme.textPrimary,
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Text(
                    text = message,
                    color = AppTheme.textSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirm,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = confirmColor
                    )
                ) {
                    Text(confirmText)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = AppTheme.textSecondary
                    )
                ) {
                    Text(stringResource(R.string.cancel_button))
                }
            },
            containerColor = AppTheme.cardBackground,
            shape = RoundedCornerShape(12.dp)
        )
    }
}

// Specific dialog composables for each action
@Composable
fun MarkAsCompletedDialog(
    showDialog: Boolean,
    appointmentTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AppointmentConfirmationDialog(
        showDialog = showDialog,
        title = stringResource(R.string.appointment_drop_down_button_completed),
        message = stringResource(R.string.appointment_status_dialog_confirm_subtitle) + appointmentTitle + stringResource(R.string.appointment_status_dialog_complete),
        confirmText = stringResource(R.string.appointment_status_dialog_confirm_complete_text),
        confirmColor = AppTheme.completedStatusColor,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

@Composable
fun MarkAsMissedDialog(
    showDialog: Boolean,
    appointmentTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AppointmentConfirmationDialog(
        showDialog = showDialog,
        title = stringResource(R.string.appointment_drop_down_button_missed),
        message = stringResource(R.string.appointment_status_dialog_confirm_subtitle) + appointmentTitle + stringResource(R.string.appointment_status_dialog_miss),
        confirmText = stringResource(R.string.appointment_status_dialog_confirm_miss_text),
        confirmColor = AppTheme.missedStatusColor,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

@Composable
fun MarkAsCancelledDialog(
    showDialog: Boolean,
    appointmentTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AppointmentConfirmationDialog(
        showDialog = showDialog,
        title = stringResource(R.string.appointment_drop_down_button_cancelled),
        message = stringResource(R.string.appointment_status_dialog_confirm_subtitle) + appointmentTitle + stringResource(R.string.appointment_status_dialog_cancel),
        confirmText = stringResource(R.string.appointment_status_dialog_confirm_cancel_text),
        confirmColor = AppTheme.cancelledStatusColor,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

@Composable
fun RebookAppointmentDialog(
    showDialog: Boolean,
    appointmentTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AppointmentConfirmationDialog(
        showDialog = showDialog,
        title = stringResource(R.string.appointment_drop_down_button_rebook),
        message = stringResource(R.string.appointment_status_dialog_rebook_subtitle) + appointmentTitle + "?",
        confirmText = stringResource(R.string.appointment_rebook_button),
        confirmColor = AppTheme.textPrimary,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

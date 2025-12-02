package com.ashtonckj.twogetherwithme.feature_appointment.ui.components.dialogs

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.core.utils.getSp
import com.ashtonckj.twogetherwithme.feature_appointment.data.local.AppointmentEntity
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun ConfirmAppointmentDialog(
    appointmentEntity: AppointmentEntity,
    onConfirm: (AppointmentEntity) -> Unit,
    onDismiss: () -> Unit,
    isRebooking: Boolean = false
) {
    val dateTime = Instant.ofEpochMilli(appointmentEntity.scheduledAt)
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime()

    val addAppointmentDate = dateTime.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
    val addAppointmentTime = dateTime.format(DateTimeFormatter.ofPattern("hh:mm a"))

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(getDp(16f)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = AppTheme.dialogCardBackground
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier.padding(getDp(24f))
            ) {
                Text(
                    text = if (isRebooking) stringResource(R.string.confirm_dialog_rebook_title) else stringResource(R.string.confirm_dialog_add_title),
                    fontSize = getSp(20f),
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.textPrimary
                )

                Spacer(modifier = Modifier.height(getDp(16f)))

                Text(
                    text = stringResource(R.string.confirm_dialog_subtitle),
                    fontSize = getSp(16f),
                    color = AppTheme.textSecondary
                )

                Spacer(modifier = Modifier.height(getDp(16f)))

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = AppTheme.primary.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(getDp(16f))
                    ) {
                        AppointmentDetailRow(
                            icon = Icons.Default.DateRange,
                            label = stringResource(R.string.appointment_text_date),
                            value = addAppointmentDate
                        )
                        AppointmentDetailRow(
                            icon = Icons.Default.AccessTime,
                            label = stringResource(R.string.appointment_text_time),
                            value = addAppointmentTime
                        )
                        AppointmentDetailRow(
                            icon = Icons.Default.LocalHospital,
                            label = stringResource(R.string.appointment_text_hospital),
                            value = appointmentEntity.hospital
                        )
                        AppointmentDetailRow(
                            icon = Icons.Default.MedicalServices,
                            label = stringResource(R.string.appointment_text_speciality),
                            value = appointmentEntity.medicalSpeciality
                        )
                        if (appointmentEntity.notes?.isNotEmpty() ?: false) {
                            AppointmentDetailRow(
                                icon = Icons.Default.Person,
                                label = stringResource(R.string.appointment_card_doctor_name),
                                value = appointmentEntity.doctorName?: stringResource(R.string.appointment_text_doctor_not_avail),
                                isLast = appointmentEntity.notes?.isEmpty() ?: false
                            )
                            AppointmentDetailRow(
                                icon = Icons.Default.Notes,
                                label = stringResource(R.string.appointment_card_notes),
                                value = appointmentEntity.notes,
                                isLast = true
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(getDp(24f)))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(getDp(12f))
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = AppTheme.textSecondary
                        )
                    ) {
                        Text(stringResource(R.string.appointment_review_button))
                    }

                    Button(
                        onClick = { onConfirm(appointmentEntity) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppTheme.primary
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (isRebooking) stringResource(R.string.appointment_rebook_button) else stringResource(R.string.appointment_confirm_button))
                    }
                }
            }
        }
    }
}

@Composable
private fun AppointmentDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
    isLast: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = AppTheme.textPrimary,
            modifier = Modifier.size(getDp(20f))
        )
        Spacer(modifier = Modifier.width(getDp(12f)))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = getSp(16f),
                color = AppTheme.textSecondary,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = value,
                fontSize = getSp(16f),
                color = AppTheme.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
    if (!isLast) {
        Spacer(modifier = Modifier.height(getDp(12f)))
    }
}
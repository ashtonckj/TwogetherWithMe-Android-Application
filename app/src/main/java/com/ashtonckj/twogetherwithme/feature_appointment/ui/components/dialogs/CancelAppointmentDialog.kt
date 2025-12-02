package com.ashtonckj.twogetherwithme.feature_appointment.ui.components.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.feature_appointment.data.local.AppointmentEntity
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun CancelAppointmentDialog(
    appointment: AppointmentEntity,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var cancelReason by remember { mutableStateOf("") }

    val dateTime = Instant.ofEpochMilli(appointment.scheduledAt)
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime()

    val appointmentDate = dateTime.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
    val appointmentTime = dateTime.format(DateTimeFormatter.ofPattern("hh:mm a"))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.cancel_dialog_title ),
                color = AppTheme.textPrimary,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.cancel_dialog_body),
                    color = AppTheme.textSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(getDp(8f)))

                Text(
                    text = "$appointmentDate at $appointmentTime",
                    color = AppTheme.dateTimeColor,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${appointment.hospital} - ${appointment.medicalSpeciality}",
                    color = AppTheme.textSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )

                Spacer(modifier = Modifier.height(getDp(16f)))

                OutlinedTextField(
                    value = cancelReason,
                    onValueChange = { cancelReason = it },
                    label = { Text(stringResource(R.string.cancel_reason_field)) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppTheme.primary,
                        focusedLabelColor = AppTheme.primary
                    )
                )
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(getDp(12f))
            ) {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = AppTheme.textSecondary
                    )
                ) {
                    Text(stringResource(R.string.cancel_dialog_keep_button))
                }
                TextButton(
                    onClick = { onConfirm(cancelReason) },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = AppTheme.error
                    )
                ) {
                    Text(stringResource(R.string.cancel_dialog_title))
                }
            }
        },
        dismissButton = null,
        containerColor = AppTheme.cardBackground,
        shape = RoundedCornerShape(12.dp)
    )
}

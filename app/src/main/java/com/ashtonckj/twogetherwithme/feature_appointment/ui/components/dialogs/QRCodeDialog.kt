package com.ashtonckj.twogetherwithme.feature_appointment.ui.components.dialogs

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.core.utils.getSp
import com.ashtonckj.twogetherwithme.feature_appointment.data.local.AppointmentEntity
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun appointmentToQRContent(appointment: AppointmentEntity): String {
    val json = JSONObject()
    json.put("id", appointment.id)
    json.put("elderlyPhone", appointment.elderlyPhone)
    json.put("childrenPhone", appointment.childrenPhone)
    json.put("hospital", appointment.hospital)
    json.put("medicalSpeciality", appointment.medicalSpeciality)
    json.put("doctorName", appointment.doctorName ?: "")
    json.put("notes", appointment.notes ?: "")
    json.put("scheduledAt", appointment.scheduledAt)
    json.put("status", appointment.status.name)
    return json.toString()
}

fun generateQRCode(content: String, size: Int = 512): Bitmap {
    val barcodeEncoder = BarcodeEncoder()
    return barcodeEncoder.encodeBitmap(content, BarcodeFormat.QR_CODE, size, size)
}
@Composable
fun QRCodeDialog(
    appointment: AppointmentEntity,
    onDismiss: () -> Unit
) {
    val dateTime = Instant.ofEpochMilli(appointment.scheduledAt)
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime()

    val appointmentDate = dateTime.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
    val appointmentTime = dateTime.format(DateTimeFormatter.ofPattern("hh:mm a"))

    val qrContent = appointmentToQRContent(appointment)
    val qrBitmap = generateQRCode(qrContent, 512)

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
                modifier = Modifier.padding(getDp(24f)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.qr_code_dialog_title),
                        fontSize = getSp(18f),
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.textPrimary
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.background(
                            color = AppTheme.textSecondary.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.qr_code_dialog_icon_close),
                            tint = AppTheme.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(getDp(20f)))

                // Large QR Code placeholder
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .background(
                            Color.White,
                            RoundedCornerShape(16.dp)
                        )
                        .padding(getDp(16f)),
                    contentAlignment = Alignment.Center
                ) {
                    // QR Code pattern simulation
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(200.dp)
                                .background(Color.White, RoundedCornerShape(16.dp))
                                .padding(getDp(8f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = stringResource(R.string.qr_code_dialog_image_QR_Code),
                                modifier = Modifier.size(getDp(220f))
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(getDp(16f)))

                // Appointment details
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.appointment_card_details),
                        fontSize = getSp(24f),
                        fontWeight = FontWeight.SemiBold,
                        color = AppTheme.textPrimary
                    )
                    Spacer(modifier = Modifier.height(getDp(12f)))

                    Text(
                        text = "$appointmentDate at $appointmentTime",
                        fontSize = getSp(18f),
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.dateTimeColor,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(getDp(4f)))
                    Text(
                        text = appointment.hospital,
                        fontSize = getSp(18f),
                        color = AppTheme.textSecondary,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = appointment.medicalSpeciality,
                        fontSize = getSp(16f),
                        color = AppTheme.primary.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(getDp(20f)))

                Text(
                    text = stringResource(R.string.qr_code_dialog_show_subtitle),
                    fontSize = getSp(16f),
                    color = AppTheme.textSecondary.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
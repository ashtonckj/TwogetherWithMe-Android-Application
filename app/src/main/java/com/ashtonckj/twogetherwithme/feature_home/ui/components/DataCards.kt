package com.ashtonckj.twogetherwithme.feature_home.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.core.utils.getSp
import com.ashtonckj.twogetherwithme.feature_appointment.ui.viewmodel.AppointmentViewModel
import com.ashtonckj.twogetherwithme.feature_home.ui.model.CardUiModel
import com.ashtonckj.twogetherwithme.feature_home.ui.uistate.WelcomeData
import com.ashtonckj.twogetherwithme.feature_medication.domain.model.Medication

@Composable
fun WelcomeCard(
    welcomeData: WelcomeData
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = AppTheme.profileBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(getDp(16f))
    ) {
        Row(
            modifier = Modifier.padding(
                top = getDp(12f),
                bottom = getDp(12f),
                start = getDp(16f),
                end = getDp(16f)
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = welcomeData.icon,
                contentDescription = "Welcome icon",
                tint = AppTheme.profileText,
                modifier = Modifier.size(getDp(35f))
            )
            Spacer(modifier = Modifier.width(getDp(12f)))
            Column {
                Text(
                    text = welcomeData.greeting,
                    fontSize = getSp(18f),
                    fontWeight = FontWeight.SemiBold,
                    color = AppTheme.profileText
                )
                if (welcomeData.subtitle.isNotEmpty()) {
                    Text(
                        text = welcomeData.subtitle,
                        fontSize = getSp(14f),
                        color = AppTheme.profileText.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun AppointmentsCard(
    config: CardUiModel.Data,
    modifier: Modifier = Modifier,
    appointmentViewModel: AppointmentViewModel
) {
    val appointmentDisplayData by appointmentViewModel.appointmentDisplayData.collectAsState()

    Card(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = config.shadowColor
            ),
        colors = CardDefaults.cardColors(
            containerColor = config.backgroundColor
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(getDp(16f))
        ) {
            // Title at the top
            Text(
                text = config.title,
                fontSize = getSp(16f),
                fontWeight = FontWeight.Bold,
                color = config.textColor,
                modifier = Modifier.align(Alignment.TopStart)
            )

            // Icon in top right
            Icon(
                imageVector = config.icon,
                contentDescription = null,
                tint = config.iconColor.copy(alpha = 0.7f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(getDp(28f))
            )

            // Content in bottom area
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
            ) {
                when {
                    appointmentDisplayData.isLoading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(getDp(16f)),
                                strokeWidth = 2.dp,
                                color = config.textColor.copy(alpha = 0.6f)
                            )
                            Spacer(modifier = Modifier.width(getDp(8f)))
                            Text(
                                text = stringResource(R.string.load_appointment),
                                fontSize = getSp(14f),
                                color = config.textColor.copy(alpha = 0.8f)
                            )
                        }
                    }

                    appointmentDisplayData.hasAppointments && appointmentDisplayData.nextAppointmentInfo != null -> {
                        Text(
                            text = appointmentDisplayData.nextAppointmentInfo!!.dateText,
                            fontSize = getSp(14f),
                            fontWeight = FontWeight.SemiBold,
                            color = config.textColor.copy(alpha = 0.9f)
                        )

                        Spacer(modifier = Modifier.height(getDp(4f)))

                        // Doctor and Hospital info
                        Text(
                            text = appointmentDisplayData.nextAppointmentInfo!!.doctorText,
                            fontSize = getSp(12f),
                            color = config.textColor.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(getDp(6f)))

                        // Summary info with icon
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = appointmentDisplayData.summaryInfo.icon,
                                contentDescription = null,
                                tint = config.textColor.copy(alpha = 0.5f),
                                modifier = Modifier.size(getDp(14f))
                            )
                            Spacer(modifier = Modifier.width(getDp(4f)))
                            Text(
                                text = appointmentDisplayData.summaryInfo.text,
                                fontSize = getSp(11f),
                                color = config.textColor.copy(alpha = 0.6f)
                            )
                        }
                    }

                    else -> {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.all_caught_up),
                                    fontSize = getSp(14f),
                                    fontWeight = FontWeight.Medium,
                                    color = config.textColor.copy(alpha = 0.8f)
                                )
                                Spacer(modifier = Modifier.width(getDp(6f)))
                                Text(
                                    text = stringResource(R.string.smiling_face),
                                    fontSize = getSp(16f)
                                )
                            }

                            Spacer(modifier = Modifier.height(getDp(2f)))

                            Text(
                                text = stringResource(R.string.no_appointment_scheduled_text),
                                fontSize = getSp(12f),
                                color = config.textColor.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MedicationCard(
    config: CardUiModel.Data,
    medications: List<Medication>, // From ViewModel
    onMedicationCompleted: (String) -> Unit, // Callback to ViewModel
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = config.backgroundColor.copy(alpha = 0.1f)
            ),
        colors = CardDefaults.cardColors(
            containerColor = config.backgroundColor
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(getDp(16f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = config.title,
                    fontSize = getSp(16f),
                    fontWeight = FontWeight.Bold,
                    color = config.textColor
                )

                Icon(
                    imageVector = config.icon,
                    contentDescription = null,
                    tint = config.textColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(getDp(20f))
                )
            }

            Spacer(modifier = Modifier.height(getDp(10f)))

            /*
            // Show medications or empty state
            if (medications.isEmpty()) {
                Text(
                    text = "No medications for today",
                    fontSize = 14.sp,
                    color = config.textColor.copy(alpha = 0.6f),
                    modifier = Modifier.padding(vertical = getDp(8f))
                )
            } else {
                // Show first medication (you can modify this to show all)
                val firstMedication = medications.first()

                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(getDp(8f)),
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "${firstMedication.time} - ${firstMedication.name}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = config.textColor,
                            textDecoration = if (firstMedication.isCompleted)
                                TextDecoration.LineThrough else TextDecoration.None
                        )

                        Text(
                            text = firstMedication.dosage,
                            fontSize = 12.sp,
                            color = config.textColor.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = getDp(2f))
                        )
                    }

                    // Simple completion button
                    if (!firstMedication.isCompleted) {
                        Button(
                            onClick = { onMedicationCompleted(firstMedication.name) },
                            modifier = Modifier.size(getDp(32f)),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = config.textColor.copy(alpha = 0.1f)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Mark completed",
                                tint = config.textColor,
                                modifier = Modifier.size(getDp(16f))
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Completed",
                            tint = Color.Green,
                            modifier = Modifier.size(getDp(24f))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(getDp(12f)))

                // Bottom info
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = "${firstMedication.pillsRemaining} pills remaining",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = config.textColor.copy(alpha = 0.8f),
                        lineHeight = 16.sp
                    )

                    Text(
                        text = "Next: ${firstMedication.nextTime}",
                        fontSize = 12.sp,
                        color = config.textColor.copy(alpha = 0.6f),
                        lineHeight = 16.sp
                    )
                }
            }*/
        }
    }
}
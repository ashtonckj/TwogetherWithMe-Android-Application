package com.ashtonckj.twogetherwithme.feature_home.ui.components

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.core.utils.getSp
import com.ashtonckj.twogetherwithme.feature_home.ui.model.CardUiModel

@Composable
fun BaseActionCard(
    config: CardUiModel.Action,
    subtitle: String = "",
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    iconSize: Dp,
    shadowElevation: Dp
) {
    Card(
        modifier = modifier
            .shadow(
                elevation = shadowElevation,
                shape = RoundedCornerShape(20.dp),
                ambientColor = config.shadowColor
            )
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = config.backgroundColor
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(getDp(16f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = config.icon,
                    contentDescription = null,
                    tint = config.iconColor,
                    modifier = Modifier.size(iconSize)
                )
                Spacer(modifier = Modifier.height(getDp(8f)))
                Text(
                    text = config.title,
                    fontSize = getSp(16f),
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    fontSize = getSp(12f),
                    color = AppTheme.textPrimary.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun BookAppointmentCard(
    config: CardUiModel.Action,
    onBookAppointmentClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp,
    shadowElevation: Dp
) {
    BaseActionCard(
        config = config,
        onClick = onBookAppointmentClick,
        modifier = modifier,
        iconSize = iconSize,
        shadowElevation = shadowElevation
    )
}

@Composable
fun AddMedicationCard(
    config: CardUiModel.Action,
    onAddMedicationClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp,
    shadowElevation: Dp
) {
    BaseActionCard(
        config = config,
        onClick = onAddMedicationClick,
        modifier = modifier,
        iconSize = iconSize,
        shadowElevation = shadowElevation
    )
}

@Composable
fun ProfileCard(
    config: CardUiModel.Action,
    subtitle: String,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp,
    shadowElevation: Dp
) {
    BaseActionCard(
        config = config,
        subtitle = subtitle,
        onClick = onProfileClick,
        modifier = modifier,
        iconSize = iconSize,
        shadowElevation = shadowElevation
    )
}

// Keep your existing EmergencyCard as it has special vibration behavior
@Composable
fun EmergencyCard(
    config: CardUiModel.Action,
    onEmergencyClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp,
    shadowElevation: Dp
) {
    val context = LocalContext.current

    BaseActionCard(
        config = config,
        onClick = {
            // Trigger vibration when emergency card is clicked
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            vibrator.vibrate(VibrationEffect.createOneShot(1000, VibrationEffect.DEFAULT_AMPLITUDE))
            onEmergencyClick()
        },
        modifier = modifier,
        iconSize = iconSize,
        shadowElevation = shadowElevation
    )
}
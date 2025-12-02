package com.ashtonckj.twogetherwithme.feature_home.ui.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme

object CardsProvider {

    @Composable
    private fun buildElderlyCards(): List<CardUiModel> {
        return listOf(
            CardUiModel.Data(
                title = stringResource(R.string.elderly_card_appointments_title),
                icon = Icons.Filled.DateRange,
                gridSpan = 2,
                backgroundColor = AppTheme.appointmentBackground,
                textColor = AppTheme.appointmentText,
                shadowColor = AppTheme.primary.copy(alpha = 0.1f)
            ),
            CardUiModel.Action(
                title = stringResource(R.string.elderly_card_emergency_title),
                icon = Icons.Filled.Warning,
                gridSpan = 1,
                backgroundColor = AppTheme.emergencyBackground,
                textColor = AppTheme.emergencyText,
                shadowColor = Color.Companion.Red.copy(alpha = 0.2f)
            ),
            CardUiModel.Data(
                title = stringResource(R.string.elderly_card_medication_title),
                icon = Icons.Filled.MoreVert,
                gridSpan = 1,
                showMoreButton = true,
                backgroundColor = AppTheme.medicationBackground,
                textColor = AppTheme.medicationText
            ),
            CardUiModel.Action(
                title = stringResource(R.string.elderly_card_profile_title),
                icon = Icons.Filled.Person,
                gridSpan = 1,
                backgroundColor = AppTheme.profileBackground,
                textColor = AppTheme.profileText
            )
        )
    }

    val elderlyCards: List<CardUiModel> @Composable get() = buildElderlyCards()

    @Composable
    private fun buildChildrenCards(): List<CardUiModel> {
        return listOf(
            CardUiModel.Data(
                title = stringResource(R.string.children_card_appointments_title),
                icon = Icons.Filled.DateRange,
                backgroundColor = AppTheme.appointmentBackground,
                textColor = AppTheme.appointmentText,
                iconColor = AppTheme.appointmentText,
                gridSpan = 2
            ),
            CardUiModel.Action(
                title = stringResource(R.string.children_card_book_appointments_title),
                icon = Icons.Default.AddCircle,
                backgroundColor = AppTheme.appointmentBackground,
                textColor = AppTheme.appointmentText,
                gridSpan = 1
            ),
            CardUiModel.Data(
                title = stringResource(R.string.children_card_medication_title),
                icon = Icons.Default.ThumbUp,
                backgroundColor = AppTheme.medicationBackground,
                textColor = AppTheme.medicationText,
                gridSpan = 1
            ),
            CardUiModel.Action(
                title = stringResource(R.string.children_card_profile_title),
                icon = Icons.Filled.Person,
                gridSpan = 1,
                backgroundColor = AppTheme.profileBackground,
                textColor = AppTheme.profileText
            ),
            CardUiModel.Action(
                title = stringResource(R.string.children_card_add_medication_title),
                icon = Icons.Default.MedicalServices,
                backgroundColor = AppTheme.medicationBackground,
                textColor = AppTheme.medicationText,
                gridSpan = 1
            )
        )
    }

    val childrenCards: List<CardUiModel> @Composable get() = buildChildrenCards()
}
package com.ashtonckj.twogetherwithme.feature_home.ui.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

sealed class CardUiModel {
    data class Action(
        val title: String,
        val subtitle: String? = null,
        val icon: ImageVector,
        val onClick: () -> Unit = {},
        val gridSpan: Int = 1,
        val backgroundColor: Color,
        val textColor: Color,
        val iconColor: Color = textColor,
        val shadowColor: Color = backgroundColor.copy(alpha = 0.1f)
    ) : CardUiModel()

    data class Data(
        val title: String,
        val subtitle: String? = null,
        val description: String? = null,
        val additionalInfo: String? = null,
        val icon: ImageVector,
        val onClick: () -> Unit = {},
        val gridSpan: Int = 1,
        val showMoreButton: Boolean = false,
        val backgroundColor: Color,
        val textColor: Color,
        val iconColor: Color = textColor,
        val shadowColor: Color = backgroundColor.copy(alpha = 0.1f)
    ) : CardUiModel()
}
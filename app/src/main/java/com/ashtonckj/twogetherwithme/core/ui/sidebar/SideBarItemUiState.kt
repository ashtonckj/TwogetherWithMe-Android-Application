package com.ashtonckj.twogetherwithme.core.ui.sidebar

import androidx.compose.ui.graphics.vector.ImageVector

data class SideBarItemUiState(
    val id: String,
    val title: String,
    val contentDescription: String,
    val icon: ImageVector
)
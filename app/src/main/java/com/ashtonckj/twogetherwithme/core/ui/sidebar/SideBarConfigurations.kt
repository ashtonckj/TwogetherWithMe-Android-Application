package com.ashtonckj.twogetherwithme.core.ui.sidebar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.ashtonckj.twogetherwithme.R

data class SideBarConfig(
    val icon: ImageVector? = null,
    val headerTitle: String,
    val headerSubtitle: String
)

object SideBarConfigurations {

    @Composable
    fun getElderlySideBarConfig(): SideBarConfig {
        return SideBarConfig(
            icon = Icons.Filled.Person,
            headerTitle = stringResource(R.string.elderly_sidebar_title),
            headerSubtitle = stringResource(R.string.elderly_sidebar_subtitle)
        )
    }

    @Composable
    fun getChildrenSideBarConfig(): SideBarConfig {
        return SideBarConfig(
            icon = Icons.Filled.Person,
            headerTitle = stringResource(R.string.children_sidebar_title),
            headerSubtitle = stringResource(R.string.children_sidebar_subtitle)
        )
    }
}
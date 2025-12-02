package com.ashtonckj.twogetherwithme.feature_home.ui.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ashtonckj.twogetherwithme.R

object WelcomeProvider {

    @Composable
    fun getElderlyWelcomeConfig(): WelcomeUiModel {
        return WelcomeUiModel(
            subtitle = stringResource(R.string.elderly_welcome_subtitle),
            icon = Icons.Filled.Person
        )
    }

    @Composable
    fun getChildrenWelcomeConfig(): WelcomeUiModel {
        return WelcomeUiModel(
            subtitle = stringResource(R.string.children_welcome_subtitle),
            icon = Icons.Filled.Person
        )
    }
}
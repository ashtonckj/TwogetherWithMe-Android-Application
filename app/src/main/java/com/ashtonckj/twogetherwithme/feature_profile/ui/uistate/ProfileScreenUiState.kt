package com.ashtonckj.twogetherwithme.feature_profile.ui.uistate

import com.ashtonckj.twogetherwithme.feature_profile.domain.model.UserProfile

data class ProfileScreenUiState(
    val currentProfile: UserProfile ?= null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isLoggedIn: Boolean = false,
    val linkedAccountStatus: Pair<Boolean, String?> = Pair(false, null) // (isMutual, linkedPhone)
)
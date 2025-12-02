package com.ashtonckj.twogetherwithme.core.ui.theme

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ThemeManager {
    private val _currentUserType = MutableStateFlow(UserType.ELDERLY)
    val currentUserType: StateFlow<UserType> = _currentUserType.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun setUserType(userType: UserType) {
        _currentUserType.value = userType
    }

    fun setDarkMode(isDark: Boolean) {
        _isDarkMode.value = isDark
    }

    fun getCurrentTheme(): AppThemes {
        return getAppTheme(_currentUserType.value, _isDarkMode.value)
    }
}
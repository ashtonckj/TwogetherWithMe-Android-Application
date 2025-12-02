package com.ashtonckj.twogetherwithme.core.utils

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREF_NAME,
        Context.MODE_PRIVATE
    )

    companion object {
        private const val PREF_NAME = "user_session"
        private const val KEY_CURRENT_PHONE = "current_phone"
        private const val KEY_CURRENT_USER_TYPE = "current_user_type"
        private const val KEY_LINKED_PHONE = "linked_phone"
        private const val KEY_LINKED_USER_TYPE = "linked_user_type"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_DARK_MODE = "dark_mode"
    }

    // Save user session on login (minimal data only)
    fun saveUserSession(phone: String, userType: String) {
        prefs.edit().apply {
            putString(KEY_CURRENT_PHONE, phone)
            putString(KEY_CURRENT_USER_TYPE, userType)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    // Update current phone number (e.g., after phone number change)
    fun updateCurrentPhone(phone: String) {
        prefs.edit().apply {
            putString(KEY_CURRENT_PHONE, phone)
            apply()
        }
    }

    // Update linked account (both phone and user type atomically)
    fun updateLinkedAccount(linkedPhone: String, linkedUserType: String) {
        prefs.edit().apply {
            putString(KEY_LINKED_PHONE, linkedPhone)
            putString(KEY_LINKED_USER_TYPE, linkedUserType)
            apply()
        }
    }

    // Clear linked account
    fun clearLinkedAccount() {
        prefs.edit().apply {
            remove(KEY_LINKED_PHONE)
            remove(KEY_LINKED_USER_TYPE)
            apply()
        }
    }

    // Get current phone number
    fun getCurrentPhoneNumber(): String? {
        return prefs.getString(KEY_CURRENT_PHONE, null)
    }

    // Get linked phone number
    fun getLinkedPhoneNumber(): String? {
        val linkedPhone = prefs.getString(KEY_LINKED_PHONE, null)
        return if (linkedPhone.isNullOrEmpty()) null else linkedPhone
    }

    // Get current user type
    fun getCurrentUserType(): String? {
        return prefs.getString(KEY_CURRENT_USER_TYPE, null)
    }

    // Get linked user type
    fun getLinkedUserType(): String? {
        val linkedUserType = prefs.getString(KEY_LINKED_USER_TYPE, null)
        return if (linkedUserType.isNullOrEmpty()) null else linkedUserType
    }

    // Check if user is logged in
    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    // Clear entire session (logout)
    fun clearSession() {
        prefs.edit { clear() }
    }

    // Check if current user is elderly
    fun isElderly(): Boolean {
        return getCurrentUserType()?.equals("ELDERLY", ignoreCase = true) == true
    }

    // Check if current user is children
    fun isChildren(): Boolean {
        return getCurrentUserType()?.equals("CHILDREN", ignoreCase = true) == true
    }

    // Check if user has linked account
    fun hasLinkedAccount(): Boolean {
        return !getLinkedPhoneNumber().isNullOrEmpty()
    }

    // ---- DARK MODE PREFERENCES ----

    fun setDarkModeEnabled(enabled: Boolean) {
        prefs.edit().apply {
            putBoolean(KEY_DARK_MODE, enabled)
            apply()
        }
    }

    fun isDarkModeEnabled(): Boolean {
        return prefs.getBoolean(KEY_DARK_MODE, false) // false = default light mode
    }
}
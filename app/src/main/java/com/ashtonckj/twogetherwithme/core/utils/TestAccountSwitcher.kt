package com.ashtonckj.twogetherwithme.core.utils

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TestAccountSwitcher @Inject constructor(
    private val sessionManager: SessionManager
) {
    companion object {
        private const val ELDERLY_PHONE = "+60123456789"
        private const val CHILDREN_PHONE = "+60987654321"
        private const val ELDERLY_TYPE = "ELDERLY"
        private const val CHILDREN_TYPE = "CHILDREN"
    }

    /**
     * Toggles between test accounts for development purposes
     * Call this from your test button
     */
    fun toggleTestAccount() {
        when {
            // If not logged in, log in as ELDERLY
            !sessionManager.isLoggedIn() -> {
                loginAsElderly()
            }
            // If currently ELDERLY, switch to CHILDREN
            sessionManager.isElderly() -> {
                loginAsChildren()
            }
            // If currently CHILDREN, switch to ELDERLY
            sessionManager.isChildren() -> {
                loginAsElderly()
            }
            // Fallback: start with ELDERLY
            else -> {
                loginAsElderly()
            }
        }
    }

    fun loginAsElderly(withLinkedAccount: Boolean = true) {  // Changed to true
        sessionManager.saveUserSession(ELDERLY_PHONE, ELDERLY_TYPE)

        if (withLinkedAccount) {
            sessionManager.updateLinkedAccount(CHILDREN_PHONE, CHILDREN_TYPE)
        } else {
            sessionManager.clearLinkedAccount()
        }
    }

    fun loginAsChildren(withLinkedAccount: Boolean = true) {  // Changed to true
        sessionManager.saveUserSession(CHILDREN_PHONE, CHILDREN_TYPE)

        if (withLinkedAccount) {
            sessionManager.updateLinkedAccount(ELDERLY_PHONE, ELDERLY_TYPE)
        } else {
            sessionManager.clearLinkedAccount()
        }
    }

    /**
     * Get current test account status for display
     */
    fun getCurrentTestAccountInfo(): String {
        return when {
            !sessionManager.isLoggedIn() -> "Not logged in"
            sessionManager.isElderly() -> {
                val linked = if (sessionManager.hasLinkedAccount()) {
                    " (Linked: ${sessionManager.getLinkedPhoneNumber()})"
                } else ""
                "ELDERLY: ${sessionManager.getCurrentPhoneNumber()}$linked"
            }
            sessionManager.isChildren() -> {
                val linked = if (sessionManager.hasLinkedAccount()) {
                    " (Linked: ${sessionManager.getLinkedPhoneNumber()})"
                } else ""
                "CHILDREN: ${sessionManager.getCurrentPhoneNumber()}$linked"
            }
            else -> "Unknown account type"
        }
    }

    /**
     * Toggle linked account for current user
     */
    fun toggleLinkedAccount() {
        if (sessionManager.hasLinkedAccount()) {
            sessionManager.clearLinkedAccount()
        } else {
            when {
                sessionManager.isElderly() -> {
                    sessionManager.updateLinkedAccount(CHILDREN_PHONE, CHILDREN_TYPE)
                }
                sessionManager.isChildren() -> {
                    sessionManager.updateLinkedAccount(ELDERLY_PHONE, ELDERLY_TYPE)
                }
            }
        }
    }

    /**
     * Clear all test data
     */
    fun clearTestAccount() {
        sessionManager.clearSession()
    }
}
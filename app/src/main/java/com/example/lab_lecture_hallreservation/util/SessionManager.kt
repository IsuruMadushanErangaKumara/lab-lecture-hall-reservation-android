package com.example.lab_lecture_hallreservation.util

import android.content.Context
import android.content.SharedPreferences

/**
 * Stores login session and "Remember Me" preferences securely in app-private SharedPreferences.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveLoginSession(
        userId: String,
        fullName: String,
        email: String,
        rememberMe: Boolean
    ) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putBoolean(KEY_REMEMBER_ME, rememberMe)
            putString(KEY_LOGGED_IN_USER_ID, userId)
            putString(KEY_LOGGED_IN_NAME, fullName)
            putString(KEY_LOGGED_IN_EMAIL, email)
            if (rememberMe) {
                putString(KEY_SAVED_USER_ID, userId)
            } else {
                remove(KEY_SAVED_USER_ID)
            }
            apply()
        }
    }

    fun shouldAutoLogin(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false) &&
            prefs.getBoolean(KEY_REMEMBER_ME, false) &&
            !getLoggedInUserId().isNullOrBlank()
    }

    fun isRememberMeEnabled(): Boolean = prefs.getBoolean(KEY_REMEMBER_ME, false)

    fun getSavedUserId(): String = prefs.getString(KEY_SAVED_USER_ID, "") ?: ""

    fun getLoggedInUserId(): String? = prefs.getString(KEY_LOGGED_IN_USER_ID, null)

    fun getLoggedInFullName(): String = prefs.getString(KEY_LOGGED_IN_NAME, "Campus User") ?: "Campus User"

    fun getLoggedInEmail(): String = prefs.getString(KEY_LOGGED_IN_EMAIL, "") ?: ""

    fun logout() {
        val keepSavedUserId = prefs.getBoolean(KEY_REMEMBER_ME, false)
        val savedId = prefs.getString(KEY_SAVED_USER_ID, null)
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, false)
            remove(KEY_LOGGED_IN_USER_ID)
            remove(KEY_LOGGED_IN_NAME)
            remove(KEY_LOGGED_IN_EMAIL)
            if (!keepSavedUserId) {
                remove(KEY_SAVED_USER_ID)
                putBoolean(KEY_REMEMBER_ME, false)
            } else if (savedId != null) {
                putString(KEY_SAVED_USER_ID, savedId)
            }
            apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "lab_hall_reservation_session"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_REMEMBER_ME = "remember_me"
        private const val KEY_SAVED_USER_ID = "saved_user_id"
        private const val KEY_LOGGED_IN_USER_ID = "logged_in_user_id"
        private const val KEY_LOGGED_IN_NAME = "logged_in_name"
        private const val KEY_LOGGED_IN_EMAIL = "logged_in_email"
    }
}

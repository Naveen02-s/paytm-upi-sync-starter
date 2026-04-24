package com.example.paytmupisync.data.local

import android.content.Context

class SessionManager(context: Context) {
    private val preferences = context.getSharedPreferences("upi-sync-session", Context.MODE_PRIVATE)

    fun saveSession(token: String, userName: String, email: String) {
        preferences.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USER_NAME, userName)
            .putString(KEY_EMAIL, email)
            .apply()
    }

    fun clear() {
        preferences.edit().clear().apply()
    }

    fun getToken(): String? = preferences.getString(KEY_TOKEN, null)

    fun getUserName(): String? = preferences.getString(KEY_USER_NAME, null)

    fun getEmail(): String? = preferences.getString(KEY_EMAIL, null)

    fun setNotificationCollectionEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_NOTIFICATION_COLLECTION_ENABLED, enabled).apply()
    }

    fun isNotificationCollectionEnabled(): Boolean =
        preferences.getBoolean(KEY_NOTIFICATION_COLLECTION_ENABLED, false)

    companion object {
        private const val KEY_TOKEN = "token"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_EMAIL = "email"
        private const val KEY_NOTIFICATION_COLLECTION_ENABLED = "notification_collection_enabled"
    }
}

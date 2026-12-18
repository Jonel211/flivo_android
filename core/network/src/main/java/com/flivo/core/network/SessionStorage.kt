package com.flivo.core.network

import android.content.Context
import android.content.SharedPreferences

class SessionStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("flivo_session", Context.MODE_PRIVATE)

    var authToken: String?
        get() = prefs.getString(KEY_AUTH_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_AUTH_TOKEN, value).apply()

    var userId: String?
        get() = prefs.getString(KEY_USER_ID, null)
        set(value) = prefs.edit().putString(KEY_USER_ID, value).apply()

    var userRole: String?
        get() = prefs.getString(KEY_USER_ROL, null)
        set(value) = prefs.edit().putString(KEY_USER_ROL, value).apply()

    var firstName: String?
        get() = prefs.getString(KEY_FIRST_NAME, null)
        set(value) = prefs.edit().putString(KEY_FIRST_NAME, value).apply()

    var lastName: String?
        get() = prefs.getString(KEY_LAST_NAME, null)
        set(value) = prefs.edit().putString(KEY_LAST_NAME, value).apply()

    var phone: String?
        get() = prefs.getString(KEY_PHONE, null)
        set(value) = prefs.edit().putString(KEY_PHONE, value).apply()

    fun saveCredentials(phone: String, password: String) {
        prefs.edit()
            .putString(KEY_SAVED_PHONE, phone)
            .putString(KEY_SAVED_PASSWORD, password)
            .apply()
    }

    fun loadCredentials(): Pair<String, String>? {
        val phone = prefs.getString(KEY_SAVED_PHONE, null) ?: return null
        val password = prefs.getString(KEY_SAVED_PASSWORD, null) ?: return null
        return phone to password
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_AUTH_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_ROL)
            .remove(KEY_FIRST_NAME)
            .remove(KEY_LAST_NAME)
            .remove(KEY_PHONE)
            .remove(KEY_SAVED_PHONE)
            .remove(KEY_SAVED_PASSWORD)
            .apply()
    }

    private companion object {
        const val KEY_AUTH_TOKEN = "auth_token"
        const val KEY_USER_ID = "user_id"
        const val KEY_USER_ROL = "user_rol"
        const val KEY_FIRST_NAME = "user_firstname"
        const val KEY_LAST_NAME = "user_lastname"
        const val KEY_PHONE = "user_phone"
        const val KEY_SAVED_PHONE = "saved_phone"
        const val KEY_SAVED_PASSWORD = "saved_password"
    }
}

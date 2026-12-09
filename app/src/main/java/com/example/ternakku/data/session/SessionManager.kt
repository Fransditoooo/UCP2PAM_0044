package com.example.ternakku.data.session

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Menyimpan token JWT dan data user yang sedang login di SharedPreferences.
 * Juga menandai kapan sesi berakhir (token kadaluarsa / ditolak server).
 */
class SessionManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired.asStateFlow()

    val token: String?
        get() = prefs.getString(KEY_TOKEN, null)

    val username: String
        get() = prefs.getString(KEY_USERNAME, "").orEmpty()

    val email: String
        get() = prefs.getString(KEY_EMAIL, "").orEmpty()

    val isLoggedIn: Boolean
        get() = !token.isNullOrBlank()

    fun save(token: String, username: String, email: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USERNAME, username)
            .putString(KEY_EMAIL, email)
            .apply()
        _sessionExpired.value = false
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    /** Dipanggil saat server menolak token (401/403) pada request non-auth. */
    fun markExpired() {
        clear()
        _sessionExpired.value = true
    }

    fun onExpiryHandled() {
        _sessionExpired.value = false
    }

    private companion object {
        const val PREFS_NAME = "ternakku_session"
        const val KEY_TOKEN = "token"
        const val KEY_USERNAME = "username"
        const val KEY_EMAIL = "email"
    }
}

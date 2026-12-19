package com.example.xendertalent.data.session

import android.content.Context
import androidx.core.content.edit
import com.example.xendertalent.domain.repository.SessionManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mock session that survives app restarts. Only the username is persisted, never the password;
 * a real app would store a server-issued token encrypted with the Android Keystore instead.
 */
@Singleton
class PreferencesSessionManager @Inject constructor(
    @ApplicationContext context: Context,
) : SessionManager {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _activeUsername = MutableStateFlow(prefs.getString(KEY_USERNAME, null))
    override val activeUsername: StateFlow<String?> = _activeUsername.asStateFlow()

    override fun startSession(username: String) {
        prefs.edit { putString(KEY_USERNAME, username) }
        _activeUsername.value = username
    }

    override fun clearSession() {
        prefs.edit { remove(KEY_USERNAME) }
        _activeUsername.value = null
    }

    private companion object {
        const val PREFS_NAME = "session"
        const val KEY_USERNAME = "username"
    }
}

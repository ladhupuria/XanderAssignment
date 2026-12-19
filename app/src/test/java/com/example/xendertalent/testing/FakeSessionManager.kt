package com.example.xendertalent.testing

import com.example.xendertalent.domain.repository.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** In-memory [SessionManager] for tests. */
class FakeSessionManager : SessionManager {

    private val _activeUsername = MutableStateFlow<String?>(null)
    override val activeUsername: StateFlow<String?> = _activeUsername.asStateFlow()

    override fun startSession(username: String) {
        _activeUsername.value = username
    }

    override fun clearSession() {
        _activeUsername.value = null
    }
}

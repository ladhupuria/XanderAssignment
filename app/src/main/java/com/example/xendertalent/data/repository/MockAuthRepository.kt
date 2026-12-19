package com.example.xendertalent.data.repository

import com.example.xendertalent.domain.repository.AuthRepository
import com.example.xendertalent.domain.repository.SessionManager
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mock authentication. Credentials are compared in memory and never stored;
 * only the username is kept in the session.
 */
@Singleton
class MockAuthRepository @Inject constructor(
    private val sessionManager: SessionManager,
) : AuthRepository {

    override suspend fun login(username: String, password: String): Boolean {
        delay(SIMULATED_LATENCY_MS)
        val isValid = username == MOCK_USERNAME && password == MOCK_PASSWORD
        if (isValid) sessionManager.startSession(username)
        return isValid
    }

    override fun logout() {
        sessionManager.clearSession()
    }

    companion object {
        const val MOCK_USERNAME = "testuser"
        const val MOCK_PASSWORD = "Password123"
        private const val SIMULATED_LATENCY_MS = 600L
    }
}

package com.example.xendertalent.data.repository

import com.example.xendertalent.testing.FakeSessionManager
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MockAuthRepositoryTest {

    private val sessionManager = FakeSessionManager()
    private val repository = MockAuthRepository(sessionManager)

    @Test
    fun `successful login starts a session with the username only`() = runTest {
        assertTrue(repository.login("testuser", "Password123"))
        assertEquals("testuser", sessionManager.activeUsername.value)
    }

    @Test
    fun `failed login does not start a session`() = runTest {
        assertFalse(repository.login("testuser", "nope"))
        assertNull(sessionManager.activeUsername.value)
    }

    @Test
    fun `logout clears the session`() = runTest {
        repository.login("testuser", "Password123")
        repository.logout()
        assertFalse(sessionManager.isLoggedIn)
    }
}

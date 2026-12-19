package com.example.xendertalent.domain.usecase

import com.example.xendertalent.testing.FakeAuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LoginUseCaseTest {

    private lateinit var authRepository: FakeAuthRepository
    private lateinit var loginUseCase: LoginUseCase

    @Before
    fun setUp() {
        authRepository = FakeAuthRepository(validUsername = "testuser", validPassword = "Password123")
        loginUseCase = LoginUseCase(authRepository)
    }

    @Test
    fun `valid credentials succeed`() = runTest {
        assertEquals(LoginResult.Success, loginUseCase("testuser", "Password123"))
    }

    @Test
    fun `username is trimmed before authenticating`() = runTest {
        assertEquals(LoginResult.Success, loginUseCase("  testuser ", "Password123"))
    }

    @Test
    fun `wrong password produces invalid credentials error`() = runTest {
        assertEquals(LoginResult.InvalidCredentials, loginUseCase("testuser", "wrong"))
    }

    @Test
    fun `password is case sensitive`() = runTest {
        assertEquals(LoginResult.InvalidCredentials, loginUseCase("testuser", "password123"))
    }

    @Test
    fun `empty fields produce required errors without calling the repository`() = runTest {
        val result = loginUseCase("   ", "")

        assertEquals(LoginResult.ValidationFailed(FieldError.REQUIRED, FieldError.REQUIRED), result)
        assertEquals(0, authRepository.loginCalls)
    }

    @Test
    fun `missing password only flags the password field`() = runTest {
        assertEquals(LoginResult.ValidationFailed(null, FieldError.REQUIRED), loginUseCase("testuser", ""))
    }
}

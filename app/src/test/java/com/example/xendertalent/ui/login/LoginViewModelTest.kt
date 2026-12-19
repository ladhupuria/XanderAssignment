package com.example.xendertalent.ui.login

import com.example.xendertalent.domain.usecase.FieldError
import com.example.xendertalent.domain.usecase.LoginUseCase
import com.example.xendertalent.testing.FakeAuthRepository
import com.example.xendertalent.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val viewModel = LoginViewModel(
        LoginUseCase(FakeAuthRepository(validUsername = "testuser", validPassword = "Password123")),
    )

    @Test
    fun `valid credentials log in and clear the password from state`() = runTest {
        viewModel.onUsernameChange("testuser")
        viewModel.onPasswordChange("Password123")

        viewModel.onLoginClick()
        assertTrue(viewModel.uiState.value.isLoading)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isLoggedIn)
        assertFalse(state.isLoading)
        assertEquals("", state.password)
    }

    @Test
    fun `invalid credentials show an error and stay on login`() = runTest {
        viewModel.onUsernameChange("testuser")
        viewModel.onPasswordChange("wrong")

        viewModel.onLoginClick()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.showInvalidCredentials)
        assertFalse(state.isLoggedIn)
    }

    @Test
    fun `empty fields show required errors`() = runTest {
        viewModel.onLoginClick()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(FieldError.REQUIRED, state.usernameError)
        assertEquals(FieldError.REQUIRED, state.passwordError)
    }

    @Test
    fun `editing a field clears its error`() = runTest {
        viewModel.onLoginClick()
        advanceUntilIdle()

        viewModel.onUsernameChange("t")

        assertEquals(null, viewModel.uiState.value.usernameError)
        assertEquals(FieldError.REQUIRED, viewModel.uiState.value.passwordError)
    }
}

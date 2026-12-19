package com.example.xendertalent.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.xendertalent.domain.usecase.FieldError
import com.example.xendertalent.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun typingUpdatesStateAndClickTriggersLogin() {
        var state by mutableStateOf(LoginUiState())
        var loginClicks = 0

        composeTestRule.setContent {
            MyApplicationTheme {
                LoginScreen(
                    uiState = state,
                    onUsernameChange = { state = state.copy(username = it) },
                    onPasswordChange = { state = state.copy(password = it) },
                    onLoginClick = { loginClicks++ },
                )
            }
        }

        composeTestRule.onNodeWithTag(LoginTestTags.USERNAME).performTextInput("testuser")
        composeTestRule.onNodeWithTag(LoginTestTags.PASSWORD).performTextInput("Password123")
        composeTestRule.onNodeWithTag(LoginTestTags.SUBMIT).performClick()

        assertEquals("testuser", state.username)
        assertEquals("Password123", state.password)
        assertEquals(1, loginClicks)
    }

    @Test
    fun validationAndCredentialErrorsAreDisplayed() {
        composeTestRule.setContent {
            MyApplicationTheme {
                LoginScreen(
                    uiState = LoginUiState(
                        usernameError = FieldError.REQUIRED,
                        passwordError = FieldError.REQUIRED,
                        showInvalidCredentials = true,
                    ),
                    onUsernameChange = {},
                    onPasswordChange = {},
                    onLoginClick = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Please enter your username").assertExists()
        composeTestRule.onNodeWithText("Please enter your password").assertExists()
        composeTestRule.onNodeWithText("Incorrect username or password. Please try again.").assertExists()
    }

    @Test
    fun loginButtonIsDisabledWhileLoading() {
        var clicked = false
        composeTestRule.setContent {
            MyApplicationTheme {
                LoginScreen(
                    uiState = LoginUiState(isLoading = true),
                    onUsernameChange = {},
                    onPasswordChange = {},
                    onLoginClick = { clicked = true },
                )
            }
        }

        composeTestRule.onNodeWithTag(LoginTestTags.SUBMIT).assertIsNotEnabled()
        assertTrue(!clicked)
    }
}

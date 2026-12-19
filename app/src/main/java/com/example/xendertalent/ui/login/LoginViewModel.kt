package com.example.xendertalent.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.xendertalent.domain.usecase.FieldError
import com.example.xendertalent.domain.usecase.LoginResult
import com.example.xendertalent.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val usernameError: FieldError? = null,
    val passwordError: FieldError? = null,
    val showInvalidCredentials: Boolean = false,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val login: LoginUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, usernameError = null, showInvalidCredentials = false) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, showInvalidCredentials = false) }
    }

    fun onLoginClick() {
        val current = _uiState.value
        if (current.isLoading) return
        _uiState.update { it.copy(isLoading = true, showInvalidCredentials = false) }

        viewModelScope.launch {
            val result = login(current.username, current.password)
            _uiState.update { state ->
                when (result) {
                    LoginResult.Success -> state.copy(isLoading = false, isLoggedIn = true, password = "")
                    LoginResult.InvalidCredentials -> state.copy(isLoading = false, showInvalidCredentials = true)
                    is LoginResult.ValidationFailed -> state.copy(
                        isLoading = false,
                        usernameError = result.usernameError,
                        passwordError = result.passwordError,
                    )
                }
            }
        }
    }

    /** Called once the screen has navigated away, so the event isn't handled twice. */
    fun onLoginHandled() {
        _uiState.value = LoginUiState()
    }
}

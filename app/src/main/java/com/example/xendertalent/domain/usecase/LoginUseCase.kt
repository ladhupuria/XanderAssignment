package com.example.xendertalent.domain.usecase

import com.example.xendertalent.domain.repository.AuthRepository
import javax.inject.Inject

enum class FieldError { REQUIRED }

sealed interface LoginResult {
    data object Success : LoginResult
    data class ValidationFailed(
        val usernameError: FieldError?,
        val passwordError: FieldError?,
    ) : LoginResult
    data object InvalidCredentials : LoginResult
}

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(username: String, password: String): LoginResult {
        val trimmedUsername = username.trim()
        val usernameError = if (trimmedUsername.isEmpty()) FieldError.REQUIRED else null
        val passwordError = if (password.isEmpty()) FieldError.REQUIRED else null
        if (usernameError != null || passwordError != null) {
            return LoginResult.ValidationFailed(usernameError, passwordError)
        }
        return if (authRepository.login(trimmedUsername, password)) {
            LoginResult.Success
        } else {
            LoginResult.InvalidCredentials
        }
    }
}

package com.example.xendertalent.domain.usecase

import com.example.xendertalent.domain.repository.AuthRepository
import com.example.xendertalent.domain.repository.CustomerRepository
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val customerRepository: CustomerRepository,
) {
    operator fun invoke() {
        authRepository.logout()
        customerRepository.clearCache()
    }
}

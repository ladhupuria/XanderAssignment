package com.example.xendertalent.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.xendertalent.domain.model.Customer
import com.example.xendertalent.domain.model.DataError
import com.example.xendertalent.domain.model.DataResult
import com.example.xendertalent.domain.model.ThemeMode
import com.example.xendertalent.domain.repository.CustomerRepository
import com.example.xendertalent.domain.repository.SettingsRepository
import com.example.xendertalent.domain.usecase.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val isLoading: Boolean = true,
    val customer: Customer? = null,
    val error: DataError? = null,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val settingsRepository: SettingsRepository,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode

    init {
        load()
    }

    fun load() {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            // Served from the repository cache when Home has already loaded the customer.
            _uiState.value = when (val result = customerRepository.getCustomer()) {
                is DataResult.Success -> ProfileUiState(isLoading = false, customer = result.data)
                is DataResult.Error -> ProfileUiState(isLoading = false, error = result.error)
            }
        }
    }

    fun onThemeModeSelected(mode: ThemeMode) {
        settingsRepository.setThemeMode(mode)
    }

    fun logout() {
        logoutUseCase()
    }
}

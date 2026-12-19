package com.example.xendertalent.ui.account

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.xendertalent.domain.model.Account
import com.example.xendertalent.domain.repository.AccountRepository
import com.example.xendertalent.ui.navigation.AccountDetailsDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AccountDetailsUiState {
    data object Loading : AccountDetailsUiState
    data class Loaded(val account: Account) : AccountDetailsUiState
    data object NotFound : AccountDetailsUiState
}

@HiltViewModel
class AccountDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    accountRepository: AccountRepository,
) : ViewModel() {

    private val accountId = savedStateHandle.toRoute<AccountDetailsDestination>().accountId

    private val _uiState = MutableStateFlow<AccountDetailsUiState>(AccountDetailsUiState.Loading)
    val uiState: StateFlow<AccountDetailsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = accountRepository.getAccount(accountId)
                ?.let { AccountDetailsUiState.Loaded(it) }
                ?: AccountDetailsUiState.NotFound
        }
    }
}

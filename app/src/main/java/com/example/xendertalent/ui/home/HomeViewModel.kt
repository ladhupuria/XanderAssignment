package com.example.xendertalent.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.xendertalent.domain.model.Account
import com.example.xendertalent.domain.model.Customer
import com.example.xendertalent.domain.model.DataError
import com.example.xendertalent.domain.model.DataResult
import com.example.xendertalent.domain.repository.AccountRepository
import com.example.xendertalent.domain.repository.CustomerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val customer: Customer? = null,
    val accounts: List<Account> = emptyList(),
    val error: DataError? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val accountRepository: AccountRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load(forceRefresh = false)
    }

    fun retry() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        load(forceRefresh = true)
    }

    fun refresh() {
        _uiState.update { it.copy(isRefreshing = true) }
        load(forceRefresh = true)
    }

    private fun load(forceRefresh: Boolean) {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            val accounts = accountRepository.getAccounts()
            val result = customerRepository.getCustomer(forceRefresh)
            _uiState.update { state ->
                when (result) {
                    is DataResult.Success -> state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        customer = result.data,
                        accounts = accounts,
                        error = null,
                    )
                    is DataResult.Error -> state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        accounts = accounts,
                        error = result.error,
                    )
                }
            }
        }
    }
}

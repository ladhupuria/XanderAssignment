package com.example.xendertalent.domain.repository

import com.example.xendertalent.domain.model.Account
import com.example.xendertalent.domain.model.Customer
import com.example.xendertalent.domain.model.DataResult
import com.example.xendertalent.domain.model.ThemeMode
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    /** Returns true when the credentials match the mock user and a session was started. */
    suspend fun login(username: String, password: String): Boolean
    fun logout()
}

interface SessionManager {
    val activeUsername: StateFlow<String?>
    val isLoggedIn: Boolean get() = activeUsername.value != null
    fun startSession(username: String)
    fun clearSession()
}

interface CustomerRepository {
    /** Returns the cached customer unless [forceRefresh] is true or nothing has been cached yet. */
    suspend fun getCustomer(forceRefresh: Boolean = false): DataResult<Customer>
    fun clearCache()
}

interface SettingsRepository {
    val themeMode: StateFlow<ThemeMode>
    fun setThemeMode(mode: ThemeMode)
}

interface AccountRepository {
    suspend fun getAccounts(): List<Account>
    suspend fun getAccount(id: String): Account?
}

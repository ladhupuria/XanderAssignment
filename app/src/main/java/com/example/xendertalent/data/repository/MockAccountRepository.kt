package com.example.xendertalent.data.repository

import com.example.xendertalent.domain.model.Account
import com.example.xendertalent.domain.model.AccountType
import com.example.xendertalent.domain.repository.AccountRepository
import java.math.BigDecimal
import javax.inject.Inject
import javax.inject.Singleton

/** JSONPlaceholder has no banking data, so accounts are served from local mock data. */
@Singleton
class MockAccountRepository @Inject constructor() : AccountRepository {

    private val accounts = listOf(
        Account(id = "acc-current", type = AccountType.CURRENT, lastFourDigits = "4827", balance = BigDecimal("3482.65")),
        Account(id = "acc-savings", type = AccountType.SAVINGS, lastFourDigits = "3065", balance = BigDecimal("18920.40")),
        Account(id = "acc-credit", type = AccountType.CREDIT_CARD, lastFourDigits = "7719", balance = BigDecimal("845.30")),
    )

    override suspend fun getAccounts(): List<Account> = accounts

    override suspend fun getAccount(id: String): Account? = accounts.firstOrNull { it.id == id }
}

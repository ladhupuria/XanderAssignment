package com.example.xendertalent.testing

import com.example.xendertalent.domain.model.Account
import com.example.xendertalent.domain.model.AccountType
import com.example.xendertalent.domain.model.Customer
import com.example.xendertalent.domain.model.DataResult
import com.example.xendertalent.domain.repository.AccountRepository
import com.example.xendertalent.domain.repository.AuthRepository
import com.example.xendertalent.domain.repository.CustomerRepository
import java.math.BigDecimal

val testCustomer = Customer(
    id = 1,
    name = "Leanne Graham",
    username = "Bret",
    email = "Sincere@april.biz",
    phone = "1-770-736-8031",
    website = "hildegard.org",
    companyName = "Romaguera-Crona",
    address = "Apt. 556, Kulas Light, Gwenborough, 92998-3874",
)

val testAccounts = listOf(
    Account("acc-current", AccountType.CURRENT, "4827", BigDecimal("3482.65")),
    Account("acc-savings", AccountType.SAVINGS, "3065", BigDecimal("18920.40")),
)

class FakeAuthRepository(private val validUsername: String, private val validPassword: String) : AuthRepository {
    var loginCalls = 0
        private set

    override suspend fun login(username: String, password: String): Boolean {
        loginCalls++
        return username == validUsername && password == validPassword
    }

    override fun logout() = Unit
}

/** Returns queued results in order; the last result is repeated once the queue is drained. */
class FakeCustomerRepository(vararg results: DataResult<Customer>) : CustomerRepository {
    private val queue = ArrayDeque(results.toList())
    val requests = mutableListOf<Boolean>()

    override suspend fun getCustomer(forceRefresh: Boolean): DataResult<Customer> {
        requests += forceRefresh
        return if (queue.size > 1) queue.removeFirst() else queue.first()
    }

    override fun clearCache() = Unit
}

class FakeAccountRepository(private val accounts: List<Account> = testAccounts) : AccountRepository {
    override suspend fun getAccounts(): List<Account> = accounts
    override suspend fun getAccount(id: String): Account? = accounts.firstOrNull { it.id == id }
}

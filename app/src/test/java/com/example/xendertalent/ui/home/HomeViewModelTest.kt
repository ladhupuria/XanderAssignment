package com.example.xendertalent.ui.home

import app.cash.turbine.test
import com.example.xendertalent.domain.model.DataError
import com.example.xendertalent.domain.model.DataResult
import com.example.xendertalent.testing.FakeAccountRepository
import com.example.xendertalent.testing.FakeCustomerRepository
import com.example.xendertalent.testing.MainDispatcherRule
import com.example.xendertalent.testing.testAccounts
import com.example.xendertalent.testing.testCustomer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `shows loading then customer and accounts on success`() = runTest {
        val viewModel = HomeViewModel(FakeCustomerRepository(DataResult.Success(testCustomer)), FakeAccountRepository())

        viewModel.uiState.test {
            assertTrue(awaitItem().isLoading)

            val loaded = awaitItem()
            assertFalse(loaded.isLoading)
            assertEquals(testCustomer, loaded.customer)
            assertEquals(testAccounts, loaded.accounts)
            assertNull(loaded.error)
        }
    }

    @Test
    fun `shows error when the request fails`() = runTest {
        val viewModel = HomeViewModel(
            FakeCustomerRepository(DataResult.Error(DataError.NO_CONNECTION)),
            FakeAccountRepository(),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.customer)
        assertEquals(DataError.NO_CONNECTION, state.error)
    }

    @Test
    fun `retry after failure loads the customer`() = runTest {
        val repository = FakeCustomerRepository(
            DataResult.Error(DataError.SERVER),
            DataResult.Success(testCustomer),
        )
        val viewModel = HomeViewModel(repository, FakeAccountRepository())
        advanceUntilIdle()

        viewModel.retry()
        assertTrue(viewModel.uiState.value.isLoading)
        advanceUntilIdle()

        assertEquals(testCustomer, viewModel.uiState.value.customer)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `initial load uses cache and pull to refresh forces a new request`() = runTest {
        val repository = FakeCustomerRepository(DataResult.Success(testCustomer))
        val viewModel = HomeViewModel(repository, FakeAccountRepository())
        advanceUntilIdle()

        viewModel.refresh()
        assertTrue(viewModel.uiState.value.isRefreshing)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isRefreshing)
        assertEquals(listOf(false, true), repository.requests)
    }

    @Test
    fun `failed refresh keeps the previously loaded customer`() = runTest {
        val repository = FakeCustomerRepository(
            DataResult.Success(testCustomer),
            DataResult.Error(DataError.NO_CONNECTION),
        )
        val viewModel = HomeViewModel(repository, FakeAccountRepository())
        advanceUntilIdle()

        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(testCustomer, state.customer)
        assertEquals(DataError.NO_CONNECTION, state.error)
    }
}

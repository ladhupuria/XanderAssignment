package com.example.xendertalent.data.repository

import com.example.xendertalent.data.remote.AddressDto
import com.example.xendertalent.data.remote.CompanyDto
import com.example.xendertalent.data.remote.UserDto
import com.example.xendertalent.data.remote.UsersApi
import com.example.xendertalent.domain.model.DataError
import com.example.xendertalent.domain.model.DataResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class CustomerRepositoryImplTest {

    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)
    private val api = mockk<UsersApi>()
    private val repository = CustomerRepositoryImpl(api, testDispatcher)

    private val firstUser = UserDto(
        id = 1,
        name = "Leanne Graham",
        username = "Bret",
        email = "Sincere@april.biz",
        phone = "1-770-736-8031",
        website = "hildegard.org",
        address = AddressDto(street = "Kulas Light", suite = "Apt. 556", city = "Gwenborough", zipcode = "92998-3874"),
        company = CompanyDto(name = "Romaguera-Crona"),
    )
    private val secondUser = UserDto(id = 2, name = "Ervin Howell", username = "Antonette", email = "Shanna@melissa.tv")

    @Test
    fun `returns the first user mapped to a customer`() = testScope.runTest {
        coEvery { api.getUsers() } returns listOf(firstUser, secondUser)

        val result = repository.getCustomer()

        assertTrue(result is DataResult.Success)
        val customer = (result as DataResult.Success).data
        assertEquals("Leanne Graham", customer.name)
        assertEquals("Bret", customer.username)
        assertEquals("Sincere@april.biz", customer.email)
        assertEquals("Romaguera-Crona", customer.companyName)
        assertEquals("Apt. 556, Kulas Light, Gwenborough, 92998-3874", customer.address)
    }

    @Test
    fun `subsequent calls are served from cache`() = testScope.runTest {
        coEvery { api.getUsers() } returns listOf(firstUser)

        repository.getCustomer()
        repository.getCustomer()

        coVerify(exactly = 1) { api.getUsers() }
    }

    @Test
    fun `force refresh bypasses the cache`() = testScope.runTest {
        coEvery { api.getUsers() } returnsMany listOf(listOf(firstUser), listOf(secondUser))

        repository.getCustomer()
        val refreshed = repository.getCustomer(forceRefresh = true)

        assertEquals("Ervin Howell", (refreshed as DataResult.Success).data.name)
        coVerify(exactly = 2) { api.getUsers() }
    }

    @Test
    fun `network failure maps to no connection error`() = testScope.runTest {
        coEvery { api.getUsers() } throws IOException("offline")

        assertEquals(DataResult.Error(DataError.NO_CONNECTION), repository.getCustomer())
    }

    @Test
    fun `http failure maps to server error`() = testScope.runTest {
        coEvery { api.getUsers() } throws HttpException(Response.error<Any>(500, "".toResponseBody()))

        assertEquals(DataResult.Error(DataError.SERVER), repository.getCustomer())
    }

    @Test
    fun `empty response maps to no data error`() = testScope.runTest {
        coEvery { api.getUsers() } returns emptyList()

        assertEquals(DataResult.Error(DataError.NO_DATA), repository.getCustomer())
    }

    @Test
    fun `failed requests are not cached`() = testScope.runTest {
        coEvery { api.getUsers() } throws IOException("offline") andThen listOf(firstUser)

        repository.getCustomer()
        val retry = repository.getCustomer()

        assertTrue(retry is DataResult.Success)
        coVerify(exactly = 2) { api.getUsers() }
    }

    @Test
    fun `clearing the cache triggers a new request`() = testScope.runTest {
        coEvery { api.getUsers() } returns listOf(firstUser)

        repository.getCustomer()
        repository.clearCache()
        repository.getCustomer()

        coVerify(exactly = 2) { api.getUsers() }
    }
}

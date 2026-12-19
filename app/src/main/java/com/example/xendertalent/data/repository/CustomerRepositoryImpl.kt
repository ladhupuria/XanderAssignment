package com.example.xendertalent.data.repository

import com.example.xendertalent.data.remote.UsersApi
import com.example.xendertalent.data.remote.toDomain
import com.example.xendertalent.di.IoDispatcher
import com.example.xendertalent.domain.model.Customer
import com.example.xendertalent.domain.model.DataError
import com.example.xendertalent.domain.model.DataResult
import com.example.xendertalent.domain.repository.CustomerRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomerRepositoryImpl @Inject constructor(
    private val api: UsersApi,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : CustomerRepository {

    private val mutex = Mutex()

    @Volatile
    private var cachedCustomer: Customer? = null

    override suspend fun getCustomer(forceRefresh: Boolean): DataResult<Customer> =
        // The mutex makes concurrent callers (e.g. Home and Profile) share a single request.
        mutex.withLock {
            cachedCustomer?.takeUnless { forceRefresh }?.let { return@withLock DataResult.Success(it) }
            fetchFirstUser().also { result ->
                if (result is DataResult.Success) cachedCustomer = result.data
            }
        }

    override fun clearCache() {
        cachedCustomer = null
    }

    private suspend fun fetchFirstUser(): DataResult<Customer> = withContext(ioDispatcher) {
        try {
            val user = api.getUsers().firstOrNull()
            if (user == null) DataResult.Error(DataError.NO_DATA) else DataResult.Success(user.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            DataResult.Error(DataError.NO_CONNECTION)
        } catch (e: HttpException) {
            DataResult.Error(DataError.SERVER)
        } catch (e: SerializationException) {
            DataResult.Error(DataError.SERVER)
        } catch (e: Exception) {
            DataResult.Error(DataError.UNKNOWN)
        }
    }
}

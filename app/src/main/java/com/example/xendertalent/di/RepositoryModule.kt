package com.example.xendertalent.di

import com.example.xendertalent.data.repository.CustomerRepositoryImpl
import com.example.xendertalent.data.repository.MockAccountRepository
import com.example.xendertalent.data.repository.MockAuthRepository
import com.example.xendertalent.data.session.PreferencesSessionManager
import com.example.xendertalent.data.settings.PreferencesSettingsRepository
import com.example.xendertalent.domain.repository.AccountRepository
import com.example.xendertalent.domain.repository.AuthRepository
import com.example.xendertalent.domain.repository.CustomerRepository
import com.example.xendertalent.domain.repository.SessionManager
import com.example.xendertalent.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindCustomerRepository(impl: CustomerRepositoryImpl): CustomerRepository

    @Binds
    abstract fun bindAccountRepository(impl: MockAccountRepository): AccountRepository

    @Binds
    abstract fun bindAuthRepository(impl: MockAuthRepository): AuthRepository

    @Binds
    abstract fun bindSessionManager(impl: PreferencesSessionManager): SessionManager

    @Binds
    abstract fun bindSettingsRepository(impl: PreferencesSettingsRepository): SettingsRepository
}

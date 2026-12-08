package com.camai.data.di

import com.camai.core.network.auth.TokenStore
import com.camai.data.auth.AuthRemote
import com.camai.data.auth.AuthRepositoryImpl
import com.camai.data.auth.KeystoreSessionStore
import com.camai.data.auth.LesanAuthRemote
import com.camai.data.home.HomeRemote
import com.camai.data.home.HomeRepositoryImpl
import com.camai.data.home.LesanHomeRemote
import com.camai.data.learning.LearningCatalogRemote
import com.camai.data.learning.LearningCatalogRepositoryImpl
import com.camai.data.learning.LesanLearningCatalogRemote
import com.camai.data.repository.ConnectivityRepositoryImpl
import com.camai.domain.repository.AuthRepository
import com.camai.domain.repository.ConnectivityRepository
import com.camai.domain.repository.HomeRepository
import com.camai.domain.repository.LearningCatalogRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindConnectivityRepository(
        implementation: ConnectivityRepositoryImpl,
    ): ConnectivityRepository

    @Binds
    @Singleton
    abstract fun bindTokenStore(
        implementation: KeystoreSessionStore,
    ): TokenStore

    @Binds
    @Singleton
    abstract fun bindAuthRemote(
        implementation: LesanAuthRemote,
    ): AuthRemote

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        implementation: AuthRepositoryImpl,
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindHomeRemote(
        implementation: LesanHomeRemote,
    ): HomeRemote

    @Binds
    @Singleton
    abstract fun bindHomeRepository(
        implementation: HomeRepositoryImpl,
    ): HomeRepository

    @Binds
    @Singleton
    abstract fun bindLearningCatalogRemote(
        implementation: LesanLearningCatalogRemote,
    ): LearningCatalogRemote

    @Binds
    @Singleton
    abstract fun bindLearningCatalogRepository(
        implementation: LearningCatalogRepositoryImpl,
    ): LearningCatalogRepository
}

package com.portfolio.campomobile.data.di

import com.portfolio.campomobile.data.repository.AuthRepositoryImpl
import com.portfolio.campomobile.data.repository.OrdemServicoRepositoryImpl
import com.portfolio.campomobile.domain.repository.AuthRepository
import com.portfolio.campomobile.domain.repository.OrdemServicoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindOrdemServicoRepository(impl: OrdemServicoRepositoryImpl): OrdemServicoRepository
}

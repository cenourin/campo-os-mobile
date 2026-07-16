package com.portfolio.campoos.data.di

import com.portfolio.campoos.data.repository.AuthRepositoryImpl
import com.portfolio.campoos.data.repository.OrdemServicoRepositoryImpl
import com.portfolio.campoos.domain.repository.AuthRepository
import com.portfolio.campoos.domain.repository.OrdemServicoRepository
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

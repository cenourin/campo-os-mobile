package com.portfolio.campomobile.data.di

import com.portfolio.campomobile.data.BuildConfig
import com.portfolio.campomobile.data.remote.AuthRemoteDataSource
import com.portfolio.campomobile.data.remote.OrdemServicoRemoteDataSource
import com.portfolio.campomobile.data.remote.RetrofitAuthDataSource
import com.portfolio.campomobile.data.remote.RetrofitOrdemServicoDataSource
import com.portfolio.campomobile.data.remote.fake.FakeAuthDataSource
import com.portfolio.campomobile.data.remote.fake.FakeOrdemServicoDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Ponto único de seleção entre modo demo e backend real (BuildConfig.DEMO_MODE, definido em
 * data/build.gradle.kts). O restante do app depende apenas das interfaces
 * [OrdemServicoRemoteDataSource] / [AuthRemoteDataSource] — a troca de implementação não afeta
 * repositórios, casos de uso nem UI.
 */
@Module
@InstallIn(SingletonComponent::class)
object DataSourceModule {

    @Provides
    @Singleton
    fun provideOrdemServicoRemoteDataSource(
        fake: FakeOrdemServicoDataSource,
        retrofit: RetrofitOrdemServicoDataSource,
    ): OrdemServicoRemoteDataSource = if (BuildConfig.DEMO_MODE) fake else retrofit

    @Provides
    @Singleton
    fun provideAuthRemoteDataSource(
        fake: FakeAuthDataSource,
        retrofit: RetrofitAuthDataSource,
    ): AuthRemoteDataSource = if (BuildConfig.DEMO_MODE) fake else retrofit
}

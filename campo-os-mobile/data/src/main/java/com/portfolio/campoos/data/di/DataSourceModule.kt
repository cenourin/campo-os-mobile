package com.portfolio.campoos.data.di

import com.portfolio.campoos.data.BuildConfig
import com.portfolio.campoos.data.remote.AuthRemoteDataSource
import com.portfolio.campoos.data.remote.OrdemServicoRemoteDataSource
import com.portfolio.campoos.data.remote.RetrofitAuthDataSource
import com.portfolio.campoos.data.remote.RetrofitOrdemServicoDataSource
import com.portfolio.campoos.data.remote.fake.FakeAuthDataSource
import com.portfolio.campoos.data.remote.fake.FakeOrdemServicoDataSource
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

package com.portfolio.campomobile.data.di

import com.portfolio.campomobile.data.remote.AuthApi
import com.portfolio.campomobile.data.remote.OrdemServicoApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

/**
 * Contrato REST descrito em docs/02-arquitetura-design.md. Não há backend real neste
 * repositório: a URL abaixo só é resolvida quando BuildConfig.DEMO_MODE é desligado
 * (ver di/DataSourceModule.kt) e deve ser sobrescrita por um build local, nunca versionada.
 */
private const val BASE_URL_PADRAO = "https://backend-nao-incluso.invalid/"

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(
            HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC },
        )
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL_PADRAO)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun provideOrdemServicoApi(retrofit: Retrofit): OrdemServicoApi = retrofit.create(OrdemServicoApi::class.java)

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)
}

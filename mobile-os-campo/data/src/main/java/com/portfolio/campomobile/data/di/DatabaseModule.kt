package com.portfolio.campomobile.data.di

import android.content.Context
import androidx.room.Room
import com.portfolio.campomobile.data.local.dao.OrdemServicoDao
import com.portfolio.campomobile.data.local.db.CampoMobileDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CampoMobileDatabase =
        Room.databaseBuilder(context, CampoMobileDatabase::class.java, CampoMobileDatabase.NOME_ARQUIVO).build()

    @Provides
    fun provideOrdemServicoDao(database: CampoMobileDatabase): OrdemServicoDao = database.ordemServicoDao()
}

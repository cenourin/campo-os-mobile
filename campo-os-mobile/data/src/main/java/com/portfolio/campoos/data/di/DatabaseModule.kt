package com.portfolio.campoos.data.di

import android.content.Context
import androidx.room.Room
import com.portfolio.campoos.data.local.dao.OrdemServicoDao
import com.portfolio.campoos.data.local.db.CampoOsDatabase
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
    fun provideDatabase(@ApplicationContext context: Context): CampoOsDatabase =
        Room.databaseBuilder(context, CampoOsDatabase::class.java, CampoOsDatabase.NOME_ARQUIVO).build()

    @Provides
    fun provideOrdemServicoDao(database: CampoOsDatabase): OrdemServicoDao = database.ordemServicoDao()
}

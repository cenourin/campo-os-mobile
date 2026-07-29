package com.portfolio.campomobile.di

import com.portfolio.campomobile.domain.checksum.ChecksumGenerator
import com.portfolio.campomobile.integrity.IntegrityChecker
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ChecksumModule {

    @Binds
    abstract fun bindChecksumGenerator(impl: IntegrityChecker): ChecksumGenerator
}

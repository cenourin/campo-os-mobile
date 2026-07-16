package com.portfolio.campoos.di

import com.portfolio.campoos.domain.checksum.ChecksumGenerator
import com.portfolio.campoos.integrity.IntegrityChecker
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

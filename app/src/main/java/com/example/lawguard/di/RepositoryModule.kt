package com.example.lawguard.di

import com.example.lawguard.data.repository.ContractReviewRepositoryImpl
import com.example.lawguard.data.repository.CosRepositoryImpl
import com.example.lawguard.data.repository.DeliLegalRepositoryImpl
import com.example.lawguard.data.repository.LegalQaRepositoryImpl
import com.example.lawguard.data.repository.OcrRepositoryImpl
import com.example.lawguard.data.repository.SearchHistoryRepositoryImpl
import com.example.lawguard.data.repository.TencentRepositoryImpl
import com.example.lawguard.domain.repository.ContractReviewRepository
import com.example.lawguard.domain.repository.CosRepository
import com.example.lawguard.domain.repository.DeliLegalRepository
import com.example.lawguard.domain.repository.LegalQaRepository
import com.example.lawguard.domain.repository.OcrRepository
import com.example.lawguard.domain.repository.SearchHistoryRepository
import com.example.lawguard.domain.repository.TencentRepository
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
    abstract fun bindDeliLegalRepository(impl: DeliLegalRepositoryImpl): DeliLegalRepository

    @Binds
    @Singleton
    abstract fun bindTencentRepository(impl: TencentRepositoryImpl): TencentRepository

    @Binds
    @Singleton
    abstract fun bindContractReviewRepository(impl: ContractReviewRepositoryImpl): ContractReviewRepository

    @Binds
    @Singleton
    abstract fun bindOcrRepository(impl: OcrRepositoryImpl): OcrRepository

    @Binds
    @Singleton
    abstract fun bindSearchHistoryRepository(impl: SearchHistoryRepositoryImpl): SearchHistoryRepository

    @Binds
    @Singleton
    abstract fun bindLegalQaRepository(impl: LegalQaRepositoryImpl): LegalQaRepository

    @Binds
    @Singleton
    abstract fun bindCosRepository(impl: CosRepositoryImpl): CosRepository
}

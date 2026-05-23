package com.example.lawguard.di

import com.example.lawguard.data.api.ApiClient
import com.example.lawguard.data.api.DeliLegalApi
import com.example.lawguard.data.api.cos.CosApi
import com.example.lawguard.data.api.hunyuan.HunyuanApi
import com.example.lawguard.data.api.tencent.TencentApi
import com.example.lawguard.data.api.tencent.TencentOcrApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideDeliLegalApi(): DeliLegalApi = ApiClient.deliLegalApi

    @Provides
    @Singleton
    fun provideTencentApi(): TencentApi = ApiClient.tencentApi

    @Provides
    @Singleton
    fun provideTencentOcrApi(): TencentOcrApi = ApiClient.tencentOcrApi

    @Provides
    @Singleton
    fun provideHunyuanApi(): HunyuanApi = ApiClient.hunyuanApi

    @Provides
    @Singleton
    fun provideCosApi(): CosApi = ApiClient.cosApi
}

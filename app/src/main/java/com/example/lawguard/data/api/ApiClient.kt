package com.example.lawguard.data.api

import android.util.Log
import com.example.lawguard.ApiConfig
import com.example.lawguard.BuildConfig
import com.example.lawguard.data.api.hunyuan.HunyuanApi
import com.example.lawguard.data.api.tencent.TencentApi
import com.example.lawguard.data.api.tencent.TencentOcrApi
import com.example.lawguard.data.api.cos.CosApi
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
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

object ApiClient {

    private const val DELI_BASE_URL = "https://openapi.delilegal.com/api/qa/v3/"
    private const val TENCENT_BASE_URL = "https://api.tencent.com/"
    private const val TENCENT_OCR_BASE_URL = "https://ocr.tencentcloudapi.com/"
    private const val HUNYUAN_BASE_URL = "https://yuanqi.tencent.com/openapi/v1/"
    private const val TIMEOUT_SECONDS = 30L

    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        coerceInputValues = true
    }

    // Hunyuan 专用 Json
    val hunyuanJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        coerceInputValues = true
    }

    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        Log.d("OkHttp", message)
    }.apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Deli API 专用拦截器 - 添加认证头
    private val deliAuthInterceptor = { chain: okhttp3.Interceptor.Chain ->
        val request = chain.request()
        val newRequest = request.newBuilder()
            .addHeader("appid", ApiConfig.DELI_APP_ID)
            .addHeader("secret", ApiConfig.DELI_SECRET)
            .build()
        chain.proceed(newRequest)
    }

    // Hunyuan API 专用拦截器 - 添加 Content-Type
    private val hunyuanAuthInterceptor = { chain: okhttp3.Interceptor.Chain ->
        val request = chain.request()
        val newRequest = request.newBuilder()
            .addHeader("Content-Type", "application/json")
            .build()
        chain.proceed(newRequest)
    }

    private val deliOkHttpClient = OkHttpClient.Builder()
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(loggingInterceptor)
            }
            addInterceptor(deliAuthInterceptor)
        }
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(loggingInterceptor)
            }
        }
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    // Hunyuan API 专用 OkHttpClient
    private val hunyuanOkHttpClient = OkHttpClient.Builder()
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(loggingInterceptor)
            }
            addInterceptor(hunyuanAuthInterceptor)
        }
        .connectTimeout(60L, TimeUnit.SECONDS)
        .readTimeout(60L, TimeUnit.SECONDS)
        .writeTimeout(60L, TimeUnit.SECONDS)
        .build()

    private val deliRetrofit = Retrofit.Builder()
        .baseUrl(DELI_BASE_URL)
        .client(deliOkHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val tencentRetrofit = Retrofit.Builder()
        .baseUrl(TENCENT_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val hunyuanRetrofit = Retrofit.Builder()
        .baseUrl(HUNYUAN_BASE_URL)
        .client(hunyuanOkHttpClient)
        .addConverterFactory(hunyuanJson.asConverterFactory("application/json".toMediaType()))
        .build()

    val deliLegalApi: DeliLegalApi = deliRetrofit.create(DeliLegalApi::class.java)

    val tencentApi: TencentApi = tencentRetrofit.create(TencentApi::class.java)

    val hunyuanApi: HunyuanApi = hunyuanRetrofit.create(HunyuanApi::class.java)

    // 腾讯云 OCR - 使用专用 OkHttpClient（支持大图片上传）
    private val ocrOkHttpClient: OkHttpClient = OkHttpClient.Builder()
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(loggingInterceptor)
            }
        }
        .connectTimeout(60L, TimeUnit.SECONDS)
        .readTimeout(60L, TimeUnit.SECONDS)
        .writeTimeout(120L, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val tencentOcrRetrofit = Retrofit.Builder()
        .baseUrl(TENCENT_OCR_BASE_URL)
        .client(ocrOkHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val tencentOcrApi: TencentOcrApi = tencentOcrRetrofit.create(TencentOcrApi::class.java)

    // 腾讯云 COS - 使用专用 OkHttpClient（支持大文件上传）
    private val cosOkHttpClient: OkHttpClient = OkHttpClient.Builder()
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(loggingInterceptor)
            }
        }
        .connectTimeout(60L, TimeUnit.SECONDS)
        .readTimeout(60L, TimeUnit.SECONDS)
        .writeTimeout(120L, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val cosRetrofit = Retrofit.Builder()
        .baseUrl("https://cos.ap-guangzhou.myqcloud.com/")
        .client(cosOkHttpClient)
        .build()

    val cosApi: CosApi = cosRetrofit.create(CosApi::class.java)
}

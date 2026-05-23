package com.example.lawguard.data.api

import com.example.lawguard.domain.model.CaseDetailResponse
import com.example.lawguard.domain.model.CaseSearchRequest
import com.example.lawguard.domain.model.CaseSearchResponse
import com.example.lawguard.domain.model.LawSearchRequest
import com.example.lawguard.domain.model.LawSearchResponse
import com.example.lawguard.domain.model.LawDetailResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface DeliLegalApi {

    @POST("search/queryListCase")
    suspend fun searchCases(@Body request: CaseSearchRequest): CaseSearchResponse

    @POST("search/queryListLaw")
    suspend fun searchLaws(@Body request: LawSearchRequest): LawSearchResponse

    @GET("search/lawInfo")
    suspend fun getLawDetail(
        @Query("lawId") lawId: String,
        @Query("merge") merge: Boolean = true,
        @Query("appid") appId: String,
        @Query("secret") secret: String
    ): LawDetailResponse

    @GET("search/caseInfo")
    suspend fun getCaseDetail(
        @Query("caseId") caseId: String,
        @Query("appid") appId: String,
        @Query("secret") secret: String
    ): CaseDetailResponse
}

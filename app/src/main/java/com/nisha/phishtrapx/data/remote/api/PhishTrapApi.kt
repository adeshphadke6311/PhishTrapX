package com.nisha.phishtrapx.data.remote.api

import com.nisha.phishtrapx.data.remote.model.AnalyzeRequest
import com.nisha.phishtrapx.data.remote.model.AnalyzeResponse
import com.nisha.phishtrapx.data.remote.model.AuthResponse
import com.nisha.phishtrapx.data.remote.model.DarkWebRequest
import com.nisha.phishtrapx.data.remote.model.DarkWebResponse
import com.nisha.phishtrapx.data.remote.model.LoginRequest
import com.nisha.phishtrapx.data.remote.model.ReconRequest
import com.nisha.phishtrapx.data.remote.model.ReconResponse
import com.nisha.phishtrapx.data.remote.model.RegisterRequest
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.GET
interface PhishTrapApi {

    // ---------- AUTH ----------
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @GET("/ping")
    suspend fun ping(): Map<String, Any>

    @POST("recon")
    suspend fun recon(
        @Header("Authorization") token: String,
        @Body request: ReconRequest
    ): ReconResponse

    @POST("darkweb/search")
    suspend fun searchDarkweb(
        @Header("Authorization") token: String,
        @Body request: DarkWebRequest
    ): DarkWebResponse
    // ---------- ANALYZE ENGINE ----------
    @POST("analyze")
    suspend fun analyzeUrl(
        @Header("Authorization") token: String,
        @Body request: AnalyzeRequest
    ): AnalyzeResponse
}
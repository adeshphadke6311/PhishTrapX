package com.nisha.phishtrapx.data.repository

import com.nisha.phishtrapx.data.remote.RetrofitClient
import com.nisha.phishtrapx.data.remote.api.PhishTrapApi
import com.nisha.phishtrapx.data.remote.model.AnalyzeRequest
import com.nisha.phishtrapx.data.remote.model.AnalyzeResponse
import com.nisha.phishtrapx.data.store.SessionManager
import kotlinx.coroutines.flow.first
import com.nisha.phishtrapx.App

class ScanRepository(
    private val sessionManager: SessionManager = SessionManager(App.instance)
) {

    private val api = RetrofitClient.instance.create(PhishTrapApi::class.java)

    suspend fun scanUrl(url: String): AnalyzeResponse {
        val token = sessionManager.getToken.first() ?: ""
        return api.analyzeUrl(
            token = "Bearer $token",
            request = AnalyzeRequest(url)
        )
    }
}
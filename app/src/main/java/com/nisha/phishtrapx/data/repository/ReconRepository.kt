package com.nisha.phishtrapx.data.repository

import com.nisha.phishtrapx.App
import com.nisha.phishtrapx.data.remote.RetrofitClient
import com.nisha.phishtrapx.data.remote.api.PhishTrapApi
import com.nisha.phishtrapx.data.remote.model.ReconRequest
import com.nisha.phishtrapx.data.remote.model.ReconResponse
import com.nisha.phishtrapx.data.store.SessionManager
import kotlinx.coroutines.flow.first

class ReconRepository(
    private val sessionManager: SessionManager = SessionManager(App.instance)
) {

    private val api = RetrofitClient.instance.create(PhishTrapApi::class.java)

    suspend fun recon(target: String): ReconResponse {
        val token = sessionManager.getToken.first() ?: ""
        return api.recon(
            token = "Bearer $token",
            request = ReconRequest(target)
        )
    }
}
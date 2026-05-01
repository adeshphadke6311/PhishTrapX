package com.nisha.phishtrapx.data.repository

import com.nisha.phishtrapx.data.remote.RetrofitClient
import com.nisha.phishtrapx.data.remote.api.PhishTrapApi
import com.nisha.phishtrapx.data.remote.model.DarkWebRequest
import com.nisha.phishtrapx.data.remote.model.DarkWebResponse
import com.nisha.phishtrapx.data.store.SessionManager
import com.nisha.phishtrapx.App
import kotlinx.coroutines.flow.first

class DarkWebRepository(
    private val sessionManager: SessionManager = SessionManager(App.instance)
) {
    private val api = RetrofitClient.instance.create(PhishTrapApi::class.java)

    suspend fun search(query: String): DarkWebResponse {
        val token = sessionManager.getToken.first() ?: ""
        val authHeader = if (token.isNotEmpty()) "Bearer $token" else ""
        return api.searchDarkweb(authHeader, DarkWebRequest(query))
    }
}
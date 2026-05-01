package com.nisha.phishtrapx.data.repository

import com.nisha.phishtrapx.data.remote.RetrofitClient
import com.nisha.phishtrapx.data.remote.api.PhishTrapApi
import com.nisha.phishtrapx.data.remote.model.AuthResponse
import com.nisha.phishtrapx.data.remote.model.LoginRequest
import com.nisha.phishtrapx.data.remote.model.RegisterRequest

class AuthRepository {

    private val api = RetrofitClient.instance.create(PhishTrapApi::class.java)

    suspend fun login(email: String, password: String): AuthResponse {
        return api.login(LoginRequest(email = email, password = password))
    }

    suspend fun register(name: String, email: String, password: String): AuthResponse {
        return api.register(
            RegisterRequest(
                name = name,
                email = email,
                password = password
            )
        )
    }
}
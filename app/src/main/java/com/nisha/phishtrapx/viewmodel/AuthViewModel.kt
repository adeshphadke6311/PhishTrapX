package com.nisha.phishtrapx.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nisha.phishtrapx.data.remote.RetrofitClient
import com.nisha.phishtrapx.data.remote.api.PhishTrapApi
import com.nisha.phishtrapx.data.repository.AuthRepository
import com.nisha.phishtrapx.data.store.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {


    private val sessionManager = SessionManager(getApplication())

    private val repo = AuthRepository()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error

    val token = sessionManager.getToken
    val vtKey = sessionManager.getVTKey
    val gsbKey = sessionManager.getGSBKey
    val abuseKey = sessionManager.getAbuseKey
    val mlKey = sessionManager.getMLKey

    fun setError(message: String) {
        _error.value = message
    }

    fun login(email: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                _loading.value = true
                _error.value = ""

                val res = repo.login(email, password)

                if (res.status == "success" && res.token != null) {
                    sessionManager.saveToken(res.token)
                    onResult(true)
                } else {
                    _error.value = res.message ?: "Login failed"
                    onResult(false)
                }

            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Unexpected error"
                onResult(false)
            } finally {
                _loading.value = false
            }
        }
    }

    fun register(name: String, email: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                _loading.value = true
                _error.value = ""

                val res = repo.register(name, email, password)

                if (res.status == "success") onResult(true)
                else {
                    _error.value = res.message ?: "Registration failed"
                    onResult(false)
                }

            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Unknown error"
                onResult(false)
            } finally {
                _loading.value = false
            }
        }
    }

    fun saveApiKeys(vt: String, gsb: String, abuse: String, ml: String) {
        viewModelScope.launch {
            sessionManager.saveApiKeys(vt, gsb, abuse, ml)
        }
    }

    fun checkServerConnection() {
        viewModelScope.launch {
            try {
                _loading.value = true
                val api = RetrofitClient.instance.create(PhishTrapApi::class.java)
                val result = api.ping()
                _error.value = "Backend Connected: ${result["pong"]}"
            } catch (e: Exception) {
                _error.value = "Failed: ${e.localizedMessage}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.clearSession()
        }
    }


}

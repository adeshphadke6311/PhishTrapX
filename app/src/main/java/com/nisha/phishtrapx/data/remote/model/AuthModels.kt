package com.nisha.phishtrapx.data.remote.model

// LOGIN साठी
data class LoginRequest(
    val email: String,
    val password: String
)

// REGISTER साठी (backend UserRegister -> name + email + password)
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class AuthResponse(
    val status: String,
    val token: String?,
    val message: String?
)
package com.nisha.phishtrapx.data.remote.model

data class DarkWebRequest(
    val query: String
)

data class DarkWebLeak(
    val source: String,
    val email: String?,
    val username: String?,
    val password: String?,
    val hash: String?,
    val leaked_date: String?
)

data class DarkWebResponse(
    val status: String,
    val breach_count: Int,
    val leaks: List<DarkWebLeak>
)
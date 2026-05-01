package com.nisha.phishtrapx.data.remote.model

data class ReconRequest(
    val target: String
)



data class ReconResponse(
    val status: String,
    val target: String,
    val dns_records: Map<String, Any>?,   // <---- FIXED
    val whois: Map<String, Any>?,
    val open_ports: List<Int>?,
    val geolocation: Map<String, Any>?,
    val subdomains: List<String>?,
    val ssl_certificate: Map<String, Any>?,
    val security_headers: Map<String, Any>?
)
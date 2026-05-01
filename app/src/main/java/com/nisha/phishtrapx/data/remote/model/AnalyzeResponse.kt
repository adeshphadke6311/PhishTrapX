package com.nisha.phishtrapx.data.remote.model

data class AnalyzeResponse(
    val status: String,
    val original_url: String? = "",
    val resolved_url: String? = "",
    val dns_status: String? = "",
    val dns_message: String? = "",
    val resolved_ip: String? = "",
    val results: Results,
    val final_score: Int,
    val risk_level: String,
    val color: String,
    val threat_type: String,
    val screenshot: String? = null
)

data class Results(
    val abuse_ipdb: String? = null,
    val ai_prediction: String? = null,
    val urlscan_summary: String? = null,
    val urlscan_labels: List<String>? = emptyList(),
    val ssl_certificate: Map<String, Any>? = emptyMap(),
    val security_headers: Map<String, Any>? = emptyMap()
)
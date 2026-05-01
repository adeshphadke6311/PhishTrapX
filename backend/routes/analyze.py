# filename: routes/analyze.py

from fastapi import APIRouter, HTTPException
from pydantic import BaseModel

# ===== Services =====
from services.resolver import resolve_url
from services.abuseipdb import scan_with_abuseipdb
from services.urlscan import scan_with_urlscan
from services.screenshot import capture_screenshot
from services.ml_model import predict_phishing
from services.ssl_check import check_ssl_certificate
from services.headers_check import fetch_http_headers
from services.scoring import calculate_score
from utils.dns_check import check_dns_resolution

analyze_router = APIRouter()


class AnalyzeRequest(BaseModel):
    url: str


@analyze_router.post("")   # prevent 307 redirect
async def analyze_url(request: AnalyzeRequest):
    try:
        original_url = request.url.strip()

        print("\n==========================")
        print(f"🔍 SCAN STARTED FOR URL -> {original_url}")

        # 1️⃣ Resolve URL
        resolved_url = await resolve_url(original_url)
        resolved_url = resolved_url or original_url
        print(f"➡ RESOLVED URL -> {resolved_url}")

        # 2️⃣ DNS
        dns_result = check_dns_resolution(resolved_url)
        print(f"🌐 DNS STATUS => {dns_result}")

        # 3️⃣ AbuseIPDB
        abuse_response = await scan_with_abuseipdb(resolved_url)
        print(f"🚨 ABUSE RESPONSE => {abuse_response}")

        # 4️⃣ URLScan
        urlscan_response = await scan_with_urlscan(resolved_url)
        print(f"🧪 URLSCAN RESPONSE => {urlscan_response}")

        # 5️⃣ SSL + Headers
        ssl_info = await check_ssl_certificate(resolved_url)
        headers_info = await fetch_http_headers(resolved_url)

        # 6️⃣ ML Model
        ml_result = predict_phishing(resolved_url)
        print(f"🤖 ML RESULT => {ml_result}")

        # 7️⃣ Screenshot (FIXED)
        screenshot_result = await capture_screenshot(resolved_url)

        if isinstance(screenshot_result, dict):
            screenshot_base64 = screenshot_result.get("image")
        else:
            screenshot_base64 = screenshot_result

        # 8️⃣ Failure flags
        dns_failed = dns_result.get("status") != "resolved"
        screenshot_failed = not screenshot_base64

        # 9️⃣ Final score (UPDATED)
        score_result = calculate_score(
            abuse=abuse_response or {},
            ml=ml_result or {},
            ssl=ssl_info or {},
            headers=headers_info or {},
            dns=dns_result or {},
            dns_failed=dns_failed,
            screenshot_failed=screenshot_failed
        )

        print(f"🎯 FINAL SCORE => {score_result}")
        print("==========================\n")

        # 🔟 Response
        return {
            "status": "success",
            "original_url": original_url,
            "resolved_url": resolved_url,
            "dns_status": dns_result.get("status", "-"),
            "dns_message": dns_result.get("message", "-"),
            "resolved_ip": dns_result.get("ip", "-"),
            "results": {
                "abuse_ipdb": abuse_response.get("formatted", "-"),
                "ai_prediction": ml_result.get("formatted", "-"),
                "urlscan_summary": urlscan_response.get("formatted", "-"),
                "urlscan_labels": urlscan_response.get("labels", []),
                "ssl_certificate": ssl_info,
                "security_headers": headers_info,
            },
            "final_score": score_result.get("final_score"),
            "risk_level": score_result.get("risk_level"),
            "color": score_result.get("color"),
            "threat_type": ml_result.get("label", "Unknown"),
            "screenshot": screenshot_base64 if screenshot_base64 else urlscan_response.get("screenshot_url"),
        }

    except Exception as e:
        print("🔥 ERROR:", str(e))
        raise HTTPException(status_code=500, detail=str(e))
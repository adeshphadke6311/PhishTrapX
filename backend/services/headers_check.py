# filename: services/headers_check.py

import httpx
import asyncio

SECURITY_HEADERS = [
    "Strict-Transport-Security",
    "X-Frame-Options",
    "X-Content-Type-Options",
    "Content-Security-Policy",
    "Referrer-Policy",
    "Permissions-Policy",
    "Cross-Origin-Resource-Policy",
]

async def fetch_http_headers(url: str):
    domain = url.replace("https://", "").replace("http://", "").split("/")[0]
    final_url = f"https://{domain}"

    try:
        async with httpx.AsyncClient(
            follow_redirects=True,
            timeout=8,
            headers={
                "User-Agent": "Mozilla/5.0 (PhishTrap-X Security Scanner)"
            }
        ) as client:

            response = await client.get(final_url)
            headers = response.headers
            redirects = [str(h.headers.get("location", "")) for h in response.history]

            detected_headers = {
                header: headers.get(header, None) for header in SECURITY_HEADERS
            }

            # Server Fingerprint
            server = headers.get("Server")
            powered = headers.get("X-Powered-By")

            # Security Strength Score
            strength_score = sum(1 for v in detected_headers.values() if v)

            return {
                "status": "ok",
                "url": final_url,
                "server": server,
                "powered_by": powered,
                "redirects_chain": redirects,
                "security_headers": {k: v for k, v in detected_headers.items() if v},
                "missing_count": len(SECURITY_HEADERS) - strength_score,
                "strength_score": strength_score,
            }

    except Exception as e:
        return {
            "status": "failed",
            "error": str(e),
            "strength_score": 0,
            "security_headers": {},
            "missing_count": len(SECURITY_HEADERS),
        }
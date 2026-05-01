import httpx
import json
import os
from dotenv import load_dotenv

load_dotenv()
URLSCAN_API_KEY = os.getenv("URLSCAN_API_KEY")

async def scan_with_urlscan(url: str):
    try:
        if not URLSCAN_API_KEY:
            return {"status": "error", "formatted": "Missing URLScan API key"}

        headers = {
            "API-Key": URLSCAN_API_KEY,
            "Content-Type": "application/json"
        }

        payload = {
            "url": url,
            "visibility": "private"
        }

        async with httpx.AsyncClient(timeout=15, follow_redirects=True) as client:
            response = await client.post(
                "https://urlscan.io/api/v1/scan/",
                headers=headers,
                data=json.dumps(payload)
            )
            data = response.json()

        return {
            "status": data.get("status", "ok"),
            "uuid": data.get("uuid"),
            "formatted": f"Submitted to UrlScan.io (UUID: {data.get('uuid')})"
        }

    except Exception as e:
        return {"status": "error", "formatted": f"UrlScan failed: {str(e)}"}
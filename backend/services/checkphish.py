import httpx
import json

CHECKPHISH_API_KEY = "YOUR_CHECKPHISH_API_KEY"

async def scan_with_checkphish(url: str):
    try:
        payload = {
            "urlInfo": {"url": url},
            "autocapture": "yes"
        }

        async with httpx.AsyncClient(timeout=15) as client:
            response = await client.post(
                "https://developers.checkphish.ai/api/neo/scan",
                headers={"Authorization": CHECKPHISH_API_KEY},
                json=payload
            )

        result = response.json()

        # Format output for UI
        formatted = {
            "raw": result,
            "status": result.get("disposition", "unknown"),
            "brand": result.get("brand", "unknown"),
            "confidence": result.get("confidence_score", 0),
            "last_seen": result.get("last_seen", None),
            "formatted": f"{result.get('disposition','unknown').upper()} ({result.get('confidence_score',0)}%)"
        }

        return formatted

    except Exception as e:
        return {"error": str(e), "formatted": "CheckPhish Error"}
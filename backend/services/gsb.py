import os
import httpx
from dotenv import load_dotenv

load_dotenv()
GSB_API_KEY = os.getenv("GSB_API_KEY")


async def scan_with_gsb(url: str):
    try:
        API_URL = f"https://safebrowsing.googleapis.com/v4/threatMatches:find?key={GSB_API_KEY}"
        payload = {
            "client": {"clientId": "phishtrapx", "clientVersion": "1.5"},
            "threatInfo": {
                "threatTypes": ["MALWARE", "SOCIAL_ENGINEERING"],
                "platformTypes": ["ANY_PLATFORM"],
                "threatEntryTypes": ["URL"],
                "threatEntries": [{"url": url}]
            }
        }

        async with httpx.AsyncClient(timeout=15) as client:
            res = await client.post(API_URL, json=payload)
            if res.status_code == 403:
                return {"formatted": "⚠ Forbidden 403 - Check API restrictions"}

            data = res.json()
            if "matches" in data:
                return {"formatted": f"⚠ Unsafe: {data['matches'][0]['threatType']}"}

            return {"formatted": "Safe ✔ No threats detected"}

    except Exception as e:
        return {"formatted": f"GSB Error {e}"}
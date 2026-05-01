import os
import socket
import httpx
from dotenv import load_dotenv

load_dotenv()
ABUSE_IPDB_KEY = os.getenv("ABUSE_IPDB_KEY")

async def scan_with_abuseipdb(url: str):
    try:
        domain = url.replace("https://", "").replace("http://", "").split("/")[0]
        ip = socket.gethostbyname(domain)
    except:
        return {"formatted": "IP Resolve failed"}

    headers = {
        "Key": ABUSE_IPDB_KEY,
        "Accept": "application/json"
    }

    async with httpx.AsyncClient(timeout=15) as client:
        res = await client.get("https://api.abuseipdb.com/api/v2/check", headers=headers, params={
            "ipAddress": ip,
            "maxAgeInDays": 90
        })

        if res.status_code == 429:
            return {"formatted": "⚠ AbuseIPDB Rate Limit (429)"}

        d = res.json()["data"]
        return {"formatted": f"⚠ Score {d['abuseConfidenceScore']}/100 | Reports {d['totalReports']}"}
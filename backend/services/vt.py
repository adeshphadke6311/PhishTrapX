# services/vt.py
import os
import httpx
import asyncio

VT_API_KEY = os.getenv("VT_API_KEY")

async def scan_with_virustotal(url: str):
    headers = {"x-apikey": VT_API_KEY}

    try:
        async with httpx.AsyncClient(timeout=30) as client:
            submit = await client.post(
                "https://www.virustotal.com/api/v3/urls",
                data={"url": url},
                headers=headers
            )

            if submit.status_code == 429:
                return {"formatted": "⚠ Rate Limit Reached (429)"}

            if submit.status_code != 200:
                return {"formatted": "VT Submit Failed"}

            analysis_id = submit.json()["data"]["id"]

        status = "queued"
        result = None

        async with httpx.AsyncClient(timeout=30) as client:
            for _ in range(10):   # retry 10 times
                poll = await client.get(
                    f"https://www.virustotal.com/api/v3/analyses/{analysis_id}",
                    headers=headers
                )
                result = poll.json()
                status = result["data"]["attributes"]["status"]

                if status == "completed":
                    break

                await asyncio.sleep(1.5)

        stats = result["data"]["attributes"]["stats"]
        malicious = stats["malicious"]
        suspicious = stats["suspicious"]
        harmless = stats["harmless"]
        total = max(1, malicious + suspicious + harmless)

        return {
            "formatted": f"{malicious + suspicious}/{total} flagged"
        }

    except Exception as e:
        return {"formatted": f"VT Error {e}"}
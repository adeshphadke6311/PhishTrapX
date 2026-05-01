import httpx
import os
from dotenv import load_dotenv

load_dotenv()

BREACH_DIRECTORY_KEY = os.getenv("BREACH_DIRECTORY_KEY")

async def search_darkweb(query: str):
    try:
        url = "https://breachdirectory.p.rapidapi.com/"

        headers = {
            "X-RapidAPI-Key": BREACH_DIRECTORY_KEY,
            "X-RapidAPI-Host": "breachdirectory.p.rapidapi.com"
        }

        params = {"func": "auto", "term": query}

        async with httpx.AsyncClient(timeout=25) as client:
            res = await client.get(url, headers=headers, params=params)

            if res.status_code != 200:
                return [{"error": f"Request failed {res.status_code}"}]

            data = res.json()

            # always return list
            return data.get("result", [])

    except Exception as e:
        return [{"error": str(e)}]
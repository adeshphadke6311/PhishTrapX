import httpx

async def resolve_url(url: str) -> str:
    try:
        async with httpx.AsyncClient(follow_redirects=True, timeout=10) as client:
            response = await client.get(url)
            return str(response.url)
    except Exception as e:
        print("URL RESOLVE ERROR:", e)
        return url
import whois
import asyncio

async def get_whois(domain: str):
    try:
        info = whois.whois(domain)
        return {
            "org": info.get("org"),
            "country": info.get("country"),
            "created": str(info.get("creation_date")),
            "expires": str(info.get("expiration_date"))
        }
    except:
        return {"error": "WHOIS lookup failed"}
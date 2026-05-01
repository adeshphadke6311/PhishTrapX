import httpx
import socket

async def get_geo_ip(domain: str):
    try:
        ip = socket.gethostbyname(domain)
    except:
        return {"error": "Unable to resolve IP"}

    api_url = f"http://ip-api.com/json/{ip}?fields=status,country,city,isp,org,as,query"

    async with httpx.AsyncClient() as client:
        response = await client.get(api_url)
        data = response.json()

        if data.get("status") != "success":
            return {"error": "Error fetching GeoIP"}

        return {
            "ip": data.get("query"),
            "country": data.get("country"),
            "city": data.get("city"),
            "isp": data.get("isp"),
            "asn": data.get("as")
        }
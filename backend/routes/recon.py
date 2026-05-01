# backend/routes/recon.py

from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from urllib.parse import urlparse

from services.dns_lookup import get_dns_records
from services.whois_lookup import get_whois
from services.port_scan import scan_ports
from services.geoip import get_geo_ip
from services.recon_tools import discover_subdomains
from services.ssl_check import check_ssl_certificate
from services.headers_check import fetch_http_headers

recon_router = APIRouter()


class ReconRequest(BaseModel):
    target: str


def normalize(target: str):
    parsed = urlparse(target)
    domain = parsed.netloc if parsed.netloc else parsed.path
    domain = domain.replace("www.", "")
    return domain


@recon_router.post("/")
async def recon_start(request: ReconRequest):
    try:
        domain = normalize(request.target)
        print("RECON TARGET ->", domain)

        dns = await get_dns_records(domain)
        whois_data = await get_whois(domain)
        ports = await scan_ports(domain)
        geo = await get_geo_ip(domain)
        subs = await discover_subdomains(domain)
        ssl_info = await check_ssl_certificate(domain)
        headers = await fetch_http_headers(domain)

        return {
            "status": "success",
            "target": domain,
            "dns_records": dns,
            "whois": whois_data,
            "open_ports": ports,
            "subdomains": subs,
            "geolocation": geo,
            "ssl_certificate": ssl_info,
            "security_headers": headers,
        }

    except Exception as e:
        print("RECON ERROR:", e)
        raise HTTPException(status_code=500, detail=str(e))
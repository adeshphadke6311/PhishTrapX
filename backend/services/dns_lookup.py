import dns.resolver
import asyncio

async def get_dns_records(domain: str):
    records = {}
    try:
        a_records = dns.resolver.resolve(domain, 'A')
        records["A"] = [str(r) for r in a_records]
    except:
        records["A"] = []

    try:
        mx_records = dns.resolver.resolve(domain, 'MX')
        records["MX"] = [str(r.exchange) for r in mx_records]
    except:
        records["MX"] = []

    return records
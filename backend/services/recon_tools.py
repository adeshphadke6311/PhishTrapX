import requests

async def discover_subdomains(domain: str):
    wordlist = ["www", "mail", "dev", "api", "admin"]
    found = []

    for sub in wordlist:
        url = f"http://{sub}.{domain}"
        try:
            r = requests.get(url, timeout=2)
            if r.status_code < 500:
                found.append(f"{sub}.{domain}")
        except:
            pass

    return found
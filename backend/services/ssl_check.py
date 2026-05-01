# filename: services/ssl_check.py

import ssl
import socket
import datetime
import asyncio


async def check_ssl_certificate(domain: str):
    result = {
        "issuer": "-",
        "valid_till": "-",
        "days_left": 0,
        "tls_version": "-",
        "status": "failed",
        "message": ""
    }

    try:
        # DNS resolve first
        try:
            ip = socket.gethostbyname(domain.replace("https://", "").replace("http://", "").split("/")[0])
        except:
            result["message"] = "DNS resolution failed"
            return result

        # CREATE SSL SOCKET
        ctx = ssl.create_default_context()
        sock = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        sock.settimeout(5)

        ssl_sock = ctx.wrap_socket(sock, server_hostname=domain)

        await asyncio.to_thread(ssl_sock.connect, (ip, 443))
        cert = ssl_sock.getpeercert()

        if not cert:
            result["message"] = "No certificate found"
            return result

        issuer = dict(x[0] for x in cert.get("issuer", []))
        issuer_name = issuer.get("organizationName", issuer.get("commonName", "Unknown"))

        expiry_str = cert.get("notAfter")
        expiry_date = datetime.datetime.strptime(expiry_str, "%b %d %H:%M:%S %Y %Z")
        remaining_days = (expiry_date - datetime.datetime.utcnow()).days

        result.update({
            "issuer": issuer_name,
            "valid_till": expiry_str,
            "days_left": remaining_days,
            "tls_version": ssl_sock.version(),
            "status": "ok",
            "message": "Certificate retrieved"
        })

        ssl_sock.close()
        return result

    except Exception as e:
        result["message"] = f"SSL error: {str(e)}"
        return result
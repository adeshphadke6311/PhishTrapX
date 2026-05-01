# filename: utils/dns_check.py
import socket

def check_dns_resolution(url: str):
    """
    Returns DNS resolution status.
    If DNS fails -> may be blocked by ISP / reported / non-existent
    """

    domain = url.replace("https://", "").replace("http://", "").split("/")[0]

    try:
        ip = socket.gethostbyname(domain)
        return {
            "status": "resolved",
            "ip": ip,
            "message": "Domain resolved successfully"
        }

    except Exception as e:
        return {
            "status": "blocked_or_unresolved",
            "ip": None,
            "message": f"DNS resolution failed: {str(e)}"
        }
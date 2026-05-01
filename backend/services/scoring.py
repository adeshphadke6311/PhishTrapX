# filename: services/scoring.py

"""
Improved Threat Scoring Engine for PhishTrap-X
Now includes:
✔ DNS failure detection (fixed)
✔ Screenshot failure signal
✔ Better weighting
"""

def _normalize_abuse_score(abuse: dict) -> float:
    try:
        score = float(abuse.get("score", 0.0))
        return min(score * 0.15, 15.0)
    except:
        return 0.0


def _normalize_ml_score(ml: dict) -> float:
    try:
        ml_score = float(ml.get("score", 0.0))
        return min(ml_score * 0.60, 60.0)
    except:
        return 0.0


def _normalize_ssl_score(ssl: dict) -> float:
    if not ssl:
        return 10.0

    if not ssl.get("valid", True):
        return 10.0

    days_left = ssl.get("days_left", 365)

    if days_left < 10:
        return 7.0
    if days_left < 30:
        return 4.0

    return 0.0


def _normalize_headers_score(headers: dict) -> float:
    if not headers:
        return 10.0

    try:
        count = len(headers.keys())
    except:
        count = 0

    if count < 3:
        return 10.0
    if count < 6:
        return 5.0

    return 0.0


def _normalize_dns_score(dns: dict) -> float:
    """
    FIXED DNS detection
    """
    status = (dns.get("status", "") or "").lower()

    # 🚨 detect your actual backend outputs
    if "blocked" in status or "unresolved" in status:
        return 40.0   # strong signal

    return 0.0


def calculate_score(
    abuse: dict,
    ml: dict,
    ssl: dict,
    headers: dict,
    dns: dict,
    dns_failed=False,
    screenshot_failed=False
) -> dict:

    print("\n========= SCORING ENGINE =========")

    ml_component = _normalize_ml_score(ml)
    print(f"🤖 ML component ........ +{ml_component:.2f}")

    abuse_component = _normalize_abuse_score(abuse)
    print(f"🚨 AbuseIPDB component . +{abuse_component:.2f}")

    ssl_component = _normalize_ssl_score(ssl)
    print(f"🔐 SSL component ....... +{ssl_component:.2f}")

    headers_component = _normalize_headers_score(headers)
    print(f"📛 Headers component ... +{headers_component:.2f}")

    dns_component = _normalize_dns_score(dns)
    print(f"🌍 DNS component ....... +{dns_component:.2f}")

    # 🚨 NEW: extra penalties
    extra = 0

    if dns_failed:
        extra += 20
        print("🚨 DNS FAILED BONUS ..... +20")

    if screenshot_failed:
        extra += 15
        print("📸 Screenshot FAILED .... +15")

    total = ml_component + abuse_component + ssl_component + headers_component + dns_component + extra
    total = max(0, min(int(total), 100))

    print(f"\n🎯 FINAL THREAT SCORE => {total}")
    print("==================================\n")

    if total >= 70:
        level = "HIGH"
        color = "#FF3B30"
    elif total >= 40:
        level = "MEDIUM"
        color = "#FFA500"
    else:
        level = "LOW"
        color = "#00FF88"

    return {
        "final_score": total,
        "risk_level": level,
        "color": color,
    }
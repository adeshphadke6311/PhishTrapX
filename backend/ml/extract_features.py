import re
import tldextract
from urllib.parse import urlparse

def extract_features(url):
    parsed = urlparse(url)
    domain = parsed.netloc

    features = {
        "length_url": len(url),
        "length_domain": len(domain),
        "count_dot": url.count('.'),
        "count_hyphen": url.count('-'),
        "count_digits": sum(char.isdigit() for char in url),
        "is_https": 1 if parsed.scheme == "https" else 0,
        "suspicious_tld": 1 if tldextract.extract(url).suffix in ["tk", "ml", "ga", "cf", "gq"] else 0,
        "contains_login": 1 if re.search(r"login|verify|secure|update", url, re.IGNORECASE) else 0,
        "count_special": sum(url.count(c) for c in ['@', '?', '=', '_', '&', '%'])
    }

    return features
import re
import tldextract
import math

def extract_features(url: str):
    ext = tldextract.extract(url)
    domain = ext.domain

    # Basic features
    length = len(url)
    digits = sum(c.isdigit() for c in url)
    letters = sum(c.isalpha() for c in url)
    special = len(re.findall(r"[-_@:%?&=]", url))

    # subdomains count
    subdomain_count = url.count('.')

    # suspicious keywords
    keywords = ["login", "secure", "update", "verify", "bank", "confirm"]
    keyword_flag = any(k in url.lower() for k in keywords)

    # entropy calculation
    prob = [float(url.count(c)) / len(url) for c in set(url)]
    entropy = - sum([p * math.log(p, 2) for p in prob])

    return [
        length,
        digits,
        letters,
        special,
        subdomain_count,
        entropy,
        int(keyword_flag),
    ]
import re
import tldextract
import pandas as pd

# Possible column name variations
URL_COLUMNS = ["URL", "url", "Url", "domain", "Domain"]
LABEL_COLUMNS = ["Label", "label", "Status", "status", "result", "Result", "target", "phishing"]

def extract_features(url):
    hostname = tldextract.extract(url).domain
    suffix = tldextract.extract(url).suffix

    return {
        "url_length": len(url),
        "hostname_length": len(hostname),
        "num_dots": url.count('.'),
        "num_hyphens": url.count('-'),
        "num_slashes": url.count('/'),
        "has_https": int("https" in url.lower()),
        "contains_ip": int(bool(re.search(r'\d+\.\d+\.\d+\.\d+', url))),
        "tld_length": len(suffix),
        "special_characters": len(re.findall("[^A-Za-z0-9]", url)),
    }


def get_url(row):
    for col in URL_COLUMNS:
        if col in row.index:
            return row[col]
    raise Exception("URL column missing in dataset")


def get_label(row):
    for col in LABEL_COLUMNS:
        if col in row.index:
            value = str(row[col]).lower()
            # map multiple values to phishing=1, safe=0
            return 1 if value in ["bad", "malicious", "phishing", "1", "dangerous"] else 0
    raise Exception("Label column missing in dataset")


def build_dataset(df: pd.DataFrame):
    dataset = []
    labels = []

    for idx, row in df.iterrows():
        try:
            url = get_url(row)
            label = get_label(row)
        except:
            continue  # skip row without values

        if not isinstance(url, str) or len(url) < 5:
            continue

        features = extract_features(url)
        dataset.append(list(features.values()))
        labels.append(label)

    return pd.DataFrame(dataset), labels
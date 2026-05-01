# filename: ml/ml_model.py
import xgboost as xgb
import numpy as np
from urllib.parse import urlparse

from ml.preprocess import extract_features   # तुझा feature extractor

# -----------------------------
#  LOAD TRAINED XGBOOST MODEL
# -----------------------------
model = xgb.XGBClassifier()

try:
    model.load_model("ml/model/phishtrap_xgboost.json")
    print("✅ ML Model loaded successfully")
except Exception as e:
    print("❌ ML Model failed to load:", e)

LABELS = {
    0: "Safe / Legitimate",
    1: "Phishing / Malicious"
}

# -----------------------------
#  HEURISTIC RULES (ON TOP OF ML)
# -----------------------------

SHORTENERS = [
    "bit.ly", "tinyurl.com", "t.co", "goo.gl", "ow.ly",
    "is.gd", "buff.ly", "cutt.ly", "t.ly", "lnkd.in"
]

PHISH_KEYWORDS = [
    "login", "verify", "verification", "secure", "update",
    "reset", "confirm", "authorize", "authentication"
]

BRAND_KEYWORDS = [
    "paypal", "hsbc", "bankofamerica", "chase", "dhl", "fedex",
    "microsoft", "apple", "google", "facebook", "instagram"
]

# ✅ FIX: Match model training (9 features only)
FEATURE_ORDER = [
    "url_length",
    "num_dots",
    "num_hyphens",
    "num_at",
    "num_qmark",
    "num_and",
    "num_equal",
    "num_digits",
    "has_https"
]


def apply_heuristics(url: str, base_score: float, base_label: int):
    """
    XGBoost चा base_score वर काही extra phishing rules लावतो.
    high-risk pattern दिसला तर score direct high करतो.
    """
    parsed = urlparse(url)
    host = parsed.netloc.lower()
    path_q = (parsed.path or "") + " " + (parsed.query or "")
    path_q = path_q.lower()

    score = base_score
    label = base_label

    # 1) URL shortener + sensitive login / brand keywords  → HIGH RISK
    if any(host.endswith(s) for s in SHORTENERS):
        if any(k in path_q for k in PHISH_KEYWORDS) and any(
            b in path_q or b in host for b in BRAND_KEYWORDS
        ):
            # forced phishing
            score = 95.0
            label = 1

    # 2) Non-shortener पण login/verify + brand + बरीच special chars
    special_chars = sum(path_q.count(c) for c in ['@', '?', '=', '&', '%', '#'])
    if label == 0:  # फक्त जर आधी safe असेल तर
        if any(k in path_q for k in PHISH_KEYWORDS) and any(
            b in host for b in BRAND_KEYWORDS
        ):
            # suspicious पण थोडं कमी confidence
            boosted = max(score, 70.0 + min(special_chars * 2, 20))
            if boosted >= 70.0:
                score = boosted
                label = 1

    # 3) खूप लांब URL + query heavy  → medium risk boost
    if label == 0:
        if len(url) > 120 and ("?" in url or "&" in url):
            score = max(score, 40.0)

    return score, label


# -----------------------------
#  MAIN PREDICT FUNCTION
# -----------------------------
def predict_phishing(url: str):
    """
    1) URL वरून features काढतो
    2) XGBoost prediction
    3) Heuristic rules ने risk boost करतो
    """
    # ---- XGBoost prediction ----
    features = extract_features(url)

    # ✅ FIX: correct feature count (9)
    values = np.array([
        features.get(f, 0) for f in FEATURE_ORDER
    ]).reshape(1, -1)

    # probability of class=1 (phishing)
    proba_raw = float(model.predict_proba(values)[0][1])
    proba = proba_raw * 100.0

    base_label = int(model.predict(values)[0])

    print("🔍 FEATURES:", features)
    print("🤖 RAW PROBA:", proba)

    # ---- Heuristic overlay ----
    final_score, final_label = apply_heuristics(url, proba, base_label)

    label_text = LABELS[final_label]

    return {
        "score": round(final_score, 2),
        "label": label_text,
        "formatted": f"{label_text} ({round(final_score, 2)}%)",
        # optional debugging info (backend logs साठी use करू शकतोस)
        "raw_model_score": round(proba, 2),
        "raw_model_label": LABELS[base_label]
    }
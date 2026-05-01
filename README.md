# 🛡️ PhishTrap-X

### AI-Powered Phishing Detection & Cybersecurity Toolkit

> Detect. Analyze. Defend.
> A smart security system that identifies malicious URLs using AI, OSINT, and real-time analysis.

---

## 🚀 Overview

PhishTrap-X is a full-stack cybersecurity solution designed to detect phishing and malicious URLs using a combination of:

* 🤖 Machine Learning (XGBoost)
* 🌐 DNS & Network Intelligence
* 🔐 SSL & Security Header Analysis
* 🧠 Heuristic & Behavioral Detection
* 📸 Live Website Screenshot Capture
* 🛰️ Threat Intelligence APIs

---

## ⚡ Key Features

🔍 **URL Threat Scanner**
Analyze any URL in real-time and detect phishing attempts.

🤖 **AI-Based Detection**
Uses a trained XGBoost model with feature engineering + heuristics.

🌍 **DNS & Network Analysis**
Detects unresolved, suspicious, or masked domains.

🔐 **SSL Certificate Check**
Identifies expired or suspicious certificates.

📛 **Security Headers Inspection**
Checks for missing protections like CSP, HSTS, etc.

📸 **Live Screenshot Engine**
Captures webpage preview using Playwright (sandboxed).

🚨 **Threat Intelligence Integration**

* AbuseIPDB
* URLScan.io
* Google Safe Browsing (optional)
* VirusTotal (optional)

📊 **Risk Scoring Engine**
Generates a final threat score with risk level:

* 🟢 LOW
* 🟡 MEDIUM
* 🔴 HIGH

📱 **Android App (Jetpack Compose)**
User-friendly mobile interface for scanning URLs.

---

## 🏗️ Architecture

```text
Android App (Jetpack Compose)
        ↓
 FastAPI Backend (Python)
        ↓
 ┌────────────────────────────┐
 │  ML Model (XGBoost)        │
 │  DNS / SSL / Headers       │
 │  Screenshot Engine         │
 │  Threat APIs (OSINT)       │
 └────────────────────────────┘
        ↓
   Final Risk Score
```

---

## 🛠️ Tech Stack

**Backend**

* FastAPI
* Python (Async)
* MongoDB

**Machine Learning**

* XGBoost
* Feature Engineering (URL-based)

**Frontend**

* Android (Jetpack Compose)

**Security & OSINT**

* AbuseIPDB
* URLScan.io
* Playwright (browser automation)

---

## ▶️ Running the Project

### 🔹 Backend Setup

```bash
pip install -r requirements.txt
uvicorn main:app --reload
```

---

### 🔹 Android Emulator

```text
http://10.0.2.2:8000/
```

---

## 🔐 Environment Variables

Create a `.env` file:

```env
ABUSE_IPDB_KEY=your_key
URLSCAN_API_KEY=your_key
VT_API_KEY=your_key
GSB_API_KEY=your_key
MONGO_URI=your_mongo_uri
JWT_SECRET=your_secret
```

---

## 🧪 Sample Test Cases

Try scanning:

```
google.com
paypal-login-secure-update.com
g00gle.com
randomfake12345.xyz
```

---

## 🎯 Future Improvements

* 🧠 Deep Learning (URL embeddings)
* 🔎 Domain similarity detection (Levenshtein)
* 🧾 Report history dashboard
* 🛡️ Browser extension
* ☁️ Deployment (AWS / Docker)

---

## ⚠️ Disclaimer

This project is for **educational and research purposes only**.
Do not use it for malicious or unauthorized activities.

---

## 👩‍💻 Author

**Nisha Asabe**
Computer Science Engineer | Cybersecurity & AI Enthusiast

---

## ⭐ Support

If you like this project:

* ⭐ Star the repo
* 🍴 Fork it
* 💡 Contribute

---

> “Security is not a product, it's a process.” 🔐

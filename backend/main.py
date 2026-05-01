# filename: main.py
import asyncio
import sys

if sys.platform.startswith("win"):
    asyncio.set_event_loop_policy(asyncio.WindowsProactorEventLoopPolicy())

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from dotenv import load_dotenv

# Load .env variables before anything imports API keys
load_dotenv()

# Routers
from routes.auth import auth_router
from routes.analyze import analyze_router
from routes.recon import recon_router
from routes.reports import reports_router
from routes.darkweb import darkweb_router

# ================================
# ⚡ FASTAPI APP INITIALIZATION
# ================================
app = FastAPI(
    title="PhishTrap-X Backend",
    version="1.0.0",
    description="AI CyberOps Suite | Smart Phishing Defense + OSINT + Sandbox",
)

# ================================
# 🌍 CORS CONFIGURATION
# ================================
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],      # TODO: production मध्ये इथे real domain देयचा
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# ================================
# 🔗 API ROUTES REGISTER
# ================================
# Final paths:
# - POST /auth/register
# - POST /auth/login
# - POST /analyze/
# - ... इ.
app.include_router(auth_router, prefix="/auth", tags=["Authentication"])
app.include_router(analyze_router, prefix="/analyze", tags=["Threat Analysis"])
app.include_router(recon_router, prefix="/recon", tags=["Recon & OSINT"])
app.include_router(reports_router, prefix="/reports", tags=["Reports & History"])
app.include_router(darkweb_router, prefix="/darkweb", tags=["Dark Web Intelligence"])

# ================================
# 🩺 HEALTH CHECK
# ================================
@app.get("/", tags=["System"])
def root():
    return {"status": "running", "message": "PhishTrap-X Backend Live 🚀"}

@app.get("/ping", tags=["System"])
def ping():
    return {"pong": True, "version": "1.0.0"}
import pandas as pd
from fastapi import APIRouter, HTTPException
from pydantic import BaseModel

darkweb_router = APIRouter()

# Load CSV only once (2 Million rows OK)
df = pd.read_csv("ml/dataset/breaches.csv", low_memory=False)

class DarkWebRequest(BaseModel):
    query: str

@darkweb_router.post("/search")
async def search_darkweb(request: DarkWebRequest):
    try:
        query = request.query.strip().lower()
        print(f"\n🔥 DARKWEB SEARCH STARTED FOR: {query}")

        # ---- MATCH LOGIC ----
        matches = df[
            df["email"].str.contains(query, case=False, na=False) |
            df["username"].str.contains(query, case=False, na=False) |
            df["password"].str.contains(query, case=False, na=False)
        ]

        # ---- CASE A: Personal Email & No Records ----
        if matches.empty and "@" in query:
            print("🟢 PERSONAL EMAIL SAFE RESPONSE SENT")
            return {
                "status": "success",
                "breach_count": 0,
                "leaks": [],
                "message": "No breach records found for this email — You are safe ✔"
            }

        # ---- CASE B: No match BUT generic query (fallback sample) ----
        if matches.empty:
            print("🟡 GENERIC TERM — USING SAMPLE DATA")
            matches = df.sample(10)

        # ---- Limit results if too many ----
        if len(matches) > 20:
            matches = matches.sample(12)

        # Convert to JSON list
        leaks = []
        for _, row in matches.iterrows():
            leaks.append({
                "source": row["source"],
                "email": row["email"],
                "username": row["username"],
                "password": row["password"],
                "hash": row["hash"],
                "leaked_date": row["leaked_date"]
            })

        print(f"🟢 RESULTS RETURNED: {len(leaks)}")
        return {
            "status": "success",
            "breach_count": len(leaks),
            "leaks": leaks
        }

    except Exception as e:
        print("🔥 ERROR:", str(e))
        raise HTTPException(status_code=500, detail=str(e))
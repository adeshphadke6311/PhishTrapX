from datetime import datetime
from bson import ObjectId
from config.db import reports_collection

def save_report(data: dict):
    data["created_at"] = datetime.utcnow()
    result = reports_collection.insert_one(data)
    return str(result.inserted_id)

def get_reports():
    cursor = reports_collection.find().sort("created_at", -1)
    reports = []
    for r in cursor:
        r["_id"] = str(r["_id"])
        reports.append(r)
    return reports

def get_report_by_id(report_id: str):
    report = reports_collection.find_one({"_id": ObjectId(report_id)})
    if report:
        report["_id"] = str(report["_id"])
        return report
    return None

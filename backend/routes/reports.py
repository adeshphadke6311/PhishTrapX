from fastapi import APIRouter, HTTPException
from database.report import get_reports, get_report_by_id

reports_router = APIRouter()

@reports_router.get("/")
def list_reports():
    return get_reports()

@reports_router.get("/{report_id}")
def view_report(report_id: str):
    report = get_report_by_id(report_id)
    if not report:
        raise HTTPException(status_code=404, detail="Report not found")
    return report

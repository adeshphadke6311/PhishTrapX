# screenshot_engine.py

import base64
import asyncio

def _capture_sync(url: str):
    from playwright.sync_api import sync_playwright

    with sync_playwright() as p:
        browser = p.chromium.launch(
            headless=True,
            args=[
                "--no-sandbox",
                "--disable-setuid-sandbox",
                "--ignore-certificate-errors",
                "--disable-blink-features=AutomationControlled",
            ],
        )

        page = browser.new_page()
        page.set_viewport_size({"width": 1280, "height": 900})

        try:
            page.goto(url, timeout=30000)
            screenshot = page.screenshot(full_page=True)

            return {
                "status": "success",
                "image": base64.b64encode(screenshot).decode()
            }

        except Exception as e:
            return {
                "status": "failed",
                "error": str(e)
            }

        finally:
            browser.close()


async def capture_screenshot(url: str):
    return await asyncio.to_thread(_capture_sync, url)
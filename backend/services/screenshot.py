import base64
import asyncio
import socket


def is_valid_domain(url: str):
    try:
        domain = url.replace("https://", "").replace("http://", "").split("/")[0]
        socket.gethostbyname(domain)
        return True
    except:
        return False


def _capture_sync(url: str):
    from playwright.sync_api import sync_playwright

    if not is_valid_domain(url):
        return {
            "status": "error",
            "message": "Domain not reachable",
            "screenshot_base64": None
        }

    try:
        with sync_playwright() as p:
            browser = p.chromium.launch(
                headless=True,
                args=[
                    "--ignore-certificate-errors",
                    "--disable-web-security",
                    "--disable-blink-features=AutomationControlled",
                ]
            )

            page = browser.new_page()
            page.set_viewport_size({"width": 1280, "height": 900})

            try:
                page.goto(url, timeout=15000)
            except Exception as e:
                browser.close()
                return {
                    "status": "error",
                    "message": f"Page load failed: {str(e)}",
                    "screenshot_base64": None
                }

            try:
                screenshot_bytes = page.screenshot(full_page=True)
                browser.close()

                return {
                    "status": "success",
                    "screenshot_base64": base64.b64encode(screenshot_bytes).decode()
                }

            except Exception as e:
                browser.close()
                return {
                    "status": "error",
                    "message": f"Screenshot failed: {str(e)}",++
                    "screenshot_base64": None
                }

    except Exception as e:
        return {
            "status": "error",
            "message": f"Browser failed: {str(e)}",
            "screenshot_base64": None
        }


async def capture_screenshot(url: str):
    return await asyncio.to_thread(_capture_sync, url)
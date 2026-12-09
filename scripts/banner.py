"""Renderiza scripts/banner.html a docs/img/banner.png (uso: python scripts/banner.py)."""
from pathlib import Path

from playwright.sync_api import sync_playwright

RAIZ = Path(__file__).resolve().parent.parent
with sync_playwright() as p:
    nav = p.chromium.launch()
    pg = nav.new_page(viewport={"width": 1280, "height": 420}, device_scale_factor=1)
    pg.goto((RAIZ / "scripts" / "banner.html").as_uri())
    pg.wait_for_load_state("networkidle")
    pg.wait_for_timeout(800)
    pg.locator(".banner").screenshot(path=RAIZ / "docs" / "img" / "banner.png")
    nav.close()
print("docs/img/banner.png listo")

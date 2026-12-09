"""Saca las capturas del README desde la app desplegada.

Uso:  python scripts/capturas.py <URL_FRONTEND> <email>
      (antes: pip install playwright && python -m playwright install chromium)
Guarda los PNG en docs/img/. El email debe tener la biblioteca de scripts/demo.sh.
"""
import sys
from pathlib import Path

from playwright.sync_api import sync_playwright

URL = sys.argv[1].rstrip("/")
EMAIL = sys.argv[2]
SALIDA = Path(__file__).resolve().parent.parent / "docs" / "img"
SALIDA.mkdir(parents=True, exist_ok=True)


def entrar(pg):
    pg.goto(URL)
    pg.locator("input[type=email]").fill(EMAIL)
    pg.locator("button.boton-accion").click()
    pg.wait_for_selector("a.tarjeta", timeout=180_000)  # el backend puede estar dormido
    pg.wait_for_load_state("networkidle")


with sync_playwright() as p:
    nav = p.chromium.launch()

    # Escritorio
    pg = nav.new_page(viewport={"width": 1440, "height": 900}, device_scale_factor=1)
    pg.goto(URL)
    pg.wait_for_load_state("networkidle")
    pg.screenshot(path=SALIDA / "01-inicio.png")

    entrar(pg)
    pg.wait_for_timeout(1500)  # portadas
    pg.screenshot(path=SALIDA / "02-biblioteca.png")

    pg.locator("a.tarjeta:has(img[alt*='Hollow Knight'])").first.click()
    pg.wait_for_load_state("networkidle")
    pg.wait_for_timeout(1200)
    pg.screenshot(path=SALIDA / "03-ficha.png", full_page=True)  # incluye Guardar y Borrar

    pg.goto(URL + "/estadisticas")
    pg.wait_for_load_state("networkidle")
    pg.wait_for_timeout(1000)
    pg.screenshot(path=SALIDA / "04-estadisticas.png", full_page=True)

    pg.goto(URL + "/asistente")
    pg.locator(".chat-entrada input").fill("¿Qué me recomiendas jugar ahora y por qué?")
    pg.locator(".chat-entrada button").click()
    pg.wait_for_selector(".burbuja-asistente:not(.escribiendo) >> nth=1", timeout=120_000)
    pg.wait_for_timeout(500)
    pg.screenshot(path=SALIDA / "05-asistente.png")

    # Móvil
    mv = nav.new_page(viewport={"width": 390, "height": 844}, device_scale_factor=2, is_mobile=True, has_touch=True)
    entrar(mv)
    mv.wait_for_timeout(1500)
    mv.screenshot(path=SALIDA / "06-movil.png")

    nav.close()
    print("Capturas en", SALIDA)

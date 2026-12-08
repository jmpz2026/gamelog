"""
Herramientas del agente (HU-08). Todas son de solo lectura: hacen GET al backend
(constitución §8).

El email del jugador NO lo elige el modelo: se fija del lado del servidor al crear
las herramientas para cada pedido. Así el agente solo puede leer la biblioteca de
quien está chateando.
"""

import os

import requests
from crewai.tools import tool

BACKEND_URL = os.getenv("BACKEND_URL", "http://localhost:8080").rstrip("/")
TIMEOUT = 10


class JugadorNoEncontrado(Exception):
    pass


def _get(ruta: str, **params):
    r = requests.get(f"{BACKEND_URL}/api{ruta}", params=params, timeout=TIMEOUT)
    r.raise_for_status()
    return r.json()


def buscar_jugador(email: str) -> dict:
    """Devuelve el jugador o lanza JugadorNoEncontrado."""
    r = requests.get(f"{BACKEND_URL}/api/jugadores", params={"email": email}, timeout=TIMEOUT)
    if r.status_code == 404:
        raise JugadorNoEncontrado(email)
    r.raise_for_status()
    return r.json()


def _linea_juego(j: dict) -> str:
    partes = [f"{j['titulo']} ({j['plataforma']}, {j['genero']})", f"estado={j['estado']}", f"horas={j['horasJugadas']}"]
    if j.get("puntuacion") is not None:
        partes.append(f"puntuacion={j['puntuacion']}/10")
    if j.get("resena"):
        partes.append(f"reseña=\"{j['resena']}\"")
    return " | ".join(partes)


def crear_herramientas(jugador_id: int) -> list:
    """Crea las 3 herramientas ligadas al jugador que está chateando."""

    @tool("ver_backlog")
    def ver_backlog(estado: str = "") -> str:
        """Lista los juegos de la biblioteca del jugador.
        'estado' es opcional y filtra por: PENDIENTE, JUGANDO, TERMINADO o ABANDONADO.
        Déjalo vacío para ver todos los juegos."""
        estado = (estado or "").strip().upper()
        validos = {"PENDIENTE", "JUGANDO", "TERMINADO", "ABANDONADO"}
        if estado and estado not in validos:
            return f"Estado '{estado}' inválido. Usa uno de: {', '.join(sorted(validos))}, o vacío."
        params = {"estado": estado} if estado else {}
        juegos = _get(f"/jugadores/{jugador_id}/juegos", **params)
        if not juegos:
            return "No hay juegos" + (f" con estado {estado}." if estado else " en la biblioteca.")
        return f"{len(juegos)} juego(s):\n" + "\n".join("- " + _linea_juego(j) for j in juegos)

    @tool("estadisticas_jugador")
    def estadisticas_jugador() -> str:
        """Devuelve el resumen del jugador: total de juegos, cantidad por estado, horas totales,
        horas por género, sus 3 juegos mejor puntuados y los logros desbloqueados."""
        e = _get(f"/jugadores/{jugador_id}/estadisticas")
        por_estado = ", ".join(f"{k}={v}" for k, v in e["porEstado"].items())
        generos = ", ".join(f"{g['genero']}={g['horas']}h" for g in e["horasPorGenero"]) or "sin datos"
        top = ", ".join(f"{j['titulo']} ({j['puntuacion']}/10)" for j in e["topPuntuados"]) or "sin puntuaciones"
        logros = ", ".join(l["nombre"] for l in e["logros"] if l["desbloqueado"]) or "ninguno"
        return (
            f"Total de juegos: {e['totalJuegos']}\n"
            f"Por estado: {por_estado}\n"
            f"Horas totales: {e['horasTotales']}\n"
            f"Horas por género: {generos}\n"
            f"Mejor puntuados: {top}\n"
            f"Logros desbloqueados: {logros}"
        )

    @tool("buscar_juego")
    def buscar_juego(titulo: str) -> str:
        """Busca juegos de la biblioteca por parte del título y devuelve su detalle,
        incluida la reseña y la puntuación que el jugador escribió."""
        juegos = _get(f"/jugadores/{jugador_id}/juegos/buscar", titulo=titulo)
        if not juegos:
            return f"No hay ningún juego que contenga '{titulo}' en la biblioteca."
        lineas = []
        for j in juegos:
            fechas = []
            if j.get("fechaInicio"):
                fechas.append(f"empezado {j['fechaInicio']}")
            if j.get("fechaFin"):
                fechas.append(f"terminado/dejado {j['fechaFin']}")
            lineas.append("- " + _linea_juego(j) + (f" | {', '.join(fechas)}" if fechas else ""))
        return "\n".join(lineas)

    return [ver_backlog, estadisticas_jugador, buscar_juego]

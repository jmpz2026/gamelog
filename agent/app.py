"""
Agente IA de GameLog (HU-08): CrewAI + FastAPI.

POST /chat  {"email": "...", "mensaje": "..."}  ->  {"respuesta": "..."}
GET  /health

Correr en local:
    venv\\Scripts\\activate
    uvicorn app:app --reload --port 8000
"""

import logging
import os

from dotenv import load_dotenv

load_dotenv()
os.environ.setdefault("CREWAI_DISABLE_TELEMETRY", "true")
os.environ.setdefault("OTEL_SDK_DISABLED", "true")

import requests  # noqa: E402
from crewai import LLM, Agent, Crew, Process, Task  # noqa: E402
from fastapi import FastAPI, HTTPException  # noqa: E402
from fastapi.middleware.cors import CORSMiddleware  # noqa: E402
from pydantic import BaseModel, Field  # noqa: E402

from herramientas import JugadorNoEncontrado, buscar_jugador, crear_herramientas  # noqa: E402

log = logging.getLogger("gamelog.agente")
logging.basicConfig(level=logging.INFO)

# Gemini free tier (constitución §5). LiteLLM/CrewAI leen GEMINI_API_KEY del entorno.
MODELO = os.getenv("LLM_MODEL", "gemini/gemini-2.5-flash")
llm = LLM(model=MODELO, temperature=0.3)

app = FastAPI(title="GameLog - Asistente gamer")
app.add_middleware(
    CORSMiddleware,
    allow_origins=[o.strip() for o in os.getenv("CORS_ORIGINS", "http://localhost:5173").split(",") if o.strip()],
    allow_methods=["GET", "POST"],
    allow_headers=["*"],
)


class Pregunta(BaseModel):
    email: str = Field(min_length=3, max_length=120)
    mensaje: str = Field(min_length=1, max_length=500)


class Respuesta(BaseModel):
    respuesta: str


def responder(jugador: dict, mensaje: str) -> str:
    asistente = Agent(
        role="Asistente gamer de GameLog",
        goal="Responder preguntas sobre la biblioteca de juegos del jugador usando solo datos reales",
        backstory=(
            "Eres un asistente amable y experto en videojuegos. Conoces la biblioteca del jugador "
            "solo a través de tus herramientas: ver_backlog, estadisticas_jugador y buscar_juego. "
            "Nunca inventas juegos, horas ni opiniones. Si las herramientas no tienen el dato, lo dices. "
            "No puedes modificar la biblioteca."
        ),
        llm=llm,
        tools=crear_herramientas(jugador["id"]),
        allow_delegation=False,
        max_iter=5,
        verbose=False,
    )
    tarea = Task(
        description=(
            f"El jugador {jugador['nombre']} pregunta: \"{mensaje}\"\n"
            "Usa las herramientas necesarias para responder con datos de su biblioteca. "
            "Si pide una recomendación, elige entre sus juegos PENDIENTES o JUGANDO y explica por qué "
            "(género que más juega, puntuaciones que dio). Responde en español, en tono cercano, "
            "hablándole al jugador de tú en segunda persona (\"llevas\", \"terminaste\", \"tu reseña\"). "
            "Nunca hables en primera persona como si tú hubieras jugado o escrito sus reseñas."
        ),
        expected_output="Una respuesta breve (máximo 120 palabras) en español, basada solo en los datos obtenidos.",
        agent=asistente,
    )
    crew = Crew(agents=[asistente], tasks=[tarea], process=Process.sequential, verbose=False)
    return str(crew.kickoff()).strip()


@app.get("/health")
def health():
    return {"estado": "ok", "modelo": MODELO}


@app.post("/chat", response_model=Respuesta)
def chat(p: Pregunta):
    # Endpoint síncrono: FastAPI lo corre en un hilo aparte y no bloquea el servidor.
    try:
        jugador = buscar_jugador(p.email.strip().lower())
    except JugadorNoEncontrado:
        raise HTTPException(status_code=404, detail="No hay ningún jugador con ese email")
    except requests.RequestException as e:
        log.warning("Backend no disponible: %s", e)
        raise HTTPException(status_code=502, detail="El backend no responde")

    try:
        return Respuesta(respuesta=responder(jugador, p.mensaje.strip()))
    except Exception as e:  # cuota del free tier, red, etc.
        log.exception("Fallo del agente")
        texto = str(e).lower()
        if "429" in texto or "quota" in texto or "rate" in texto:
            raise HTTPException(status_code=503, detail="El asistente está saturado, intenta en un minuto")
        raise HTTPException(status_code=500, detail="El asistente tuvo un problema, intenta de nuevo")

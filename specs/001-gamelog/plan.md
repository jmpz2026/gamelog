# Plan técnico 001 — GameLog

Describe CÓMO se implementa `spec.md`. Respeta `../constitution.md`.

## Arquitectura

```
 Navegador
    │
    ▼
 Frontend React + Vite ──────────────► Agente IA (CrewAI + FastAPI)  ── Render
 (Vercel)          │                         │  herramientas GET
                   │ REST/JSON               ▼
                   └───────────────► Backend Spring Boot 3  ── Render
                                       │            │ POST /notify (asíncrono)
                                       ▼            ▼
                                  PostgreSQL     Worker Cloudflare ──► API de Brevo ──► correo
                                  (Render)       (gamelog-notify)
```

## Tecnologías
| Pieza | Tecnología | Despliegue (CLI) |
|---|---|---|
| Frontend | React 18 + Vite, CSS propio | `vercel --prod` |
| Backend | Java 21, Spring Boot 3 (Web, Data JPA, Validation), Maven | `render services create --runtime docker --plan free` (Dockerfile) |
| Base de datos | PostgreSQL 16 | `render postgres create --plan free` |
| Notificaciones | Cloudflare Worker (TypeScript) + Brevo API | `wrangler deploy` |
| Agente IA | Python 3.12, CrewAI, FastAPI, Gemini `gemini/gemini-2.5-flash` | `render services create --runtime docker --plan free` (Dockerfile) |

## Modelo de datos

```
jugador                         juego
───────────────────             ───────────────────────────────
id          BIGSERIAL PK        id            BIGSERIAL PK
nombre      VARCHAR(50)         jugador_id    BIGINT FK → jugador.id (ON DELETE CASCADE)
email       VARCHAR(120) UNIQUE titulo        VARCHAR(120)
creado_en   TIMESTAMP           plataforma    VARCHAR(40)
                                genero        VARCHAR(40)
                                estado        VARCHAR(12)  (PENDIENTE|JUGANDO|TERMINADO|ABANDONADO)
                                horas_jugadas INT ≥ 0
                                puntuacion    INT 1..10 NULL
                                resena        VARCHAR(1000) NULL
                                portada_url   VARCHAR(500) NULL
                                fecha_inicio  DATE NULL
                                fecha_fin     DATE NULL
                                UNIQUE (jugador_id, titulo, plataforma)
```
El esquema lo crea Hibernate (`ddl-auto=update`). Alcanza para el alcance del proyecto.

## Contrato de la API REST (backend)
Base: `/api`. JSON. Errores: `{ "error": "mensaje" }` con 400 (validación), 404 (no existe), 409 (duplicado).

| Método | Ruta | Cuerpo / query | Respuesta | HU |
|---|---|---|---|---|
| POST | `/jugadores` | `{nombre, email}` | 201 `Jugador` | 01 |
| GET | `/jugadores?email=` | — | 200 `Jugador` / 404 | 02 |
| GET | `/jugadores/{id}/juegos` | `?estado=&genero=` | 200 `Juego[]` | 04 |
| POST | `/jugadores/{id}/juegos` | `JuegoRequest` | 201 `Juego` | 03 |
| GET | `/juegos/{id}` | — | 200 `Juego` | 05 |
| PUT | `/juegos/{id}` | `JuegoRequest` | 200 `Juego` | 05, 06 |
| DELETE | `/juegos/{id}` | — | 204 | 05 |
| GET | `/jugadores/{id}/estadisticas` | — | 200 `Estadisticas` | 07 |
| GET | `/jugadores/{id}/juegos/buscar` | `?titulo=` | 200 `Juego[]` | 08 |

```
Jugador        { id, nombre, email, creadoEn }
JuegoRequest   { titulo, plataforma, genero, estado?, horasJugadas?, puntuacion?, resena?, portadaUrl? }
Juego          { id, titulo, plataforma, genero, estado, horasJugadas, puntuacion, resena, portadaUrl, fechaInicio, fechaFin }
Estadisticas   { totalJuegos, porEstado{ESTADO: n}, horasTotales,
                 horasPorGenero[{genero, horas}], topPuntuados[Juego x3], logros[{nombre, descripcion, desbloqueado}] }
```

Paquetes: `controller`, `service`, `repository`, `model`, `dto`, `notify`, `config`, `exception`.

## Contrato del Worker de notificaciones
`POST https://gamelog-notify.<cuenta>.workers.dev/notify`, header `X-Notify-Secret: <secreto compartido>`.

```json
{ "tipo": "BIENVENIDA" | "JUEGO_TERMINADO",
  "para": "email@dominio", "nombre": "Ana",
  "datos": { "titulo": "...", "horas": 40, "puntuacion": 9 } }
```
Respuestas: 202 enviado · 400 cuerpo inválido · 401 secreto incorrecto · 502 falló Brevo.
El backend lo llama con `@Async`; un error solo se registra en el log (constitución §7).

## Agente IA
- `POST /chat { email, mensaje }` → `{ respuesta }` · `GET /health`.
- Un `Agent` ("Asistente gamer"), un `Task` por mensaje, `Crew` secuencial, `max_iter` bajo.
- Herramientas (`@tool`, solo GET al backend; constitución §8):
  1. `ver_backlog(estado)` → `GET /jugadores/{id}/juegos?estado=`
  2. `estadisticas_jugador()` → `GET /jugadores/{id}/estadisticas`
  3. `buscar_juego(titulo)` → `GET /jugadores/{id}/juegos/buscar?titulo=`
- El `/chat` resuelve el jugador con `GET /jugadores?email=` y crea las herramientas ligadas a ese `id`.
  El modelo nunca elige el email: solo puede leer la biblioteca de quien chatea (enmienda 2026-12-08).

## Frontend
Rutas: `/entrar`, `/biblioteca`, `/juego/nuevo`, `/juego/:id`, `/estadisticas`, `/asistente`.
Sesión: el `Jugador` se guarda en `localStorage`. URLs por `VITE_API_URL` y `VITE_AGENT_URL`.
Estilo (RNF-02): fondo `#171a21`→`#1b2838`, paneles `#2a475e`, texto `#c7d5e0`, acento `#66c0f4`,
botón de acción verde `#5c7e10`→`#a4d007`; pestañas superiores en mayúsculas; grilla de portadas verticales.

## Variables de entorno
| Pieza | Variables |
|---|---|
| Backend | `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `NOTIFY_URL`, `NOTIFY_SECRET`, `CORS_ORIGINS` |
| Worker | `BREVO_API_KEY`, `NOTIFY_SECRET`, `REMITENTE_EMAIL`, `REMITENTE_NOMBRE` |
| Agente | `GEMINI_API_KEY`, `BACKEND_URL`, `CORS_ORIGINS` |
| Frontend | `VITE_API_URL`, `VITE_AGENT_URL` |

## Pruebas
- Backend: tests de servicio con JUnit 5 (reglas de estado y fechas, duplicados, estadísticas).
- Worker: `curl` con secreto correcto e incorrecto.
- Agente: 3 preguntas de ejemplo de HU-08 contra el backend local.
- Punta a punta en producción: el recorrido de HU-01 a HU-08.

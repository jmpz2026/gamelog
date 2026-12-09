# Tareas 001 — GameLog

Derivadas de `plan.md`. Cada commit cita su tarea. `[P]` = puede hacerse en paralelo con otras `[P]`.
Responsable: **A** = backend, BD y worker · **B** = frontend y agente.

## Fase 0 — Especificación
- [x] T01 Constitución, spec, plan y tareas (A+B)

## Fase 1 — Backend (A)
- [x] T02 Proyecto Spring Boot 3 (Java 21, Maven), `application.yml` con variables de entorno, Dockerfile
- [x] T03 Entidades `Jugador` y `Juego`, enum `Estado`, repositorios JPA
- [x] T04 DTOs con Bean Validation y `GlobalExceptionHandler` (400/404/409)
- [x] T05 Jugadores: registrar y buscar por email (HU-01, HU-02)
- [x] T06 Juegos: CRUD, filtros, fechas automáticas, unicidad título+plataforma (HU-03, HU-04, HU-05)
- [x] T07 Estadísticas y logros (HU-07)
- [x] T08 Búsqueda por título (HU-08)
- [x] T09 `NotificacionClient` asíncrono: bienvenida y juego terminado (HU-01 CA3, HU-06)
- [x] T10 CORS configurable
- [x] T11 Tests de servicio (estados y fechas, duplicados, estadísticas)

## Fase 2 — Worker de notificaciones (A) [P]
- [x] T12 Proyecto Wrangler `gamelog-notify` (TypeScript)
- [x] T13 `POST /notify`: validar secreto y cuerpo, plantillas HTML, llamada a Brevo
- [x] T14 Prueba con `wrangler dev` + `curl`

## Fase 3 — Frontend (B) [P]
- [x] T15 Proyecto Vite + React + router, cliente de API, sesión en `localStorage`
- [x] T16 Tema visual (RNF-02): paleta, barra superior con pestañas, tipografía
- [x] T17 Entrar / registrarse (HU-01, HU-02)
- [x] T18 Biblioteca: lista lateral por estado + grilla de portadas + filtros (HU-04)
- [x] T19 Formulario de juego: crear, editar, borrar (HU-03, HU-05)
- [x] T20 Estadísticas con barras y logros (HU-07)
- [x] T21 Asistente: panel de chat (HU-08)

## Fase 4 — Agente IA (B) [P]
- [x] T22 Proyecto Python (venv, `requirements.txt`, `.env.example`, Dockerfile)
- [x] T23 Herramientas `ver_backlog`, `estadisticas_jugador`, `buscar_juego`
- [x] T24 Agente + `POST /chat` + `GET /health` con FastAPI y CORS
- [x] T25 Prueba de las 3 preguntas de HU-08 CA1

## Fase 5 — Despliegue por CLI (A+B)
Railway se cambió por Render (la prueba gratis de Railway venció; Render tiene capa gratis).
- [x] T26 Render: PostgreSQL gratis y servicio backend (Docker), variables
- [x] T27 Cloudflare: secretos y `wrangler deploy`
- [x] T28 Render: servicio agente (Docker), variables
- [x] T29 Vercel: variables y `vercel --prod`; agregar el dominio a `CORS_ORIGINS`
- [ ] T30 Prueba punta a punta en producción (HU-01 a HU-08)

## Fase 6 — Entrega
- [ ] T31 README: arquitectura, URLs, cómo correr en local, comandos de despliegue
- [ ] T32 Presentación y ensayo de la demo

<p align="center">
  <img src="docs/img/banner.png" alt="GameLog: tu backlog gamer personal" width="100%" />
</p>

<p align="center">
  <a href="https://gamelog-blue.vercel.app"><img alt="Demo en vivo" src="https://img.shields.io/badge/demo-en%20vivo-66c0f4?style=for-the-badge&logo=vercel&logoColor=white&labelColor=171a21" /></a>
  <img alt="Java 21" src="https://img.shields.io/badge/Java-21-66c0f4?style=for-the-badge&logo=openjdk&logoColor=white&labelColor=171a21" />
  <img alt="Spring Boot 3.5" src="https://img.shields.io/badge/Spring%20Boot-3.5-a4d007?style=for-the-badge&logo=springboot&logoColor=white&labelColor=171a21" />
  <img alt="React 18" src="https://img.shields.io/badge/React-18-66c0f4?style=for-the-badge&logo=react&logoColor=white&labelColor=171a21" />
  <img alt="CrewAI + Gemini" src="https://img.shields.io/badge/CrewAI-Gemini-a4d007?style=for-the-badge&logo=googlegemini&logoColor=white&labelColor=171a21" />
  <img alt="Cloudflare Workers" src="https://img.shields.io/badge/Cloudflare-Worker-f38020?style=for-the-badge&logo=cloudflare&logoColor=white&labelColor=171a21" />
</p>

<p align="center">
  <b>Lleva la cuenta de lo que juegas, lo que terminaste y lo que sigue.</b><br />
  Con correos automáticos y un asistente con IA que conoce tu biblioteca.
</p>

---

## Índice

- [Qué es](#qué-es)
- [Capturas](#capturas)
- [Arquitectura](#arquitectura)
- [Tecnologías](#tecnologías)
- [Desarrollo guiado por especificaciones (SDD)](#desarrollo-guiado-por-especificaciones-sdd)
- [API REST](#api-rest)
- [El asistente con IA](#el-asistente-con-ia)
- [Correos de notificación](#correos-de-notificación)
- [Correr en local](#correr-en-local)
- [Despliegue por CLI](#despliegue-por-cli)
- [Estructura del repositorio](#estructura-del-repositorio)
- [Limitaciones conocidas](#limitaciones-conocidas)

## Qué es

**GameLog** es un backlog gamer personal con el aspecto de la biblioteca de Steam.

- 🛒 **Catálogo** de 32 juegos con su carátula de Steam: buscas, filtras por género y lo agregas a tu biblioteca.
- 📚 **Biblioteca** con portadas, filtrada por estado: *Pendiente*, *Jugando*, *Terminado* y *Abandonado*.
- ✏️ **Ficha de cada juego**: título, plataforma, género y año vienen del catálogo y no se editan; tú registras estado, horas, puntuación del 1 al 10, reseña y portada propia.
- 📊 **Estadísticas**: horas totales, horas por género, mejores puntuados y logros.
- ✉️ **Correos automáticos** al registrarte y cada vez que terminas un juego.
- 🤖 **Asistente con IA** (CrewAI + Gemini) que responde con tus datos reales: cuántas horas llevas, qué terminaste y qué te conviene empezar.

| Servicio | URL |
|---|---|
| Aplicación web | https://gamelog-blue.vercel.app |
| API REST | https://gamelog-backend-z49x.onrender.com/api |
| Agente IA | https://gamelog-agente.onrender.com/health |
| Worker de correos | https://gamelog-notify.dbrlauncher.workers.dev |

> El backend y el agente están en la capa gratuita de Render y se duermen tras 15 minutos sin uso.
> La primera petición puede tardar hasta 2 minutos en despertarlos.

## Capturas

<table>
  <tr>
    <td colspan="2"><img src="docs/img/02-biblioteca.png" alt="Biblioteca con portadas y filtros por estado" /></td>
  </tr>
  <tr>
    <td align="center" colspan="2"><sub><b>Biblioteca:</b> portadas, contadores por estado y búsqueda.</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/img/03-ficha.png" alt="Ficha de Hollow Knight con datos y formulario de edición" /></td>
    <td width="50%"><img src="docs/img/04-estadisticas.png" alt="Estadísticas: horas por género, mejores puntuados y logros" /></td>
  </tr>
  <tr>
    <td align="center"><sub><b>Ficha del juego:</b> datos, reseña y edición.</sub></td>
    <td align="center"><sub><b>Estadísticas:</b> horas por género y logros.</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/img/05-asistente.png" alt="Chat con el asistente de IA recomendando un juego" /></td>
    <td width="50%"><img src="docs/img/01-inicio.png" alt="Pantalla de entrada y registro" /></td>
  </tr>
  <tr>
    <td align="center"><sub><b>Asistente IA:</b> responde con los datos de tu biblioteca.</sub></td>
    <td align="center"><sub><b>Entrada:</b> registro con nombre y email.</sub></td>
  </tr>
</table>

<p align="center">
  <img src="docs/img/06-movil.png" alt="Biblioteca en el móvil" width="300" /><br />
  <sub><b>Móvil:</b> la misma app, adaptada a 390 px.</sub>
</p>

## Arquitectura

Cinco piezas, cada una en la plataforma que mejor le va y todas desplegadas por CLI.

```mermaid
flowchart LR
    U([👤 Jugador]) --> F

    subgraph Vercel
        F[Frontend<br/>React + Vite]
    end

    subgraph Render
        B[Backend<br/>Spring Boot 3]
        A[Agente IA<br/>CrewAI + FastAPI]
        DB[(PostgreSQL 16)]
    end

    subgraph Cloudflare
        W[Worker<br/>gamelog-notify]
    end

    F -- REST/JSON --> B
    F -- POST /chat --> A
    A -- 3 herramientas GET --> B
    A -. LLM .-> G[Google Gemini<br/>2.5 Flash]
    B --> DB
    B -- POST /notify<br/>asíncrono --> W
    W -- API --> M[Brevo] --> E([✉️ Correo])
```

**Flujo al terminar un juego:** el frontend hace `PUT /api/juegos/{id}` con estado `TERMINADO`.
El backend guarda y responde enseguida. En segundo plano llama al Worker con un secreto compartido
(`X-Notify-Secret`), y el Worker arma el correo HTML y lo envía con la API de Brevo.

## Tecnologías

| Pieza | Tecnología | Plataforma |
|---|---|---|
| Frontend | React 18, Vite 6, React Router 6, CSS propio (sin framework) | Vercel |
| Backend | Java 21, Spring Boot 3.5 (Web, Data JPA, Validation), Maven | Render (Docker) |
| Base de datos | PostgreSQL 16 | Render |
| Agente IA | Python 3.12, CrewAI 1.15, FastAPI, Gemini `gemini-2.5-flash` | Render (Docker) |
| Notificaciones | Cloudflare Worker en TypeScript + API de Brevo | Cloudflare |
| Pruebas | JUnit 5 + Mockito (10 tests de servicio) | — |

## Desarrollo guiado por especificaciones (SDD)

El proyecto se escribió primero como especificación y después como código. El primer commit solo contiene las specs.

| Documento | Qué contiene |
|---|---|
| [`specs/constitution.md`](specs/constitution.md) | Principios que no se negocian: API REST, validación, cero secretos en git, IA gratuita y despliegue por CLI. |
| [`specs/001-gamelog/spec.md`](specs/001-gamelog/spec.md) | **Qué** hace: 8 historias de usuario (HU-01 a HU-08) con criterios de aceptación, sin hablar de tecnología. |
| [`specs/001-gamelog/plan.md`](specs/001-gamelog/plan.md) | **Cómo**: arquitectura, modelo de datos y contratos de la API. |
| [`specs/001-gamelog/tasks.md`](specs/001-gamelog/tasks.md) | Tareas numeradas (T01-T32). Cada commit cita su tarea, por ejemplo `T02-T11`. |
| [`specs/002-catalogo/`](specs/002-catalogo/spec.md) | Segunda spec: catálogo predefinido (HU-09 y HU-10, HU-03 y HU-05 reescritas) con su plan y tareas T33-T42. |

Historias de usuario: registrarse, entrar, ver el catálogo, agregar un juego desde el catálogo, ver la biblioteca, editar tu progreso y borrar,
recibir un correo al terminar un juego, ver estadísticas y preguntar al asistente.

## API REST

Base: `/api`. Todas las respuestas son JSON. Los errores devuelven `{"error": "mensaje"}` con 400, 404 o 409.

| Método | Ruta | Descripción | HU |
|---|---|---|---|
| `GET` | `/catalogo?q=&genero=` | Catálogo de juegos fijos, con búsqueda y filtro | 09 |
| `GET` | `/catalogo/{id}` | Un juego del catálogo | 09 |
| `POST` | `/jugadores` | Registro (`{nombre, email}`) y correo de bienvenida | 01 |
| `GET` | `/jugadores?email=` | Entrar con el email | 02 |
| `GET` | `/jugadores/{id}/juegos?estado=&genero=` | Biblioteca, con filtros | 04 |
| `POST` | `/jugadores/{id}/juegos` | Agregar desde el catálogo (`{catalogoId, estado?, horasJugadas?}`); 409 si ya está | 03, 10 |
| `GET` | `/juegos/{id}` | Detalle de un juego | 05 |
| `PUT` | `/juegos/{id}` | Editar estado, horas, puntuación, reseña y portada; título, plataforma y género se ignoran. Si pasa a `TERMINADO` envía un correo | 05, 06 |
| `DELETE` | `/juegos/{id}` | Borrar | 05 |
| `GET` | `/jugadores/{id}/estadisticas` | Horas, géneros, mejores puntuados y logros | 07 |
| `GET` | `/jugadores/{id}/juegos/buscar?titulo=` | Búsqueda por título | 08 |

<details>
<summary>Ejemplo con curl</summary>

```bash
API=https://gamelog-backend-z49x.onrender.com/api

curl -X POST $API/jugadores -H 'Content-Type: application/json' \
     -d '{"nombre":"Ana","email":"ana@correo.com"}'

curl -X POST $API/jugadores/1/juegos -H 'Content-Type: application/json' \
     -d '{"catalogoId":1,"estado":"JUGANDO","horasJugadas":12}'

curl "$API/catalogo?genero=RPG"

curl $API/jugadores/1/estadisticas
```
</details>

## El asistente con IA

Un agente de **CrewAI** con el modelo **Gemini 2.5 Flash** (capa gratuita de Google AI Studio), servido con FastAPI.

| Herramienta | Qué consulta |
|---|---|
| `ver_backlog` | Los juegos del jugador, filtrados por estado |
| `estadisticas_jugador` | Horas totales, horas por género y terminados |
| `buscar_juego` | El detalle y la reseña de un juego por título |

- **Solo lee.** Las herramientas hacen `GET` al backend y el agente no puede modificar la biblioteca.
- **Ligado al jugador.** Las herramientas se crean en el servidor para el jugador que pregunta, así que no reciben un email y no pueden consultar a otro jugador.
- **No inventa.** Si un dato no está en las herramientas, lo dice.

```bash
curl -X POST https://gamelog-agente.onrender.com/chat -H 'Content-Type: application/json' \
     -d '{"email":"ana@correo.com","mensaje":"¿Qué me recomiendas empezar?"}'
```

## Correos de notificación

El Worker [`notify-worker`](notify-worker) recibe `POST /notify` con `{tipo, para, nombre, datos}`:

- `BIENVENIDA`: al registrarse.
- `JUEGO_TERMINADO`: al marcar un juego como terminado, con las horas y la puntuación.

Sin el header `X-Notify-Secret` correcto, el Worker responde `401`. La key de Brevo vive solo como secreto del Worker.

## Correr en local

Requisitos: JDK 21, Maven, Node 22, Python 3.12+ y Docker.

```bash
# 1. Base de datos
cd backend && docker compose up -d

# 2. Backend (http://localhost:8080)
mvn spring-boot:run

# 3. Agente (http://localhost:8000). Copia .env.example a .env y pon tu GEMINI_API_KEY
cd ../agent
python -m venv venv && source venv/Scripts/activate   # en Linux/macOS: venv/bin/activate
pip install -r requirements.txt
uvicorn app:app --port 8000

# 4. Frontend (http://localhost:5173)
cd ../frontend && npm install && npm run dev
```

Pruebas del backend: `cd backend && mvn test`.

Sin `NOTIFY_URL`, el backend no envía correos y solo deja una línea en el log. Para probar el Worker en local:
`cd notify-worker && npx wrangler dev` (con `.dev.vars` a partir de `.dev.vars.example`).

**Datos de demostración.** El script [`scripts/demo.sh`](scripts/demo.sh) carga 12 juegos con portada. Es idempotente.

```bash
./scripts/demo.sh http://localhost:8080 tu@correo.com "Tu nombre"
```

Las capturas de este README se generan con [`scripts/capturas.py`](scripts/capturas.py) y [`scripts/banner.py`](scripts/banner.py), usando Playwright.

## Despliegue por CLI

Todo se despliega desde la terminal, sin usar el panel web de ninguna plataforma.

<details open>
<summary><b>Cloudflare: Worker de correos</b></summary>

```bash
cd notify-worker
npx wrangler login
npx wrangler deploy
npx wrangler secret put BREVO_API_KEY
npx wrangler secret put REMITENTE_EMAIL
npx wrangler secret put NOTIFY_SECRET
```
</details>

<details open>
<summary><b>Render: PostgreSQL, backend y agente</b></summary>

```bash
render login
render workspace set <WORKSPACE_ID>

render postgres create --name gamelog-db --database-name gamelog --database-user gamelog \
  --plan free --region virginia --version 16 --confirm

render services create --name gamelog-backend --type web_service --runtime docker \
  --repo https://github.com/jmpz2026/gamelog --branch main --root-directory backend \
  --region virginia --plan free \
  --env-var "SPRING_DATASOURCE_URL=jdbc:postgresql://<host-interno>:5432/<bd>" \
  --env-var "SPRING_DATASOURCE_USERNAME=gamelog" --env-var "SPRING_DATASOURCE_PASSWORD=<clave>" \
  --env-var "NOTIFY_URL=https://gamelog-notify.<cuenta>.workers.dev/notify" \
  --env-var "NOTIFY_SECRET=<secreto>" --env-var "CORS_ORIGINS=https://gamelog-blue.vercel.app" --confirm

MSYS_NO_PATHCONV=1 render services create --name gamelog-agente --type web_service --runtime docker \
  --repo https://github.com/jmpz2026/gamelog --branch main --root-directory agent \
  --region virginia --plan free --health-check-path /health \
  --env-var "GEMINI_API_KEY=<key>" --env-var "BACKEND_URL=https://gamelog-backend-z49x.onrender.com" \
  --env-var "CORS_ORIGINS=https://gamelog-blue.vercel.app" --confirm

# Desplegar una versión nueva
render deploys create <SERVICE_ID> --commit <sha> --confirm
```

En Git Bash de Windows, `MSYS_NO_PATHCONV=1` evita que `/health` se convierta en una ruta de Windows.
</details>

<details open>
<summary><b>Vercel: frontend</b></summary>

```bash
cd frontend
vercel link --yes --project gamelog
vercel env add VITE_API_URL production     # https://gamelog-backend-z49x.onrender.com
vercel env add VITE_AGENT_URL production   # https://gamelog-agente.onrender.com
vercel --prod
```
</details>

### Variables de entorno

| Servicio | Variable | Para qué |
|---|---|---|
| Backend | `SPRING_DATASOURCE_URL`, `_USERNAME`, `_PASSWORD` | Conexión a PostgreSQL |
| Backend | `NOTIFY_URL`, `NOTIFY_SECRET` | Llamar al Worker de correos |
| Backend y agente | `CORS_ORIGINS` | Orígenes permitidos, separados por coma |
| Agente | `GEMINI_API_KEY`, `BACKEND_URL` | LLM y API que consultan las herramientas |
| Worker | `BREVO_API_KEY`, `REMITENTE_EMAIL`, `NOTIFY_SECRET` | Envío de correos (secretos de Wrangler) |
| Frontend | `VITE_API_URL`, `VITE_AGENT_URL` | URLs del backend y del agente |

Ningún secreto está en el repositorio. Cada carpeta tiene su `.env.example`.

## Estructura del repositorio

```
gamelog/
├── specs/            Especificaciones SDD (constitución, spec, plan y tareas)
├── backend/          API REST en Spring Boot 3 + Dockerfile + docker-compose de Postgres
├── agent/            Agente CrewAI + FastAPI + Dockerfile
├── notify-worker/    Worker de Cloudflare que envía correos con Brevo
├── frontend/         React + Vite (Vercel)
├── scripts/          Datos de demostración, capturas y banner
└── docs/img/         Imágenes de este README
```

## Limitaciones conocidas

- **Sin contraseña:** se entra solo con el email. Es una decisión de alcance para el proyecto del trimestre, no apta para datos reales.
- **Capa gratuita:** los servicios de Render se duermen sin uso, y la base gratuita de Render caduca a los 30 días.
- **Correos:** pueden llegar a la carpeta de spam, porque el remitente no tiene dominio propio.

## Autoría y créditos

Proyecto final del trimestre, hecho en pareja. Repositorio: [@jmpz2026](https://github.com/jmpz2026).

Las portadas de los juegos de la demo son arte de sus editores, servido desde la CDN de Steam.
Se usan solo como ilustración en este proyecto académico.

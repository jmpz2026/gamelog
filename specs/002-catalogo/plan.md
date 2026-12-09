# Plan técnico 002 — Catálogo predefinido

Deriva de `spec.md`. Solo describe lo que cambia respecto a `specs/001-gamelog/plan.md`.

## Modelo de datos

```
catalogo_juego                        biblioteca  (reemplaza a la tabla juego)
──────────────────────────────        ─────────────────────────────────────────
id          BIGSERIAL PK              id            BIGSERIAL PK
titulo      VARCHAR(120) UNIQUE       jugador_id    BIGINT FK → jugador.id (ON DELETE CASCADE)
plataforma  VARCHAR(60)               catalogo_id   BIGINT FK → catalogo_juego.id
genero      VARCHAR(40)               estado        VARCHAR(12)
anio        INT                       horas_jugadas INT ≥ 0
portada_url VARCHAR(500)              puntuacion    INT 1..10 NULL
                                      resena        VARCHAR(1000) NULL
                                      portada_url   VARCHAR(500) NULL  (portada propia)
                                      fecha_inicio  DATE NULL
                                      fecha_fin     DATE NULL
                                      UNIQUE (jugador_id, catalogo_id)
```

- `plataforma` del catálogo guarda las plataformas donde salió el juego, p. ej. `PC / Switch / PS4`.
- La tabla vieja `juego` queda sin uso. Hibernate (`ddl-auto=update`) crea las dos tablas nuevas.
- `CatalogoSeeder` (`CommandLineRunner`) carga 32 juegos si `catalogo_juego` está vacía.
  Las portadas son URLs de la CDN de Steam (`/steam/apps/<appid>/library_600x900.jpg`):
  se enlazan, no se copian al repositorio.

## Contrato de la API REST

| Método | Ruta | Cuerpo / query | Respuesta | HU |
|---|---|---|---|---|
| GET | `/catalogo` | `?q=&genero=` | 200 `CatalogoJuego[]` | 09 |
| GET | `/catalogo/{id}` | — | 200 `CatalogoJuego` / 404 | 09 |
| POST | `/jugadores/{id}/juegos` | `AgregarJuegoRequest` | 201 `Juego` / 404 / 409 | 03 |
| PUT | `/juegos/{id}` | `JuegoUpdateRequest` | 200 `Juego` | 05, 06 |

El resto de rutas de la spec 001 no cambia.

```
CatalogoJuego       { id, titulo, plataforma, genero, anio, portadaUrl }
AgregarJuegoRequest { catalogoId, estado?, horasJugadas? }
JuegoUpdateRequest  { estado?, horasJugadas?, puntuacion?, resena?, portadaUrl? }
Juego               { id, catalogoId, titulo, plataforma, genero, anio, estado, horasJugadas,
                      puntuacion, resena, portadaUrl, portadaPropia, fechaInicio, fechaFin }
```

- `Juego.portadaUrl` es la portada propia si existe; si no, la del catálogo. `portadaPropia`
  devuelve solo la propia, para el formulario.
- Si un PUT trae `titulo`, `plataforma` o `genero`, se ignoran (Jackson descarta campos desconocidos).
- `Juego` mantiene `titulo`, `plataforma` y `genero`: el agente y las estadísticas no cambian.
- Estadísticas y filtros por género usan `catalogo.genero`.

## Frontend
- Pestaña nueva **CATÁLOGO**: grilla de portadas, búsqueda por título, filtro por género y botón
  «Agregar a mi biblioteca». Si ya está, se ve «En tu biblioteca» y enlaza a su ficha.
- Formulario de edición: cabecera fija con portada, título, plataformas, género y año. Campos
  editables: estado, horas, puntuación, reseña y portada propia.
- Se quita el alta manual (`/juegos/nuevo`); el botón «Agregar juego» lleva al catálogo.

## Agente
Sin cambios de código. Se comprueba que las 3 herramientas sigan respondiendo con datos reales.

## Pruebas
- Servicio: agregar desde el catálogo, duplicado con 409, catálogo inexistente con 404, PUT que
  no cambia el título, correo solo al pasar a TERMINADO, portada propia o del catálogo.
- API: `GET /catalogo` devuelve los 32 juegos y filtra por `q` y `genero`.
- Local de punta a punta antes de desplegar.

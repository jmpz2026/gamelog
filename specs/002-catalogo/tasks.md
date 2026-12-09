# Tareas 002 — Catálogo predefinido

Derivadas de `plan.md`. Siguen la numeración de la spec 001. Cada commit cita su tarea.

## Fase 0 — Especificación
- [x] T33 Spec, plan y tareas 002

## Fase 1 — Backend
- [ ] T34 Entidad `JuegoCatalogo`, repositorio y `CatalogoSeeder` con 32 juegos
- [ ] T35 `Juego` pasa a la tabla `biblioteca` con FK al catálogo; DTOs `AgregarJuegoRequest` y `JuegoUpdateRequest`
- [ ] T36 `GET /catalogo` y `GET /catalogo/{id}`; `POST` y `PUT` de juegos con los nuevos cuerpos
- [ ] T37 Estadísticas y filtros por el género del catálogo; tests de servicio y API

## Fase 2 — Frontend
- [ ] T38 Página Catálogo (búsqueda, filtro, agregar, «En tu biblioteca»)
- [ ] T39 Formulario de edición con datos fijos de solo lectura; quitar el alta manual

## Fase 3 — Verificación y despliegue
- [ ] T40 Prueba local de punta a punta (backend, frontend, agente) y `scripts/demo.sh` con `catalogoId`
- [ ] T41 Despliegue: backend en Render, frontend en Vercel; recargar datos de demo en producción

## Fase 4 — Documentación
- [ ] T42 `arquitectura.html`, `slides.html` y `README.md` con el catálogo

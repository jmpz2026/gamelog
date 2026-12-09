# Spec 002 — Catálogo predefinido

**Estado:** aprobada · **Fecha:** 2026-12-09 · **Modifica:** spec 001 (HU-03, HU-05)

Este documento describe QUÉ cambia y por qué. No menciona tecnologías: eso está en `plan.md`.

## Problema
En la versión 001 el jugador escribe a mano el título, la plataforma y el género de cada juego.
Eso no se parece a una biblioteca real: el mismo juego aparece escrito de formas distintas,
el género lo inventa cada uno y las estadísticas por género pierden sentido.

## Idea
Los juegos vienen de un **catálogo** común y fijo, como una tienda. El jugador elige juegos del
catálogo y los agrega a su biblioteca. Los datos del juego (título, plataformas, género, año y
portada oficial) son del catálogo y el jugador no los puede cambiar. El jugador solo registra
**su experiencia** con el juego.

## Historias de usuario

### HU-09 Ver el catálogo
Como jugador quiero ver los juegos disponibles para elegir cuáles agregar.
- **CA1** Veo cada juego del catálogo como una tarjeta con su portada oficial, título, género y año.
- **CA2** Puedo buscar por título y filtrar por género.
- **CA3** Los juegos que ya están en mi biblioteca aparecen marcados como «En tu biblioteca».
- **CA4** El catálogo tiene al menos 30 juegos de géneros variados desde el primer arranque.

### HU-03 Agregar un juego (reemplaza a la de la spec 001)
Como jugador quiero agregar un juego del catálogo a mi biblioteca.
- **CA1** Solo puedo agregar juegos que existen en el catálogo. No hay alta manual.
- **CA2** Al agregarlo empieza en estado PENDIENTE con 0 horas, salvo que indique otro estado.
- **CA3** No puedo agregar dos veces el mismo juego. Si lo intento, el sistema lo informa.

### HU-05 Editar y borrar un juego (reemplaza a la de la spec 001)
Como jugador quiero registrar mi avance con cada juego.
- **CA1** Puedo cambiar solo mis datos: estado, horas jugadas, puntuación (1 a 10), reseña y portada propia.
- **CA2** El título, las plataformas, el género y el año no se pueden cambiar. Se muestran como información fija.
- **CA3** Si dejo vacía la portada propia, se ve la portada oficial del catálogo.
- **CA4** Siguen valiendo las fechas de inicio y fin y el correo al pasar a TERMINADO (HU-06).
- **CA5** Puedo quitar un juego de mi biblioteca, con confirmación. El juego sigue en el catálogo.

## Lo que no cambia
HU-01, HU-02, HU-04, HU-06, HU-07 y HU-08 siguen igual. El asistente sigue viendo título,
plataforma, género, estado, horas, puntuación y reseña de cada juego.

## Fuera de alcance
- Que el jugador o un administrador agreguen juegos al catálogo.
- Importar juegos desde servicios externos.
- Conservar los juegos cargados con la versión 001 (se empieza de cero; los jugadores se conservan).

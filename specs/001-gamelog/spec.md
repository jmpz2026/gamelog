# Spec 001 — GameLog: backlog gamer personal

**Estado:** aprobada · **Fecha:** 2026-12-08

Este documento describe QUÉ hace el sistema y para quién. No menciona tecnologías: eso está en `plan.md`.

## Problema
Los jugadores acumulan juegos que compran y nunca empiezan, o que dejan a medias. No tienen un lugar
simple para ver qué tienen pendiente, cuánto jugaron y qué opinaron de cada juego.

## Usuario
Un jugador que quiere organizar su biblioteca de juegos personal, de cualquier plataforma.

## Historias de usuario

### HU-01 Registrarse
Como jugador quiero registrarme con mi nombre y mi email para tener mi biblioteca.
- **CA1** El email es obligatorio, con formato válido y único. Si ya existe, el sistema lo informa.
- **CA2** El nombre es obligatorio (2 a 50 caracteres).
- **CA3** Al registrarme recibo un correo de bienvenida.

### HU-02 Entrar
Como jugador registrado quiero entrar con mi email para ver mi biblioteca.
- **CA1** Si el email no está registrado, el sistema lo informa y ofrece registrarse.
- **CA2** La sesión se recuerda en el navegador hasta que salgo.

### HU-03 Agregar un juego
Como jugador quiero agregar un juego a mi biblioteca.
- **CA1** Datos: título (obligatorio), plataforma (obligatoria), género (obligatorio), estado (por defecto PENDIENTE),
  horas jugadas (≥ 0, por defecto 0), puntuación (1 a 10, opcional), reseña (hasta 1000 caracteres, opcional),
  URL de portada (opcional).
- **CA2** Estados posibles: PENDIENTE, JUGANDO, TERMINADO, ABANDONADO.
- **CA3** No puedo tener dos juegos con el mismo título y la misma plataforma.

### HU-04 Ver mi biblioteca
Como jugador quiero ver mis juegos como una biblioteca visual.
- **CA1** Veo cada juego como una tarjeta con su portada (o un fondo con el título si no tiene portada).
- **CA2** Puedo filtrar por estado y por género.
- **CA3** Veo una lista lateral con mis juegos agrupados por estado.

### HU-05 Editar y borrar un juego
Como jugador quiero actualizar mis juegos a medida que avanzo.
- **CA1** Puedo cambiar cualquier dato, incluido el estado.
- **CA2** Al pasar a JUGANDO por primera vez se guarda la fecha de inicio; al pasar a TERMINADO, la fecha de fin.
- **CA3** Puedo borrar un juego, con confirmación previa.

### HU-06 Correo al terminar un juego
Como jugador quiero recibir un correo de felicitación cuando termino un juego.
- **CA1** El correo llega solo cuando el estado cambia a TERMINADO (no al volver a guardar uno ya terminado).
- **CA2** El correo muestra el título, las horas jugadas y la puntuación.
- **CA3** Si el correo falla, el cambio igual se guarda.

### HU-07 Ver mis estadísticas
Como jugador quiero ver un resumen de mi actividad.
- **CA1** Total de juegos, cantidad por estado y horas totales.
- **CA2** Horas por género, ordenadas de mayor a menor.
- **CA3** Mis 3 juegos mejor puntuados.
- **CA4** Logros simples desbloqueados (ej. "Primer juego terminado", "5 juegos terminados", "100 horas jugadas").

### HU-08 Preguntar al asistente
Como jugador quiero preguntarle a un asistente sobre mi biblioteca en lenguaje natural.
- **CA1** Ejemplos que debe responder: "¿qué juego de mi backlog empiezo?", "¿cuántas horas llevo en RPG?",
  "¿qué opiné de Hollow Knight?".
- **CA2** El asistente responde solo con datos reales de mi biblioteca; si no sabe, lo dice.
- **CA3** El asistente no modifica mi biblioteca.
- **CA4** Usa al menos 2 herramientas distintas para consultar los datos.

## Requisitos no funcionales
- **RNF-01** Todo el sistema está publicado en internet y desplegado por línea de comandos.
- **RNF-02** Interfaz oscura inspirada en las bibliotecas de juegos de PC (paleta azul marino, portadas en grilla),
  con nombre y marca propios.
- **RNF-03** Las notificaciones por correo las envía una función serverless independiente.
- **RNF-04** Sin servicios de pago.

## Fuera de alcance
Contraseñas y autenticación fuerte, amigos o funciones sociales, compras, importar bibliotecas de otras plataformas.

# Constitución del proyecto GameLog

Principios que toda spec, plan, tarea y línea de código deben respetar.
Si una decisión choca con un principio, se cambia la decisión o se enmienda esta constitución (con fecha y motivo).

## 1. Spec antes que código
- Ningún código se escribe sin una historia de usuario en `spec.md` y una tarea en `tasks.md`.
- Cada commit cita la tarea que implementa (ej. `feat(backend): T07 endpoint de estadísticas`).
- Si al implementar aparece algo no especificado, primero se actualiza la spec y después el código.

## 2. Arquitectura simple y separada
- Cinco piezas independientes: frontend, backend, base de datos, worker de notificaciones, agente IA.
- Se comunican solo por HTTP/JSON con contratos escritos en `plan.md`.
- El backend es la única pieza que toca la base de datos.

## 3. Validar en el borde
- Toda entrada del usuario se valida en el backend (Bean Validation), aunque el frontend ya la valide.
- Los errores devuelven JSON con un mensaje claro y el código HTTP correcto (400, 404, 409).

## 4. Secretos fuera del repositorio
- Ninguna API key, contraseña ni URL de base de datos va en git.
- En local: archivos `.env` (ignorados). En la nube: variables de entorno de cada plataforma.
- Cada pieza trae un `.env.example` con los nombres de las variables, vacías.

## 5. Herramientas gratuitas
- No se usa ningún servicio de pago. LLM: Google Gemini (free tier). Correo: Brevo (free tier).

## 6. Despliegue por CLI
- Todo se despliega con la CLI de su plataforma (Railway, Cloudflare Wrangler, Vercel), nunca desde el panel web.
- Los comandos quedan documentados en el README.

## 7. Las notificaciones no rompen el flujo
- Si el envío de un correo falla, la operación del usuario igual se guarda. El fallo se registra en el log.

## 8. El agente solo lee
- Las herramientas del agente IA son de solo lectura (GET). El agente nunca crea, edita ni borra datos.
- El agente no inventa datos: responde solo con lo que devuelven sus herramientas.

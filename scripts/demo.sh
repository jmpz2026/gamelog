#!/usr/bin/env bash
# Carga una biblioteca de demostración (12 juegos del catálogo) en GameLog.
# Es idempotente: si el jugador o un juego ya existen, los actualiza en vez de duplicarlos.
#
# Uso:  ./scripts/demo.sh <URL_API> <email> [nombre]
# Ej.:  ./scripts/demo.sh https://gamelog-backend-z49x.onrender.com tu@correo.com "Junior"
#
# Ojo: registrar un email nuevo dispara el correo de bienvenida; usa un correo real tuyo.
set -euo pipefail

API="${1:?Falta la URL del backend}"; API="${API%/}/api"
EMAIL="${2:?Falta el email}"
NOMBRE="${3:-Jugador Demo}"
H='Content-Type: application/json'

# titulo exacto del catálogo | estado | horas | puntuacion | reseña
JUEGOS=$(cat <<'EOF'
Hollow Knight|TERMINADO|45|9|Obra maestra. El mejor metroidvania que he jugado.
Celeste|TERMINADO|18|10|Difícil y precioso; la música es increíble.
Portal 2|TERMINADO|12|9|El cooperativo con un amigo es lo mejor.
Vampire Survivors|TERMINADO|25|8|Cinco minutos más... y se fue la noche.
Elden Ring|JUGANDO|80||
Hades|JUGANDO|22||
Stardew Valley|JUGANDO|60||
Dead Cells|ABANDONADO|9|6|Me cansé del farmeo.
Cyberpunk 2077|PENDIENTE|0||
Disco Elysium|PENDIENTE|0||
The Witcher 3: Wild Hunt|PENDIENTE|0||
Terraria|PENDIENTE|3||
EOF
)

# El backend puede estar dormido (Render free): el primer intento espera hasta 3 min.
echo "Despertando el backend..."
curl -s -o /dev/null -m 180 "$API/jugadores?email=$EMAIL" || true

ID=$(curl -s "$API/jugadores?email=$EMAIL" | grep -oE '"id":[0-9]+' | head -1 | cut -d: -f2 || true)
if [ -z "$ID" ]; then
  ID=$(curl -s -X POST "$API/jugadores" -H "$H" -d "{\"nombre\":\"$NOMBRE\",\"email\":\"$EMAIL\"}" \
       | grep -oE '"id":[0-9]+' | head -1 | cut -d: -f2)
  echo "Jugador creado (id $ID)"
else
  echo "Jugador existente (id $ID)"
fi

# Un objeto JSON por línea para poder buscar con grep.
CATALOGO=$(curl -s "$API/catalogo" | sed 's/},{/}\n{/g')
LISTA=$(curl -s "$API/jugadores/$ID/juegos" | sed 's/},{/}\n{/g')
# El cuerpo va por archivo: en Git Bash de Windows los argumentos de curl pierden las tildes.
TMP=$(mktemp); trap 'rm -f "$TMP"' EXIT

while IFS='|' read -r titulo estado horas nota resena; do
  [ -z "$titulo" ] && continue
  cat_id=$(echo "$CATALOGO" | grep -F "\"titulo\":\"$titulo\"" | grep -oE '"id":[0-9]+' | head -1 | cut -d: -f2 || true)
  if [ -z "$cat_id" ]; then echo "  ---  no está en el catálogo: $titulo"; continue; fi

  juego_id=$(echo "$LISTA" | grep -F "\"catalogoId\":$cat_id," | grep -oE '^\[?\{"id":[0-9]+' | grep -oE '[0-9]+' || true)
  if [ -z "$juego_id" ]; then
    juego_id=$(curl -s -X POST "$API/jugadores/$ID/juegos" -H "$H" -d "{\"catalogoId\":$cat_id}" \
               | grep -oE '"id":[0-9]+' | head -1 | cut -d: -f2)
    accion="agregado   "
  else
    accion="actualizado"
  fi

  nota_json=${nota:-null}
  resena_json=$([ -n "$resena" ] && printf '"%s"' "$resena" || echo null)
  printf '{"estado":"%s","horasJugadas":%s,"puntuacion":%s,"resena":%s}' \
    "$estado" "$horas" "$nota_json" "$resena_json" > "$TMP"
  codigo=$(curl -s -o /dev/null -w '%{http_code}' -X PUT "$API/juegos/$juego_id" -H "$H" --data-binary "@$TMP")
  echo "  $codigo  $accion  $titulo"
done <<< "$JUEGOS"

echo "Listo. Entra en el frontend con $EMAIL."

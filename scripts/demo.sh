#!/usr/bin/env bash
# Carga una biblioteca de demostración (12 juegos con portada) en GameLog.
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
PORTADA='https://cdn.cloudflare.steamstatic.com/steam/apps/%s/library_600x900_2x.jpg'

# titulo | plataforma | genero | estado | horas | puntuacion | appid de Steam | reseña
JUEGOS=$(cat <<'EOF'
Hollow Knight|PC|Metroidvania|TERMINADO|45|9|367520|Obra maestra. El mejor metroidvania que he jugado.
Celeste|Switch|Plataformas|TERMINADO|18|10|504230|Difícil y precioso; la música es increíble.
Portal 2|PC|Puzzle|TERMINADO|12|9|620|El cooperativo con un amigo es lo mejor.
Vampire Survivors|PC|Roguelike|TERMINADO|25|8|1794680|Cinco minutos más... y se fue la noche.
Elden Ring|PS5|RPG|JUGANDO|80||1245620|
Hades|PC|Roguelike|JUGANDO|22||1145360|
Stardew Valley|Switch|Simulación|JUGANDO|60||413150|
Dead Cells|PC|Roguelike|ABANDONADO|9|6|588650|Me cansé del farmeo.
Cyberpunk 2077|PC|RPG|PENDIENTE|0||1091500|
Disco Elysium|PC|RPG|PENDIENTE|0||632470|
The Witcher 3|PC|RPG|PENDIENTE|0||292030|
Terraria|PC|Sandbox|PENDIENTE|3||105600|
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

LISTA=$(curl -s "$API/jugadores/$ID/juegos")
# El cuerpo va por archivo: en Git Bash de Windows los argumentos de curl pierden las tildes.
TMP=$(mktemp); trap 'rm -f "$TMP"' EXIT

while IFS='|' read -r titulo plataforma genero estado horas nota appid resena; do
  [ -z "$titulo" ] && continue
  portada=$(printf "$PORTADA" "$appid")
  nota_json=${nota:-null}
  resena_json=$([ -n "$resena" ] && printf '"%s"' "$resena" || echo null)
  printf '{"titulo":"%s","plataforma":"%s","genero":"%s","estado":"%s","horasJugadas":%s,"puntuacion":%s,"portadaUrl":"%s","resena":%s}' \
    "$titulo" "$plataforma" "$genero" "$estado" "$horas" "$nota_json" "$portada" "$resena_json" > "$TMP"
  existente=$(echo "$LISTA" | grep -oE "\"id\":[0-9]+,\"titulo\":\"$titulo\"" | grep -oE '[0-9]+' | head -1 || true)
  if [ -n "$existente" ]; then
    codigo=$(curl -s -o /dev/null -w '%{http_code}' -X PUT "$API/juegos/$existente" -H "$H" --data-binary "@$TMP")
    echo "  $codigo  actualizado  $titulo"
  else
    codigo=$(curl -s -o /dev/null -w '%{http_code}' -X POST "$API/jugadores/$ID/juegos" -H "$H" --data-binary "@$TMP")
    echo "  $codigo  agregado     $titulo"
  fi
done <<< "$JUEGOS"

echo "Listo. Entra en el frontend con $EMAIL."

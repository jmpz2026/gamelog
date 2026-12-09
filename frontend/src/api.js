// Cliente HTTP del backend y del agente. Contrato en specs/001-gamelog/plan.md y specs/002-catalogo/plan.md.

const API = (import.meta.env.VITE_API_URL || "http://localhost:8080").replace(/\/$/, "");
const AGENTE = (import.meta.env.VITE_AGENT_URL || "http://localhost:8000").replace(/\/$/, "");

async function pedir(url, opciones = {}) {
  let r;
  try {
    r = await fetch(url, {
      ...opciones,
      headers: { "Content-Type": "application/json", ...(opciones.headers || {}) },
    });
  } catch {
    throw new Error("No hay conexión con el servidor. Revisa tu internet e intenta de nuevo.");
  }
  if (r.status === 204) return null;
  const cuerpo = await r.json().catch(() => ({}));
  if (!r.ok) {
    const error = new Error(cuerpo.error || cuerpo.detail || `Error ${r.status}`);
    error.status = r.status;
    throw error;
  }
  return cuerpo;
}

const json = (metodo, datos) => ({ method: metodo, body: JSON.stringify(datos) });

export const api = {
  registrar: (nombre, email) => pedir(`${API}/api/jugadores`, json("POST", { nombre, email })),
  entrar: (email) => pedir(`${API}/api/jugadores?email=${encodeURIComponent(email)}`),
  juegos: (jugadorId) => pedir(`${API}/api/jugadores/${jugadorId}/juegos`),
  juego: (id) => pedir(`${API}/api/juegos/${id}`),
  catalogo: () => pedir(`${API}/api/catalogo`),
  agregarJuego: (jugadorId, catalogoId) => pedir(`${API}/api/jugadores/${jugadorId}/juegos`, json("POST", { catalogoId })),
  editarJuego: (id, datos) => pedir(`${API}/api/juegos/${id}`, json("PUT", datos)),
  borrarJuego: (id) => pedir(`${API}/api/juegos/${id}`, { method: "DELETE" }),
  estadisticas: (jugadorId) => pedir(`${API}/api/jugadores/${jugadorId}/estadisticas`),
  preguntar: (email, mensaje) => pedir(`${AGENTE}/chat`, json("POST", { email, mensaje })),
};

export const ESTADOS = [
  { valor: "JUGANDO", nombre: "Jugando" },
  { valor: "PENDIENTE", nombre: "Pendientes" },
  { valor: "TERMINADO", nombre: "Terminados" },
  { valor: "ABANDONADO", nombre: "Abandonados" },
];

export const NOMBRE_ESTADO = {
  PENDIENTE: "Pendiente",
  JUGANDO: "Jugando",
  TERMINADO: "Terminado",
  ABANDONADO: "Abandonado",
};

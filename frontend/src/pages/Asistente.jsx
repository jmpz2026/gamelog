import { useEffect, useRef, useState } from "react";
import { api } from "../api.js";
import { useSesion } from "../sesion.jsx";

const SUGERENCIAS = [
  "¿Qué juego de mi backlog empiezo?",
  "¿Cuántas horas llevo jugando en total?",
  "¿Cuáles son mis juegos mejor puntuados?",
];

// El modelo responde con markdown simple. Solo se interpretan **negrita** y *cursiva*;
// el resto queda como texto plano (React lo escapa, no se inyecta HTML).
function conFormato(texto) {
  return texto.split(/(\*\*[^*]+\*\*|\*[^*\s][^*]*\*)/g).map((trozo, i) => {
    if (trozo.startsWith("**") && trozo.endsWith("**") && trozo.length > 4) {
      return <strong key={i}>{trozo.slice(2, -2)}</strong>;
    }
    if (trozo.startsWith("*") && trozo.endsWith("*") && trozo.length > 2) {
      return <em key={i}>{trozo.slice(1, -1)}</em>;
    }
    return trozo;
  });
}

// HU-08: chat con el agente IA (CrewAI). El agente solo lee la biblioteca.
export default function Asistente() {
  const { jugador } = useSesion();
  const [mensajes, setMensajes] = useState([
    {
      de: "asistente",
      texto: `Hola, ${jugador.nombre}. Puedo revisar tu biblioteca, tus horas y tus reseñas. ¿Qué quieres saber?`,
    },
  ]);
  const [texto, setTexto] = useState("");
  const [pensando, setPensando] = useState(false);
  const final = useRef(null);

  useEffect(() => {
    final.current?.scrollIntoView({ behavior: "smooth", block: "end" });
  }, [mensajes, pensando]);

  async function enviar(pregunta) {
    const limpia = pregunta.trim();
    if (!limpia || pensando) return;
    setTexto("");
    setMensajes((m) => [...m, { de: "yo", texto: limpia }]);
    setPensando(true);
    try {
      const r = await api.preguntar(jugador.email, limpia);
      setMensajes((m) => [...m, { de: "asistente", texto: r.respuesta }]);
    } catch (err) {
      setMensajes((m) => [...m, { de: "error", texto: err.message }]);
    } finally {
      setPensando(false);
    }
  }

  return (
    <div className="chat">
      <header className="chat-cabecera">
        <span className="chat-avatar" aria-hidden="true">IA</span>
        <div>
          <h1>Asistente</h1>
          <p className={pensando ? "chat-estado ocupado" : "chat-estado"}>{pensando ? "Revisando tu biblioteca…" : "En línea"}</p>
        </div>
      </header>

      <ol className="chat-mensajes" aria-live="polite">
        {mensajes.map((m, i) => (
          <li key={i} className={`burbuja burbuja-${m.de}`}>
            {m.de === "asistente" ? conFormato(m.texto) : m.texto}
          </li>
        ))}
        {pensando && (
          <li className="burbuja burbuja-asistente escribiendo" aria-label="El asistente está escribiendo">
            <span /><span /><span />
          </li>
        )}
        <li ref={final} aria-hidden="true" />
      </ol>

      {mensajes.length === 1 && (
        <div className="sugerencias">
          {SUGERENCIAS.map((s) => (
            <button key={s} className="sugerencia" onClick={() => enviar(s)}>
              {s}
            </button>
          ))}
        </div>
      )}

      <form className="chat-entrada" onSubmit={(e) => { e.preventDefault(); enviar(texto); }}>
        <input
          value={texto}
          onChange={(e) => setTexto(e.target.value)}
          placeholder="Pregunta algo sobre tus juegos"
          aria-label="Tu pregunta"
          maxLength={500}
          disabled={pensando}
        />
        <button className="boton-accion" disabled={pensando || !texto.trim()}>
          Enviar
        </button>
      </form>
    </div>
  );
}

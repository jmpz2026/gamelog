import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, ESTADOS, NOMBRE_ESTADO } from "../api.js";
import { useSesion } from "../sesion.jsx";
import Portada from "../components/Portada.jsx";

// HU-07: resumen, horas por género, mejor puntuados y logros.
export default function Estadisticas() {
  const { jugador } = useSesion();
  const [e, setE] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    api.estadisticas(jugador.id).then(setE).catch((err) => setError(err.message));
  }, [jugador.id]);

  if (error) return <p className="aviso-error pagina" role="alert">{error}</p>;
  if (!e) return <p className="cargando pagina">Calculando tus estadísticas…</p>;

  const maxHoras = Math.max(1, ...e.horasPorGenero.map((g) => g.horas));
  const desbloqueados = e.logros.filter((l) => l.desbloqueado).length;

  return (
    <div className="estadisticas">
      <h1>Tus estadísticas</h1>

      <section className="resumen" aria-label="Resumen">
        <div className="resumen-horas">
          <span className="resumen-numero">{e.horasTotales}</span>
          <span>horas jugadas en {e.totalJuegos} juegos</span>
        </div>
        <ul className="resumen-estados">
          {ESTADOS.map((s) => (
            <li key={s.valor} className={`estado-${s.valor}`}>
              <span className="resumen-cuenta">{e.porEstado[s.valor] ?? 0}</span> {NOMBRE_ESTADO[s.valor].toLowerCase()}
            </li>
          ))}
        </ul>
      </section>

      <div className="estadisticas-columnas">
        <section className="panel" aria-labelledby="t-generos">
          <h2 id="t-generos">Horas por género</h2>
          {e.horasPorGenero.length === 0 ? (
            <p className="vacio-filtro">Cuando cargues horas en tus juegos, aquí verás a qué géneros les dedicas más tiempo.</p>
          ) : (
            <ul className="barras">
              {e.horasPorGenero.map((g) => (
                <li key={g.genero}>
                  <span className="barra-nombre">{g.genero}</span>
                  <span className="barra-pista" aria-hidden="true">
                    <span className="barra-relleno" style={{ width: `${(g.horas / maxHoras) * 100}%` }} />
                  </span>
                  <span className="barra-valor">{g.horas} h</span>
                </li>
              ))}
            </ul>
          )}
        </section>

        <section className="panel" aria-labelledby="t-logros">
          <h2 id="t-logros">
            Logros <span className="cuenta">{desbloqueados} de {e.logros.length}</span>
          </h2>
          <ul className="logros">
            {e.logros.map((l) => (
              <li key={l.nombre} className={l.desbloqueado ? "logro logro-si" : "logro"}>
                <span className="logro-medalla" aria-hidden="true">{l.desbloqueado ? "★" : "☆"}</span>
                <span>
                  <strong>{l.nombre}</strong>
                  <small>{l.desbloqueado ? "Desbloqueado: " : "Bloqueado: "}{l.descripcion.toLowerCase()}</small>
                </span>
              </li>
            ))}
          </ul>
        </section>
      </div>

      {e.topPuntuados.length > 0 && (
        <section className="panel" aria-labelledby="t-top">
          <h2 id="t-top">Tus juegos mejor puntuados</h2>
          <ol className="top">
            {e.topPuntuados.map((j) => (
              <li key={j.id}>
                <Link to={`/juego/${j.id}`} className="top-item">
                  <Portada juego={j} className="top-portada" />
                  <span>
                    <strong>{j.titulo}</strong>
                    <small>{j.puntuacion}/10, {j.horasJugadas} h</small>
                  </span>
                </Link>
              </li>
            ))}
          </ol>
        </section>
      )}
    </div>
  );
}

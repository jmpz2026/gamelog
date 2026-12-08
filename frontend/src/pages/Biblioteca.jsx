import { useEffect, useMemo, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api, ESTADOS, NOMBRE_ESTADO } from "../api.js";
import { useSesion } from "../sesion.jsx";
import Portada from "../components/Portada.jsx";

// HU-04: lista lateral por estado + grilla de portadas + filtros.
export default function Biblioteca() {
  const { jugador } = useSesion();
  const navegar = useNavigate();
  const [juegos, setJuegos] = useState(null);
  const [error, setError] = useState("");
  const [estado, setEstado] = useState("");
  const [genero, setGenero] = useState("");
  const [texto, setTexto] = useState("");

  useEffect(() => {
    api.juegos(jugador.id).then(setJuegos).catch((e) => setError(e.message));
  }, [jugador.id]);

  const generos = useMemo(() => [...new Set((juegos || []).map((j) => j.genero))].sort(), [juegos]);

  const visibles = useMemo(
    () =>
      (juegos || []).filter(
        (j) =>
          (!estado || j.estado === estado) &&
          (!genero || j.genero === genero) &&
          (!texto || j.titulo.toLowerCase().includes(texto.toLowerCase())),
      ),
    [juegos, estado, genero, texto],
  );

  if (error) return <p className="aviso-error pagina" role="alert">{error}</p>;
  if (!juegos) return <p className="cargando pagina">Cargando tu biblioteca…</p>;

  return (
    <div className="biblioteca">
      <aside className="lateral" aria-label="Juegos por estado">
        <input
          className="buscador"
          type="search"
          placeholder="Buscar por título"
          aria-label="Buscar por título"
          value={texto}
          onChange={(e) => setTexto(e.target.value)}
        />
        {ESTADOS.map((s) => {
          const lista = juegos.filter((j) => j.estado === s.valor);
          if (lista.length === 0) return null;
          return (
            <section key={s.valor} className="grupo">
              <h2 className={`grupo-titulo estado-${s.valor}`}>
                {s.nombre} <span className="cuenta">({lista.length})</span>
              </h2>
              <ul>
                {lista.map((j) => (
                  <li key={j.id}>
                    <Link to={`/juego/${j.id}`}>{j.titulo}</Link>
                  </li>
                ))}
              </ul>
            </section>
          );
        })}
      </aside>

      <section className="estante" aria-labelledby="titulo-estante">
        <div className="estante-cabecera">
          <h1 id="titulo-estante">
            Tu biblioteca <span className="cuenta">{visibles.length} de {juegos.length}</span>
          </h1>
          <div className="filtros">
            <select value={estado} onChange={(e) => setEstado(e.target.value)} aria-label="Filtrar por estado">
              <option value="">Todos los estados</option>
              {ESTADOS.map((s) => (
                <option key={s.valor} value={s.valor}>{NOMBRE_ESTADO[s.valor]}</option>
              ))}
            </select>
            <select value={genero} onChange={(e) => setGenero(e.target.value)} aria-label="Filtrar por género">
              <option value="">Todos los géneros</option>
              {generos.map((g) => (
                <option key={g} value={g}>{g}</option>
              ))}
            </select>
            <button className="boton-accion" onClick={() => navegar("/juego/nuevo")}>
              Agregar juego
            </button>
          </div>
        </div>

        {juegos.length === 0 ? (
          <div className="vacio">
            <h2>Tu biblioteca está vacía</h2>
            <p>Agrega el juego que estás jugando ahora y después los que tienes pendientes.</p>
            <button className="boton-accion" onClick={() => navegar("/juego/nuevo")}>Agregar mi primer juego</button>
          </div>
        ) : visibles.length === 0 ? (
          <p className="vacio-filtro">Ningún juego coincide con estos filtros.</p>
        ) : (
          <ul className="grilla">
            {visibles.map((j) => (
              <li key={j.id}>
                <Link to={`/juego/${j.id}`} className="tarjeta" aria-label={`${j.titulo}, ${NOMBRE_ESTADO[j.estado]}, ${j.horasJugadas} horas`}>
                  <Portada juego={j} />
                  <div className={`tarjeta-pie estado-${j.estado}`}>
                    <span className="tarjeta-estado">{NOMBRE_ESTADO[j.estado]}</span>
                    <span className="tarjeta-horas">{j.horasJugadas} h</span>
                  </div>
                </Link>
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  );
}

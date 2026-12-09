import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api.js";
import { useSesion } from "../sesion.jsx";
import Portada from "../components/Portada.jsx";

// HU-09 y HU-03 (spec 002): catálogo común; el jugador agrega juegos a su biblioteca.
export default function Catalogo() {
  const { jugador } = useSesion();
  const [catalogo, setCatalogo] = useState(null);
  // catalogoId → id del juego en la biblioteca del jugador
  const [mios, setMios] = useState({});
  const [error, setError] = useState("");
  const [texto, setTexto] = useState("");
  const [genero, setGenero] = useState("");
  const [agregando, setAgregando] = useState(null);

  useEffect(() => {
    Promise.all([api.catalogo(), api.juegos(jugador.id)])
      .then(([lista, juegos]) => {
        setCatalogo(lista);
        setMios(Object.fromEntries(juegos.map((j) => [j.catalogoId, j.id])));
      })
      .catch((e) => setError(e.message));
  }, [jugador.id]);

  const generos = useMemo(() => [...new Set((catalogo || []).map((c) => c.genero))].sort(), [catalogo]);

  const visibles = useMemo(
    () =>
      (catalogo || []).filter(
        (c) => (!genero || c.genero === genero) && (!texto || c.titulo.toLowerCase().includes(texto.toLowerCase())),
      ),
    [catalogo, genero, texto],
  );

  async function agregar(c) {
    setError("");
    setAgregando(c.id);
    try {
      const j = await api.agregarJuego(jugador.id, c.id);
      setMios({ ...mios, [c.id]: j.id });
    } catch (e) {
      setError(e.message);
    } finally {
      setAgregando(null);
    }
  }

  if (!catalogo && error) return <p className="aviso-error pagina" role="alert">{error}</p>;
  if (!catalogo) return <p className="cargando pagina">Cargando el catálogo…</p>;

  const enBiblioteca = Object.keys(mios).length;

  return (
    <section className="catalogo" aria-labelledby="titulo-catalogo">
      <div className="estante-cabecera">
        <h1 id="titulo-catalogo">
          Catálogo <span className="cuenta">{catalogo.length} juegos · {enBiblioteca} en tu biblioteca</span>
        </h1>
        <div className="filtros">
          <input
            type="search"
            placeholder="Buscar por título"
            aria-label="Buscar en el catálogo"
            value={texto}
            onChange={(e) => setTexto(e.target.value)}
          />
          <select value={genero} onChange={(e) => setGenero(e.target.value)} aria-label="Filtrar por género">
            <option value="">Todos los géneros</option>
            {generos.map((g) => (
              <option key={g} value={g}>{g}</option>
            ))}
          </select>
        </div>
      </div>

      {error && <p className="aviso-error" role="alert">{error}</p>}

      {visibles.length === 0 ? (
        <p className="vacio-filtro">Ningún juego del catálogo coincide con la búsqueda.</p>
      ) : (
        <ul className="grilla grilla-catalogo">
          {visibles.map((c) => {
            const miId = mios[c.id];
            return (
              <li key={c.id}>
                <article className={`tarjeta tarjeta-catalogo${miId ? " en-biblioteca" : ""}`}>
                  <Portada juego={c} />
                  <div className="catalogo-info">
                    <h2 className="catalogo-titulo">{c.titulo}</h2>
                    <p className="catalogo-meta">{c.genero} · {c.anio}</p>
                    <p className="catalogo-plataformas">{c.plataforma}</p>
                    {miId ? (
                      <Link to={`/juego/${miId}`} className="boton-secundario catalogo-boton">
                        ✓ En tu biblioteca
                      </Link>
                    ) : (
                      <button
                        className="boton-accion catalogo-boton"
                        onClick={() => agregar(c)}
                        disabled={agregando === c.id}
                      >
                        {agregando === c.id ? "Agregando…" : "+ Agregar"}
                      </button>
                    )}
                  </div>
                </article>
              </li>
            );
          })}
        </ul>
      )}
    </section>
  );
}

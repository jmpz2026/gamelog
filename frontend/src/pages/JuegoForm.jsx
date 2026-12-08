import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { api, ESTADOS, NOMBRE_ESTADO } from "../api.js";
import { useSesion } from "../sesion.jsx";
import Portada from "../components/Portada.jsx";

const VACIO = {
  titulo: "",
  plataforma: "PC",
  genero: "",
  estado: "PENDIENTE",
  horasJugadas: 0,
  puntuacion: "",
  resena: "",
  portadaUrl: "",
};

const PLATAFORMAS = ["PC", "PlayStation 5", "PlayStation 4", "Xbox Series", "Nintendo Switch", "Móvil"];
const GENEROS = ["Acción", "Aventura", "RPG", "Shooter", "Estrategia", "Roguelike", "Metroidvania", "Plataformas", "Deportes", "Simulación", "Terror", "Indie"];

// HU-03 y HU-05: crear, editar y borrar un juego. Con id muestra la ficha arriba.
export default function JuegoForm() {
  const { id } = useParams();
  const { jugador } = useSesion();
  const navegar = useNavigate();
  const [datos, setDatos] = useState(VACIO);
  const [original, setOriginal] = useState(null);
  const [error, setError] = useState("");
  const [aviso, setAviso] = useState("");
  const [guardando, setGuardando] = useState(false);
  const [confirmarBorrado, setConfirmarBorrado] = useState(false);

  useEffect(() => {
    if (!id) return;
    api
      .juego(id)
      .then((j) => {
        setOriginal(j);
        setDatos({ ...VACIO, ...j, puntuacion: j.puntuacion ?? "", resena: j.resena ?? "", portadaUrl: j.portadaUrl ?? "" });
      })
      .catch((e) => setError(e.message));
  }, [id]);

  const cambiar = (campo) => (e) => setDatos({ ...datos, [campo]: e.target.value });

  async function guardar(e) {
    e.preventDefault();
    setError("");
    setGuardando(true);
    const cuerpo = {
      ...datos,
      horasJugadas: Number(datos.horasJugadas) || 0,
      puntuacion: datos.puntuacion === "" ? null : Number(datos.puntuacion),
    };
    try {
      if (id) {
        const j = await api.editarJuego(id, cuerpo);
        const termino = original?.estado !== "TERMINADO" && j.estado === "TERMINADO";
        setOriginal(j);
        setAviso(termino ? "Guardado. ¡Terminaste el juego! Te enviamos un correo de felicitación." : "Cambios guardados.");
      } else {
        await api.crearJuego(jugador.id, cuerpo);
        navegar("/biblioteca");
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setGuardando(false);
    }
  }

  async function borrar() {
    try {
      await api.borrarJuego(id);
      navegar("/biblioteca");
    } catch (err) {
      setError(err.message);
    }
  }

  if (id && !original && !error) return <p className="cargando pagina">Cargando juego…</p>;

  return (
    <div className="ficha">
      {original && (
        <header className="ficha-cabecera">
          {original.portadaUrl && <div className="ficha-fondo" style={{ backgroundImage: `url("${original.portadaUrl}")` }} aria-hidden="true" />}
          <div className="ficha-cabecera-interior">
            <Portada juego={original} className="ficha-portada" />
            <div>
              <h1 className="ficha-titulo">{original.titulo}</h1>
              <p className="ficha-meta">
                {original.plataforma}, {original.genero}
              </p>
              <dl className="ficha-datos">
                <div>
                  <dt>Estado</dt>
                  <dd className={`texto-estado-${original.estado}`}>{NOMBRE_ESTADO[original.estado]}</dd>
                </div>
                <div>
                  <dt>Horas jugadas</dt>
                  <dd>{original.horasJugadas} h</dd>
                </div>
                <div>
                  <dt>Tu puntuación</dt>
                  <dd>{original.puntuacion ? `${original.puntuacion}/10` : "Sin puntuar"}</dd>
                </div>
                {original.fechaFin && (
                  <div>
                    <dt>{original.estado === "ABANDONADO" ? "Dejado el" : "Terminado el"}</dt>
                    <dd>{new Date(original.fechaFin + "T00:00").toLocaleDateString("es")}</dd>
                  </div>
                )}
              </dl>
              {original.resena && <blockquote className="ficha-resena">{original.resena}</blockquote>}
            </div>
          </div>
        </header>
      )}

      <section className="panel ficha-form" aria-labelledby="titulo-form">
        <div className="panel-cabecera">
          <h2 id="titulo-form">{id ? "Editar juego" : "Agregar juego"}</h2>
          <Link to="/biblioteca" className="boton-texto enlace">Volver a la biblioteca</Link>
        </div>

        <form onSubmit={guardar} className="formulario formulario-doble">
          <label className="ancho">
            Título
            <input value={datos.titulo} onChange={cambiar("titulo")} required maxLength={120} />
          </label>
          <label>
            Plataforma
            <input value={datos.plataforma} onChange={cambiar("plataforma")} required maxLength={40} list="plataformas" />
          </label>
          <label>
            Género
            <input value={datos.genero} onChange={cambiar("genero")} required maxLength={40} list="generos" />
          </label>
          <label>
            Estado
            <select value={datos.estado} onChange={cambiar("estado")}>
              {ESTADOS.map((s) => (
                <option key={s.valor} value={s.valor}>{NOMBRE_ESTADO[s.valor]}</option>
              ))}
            </select>
          </label>
          <label>
            Horas jugadas
            <input type="number" min="0" value={datos.horasJugadas} onChange={cambiar("horasJugadas")} />
          </label>
          <label>
            Puntuación (1 a 10)
            <input type="number" min="1" max="10" value={datos.puntuacion} onChange={cambiar("puntuacion")} placeholder="Sin puntuar" />
          </label>
          <label>
            URL de la portada
            <input type="url" value={datos.portadaUrl} onChange={cambiar("portadaUrl")} maxLength={500} placeholder="https://…" />
          </label>
          <label className="ancho">
            Reseña
            <textarea value={datos.resena} onChange={cambiar("resena")} maxLength={1000} rows={4} placeholder="¿Qué te pareció?" />
          </label>

          <datalist id="plataformas">{PLATAFORMAS.map((p) => <option key={p} value={p} />)}</datalist>
          <datalist id="generos">{GENEROS.map((g) => <option key={g} value={g} />)}</datalist>

          {error && <p className="aviso-error ancho" role="alert">{error}</p>}
          {aviso && <p className="aviso-ok ancho" role="status">{aviso}</p>}

          <div className="acciones ancho">
            <button className="boton-accion" disabled={guardando}>
              {guardando ? "Guardando…" : id ? "Guardar cambios" : "Agregar a la biblioteca"}
            </button>
            {id &&
              (confirmarBorrado ? (
                <span className="confirmar">
                  ¿Borrar {original?.titulo}? No se puede deshacer.
                  <button type="button" className="boton-peligro" onClick={borrar}>Sí, borrar</button>
                  <button type="button" className="boton-texto" onClick={() => setConfirmarBorrado(false)}>Cancelar</button>
                </span>
              ) : (
                <button type="button" className="boton-secundario" onClick={() => setConfirmarBorrado(true)}>
                  Borrar juego
                </button>
              ))}
          </div>
        </form>
      </section>
    </div>
  );
}

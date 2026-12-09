import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { api, ESTADOS, NOMBRE_ESTADO } from "../api.js";
import Portada from "../components/Portada.jsx";

// Datos que el jugador puede cambiar (spec 002, HU-05). El resto viene del catálogo.
const desdeJuego = (j) => ({
  estado: j.estado,
  horasJugadas: j.horasJugadas,
  puntuacion: j.puntuacion ?? "",
  resena: j.resena ?? "",
  portadaUrl: j.portadaPropia ?? "",
});

// HU-05 y HU-06: ficha del juego con sus datos fijos arriba y el progreso del jugador abajo.
export default function JuegoForm() {
  const { id } = useParams();
  const navegar = useNavigate();
  const [datos, setDatos] = useState(null);
  const [original, setOriginal] = useState(null);
  const [error, setError] = useState("");
  const [aviso, setAviso] = useState("");
  const [guardando, setGuardando] = useState(false);
  const [confirmarBorrado, setConfirmarBorrado] = useState(false);

  useEffect(() => {
    api
      .juego(id)
      .then((j) => {
        setOriginal(j);
        setDatos(desdeJuego(j));
      })
      .catch((e) => setError(e.message));
  }, [id]);

  const cambiar = (campo) => (e) => setDatos({ ...datos, [campo]: e.target.value });

  async function guardar(e) {
    e.preventDefault();
    setError("");
    setAviso("");
    setGuardando(true);
    const cuerpo = {
      ...datos,
      horasJugadas: Number(datos.horasJugadas) || 0,
      puntuacion: datos.puntuacion === "" ? null : Number(datos.puntuacion),
    };
    try {
      const j = await api.editarJuego(id, cuerpo);
      const termino = original.estado !== "TERMINADO" && j.estado === "TERMINADO";
      setOriginal(j);
      setDatos(desdeJuego(j));
      setAviso(termino ? "Guardado. ¡Terminaste el juego! Te enviamos un correo de felicitación." : "Cambios guardados.");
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

  if (!original && error) return <p className="aviso-error pagina" role="alert">{error}</p>;
  if (!original) return <p className="cargando pagina">Cargando juego…</p>;

  return (
    <div className="ficha">
      <header className="ficha-cabecera">
        {original.portadaUrl && <div className="ficha-fondo" style={{ backgroundImage: `url("${original.portadaUrl}")` }} aria-hidden="true" />}
        <div className="ficha-cabecera-interior">
          <Portada juego={original} className="ficha-portada" />
          <div>
            <h1 className="ficha-titulo">{original.titulo}</h1>
            <p className="ficha-meta">
              {original.genero} · {original.anio} · {original.plataforma}
            </p>
            <dl className="ficha-datos">
              <div>
                <dt>Estado</dt>
                <dd className={`texto-estado-${original.estado}`}>{NOMBRE_ESTADO[original.estado]}</dd>
              </div>
              <div>
                <dt>{original.estado === "TERMINADO" ? "Te tomó" : "Horas jugadas"}</dt>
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

      <section className="panel ficha-form" aria-labelledby="titulo-form">
        <div className="panel-cabecera">
          <h2 id="titulo-form">Tu progreso</h2>
          <Link to="/biblioteca" className="boton-texto enlace">Volver a la biblioteca</Link>
        </div>
        <p className="nota-fija">
          Título, género, año y plataformas vienen del catálogo y no se pueden cambiar.
        </p>

        <form onSubmit={guardar} className="formulario formulario-doble">
          <label>
            Estado
            <select value={datos.estado} onChange={cambiar("estado")}>
              {ESTADOS.map((s) => (
                <option key={s.valor} value={s.valor}>{NOMBRE_ESTADO[s.valor]}</option>
              ))}
            </select>
          </label>
          <label>
            {datos.estado === "TERMINADO" ? "Horas que te tomó terminarlo" : "Horas jugadas"}
            <input type="number" min="0" value={datos.horasJugadas} onChange={cambiar("horasJugadas")} />
          </label>
          <label>
            Puntuación (1 a 10)
            <input type="number" min="1" max="10" value={datos.puntuacion} onChange={cambiar("puntuacion")} placeholder="Sin puntuar" />
          </label>
          <label>
            Tu portada (URL, opcional)
            <input type="url" value={datos.portadaUrl} onChange={cambiar("portadaUrl")} maxLength={500} placeholder="Vacío = portada oficial" />
          </label>
          <label className="ancho">
            Reseña
            <textarea value={datos.resena} onChange={cambiar("resena")} maxLength={1000} rows={4} placeholder="¿Qué te pareció?" />
          </label>

          {error && <p className="aviso-error ancho" role="alert">{error}</p>}
          {aviso && <p className="aviso-ok ancho" role="status">{aviso}</p>}

          <div className="acciones ancho">
            <button className="boton-accion" disabled={guardando}>
              {guardando ? "Guardando…" : "Guardar cambios"}
            </button>
            {confirmarBorrado ? (
              <span className="confirmar">
                ¿Quitar {original.titulo} de tu biblioteca? Se pierden tus horas y tu reseña.
                <button type="button" className="boton-peligro" onClick={borrar}>Sí, quitar</button>
                <button type="button" className="boton-texto" onClick={() => setConfirmarBorrado(false)}>Cancelar</button>
              </span>
            ) : (
              <button type="button" className="boton-borrar" onClick={() => setConfirmarBorrado(true)}>
                Quitar de la biblioteca
              </button>
            )}
          </div>
        </form>
      </section>
    </div>
  );
}

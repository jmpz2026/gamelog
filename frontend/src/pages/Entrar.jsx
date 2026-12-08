import { useState } from "react";
import { api } from "../api.js";
import { useSesion } from "../sesion.jsx";

// HU-01 y HU-02: entrar con el email o crear la cuenta.
export default function Entrar() {
  const { entrar } = useSesion();
  const [modo, setModo] = useState("entrar");
  const [email, setEmail] = useState("");
  const [nombre, setNombre] = useState("");
  const [error, setError] = useState("");
  const [cargando, setCargando] = useState(false);

  async function enviar(e) {
    e.preventDefault();
    setError("");
    setCargando(true);
    try {
      const jugador = modo === "entrar" ? await api.entrar(email.trim()) : await api.registrar(nombre.trim(), email.trim());
      entrar(jugador);
    } catch (err) {
      if (modo === "entrar" && err.status === 404) {
        setError("Ese email no tiene cuenta todavía. Crea una con el mismo email.");
        setModo("registro");
      } else {
        setError(err.message);
      }
    } finally {
      setCargando(false);
    }
  }

  const registro = modo === "registro";
  return (
    <div className="entrar-fondo">
      <section className="entrar-panel" aria-labelledby="titulo-entrar">
        <div className="marca marca-grande">
          <span className="marca-icono" aria-hidden="true" />
          GameLog
        </div>
        <h1 id="titulo-entrar">{registro ? "Crea tu biblioteca" : "Entra a tu biblioteca"}</h1>
        <p className="entrar-sub">
          Lo que estás jugando, lo que tienes pendiente y lo que ya terminaste, con tus horas y tus reseñas.
        </p>

        <form onSubmit={enviar} className="formulario">
          {registro && (
            <label>
              Nombre
              <input value={nombre} onChange={(e) => setNombre(e.target.value)} required minLength={2} maxLength={50} autoComplete="nickname" />
            </label>
          )}
          <label>
            Email
            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required maxLength={120} autoComplete="email" />
          </label>
          {error && (
            <p className="aviso-error" role="alert">
              {error}
            </p>
          )}
          <button className="boton-accion" disabled={cargando}>
            {cargando ? "Un momento…" : registro ? "Crear cuenta" : "Entrar"}
          </button>
        </form>

        <p className="entrar-cambio">
          {registro ? "¿Ya tienes cuenta? " : "¿Primera vez aquí? "}
          <button className="boton-texto enlace" onClick={() => { setModo(registro ? "entrar" : "registro"); setError(""); }}>
            {registro ? "Entrar" : "Crear cuenta"}
          </button>
        </p>
      </section>
    </div>
  );
}

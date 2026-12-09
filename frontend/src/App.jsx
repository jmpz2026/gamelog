import { Navigate, NavLink, Route, Routes } from "react-router-dom";
import { useSesion } from "./sesion.jsx";
import Entrar from "./pages/Entrar.jsx";
import Biblioteca from "./pages/Biblioteca.jsx";
import JuegoForm from "./pages/JuegoForm.jsx";
import Catalogo from "./pages/Catalogo.jsx";
import Estadisticas from "./pages/Estadisticas.jsx";
import Asistente from "./pages/Asistente.jsx";

function Privada({ children }) {
  const { jugador } = useSesion();
  return jugador ? children : <Navigate to="/entrar" replace />;
}

function BarraSuperior() {
  const { jugador, salir } = useSesion();
  return (
    <header className="barra">
      <div className="barra-interior">
        <NavLink to="/biblioteca" className="marca" aria-label="GameLog, ir a la biblioteca">
          <span className="marca-icono" aria-hidden="true" />
          GameLog
        </NavLink>
        <nav className="pestanas" aria-label="Secciones">
          <NavLink to="/biblioteca">Biblioteca</NavLink>
          <NavLink to="/catalogo">Catálogo</NavLink>
          <NavLink to="/estadisticas">Estadísticas</NavLink>
          <NavLink to="/asistente">Asistente</NavLink>
        </nav>
        <div className="perfil">
          <span className="avatar" aria-hidden="true">
            {jugador.nombre.charAt(0).toUpperCase()}
          </span>
          <span className="perfil-nombre">{jugador.nombre}</span>
          <button className="boton-texto" onClick={salir}>
            Salir
          </button>
        </div>
      </div>
    </header>
  );
}

export default function App() {
  const { jugador } = useSesion();
  return (
    <>
      {jugador && <BarraSuperior />}
      <main className={jugador ? "contenido" : ""}>
        <Routes>
          <Route path="/entrar" element={jugador ? <Navigate to="/biblioteca" replace /> : <Entrar />} />
          <Route path="/biblioteca" element={<Privada><Biblioteca /></Privada>} />
          <Route path="/catalogo" element={<Privada><Catalogo /></Privada>} />
          <Route path="/juego/nuevo" element={<Navigate to="/catalogo" replace />} />
          <Route path="/juego/:id" element={<Privada><JuegoForm /></Privada>} />
          <Route path="/estadisticas" element={<Privada><Estadisticas /></Privada>} />
          <Route path="/asistente" element={<Privada><Asistente /></Privada>} />
          <Route path="*" element={<Navigate to={jugador ? "/biblioteca" : "/entrar"} replace />} />
        </Routes>
      </main>
    </>
  );
}

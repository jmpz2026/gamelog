import { createContext, useContext, useState } from "react";

// HU-02 CA2: la sesión se recuerda en el navegador hasta que el jugador sale.
const CLAVE = "gamelog.jugador";
const SesionContext = createContext(null);

function leer() {
  try {
    return JSON.parse(localStorage.getItem(CLAVE));
  } catch {
    return null;
  }
}

export function SesionProvider({ children }) {
  const [jugador, setJugador] = useState(leer);

  const entrar = (j) => {
    localStorage.setItem(CLAVE, JSON.stringify(j));
    setJugador(j);
  };
  const salir = () => {
    localStorage.removeItem(CLAVE);
    setJugador(null);
  };

  return <SesionContext.Provider value={{ jugador, entrar, salir }}>{children}</SesionContext.Provider>;
}

export const useSesion = () => useContext(SesionContext);

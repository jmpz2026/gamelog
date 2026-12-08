import { useState } from "react";

// Matiz estable por título, para que cada juego sin portada tenga "su" color.
function matiz(texto) {
  let h = 0;
  for (const c of texto) h = (h * 31 + c.charCodeAt(0)) % 360;
  return h;
}

/** Portada vertical del juego; si no hay URL (o falla), un fondo con el título. */
export default function Portada({ juego, className = "" }) {
  const [rota, setRota] = useState(false);
  if (juego.portadaUrl && !rota) {
    return (
      <img
        className={`portada ${className}`}
        src={juego.portadaUrl}
        alt={`Portada de ${juego.titulo}`}
        loading="lazy"
        onError={() => setRota(true)}
      />
    );
  }
  const h = matiz(juego.titulo);
  return (
    <div
      className={`portada portada-vacia ${className}`}
      style={{ background: `linear-gradient(160deg, hsl(${h} 45% 32%), hsl(${(h + 40) % 360} 50% 14%))` }}
      role="img"
      aria-label={`Sin portada: ${juego.titulo}`}
    >
      <span>{juego.titulo}</span>
    </div>
  );
}

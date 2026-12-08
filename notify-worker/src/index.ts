/**
 * gamelog-notify — Worker serverless de Cloudflare que envía los correos de GameLog.
 *
 * Contrato (specs/001-gamelog/plan.md):
 *   POST /notify   header X-Notify-Secret
 *   { tipo: "BIENVENIDA" | "JUEGO_TERMINADO", para, nombre, datos }
 * Respuestas: 202 enviado · 400 cuerpo inválido · 401 secreto incorrecto · 502 falló Brevo.
 */

export interface Env {
  BREVO_API_KEY: string;
  NOTIFY_SECRET: string;
  REMITENTE_EMAIL: string;
  REMITENTE_NOMBRE: string;
}

type Tipo = "BIENVENIDA" | "JUEGO_TERMINADO";

interface Pedido {
  tipo: Tipo;
  para: string;
  nombre: string;
  datos?: { titulo?: string; horas?: number; puntuacion?: number | null };
}

interface Correo {
  asunto: string;
  html: string;
}

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function json(status: number, body: unknown): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "content-type": "application/json; charset=utf-8" },
  });
}

/** Comparación en tiempo constante para no filtrar el secreto por tiempos de respuesta. */
function iguales(a: string, b: string): boolean {
  if (a.length !== b.length) return false;
  let diff = 0;
  for (let i = 0; i < a.length; i++) diff |= a.charCodeAt(i) ^ b.charCodeAt(i);
  return diff === 0;
}

/** Escapa texto del usuario antes de meterlo en el HTML del correo. */
function esc(s: unknown): string {
  return String(s ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function validar(p: unknown): Pedido | string {
  if (typeof p !== "object" || p === null) return "El cuerpo debe ser un objeto JSON";
  const o = p as Record<string, unknown>;
  if (o.tipo !== "BIENVENIDA" && o.tipo !== "JUEGO_TERMINADO") return "tipo debe ser BIENVENIDA o JUEGO_TERMINADO";
  if (typeof o.para !== "string" || !EMAIL_RE.test(o.para)) return "para debe ser un email válido";
  if (typeof o.nombre !== "string" || o.nombre.trim() === "") return "nombre es obligatorio";
  if (o.tipo === "JUEGO_TERMINADO") {
    const d = o.datos as Record<string, unknown> | undefined;
    if (!d || typeof d.titulo !== "string" || d.titulo.trim() === "") return "datos.titulo es obligatorio";
  }
  return o as unknown as Pedido;
}

/** Plantilla común con la paleta oscura de la app. */
function plantilla(titulo: string, cuerpo: string): string {
  return `<!doctype html>
<html><body style="margin:0;padding:0;background:#171a21;font-family:Arial,Helvetica,sans-serif;">
  <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background:#171a21;padding:32px 0;">
    <tr><td align="center">
      <table role="presentation" width="560" cellpadding="0" cellspacing="0" style="background:#1b2838;border-radius:4px;">
        <tr><td style="padding:20px 28px;background:#171a21;color:#66c0f4;font-size:22px;font-weight:bold;letter-spacing:2px;">
          GAMELOG
        </td></tr>
        <tr><td style="padding:28px;color:#c7d5e0;font-size:15px;line-height:1.6;">
          <h1 style="margin:0 0 16px;color:#ffffff;font-size:22px;">${titulo}</h1>
          ${cuerpo}
        </td></tr>
        <tr><td style="padding:16px 28px;color:#8f98a0;font-size:12px;border-top:1px solid #2a475e;">
          Recibes este correo porque tienes una cuenta en GameLog.
        </td></tr>
      </table>
    </td></tr>
  </table>
</body></html>`;
}

function armarCorreo(p: Pedido): Correo {
  const nombre = esc(p.nombre);
  if (p.tipo === "BIENVENIDA") {
    return {
      asunto: `¡Bienvenido a GameLog, ${p.nombre}!`,
      html: plantilla(
        `¡Hola, ${nombre}!`,
        `<p>Tu biblioteca ya está lista. Agrega tus juegos, marca cuáles estás jugando y
         cuáles terminaste, y lleva la cuenta de tus horas.</p>
         <p>Y si no sabes qué jugar, pregúntale al <b style="color:#66c0f4;">Asistente</b>.</p>`,
      ),
    };
  }
  const d = p.datos ?? {};
  const titulo = esc(d.titulo);
  const nota =
    d.puntuacion != null
      ? `<tr><td style="padding:6px 0;color:#8f98a0;">Tu puntuación</td>
             <td style="padding:6px 0;color:#a4d007;font-weight:bold;">${esc(d.puntuacion)}/10</td></tr>`
      : "";
  return {
    asunto: `🏆 ¡Terminaste ${d.titulo}!`,
    html: plantilla(
      `¡Logro desbloqueado: terminaste ${titulo}!`,
      `<p>Felicitaciones, ${nombre}. Un juego menos en el backlog.</p>
       <table role="presentation" cellpadding="0" cellspacing="0" style="margin:16px 0;background:#2a475e;padding:12px 16px;border-radius:4px;width:100%;">
         <tr><td style="padding:6px 0;color:#8f98a0;">Horas jugadas</td>
             <td style="padding:6px 0;color:#ffffff;font-weight:bold;">${esc(d.horas ?? 0)} h</td></tr>
         ${nota}
       </table>
       <p>¿Cuál sigue? Revisa tu biblioteca.</p>`,
    ),
  };
}

async function enviarBrevo(env: Env, p: Pedido, c: Correo): Promise<Response> {
  return fetch("https://api.brevo.com/v3/smtp/email", {
    method: "POST",
    headers: {
      "api-key": env.BREVO_API_KEY,
      "content-type": "application/json",
      accept: "application/json",
    },
    body: JSON.stringify({
      sender: { email: env.REMITENTE_EMAIL, name: env.REMITENTE_NOMBRE || "GameLog" },
      to: [{ email: p.para, name: p.nombre }],
      subject: c.asunto,
      htmlContent: c.html,
    }),
  });
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const url = new URL(request.url);

    if (request.method === "GET" && url.pathname === "/") {
      return json(200, { servicio: "gamelog-notify", estado: "ok" });
    }
    if (url.pathname !== "/notify") return json(404, { error: "Ruta no encontrada" });
    if (request.method !== "POST") return json(405, { error: "Usa POST" });

    if (!env.NOTIFY_SECRET || !iguales(request.headers.get("X-Notify-Secret") ?? "", env.NOTIFY_SECRET)) {
      return json(401, { error: "Secreto incorrecto" });
    }

    let cuerpo: unknown;
    try {
      cuerpo = await request.json();
    } catch {
      return json(400, { error: "JSON inválido" });
    }
    const pedido = validar(cuerpo);
    if (typeof pedido === "string") return json(400, { error: pedido });

    const correo = armarCorreo(pedido);
    const r = await enviarBrevo(env, pedido, correo);
    if (!r.ok) {
      const detalle = await r.text();
      console.error(`Brevo respondió ${r.status}: ${detalle}`);
      return json(502, { error: "No se pudo enviar el correo", brevo: r.status });
    }
    console.log(`Correo ${pedido.tipo} enviado a ${pedido.para}`);
    return json(202, { enviado: true, tipo: pedido.tipo });
  },
} satisfies ExportedHandler<Env>;

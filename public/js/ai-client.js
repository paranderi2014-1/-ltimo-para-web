/**
 * Cliente de Inteligencia Artificial LEX IA Paraguay (www.lexiapy.com)
 * Conecta con la función serverless /api/chat (Gemini API en Vercel) y activa respaldo normativo PY si no hay endpoint activo.
 */

import { OFFICIAL_PORTAL_SOURCES, sourceById } from "./lexiaprompt-catalog.js";
import { CURRENT_JORNAL_MINIMO, formatGuaranies } from "./legal-engine.js";

function buildLinksLocal(query) {
  const q = String(query || "").toLowerCase();
  const list = [];
  const push = (id) => {
    const s = sourceById(id);
    if (!list.some((i) => i.url === s.url)) list.push({ title: s.shortName, url: s.url, tag: s.category });
  };
  if (/tasa|ingreso|honorario|arancel|1376/.test(q)) push("csj_ingresos");
  if (/expediente|juicio|causa|csj|plazo|vigilancia/.test(q)) {
    push("csj_gestion");
    push("csj_portal");
  }
  if (/fallo|sentencia|jurisprudencia|acuerdo/.test(q)) push("csj_jurisprudencia");
  if (/login|judisoft|electron/.test(q)) push("csj_login");
  push("bacn");
  push("csj_legislacion");
  push("pj");
  return list.slice(0, 6);
}

export function buildClientFallbackReply(prompt, contextType = "chat") {
  const q = String(prompt || "").toLowerCase();
  const verificationLinks = buildLinksLocal(prompt);

  if (contextType === "vigilancia" || /expediente|juzgado|traslado|embargo|autos para sentencia/.test(q)) {
    return {
      ok: true,
      mode: "local_fallback",
      text:
        "DIAGNÓSTICO PROCESAL PARAGUAY (Ley N° 1337/88 C.P.C.):\n\n" +
        "• Verificación de Plazos (Art. 147 C.P.C.): Los plazos procesales se computan por días hábiles excluyendo sábados, domingos y feriados judiciales.\n" +
        "• Juicios Ejecutivos (Arts. 443 y 451 C.P.C.): Trabado el embargo e intimado el deudor, corren 5 días perentorios para oponer excepciones legítimas.\n" +
        "• Excepciones Previas (Art. 235 C.P.C.): Traslado por 6 días perentorios.\n" +
        "• Sentencia Definitiva (Art. 162 inc. c C.P.C.): Plazo ordinario de 40 días hábiles en Primera Instancia.\n\n" +
        "Contrastá el despacho actual en CSJ Gestión (https://www.csj.gov.py/gestion/) y Judisoft (https://apps.csj.gov.py/login).",
      citation: "Arts. 147, 162, 235 y 451 C.P.C. • Motor Normativo LEX IA (www.lexiapy.com)",
      verificationLinks
    };
  }

  if (/honorario|1376|arancel/.test(q)) {
    return {
      ok: true,
      mode: "local_fallback",
      text:
        "Conforme a la Ley N° 1376/88 (Arancel de Abogados y Procuradores del Paraguay):\n\n" +
        "1. Primera Instancia (Art. 32): Del 5% al 20% sobre el valor del litigio o condena.\n" +
        "2. Segunda Instancia (Art. 33): Entre el 25% y el 35% de lo regulado para Primera Instancia.\n" +
        "3. Juicios Ejecutivos (Art. 34): Reducción a un tercio con piso mínimo del 8%.\n" +
        `4. Sin Cuantía (Arts. 44 y ss.): Cómputo en jornales mínimos vigentes (${formatGuaranies(CURRENT_JORNAL_MINIMO)} diarios según Res. MTESS N° 670/2026).\n\n` +
        "Verificación oficial en BACN: https://www.bacn.gov.py/leyes-paraguayas",
      citation: "Arts. 32, 33, 34 y 44 Ley N° 1376/88 • www.lexiapy.com",
      verificationLinks
    };
  }

  if (/despido|laboral|213|liquidacion|indemniz|preaviso/.test(q)) {
    return {
      ok: true,
      mode: "local_fallback",
      text:
        "Código del Trabajo del Paraguay (Ley N° 213/93):\n\n" +
        "• Preaviso (Art. 87): Hasta 1 año (30 días), 1-5 años (45 días), 5-10 años (60 días), más de 10 años (90 días).\n" +
        "• Indemnización por Despido Injustificado (Art. 91): 15 salarios diarios por año o fracción mayor a 6 meses.\n" +
        "• Aguinaldo Proporcional (Art. 243): Doceava parte de las remuneraciones del año.\n" +
        "• Vacaciones (Arts. 218 y 224): 12, 18 o 30 días hábiles según antigüedad.\n" +
        "• Estabilidad Especial (Art. 94): A partir de los 10 años de servicio continuo.",
      citation: "Ley N° 213/93 Código del Trabajo • www.lexiapy.com",
      verificationLinks
    };
  }

  if (/jornal|mtess|salario|multa|1989/.test(q)) {
    return {
      ok: true,
      mode: "local_fallback",
      text:
        `Valores MTESS Vigentes: Jornal mínimo diario de ${formatGuaranies(CURRENT_JORNAL_MINIMO)} (Salario mínimo mensual base: Gs. 3.512.310) conforme Res. MTESS N° 670/2026.\n\n` +
        "Las infracciones del Decreto N° 1989/24 se gradúan en 3 jornales (Leve), 10 jornales (Grave) y 25 jornales (Gravísima) por trabajador.",
      citation: "Res. MTESS N° 670/2026 y Dec. 1989/24 • www.lexiapy.com",
      verificationLinks
    };
  }

  return {
    ok: true,
    mode: "local_fallback",
    text:
      `Orientación normativa LEX IA Paraguay sobre "${String(prompt || "").slice(0, 120)}":\n\n` +
      "Encuadrá el caso en la Constitución Nacional (1992) y las leyes vigentes aplicables (Código Civil Ley 1183/85, C.P.C. Ley 1337/88, Ley Laboral 213/93 o Código de la Niñez Ley 1680/01).\n\n" +
      "Supervisión Humana Primero: Contrastá los artículos y acordadas vigentes en BACN (https://www.bacn.gov.py/leyes-paraguayas) y CSJ Legislación (https://www.csj.gov.py/legislacion/).",
    citation: "Corpus Jurídico Paraguay • www.lexiapy.com",
    verificationLinks: verificationLinks.length
      ? verificationLinks
      : OFFICIAL_PORTAL_SOURCES.slice(0, 4).map((s) => ({ title: s.shortName, url: s.url, tag: s.category }))
  };
}

export async function checkAiEndpointStatus() {
  try {
    const res = await fetch("/api/chat", { method: "GET" });
    if (!res.ok) throw new Error("HTTP " + res.status);
    const data = await res.json();
    return {
      online: true,
      mode: data.mode || "local_fallback",
      model: data.model || "motor-normativo-py"
    };
  } catch {
    return {
      online: false,
      mode: "local_fallback",
      model: "motor-normativo-py"
    };
  }
}

export async function queryLexiaAi({ prompt, contextType = "chat", history = [] }) {
  try {
    const res = await fetch("/api/chat", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ prompt, contextType, history })
    });
    if (!res.ok) {
      throw new Error(`HTTP ${res.status}`);
    }
    const data = await res.json();
    if (data && data.ok && data.text) {
      return data;
    }
    throw new Error("Respuesta vacía");
  } catch {
    return buildClientFallbackReply(prompt, contextType);
  }
}

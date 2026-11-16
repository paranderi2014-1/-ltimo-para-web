/**
 * LEX IA Paraguay (www.lexiapy.com) — Vercel Serverless Function
 * Endpoint: POST /api/chat (y GET /api/chat para diagnóstico de estado)
 *
 * Conecta de forma segura con Google Gemini API usando process.env.GEMINI_API_KEY
 * y activa respaldo jurídico paraguayo determinista cuando la clave no está definida
 * o la red externa falla.
 */

const OFFICIAL_SOURCES = {
  bacn: { title: "BACN — Leyes Paraguayas", url: "https://www.bacn.gov.py/leyes-paraguayas", tag: "BACN" },
  pj: { title: "Poder Judicial del Paraguay", url: "https://www.pj.gov.py/", tag: "PJ" },
  csj_gestion: { title: "CSJ — Gestión Judicial", url: "https://www.csj.gov.py/gestion/", tag: "CSJ" },
  csj_portal: { title: "CSJ — Portal Oficial", url: "https://www.csj.gov.py/portal", tag: "CSJ" },
  csj_login: { title: "CSJ — Acceso Judisoft / Login", url: "https://apps.csj.gov.py/login", tag: "CSJ" },
  csj_ingresos: { title: "CSJ — Ingresos Judiciales", url: "https://apps.csj.gov.py/ingresos-judiciales", tag: "CSJ" },
  csj_jurisprudencia: { title: "CSJ — Jurisprudencia", url: "https://www.csj.gov.py/jurisprudencia/", tag: "CSJ" },
  csj_legislacion: { title: "CSJ — Legislación y Digesto", url: "https://www.csj.gov.py/legislacion/", tag: "CSJ" }
};

const SYSTEM_INSTRUCTION = [
  "Eres Lexia, el asistente jurídico inteligente oficial de www.lexiapy.com (LEX IA Paraguay).",
  "ROL Y JURISDICCIÓN EXCLUSIVA:",
  "Tu única jurisdicción válida es el ordenamiento jurídico vigente de la República del Paraguay.",
  "DEBES fundamentar y citar de forma estricta y verificable las leyes, códigos, artículos, decretos, resoluciones o acordadas paraguayas aplicables:",
  "- Constitución Nacional de la República del Paraguay (1992)",
  "- Ley N° 1376/88 (Arancel de Honorarios de Abogados y Procuradores)",
  "- Ley N° 213/93 (Código del Trabajo), Res. MTESS N° 670/2026 (Jornal mínimo Gs. 117.077; Salario mínimo Gs. 3.512.310) y Decreto N° 1989/24",
  "- Ley N° 1183/85 (Código Civil Paraguayo)",
  "- Ley N° 1337/88 (Código Procesal Civil - C.P.C.)",
  "- Ley N° 1286/98 (Código Procesal Penal) y Ley N° 1160/97 (Código Penal)",
  "- Ley N° 1680/01 (Código de la Niñez y la Adolescencia) y Ley N° 6486/20",
  "- Ley N° 5777/16, Ley N° 1334/98 (Defensa del Consumidor / SEDECO), Ley N° 7021/22 (DNCP) y Ley N° 7593/25 (Protección de Datos Personales).",
  "",
  "FUENTES OFICIALES OBLIGATORIAS DE ANCLAJE:",
  "1. BACN - Leyes Paraguayas: https://www.bacn.gov.py/leyes-paraguayas",
  "2. Poder Judicial del Paraguay: https://www.pj.gov.py/",
  "3. CSJ - Gestión: https://www.csj.gov.py/gestion/",
  "4. CSJ - Portal Oficial: https://www.csj.gov.py/portal",
  "5. CSJ - Aplicaciones / Login: https://apps.csj.gov.py/login",
  "6. CSJ - Ingresos Judiciales: https://apps.csj.gov.py/ingresos-judiciales",
  "7. CSJ - Jurisprudencia: https://www.csj.gov.py/jurisprudencia/",
  "8. CSJ - Legislación: https://www.csj.gov.py/legislacion/",
  "",
  "REGLAS ESTRICTAS DE RESPUESTA Y CONTROL DE ALUCINACIONES:",
  "1. Responde estrictamente citando legislación paraguaya vigente (Ley/Código + Artículo específico cuando sea verificable).",
  "2. PROHIBIDO inventar números de leyes, artículos, acordadas, fallos, expedientes, plazos o montos.",
  "3. SI LA CONSULTA NO TIENE FUNDAMENTO LEGAL EN PARAGUAY (por ejemplo, trata de legislación extranjera sin nexo paraguayo, temas ajenos al derecho positivo paraguayo o supuestos sin norma paraguaya identificable), NO improvises ni apliques normas extranjeras como vigentes en Paraguay: indícalo expresamente y sugiere verificar en los enlaces oficiales proporcionados en este contexto (especialmente BACN https://www.bacn.gov.py/leyes-paraguayas, CSJ Legislación https://www.csj.gov.py/legislacion/, CSJ Jurisprudencia https://www.csj.gov.py/jurisprudencia/ y Poder Judicial https://www.pj.gov.py/).",
  "4. Cierra siempre recordando el principio de Supervisión Humana Primero: la IA es un asistente de apoyo y el abogado matriculado debe validar toda cita con fuentes oficiales."
].join("\n");

function buildVerificationLinksForQuery(query) {
  const q = String(query || "").toLowerCase();
  const selected = [];
  const add = (src) => {
    if (!selected.some((item) => item.url === src.url)) selected.push(src);
  };

  if (/tasa|ingreso|arancel|honorario|1376/.test(q)) add(OFFICIAL_SOURCES.csj_ingresos);
  if (/expediente|juicio|causa|csj|plazo|vigilancia|audiencia|juzgado/.test(q)) {
    add(OFFICIAL_SOURCES.csj_gestion);
    add(OFFICIAL_SOURCES.csj_portal);
  }
  if (/fallo|sentencia|jurisprudencia|acuerdo|sala/.test(q)) add(OFFICIAL_SOURCES.csj_jurisprudencia);
  if (/login|judisoft|electron|presentacion/.test(q)) add(OFFICIAL_SOURCES.csj_login);

  add(OFFICIAL_SOURCES.bacn);
  add(OFFICIAL_SOURCES.csj_legislacion);
  add(OFFICIAL_SOURCES.pj);
  return selected.slice(0, 6);
}

function buildLocalLegalFallback(prompt, contextType = "chat") {
  const q = String(prompt || "").toLowerCase().trim();
  const links = buildVerificationLinksForQuery(prompt);

  if (contextType === "vigilancia" || /expediente|causa|juzgado|procesal|traslado|embargo|sentencia/.test(q)) {
    if (/embargo|intimacion|443|445|451|ejecutivo/.test(q)) {
      return {
        text:
          "DIAGNÓSTICO PROCESAL PARAGUAY (Ley N° 1337/88 C.P.C. — Juicio Ejecutivo):\n\n" +
          "1. Intimación y Embargo (Art. 443 y Art. 451 C.P.C.): Corresponde diligenciar mandamiento con Oficial de Justicia y trabar embargo preventivo/ejecutivo sobre bienes suficientes.\n" +
          "2. Plazo para Excepciones: Citado de remate el deudor, corre un plazo perentorio de 5 días hábiles para oponer excepciones legítimas (pago documentado, prescripción, falsedad o inhabilidad de título; Art. 448 C.P.C.).\n" +
          "3. Diligencia sugerida: Verificar cédula de notificación, foliar en secretaría y verificar oficios ante DGRP / Registro de Automotores.\n\n" +
          "Verificación obligatoria: https://www.csj.gov.py/gestion/ y https://www.bacn.gov.py/leyes-paraguayas",
        citation: "Arts. 439, 443, 448 y 451 C.P.C. • Respaldo Normativo LEX IA (www.lexiapy.com)",
        links
      };
    }
    if (/excepcion|traslado|235/.test(q)) {
      return {
        text:
          "DIAGNÓSTICO PROCESAL URGENTE (Art. 235 C.P.C.):\n\n" +
          "• Corre traslado de excepciones previas por el término perentorio de 6 días hábiles desde la notificación por cédula o electrónica.\n" +
          "• Cómputo (Art. 147 C.P.C.): Se excluyen sábados, domingos y feriados judiciales.\n" +
          "• Sugerencia estratégica: Evacuar el traslado acompañando prueba documental pertinente dentro del plazo perentorio.\n\n" +
          "Verificar expediente en CSJ Gestión: https://www.csj.gov.py/gestion/",
        citation: "Arts. 147 y 235 del Código Procesal Civil • www.lexiapy.com",
        links
      };
    }
    if (/sentencia|autos|despacho|162|164/.test(q)) {
      return {
        text:
          "DIAGNÓSTICO DE CAUSA EN ESTADO DE SENTENCIA:\n\n" +
          "• Autos para Sentencia Definitiva (S.D.): Conforme al Art. 162 inc. c) del C.P.C., el plazo ordinario para dictar sentencia en Primera Instancia es de 40 días hábiles.\n" +
          "• Preclusión probatoria (Art. 164 C.P.C.): No se admiten nuevos escritos ni pruebas salvo medidas para mejor proveer dispuestas por el Juzgado.\n" +
          "• Monitoreo recomendado: Revisar novedades digitales en Judisoft / CSJ Gestión.\n\n" +
          "Portales oficiales: https://www.csj.gov.py/gestion/ y https://apps.csj.gov.py/login",
        citation: "Arts. 162 y 164 C.P.C. • LEX IA Paraguay",
        links
      };
    }
  }

  if (/honorario|1376|arancel|abogado|procurador/.test(q)) {
    return {
      text:
        "Conforme a la Ley N° 1376/88 (Arancel de Honorarios de Abogados y Procuradores de la República del Paraguay):\n\n" +
        "1. Primera Instancia (Art. 32): Regulación entre el 5% y el 20% sobre la cuantía del litigio o condena.\n" +
        "2. Segunda Instancia (Art. 33): Entre el 25% y el 35% del honorario correspondiente a Primera Instancia.\n" +
        "3. Juicios Ejecutivos (Art. 34): Reducción a un tercio, con piso legal mínimo del 8%.\n" +
        "4. Asuntos sin Cuantía (Arts. 44 y ss.): Cómputo en jornales mínimos legales (Jornal vigente: Gs. 117.077 según Res. MTESS N° 670/2026).\n\n" +
        "Verificar texto oficial en BACN: https://www.bacn.gov.py/leyes-paraguayas\n" +
        "Supervisión Humana Primero: Validar siempre con la calculadora oficial y criterio del profesional.",
      citation: "Arts. 32, 33, 34 y 44 Ley N° 1376/88 • www.lexiapy.com",
      links
    };
  }

  if (/despido|laboral|liquidacion|indemniz|preaviso|aguinaldo|vacacion|213/.test(q)) {
    return {
      text:
        "Bajo el Código del Trabajo de la República del Paraguay (Ley N° 213/93):\n\n" +
        "• Preaviso (Art. 87): Hasta 1 año: 30 días; de 1 a 5 años: 45 días; de 5 a 10 años: 60 días; más de 10 años: 90 días.\n" +
        "• Indemnización por Despido Injustificado (Art. 91): 15 salarios diarios por cada año de servicio o fracción superior a 6 meses.\n" +
        "• Estabilidad Especial (Art. 94): A los 10 años continuos con el mismo empleador se adquiere estabilidad reforzada.\n" +
        "• Aguinaldo Proporcional (Art. 243): Doceava parte de las remuneraciones devengadas en el año.\n" +
        "• Vacaciones Causadas (Arts. 218 y 224): 12, 18 o 30 días hábiles según antigüedad.\n\n" +
        "Normativa oficial: https://www.bacn.gov.py/leyes-paraguayas",
      citation: "Arts. 87, 91, 94, 218 y 243 Ley N° 213/93 • www.lexiapy.com",
      links
    };
  }

  if (/jornal|salario|mtess|multa|1989/.test(q)) {
    return {
      text:
        "Parámetros Laborales Vigentes en Paraguay (Res. MTESS N° 670/2026):\n\n" +
        "• Jornal Mínimo Legal: Gs. 117.077 por día.\n" +
        "• Salario Mínimo Base (30 días): Gs. 3.512.310 mensuales.\n" +
        "• Multas Administrativas MTESS (Decreto N° 1989/24): Sanciones calculadas por cada trabajador afectado en escala Leve (3 jornales), Grave (10 jornales) o Gravísima (25 jornales).\n\n" +
        "Fuentes de verificación: https://www.pj.gov.py/ y https://www.bacn.gov.py/leyes-paraguayas",
      citation: "Res. MTESS N° 670/2026 y Decreto 1989/24 • www.lexiapy.com",
      links
    };
  }

  if (/pagare|cheque|439|titulo|intereses/.test(q)) {
    return {
      text:
        "Juicios Ejecutivos según el Código Procesal Civil (Ley N° 1337/88):\n\n" +
        "• Títulos Ejecutivos (Art. 439): Pagarés a la orden, cheques protestados, letras de cambio, instrumentos públicos y documentos privados reconocidos.\n" +
        "• Preparación de la Vía (Art. 442): Citación por 3 días para reconocimiento de firma cuando el documento privado carece de certificación.\n" +
        "• Intimación, Embargo y Excepciones (Arts. 448 y 451): 5 días perentorios para oponer excepciones legítimas desde la citación de remate.\n\n" +
        "Cotejar normativa en: https://www.csj.gov.py/legislacion/",
      citation: "Arts. 439, 442, 448 y 451 C.P.C. • www.lexiapy.com",
      links
    };
  }

  if (/alimento|ninez|niñez|1680|custodia|guarda|adopcion/.test(q)) {
    return {
      text:
        "Derecho de la Niñez y Adolescencia en Paraguay (Ley N° 1680/01 y Ley N° 6486/20):\n\n" +
        "• Principio Rector (Art. 3 Ley 1680/01): Interés Superior del Niño en toda decisión administrativa o judicial.\n" +
        "• Asistencia Alimenticia (Arts. 97 y 185): Obligación alimentaria de ambos progenitores acorde al caudal económico y necesidades del niño/adolescente; la cuota corre desde la interposición de la demanda.\n" +
        "• Adopción y Cuidados Alternativos: Regidos por la Ley N° 6486/20 con intervención del Centro de Adopciones.\n\n" +
        "Fuentes oficiales: https://www.bacn.gov.py/leyes-paraguayas y https://www.csj.gov.py/portal",
      citation: "Ley N° 1680/01 y Ley N° 6486/20 • www.lexiapy.com",
      links
    };
  }

  if (/consumidor|sedeco|1334|alquiler|locacion|1183|contrato/.test(q)) {
    return {
      text:
        "Marco Civil y de Defensa del Consumidor en Paraguay:\n\n" +
        "• Locación y Contratos (Ley N° 1183/85 Código Civil): Fuerza obligatoria de los contratos (Art. 715) y régimen de locación (Arts. 803 y ss.).\n" +
        "• Defensa del Consumidor (Ley N° 1334/98): Nulidad de cláusulas abusivas (Art. 28), deber de información veraz y reclamo administrativo ante SEDECO (Art. 39).\n\n" +
        "Verificar artículos vigentes en: https://www.bacn.gov.py/leyes-paraguayas y https://www.csj.gov.py/jurisprudencia/",
      citation: "Ley N° 1183/85 y Ley N° 1334/98 • www.lexiapy.com",
      links
    };
  }

  if (/amparo|inconstitucional|132|134|constitucion/.test(q)) {
    return {
      text:
        "Garantías Constitucionales en la República del Paraguay (Constitución Nacional 1992):\n\n" +
        "• Inconstitucionalidad (Art. 132 y Art. 260 CN): Competencia exclusiva de la Sala Constitucional de la Corte Suprema de Justicia contra leyes o sentencias arbitrarias.\n" +
        "• Amparo (Art. 134 CN): Procede por acto u omisión manifiestamente ilegítima ante lesión urgente cuando no exista vía ordinaria eficaz.\n" +
        "• Debido Proceso (Arts. 16 y 17 CN): Defensa inviolable en juicio y tutela judicial efectiva.\n\n" +
        "Consultar fallos oficiales: https://www.csj.gov.py/jurisprudencia/ y https://www.bacn.gov.py/leyes-paraguayas",
      citation: "Arts. 16, 17, 132 y 134 Constitución Nacional (1992) • www.lexiapy.com",
      links
    };
  }

  return {
    text:
      `Análisis de verificación normativa LEX IA Paraguay sobre "${String(prompt || "").slice(0, 140)}":\n\n` +
      "No se identificó un encuadre específico automático o fundamento legal directo en la legislación paraguaya cargada para esta consulta.\n\n" +
      "Recomendación obligatoria: Verificá si existe normativa o acordada aplicable directamente en las fuentes oficiales de la República del Paraguay:\n" +
      "• BACN (Leyes Paraguayas): https://www.bacn.gov.py/leyes-paraguayas\n" +
      "• CSJ Legislación y Digesto: https://www.csj.gov.py/legislacion/\n" +
      "• CSJ Jurisprudencia: https://www.csj.gov.py/jurisprudencia/\n" +
      "• Poder Judicial del Paraguay: https://www.pj.gov.py/\n\n" +
      "Supervisión Humana Primero: La IA asiste; el abogado matriculado debe validar toda norma y plazo en fuentes oficiales.",
    citation: "Verificación Oficial Obligatoria (BACN · CSJ · PJ) • www.lexiapy.com",
    links
  };
}

function normalizeHistory(history) {
  if (!Array.isArray(history)) return [];
  return history
    .slice(-8)
    .filter((item) => item && typeof item.text === "string" && item.text.trim().length > 0)
    .map((item) => ({
      role: item.sender === "user" ? "user" : "model",
      parts: [{ text: item.text.slice(0, 2000) }]
    }));
}

async function callGeminiApi(prompt, history, contextType, apiKey, modelName) {
  const endpoint = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(modelName)}:generateContent?key=${encodeURIComponent(apiKey)}`;
  const contextLinks = buildVerificationLinksForQuery(prompt)
    .map((src) => `- ${src.title}: ${src.url}`)
    .join("\n");

  const contents = [
    ...normalizeHistory(history),
    {
      role: "user",
      parts: [
        {
          text:
            `Contexto de módulo: ${contextType || "consulta_general"}.\n` +
            `Enlaces oficiales de contexto en Paraguay:\n${contextLinks}\n\n` +
            `Consulta del usuario en www.lexiapy.com:\n${prompt}\n\n` +
            "Instrucción obligatoria: Responde citando estrictamente legislación paraguaya vigente. Si la consulta no tiene fundamento legal en Paraguay o excede el marco normativo paraguayo verificable, indícalo con claridad y sugiere verificar directamente en los enlaces oficiales del contexto (BACN, CSJ, Poder Judicial)."
        }
      ]
    }
  ];

  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), 22000);

  try {
    const response = await fetch(endpoint, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      signal: controller.signal,
      body: JSON.stringify({
        systemInstruction: {
          parts: [{ text: SYSTEM_INSTRUCTION }]
        },
        contents,
        generationConfig: {
          temperature: 0.25,
          maxOutputTokens: 1400
        }
      })
    });

    if (!response.ok) {
      const errorText = await response.text().catch(() => "");
      throw new Error(`Gemini HTTP ${response.status}: ${errorText.slice(0, 200)}`);
    }

    const payload = await response.json();
    const parts = payload?.candidates?.[0]?.content?.parts;
    const text = Array.isArray(parts)
      ? parts.map((p) => p?.text || "").join("").trim()
      : "";

    if (!text) {
      throw new Error("Gemini devolvió una respuesta vacía.");
    }

    return text;
  } finally {
    clearTimeout(timeout);
  }
}

async function handler(req, res) {
  res.setHeader("Content-Type", "application/json; charset=utf-8");

  if (req.method === "OPTIONS") {
    res.setHeader("Allow", "GET, POST, OPTIONS");
    return res.status(204).end();
  }

  const apiKey = (process.env.GEMINI_API_KEY || "").trim();
  const modelName = (process.env.GEMINI_MODEL || "gemini-2.5-flash").trim();

  if (req.method === "GET") {
    return res.status(200).json({
      ok: true,
      platform: "LEX IA Paraguay (www.lexiapy.com)",
      mode: apiKey ? "gemini_live" : "local_fallback",
      geminiConfigured: Boolean(apiKey),
      model: apiKey ? modelName : "motor-normativo-py-local"
    });
  }

  if (req.method !== "POST") {
    res.setHeader("Allow", "GET, POST, OPTIONS");
    return res.status(405).json({ ok: false, error: "Método no permitido. Use POST." });
  }

  let body = req.body;
  if (typeof body === "string") {
    try {
      body = JSON.parse(body);
    } catch {
      return res.status(400).json({ ok: false, error: "Cuerpo JSON inválido." });
    }
  }

  const prompt = String(body?.prompt || "").trim();
  const contextType = String(body?.contextType || "chat").trim();
  const history = body?.history;

  if (!prompt) {
    return res.status(400).json({ ok: false, error: "Ingresá una consulta jurídica antes de enviar." });
  }

  if (prompt.length > 6000) {
    return res.status(400).json({ ok: false, error: "La consulta excede el límite de 6000 caracteres." });
  }

  const links = buildVerificationLinksForQuery(prompt);

  if (apiKey) {
    try {
      const geminiText = await callGeminiApi(prompt, history, contextType, apiKey, modelName);
      return res.status(200).json({
        ok: true,
        mode: "gemini_live",
        model: modelName,
        text: geminiText,
        citation: `Gemini API (${modelName}) anclado a Fuentes Oficiales PY • www.lexiapy.com`,
        verificationLinks: links
      });
    } catch (error) {
      const fallback = buildLocalLegalFallback(prompt, contextType);
      return res.status(200).json({
        ok: true,
        mode: "local_fallback",
        fallbackReason: error.message || "Error temporal de conexión con Gemini",
        text: fallback.text,
        citation: fallback.citation,
        verificationLinks: fallback.links
      });
    }
  }

  const fallback = buildLocalLegalFallback(prompt, contextType);
  return res.status(200).json({
    ok: true,
    mode: "local_fallback",
    text: fallback.text,
    citation: fallback.citation,
    verificationLinks: fallback.links
  });
}

module.exports = handler;
module.exports.SYSTEM_INSTRUCTION = SYSTEM_INSTRUCTION;
module.exports.buildLocalLegalFallback = buildLocalLegalFallback;
module.exports.buildVerificationLinksForQuery = buildVerificationLinksForQuery;
module.exports.OFFICIAL_SOURCES = OFFICIAL_SOURCES;

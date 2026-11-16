/**
 * Vistas de Inicio (con Chat Lexia Protagonista + Calculadora en Vivo) y Asistente IA Completo
 */

import { DEFAULT_CHAT_SUGGESTIONS, MODULE_DIRECTORY, PLATFORM_DOMAIN } from "../legal-data.js";
import {
  CURRENT_JORNAL_MINIMO,
  calculateJudicialFee,
  calculateLaborSettlement,
  formatGuaranies,
  sanitizePositiveInt
} from "../legal-engine.js";
import { OFFICIAL_PORTAL_SOURCES } from "../lexiaprompt-catalog.js";
import { escapeHtml } from "../pdf-export.js";

export function renderChatMessagesHtml(messages, isLoading = false) {
  const listHtml = messages
    .map((msg) => {
      const isUser = msg.sender === "user";
      const linksHtml =
        !isUser && Array.isArray(msg.verificationLinks) && msg.verificationLinks.length
          ? `<div class="chat-links">
              <span class="chat-links-label">Verificar en fuentes oficiales PY:</span>
              ${msg.verificationLinks
                .map(
                  (l) =>
                    `<a class="official-chip" href="${escapeHtml(l.url)}" target="_blank" rel="noopener noreferrer">${escapeHtml(l.title)} ↗</a>`
                )
                .join("")}
            </div>`
          : "";

      return `
        <article class="chat-bubble ${isUser ? "is-user" : "is-assistant"}">
          <div class="chat-meta">
            <strong>${isUser ? "Tu consulta" : "Lexia IA · Paraguay"}</strong>
            ${msg.citation ? `<span class="chat-badge">${escapeHtml(msg.citation)}</span>` : ""}
          </div>
          <div class="chat-text">${escapeHtml(msg.text).replace(/\n/g, "<br>")}</div>
          ${linksHtml}
          ${
            !isUser
              ? `<div class="chat-bubble-actions">
                  <button type="button" class="btn-mini" data-copy-text="${escapeHtml(msg.text)}">Copiar respuesta</button>
                </div>`
              : ""
          }
        </article>`;
    })
    .join("");

  const typingHtml = isLoading
    ? `<article class="chat-bubble is-assistant is-loading">
        <div class="chat-meta"><strong>Lexia IA · Consultando normativa paraguaya</strong></div>
        <div class="typing-dots"><span></span><span></span><span></span> Analizando artículos vigentes en BACN y CSJ...</div>
      </article>`
    : "";

  return listHtml + typingHtml;
}

export function renderLiveCalculatorHtml(liveCalcState) {
  const isLaboral = liveCalcState.tab === "laboral";

  if (!isLaboral) {
    const amount = sanitizePositiveInt(liveCalcState.feeAmount, 120000000);
    const result = calculateJudicialFee({
      claimAmountGs: amount,
      matter: liveCalcState.feeMatter || "Civil y Comercial",
      instance: liveCalcState.feeInstance || "1ra Instancia (5% a 20%)"
    });
    return `
      <div class="calc-live-fields">
        <div class="field-group">
          <label class="field-label" for="home-fee-amount">Cuantía del litigio (Guaraníes)</label>
          <input id="home-fee-amount" type="number" min="0" step="500000" class="field" value="${amount}">
        </div>
        <div class="field-row-2">
          <div class="field-group">
            <label class="field-label" for="home-fee-instance">Instancia (Ley 1376/88)</label>
            <select id="home-fee-instance" class="field">
              <option value="1ra Instancia (5% a 20%)" ${liveCalcState.feeInstance === "1ra Instancia (5% a 20%)" ? "selected" : ""}>1ra Instancia (5% - 20%)</option>
              <option value="2da Instancia (Art. 33)" ${liveCalcState.feeInstance === "2da Instancia (Art. 33)" ? "selected" : ""}>2da Instancia (Art. 33)</option>
              <option value="Juicio Ejecutivo (Art. 34)" ${liveCalcState.feeInstance === "Juicio Ejecutivo (Art. 34)" ? "selected" : ""}>Juicio Ejecutivo (Art. 34)</option>
              <option value="Sin Cuantía (Arts. 44)" ${liveCalcState.feeInstance === "Sin Cuantía (Arts. 44)" ? "selected" : ""}>Sin Cuantía (50 Jornales)</option>
            </select>
          </div>
          <div class="field-group">
            <label class="field-label" for="home-fee-matter">Fuero / Materia</label>
            <select id="home-fee-matter" class="field">
              ${["Civil y Comercial", "Laboral", "Ejecutivo", "Familia / Niñez", "Administrativo"]
                .map((m) => `<option value="${m}" ${liveCalcState.feeMatter === m ? "selected" : ""}>${m}</option>`)
                .join("")}
            </select>
          </div>
        </div>
      </div>
      <div class="calc-result-box">
        <span class="calc-result-tag">${escapeHtml(result.legalArticle)}</span>
        <div class="calc-result-value" id="home-calc-output-val">${formatGuaranies(result.amountGuaranies)}</div>
        <div class="calc-result-sub">Rango legal: ${formatGuaranies(result.rangeMinGs)} a ${formatGuaranies(result.rangeMaxGs)} · Jornal vigente: ${formatGuaranies(CURRENT_JORNAL_MINIMO)}</div>
      </div>
      <div class="action-row">
        <button type="button" class="btn gold" id="home-save-calc">Guardar en Historial</button>
        <button type="button" class="btn" id="home-pdf-calc">Exportar PDF A4</button>
        <button type="button" class="btn ghost" data-go="calculadoras">Calculadora Completa →</button>
      </div>`;
  }

  const salary = sanitizePositiveInt(liveCalcState.laborSalary, 3512310);
  const years = sanitizePositiveInt(liveCalcState.laborYears, 3);
  const reason = liveCalcState.laborReason || "Despido Injustificado";
  const res = calculateLaborSettlement({
    monthlySalaryGs: salary,
    seniorityYears: years,
    seniorityDaysFraction: 0,
    departureReason: reason,
    unpaidMonthsCurrentYear: 10
  });

  return `
    <div class="calc-live-fields">
      <div class="field-row-2">
        <div class="field-group">
          <label class="field-label" for="home-labor-salary">Salario Mensual (Gs.)</label>
          <input id="home-labor-salary" type="number" min="0" step="100000" class="field" value="${salary}">
        </div>
        <div class="field-group">
          <label class="field-label" for="home-labor-years">Antigüedad (Años)</label>
          <input id="home-labor-years" type="number" min="0" max="50" class="field" value="${years}">
        </div>
      </div>
      <div class="field-group">
        <label class="field-label" for="home-labor-reason">Causal de Egreso (Ley N° 213/93)</label>
        <select id="home-labor-reason" class="field">
          ${["Despido Injustificado", "Renuncia Voluntaria", "Despido Justificado", "Vencimiento Contrato"]
            .map((r) => `<option value="${r}" ${reason === r ? "selected" : ""}>${r}</option>`)
            .join("")}
        </select>
      </div>
    </div>
    <div class="calc-result-box">
      <span class="calc-result-tag">Total Estimado Ley N° 213/93 (10 meses año en curso)</span>
      <div class="calc-result-value" id="home-calc-output-val">${formatGuaranies(res.totalSettlementGs)}</div>
      <div class="calc-result-sub">Preaviso: ${formatGuaranies(res.preavisoGs)} · Indemnización: ${formatGuaranies(res.indemnizacionGs)} · Aguinaldo/Vac.: ${formatGuaranies(res.aguinaldoProporcionalGs + res.vacacionesProporcionalesGs)}</div>
    </div>
    <div class="action-row">
      <button type="button" class="btn gold" id="home-save-calc">Guardar en Historial</button>
      <button type="button" class="btn" id="home-pdf-calc">Exportar PDF A4</button>
      <button type="button" class="btn ghost" data-go="calculadoras">Liquidación Detallada →</button>
    </div>`;
}

export function renderInicioView(appState, runtime) {
  const isPro = appState.preferences.profileMode === "profesional";
  const isDark = appState.preferences.useDarkTheme;
  const visibleModules = MODULE_DIRECTORY.filter((m) => isPro || !m.proOnly);
  const bannerImg = isDark ? "/images/lex_emblem_circle.jpg" : "/images/lex_banner_light.png";

  return `
    <section class="welcome">
      <div class="welcome-copy">
        <p class="eyebrow">PLATAFORMA JURÍDICA INTELIGENTE · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1>LEX IA Paraguay,<br><em>tu estudio jurídico en tiempo real.</em></h1>
        <p class="lead">Consultas con Lexia IA, generador LexiaPrompt, calculadoras vigentes (Ley 1376/88 y Ley 213/93), expedientes y acceso directo a los 8 portales oficiales de Paraguay.</p>
        <div class="action-row">
          <button type="button" class="primary" data-go="asistente">Abrir Lexia IA en Pantalla Completa →</button>
          <button type="button" class="btn-hero-secondary" data-go="lexiaprompt">Generar Prompt (LexiaPrompt)</button>
        </div>
      </div>
      <div class="welcome-media">
        <img src="${bannerImg}" alt="LEX IA Paraguay Plataforma Corporativa" class="hero-banner-img ${isDark ? "is-dark-emblem" : ""}">
        <div class="hero-caption">
          <span class="pill-live">${runtime.aiMode === "gemini_live" ? "● Gemini API Conectada" : "● Motor Normativo PY En Vivo"}</span>
          <small>Jornal Vigente: ${formatGuaranies(CURRENT_JORNAL_MINIMO)} · Res. MTESS 670/2026</small>
        </div>
      </div>
    </section>

    <section class="hero-workspace-grid">
      <!-- CHAT PROTAGONISTA LEXIA EN PORTADA -->
      <article class="panel chat-protagonist-card">
        <div class="panel-head-between">
          <div>
            <span class="tag">ASISTENTE LEXIA IA · DERECHO PARAGUAYO</span>
            <h2 class="section-inline-title">Consultá a Lexia en Tiempo Real</h2>
          </div>
          <div class="action-row-compact">
            <button type="button" class="btn-mini" id="home-chat-clear">Limpiar</button>
            <button type="button" class="btn-mini" data-go="asistente">Expandir ↗</button>
          </div>
        </div>

        <div class="chat-suggestions">
          ${DEFAULT_CHAT_SUGGESTIONS.slice(0, 4)
            .map((s) => `<button type="button" class="suggestion-chip" data-ask-lexia="${escapeHtml(s)}">${escapeHtml(s)}</button>`)
            .join("")}
        </div>

        <div class="chat-stream" id="home-chat-stream" aria-live="polite">
          ${renderChatMessagesHtml(appState.chatMessages, runtime.isChatLoading)}
        </div>

        <form class="chat-composer" id="home-chat-form">
          <textarea id="home-chat-input" class="field chat-textarea" rows="2" placeholder="Escribí tu consulta jurídica sobre leyes de Paraguay (ej. Art. 439 C.P.C., Ley 213/93, Ley 1376/88)..." required></textarea>
          <button type="submit" class="btn gold chat-submit-btn" ${runtime.isChatLoading ? "disabled" : ""}>
            ${runtime.isChatLoading ? "Analizando..." : "Consultar a Lexia ✦"}
          </button>
        </form>
      </article>

      <!-- CALCULADORA EN VIVO EN PORTADA -->
      <article class="panel live-calc-card">
        <div class="panel-head-between">
          <div>
            <span class="tag">CALCULADORA EN VIVO LEX IA</span>
            <h2 class="section-inline-title">Cálculo Instantáneo PY</h2>
          </div>
          <div class="segmented-tabs">
            <button type="button" class="seg-btn ${runtime.homeCalc.tab === "honorarios" ? "active" : ""}" data-home-calc-tab="honorarios">Ley 1376/88</button>
            <button type="button" class="seg-btn ${runtime.homeCalc.tab === "laboral" ? "active" : ""}" data-home-calc-tab="laboral">Ley 213/93</button>
          </div>
        </div>
        <div id="home-live-calc-body">
          ${renderLiveCalculatorHtml(runtime.homeCalc)}
        </div>
      </article>
    </section>

    <div class="section-heading">
      <div><p class="eyebrow">ACCESO RÁPIDO</p><h2>Herramientas Principales</h2></div>
      <span class="muted">Operación en tiempo real · ${PLATFORM_DOMAIN}</span>
    </div>
    <div class="quick-grid">
      <button type="button" class="quick-card" data-go="lexiaprompt"><span class="quick-icon">⚡</span><b>LexiaPrompt PY</b><small>Generador en 4 pasos con 14 plantillas oficiales</small><i>→</i></button>
      <button type="button" class="quick-card" data-go="calculadoras"><span class="quick-icon">∑</span><b>Calculadoras y PDF</b><small>Honorarios, liquidación laboral e informes A4</small><i>→</i></button>
      <button type="button" class="quick-card" data-go="jurisprudencia"><span class="quick-icon">§</span><b>Base Legal y Portales</b><small>10 leyes vigentes y 8 portales estatales PY</small><i>→</i></button>
      <button type="button" class="quick-card" data-go="manual"><span class="quick-icon">☰</span><b>Manual Completo</b><small>Explicación y guía paso a paso (9 capítulos)</small><i>→</i></button>
    </div>

    <div class="section-heading">
      <div><p class="eyebrow">ECOSISTEMA MODULAR</p><h2>Una plataforma, todas tus facultades jurídicas</h2></div>
      <span class="muted">Vista actual: <strong>${isPro ? "Profesional (Completa)" : "General"}</strong></span>
    </div>
    <div class="module-grid">
      ${visibleModules
        .map(
          (m) => `
          <button type="button" class="module-card" data-go="${m.id}">
            <div class="icon">${m.icon}</div>
            <b>${escapeHtml(m.title)}</b>
            <p>${escapeHtml(m.desc)}</p>
          </button>`
        )
        .join("")}
    </div>

    <section class="panel sources-strip">
      <div class="panel-head-between">
        <div>
          <span class="eyebrow">FUENTES OFICIALES OBLIGATORIAS DE ANCLAJE</span>
          <h3>Verificación Directa en Organismos de Paraguay</h3>
        </div>
        <button type="button" class="btn-mini" data-go="jurisprudencia">Ver detalle</button>
      </div>
      <div class="portal-pills-wrap">
        ${OFFICIAL_PORTAL_SOURCES.map(
          (src) =>
            `<a class="portal-pill-link" href="${escapeHtml(src.url)}" target="_blank" rel="noopener noreferrer">${escapeHtml(src.title)} ↗</a>`
        ).join("")}
      </div>
    </section>

    <div class="notice">
      <b>Supervisión Humana Primero</b>
      <span>LEX IA Paraguay (${PLATFORM_DOMAIN}) es un asistente de apoyo profesional adaptado al derecho paraguayo. Toda cita legal, cálculo arancelario, plazo procesal o borrador debe ser verificado con fuentes oficiales (BACN, Poder Judicial y CSJ) por un abogado matriculado.</span>
    </div>
  `;
}

export function renderAsistenteView(appState, runtime) {
  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">CHAT PRINCIPAL DE INTELIGENCIA ARTIFICIAL JURÍDICA · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Asistente Lexia IA Paraguay</h1>
        <p class="page-lead">Investigación y orientación jurídica en tiempo real fundamentada en la legislación paraguaya vigente y vinculada a las 8 fuentes oficiales del Estado.</p>
      </div>
      <div class="action-row">
        <button type="button" class="btn" id="full-chat-export">Exportar Consulta PDF</button>
        <button type="button" class="btn" id="full-chat-clear">Nueva Conversación</button>
      </div>
    </div>

    <div class="assistant-full-layout">
      <section class="panel assistant-main-panel">
        <div class="chat-suggestions">
          ${DEFAULT_CHAT_SUGGESTIONS.map(
            (s) => `<button type="button" class="suggestion-chip" data-ask-lexia="${escapeHtml(s)}">${escapeHtml(s)}</button>`
          ).join("")}
        </div>
        <div class="chat-stream chat-stream-tall" id="full-chat-stream" aria-live="polite">
          ${renderChatMessagesHtml(appState.chatMessages, runtime.isChatLoading)}
        </div>
        <form class="chat-composer" id="full-chat-form">
          <textarea id="full-chat-input" class="field chat-textarea" rows="3" placeholder="Formulá tu consulta jurídica detallando fuero, fechas, montos en Gs. o hechos..." required></textarea>
          <button type="submit" class="btn gold chat-submit-btn" ${runtime.isChatLoading ? "disabled" : ""}>
            ${runtime.isChatLoading ? "Consultando..." : "Enviar Consulta ✦"}
          </button>
        </form>
      </section>

      <aside class="panel assistant-side-panel">
        <span class="tag">ANCLAJE NORMATIVO OFICIAL</span>
        <h3>Portales Verificados</h3>
        <p class="muted-text">Cada respuesta de Lexia incluye enlaces directos a los repositorios oficiales del Paraguay para cotejo inmediato.</p>
        <div class="stack-sm">
          ${OFFICIAL_PORTAL_SOURCES.map(
            (src) => `
              <a class="source-mini-card" href="${escapeHtml(src.url)}" target="_blank" rel="noopener noreferrer">
                <div>
                  <strong>${escapeHtml(src.title)}</strong>
                  <small>${escapeHtml(src.category)}</small>
                </div>
                <span>↗</span>
              </a>`
          ).join("")}
        </div>
        <div class="notice compact">
          <b>Tip de Privacidad (Ley 7593/25)</b>
          <span>Evitá ingresar números de cédula o nombres completos reales. Si tenés un escrito extenso, usá primero la herramienta de Anonimización Local.</span>
        </div>
        <button type="button" class="btn full-width" data-go="lexiaprompt">Ir a LexiaPrompt (4 Pasos)</button>
      </aside>
    </div>
  `;
}

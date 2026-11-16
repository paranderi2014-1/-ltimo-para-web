/**
 * Vistas de Calculadoras Jurídicas + PDF y Legislación / Jurisprudencia CSJ
 */

import { PARAGUAYAN_LAWS, PLATFORM_DOMAIN } from "../legal-data.js";
import {
  CURRENT_JORNAL_MINIMO,
  JORNAL_RESOLUTION,
  SALARIO_MINIMO_LEGAL,
  calculateExecutiveInterest,
  calculateJudicialFee,
  calculateLaborSettlement,
  calculateMTESSFine,
  formatGuaranies,
  sanitizePositiveFloat,
  sanitizePositiveInt
} from "../legal-engine.js";
import { OFFICIAL_PORTAL_SOURCES } from "../lexiaprompt-catalog.js";
import { escapeHtml } from "../pdf-export.js";

export function renderCalculatorsView(appState, runtime) {
  const c = runtime.calculators;
  const tab = c.tab || "honorarios";

  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">CÁLCULO NORMATIVO EN TIEMPO REAL · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Calculadoras Jurídicas e Informes PDF</h1>
        <p class="page-lead">Honorarios profesionales (Ley N° 1376/88), liquidación laboral integral (Ley N° 213/93), intereses ejecutivos, multas MTESS y generación de informe formal A4/PDF. ${JORNAL_RESOLUTION}: <strong>${formatGuaranies(CURRENT_JORNAL_MINIMO)}</strong> diarios.</p>
      </div>
    </div>

    <div class="subtab-bar">
      <button type="button" class="subtab-btn ${tab === "honorarios" ? "active" : ""}" data-calc-tab="honorarios">Honorarios (Ley 1376/88)</button>
      <button type="button" class="subtab-btn ${tab === "laboral" ? "active" : ""}" data-calc-tab="laboral">Liquidación Laboral (Ley 213/93)</button>
      <button type="button" class="subtab-btn ${tab === "especiales" ? "active" : ""}" data-calc-tab="especiales">Intereses C.P.C. & Multas MTESS</button>
      <button type="button" class="subtab-btn ${tab === "historial" ? "active" : ""}" data-calc-tab="historial">Historial (${appState.calculationHistory.length})</button>
    </div>

    ${tab === "honorarios" ? renderHonorariosPanel(c) : ""}
    ${tab === "laboral" ? renderLaboralPanel(c) : ""}
    ${tab === "especiales" ? renderEspecialesPanel(c) : ""}
    ${tab === "historial" ? renderHistorialPanel(appState.calculationHistory) : ""}
  `;
}

export function renderHonorariosResultInner(c) {
  const amount = sanitizePositiveInt(c.feeAmount, 150000000);
  const res = calculateJudicialFee({
    claimAmountGs: amount,
    matter: c.feeMatter || "Civil y Comercial",
    instance: c.feeInstance || "1ra Instancia (5% a 20%)"
  });
  return `
    <span class="tag">${escapeHtml(res.legalArticle)}</span>
    <h3>${escapeHtml(res.title)}</h3>
    <div class="calc-big-metric">${formatGuaranies(res.amountGuaranies)}</div>
    <div class="breakdown-list">
      <div class="list-row"><span>Modalidad aplicada</span><strong>${escapeHtml(res.modality)}</strong></div>
      <div class="list-row"><span>Piso Mínimo Legal</span><strong>${formatGuaranies(res.rangeMinGs)}</strong></div>
      <div class="list-row"><span>Tope Máximo Legal</span><strong>${formatGuaranies(res.rangeMaxGs)}</strong></div>
      <div class="list-row"><span>Jornal Mínimo Referencia</span><strong>${formatGuaranies(CURRENT_JORNAL_MINIMO)}</strong></div>
    </div>
    <p class="muted-text">${escapeHtml(res.detailNotes)}</p>
    <div class="action-row">
      <button type="button" class="btn gold" id="calc-save-honorarios">Guardar en Historial</button>
      <button type="button" class="btn" id="calc-pdf-honorarios">Generar Informe PDF A4</button>
    </div>`;
}

function renderHonorariosPanel(c) {
  const amount = sanitizePositiveInt(c.feeAmount, 150000000);
  return `
    <div class="panel-grid">
      <section class="panel">
        <span class="tag">PARÁMETROS DE REGULACIÓN · LEY 1376/88</span>
        <h3>Datos del Proceso Judicial</h3>
        <label class="field-label" for="calc-fee-amount">Cuantía del litigio o condena (Guaraníes)</label>
        <input id="calc-fee-amount" type="number" min="0" step="500000" class="field" value="${amount}">

        <label class="field-label" for="calc-fee-matter">Materia o Fuero</label>
        <select id="calc-fee-matter" class="field">
          ${["Civil y Comercial", "Laboral", "Juicio Ejecutivo", "Sucesorio", "Niñez y Familia", "Contencioso-Administrativo"]
            .map((m) => `<option value="${m}" ${c.feeMatter === m ? "selected" : ""}>${m}</option>`)
            .join("")}
        </select>

        <label class="field-label" for="calc-fee-instance">Instancia / Modalidad Arancelaria</label>
        <select id="calc-fee-instance" class="field">
          ${[
            "1ra Instancia (5% a 20%)",
            "2da Instancia (Art. 33)",
            "Juicio Ejecutivo (Art. 34)",
            "Sin Cuantía (Arts. 44)"
          ]
            .map((inst) => `<option value="${inst}" ${c.feeInstance === inst ? "selected" : ""}>${inst}</option>`)
            .join("")}
        </select>
        <div class="notice compact">
          <b>Nota Arancelaria</b>
          <span>Para asuntos sin cuantía pecuniaria, se aplican 50 jornales mínimos vigentes (${formatGuaranies(CURRENT_JORNAL_MINIMO * 50)}).</span>
        </div>
      </section>

      <section class="panel" id="calc-honorarios-result">
        ${renderHonorariosResultInner(c)}
      </section>
    </div>`;
}

export function renderLaboralResultInner(c) {
  const res = calculateLaborSettlement({
    monthlySalaryGs: sanitizePositiveInt(c.laborSalary, SALARIO_MINIMO_LEGAL),
    seniorityYears: sanitizePositiveInt(c.laborYears, 3),
    seniorityDaysFraction: sanitizePositiveInt(c.laborFraction, 0),
    departureReason: c.laborReason || "Despido Injustificado",
    unpaidMonthsCurrentYear: sanitizePositiveInt(c.laborMonths, 10),
    extraHoursDaytime: sanitizePositiveInt(c.laborDayHours, 0),
    extraHoursNighttime: sanitizePositiveInt(c.laborNightHours, 0)
  });

  return `
    <span class="tag">LIQUIDACIÓN DETALLADA · LEY N° 213/93</span>
    <h3>Total Neto Estimado a Percibir</h3>
    <div class="calc-big-metric">${formatGuaranies(res.totalSettlementGs)}</div>
    <div class="breakdown-list">
      <div class="list-row">
        <div><strong>Salario Diario (base 30 días)</strong><small class="muted-text">Hora ordinaria: ${formatGuaranies(res.hourlyWage)}</small></div>
        <strong>${formatGuaranies(res.dailySalary)}</strong>
      </div>
      <div class="list-row">
        <div><strong>Preaviso (${res.preavisoDays} días)</strong><small class="muted-text">${escapeHtml(res.preavisoArticle)}</small></div>
        <strong>${formatGuaranies(res.preavisoGs)}</strong>
      </div>
      <div class="list-row">
        <div><strong>Indemnización (${res.indemnizacionDays} días)</strong><small class="muted-text">${escapeHtml(res.indemnizacionArticle)}</small></div>
        <strong>${formatGuaranies(res.indemnizacionGs)}</strong>
      </div>
      <div class="list-row">
        <div><strong>Aguinaldo Proporcional (${res.unpaidMonthsCurrentYear}/12)</strong><small class="muted-text">${escapeHtml(res.aguinaldoArticle)}</small></div>
        <strong>${formatGuaranies(res.aguinaldoProporcionalGs)}</strong>
      </div>
      <div class="list-row">
        <div><strong>Vacaciones Proporcionales (${res.vacacionesDays} d.)</strong><small class="muted-text">${escapeHtml(res.vacacionesArticle)}</small></div>
        <strong>${formatGuaranies(res.vacacionesProporcionalesGs)}</strong>
      </div>
      <div class="list-row">
        <div><strong>Horas Extraordinarias</strong><small class="muted-text">Arts. 234 y 235 C.T. (+50% diurna / +100% nocturna)</small></div>
        <strong>${formatGuaranies(res.horasExtrasGs)}</strong>
      </div>
    </div>
    <div class="action-row">
      <button type="button" class="btn gold" id="calc-save-laboral">Guardar Liquidación</button>
      <button type="button" class="btn" id="calc-pdf-laboral">Generar Informe PDF A4</button>
    </div>`;
}

function renderLaboralPanel(c) {
  return `
    <div class="panel-grid">
      <section class="panel">
        <span class="tag">PARÁMETROS LABORALES · CÓDIGO DEL TRABAJO</span>
        <h3>Datos de la Relación Laboral</h3>
        <label class="field-label" for="calc-labor-salary">Salario Mensual Bruto (Gs. — Mínimo vigente: ${formatGuaranies(SALARIO_MINIMO_LEGAL)})</label>
        <input id="calc-labor-salary" type="number" min="0" step="100000" class="field" value="${sanitizePositiveInt(c.laborSalary, SALARIO_MINIMO_LEGAL)}">

        <div class="field-row-2">
          <div class="field-group">
            <label class="field-label" for="calc-labor-years">Antigüedad (Años completos)</label>
            <input id="calc-labor-years" type="number" min="0" max="50" class="field" value="${sanitizePositiveInt(c.laborYears, 3)}">
          </div>
          <div class="field-group">
            <label class="field-label" for="calc-labor-fraction">Días adicionales fracción</label>
            <input id="calc-labor-fraction" type="number" min="0" max="364" class="field" value="${sanitizePositiveInt(c.laborFraction, 0)}">
          </div>
        </div>

        <label class="field-label" for="calc-labor-reason">Causal de Terminación</label>
        <select id="calc-labor-reason" class="field">
          ${["Despido Injustificado", "Despido Justificado", "Renuncia Voluntaria", "Vencimiento Contrato"]
            .map((r) => `<option value="${r}" ${c.laborReason === r ? "selected" : ""}>${r}</option>`)
            .join("")}
        </select>

        <div class="field-row-3">
          <div class="field-group">
            <label class="field-label" for="calc-labor-months">Meses año actual (1-12)</label>
            <input id="calc-labor-months" type="number" min="1" max="12" class="field" value="${sanitizePositiveInt(c.laborMonths, 10)}">
          </div>
          <div class="field-group">
            <label class="field-label" for="calc-labor-dayhrs">Hs. Extras Diurnas</label>
            <input id="calc-labor-dayhrs" type="number" min="0" class="field" value="${sanitizePositiveInt(c.laborDayHours, 0)}">
          </div>
          <div class="field-group">
            <label class="field-label" for="calc-labor-nighthrs">Hs. Extras Nocturnas</label>
            <input id="calc-labor-nighthrs" type="number" min="0" class="field" value="${sanitizePositiveInt(c.laborNightHours, 0)}">
          </div>
        </div>
      </section>

      <section class="panel" id="calc-laboral-result">
        ${renderLaboralResultInner(c)}
      </section>
    </div>`;
}

export function renderEspecialesResultHtml(c) {
  const principal = sanitizePositiveInt(c.execPrincipal, 50000000);
  const rate = sanitizePositiveFloat(c.execRate, 24);
  const days = sanitizePositiveInt(c.execDays, 90);
  const interest = calculateExecutiveInterest(principal, rate, days);

  const degree = c.fineDegree || "Grave";
  const workers = sanitizePositiveInt(c.fineWorkers, 10);
  const fine = calculateMTESSFine(degree, workers);

  return { interest, totalExec: principal + interest, fine };
}

function renderEspecialesPanel(c) {
  const principal = sanitizePositiveInt(c.execPrincipal, 50000000);
  const rate = sanitizePositiveFloat(c.execRate, 24);
  const days = sanitizePositiveInt(c.execDays, 90);
  const degree = c.fineDegree || "Grave";
  const workers = sanitizePositiveInt(c.fineWorkers, 10);
  const computed = renderEspecialesResultHtml(c);

  return `
    <div class="panel-grid">
      <section class="panel">
        <span class="tag">JUICIOS EJECUTIVOS · ARTS. 459-466 C.P.C.</span>
        <h3>Cálculo de Intereses Moratorios</h3>
        <label class="field-label" for="calc-exec-principal">Capital del Título Ejecutivo (Gs.)</label>
        <input id="calc-exec-principal" type="number" min="0" step="500000" class="field" value="${principal}">
        <div class="field-row-2">
          <div class="field-group">
            <label class="field-label" for="calc-exec-rate">Tasa Anual (%)</label>
            <input id="calc-exec-rate" type="number" min="0" max="200" step="0.5" class="field" value="${rate}">
          </div>
          <div class="field-group">
            <label class="field-label" for="calc-exec-days">Días de Mora</label>
            <input id="calc-exec-days" type="number" min="0" class="field" value="${days}">
          </div>
        </div>
        <div class="calc-result-box" id="calc-exec-box">
          <span class="calc-result-tag">Interés calculado: ${formatGuaranies(computed.interest)}</span>
          <div class="calc-result-value">${formatGuaranies(computed.totalExec)}</div>
          <div class="calc-result-sub">Total Capital + Intereses acumulados (${days} días al ${rate}% anual)</div>
        </div>
      </section>

      <section class="panel">
        <span class="tag">DECRETO N° 1989/24 · SANCIONES MTESS</span>
        <h3>Calculadora de Multas Laborales</h3>
        <label class="field-label" for="calc-fine-degree">Gravedad de la Infracción</label>
        <select id="calc-fine-degree" class="field">
          <option value="Leve" ${degree === "Leve" ? "selected" : ""}>Leve (3 Jornales por trabajador)</option>
          <option value="Grave" ${degree === "Grave" ? "selected" : ""}>Grave (10 Jornales por trabajador)</option>
          <option value="Gravísima" ${degree === "Gravísima" ? "selected" : ""}>Gravísima (25 Jornales por trabajador)</option>
        </select>
        <label class="field-label" for="calc-fine-workers">Cantidad de Trabajadores Afectados</label>
        <input id="calc-fine-workers" type="number" min="1" class="field" value="${workers}">
        <div class="calc-result-box" id="calc-fine-box">
          <span class="calc-result-tag">${computed.fine.totalJornales} Jornales Mínimos (${formatGuaranies(CURRENT_JORNAL_MINIMO)} c/u)</span>
          <div class="calc-result-value">${formatGuaranies(computed.fine.totalGs)}</div>
          <div class="calc-result-sub">Contingencia administrativa estimada conforme Decreto N° 1989/24</div>
        </div>
      </section>
    </div>`;
}

function renderHistorialPanel(history) {
  return `
    <section class="panel">
      <div class="panel-head-between">
        <div>
          <h3>Historial de Cálculos Guardados</h3>
          <p>Registro persistente de tus liquidaciones de honorarios y laborales listas para reabrir o imprimir PDF.</p>
        </div>
        ${history.length ? `<button type="button" class="btn-mini danger" id="calc-clear-history">Vaciar Historial</button>` : ""}
      </div>
      ${
        history.length
          ? `<div class="stack-sm">
              ${history
                .map(
                  (item) => `
                  <article class="list-card-row">
                    <div>
                      <span class="tag">${escapeHtml(item.type)} · ${escapeHtml(item.createdAt)}</span>
                      <strong>${escapeHtml(item.title)} — ${formatGuaranies(item.totalGs)}</strong>
                      <small class="muted-text">${escapeHtml(item.summary)}</small>
                    </div>
                    <div class="action-row-compact">
                      <button type="button" class="btn-mini" data-calc-pdf-history="${escapeHtml(item.id)}">PDF A4</button>
                      <button type="button" class="btn-mini danger" data-calc-del-history="${escapeHtml(item.id)}">Eliminar</button>
                    </div>
                  </article>`
                )
                .join("")}
            </div>`
          : `<div class="empty-state">Aún no guardaste cálculos. Calculá honorarios o liquidaciones y tocá "Guardar".</div>`
      }
    </section>`;
}

export function renderJurisprudenciaView(appState, runtime) {
  const j = runtime.jurisprudencia;
  const q = String(j.query || "").toLowerCase().trim();
  const cat = j.category || "Todas";
  const categories = ["Todas", ...Array.from(new Set(PARAGUAYAN_LAWS.map((l) => l.category)))];

  const filteredLaws = PARAGUAYAN_LAWS.filter((l) => {
    const matchCat = cat === "Todas" || l.category === cat;
    const matchQ =
      !q ||
      l.codeNumber.toLowerCase().includes(q) ||
      l.title.toLowerCase().includes(q) ||
      l.summary.toLowerCase().includes(q) ||
      l.keyArticles.some((a) => a.toLowerCase().includes(q));
    return matchCat && matchQ;
  });

  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">BASE NORMATIVA Y PORTALES OFICIALES · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Legislación Paraguaya y Jurisprudencia CSJ</h1>
        <p class="page-lead">Buscá leyes vigentes de la República del Paraguay, obtené resúmenes de Acuerdos y Sentencias con Lexia IA y accedé directamente a los 8 portales oficiales del Poder Judicial, CSJ y BACN.</p>
      </div>
    </div>

    <div class="panel-grid">
      <section class="panel">
        <span class="tag">SÍNTESIS DE JURISPRUDENCIA CSJ CON IA</span>
        <h3>Consultar Fallos, Acordadas o Doctrina Judicial</h3>
        <form id="jurisp-ai-form">
          <label class="field-label" for="jurisp-ai-input">Tema jurídico o fallo a consultar</label>
          <input id="jurisp-ai-input" class="field" value="${escapeHtml(j.aiQuery || "")}" placeholder="Ej. Prescripción de pagarés, despido indirecto Art. 84, amparo salud..." required>
          <div class="action-row">
            <button type="submit" class="btn gold" ${j.aiLoading ? "disabled" : ""}>${j.aiLoading ? "Consultando..." : "Consultar Jurisprudencia con Lexia ✦"}</button>
            <a class="btn" href="https://www.csj.gov.py/jurisprudencia/" target="_blank" rel="noopener noreferrer">Abrir Buscador CSJ ↗</a>
          </div>
        </form>
        ${
          j.aiResult
            ? `<div class="result-box-rich">
                <strong>${escapeHtml(j.aiResult.citation || "Síntesis CSJ")}</strong>
                <div>${escapeHtml(j.aiResult.text).replace(/\n/g, "<br>")}</div>
              </div>`
            : `<div class="result-box-muted">Ingresá un tema jurídico para analizar criterios legales vigentes y obtener enlaces directos a la Corte Suprema de Justicia.</div>`
        }
      </section>

      <section class="panel">
        <span class="tag">8 PORTALES OFICIALES DE PARAGUAY</span>
        <h3>Acceso Directo a Fuentes Primarias</h3>
        <div class="portals-grid-compact">
          ${OFFICIAL_PORTAL_SOURCES.map(
            (src) => `
            <a class="source-mini-card" href="${escapeHtml(src.url)}" target="_blank" rel="noopener noreferrer">
              <div>
                <strong>${escapeHtml(src.title)}</strong>
                <small>${escapeHtml(src.description)}</small>
              </div>
              <span>↗</span>
            </a>`
          ).join("")}
        </div>
      </section>
    </div>

    <section class="panel">
      <div class="panel-head-between">
        <div>
          <h3>Corpus Normativo Esencial del Paraguay (${filteredLaws.length} leyes)</h3>
          <p>Filtrá por materia o buscá artículos concretos.</p>
        </div>
        <input type="search" id="laws-search" class="field search-compact" value="${escapeHtml(j.query || "")}" placeholder="Buscar ley o artículo (ej. 1376, 439, trabajo)...">
      </div>

      <div class="chip-filter-bar">
        ${categories
          .map(
            (cName) =>
              `<button type="button" class="filter-chip ${cat === cName ? "active" : ""}" data-law-cat="${escapeHtml(cName)}">${escapeHtml(cName)}</button>`
          )
          .join("")}
      </div>

      ${
        filteredLaws.length
          ? `<div class="module-grid">
              ${filteredLaws
                .map(
                  (law) => `
                  <article class="panel card-nested">
                    <span class="tag">${escapeHtml(law.category)} · ${escapeHtml(law.sourceLabel)}</span>
                    <h4>${escapeHtml(law.codeNumber)}</h4>
                    <strong class="law-subtitle">${escapeHtml(law.title)}</strong>
                    <p>${escapeHtml(law.summary)}</p>
                    <div class="tag-row">${law.keyArticles.map((a) => `<span class="pill">${escapeHtml(a)}</span>`).join("")}</div>
                    <div class="action-row">
                      <button type="button" class="btn-mini gold" data-explain-law="${escapeHtml(law.id)}">Explicar con Lexia IA</button>
                      <a class="btn-mini" href="${escapeHtml(law.officialUrl)}" target="_blank" rel="noopener noreferrer">Fuente Oficial ↗</a>
                    </div>
                  </article>`
                )
                .join("")}
            </div>`
          : `<div class="empty-state">No hay leyes que coincidan con tu búsqueda.</div>`
      }
    </section>
  `;
}

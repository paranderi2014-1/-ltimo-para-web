/**
 * Vistas de Documentos/Contratos, Gestión CRM, Lexia Live, Herramientas Avanzadas,
 * Academia, Marketplace, Planes, Contacto, Configuración y Manual Completo (9 Capítulos)
 */

import {
  ACADEMY_LESSONS,
  ACADEMY_QUIZ,
  CONTRACT_CLAUSES,
  GUIDED_DOCUMENT_TEMPLATES,
  MANUAL_CHAPTERS,
  PLANS_CATALOG,
  PLATFORM_DOMAIN,
  PLATFORM_URL
} from "../legal-data.js";
import { CURRENT_JORNAL_MINIMO, calculateMTESSFine, formatGuaranies } from "../legal-engine.js";
import { OFFICIAL_PORTAL_SOURCES } from "../lexiaprompt-catalog.js";
import { escapeHtml } from "../pdf-export.js";
import { analyzeEDiscoveryText } from "../privacy-engine.js";

function formatClock(totalSeconds) {
  const s = Math.max(0, Math.floor(totalSeconds));
  const hh = String(Math.floor(s / 3600)).padStart(2, "0");
  const mm = String(Math.floor((s % 3600) / 60)).padStart(2, "0");
  const ss = String(s % 60).padStart(2, "0");
  return `${hh}:${mm}:${ss}`;
}

export function renderDocumentosView(runtime) {
  const d = runtime.documentos;
  const selectedTpl = GUIDED_DOCUMENT_TEMPLATES.find((t) => t.id === d.selectedTemplateId);

  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">REDACCIÓN Y CONTRATOS PARAGUAYOS · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Documentos y Constructor de Contratos</h1>
        <p class="page-lead">Plantillas guiadas conforme al Código Civil (Ley 1183/85), Código del Trabajo (Ley 213/93) y constructor modular con exportación PDF.</p>
      </div>
    </div>

    <div class="panel-grid">
      <section class="panel">
        <span class="tag">PLANTILLAS GUIADAS PARAGUAY</span>
        <h3>Seleccioná un Modelo Documental</h3>
        <div class="stack-sm">
          ${GUIDED_DOCUMENT_TEMPLATES.map(
            (tpl) => `
              <button type="button" class="list-card-row clickable-row ${d.selectedTemplateId === tpl.id ? "selected-card" : ""}" data-doc-select="${tpl.id}">
                <div>
                  <span class="tag">${escapeHtml(tpl.norm)}</span>
                  <strong>${escapeHtml(tpl.title)}</strong>
                  <small class="muted-text">${escapeHtml(tpl.summary)}</small>
                </div>
                <span>Elegir →</span>
              </button>`
          ).join("")}
        </div>
        ${
          selectedTpl
            ? `<div class="subpanel" style="margin-top:14px;">
                <h4>Estructura: ${escapeHtml(selectedTpl.title)}</h4>
                <pre class="prompt-code-box">${escapeHtml(selectedTpl.draftSkeleton)}</pre>
                <div class="action-row">
                  <button type="button" class="btn gold" id="doc-send-lexia">Completar Redacción con Lexia IA</button>
                  <button type="button" class="btn" id="doc-print-tpl">Exportar Borrador PDF</button>
                </div>
              </div>`
            : `<div class="empty-state" style="margin-top:14px;">Tocá cualquier plantilla arriba para previsualizar su estructura y enviarla a Lexia IA.</div>`
        }
      </section>

      <section class="panel">
        <span class="tag">CONSTRUCTOR DE CONTRATOS LEX IA</span>
        <h3>Ensamblador de Cláusulas</h3>
        <div class="field-row-2">
          <div class="field-group">
            <label class="field-label" for="doc-employer">Empleador / Contratante</label>
            <input id="doc-employer" class="field" value="${escapeHtml(d.partyA)}" placeholder="Razón social o nombre">
          </div>
          <div class="field-group">
            <label class="field-label" for="doc-employee">Trabajador / Contratado</label>
            <input id="doc-employee" class="field" value="${escapeHtml(d.partyB)}" placeholder="Nombre y C.I.">
          </div>
        </div>
        <div class="stack-sm">
          ${CONTRACT_CLAUSES.map((cl) => {
            const checked = d.selectedClauses.includes(cl.id);
            return `
              <label class="task-row">
                <input type="checkbox" ${checked ? "checked" : ""} ${cl.mandatory ? "disabled" : ""} data-toggle-clause="${cl.id}">
                <div>
                  <strong>${escapeHtml(cl.title)} ${cl.mandatory ? '<span class="pill">Obligatoria</span>' : ""}</strong>
                  <small class="muted-text">${escapeHtml(cl.summary)}</small>
                </div>
              </label>`;
          }).join("")}
        </div>
        <div class="action-row">
          <button type="button" class="btn gold" id="doc-build-contract">Ensamblar Vista Previa</button>
          ${d.builtContract ? `<button type="button" class="btn" id="doc-pdf-contract">Imprimir / PDF A4</button>` : ""}
        </div>
        ${
          d.builtContract
            ? `<pre class="prompt-code-box" style="margin-top:12px;">${escapeHtml(d.builtContract)}</pre>`
            : ""
        }
      </section>
    </div>
  `;
}

export function renderGestionView(appState, runtime) {
  const g = runtime.gestion;
  const hourly = Number(g.hourlyRate) || 350000;
  const accrued = Math.round((g.seconds / 3600) * hourly);

  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">ORGANIZACIÓN DEL ESTUDIO · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Gestión Profesional CRM & Control de Horas</h1>
        <p class="page-lead">Centralizá causas, agenda, contactos, métricas y registrá horas facturables en tiempo real.</p>
      </div>
    </div>

    <div class="panel-grid">
      <section class="panel">
        <span class="tag">CRONÓMETRO FACTURABLE EN VIVO</span>
        <h3>Time-Tracking de Honorarios</h3>
        <div class="field-row-2">
          <div class="field-group">
            <label class="field-label" for="crm-client">Cliente / Causa</label>
            <input id="crm-client" class="field" value="${escapeHtml(g.client)}" placeholder="Ej. Banco Continental S.A.E.C.A.">
          </div>
          <div class="field-group">
            <label class="field-label" for="crm-rate">Tarifa Horaria (Gs.)</label>
            <input id="crm-rate" type="number" min="0" step="25000" class="field" value="${hourly}">
          </div>
        </div>
        <div class="calc-result-box">
          <span class="calc-result-tag">${g.running ? "● Cronómetro en marcha" : "En pausa"}</span>
          <div class="calc-result-value" id="crm-timer-display">${formatClock(g.seconds)}</div>
          <div class="calc-result-sub">Honorario devengado: <strong id="crm-accrued-display">${formatGuaranies(accrued)}</strong></div>
        </div>
        <div class="action-row">
          <button type="button" class="btn gold" id="crm-toggle-timer">${g.running ? "Pausar Cronómetro" : "Iniciar Cronómetro"}</button>
          <button type="button" class="btn" id="crm-save-log">Registrar Sesión</button>
          <button type="button" class="btn ghost" id="crm-reset-timer">Reiniciar</button>
        </div>
      </section>

      <section class="panel">
        <span class="tag">SESIONES REGISTRADAS (${appState.timeLogs.length})</span>
        <h3>Historial de Facturación Horaria</h3>
        <div class="stack-sm">
          ${appState.timeLogs
            .map(
              (log) => `
              <div class="list-card-row">
                <div>
                  <strong>${escapeHtml(log.client)}</strong>
                  <small class="muted-text">${escapeHtml(log.createdAt)} · Tiempo: ${formatClock(log.seconds)}</small>
                </div>
                <strong>${formatGuaranies(log.amountGs)}</strong>
              </div>`
            )
            .join("")}
        </div>
        <div class="action-row">
          <button type="button" class="btn" data-go="dashboard">Ir al Tablero →</button>
          <button type="button" class="btn" data-go="calendario">Ir a Agenda →</button>
        </div>
      </section>
    </div>
  `;
}

export function renderLexiaLiveView(runtime) {
  const l = runtime.lexiaLive;
  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">ASISTENCIA EN AUDIENCIAS · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Lexia Live — Sala de Audiencias</h1>
        <p class="page-lead">Cronometrá tu alegato, tomá notas en tiempo real (con dictado por voz si tu navegador lo admite) y evaluá objeciones procesales al instante.</p>
      </div>
    </div>

    <section class="panel">
      <div class="panel-head-between">
        <div>
          <span class="tag">${l.running ? "● SESIÓN DE AUDIENCIA EN VIVO" : "SESIÓN PREPARADA"}</span>
          <h2 class="calc-big-metric" id="live-clock-display">${formatClock(l.seconds)}</h2>
        </div>
        <div class="action-row-compact">
          <button type="button" class="btn gold" id="live-toggle-btn">${l.running ? "Detener Audiencia" : "Iniciar Sesión de Audiencia"}</button>
          <button type="button" class="btn" id="live-dictate-btn">${l.dictating ? "Detener Micrófono" : "Dictar por Voz 🎙"}</button>
        </div>
      </div>

      <label class="field-label" for="live-notes-area">Minuta, Hechos y Objeciones en Vivo</label>
      <textarea id="live-notes-area" class="field" rows="6" placeholder="Anotá declaraciones, preguntas de la contraparte u objeciones...">${escapeHtml(l.notes)}</textarea>

      <div class="action-row">
        <button type="button" class="btn gold" id="live-analyze-btn">Evaluar Minuta con Lexia IA ✦</button>
        <button type="button" class="btn" id="live-reset-btn">Reiniciar Reloj</button>
      </div>
    </section>
  `;
}

export function renderAvanzadasView(appState, runtime) {
  const adv = runtime.avanzadas;
  const tab = adv.tab || "privacidad";
  const nonCompliant = appState.complianceChecks.filter((c) => !c.isCompliant);
  const totalFineGs = nonCompliant.reduce(
    (sum, item) => sum + calculateMTESSFine(item.penaltyDegree, appState.complianceWorkers).totalGs,
    0
  );
  const ediscovery = analyzeEDiscoveryText(adv.ediscoveryInput);

  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">SUITE PROFESIONAL COMPLEMENTARIA · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Herramientas Avanzadas</h1>
        <p class="page-lead">Privacidad Ley N° 7593/25, Auditoría Compliance MTESS (Dec. 1989/24), Análisis E-Discovery Documental y Acceso a Vigilancia CSJ.</p>
      </div>
    </div>

    <div class="subtab-bar">
      <button type="button" class="subtab-btn ${tab === "privacidad" ? "active" : ""}" data-adv-tab="privacidad">Privacidad Ley 7593/25</button>
      <button type="button" class="subtab-btn ${tab === "compliance" ? "active" : ""}" data-adv-tab="compliance">Compliance MTESS (Dec. 1989/24)</button>
      <button type="button" class="subtab-btn ${tab === "ediscovery" ? "active" : ""}" data-adv-tab="ediscovery">E-Discovery & Vigilancia</button>
    </div>

    ${
      tab === "privacidad"
        ? `<section class="panel">
            <span class="tag">ANONIMIZACIÓN LOCAL ZERO-CLOUD · LEY N° 7593/25</span>
            <h3>Protegé Datos Sensibles Antes de Usar IAs Externas</h3>
            <p>Detecta y reemplaza localmente Cédulas de Identidad (C.I.), RUCs, teléfonos paraguayos, correos y nombres propios conservando el mapa de re-identificación en memoria.</p>
            <label class="field-label" for="priv-raw-input">Texto con Datos Sensibles</label>
            <textarea id="priv-raw-input" class="field" rows="4">${escapeHtml(adv.rawText)}</textarea>
            <div class="action-row">
              <button type="button" class="btn gold" id="priv-anonymize-btn">Anonimizar Texto 🔒</button>
              <button type="button" class="btn" id="priv-reidentify-btn">Re-identificar en Memoria</button>
              ${adv.anonymizedText ? `<button type="button" class="btn" data-copy-prompt="${escapeHtml(adv.anonymizedText)}">Copiar Seguro</button>` : ""}
            </div>
            ${
              adv.anonymizedText
                ? `<div class="subpanel" style="margin-top:12px;">
                    <strong>Resultado procesado (${adv.tokenCount} identificadores protegidos):</strong>
                    <pre class="prompt-code-box">${escapeHtml(adv.anonymizedText)}</pre>
                  </div>`
                : ""
            }
          </section>`
        : ""
    }

    ${
      tab === "compliance"
        ? `<div class="panel-grid">
            <section class="panel">
              <span class="tag">RIESGO DE SANCIÓN ADMINISTRATIVA MTESS</span>
              <h3>${nonCompliant.length === 0 ? "100% Conforme" : `${nonCompliant.length} Hallazgos Detectados`}</h3>
              <div class="calc-big-metric">${formatGuaranies(totalFineGs)}</div>
              <p class="muted-text">Jornal vigente: ${formatGuaranies(CURRENT_JORNAL_MINIMO)} · Decreto N° 1989/24</p>
              <label class="field-label" for="cmp-workers-input">Cantidad de Trabajadores en Nómina</label>
              <input id="cmp-workers-input" type="number" min="1" class="field" value="${appState.complianceWorkers}">
            </section>
            <section class="panel">
              <h3>Lista de Verificación Oficial MTESS</h3>
              <div class="stack-sm">
                ${appState.complianceChecks
                  .map(
                    (chk) => `
                    <label class="task-row">
                      <input type="checkbox" ${chk.isCompliant ? "checked" : ""} data-toggle-cmp="${escapeHtml(chk.id)}">
                      <div>
                        <strong>${escapeHtml(chk.requirement)} <span class="pill">${escapeHtml(chk.penaltyDegree)}</span></strong>
                        <small class="muted-text">${escapeHtml(chk.normSource)}</small>
                      </div>
                    </label>`
                  )
                  .join("")}
              </div>
            </section>
          </div>`
        : ""
    }

    ${
      tab === "ediscovery"
        ? `<div class="panel-grid">
            <section class="panel">
              <span class="tag">EXTRACCIÓN DOCUMENTAL LOCAL</span>
              <h3>Analizador E-Discovery de Escritos y Contratos</h3>
              <label class="field-label" for="edisc-input">Pegá un extracto de demanda, acta o contrato</label>
              <textarea id="edisc-input" class="field" rows="5">${escapeHtml(adv.ediscoveryInput)}</textarea>
              <div class="breakdown-list" style="margin-top:10px;">
                <div class="list-row"><span>Palabras procesadas</span><strong>${ediscovery.wordCount}</strong></div>
                <div class="list-row"><span>Fechas detectadas</span><strong>${escapeHtml(ediscovery.dates.join(", ") || "Ninguna")}</strong></div>
                <div class="list-row"><span>Montos en Guaraníes</span><strong>${escapeHtml(ediscovery.amounts.join(", ") || "Ninguno")}</strong></div>
                <div class="list-row"><span>Citas Legales / Artículos</span><strong>${escapeHtml(ediscovery.laws.join(", ") || "Ninguna")}</strong></div>
              </div>
            </section>
            <section class="panel">
              <span class="tag">ACCESOS RÁPIDOS DE SUITE AVANZADA</span>
              <h3>Módulos Conectados</h3>
              <div class="stack-sm">
                <button type="button" class="btn" data-go="vigilancia">Abrir Vigilancia CSJ →</button>
                <button type="button" class="btn" data-go="calculadoras">Calculadora de Intereses C.P.C. →</button>
                <button type="button" class="btn" data-go="documentos">Redactor de Contratos →</button>
                <button type="button" class="btn" data-go="lexiaprompt">Generador LexiaPrompt →</button>
              </div>
            </section>
          </div>`
        : ""
    }
  `;
}

export function renderAcademiaView(runtime) {
  const quizAnswers = runtime.academyAnswers || {};
  const answeredCount = Object.keys(quizAnswers).length;
  const correctCount = ACADEMY_QUIZ.filter((q) => quizAnswers[q.id] === q.correctIndex).length;

  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">FORMACIÓN JURÍDICA PARAGUAYA · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Academia LEX IA</h1>
        <p class="page-lead">Lecciones prácticas sobre honorarios, derecho laboral y juicios ejecutivos en Paraguay con autoevaluación interactiva.</p>
      </div>
    </div>

    <div class="module-grid">
      ${ACADEMY_LESSONS.map(
        (l) => `
        <article class="panel card-nested">
          <span class="tag">${escapeHtml(l.ref)}</span>
          <h4>${escapeHtml(l.title)}</h4>
          <p>${escapeHtml(l.summary)}</p>
          <button type="button" class="btn-mini gold" data-ask-lexia="Explica detalladamente para estudio jurídico en Paraguay: ${escapeHtml(l.title)} (${escapeHtml(l.ref)})">Profundizar con Lexia IA →</button>
        </article>`
      ).join("")}
    </div>

    <section class="panel" style="margin-top:18px;">
      <div class="panel-head-between">
        <div>
          <span class="tag">EVALUACIÓN PRÁCTICA PARAGUAY</span>
          <h3>Test de Conocimientos Jurídicos</h3>
        </div>
        <span class="pill">Puntaje: ${correctCount} / ${ACADEMY_QUIZ.length} (${answeredCount} respondidas)</span>
      </div>

      <div class="stack-sm">
        ${ACADEMY_QUIZ.map((q, idx) => {
          const picked = quizAnswers[q.id];
          return `
            <article class="subpanel">
              <strong>${idx + 1}. ${escapeHtml(q.question)}</strong>
              <div class="quiz-options">
                ${q.options
                  .map((opt, optIdx) => {
                    let cls = "quiz-opt";
                    if (picked !== undefined) {
                      if (optIdx === q.correctIndex) cls += " is-correct";
                      else if (optIdx === picked) cls += " is-wrong";
                    }
                    return `<button type="button" class="${cls}" data-quiz-id="${q.id}" data-quiz-opt="${optIdx}">${escapeHtml(opt)}</button>`;
                  })
                  .join("")}
              </div>
              ${picked !== undefined ? `<p class="quiz-exp">${escapeHtml(q.explanation)}</p>` : ""}
            </article>`;
        }).join("")}
      </div>
    </section>
  `;
}

export function renderMarketplaceView() {
  const addons = [
    { title: "Conector Gestión CSJ & Expediente Electrónico", desc: "Consulta procesal rápida e integración directa con Judisoft y Tasas Judiciales.", go: "vigilancia" },
    { title: "Biblioteca LexiaPrompt (14 Plantillas PY)", desc: "Ingeniería de prompts anti-alucinación por área del derecho.", go: "lexiaprompt" },
    { title: "Motor de Liquidación Laboral & Informes PDF", desc: "Cálculos certificados Ley 213/93 y Ley 1376/88 exportables a A4.", go: "calculadoras" },
    { title: "Suite Compliance MTESS & Ley 7593/25", desc: "Auditoría de multas Dec. 1989/24 y anonimización local Zero-Cloud.", go: "avanzadas" }
  ];
  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">ECOSISTEMA DE MÓDULOS · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Marketplace LEX IA</h1>
        <p class="page-lead">Todos los módulos están habilitados y listos para usar en tiempo real desde tu perfil profesional.</p>
      </div>
    </div>
    <div class="panel-grid">
      ${addons
        .map(
          (a) => `
          <article class="panel">
            <span class="tag">MÓDULO ACTIVO</span>
            <h3>${escapeHtml(a.title)}</h3>
            <p>${escapeHtml(a.desc)}</p>
            <button type="button" class="btn gold" data-go="${a.go}">Abrir Módulo →</button>
          </article>`
        )
        .join("")}
    </div>
  `;
}

export function renderPlanesView() {
  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">SOLUCIONES POR PERFIL · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Planes y Servicios LEX IA Paraguay</h1>
        <p class="page-lead">Diseñado para ciudadanía, estudiantes, abogados litigantes y estudios jurídicos corporativos en Paraguay.</p>
      </div>
    </div>
    <div class="module-grid">
      ${PLANS_CATALOG.map(
        (plan) => `
        <article class="panel">
          <span class="tag">${escapeHtml(plan.badge)}</span>
          <h3>${escapeHtml(plan.name)}</h3>
          <p><strong>${escapeHtml(plan.sub)}</strong></p>
          <ul class="ethics-list-yes">${plan.features.map((f) => `<li>✓ ${escapeHtml(f)}</li>`).join("")}</ul>
          <div class="action-row">
            <a class="btn gold full-width" href="${PLATFORM_URL}" target="_blank" rel="noopener noreferrer">Consultar en ${PLATFORM_DOMAIN} ↗</a>
          </div>
        </article>`
      ).join("")}
    </div>
  `;
}

export function renderContactoView(appState) {
  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">CANALES INSTITUCIONALES · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Contacto e Instituciones Oficiales</h1>
        <p class="page-lead">Comunicate con el equipo de LEX IA Paraguay o accedé directamente a los 8 portales oficiales del Poder Judicial y Congreso Nacional.</p>
      </div>
    </div>

    <div class="panel-grid">
      <section class="panel">
        <img src="/images/lex_office_marble.jpg" alt="Estudio Jurídico LEX IA Paraguay" class="card-banner-img">
        <span class="tag">MESA DE CONSULTA INSTITUCIONAL</span>
        <h3>Enviar Consulta Directa a ${PLATFORM_DOMAIN}</h3>
        <form id="contact-platform-form">
          <label class="field-label" for="cp-name">Nombre Completo</label>
          <input id="cp-name" class="field" value="${escapeHtml(appState.preferences.lawyerName)}" required>
          <label class="field-label" for="cp-email">Correo Electrónico</label>
          <input id="cp-email" type="email" class="field" value="${escapeHtml(appState.preferences.userEmail)}" required>
          <label class="field-label" for="cp-msg">Mensaje o Solicitud</label>
          <textarea id="cp-msg" class="field" rows="3" placeholder="Consulta sobre implementación para estudio jurídico, planes o soporte..." required></textarea>
          <div class="action-row">
            <button type="submit" class="btn gold">Enviar Solicitud</button>
            <a class="btn" href="${PLATFORM_URL}" target="_blank" rel="noopener noreferrer">Visitar ${PLATFORM_DOMAIN} ↗</a>
          </div>
        </form>
      </section>

      <section class="panel">
        <span class="tag">8 FUENTES OFICIALES INTEGRADAS</span>
        <h3>Portales Oficiales de la República del Paraguay</h3>
        <div class="stack-sm">
          ${OFFICIAL_PORTAL_SOURCES.map(
            (src) => `
              <a class="source-mini-card" href="${escapeHtml(src.url)}" target="_blank" rel="noopener noreferrer">
                <div>
                  <strong>${escapeHtml(src.title)}</strong>
                  <small>${escapeHtml(src.url)}</small>
                </div>
                <span>↗</span>
              </a>`
          ).join("")}
        </div>
      </section>
    </div>
  `;
}

export function renderConfiguracionView(appState) {
  const p = appState.preferences;
  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">AJUSTES DEL SISTEMA · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Configuración y Respaldo</h1>
        <p class="page-lead">Personalizá tu matrícula CSJ, modo claro/oscuro, vista de trabajo y exportá o importá una copia de seguridad de todos tus datos.</p>
      </div>
    </div>

    <div class="panel-grid">
      <section class="panel">
        <span class="tag">PERFIL PROFESIONAL Y TEMA</span>
        <h3>Datos del Estudio y Apariencia</h3>
        <form id="config-save-form">
          <label class="field-label" for="cfg-name">Nombre del Profesional / Usuario</label>
          <input id="cfg-name" class="field" value="${escapeHtml(p.lawyerName)}" required>
          <label class="field-label" for="cfg-email">Correo (identificador de Mis Prompts)</label>
          <input id="cfg-email" type="email" class="field" value="${escapeHtml(p.userEmail)}" required>
          <label class="field-label" for="cfg-firm">Estudio Jurídico</label>
          <input id="cfg-firm" class="field" value="${escapeHtml(p.lawFirmName)}">
          <label class="field-label" for="cfg-matricula">Matrícula CSJ</label>
          <input id="cfg-matricula" class="field" value="${escapeHtml(p.matriculaCsj)}">

          <div class="field-row-2">
            <div class="field-group">
              <label class="field-label" for="cfg-profile">Vista de Trabajo</label>
              <select id="cfg-profile" class="field">
                <option value="general" ${p.profileMode === "general" ? "selected" : ""}>General</option>
                <option value="profesional" ${p.profileMode === "profesional" ? "selected" : ""}>Profesional (Completa)</option>
              </select>
            </div>
            <div class="field-group">
              <label class="field-label" for="cfg-theme">Apariencia Visual</label>
              <select id="cfg-theme" class="field">
                <option value="light" ${!p.useDarkTheme ? "selected" : ""}>Modo Claro (www.lexiapy.com)</option>
                <option value="dark" ${p.useDarkTheme ? "selected" : ""}>Modo Oscuro (Navy & Oro)</option>
              </select>
            </div>
          </div>

          <button type="submit" class="btn gold">Guardar Configuración</button>
        </form>
      </section>

      <section class="panel">
        <span class="tag">PORTABILIDAD DE DATOS (LOCALSTORAGE)</span>
        <h3>Copia de Seguridad JSON</h3>
        <p>Descargá todo tu historial de cálculos, expedientes, agenda, contactos y prompts guardados en un archivo JSON portable o restaurá un respaldo anterior.</p>
        <div class="action-row">
          <button type="button" class="btn gold" id="cfg-export-json">Descargar Respaldo JSON</button>
          <label class="btn file-btn">
            Importar Respaldo JSON
            <input type="file" id="cfg-import-json" accept="application/json" hidden>
          </label>
        </div>
        <div class="notice warning" style="margin-top:16px;">
          <b>Restablecer valores de fábrica</b>
          <span>Si deseás reiniciar los expedientes de demostración y limpiar configuraciones locales, usá el botón inferior.</span>
        </div>
        <button type="button" class="btn-mini danger" id="cfg-reset-all" style="margin-top:10px;">Restablecer Datos Iniciales</button>
      </section>
    </div>
  `;
}

export function renderManualView(runtime) {
  const m = runtime.manual;
  const q = String(m.query || "").toLowerCase().trim();
  const cat = m.category || "Todos";
  const categories = ["Todos", "Inicio e IA", "Calculadoras y PDF", "Gestión de Casos", "Legislación y CSJ", "Módulos Estudio"];

  const filtered = MANUAL_CHAPTERS.filter((ch) => {
    const mCat = cat === "Todos" || ch.category === cat;
    const mQ =
      !q ||
      ch.title.toLowerCase().includes(q) ||
      ch.meaning.toLowerCase().includes(q) ||
      ch.containsList.some((x) => x.toLowerCase().includes(q)) ||
      ch.howToUseSteps.some((x) => x.toLowerCase().includes(q));
    return mCat && mQ;
  });

  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">DOCUMENTACIÓN COMPLETA · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Manual de Instrucciones y Funciones (9 Capítulos)</h1>
        <p class="page-lead">Significado, contenido y guía paso a paso de cada herramienta de la plataforma web y ecosistema LEX IA Paraguay.</p>
      </div>
      <button type="button" class="btn gold" id="manual-export-pdf">Exportar Manual Completo PDF A4</button>
    </div>

    <section class="panel">
      <div class="panel-head-between">
        <div class="chip-filter-bar" style="margin:0;">
          ${categories
            .map((c) => `<button type="button" class="filter-chip ${cat === c ? "active" : ""}" data-manual-cat="${escapeHtml(c)}">${escapeHtml(c)}</button>`)
            .join("")}
        </div>
        <input type="search" id="manual-search" class="field search-compact" value="${escapeHtml(m.query || "")}" placeholder="Buscar en el manual...">
      </div>
    </section>

    <div class="stack-md" style="margin-top:14px;">
      ${
        filtered.length
          ? filtered
              .map(
                (ch) => `
                <article class="panel">
                  <div class="panel-head-between">
                    <div>
                      <span class="tag">CAPÍTULO ${escapeHtml(ch.number)} · ${escapeHtml(ch.category.toUpperCase())}</span>
                      <h3>${escapeHtml(ch.title)}</h3>
                    </div>
                    <button type="button" class="btn-mini gold" data-go="${escapeHtml(ch.targetView)}">Abrir Módulo →</button>
                  </div>
                  <p><strong>Significado:</strong> ${escapeHtml(ch.meaning)}</p>
                  <div class="grid-2-gap">
                    <div class="subpanel">
                      <h4>¿Qué contiene?</h4>
                      <ul>${ch.containsList.map((i) => `<li>${escapeHtml(i)}</li>`).join("")}</ul>
                    </div>
                    <div class="subpanel">
                      <h4>¿Cómo usarlo paso a paso?</h4>
                      <ol>${ch.howToUseSteps.map((s) => `<li>${escapeHtml(s)}</li>`).join("")}</ol>
                    </div>
                  </div>
                  <div class="muted-text" style="margin-top:10px;">Base Normativa: <strong>${escapeHtml(ch.legalBasis)}</strong> · Ruta: ${escapeHtml(ch.routeHint)}</div>
                </article>`
              )
              .join("")
          : `<div class="empty-state">No se encontraron capítulos para tu búsqueda.</div>`
      }
    </div>
  `;
}

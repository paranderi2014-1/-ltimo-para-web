/**
 * Vistas CRM Profesionales: Tablero, Expedientes, Detalle, Nuevo Caso, Vigilancia CSJ, Calendario, Contactos y Reportes
 */

import { PLATFORM_DOMAIN } from "../legal-data.js";
import { escapeHtml } from "../pdf-export.js";

export function renderDashboardView(appState) {
  const cases = appState.expedientes || [];
  const events = appState.calendario || [];
  const highRisk = cases.filter((c) => c.riesgo === "Alto" || (c.diasParaVencimientoPlazo !== null && c.diasParaVencimientoPlazo <= 5));
  const pendingEvents = events.filter((e) => !e.completed);

  const byFuero = {};
  cases.forEach((c) => {
    byFuero[c.fuero] = (byFuero[c.fuero] || 0) + 1;
  });
  const maxCount = Math.max(1, ...Object.values(byFuero));

  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">TABLERO EJECUTIVO DE CAUSAS · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Tablero de Casos y Alertas CSJ</h1>
        <p class="page-lead">Resumen en tiempo real de tus expedientes jurídicos activos, vencimientos críticos y audiencias pendientes.</p>
      </div>
      <div class="action-row">
        <button type="button" class="btn gold" data-go="nuevo-caso">+ Registrar Nuevo Caso</button>
        <button type="button" class="btn" data-go="reportes">Ver Reportes</button>
      </div>
    </div>

    <div class="quick-grid">
      <div class="stat-card"><span>Expedientes Activos</span><strong>${cases.length}</strong><small>Sincronizados localmente</small></div>
      <div class="stat-card alert"><span>Riesgo Alto / Plazos ≤ 5d</span><strong>${highRisk.length}</strong><small>Atención prioritaria</small></div>
      <div class="stat-card"><span>Audiencias y Plazos</span><strong>${pendingEvents.length}</strong><small>Pendientes en agenda</small></div>
      <div class="stat-card"><span>Contactos Judiciales</span><strong>${appState.contactos.length}</strong><small>Clientes y juzgados</small></div>
    </div>

    <div class="panel-grid">
      <section class="panel">
        <span class="tag">ALERTAS DE VENCIMIENTOS PERENTORIOS</span>
        <h3>Expedientes que Requieren Atención</h3>
        <div class="stack-sm">
          ${
            highRisk.length
              ? highRisk
                  .map(
                    (exp) => `
                  <button type="button" class="list-card-row clickable-row" data-open-case="${escapeHtml(exp.id)}">
                    <div>
                      <span class="tag-danger">Causa ${escapeHtml(exp.numeroExpediente)} · ${exp.diasParaVencimientoPlazo != null ? `${exp.diasParaVencimientoPlazo} días` : "Riesgo Alto"}</span>
                      <strong>${escapeHtml(exp.caratula)}</strong>
                      <small class="muted-text">${escapeHtml(exp.alertaPlazo || exp.juzgado)}</small>
                    </div>
                    <span>Ver →</span>
                  </button>`
                  )
                  .join("")
              : `<div class="empty-state">No hay vencimientos críticos pendientes.</div>`
          }
        </div>
      </section>

      <section class="panel">
        <span class="tag">DISTRIBUCIÓN POR FUERO JUDICIAL</span>
        <h3>Cartera Activa de Causas</h3>
        <div class="bar-chart-vertical">
          ${Object.entries(byFuero)
            .map(([fuero, count]) => {
              const pct = Math.round((count / maxCount) * 100);
              return `
                <div class="bar-row">
                  <div class="bar-label-row"><span>${escapeHtml(fuero)}</span><strong>${count} causas</strong></div>
                  <div class="bar-track"><div class="bar-fill" style="width:${pct}%"></div></div>
                </div>`;
            })
            .join("")}
        </div>
        <div class="action-row">
          <button type="button" class="btn" data-go="expedientes">Ver Todos los Expedientes →</button>
        </div>
      </section>
    </div>
  `;
}

export function renderExpedientesView(appState, runtime) {
  const f = runtime.expedientesFilter;
  const q = String(f.query || "").toLowerCase().trim();
  const fueros = ["Todos", ...Array.from(new Set(appState.expedientes.map((e) => e.fuero)))];

  const list = appState.expedientes.filter((exp) => {
    const mFuero = f.fuero === "Todos" || exp.fuero === f.fuero;
    const mRisk = f.riesgo === "Todos" || exp.riesgo === f.riesgo;
    const mQ =
      !q ||
      exp.numeroExpediente.toLowerCase().includes(q) ||
      exp.caratula.toLowerCase().includes(q) ||
      exp.juzgado.toLowerCase().includes(q) ||
      exp.estadoProcesal.toLowerCase().includes(q);
    return mFuero && mRisk && mQ;
  });

  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">CARTERA DE CAUSAS · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Lista de Expedientes</h1>
        <p class="page-lead">Buscá, filtrá por fuero o nivel de riesgo y abrí el expediente completo para gestionar documentos, tareas y dictámenes IA.</p>
      </div>
      <button type="button" class="btn gold" data-go="nuevo-caso">+ Nuevo Expediente</button>
    </div>

    <section class="panel">
      <div class="field-row-3">
        <input id="exp-search-input" type="search" class="field" value="${escapeHtml(f.query || "")}" placeholder="Buscar por N°, carátula o juzgado...">
        <select id="exp-fuero-select" class="field">
          ${fueros.map((fu) => `<option value="${escapeHtml(fu)}" ${f.fuero === fu ? "selected" : ""}>Fuero: ${escapeHtml(fu)}</option>`).join("")}
        </select>
        <select id="exp-risk-select" class="field">
          ${["Todos", "Alto", "Medio", "Bajo"]
            .map((r) => `<option value="${r}" ${f.riesgo === r ? "selected" : ""}>Riesgo: ${r}</option>`)
            .join("")}
        </select>
      </div>

      ${
        list.length
          ? `<div class="stack-sm">
              ${list
                .map(
                  (exp) => `
                  <article class="list-card-row">
                    <div>
                      <span class="tag">${escapeHtml(exp.fuero)} · N° ${escapeHtml(exp.numeroExpediente)} · Riesgo ${escapeHtml(exp.riesgo)}</span>
                      <strong>${escapeHtml(exp.caratula)}</strong>
                      <small class="muted-text">${escapeHtml(exp.juzgado)} (${escapeHtml(exp.secretaria)}) · Estado: <b>${escapeHtml(exp.estadoProcesal)}</b></small>
                    </div>
                    <div class="action-row-compact">
                      <button type="button" class="btn-mini gold" data-open-case="${escapeHtml(exp.id)}">Abrir Detalle →</button>
                    </div>
                  </article>`
                )
                .join("")}
            </div>`
          : `<div class="empty-state">No hay expedientes con esos filtros.</div>`
      }
    </section>
  `;
}

export function renderDetalleCasoView(appState, runtime) {
  const exp = appState.expedientes.find((e) => e.id === appState.selectedCaseId) || appState.expedientes[0];
  if (!exp) {
    return `<div class="empty-state">No hay expedientes registrados. <button type="button" class="btn gold" data-go="nuevo-caso">Crear Primer Caso</button></div>`;
  }

  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">EXPEDIENTE N° ${escapeHtml(exp.numeroExpediente)} · ${escapeHtml(exp.fuero.toUpperCase())}</p>
        <h1 class="page-title">${escapeHtml(exp.caratula)}</h1>
        <p class="page-lead">${escapeHtml(exp.juzgado)} · ${escapeHtml(exp.secretaria)}</p>
      </div>
      <div class="action-row">
        <button type="button" class="btn" data-go="expedientes">← Volver a Lista</button>
        <button type="button" class="btn gold" id="case-ai-analyze" ${runtime.caseAiLoading ? "disabled" : ""}>
          ${runtime.caseAiLoading ? "Analizando..." : "Dictamen Estratégico Lexia IA ✦"}
        </button>
      </div>
    </div>

    ${
      runtime.caseAiAnalysis
        ? `<section class="panel result-box-rich">
            <span class="tag">ANÁLISIS PROCESAL LEXIA IA</span>
            <div>${escapeHtml(runtime.caseAiAnalysis).replace(/\n/g, "<br>")}</div>
          </section>`
        : ""
    }

    <div class="panel-grid">
      <section class="panel">
        <span class="tag">ESTADO Y ACTUACIÓN RECIENTE</span>
        <h3>Ficha Procesal</h3>
        <div class="field-row-2">
          <div class="field-group">
            <label class="field-label" for="case-status-select">Estado Procesal</label>
            <select id="case-status-select" class="field" data-case-id="${escapeHtml(exp.id)}">
              ${["En trámite", "Intimación y Embargo", "Etapa Probatoria", "Traslado de Excepciones", "Autos para Sentencia", "Archivado"]
                .map((st) => `<option value="${st}" ${exp.estadoProcesal === st ? "selected" : ""}>${st}</option>`)
                .join("")}
            </select>
          </div>
          <div class="field-group">
            <label class="field-label" for="case-risk-select">Nivel de Riesgo</label>
            <select id="case-risk-select" class="field" data-case-id="${escapeHtml(exp.id)}">
              ${["Alto", "Medio", "Bajo"]
                .map((r) => `<option value="${r}" ${exp.riesgo === r ? "selected" : ""}>${r}</option>`)
                .join("")}
            </select>
          </div>
        </div>
        <p><strong>Última actuación (${escapeHtml(exp.fechaUltimaActuacion)}):</strong> ${escapeHtml(exp.ultimaResolucion)}</p>
        ${exp.alertaPlazo ? `<div class="notice warning compact"><b>Alerta de Plazo</b><span>${escapeHtml(exp.alertaPlazo)}</span></div>` : ""}
      </section>

      <section class="panel">
        <span class="tag">DOCUMENTOS DEL EXPEDIENTE</span>
        <h3>Acervo Documental (${exp.documentos.length})</h3>
        <ul class="doc-list">
          ${exp.documentos
            .map(
              (doc, idx) =>
                `<li><span>▤ ${escapeHtml(doc)}</span><button type="button" class="btn-mini danger" data-del-case-doc="${idx}">Quitar</button></li>`
            )
            .join("")}
        </ul>
        <form id="case-add-doc-form" class="search-row">
          <input id="case-new-doc" class="field" placeholder="Nombre del escrito, oficio o documento..." required>
          <button type="submit" class="btn gold">Agregar</button>
        </form>
      </section>
    </div>

    <section class="panel">
      <span class="tag">TAREAS Y SEGUIMIENTO</span>
      <h3>Plan de Acción Procesal</h3>
      <div class="stack-sm">
        ${exp.tareas
          .map(
            (t) => `
            <label class="task-row">
              <input type="checkbox" ${t.done ? "checked" : ""} data-toggle-case-task="${escapeHtml(t.id)}">
              <span class="${t.done ? "line-through" : ""}">${escapeHtml(t.title)}</span>
              <button type="button" class="btn-mini danger" data-del-case-task="${escapeHtml(t.id)}">✕</button>
            </label>`
          )
          .join("")}
      </div>
      <form id="case-add-task-form" class="search-row" style="margin-top:12px;">
        <input id="case-new-task" class="field" placeholder="Nueva diligencia o tarea pendiente..." required>
        <button type="submit" class="btn gold">Añadir Tarea</button>
      </form>
    </section>
  `;
}

export function renderNuevoCasoView() {
  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">ALTA DE EXPEDIENTE JUDICIAL · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Registrar Nuevo Caso</h1>
        <p class="page-lead">Ingresá los datos procesales y documentos iniciales para incorporarlos en tiempo real al Tablero, Expedientes y Vigilancia.</p>
      </div>
      <button type="button" class="btn" data-go="expedientes">Cancelar</button>
    </div>

    <section class="panel">
      <form id="new-case-form">
        <div class="field-row-2">
          <div class="field-group">
            <label class="field-label" for="nc-numero">Número / Año de Expediente *</label>
            <input id="nc-numero" class="field" placeholder="Ej. 610/2026" required>
          </div>
          <div class="field-group">
            <label class="field-label" for="nc-fuero">Fuero Judicial *</label>
            <select id="nc-fuero" class="field">
              <option value="Civil y Comercial">Civil y Comercial</option>
              <option value="Laboral">Laboral</option>
              <option value="Penal">Penal</option>
              <option value="Niñez y Adolescencia">Niñez y Adolescencia</option>
              <option value="Administrativo">Administrativo</option>
            </select>
          </div>
        </div>

        <label class="field-label" for="nc-caratula">Carátula Completa del Expediente *</label>
        <input id="nc-caratula" class="field" placeholder="Ej. JUAN PÉREZ C/ EMPRESA X S.A. S/ COBRO DE GUARANÍES" required>

        <div class="field-row-2">
          <div class="field-group">
            <label class="field-label" for="nc-juzgado">Juzgado / Tribunal *</label>
            <input id="nc-juzgado" class="field" placeholder="Ej. Juzgado de 1ra Instancia Civil 4to Turno - Capital" required>
          </div>
          <div class="field-group">
            <label class="field-label" for="nc-secretaria">Secretaría</label>
            <input id="nc-secretaria" class="field" placeholder="Ej. Secretaría N° 7" value="Secretaría N° 1">
          </div>
        </div>

        <div class="field-row-3">
          <div class="field-group">
            <label class="field-label" for="nc-estado">Estado Inicial</label>
            <select id="nc-estado" class="field">
              <option value="En trámite">En trámite</option>
              <option value="Intimación y Embargo">Intimación y Embargo</option>
              <option value="Etapa Probatoria">Etapa Probatoria</option>
              <option value="Traslado de Excepciones">Traslado de Excepciones</option>
              <option value="Autos para Sentencia">Autos para Sentencia</option>
            </select>
          </div>
          <div class="field-group">
            <label class="field-label" for="nc-riesgo">Nivel de Riesgo</label>
            <select id="nc-riesgo" class="field">
              <option value="Medio">Medio</option>
              <option value="Alto">Alto</option>
              <option value="Bajo">Bajo</option>
            </select>
          </div>
          <div class="field-group">
            <label class="field-label" for="nc-dias">Días para Vencimiento (opcional)</label>
            <input id="nc-dias" type="number" min="1" max="365" class="field" placeholder="Ej. 5">
          </div>
        </div>

        <label class="field-label" for="nc-resolucion">Última Actuación o Síntesis Fáctica</label>
        <textarea id="nc-resolucion" class="field" rows="3" placeholder="Providencia, resolución o nota procesal inicial..."></textarea>

        <label class="field-label" for="nc-doc">Documento Inicial Asociado</label>
        <input id="nc-doc" class="field" placeholder="Ej. Escrito de Demanda y Poder General">

        <div class="action-row">
          <button type="submit" class="btn gold">Guardar Expediente en el Sistema</button>
        </div>
      </form>
    </section>
  `;
}

export function renderVigilanciaCsjView(appState, runtime) {
  const v = runtime.vigilancia;
  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">MONITOREO DE CAUSAS CSJ · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Vigilancia de Expedientes CSJ</h1>
        <p class="page-lead">Consultá cualquier número de expediente ante la Corte Suprema de Justicia con análisis procesal asistido por Lexia IA (Gemini) y acceso directo a Judisoft e Ingresos Judiciales.</p>
      </div>
    </div>

    <div class="panel-grid">
      <section class="panel">
        <span class="tag">ANÁLISIS DE ESTADO PROCESAL CON IA</span>
        <h3>Consultar Expediente CSJ</h3>
        <form id="vig-analyze-form">
          <div class="field-row-2">
            <div class="field-group">
              <label class="field-label" for="vig-num">N° / Año de Expediente *</label>
              <input id="vig-num" class="field" value="${escapeHtml(v.expNumber || "145/2025")}" placeholder="Ej. 145/2025" required>
            </div>
            <div class="field-group">
              <label class="field-label" for="vig-fuero">Fuero</label>
              <select id="vig-fuero" class="field">
                ${["Civil y Comercial", "Laboral", "Penal", "Niñez y Adolescencia", "Constitucional"]
                  .map((fu) => `<option value="${fu}" ${v.fuero === fu ? "selected" : ""}>${fu}</option>`)
                  .join("")}
              </select>
            </div>
          </div>
          <label class="field-label" for="vig-query">Situación o providencia a evaluar</label>
          <textarea id="vig-query" class="field" rows="3" placeholder="Ej. Traslado de excepciones previas o mandamiento de intimación de pago...">${escapeHtml(v.query || "")}</textarea>
          <button type="submit" class="btn gold" ${v.loading ? "disabled" : ""}>
            ${v.loading ? "Analizando..." : "Analizar Estado Procesal con Lexia ✦"}
          </button>
        </form>
        ${
          v.result
            ? `<div class="result-box-rich">
                <strong>${escapeHtml(v.result.citation || "Diagnóstico CSJ")}</strong>
                <div>${escapeHtml(v.result.text).replace(/\n/g, "<br>")}</div>
              </div>`
            : ""
        }
      </section>

      <section class="panel">
        <span class="tag">PORTALES JUDICIALES DIGITALES</span>
        <h3>Sistema de Aplicaciones CSJ</h3>
        <div class="stack-sm">
          <a class="source-mini-card" href="https://www.csj.gov.py/gestion/" target="_blank" rel="noopener noreferrer"><div><strong>CSJ — Gestión Judicial</strong><small>Consulta de causas y despachos</small></div><span>Abrir ↗</span></a>
          <a class="source-mini-card" href="https://apps.csj.gov.py/login" target="_blank" rel="noopener noreferrer"><div><strong>CSJ Aplicaciones — Login / Judisoft</strong><small>Expediente judicial electrónico</small></div><span>Abrir ↗</span></a>
          <a class="source-mini-card" href="https://apps.csj.gov.py/ingresos-judiciales" target="_blank" rel="noopener noreferrer"><div><strong>CSJ — Ingresos Judiciales</strong><small>Liquidación y pago de tasas</small></div><span>Abrir ↗</span></a>
          <a class="source-mini-card" href="https://www.csj.gov.py/portal" target="_blank" rel="noopener noreferrer"><div><strong>CSJ — Portal Institucional</strong><small>Acordadas y comunicados</small></div><span>Abrir ↗</span></a>
        </div>
      </section>
    </div>
  `;
}

export function renderCalendarioView(appState, runtime) {
  const filter = runtime.calendarFilter || "Todos";
  const events = appState.calendario.filter((e) => {
    if (filter === "Pendientes") return !e.completed;
    if (filter === "Completados") return e.completed;
    return true;
  });

  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">AGENDA JUDICIAL Y VENCIMIENTOS · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Calendario Judicial</h1>
        <p class="page-lead">Programá audiencias, diligencias y plazos perentorios vinculados a tus causas.</p>
      </div>
    </div>

    <div class="panel-grid">
      <section class="panel">
        <h3>Agendar Nuevo Evento o Vencimiento</h3>
        <form id="cal-add-form">
          <label class="field-label" for="cal-title">Descripción del Evento *</label>
          <input id="cal-title" class="field" placeholder="Ej. Audiencia de conciliación laboral" required>
          <div class="field-row-2">
            <div class="field-group">
              <label class="field-label" for="cal-date">Fecha *</label>
              <input id="cal-date" type="date" class="field" value="2026-11-25" required>
            </div>
            <div class="field-group">
              <label class="field-label" for="cal-time">Hora</label>
              <input id="cal-time" type="time" class="field" value="09:00">
            </div>
          </div>
          <div class="field-row-2">
            <div class="field-group">
              <label class="field-label" for="cal-type">Tipo</label>
              <select id="cal-type" class="field">
                <option value="Audiencia">Audiencia</option>
                <option value="Vencimiento">Vencimiento</option>
                <option value="Diligencia">Diligencia</option>
              </select>
            </div>
            <div class="field-group">
              <label class="field-label" for="cal-exp">Expediente Asociado</label>
              <input id="cal-exp" class="field" placeholder="Ej. 145/2025">
            </div>
          </div>
          <button type="submit" class="btn gold">Agregar a la Agenda</button>
        </form>
      </section>

      <section class="panel">
        <div class="panel-head-between">
          <h3>Eventos Programados (${events.length})</h3>
          <div class="segmented-tabs">
            ${["Todos", "Pendientes", "Completados"]
              .map((t) => `<button type="button" class="seg-btn ${filter === t ? "active" : ""}" data-cal-filter="${t}">${t}</button>`)
              .join("")}
          </div>
        </div>
        <div class="stack-sm">
          ${
            events.length
              ? events
                  .map(
                    (ev) => `
                  <article class="list-card-row">
                    <label class="task-inline">
                      <input type="checkbox" ${ev.completed ? "checked" : ""} data-toggle-cal="${escapeHtml(ev.id)}">
                      <div>
                        <span class="tag">${escapeHtml(ev.type)} · ${escapeHtml(ev.date)} ${escapeHtml(ev.time)}</span>
                        <strong class="${ev.completed ? "line-through" : ""}">${escapeHtml(ev.title)}</strong>
                        <small class="muted-text">${ev.expedienteRef ? `Causa: ${escapeHtml(ev.expedienteRef)}` : ""}</small>
                      </div>
                    </label>
                    <button type="button" class="btn-mini danger" data-del-cal="${escapeHtml(ev.id)}">✕</button>
                  </article>`
                  )
                  .join("")
              : `<div class="empty-state">No hay eventos en esta categoría.</div>`
          }
        </div>
      </section>
    </div>
  `;
}

export function renderContactosView(appState, runtime) {
  const f = runtime.contactsFilter;
  const q = String(f.query || "").toLowerCase().trim();
  const list = appState.contactos.filter((c) => {
    const mRole = f.role === "Todos" || c.role === f.role;
    const mQ =
      !q ||
      c.name.toLowerCase().includes(q) ||
      c.email.toLowerCase().includes(q) ||
      c.docId.toLowerCase().includes(q);
    return mRole && mQ;
  });

  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">DIRECTORIO JUDICIAL · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Directorio de Contactos</h1>
        <p class="page-lead">Centralizá juzgados, fiscalías, clientes y abogados corresponsales con sus datos de contacto.</p>
      </div>
    </div>

    <div class="panel-grid">
      <section class="panel">
        <h3>Nuevo Contacto</h3>
        <form id="contact-add-form">
          <label class="field-label" for="cnt-name">Nombre / Juzgado / Institución *</label>
          <input id="cnt-name" class="field" placeholder="Ej. Juzgado Civil 2do Turno - Luque" required>
          <div class="field-row-2">
            <div class="field-group">
              <label class="field-label" for="cnt-role">Categoría</label>
              <select id="cnt-role" class="field">
                <option value="Cliente">Cliente</option>
                <option value="Juzgado">Juzgado</option>
                <option value="Fiscalía">Fiscalía</option>
                <option value="Corresponsal">Corresponsal</option>
              </select>
            </div>
            <div class="field-group">
              <label class="field-label" for="cnt-doc">C.I. / RUC / Matrícula</label>
              <input id="cnt-doc" class="field" placeholder="Ej. RUC 80000001-0">
            </div>
          </div>
          <div class="field-row-2">
            <div class="field-group">
              <label class="field-label" for="cnt-phone">Teléfono</label>
              <input id="cnt-phone" class="field" placeholder="+595 981 ...">
            </div>
            <div class="field-group">
              <label class="field-label" for="cnt-email">Correo Electrónico</label>
              <input id="cnt-email" type="email" class="field" placeholder="correo@ejemplo.py">
            </div>
          </div>
          <button type="submit" class="btn gold">Guardar Contacto</button>
        </form>
      </section>

      <section class="panel">
        <div class="panel-head-between">
          <h3>Contactos (${list.length})</h3>
          <input type="search" id="cnt-search" class="field search-compact" value="${escapeHtml(f.query || "")}" placeholder="Buscar contacto...">
        </div>
        <div class="chip-filter-bar">
          ${["Todos", "Cliente", "Juzgado", "Fiscalía", "Corresponsal"]
            .map((r) => `<button type="button" class="filter-chip ${f.role === r ? "active" : ""}" data-cnt-role="${r}">${r}</button>`)
            .join("")}
        </div>
        <div class="stack-sm">
          ${
            list.length
              ? list
                  .map(
                    (c) => `
                  <article class="list-card-row">
                    <div>
                      <span class="tag">${escapeHtml(c.role)} · ${escapeHtml(c.docId || "S/N")}</span>
                      <strong>${escapeHtml(c.name)}</strong>
                      <small class="muted-text">${escapeHtml(c.phone)} · ${escapeHtml(c.email)}</small>
                    </div>
                    <button type="button" class="btn-mini danger" data-del-contact="${escapeHtml(c.id)}">✕</button>
                  </article>`
                  )
                  .join("")
              : `<div class="empty-state">No hay contactos para ese criterio.</div>`
          }
        </div>
      </section>
    </div>
  `;
}

export function renderReportesView(appState) {
  const cases = appState.expedientes || [];
  const totalTasks = cases.reduce((acc, c) => acc + c.tareas.length, 0);
  const doneTasks = cases.reduce((acc, c) => acc + c.tareas.filter((t) => t.done).length, 0);
  const taskPct = totalTasks ? Math.round((doneTasks / totalTasks) * 100) : 0;

  const risks = { Alto: 0, Medio: 0, Bajo: 0 };
  cases.forEach((c) => {
    risks[c.riesgo] = (risks[c.riesgo] || 0) + 1;
  });

  const fueros = {};
  cases.forEach((c) => {
    fueros[c.fuero] = (fueros[c.fuero] || 0) + 1;
  });
  const maxFuero = Math.max(1, ...Object.values(fueros));

  return `
    <div class="page-header-row">
      <div>
        <p class="eyebrow">ANALÍTICA DEL ESTUDIO JURÍDICO · ${PLATFORM_DOMAIN.toUpperCase()}</p>
        <h1 class="page-title">Reportes de Actividad y Métricas</h1>
        <p class="page-lead">Indicadores dinámicos en vivo sobre tu cartera judicial, cumplimiento de tareas y distribución de riesgo procesal.</p>
      </div>
      <button type="button" class="btn gold" id="rep-export-pdf">Exportar Reporte Gerencial PDF A4</button>
    </div>

    <div class="panel-grid">
      <section class="panel">
        <span class="tag">GRÁFICO DINÁMICO POR FUERO</span>
        <h3>Volumen de Expedientes por Fuero</h3>
        <svg viewBox="0 0 420 ${Math.max(120, Object.keys(fueros).length * 46)}" class="svg-chart" role="img" aria-label="Gráfico de expedientes por fuero">
          ${Object.entries(fueros)
            .map(([label, val], idx) => {
              const y = idx * 42 + 12;
              const width = Math.max(24, Math.round((val / maxFuero) * 230));
              return `
                <text x="4" y="${y + 16}" class="chart-label">${escapeHtml(label)}</text>
                <rect x="145" y="${y}" width="${width}" height="22" rx="6" class="chart-bar"></rect>
                <text x="${153 + width}" y="${y + 16}" class="chart-val">${val}</text>`;
            })
            .join("")}
        </svg>
      </section>

      <section class="panel">
        <span class="tag">NIVEL DE RIESGO Y PRODUCTIVIDAD</span>
        <h3>Estado de Cartera y Tareas</h3>
        <div class="breakdown-list">
          <div class="list-row"><span>Riesgo Alto (Vencimientos urgentes)</span><strong>${risks.Alto} causas</strong></div>
          <div class="list-row"><span>Riesgo Medio (Seguimiento activo)</span><strong>${risks.Medio} causas</strong></div>
          <div class="list-row"><span>Riesgo Bajo / Autos para Sentencia</span><strong>${risks.Bajo} causas</strong></div>
          <div class="list-row"><span>Avance de Tareas Procesales</span><strong>${doneTasks} de ${totalTasks} (${taskPct}%)</strong></div>
          <div class="list-row"><span>Cálculos Históricos Emitidos</span><strong>${appState.calculationHistory.length}</strong></div>
        </div>
      </section>
    </div>
  `;
}

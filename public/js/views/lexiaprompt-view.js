/**
 * Vista Completa de LexiaPrompt — Generador de Prompts Jurídicos Profesionales para Paraguay
 * 7 Áreas · 14 Plantillas · Asistente 4 Pasos · Biblioteca · Mis Prompts Guardados · Fuentes & Ética
 */

import {
  DAILY_TIPS,
  ETHICAL_DO_LIST,
  ETHICAL_DO_NOT_LIST,
  GOLDEN_RULES,
  LEXIAPROMPT_AREAS,
  LEXIAPROMPT_TEMPLATES,
  OFFICIAL_PORTAL_SOURCES,
  PROFESSIONAL_ROLES,
  buildLexiaPrompt,
  buildTemplatePreviewPrompt,
  getAreaById,
  getTemplateById,
  getTemplatesByArea,
  sourceById
} from "../lexiaprompt-catalog.js";
import { escapeHtml } from "../pdf-export.js";
import { getActiveUserOwnerId } from "../storage.js";

export function renderLexiaPromptView(appState, runtime) {
  const lp = runtime.lexiaPrompt;
  const activeTab = lp.tab || "generator";
  const tipText = DAILY_TIPS[lp.tipIndex % DAILY_TIPS.length];
  const ownerId = getActiveUserOwnerId(appState);
  const userPrompts = appState.savedPrompts.filter((p) => p.ownerId === ownerId);

  const selectedArea = getAreaById(lp.areaId);
  const areaTemplates = getTemplatesByArea(selectedArea.id);
  const selectedTemplate = areaTemplates.some((t) => t.id === lp.templateId)
    ? getTemplateById(lp.templateId)
    : areaTemplates[0];

  const previewModalHtml = lp.previewTemplateId
    ? (() => {
        const tpl = getTemplateById(lp.previewTemplateId);
        const tplArea = getAreaById(tpl.areaId);
        const previewPrompt = buildTemplatePreviewPrompt(tpl);
        return `
          <div class="modal-backdrop" id="lp-preview-modal">
            <div class="modal-card modal-lg">
              <div class="panel-head-between">
                <div>
                  <span class="tag">${escapeHtml(tplArea.displayName.toUpperCase())}</span>
                  <h3>${escapeHtml(tpl.title)}</h3>
                </div>
                <button type="button" class="btn-mini" id="lp-close-preview">✕</button>
              </div>
              <p>${escapeHtml(tpl.shortDescription)}</p>
              <div class="grid-2-gap">
                <div class="subpanel">
                  <h4>¿Qué incluye este prompt?</h4>
                  <ul>${tpl.includesSummary.map((i) => `<li>${escapeHtml(i)}</li>`).join("")}</ul>
                </div>
                <div class="subpanel">
                  <h4>Campos requeridos (${tpl.fields.length})</h4>
                  <ul>${tpl.fields.map((f) => `<li>${escapeHtml(f.label)}</li>`).join("")}</ul>
                </div>
              </div>
              <h4>Vista previa estructural de la instrucción</h4>
              <pre class="prompt-code-box">${escapeHtml(previewPrompt)}</pre>
              <div class="action-row">
                <button type="button" class="btn gold" data-lp-use-template="${escapeHtml(tpl.id)}">Usar Esta Plantilla en Generador</button>
                <button type="button" class="btn" data-copy-prompt="${escapeHtml(previewPrompt)}">Copiar Vista Previa</button>
              </div>
            </div>
          </div>`;
      })()
    : "";

  const viewSavedModalHtml = lp.viewingPromptId
    ? (() => {
        const saved = userPrompts.find((p) => p.id === lp.viewingPromptId);
        if (!saved) return "";
        return `
          <div class="modal-backdrop" id="lp-view-saved-modal">
            <div class="modal-card modal-lg">
              <div class="panel-head-between">
                <div>
                  <span class="tag">${escapeHtml(saved.areaName)} · ${escapeHtml(saved.templateTitle)}</span>
                  <h3>${escapeHtml(saved.title)}</h3>
                </div>
                <button type="button" class="btn-mini" id="lp-close-saved-modal">✕</button>
              </div>
              <pre class="prompt-code-box">${escapeHtml(saved.promptText)}</pre>
              <div class="action-row">
                <button type="button" class="btn gold" data-copy-prompt="${escapeHtml(saved.promptText)}">Copiar Prompt</button>
                <button type="button" class="btn" data-lp-send-to-chat="${escapeHtml(saved.promptText)}">Probar en Lexia IA</button>
                <button type="button" class="btn" data-lp-edit-saved="${escapeHtml(saved.id)}">Editar</button>
              </div>
            </div>
          </div>`;
      })()
    : "";

  const editSavedModalHtml = lp.editingPromptId
    ? (() => {
        const saved = userPrompts.find((p) => p.id === lp.editingPromptId);
        if (!saved) return "";
        return `
          <div class="modal-backdrop" id="lp-edit-saved-modal">
            <div class="modal-card modal-lg">
              <div class="panel-head-between">
                <h3>Editar Prompt Guardado</h3>
                <button type="button" class="btn-mini" id="lp-close-edit-modal">✕</button>
              </div>
              <form id="lp-edit-saved-form">
                <input type="hidden" name="id" value="${escapeHtml(saved.id)}">
                <label class="field-label" for="lp-edit-title">Título del Prompt</label>
                <input id="lp-edit-title" name="title" class="field" value="${escapeHtml(saved.title)}" required>
                <label class="field-label" for="lp-edit-body">Texto de la Instrucción Jurídica</label>
                <textarea id="lp-edit-body" name="promptText" class="field" rows="12" required>${escapeHtml(saved.promptText)}</textarea>
                <div class="action-row">
                  <button type="submit" class="btn gold">Guardar Cambios</button>
                  <button type="button" class="btn" id="lp-cancel-edit-modal">Cancelar</button>
                </div>
              </form>
            </div>
          </div>`;
      })()
    : "";

  return `
    <section class="lp-hero">
      <div>
        <span class="tag">INGENIERÍA DE PROMPTS JURÍDICOS · PARAGUAY</span>
        <h1 class="page-title">LexiaPrompt - Prompts Jurídicos Profesionales para Paraguay</h1>
        <p class="page-lead">Genera instrucciones precisas, estructuradas y ancladas a fuentes oficiales paraguayas para obtener mejores resultados de la IA. No redacta escritos definitivos por sí solo: construye la instrucción verificable para usar en ChatGPT, Claude, Gemini o Lexia IA.</p>
        <div class="action-row">
          <button type="button" class="btn gold" id="lp-cta-create">Crear Mi Primer Prompt →</button>
          <button type="button" class="btn" id="lp-cta-library">Ver Plantillas (14)</button>
        </div>
      </div>
      <div class="lp-kpi-grid">
        <div class="lp-kpi"><strong>7</strong><span>Áreas del Derecho</span></div>
        <div class="lp-kpi"><strong>14</strong><span>Plantillas Profesionales</span></div>
        <div class="lp-kpi"><strong>8</strong><span>Fuentes Oficiales de Paraguay</span></div>
      </div>
    </section>

    <div class="daily-tip-banner">
      <div>
        <span class="tip-label">CONSEJO DEL DÍA</span>
        <p>${escapeHtml(tipText)}</p>
      </div>
      <button type="button" class="btn-mini" id="lp-next-tip">Siguiente consejo ↻</button>
    </div>

    <div class="subtab-bar">
      <button type="button" class="subtab-btn ${activeTab === "generator" ? "active" : ""}" data-lp-tab="generator">1. Generador (4 Pasos)</button>
      <button type="button" class="subtab-btn ${activeTab === "library" ? "active" : ""}" data-lp-tab="library">2. Biblioteca (14)</button>
      <button type="button" class="subtab-btn ${activeTab === "saved" ? "active" : ""}" data-lp-tab="saved">3. Mis Prompts (${userPrompts.length})</button>
      <button type="button" class="subtab-btn ${activeTab === "ethics" ? "active" : ""}" data-lp-tab="ethics">4. Fuentes y Ética</button>
    </div>

    ${activeTab === "generator" ? renderGeneratorSection(lp, selectedArea, areaTemplates, selectedTemplate) : ""}
    ${activeTab === "library" ? renderLibrarySection(lp) : ""}
    ${activeTab === "saved" ? renderSavedSection(lp, userPrompts) : ""}
    ${activeTab === "ethics" ? renderEthicsAndSourcesSection() : ""}

    ${previewModalHtml}
    ${viewSavedModalHtml}
    ${editSavedModalHtml}
  `;
}

function renderGeneratorSection(lp, selectedArea, areaTemplates, selectedTemplate) {
  const step = lp.step || 1;
  const primarySrc = sourceById(selectedArea.primarySourceId);
  const secondarySrc = sourceById(selectedArea.secondarySourceId);

  const stepperHtml = `
    <div class="wizard-steps">
      ${[
        [1, "Área del Derecho"],
        [2, "Tipo de Prompt"],
        [3, "Detalles del Caso"],
        [4, "Prompt Generado"]
      ]
        .map(
          ([num, label]) => `
          <button type="button" class="wizard-step ${step === num ? "active" : step > num ? "done" : ""}" data-lp-step="${num}">
            <span>${num}</span><b>${label}</b>
          </button>`
        )
        .join("")}
    </div>`;

  if (step === 1) {
    return `
      <section class="panel">
        ${stepperHtml}
        <h3>Paso 1 — Seleccioná el Área del Derecho</h3>
        <p>Cada área vincula automáticamente las fuentes oficiales recomendadas de la República del Paraguay.</p>
        <div class="area-cards-grid">
          ${LEXIAPROMPT_AREAS.map((area) => {
            const pSrc = sourceById(area.primarySourceId);
            const sSrc = sourceById(area.secondarySourceId);
            const selected = area.id === selectedArea.id;
            return `
              <button type="button" class="selectable-card ${selected ? "selected" : ""}" data-lp-area="${area.id}">
                <span class="tag">${area.displayName.toUpperCase()}</span>
                <strong>${escapeHtml(area.displayName)}</strong>
                <small>2 plantillas especializadas</small>
                <div class="source-micro">${escapeHtml(pSrc.shortName)} · ${escapeHtml(sSrc.shortName)}</div>
              </button>`;
          }).join("")}
        </div>
        <div class="action-row">
          <button type="button" class="btn gold" id="lp-step1-next">Continuar al Paso 2: Plantillas de ${escapeHtml(selectedArea.displayName)} →</button>
        </div>
      </section>`;
  }

  if (step === 2) {
    return `
      <section class="panel">
        ${stepperHtml}
        <h3>Paso 2 — Tipo de Prompt en ${escapeHtml(selectedArea.displayName)}</h3>
        <p>Fuente principal del área: <a href="${escapeHtml(primarySrc.url)}" target="_blank" rel="noopener noreferrer">${escapeHtml(primarySrc.title)} ↗</a> · Complementaria: <a href="${escapeHtml(secondarySrc.url)}" target="_blank" rel="noopener noreferrer">${escapeHtml(secondarySrc.title)} ↗</a></p>
        <div class="panel-grid">
          ${areaTemplates
            .map(
              (tpl) => `
              <div class="selectable-card ${tpl.id === selectedTemplate.id ? "selected" : ""}" data-lp-template="${tpl.id}" role="button" tabindex="0">
                <div class="tag-row">${tpl.tags.map((t) => `<span class="pill">${escapeHtml(t)}</span>`).join("")}</div>
                <strong>${escapeHtml(tpl.title)}</strong>
                <p>${escapeHtml(tpl.shortDescription)}</p>
                <ul class="mini-list">${tpl.includesSummary.map((inc) => `<li>${escapeHtml(inc)}</li>`).join("")}</ul>
              </div>`
            )
            .join("")}
        </div>
        <div class="action-row">
          <button type="button" class="btn" data-lp-step="1">← Cambiar Área</button>
          <button type="button" class="btn gold" id="lp-step2-next">Completar Datos del Caso →</button>
        </div>
      </section>`;
  }

  if (step === 3) {
    const errorHtml = lp.validationError
      ? `<div class="alert-error" role="alert">${escapeHtml(lp.validationError)}</div>`
      : "";
    return `
      <section class="panel">
        ${stepperHtml}
        <h3>Paso 3 — Detalles del Caso: ${escapeHtml(selectedTemplate.title)}</h3>
        <p>${escapeHtml(selectedTemplate.shortDescription)}</p>
        ${errorHtml}
        <form id="lp-fields-form">
          <div class="field-row-2">
            <div class="field-group">
              <label class="field-label" for="lp-role-select">Rol Profesional</label>
              <select id="lp-role-select" class="field">
                ${PROFESSIONAL_ROLES.map(
                  (role) => `<option value="${escapeHtml(role)}" ${lp.selectedRole === role ? "selected" : ""}>${escapeHtml(role)}</option>`
                ).join("")}
              </select>
            </div>
            <div class="field-group">
              <label class="field-label" for="lp-custom-norm">Norma o Artículo Referencial (Opcional)</label>
              <input id="lp-custom-norm" class="field" value="${escapeHtml(lp.customNormReference || "")}" placeholder="Si lo dejás vacío, exigirá consultar BACN y CSJ sin inventar">
            </div>
          </div>

          <div class="dynamic-fields-grid">
            ${selectedTemplate.fields
              .map((spec) => {
                const val = lp.fieldValues[spec.key] || "";
                return `
                  <div class="field-group ${spec.multiline ? "col-span-2" : ""}">
                    <label class="field-label" for="lp-field-${spec.key}">${escapeHtml(spec.label)} ${spec.required ? "*" : ""}</label>
                    ${
                      spec.multiline
                        ? `<textarea id="lp-field-${spec.key}" data-lp-field="${spec.key}" class="field" rows="3" placeholder="${escapeHtml(spec.placeholder)}">${escapeHtml(val)}</textarea>`
                        : `<input id="lp-field-${spec.key}" data-lp-field="${spec.key}" class="field" value="${escapeHtml(val)}" placeholder="${escapeHtml(spec.placeholder)}">`
                    }
                  </div>`;
              })
              .join("")}
          </div>

          <div class="action-row">
            <button type="button" class="btn" data-lp-step="2">← Cambiar Plantilla</button>
            <button type="button" class="btn" id="lp-fill-example">Completar con Ejemplo Guía</button>
            <button type="submit" class="btn gold">Generar Prompt Verificable →</button>
          </div>
        </form>
      </section>`;
  }

  // Paso 4: Prompt Generado
  const generated =
    lp.generatedPrompt ||
    buildLexiaPrompt({
      template: selectedTemplate,
      fieldValues: lp.fieldValues,
      selectedRole: lp.selectedRole,
      customNormReference: lp.customNormReference
    });

  return `
    <section class="panel">
      ${stepperHtml}
      <div class="panel-head-between">
        <div>
          <span class="tag">PASO 4 · INSTRUCCIÓN LISTA Y VERIFICABLE</span>
          <h3>${escapeHtml(selectedTemplate.title)} (${escapeHtml(selectedArea.displayName)})</h3>
        </div>
        <div class="action-row-compact">
          <button type="button" class="btn gold" data-copy-prompt="${escapeHtml(generated)}">Copiar Prompt</button>
          <button type="button" class="btn" id="lp-save-generated">Guardar en Mis Prompts</button>
          <button type="button" class="btn" data-lp-send-to-chat="${escapeHtml(generated)}">Probar en Lexia IA</button>
        </div>
      </div>

      <pre class="prompt-code-box" id="lp-generated-output">${escapeHtml(generated)}</pre>

      <div class="notice warning">
        <b>Advertencia Profesional Obligatoria</b>
        <span>Verificar antes de usar en un procedimiento legal. Verificar toda cita con fuentes oficiales antes de su uso profesional. La IA es un asistente de apoyo, no sustituye el criterio del abogado.</span>
      </div>

      <div class="action-row">
        <button type="button" class="btn" data-lp-step="3">← Editar Datos del Caso</button>
        <button type="button" class="btn" id="lp-reset-wizard">Crear Otro Prompt</button>
      </div>
    </section>`;
}

function renderLibrarySection(lp) {
  const q = String(lp.libraryQuery || "").toLowerCase().trim();
  const filterArea = lp.libraryAreaFilter || "all";

  const filtered = LEXIAPROMPT_TEMPLATES.filter((tpl) => {
    const matchArea = filterArea === "all" || tpl.areaId === filterArea;
    const matchQ =
      !q ||
      tpl.title.toLowerCase().includes(q) ||
      tpl.shortDescription.toLowerCase().includes(q) ||
      tpl.tags.some((t) => t.toLowerCase().includes(q));
    return matchArea && matchQ;
  });

  return `
    <section class="panel">
      <div class="panel-head-between">
        <div>
          <h3>Biblioteca de 14 Plantillas Jurídicas</h3>
          <p>Buscá por palabra clave o filtrá por una de las 7 áreas del derecho paraguayo.</p>
        </div>
        <input type="search" id="lp-library-search" class="field search-compact" value="${escapeHtml(lp.libraryQuery || "")}" placeholder="Buscar plantilla (ej. alquiler, amparo, despido)...">
      </div>

      <div class="chip-filter-bar">
        <button type="button" class="filter-chip ${filterArea === "all" ? "active" : ""}" data-lp-lib-area="all">Todas (14)</button>
        ${LEXIAPROMPT_AREAS.map(
          (a) =>
            `<button type="button" class="filter-chip ${filterArea === a.id ? "active" : ""}" data-lp-lib-area="${a.id}">${escapeHtml(a.displayName)} (2)</button>`
        ).join("")}
      </div>

      ${
        filtered.length
          ? `<div class="module-grid">
              ${filtered
                .map((tpl) => {
                  const area = getAreaById(tpl.areaId);
                  return `
                    <article class="panel card-nested">
                      <span class="tag">${escapeHtml(area.displayName.toUpperCase())}</span>
                      <h4>${escapeHtml(tpl.title)}</h4>
                      <p>${escapeHtml(tpl.shortDescription)}</p>
                      <div class="tag-row">${tpl.tags.map((t) => `<span class="pill">${escapeHtml(t)}</span>`).join("")}</div>
                      <div class="action-row">
                        <button type="button" class="btn-mini" data-lp-preview="${tpl.id}">Vista Previa</button>
                        <button type="button" class="btn-mini gold" data-lp-use-template="${tpl.id}">Usar →</button>
                      </div>
                    </article>`;
                })
                .join("")}
            </div>`
          : `<div class="empty-state">No se encontraron plantillas para ese criterio. Probá limpiar el filtro.</div>`
      }
    </section>`;
}

function renderSavedSection(lp, userPrompts) {
  const q = String(lp.savedQuery || "").toLowerCase().trim();
  const filtered = userPrompts.filter(
    (p) =>
      !q ||
      p.title.toLowerCase().includes(q) ||
      p.areaName.toLowerCase().includes(q) ||
      p.templateTitle.toLowerCase().includes(q)
  );

  return `
    <section class="panel">
      <div class="panel-head-between">
        <div>
          <h3>Mis Prompts Guardados</h3>
          <p>Almacenados localmente por perfil profesional. Podés ver, editar, copiar o eliminar tus instrucciones.</p>
        </div>
        <input type="search" id="lp-saved-search" class="field search-compact" value="${escapeHtml(lp.savedQuery || "")}" placeholder="Buscar en mis prompts...">
      </div>

      ${
        filtered.length
          ? `<div class="saved-prompts-list">
              ${filtered
                .map(
                  (p) => `
                  <article class="list-card-row">
                    <div>
                      <span class="tag">${escapeHtml(p.areaName)} · ${escapeHtml(p.templateTitle)}</span>
                      <strong>${escapeHtml(p.title)}</strong>
                      <small class="muted-text">Rol: ${escapeHtml(p.role)} · Guardado: ${escapeHtml(p.updatedAt)}</small>
                    </div>
                    <div class="action-row-compact">
                      <button type="button" class="btn-mini" data-lp-view-saved="${escapeHtml(p.id)}">Ver</button>
                      <button type="button" class="btn-mini" data-lp-edit-saved="${escapeHtml(p.id)}">Editar</button>
                      <button type="button" class="btn-mini gold" data-copy-prompt="${escapeHtml(p.promptText)}">Copiar</button>
                      <button type="button" class="btn-mini danger" data-lp-delete-saved="${escapeHtml(p.id)}">Eliminar</button>
                    </div>
                  </article>`
                )
                .join("")}
            </div>`
          : `<div class="empty-state">
              <p>Todavía no tenés prompts guardados.</p>
              <button type="button" class="btn gold" data-lp-tab="generator">Crear Mi Primer Prompt</button>
            </div>`
      }
    </section>`;
}

function renderEthicsAndSourcesSection() {
  return `
    <div class="panel-grid">
      <section class="panel">
        <span class="tag">8 FUENTES OFICIALES DE VERIFICACIÓN PARAGUAYA</span>
        <h3>Repositorios Obligatorios de Contraste</h3>
        <div class="notice warning compact">
          <b>Recordatorio</b>
          <span>Usar para verificar toda norma, artículo, acordada o fallo antes de presentar cualquier escrito judicial.</span>
        </div>
        <div class="stack-sm">
          ${OFFICIAL_PORTAL_SOURCES.map(
            (src, i) => `
              <a class="source-mini-card" href="${escapeHtml(src.url)}" target="_blank" rel="noopener noreferrer">
                <div>
                  <strong>${i + 1}. ${escapeHtml(src.title)}</strong>
                  <small>${escapeHtml(src.url)}</small>
                </div>
                <span>Abrir ↗</span>
              </a>`
          ).join("")}
        </div>
      </section>

      <section class="panel">
        <span class="tag">4 REGLAS DE ORO DEL PROMPTING JURÍDICO</span>
        <h3>Estándar Profesional LexiaPrompt</h3>
        <div class="stack-sm">
          ${GOLDEN_RULES.map(
            (r) => `
              <div class="rule-card">
                <span class="rule-num">${r.number}</span>
                <div>
                  <strong>${escapeHtml(r.title)}</strong>
                  <p>${escapeHtml(r.description)}</p>
                </div>
              </div>`
          ).join("")}
        </div>
      </section>
    </div>

    <div class="panel-grid">
      <section class="panel">
        <span class="tag-danger">GUÍA ÉTICA · QUÉ NO HACER</span>
        <h3>Prohibiciones Estrictas</h3>
        <ul class="ethics-list-no">
          ${ETHICAL_DO_NOT_LIST.map((item) => `<li>✕ ${escapeHtml(item)}</li>`).join("")}
        </ul>
      </section>

      <section class="panel">
        <span class="tag-success">GUÍA ÉTICA · QUÉ SÍ HACER</span>
        <h3>Buenas Prácticas Profesionales</h3>
        <ul class="ethics-list-yes">
          ${ETHICAL_DO_LIST.map((item) => `<li>✓ ${escapeHtml(item)}</li>`).join("")}
        </ul>
      </section>
    </div>
  `;
}

/**
 * Controlador Principal SPA — LEX IA Paraguay (www.lexiapy.com)
 */

import {
  checkAiEndpointStatus,
  queryLexiaAi
} from "./ai-client.js";
import {
  COMPLIANCE_ITEMS,
  CONTRACT_CLAUSES,
  GUIDED_DOCUMENT_TEMPLATES,
  MANUAL_CHAPTERS,
  NAV_ITEMS,
  PARAGUAYAN_LAWS,
  PLATFORM_DOMAIN
} from "./legal-data.js";
import {
  CURRENT_JORNAL_MINIMO,
  SALARIO_MINIMO_LEGAL,
  calculateExecutiveInterest,
  calculateJudicialFee,
  calculateLaborSettlement,
  calculateMTESSFine,
  formatGuaranies,
  sanitizePositiveFloat,
  sanitizePositiveInt
} from "./legal-engine.js";
import {
  DAILY_TIPS,
  LEXIAPROMPT_AREAS,
  OFFICIAL_PORTAL_SOURCES,
  buildLexiaPrompt,
  getAreaById,
  getTemplateById,
  getTemplatesByArea,
  validateTemplateFields
} from "./lexiaprompt-catalog.js";
import { escapeHtml, printFormalReport } from "./pdf-export.js";
import { anonymizeLegalText, reidentifyLegalText } from "./privacy-engine.js";
import {
  exportStateBackupJson,
  getActiveUserOwnerId,
  loadAppState,
  parseAndValidateBackupJson,
  resetAppState,
  saveAppState
} from "./storage.js";
import {
  renderCalculatorsView,
  renderEspecialesResultHtml,
  renderHonorariosResultInner,
  renderJurisprudenciaView,
  renderLaboralResultInner
} from "./views/calculators-and-laws.js";
import {
  renderCalendarioView,
  renderContactosView,
  renderDashboardView,
  renderDetalleCasoView,
  renderExpedientesView,
  renderNuevoCasoView,
  renderReportesView,
  renderVigilanciaCsjView
} from "./views/crm-views.js";
import {
  renderAsistenteView,
  renderChatMessagesHtml,
  renderInicioView,
  renderLiveCalculatorHtml
} from "./views/home-and-chat.js";
import { renderLexiaPromptView } from "./views/lexiaprompt-view.js";
import {
  renderAcademiaView,
  renderAvanzadasView,
  renderConfiguracionView,
  renderContactoView,
  renderDocumentosView,
  renderGestionView,
  renderLexiaLiveView,
  renderManualView,
  renderMarketplaceView,
  renderPlanesView
} from "./views/studio-and-manual.js";

const VALID_VIEWS = new Set([
  "inicio",
  "asistente",
  "lexiaprompt",
  "calculadoras",
  "documentos",
  "jurisprudencia",
  "dashboard",
  "expedientes",
  "detalle-caso",
  "nuevo-caso",
  "vigilancia",
  "calendario",
  "contactos",
  "reportes",
  "gestion",
  "lexia-live",
  "avanzadas",
  "academia",
  "marketplace",
  "planes",
  "contacto",
  "configuracion",
  "manual"
]);

const PRO_ONLY_VIEWS = new Set([
  "dashboard",
  "expedientes",
  "detalle-caso",
  "nuevo-caso",
  "vigilancia",
  "calendario",
  "contactos",
  "reportes",
  "gestion",
  "lexia-live",
  "avanzadas",
  "marketplace"
]);

const VIEW_LABELS = {
  inicio: "Inicio",
  asistente: "Asistente Lexia IA",
  lexiaprompt: "LexiaPrompt PY",
  calculadoras: "Calculadoras y PDF",
  documentos: "Documentos y Contratos",
  jurisprudencia: "Legislación y Jurisprudencia",
  dashboard: "Tablero de Casos",
  expedientes: "Lista de Expedientes",
  "detalle-caso": "Detalle del Caso",
  "nuevo-caso": "Registrar Nuevo Caso",
  vigilancia: "Vigilancia CSJ",
  calendario: "Calendario Judicial",
  contactos: "Directorio de Contactos",
  reportes: "Reportes y Métricas",
  gestion: "Gestión Profesional CRM",
  "lexia-live": "Lexia Live Audiencias",
  avanzadas: "Herramientas Avanzadas",
  academia: "Academia Jurídica",
  marketplace: "Marketplace",
  planes: "Planes LEX IA",
  contacto: "Contacto Institucional",
  configuracion: "Configuración",
  manual: "Manual de Funciones"
};

let appState = loadAppState();

if (!appState.chatMessages || appState.chatMessages.length === 0) {
  appState.chatMessages = [
    {
      id: "welcome-1",
      sender: "assistant",
      text:
        `¡Hola! Soy Lexia, el asistente de inteligencia artificial jurídica de LEX IA Paraguay (${PLATFORM_DOMAIN}). ` +
        "Estoy anclado a las 8 fuentes oficiales de legislación, jurisprudencia y gestión judicial de la República del Paraguay.",
      citation: "Ley 1376/88, Ley 213/93, Código Civil, C.P.C. y Portales Oficiales PY",
      verificationLinks: OFFICIAL_PORTAL_SOURCES.slice(0, 4).map((s) => ({ title: s.shortName, url: s.url }))
    }
  ];
  saveAppState(appState);
}

const runtime = {
  activeView: "inicio",
  aiMode: "local_fallback",
  isChatLoading: false,
  homeCalc: {
    tab: "honorarios",
    feeAmount: 120000000,
    feeMatter: "Civil y Comercial",
    feeInstance: "1ra Instancia (5% a 20%)",
    laborSalary: SALARIO_MINIMO_LEGAL,
    laborYears: 3,
    laborReason: "Despido Injustificado"
  },
  calculators: {
    tab: "honorarios",
    feeAmount: 150000000,
    feeMatter: "Civil y Comercial",
    feeInstance: "1ra Instancia (5% a 20%)",
    laborSalary: SALARIO_MINIMO_LEGAL,
    laborYears: 3,
    laborFraction: 0,
    laborReason: "Despido Injustificado",
    laborMonths: 10,
    laborDayHours: 0,
    laborNightHours: 0,
    execPrincipal: 50000000,
    execRate: 24,
    execDays: 90,
    fineDegree: "Grave",
    fineWorkers: 10
  },
  lexiaPrompt: {
    tab: "generator",
    step: 1,
    areaId: LEXIAPROMPT_AREAS[0].id,
    templateId: getTemplatesByArea(LEXIAPROMPT_AREAS[0].id)[0].id,
    selectedRole: "Abogado litigante",
    customNormReference: "",
    fieldValues: {},
    validationError: "",
    generatedPrompt: "",
    libraryQuery: "",
    libraryAreaFilter: "all",
    savedQuery: "",
    previewTemplateId: null,
    viewingPromptId: null,
    editingPromptId: null,
    tipIndex: 0
  },
  jurisprudencia: {
    query: "",
    category: "Todas",
    aiQuery: "",
    aiLoading: false,
    aiResult: null
  },
  expedientesFilter: { query: "", fuero: "Todos", riesgo: "Todos" },
  caseAiLoading: false,
  caseAiAnalysis: "",
  vigilancia: { expNumber: "145/2025", fuero: "Civil y Comercial", query: "", loading: false, result: null },
  calendarFilter: "Todos",
  contactsFilter: { query: "", role: "Todos" },
  documentos: {
    selectedTemplateId: "alquiler",
    partyA: "Estudio / Empleador S.A.",
    partyB: "Contraparte / Trabajador",
    selectedClauses: CONTRACT_CLAUSES.filter((c) => c.selected).map((c) => c.id),
    builtContract: ""
  },
  gestion: {
    client: "Banco Continental S.A.E.C.A.",
    hourlyRate: 350000,
    seconds: 0,
    running: false
  },
  lexiaLive: {
    seconds: 0,
    running: false,
    dictating: false,
    notes: "Audiencia de conciliación y sustanciación probatoria ante Juzgado Civil..."
  },
  avanzadas: {
    tab: "privacidad",
    rawText: "Sr. Carlos Benítez con C.I. N° 3.456.789 y RUC 80012345-6, domicilio en Asunción, tel. +595 981 555-210, correo carlos@estudio.py.",
    anonymizedText: "",
    tokenMap: {},
    tokenCount: 0,
    ediscoveryInput: "En Asunción, el 10/11/2026, por pagaré de Gs. 150.000.000 conforme Art. 439 C.P.C. y Ley 1376/88, C.I. N° 2.111.222."
  },
  academyAnswers: {},
  manual: { query: "", category: "Todos" }
};

let toastTimer = null;
let crmInterval = null;
let liveInterval = null;
let recognitionInstance = null;

function notify(message) {
  const toast = document.getElementById("toast");
  if (!toast) return;
  toast.textContent = message;
  toast.classList.add("show");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toast.classList.remove("show"), 2800);
}

async function copyToClipboard(text, successMsg = "Copiado al portapapeles") {
  try {
    if (navigator.clipboard && navigator.clipboard.writeText) {
      await navigator.clipboard.writeText(text);
    } else {
      const ta = document.createElement("textarea");
      ta.value = text;
      ta.style.position = "fixed";
      ta.style.left = "-9999px";
      document.body.appendChild(ta);
      ta.select();
      document.execCommand("copy");
      document.body.removeChild(ta);
    }
    notify(successMsg);
  } catch {
    notify("No se pudo copiar automáticamente; seleccioná el texto manualmente.");
  }
}

function applyThemeAndProfile() {
  const isDark = Boolean(appState.preferences.useDarkTheme);
  document.documentElement.setAttribute("data-theme", isDark ? "dark" : "light");

  const themeBtn = document.getElementById("theme-toggle-btn");
  if (themeBtn) {
    themeBtn.textContent = isDark ? "☀ Modo Claro" : "🌙 Modo Oscuro";
    themeBtn.setAttribute("aria-label", isDark ? "Cambiar a Modo Claro" : "Cambiar a Modo Oscuro");
  }

  const profileSelect = document.getElementById("profile-select");
  if (profileSelect) {
    profileSelect.value = appState.preferences.profileMode;
  }

  const avatar = document.getElementById("user-avatar");
  if (avatar) {
    const words = String(appState.preferences.lawyerName || "LP").trim().split(/\s+/);
    const initials = words.slice(0, 2).map((w) => w[0]?.toUpperCase() || "").join("") || "LP";
    avatar.textContent = initials;
    avatar.title = `${appState.preferences.lawyerName} (${appState.preferences.matriculaCsj})`;
  }

  renderSidebarNav();
}

function renderSidebarNav() {
  const nav = document.getElementById("main-nav");
  if (!nav) return;
  const isPro = appState.preferences.profileMode === "profesional";
  let lastGroup = "";
  let html = "";

  for (const item of NAV_ITEMS) {
    if (item.proOnly && !isPro) continue;
    if (item.group !== lastGroup) {
      html += `<div class="nav-label">${escapeHtml(item.group)}</div>`;
      lastGroup = item.group;
    }
    const active = runtime.activeView === item.id;
    html += `<button type="button" class="nav-item ${active ? "active" : ""}" data-go="${item.id}"><span>${item.icon}</span>${escapeHtml(item.label)}</button>`;
  }

  nav.innerHTML = html;
}

function updateAiStatusBadge() {
  const badge = document.getElementById("ai-status-pill");
  const foot = document.getElementById("sidebar-ai-status");
  const isLive = runtime.aiMode === "gemini_live";
  if (badge) {
    badge.textContent = isLive ? "GEMINI EN VIVO" : "MOTOR NORMATIVO PY";
    badge.classList.toggle("is-live", isLive);
  }
  if (foot) {
    foot.innerHTML = `<span class="status-dot ${isLive ? "live" : ""}"></span> ${isLive ? "Gemini API Conectada" : "Motor Jurídico PY Activo"}<small>${PLATFORM_DOMAIN} · Tiempo real</small>`;
  }
}

function captureFocusDescriptor() {
  const el = document.activeElement;
  if (!el || !el.id) return null;
  if (el.tagName !== "INPUT" && el.tagName !== "TEXTAREA") return null;
  return {
    id: el.id,
    start: typeof el.selectionStart === "number" ? el.selectionStart : null,
    end: typeof el.selectionEnd === "number" ? el.selectionEnd : null
  };
}

function restoreFocusDescriptor(desc) {
  if (!desc) return;
  const el = document.getElementById(desc.id);
  if (!el) return;
  el.focus({ preventScroll: true });
  if (desc.start !== null && typeof el.setSelectionRange === "function") {
    try {
      el.setSelectionRange(desc.start, desc.end);
    } catch {
      // input type=number/search might reject setSelectionRange in some engines
    }
  }
}

function renderActiveView({ preserveFocus = false } = {}) {
  const focusDesc = preserveFocus ? captureFocusDescriptor() : null;
  const container = document.getElementById("content");
  if (!container) return;

  const v = runtime.activeView;
  let html = "";
  switch (v) {
    case "inicio":
      html = renderInicioView(appState, runtime);
      break;
    case "asistente":
      html = renderAsistenteView(appState, runtime);
      break;
    case "lexiaprompt":
      html = renderLexiaPromptView(appState, runtime);
      break;
    case "calculadoras":
      html = renderCalculatorsView(appState, runtime);
      break;
    case "documentos":
      html = renderDocumentosView(runtime);
      break;
    case "jurisprudencia":
      html = renderJurisprudenciaView(appState, runtime);
      break;
    case "dashboard":
      html = renderDashboardView(appState);
      break;
    case "expedientes":
      html = renderExpedientesView(appState, runtime);
      break;
    case "detalle-caso":
      html = renderDetalleCasoView(appState, runtime);
      break;
    case "nuevo-caso":
      html = renderNuevoCasoView();
      break;
    case "vigilancia":
      html = renderVigilanciaCsjView(appState, runtime);
      break;
    case "calendario":
      html = renderCalendarioView(appState, runtime);
      break;
    case "contactos":
      html = renderContactosView(appState, runtime);
      break;
    case "reportes":
      html = renderReportesView(appState);
      break;
    case "gestion":
      html = renderGestionView(appState, runtime);
      break;
    case "lexia-live":
      html = renderLexiaLiveView(runtime);
      break;
    case "avanzadas":
      html = renderAvanzadasView(appState, runtime);
      break;
    case "academia":
      html = renderAcademiaView(runtime);
      break;
    case "marketplace":
      html = renderMarketplaceView();
      break;
    case "planes":
      html = renderPlanesView();
      break;
    case "contacto":
      html = renderContactoView(appState);
      break;
    case "configuracion":
      html = renderConfiguracionView(appState);
      break;
    case "manual":
      html = renderManualView(runtime);
      break;
    default:
      html = renderInicioView(appState, runtime);
  }

  container.innerHTML = html;

  const sectionLabel = document.getElementById("current-section");
  if (sectionLabel) {
    sectionLabel.textContent = VIEW_LABELS[v] || "Inicio";
  }

  renderSidebarNav();
  if (preserveFocus) {
    restoreFocusDescriptor(focusDesc);
  }

  // Keep chat stream scrolled to bottom when viewing chat
  const chatStream = document.getElementById("home-chat-stream") || document.getElementById("full-chat-stream");
  if (chatStream) {
    chatStream.scrollTop = chatStream.scrollHeight;
  }
}

function navigateTo(viewId, { syncUrl = true } = {}) {
  const cleanId = VALID_VIEWS.has(viewId) ? viewId : "inicio";
  if (runtime.activeView === "lexia-live" && cleanId !== "lexia-live" && runtime.lexiaLive.dictating && recognitionInstance) {
    try {
      recognitionInstance.stop();
    } catch {
      // ignore speech stop errors
    }
    runtime.lexiaLive.dictating = false;
  }
  if (PRO_ONLY_VIEWS.has(cleanId) && appState.preferences.profileMode !== "profesional") {
    appState.preferences.profileMode = "profesional";
    saveAppState(appState);
    applyThemeAndProfile();
    notify("Vista cambiada automáticamente a Profesional para abrir este módulo.");
  }

  runtime.activeView = cleanId;
  if (syncUrl && typeof window !== "undefined") {
    const targetHash = `#${cleanId}`;
    if (window.location.hash !== targetHash && window.history?.pushState) {
      window.history.pushState(null, "", targetHash);
    }
  }
  closeMobileSidebar();
  renderActiveView();
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function closeMobileSidebar() {
  document.getElementById("sidebar")?.classList.remove("open");
  document.getElementById("mobile-backdrop")?.classList.remove("show");
}

function openMobileSidebar() {
  document.getElementById("sidebar")?.classList.add("open");
  document.getElementById("mobile-backdrop")?.classList.add("show");
}

async function submitChatPrompt(rawPrompt) {
  const prompt = String(rawPrompt || "").trim();
  if (!prompt || runtime.isChatLoading) return;

  appState.chatMessages.push({
    id: `u-${Date.now()}`,
    sender: "user",
    text: prompt
  });
  runtime.isChatLoading = true;
  saveAppState(appState);

  if (runtime.activeView !== "inicio" && runtime.activeView !== "asistente") {
    runtime.activeView = "asistente";
  }
  renderActiveView();

  const history = appState.chatMessages.slice(0, -1);
  const reply = await queryLexiaAi({ prompt, contextType: "chat", history });

  runtime.isChatLoading = false;
  if (reply.mode) {
    runtime.aiMode = reply.mode;
    updateAiStatusBadge();
  }

  appState.chatMessages.push({
    id: `a-${Date.now()}`,
    sender: "assistant",
    text: reply.text,
    citation: reply.citation || "",
    verificationLinks: reply.verificationLinks || []
  });
  saveAppState(appState);
  renderActiveView();
}

function saveCalculationEntry(entry) {
  appState.calculationHistory.unshift({
    id: `calc-${Date.now()}`,
    createdAt: new Date().toLocaleString("es-PY"),
    ...entry
  });
  saveAppState(appState);
  notify("Cálculo guardado en Historial.");
  if (runtime.activeView === "calculadoras") renderActiveView();
}

function buildHonorariosReportPayload(cState) {
  const amount = sanitizePositiveInt(cState.feeAmount, 120000000);
  const matter = cState.feeMatter || "Civil y Comercial";
  const instance = cState.feeInstance || "1ra Instancia (5% a 20%)";
  const res = calculateJudicialFee({ claimAmountGs: amount, matter, instance });
  return {
    title: "Informe de Regulación de Honorarios Profesionales",
    subtitle: `${res.legalArticle} · República del Paraguay`,
    metadata: [
      { label: "Materia / Fuero", value: matter },
      { label: "Cuantía Base", value: formatGuaranies(amount) },
      { label: "Instancia", value: instance },
      { label: "Jornal Vigente MTESS", value: formatGuaranies(CURRENT_JORNAL_MINIMO) }
    ],
    sections: [
      {
        heading: "Desglose Arancelario (Ley N° 1376/88)",
        rows: [
          { label: "Honorario Calculado Sugerido", value: formatGuaranies(res.amountGuaranies) },
          { label: "Piso Mínimo Legal", value: formatGuaranies(res.rangeMinGs) },
          { label: "Tope Máximo Legal", value: formatGuaranies(res.rangeMaxGs) },
          { label: "Modalidad", value: res.modality }
        ],
        text: res.detailNotes
      }
    ],
    preferences: appState.preferences
  };
}

function buildLaboralReportPayload(cState) {
  const res = calculateLaborSettlement({
    monthlySalaryGs: sanitizePositiveInt(cState.laborSalary, SALARIO_MINIMO_LEGAL),
    seniorityYears: sanitizePositiveInt(cState.laborYears, 3),
    seniorityDaysFraction: sanitizePositiveInt(cState.laborFraction, 0),
    departureReason: cState.laborReason || "Despido Injustificado",
    unpaidMonthsCurrentYear: sanitizePositiveInt(cState.laborMonths, 10),
    extraHoursDaytime: sanitizePositiveInt(cState.laborDayHours, 0),
    extraHoursNighttime: sanitizePositiveInt(cState.laborNightHours, 0)
  });
  return {
    title: "Informe de Liquidación Laboral",
    subtitle: "Código del Trabajo de la República del Paraguay (Ley N° 213/93)",
    metadata: [
      { label: "Salario Mensual Bruto", value: formatGuaranies(res.grossSalary) },
      { label: "Salario Diario Base", value: formatGuaranies(res.dailySalary) },
      { label: "Antigüedad", value: `${res.seniorityYears} años y ${res.seniorityDaysFraction} días` },
      { label: "Causal de Egreso", value: res.reason }
    ],
    sections: [
      {
        heading: "Detalle de Rubros Liquidados",
        rows: [
          { label: `Preaviso (${res.preavisoDays} días · Art. 87)`, value: formatGuaranies(res.preavisoGs) },
          { label: `Indemnización (${res.indemnizacionDays} días · Art. 91)`, value: formatGuaranies(res.indemnizacionGs) },
          { label: `Aguinaldo Proporcional (${res.unpaidMonthsCurrentYear}/12 · Art. 243)`, value: formatGuaranies(res.aguinaldoProporcionalGs) },
          { label: `Vacaciones Proporcionales (${res.vacacionesDays} d. base · Art. 218)`, value: formatGuaranies(res.vacacionesProporcionalesGs) },
          { label: "Horas Extraordinarias (Arts. 234-235)", value: formatGuaranies(res.horasExtrasGs) },
          { label: "TOTAL LIQUIDACIÓN ESTIMADA", value: formatGuaranies(res.totalSettlementGs) }
        ]
      }
    ],
    preferences: appState.preferences
  };
}

// ======================= EVENT DELEGATION =======================

document.addEventListener("click", async (e) => {
  const target = e.target;
  const actionBtn = target.closest("button");
  const actionId = actionBtn?.id || target.id;

  // Backdrop click-to-close on LexiaPrompt modals
  if (target.id === "lp-preview-modal") {
    runtime.lexiaPrompt.previewTemplateId = null;
    renderActiveView();
    return;
  }
  if (target.id === "lp-view-saved-modal") {
    runtime.lexiaPrompt.viewingPromptId = null;
    renderActiveView();
    return;
  }
  if (target.id === "lp-edit-saved-modal") {
    runtime.lexiaPrompt.editingPromptId = null;
    renderActiveView();
    return;
  }

  // Navigation triggers
  const goEl = target.closest("[data-go]");
  if (goEl) {
    if (goEl.tagName === "A") e.preventDefault();
    navigateTo(goEl.dataset.go);
    return;
  }

  // Copy helper
  const copyTextEl = target.closest("[data-copy-text]");
  if (copyTextEl) {
    copyToClipboard(copyTextEl.dataset.copyText, "Respuesta copiada al portapapeles");
    return;
  }

  const copyPromptEl = target.closest("[data-copy-prompt]");
  if (copyPromptEl) {
    copyToClipboard(copyPromptEl.dataset.copyPrompt, "Prompt copiado");
    return;
  }

  // Quick Ask Lexia button
  const askEl = target.closest("[data-ask-lexia]");
  if (askEl) {
    await submitChatPrompt(askEl.dataset.askLexia);
    return;
  }

  // Home live calculator tab toggle
  const homeCalcTab = target.closest("[data-home-calc-tab]");
  if (homeCalcTab) {
    runtime.homeCalc.tab = homeCalcTab.dataset.homeCalcTab;
    renderActiveView();
    return;
  }

  if (actionId === "home-save-calc") {
    if (runtime.homeCalc.tab === "honorarios") {
      const amount = sanitizePositiveInt(runtime.homeCalc.feeAmount, 120000000);
      const res = calculateJudicialFee({
        claimAmountGs: amount,
        matter: runtime.homeCalc.feeMatter,
        instance: runtime.homeCalc.feeInstance
      });
      saveCalculationEntry({
        type: "Honorarios Ley 1376/88",
        title: res.title,
        totalGs: res.amountGuaranies,
        summary: res.legalArticle,
        reportPayload: buildHonorariosReportPayload(runtime.homeCalc)
      });
    } else {
      const res = calculateLaborSettlement({
        monthlySalaryGs: sanitizePositiveInt(runtime.homeCalc.laborSalary, SALARIO_MINIMO_LEGAL),
        seniorityYears: sanitizePositiveInt(runtime.homeCalc.laborYears, 3),
        departureReason: runtime.homeCalc.laborReason,
        unpaidMonthsCurrentYear: 10
      });
      saveCalculationEntry({
        type: "Liquidación Ley 213/93",
        title: `Liquidación (${res.reason})`,
        totalGs: res.totalSettlementGs,
        summary: `Preaviso + Indemnización + Aguinaldo/Vac. (${res.seniorityYears} años)`,
        reportPayload: buildLaboralReportPayload(runtime.homeCalc)
      });
    }
    return;
  }

  if (actionId === "home-pdf-calc") {
    const payload =
      runtime.homeCalc.tab === "honorarios"
        ? buildHonorariosReportPayload(runtime.homeCalc)
        : buildLaboralReportPayload(runtime.homeCalc);
    printFormalReport(payload);
    return;
  }

  if (actionId === "home-chat-clear" || actionId === "full-chat-clear") {
    appState.chatMessages = [
      {
        id: `welcome-${Date.now()}`,
        sender: "assistant",
        text: "Nueva consulta iniciada. Indicame los hechos, fechas y normas que deseás consultar bajo la legislación paraguaya.",
        citation: "LEX IA Paraguay · www.lexiapy.com",
        verificationLinks: OFFICIAL_PORTAL_SOURCES.slice(0, 4).map((s) => ({ title: s.shortName, url: s.url }))
      }
    ];
    saveAppState(appState);
    renderActiveView();
    return;
  }

  if (actionId === "full-chat-export") {
    const transcript = appState.chatMessages
      .map((m) => `[${m.sender === "user" ? "CONSULTA" : "LEXIA IA"}]\n${m.text}`)
      .join("\n\n---\n\n");
    printFormalReport({
      title: "Registro de Consulta Jurídica Lexia IA",
      subtitle: "Orientación Normativa Paraguay · www.lexiapy.com",
      sections: [{ heading: "Historial de Conversación", text: transcript }],
      preferences: appState.preferences
    });
    return;
  }

  // ======================= LEXIAPROMPT ACTIONS =======================
  if (actionId === "lp-cta-create") {
    runtime.lexiaPrompt.tab = "generator";
    runtime.lexiaPrompt.step = 1;
    renderActiveView();
    return;
  }
  if (actionId === "lp-cta-library") {
    runtime.lexiaPrompt.tab = "library";
    renderActiveView();
    return;
  }
  if (actionId === "lp-next-tip") {
    runtime.lexiaPrompt.tipIndex = (runtime.lexiaPrompt.tipIndex + 1) % DAILY_TIPS.length;
    renderActiveView();
    return;
  }

  const lpTabBtn = target.closest("[data-lp-tab]");
  if (lpTabBtn) {
    runtime.lexiaPrompt.tab = lpTabBtn.dataset.lpTab;
    renderActiveView();
    return;
  }

  const lpStepBtn = target.closest("[data-lp-step]");
  if (lpStepBtn) {
    const nextStep = Number(lpStepBtn.dataset.lpStep);
    if (nextStep === 4) {
      const tpl = getTemplateById(runtime.lexiaPrompt.templateId);
      const check = validateTemplateFields(tpl, runtime.lexiaPrompt.fieldValues);
      if (!check.valid) {
        runtime.lexiaPrompt.step = 3;
        runtime.lexiaPrompt.validationError = `Completá los campos obligatorios: ${check.missing.map((m) => m.label).join(", ")}`;
        renderActiveView();
        return;
      }
      runtime.lexiaPrompt.generatedPrompt = buildLexiaPrompt({
        template: tpl,
        fieldValues: runtime.lexiaPrompt.fieldValues,
        selectedRole: runtime.lexiaPrompt.selectedRole,
        customNormReference: runtime.lexiaPrompt.customNormReference
      });
    }
    runtime.lexiaPrompt.validationError = "";
    runtime.lexiaPrompt.step = nextStep;
    renderActiveView();
    return;
  }

  const lpAreaBtn = target.closest("[data-lp-area]");
  if (lpAreaBtn) {
    const newAreaId = lpAreaBtn.dataset.lpArea;
    runtime.lexiaPrompt.areaId = newAreaId;
    runtime.lexiaPrompt.templateId = getTemplatesByArea(newAreaId)[0].id;
    runtime.lexiaPrompt.fieldValues = {};
    runtime.lexiaPrompt.validationError = "";
    renderActiveView();
    return;
  }

  if (actionId === "lp-step1-next") {
    runtime.lexiaPrompt.step = 2;
    renderActiveView();
    return;
  }

  const lpTplCard = target.closest("[data-lp-template]");
  if (lpTplCard) {
    runtime.lexiaPrompt.templateId = lpTplCard.dataset.lpTemplate;
    runtime.lexiaPrompt.fieldValues = {};
    runtime.lexiaPrompt.validationError = "";
    renderActiveView();
    return;
  }

  if (actionId === "lp-step2-next") {
    runtime.lexiaPrompt.step = 3;
    renderActiveView();
    return;
  }

  if (actionId === "lp-fill-example") {
    const tpl = getTemplateById(runtime.lexiaPrompt.templateId);
    const filled = {};
    tpl.fields.forEach((f) => {
      filled[f.key] = f.placeholder.replace(/^Ej\.\s*/i, "").trim();
    });
    runtime.lexiaPrompt.fieldValues = filled;
    runtime.lexiaPrompt.validationError = "";
    renderActiveView();
    return;
  }

  if (actionId === "lp-save-generated") {
    const tpl = getTemplateById(runtime.lexiaPrompt.templateId);
    const area = getAreaById(tpl.areaId);
    const text =
      runtime.lexiaPrompt.generatedPrompt ||
      buildLexiaPrompt({
        template: tpl,
        fieldValues: runtime.lexiaPrompt.fieldValues,
        selectedRole: runtime.lexiaPrompt.selectedRole,
        customNormReference: runtime.lexiaPrompt.customNormReference
      });
    appState.savedPrompts.unshift({
      id: `sp-${Date.now()}`,
      ownerId: getActiveUserOwnerId(appState),
      title: `${tpl.title} — ${area.displayName}`,
      areaId: area.id,
      areaName: area.displayName,
      templateId: tpl.id,
      templateTitle: tpl.title,
      role: runtime.lexiaPrompt.selectedRole,
      promptText: text,
      updatedAt: new Date().toLocaleDateString("es-PY")
    });
    saveAppState(appState);
    notify("Prompt guardado en Mis Prompts.");
    renderActiveView();
    return;
  }

  if (actionId === "lp-reset-wizard") {
    runtime.lexiaPrompt.step = 1;
    runtime.lexiaPrompt.fieldValues = {};
    runtime.lexiaPrompt.generatedPrompt = "";
    runtime.lexiaPrompt.customNormReference = "";
    renderActiveView();
    return;
  }

  const lpLibFilter = target.closest("[data-lp-lib-area]");
  if (lpLibFilter) {
    runtime.lexiaPrompt.libraryAreaFilter = lpLibFilter.dataset.lpLibArea;
    renderActiveView();
    return;
  }

  const lpPreviewBtn = target.closest("[data-lp-preview]");
  if (lpPreviewBtn) {
    runtime.lexiaPrompt.previewTemplateId = lpPreviewBtn.dataset.lpPreview;
    renderActiveView();
    return;
  }

  if (actionId === "lp-close-preview") {
    runtime.lexiaPrompt.previewTemplateId = null;
    renderActiveView();
    return;
  }

  const lpUseTplBtn = target.closest("[data-lp-use-template]");
  if (lpUseTplBtn) {
    const tpl = getTemplateById(lpUseTplBtn.dataset.lpUseTemplate);
    runtime.lexiaPrompt.previewTemplateId = null;
    runtime.lexiaPrompt.tab = "generator";
    runtime.lexiaPrompt.areaId = tpl.areaId;
    runtime.lexiaPrompt.templateId = tpl.id;
    runtime.lexiaPrompt.fieldValues = {};
    runtime.lexiaPrompt.step = 3;
    runtime.lexiaPrompt.validationError = "";
    renderActiveView();
    return;
  }

  const lpViewSaved = target.closest("[data-lp-view-saved]");
  if (lpViewSaved) {
    runtime.lexiaPrompt.viewingPromptId = lpViewSaved.dataset.lpViewSaved;
    renderActiveView();
    return;
  }
  if (actionId === "lp-close-saved-modal") {
    runtime.lexiaPrompt.viewingPromptId = null;
    renderActiveView();
    return;
  }

  const lpEditSaved = target.closest("[data-lp-edit-saved]");
  if (lpEditSaved) {
    runtime.lexiaPrompt.viewingPromptId = null;
    runtime.lexiaPrompt.editingPromptId = lpEditSaved.dataset.lpEditSaved;
    renderActiveView();
    return;
  }
  if (actionId === "lp-close-edit-modal" || actionId === "lp-cancel-edit-modal") {
    runtime.lexiaPrompt.editingPromptId = null;
    renderActiveView();
    return;
  }

  const lpDelSaved = target.closest("[data-lp-delete-saved]");
  if (lpDelSaved) {
    const id = lpDelSaved.dataset.lpDeleteSaved;
    appState.savedPrompts = appState.savedPrompts.filter((p) => p.id !== id);
    saveAppState(appState);
    notify("Prompt eliminado.");
    renderActiveView();
    return;
  }

  const lpSendChat = target.closest("[data-lp-send-to-chat]");
  if (lpSendChat) {
    runtime.lexiaPrompt.viewingPromptId = null;
    await submitChatPrompt(lpSendChat.dataset.lpSendToChat);
    return;
  }

  // ======================= CALCULATORS =======================
  const calcTabBtn = target.closest("[data-calc-tab]");
  if (calcTabBtn) {
    runtime.calculators.tab = calcTabBtn.dataset.calcTab;
    renderActiveView();
    return;
  }

  if (actionId === "calc-save-honorarios") {
    const res = calculateJudicialFee({
      claimAmountGs: sanitizePositiveInt(runtime.calculators.feeAmount, 150000000),
      matter: runtime.calculators.feeMatter,
      instance: runtime.calculators.feeInstance
    });
    saveCalculationEntry({
      type: "Honorarios Ley 1376/88",
      title: res.title,
      totalGs: res.amountGuaranies,
      summary: res.legalArticle,
      reportPayload: buildHonorariosReportPayload(runtime.calculators)
    });
    return;
  }

  if (actionId === "calc-pdf-honorarios") {
    printFormalReport(buildHonorariosReportPayload(runtime.calculators));
    return;
  }

  if (actionId === "calc-save-laboral") {
    const res = calculateLaborSettlement({
      monthlySalaryGs: sanitizePositiveInt(runtime.calculators.laborSalary, SALARIO_MINIMO_LEGAL),
      seniorityYears: sanitizePositiveInt(runtime.calculators.laborYears, 3),
      seniorityDaysFraction: sanitizePositiveInt(runtime.calculators.laborFraction, 0),
      departureReason: runtime.calculators.laborReason,
      unpaidMonthsCurrentYear: sanitizePositiveInt(runtime.calculators.laborMonths, 10),
      extraHoursDaytime: sanitizePositiveInt(runtime.calculators.laborDayHours, 0),
      extraHoursNighttime: sanitizePositiveInt(runtime.calculators.laborNightHours, 0)
    });
    saveCalculationEntry({
      type: "Liquidación Ley 213/93",
      title: `Liquidación (${res.reason})`,
      totalGs: res.totalSettlementGs,
      summary: `Preaviso + Indemnización + Aguinaldo/Vac. (${res.seniorityYears} años)`,
      reportPayload: buildLaboralReportPayload(runtime.calculators)
    });
    return;
  }

  if (actionId === "calc-pdf-laboral") {
    printFormalReport(buildLaboralReportPayload(runtime.calculators));
    return;
  }

  const calcPdfHist = target.closest("[data-calc-pdf-history]");
  if (calcPdfHist) {
    const entry = appState.calculationHistory.find((h) => h.id === calcPdfHist.dataset.calcPdfHistory);
    if (entry?.reportPayload) {
      printFormalReport(entry.reportPayload);
    }
    return;
  }

  const calcDelHist = target.closest("[data-calc-del-history]");
  if (calcDelHist) {
    appState.calculationHistory = appState.calculationHistory.filter((h) => h.id !== calcDelHist.dataset.calcDelHistory);
    saveAppState(appState);
    notify("Registro eliminado del historial.");
    renderActiveView();
    return;
  }

  if (actionId === "calc-clear-history") {
    appState.calculationHistory = [];
    saveAppState(appState);
    notify("Historial vaciado.");
    renderActiveView();
    return;
  }

  // ======================= JURISPRUDENCIA & LAWS =======================
  const lawCatBtn = target.closest("[data-law-cat]");
  if (lawCatBtn) {
    runtime.jurisprudencia.category = lawCatBtn.dataset.lawCat;
    renderActiveView();
    return;
  }

  const explainLawBtn = target.closest("[data-explain-law]");
  if (explainLawBtn) {
    const law = PARAGUAYAN_LAWS.find((l) => l.id === explainLawBtn.dataset.explainLaw);
    if (law) {
      await submitChatPrompt(
        `Explica de forma práctica para la República del Paraguay la ${law.codeNumber} (${law.title}), destacando sus artículos clave (${law.keyArticles.join(", ")}) y su aplicación judicial.`
      );
    }
    return;
  }

  // ======================= CRM / CASES =======================
  const openCaseBtn = target.closest("[data-open-case]");
  if (openCaseBtn) {
    appState.selectedCaseId = openCaseBtn.dataset.openCase;
    runtime.caseAiAnalysis = "";
    saveAppState(appState);
    navigateTo("detalle-caso");
    return;
  }

  if (actionId === "case-ai-analyze") {
    const exp = appState.expedientes.find((e) => e.id === appState.selectedCaseId);
    if (!exp || runtime.caseAiLoading) return;
    runtime.caseAiLoading = true;
    renderActiveView();
    const res = await queryLexiaAi({
      contextType: "vigilancia",
      prompt: `Analiza procesalmente el expediente ${exp.numeroExpediente} (${exp.caratula}), Fuero: ${exp.fuero}, Estado: ${exp.estadoProcesal}, Última resolución: ${exp.ultimaResolucion}. Alerta: ${exp.alertaPlazo || "Ninguna"}.`
    });
    runtime.caseAiLoading = false;
    runtime.caseAiAnalysis = res.text;
    if (res.mode) {
      runtime.aiMode = res.mode;
      updateAiStatusBadge();
    }
    renderActiveView();
    return;
  }

  const delCaseDoc = target.closest("[data-del-case-doc]");
  if (delCaseDoc) {
    const exp = appState.expedientes.find((e) => e.id === appState.selectedCaseId);
    if (exp) {
      exp.documentos.splice(Number(delCaseDoc.dataset.delCaseDoc), 1);
      saveAppState(appState);
      renderActiveView();
    }
    return;
  }

  const delCaseTask = target.closest("[data-del-case-task]");
  if (delCaseTask) {
    const exp = appState.expedientes.find((e) => e.id === appState.selectedCaseId);
    if (exp) {
      exp.tareas = exp.tareas.filter((t) => t.id !== delCaseTask.dataset.delCaseTask);
      saveAppState(appState);
      renderActiveView();
    }
    return;
  }

  // Calendar filters & delete
  const calFilterBtn = target.closest("[data-cal-filter]");
  if (calFilterBtn) {
    runtime.calendarFilter = calFilterBtn.dataset.calFilter;
    renderActiveView();
    return;
  }
  const delCalBtn = target.closest("[data-del-cal]");
  if (delCalBtn) {
    appState.calendario = appState.calendario.filter((ev) => ev.id !== delCalBtn.dataset.delCal);
    saveAppState(appState);
    notify("Evento eliminado de la agenda.");
    renderActiveView();
    return;
  }

  // Contacts filter & delete
  const cntRoleBtn = target.closest("[data-cnt-role]");
  if (cntRoleBtn) {
    runtime.contactsFilter.role = cntRoleBtn.dataset.cntRole;
    renderActiveView();
    return;
  }
  const delCntBtn = target.closest("[data-del-contact]");
  if (delCntBtn) {
    appState.contactos = appState.contactos.filter((c) => c.id !== delCntBtn.dataset.delContact);
    saveAppState(appState);
    notify("Contacto eliminado.");
    renderActiveView();
    return;
  }

  // Reports PDF
  if (actionId === "rep-export-pdf") {
    const rows = appState.expedientes.map((ex) => ({
      label: `${ex.numeroExpediente} · ${ex.fuero} (${ex.riesgo})`,
      value: ex.estadoProcesal
    }));
    printFormalReport({
      title: "Reporte Gerencial de Cartera Judicial",
      subtitle: `${appState.expedientes.length} expedientes monitoreados en tiempo real`,
      sections: [{ heading: "Estado Procesal de Expedientes", rows }],
      preferences: appState.preferences
    });
    return;
  }

  // ======================= DOCUMENTOS & CONTRATOS =======================
  const docSelBtn = target.closest("[data-doc-select]");
  if (docSelBtn) {
    runtime.documentos.selectedTemplateId = docSelBtn.dataset.docSelect;
    renderActiveView();
    return;
  }

  if (actionId === "doc-send-lexia") {
    const tpl = GUIDED_DOCUMENT_TEMPLATES.find((t) => t.id === runtime.documentos.selectedTemplateId);
    if (tpl) {
      await submitChatPrompt(`Redacta un borrador estructurado para Paraguay de: ${tpl.title} (${tpl.norm}). Incluye las cláusulas obligatorias y puntos a revisar por el abogado.`);
    }
    return;
  }

  if (actionId === "doc-print-tpl") {
    const tpl = GUIDED_DOCUMENT_TEMPLATES.find((t) => t.id === runtime.documentos.selectedTemplateId);
    if (tpl) {
      printFormalReport({
        title: tpl.title,
        subtitle: tpl.norm,
        sections: [{ heading: "Borrador Estructural Base", text: tpl.draftSkeleton }],
        preferences: appState.preferences
      });
    }
    return;
  }

  if (actionId === "doc-build-contract") {
    const picked = CONTRACT_CLAUSES.filter((cl) => runtime.documentos.selectedClauses.includes(cl.id));
    const lines = picked
      .map((cl, i) => `CLÁUSULA ${i + 1} (${cl.title.toUpperCase()} — ${cl.category}):\n${cl.summary}\n`)
      .join("\n");
    const partyA = (runtime.documentos.partyA || "").trim() || "Parte Empleadora / Contratante";
    const partyB = (runtime.documentos.partyB || "").trim() || "Parte Trabajadora / Contratada";
    runtime.documentos.builtContract =
      `INSTRUMENTO CONTRACTUAL (${PLATFORM_DOMAIN})\n` +
      `Entre ${partyA} y ${partyB}, en la República del Paraguay:\n\n` +
      `${lines}\n` +
      "En prueba de conformidad, previa lectura y revisión profesional de abogado matriculado.";
    notify("Contrato ensamblado con las cláusulas seleccionadas.");
    renderActiveView();
    return;
  }

  if (actionId === "doc-pdf-contract" && runtime.documentos.builtContract) {
    printFormalReport({
      title: "Proyecto de Contrato Jurídico Paraguay",
      subtitle: `${runtime.documentos.partyA} / ${runtime.documentos.partyB}`,
      sections: [{ heading: "Cláusulas Ensambladas", text: runtime.documentos.builtContract }],
      preferences: appState.preferences
    });
    return;
  }

  // ======================= GESTION TIMER =======================
  if (actionId === "crm-toggle-timer") {
    runtime.gestion.running = !runtime.gestion.running;
    if (runtime.gestion.running) {
      clearInterval(crmInterval);
      crmInterval = setInterval(() => {
        runtime.gestion.seconds += 1;
        const clock = document.getElementById("crm-timer-display");
        const acc = document.getElementById("crm-accrued-display");
        if (clock) {
          const s = runtime.gestion.seconds;
          clock.textContent = `${String(Math.floor(s / 3600)).padStart(2, "0")}:${String(Math.floor((s % 3600) / 60)).padStart(2, "0")}:${String(s % 60).padStart(2, "0")}`;
        }
        if (acc) {
          const amount = Math.round((runtime.gestion.seconds / 3600) * (Number(runtime.gestion.hourlyRate) || 350000));
          acc.textContent = formatGuaranies(amount);
        }
      }, 1000);
    } else {
      clearInterval(crmInterval);
    }
    renderActiveView();
    return;
  }

  if (actionId === "crm-reset-timer") {
    clearInterval(crmInterval);
    runtime.gestion.running = false;
    runtime.gestion.seconds = 0;
    renderActiveView();
    return;
  }

  if (actionId === "crm-save-log") {
    const secs = Math.max(1, runtime.gestion.seconds);
    const rate = Number(runtime.gestion.hourlyRate) || 350000;
    const amount = Math.round((secs / 3600) * rate);
    appState.timeLogs.unshift({
      id: `tl-${Date.now()}`,
      client: runtime.gestion.client || "Cliente General",
      seconds: secs,
      hourlyRateGs: rate,
      amountGs: amount,
      createdAt: new Date().toLocaleString("es-PY")
    });
    clearInterval(crmInterval);
    runtime.gestion.running = false;
    runtime.gestion.seconds = 0;
    saveAppState(appState);
    notify("Sesión facturable registrada.");
    renderActiveView();
    return;
  }

  // ======================= LEXIA LIVE =======================
  if (actionId === "live-toggle-btn") {
    runtime.lexiaLive.running = !runtime.lexiaLive.running;
    if (runtime.lexiaLive.running) {
      clearInterval(liveInterval);
      liveInterval = setInterval(() => {
        runtime.lexiaLive.seconds += 1;
        const el = document.getElementById("live-clock-display");
        if (el) {
          const s = runtime.lexiaLive.seconds;
          el.textContent = `${String(Math.floor(s / 3600)).padStart(2, "0")}:${String(Math.floor((s % 3600) / 60)).padStart(2, "0")}:${String(s % 60).padStart(2, "0")}`;
        }
      }, 1000);
    } else {
      clearInterval(liveInterval);
    }
    renderActiveView();
    return;
  }

  if (actionId === "live-reset-btn") {
    clearInterval(liveInterval);
    runtime.lexiaLive.running = false;
    runtime.lexiaLive.seconds = 0;
    renderActiveView();
    return;
  }

  if (actionId === "live-dictate-btn") {
    const SpeechRec = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SpeechRec) {
      notify("Dictado por voz no disponible en este navegador; podés tipear la minuta directamente.");
      return;
    }
    if (runtime.lexiaLive.dictating && recognitionInstance) {
      recognitionInstance.stop();
      runtime.lexiaLive.dictating = false;
      renderActiveView();
      return;
    }
    recognitionInstance = new SpeechRec();
    recognitionInstance.lang = "es-PY";
    recognitionInstance.continuous = true;
    recognitionInstance.interimResults = false;
    recognitionInstance.onresult = (evt) => {
      for (let i = evt.resultIndex; i < evt.results.length; i += 1) {
        if (evt.results[i].isFinal) {
          runtime.lexiaLive.notes = `${runtime.lexiaLive.notes} ${evt.results[i][0].transcript}`.trim();
        }
      }
      renderActiveView();
    };
    recognitionInstance.onerror = () => {
      runtime.lexiaLive.dictating = false;
      notify("No se pudo iniciar el micrófono.");
      renderActiveView();
    };
    recognitionInstance.onend = () => {
      runtime.lexiaLive.dictating = false;
      if (runtime.activeView === "lexia-live") renderActiveView();
    };
    recognitionInstance.start();
    runtime.lexiaLive.dictating = true;
    renderActiveView();
    return;
  }

  if (actionId === "live-analyze-btn") {
    await submitChatPrompt(
      `Analiza estratégicamente estas notas de audiencia en Paraguay y sugiere objeciones procesales o puntos de defensa según C.P.C. / C.P.T.: ${runtime.lexiaLive.notes}`
    );
    return;
  }

  // ======================= HERRAMIENTAS AVANZADAS =======================
  const advTab = target.closest("[data-adv-tab]");
  if (advTab) {
    runtime.avanzadas.tab = advTab.dataset.advTab;
    renderActiveView();
    return;
  }

  if (actionId === "priv-anonymize-btn") {
    const res = anonymizeLegalText(runtime.avanzadas.rawText);
    runtime.avanzadas.anonymizedText = res.anonymized;
    runtime.avanzadas.tokenMap = res.map;
    runtime.avanzadas.tokenCount = res.count;
    notify(`Anonimizados ${res.count} datos sensibles según Ley 7593/25.`);
    renderActiveView();
    return;
  }

  if (actionId === "priv-reidentify-btn") {
    const source = runtime.avanzadas.anonymizedText || runtime.avanzadas.rawText;
    const restored = reidentifyLegalText(source, runtime.avanzadas.tokenMap);
    runtime.avanzadas.anonymizedText = restored;
    notify("Datos re-identificados localmente en memoria.");
    renderActiveView();
    return;
  }

  // ======================= ACADEMIA QUIZ =======================
  const quizOpt = target.closest("[data-quiz-id]");
  if (quizOpt) {
    runtime.academyAnswers[quizOpt.dataset.quizId] = Number(quizOpt.dataset.quizOpt);
    renderActiveView();
    return;
  }

  // ======================= MANUAL =======================
  const manualCat = target.closest("[data-manual-cat]");
  if (manualCat) {
    runtime.manual.category = manualCat.dataset.manualCat;
    renderActiveView();
    return;
  }

  if (actionId === "manual-export-pdf") {
    printFormalReport({
      title: "Manual Completo de Instrucciones y Funciones",
      subtitle: "Enciclopedia del Ecosistema LEX IA Paraguay (www.lexiapy.com)",
      sections: MANUAL_CHAPTERS.map((ch) => ({
        heading: `Capítulo ${ch.number} — ${ch.title} (${ch.category})`,
        text:
          `Significado: ${ch.meaning}\n\n` +
          `Contenido:\n${ch.containsList.map((x) => `• ${x}`).join("\n")}\n\n` +
          `Uso paso a paso:\n${ch.howToUseSteps.map((s, i) => `${i + 1}. ${s}`).join("\n")}\n\n` +
          `Base normativa: ${ch.legalBasis}`
      })),
      preferences: appState.preferences
    });
    return;
  }

  // ======================= BACKUP JSON & RESET =======================
  if (actionId === "cfg-export-json") {
    const blob = new Blob([exportStateBackupJson(appState)], { type: "application/json" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `lexiapy-respaldo-${new Date().toISOString().slice(0, 10)}.json`;
    a.click();
    URL.revokeObjectURL(url);
    notify("Respaldo JSON descargado.");
    return;
  }

  if (actionId === "cfg-reset-all") {
    appState = resetAppState();
    applyThemeAndProfile();
    notify("Datos restablecidos a los valores iniciales.");
    renderActiveView();
  }
});

// ======================= LIVE INPUT & CHANGE HANDLERS =======================

function handleLiveFieldUpdate(t) {
  // Home live calculator
  if (t.id === "home-fee-amount" || t.id === "home-fee-instance" || t.id === "home-fee-matter" ||
      t.id === "home-labor-salary" || t.id === "home-labor-years" || t.id === "home-labor-reason") {
    if (t.id === "home-fee-amount") runtime.homeCalc.feeAmount = sanitizePositiveInt(t.value, 0);
    if (t.id === "home-fee-instance") runtime.homeCalc.feeInstance = t.value;
    if (t.id === "home-fee-matter") runtime.homeCalc.feeMatter = t.value;
    if (t.id === "home-labor-salary") runtime.homeCalc.laborSalary = sanitizePositiveInt(t.value, 0);
    if (t.id === "home-labor-years") runtime.homeCalc.laborYears = sanitizePositiveInt(t.value, 0);
    if (t.id === "home-labor-reason") runtime.homeCalc.laborReason = t.value;
    const box = document.getElementById("home-live-calc-body");
    if (box) {
      if (t.tagName === "INPUT") {
        const resBox = box.querySelector(".calc-result-box");
        if (resBox) {
          const tempDiv = document.createElement("div");
          tempDiv.innerHTML = renderLiveCalculatorHtml(runtime.homeCalc);
          const freshBox = tempDiv.querySelector(".calc-result-box");
          if (freshBox) resBox.replaceWith(freshBox);
        }
      } else {
        box.innerHTML = renderLiveCalculatorHtml(runtime.homeCalc);
      }
    }
    return true;
  }

  // Full calculators
  if (t.id === "calc-fee-amount" || t.id === "calc-fee-matter" || t.id === "calc-fee-instance") {
    if (t.id === "calc-fee-amount") runtime.calculators.feeAmount = sanitizePositiveInt(t.value, 0);
    if (t.id === "calc-fee-matter") runtime.calculators.feeMatter = t.value;
    if (t.id === "calc-fee-instance") runtime.calculators.feeInstance = t.value;
    const resPanel = document.getElementById("calc-honorarios-result");
    if (resPanel) resPanel.innerHTML = renderHonorariosResultInner(runtime.calculators);
    return true;
  }

  if (
    t.id === "calc-labor-salary" || t.id === "calc-labor-years" || t.id === "calc-labor-fraction" ||
    t.id === "calc-labor-reason" || t.id === "calc-labor-months" || t.id === "calc-labor-dayhrs" || t.id === "calc-labor-nighthrs"
  ) {
    if (t.id === "calc-labor-salary") runtime.calculators.laborSalary = sanitizePositiveInt(t.value, 0);
    if (t.id === "calc-labor-years") runtime.calculators.laborYears = sanitizePositiveInt(t.value, 0);
    if (t.id === "calc-labor-fraction") runtime.calculators.laborFraction = sanitizePositiveInt(t.value, 0);
    if (t.id === "calc-labor-reason") runtime.calculators.laborReason = t.value;
    if (t.id === "calc-labor-months") runtime.calculators.laborMonths = sanitizePositiveInt(t.value, 1);
    if (t.id === "calc-labor-dayhrs") runtime.calculators.laborDayHours = sanitizePositiveInt(t.value, 0);
    if (t.id === "calc-labor-nighthrs") runtime.calculators.laborNightHours = sanitizePositiveInt(t.value, 0);
    const resPanel = document.getElementById("calc-laboral-result");
    if (resPanel) resPanel.innerHTML = renderLaboralResultInner(runtime.calculators);
    return true;
  }

  if (t.id === "calc-exec-principal" || t.id === "calc-exec-rate" || t.id === "calc-exec-days" ||
      t.id === "calc-fine-degree" || t.id === "calc-fine-workers") {
    if (t.id === "calc-exec-principal") runtime.calculators.execPrincipal = sanitizePositiveInt(t.value, 0);
    if (t.id === "calc-exec-rate") runtime.calculators.execRate = sanitizePositiveFloat(t.value, 0);
    if (t.id === "calc-exec-days") runtime.calculators.execDays = sanitizePositiveInt(t.value, 0);
    if (t.id === "calc-fine-degree") runtime.calculators.fineDegree = t.value;
    if (t.id === "calc-fine-workers") runtime.calculators.fineWorkers = sanitizePositiveInt(t.value, 1);

    const computed = renderEspecialesResultHtml(runtime.calculators);
    const execBox = document.getElementById("calc-exec-box");
    const fineBox = document.getElementById("calc-fine-box");
    if (execBox) {
      execBox.innerHTML = `<span class="calc-result-tag">Interés calculado: ${formatGuaranies(computed.interest)}</span><div class="calc-result-value">${formatGuaranies(computed.totalExec)}</div><div class="calc-result-sub">Total Capital + Intereses acumulados (${sanitizePositiveInt(runtime.calculators.execDays, 0)} días al ${sanitizePositiveFloat(runtime.calculators.execRate, 0)}% anual)</div>`;
    }
    if (fineBox) {
      fineBox.innerHTML = `<span class="calc-result-tag">${computed.fine.totalJornales} Jornales Mínimos (${formatGuaranies(CURRENT_JORNAL_MINIMO)} c/u)</span><div class="calc-result-value">${formatGuaranies(computed.fine.totalGs)}</div><div class="calc-result-sub">Contingencia estimada Dec. 1989/24</div>`;
    }
    return true;
  }

  // LexiaPrompt Step 3 fields
  if (t.dataset.lpField) {
    runtime.lexiaPrompt.fieldValues[t.dataset.lpField] = t.value;
    runtime.lexiaPrompt.validationError = "";
    return true;
  }
  if (t.id === "lp-role-select") {
    runtime.lexiaPrompt.selectedRole = t.value;
    return true;
  }
  if (t.id === "lp-custom-norm") {
    runtime.lexiaPrompt.customNormReference = t.value;
    return true;
  }

  return false;
}

document.addEventListener("input", (e) => {
  const t = e.target;
  if (handleLiveFieldUpdate(t)) return;

  // Live Searches with focus preservation
  if (t.id === "lp-library-search") {
    runtime.lexiaPrompt.libraryQuery = t.value;
    renderActiveView({ preserveFocus: true });
    return;
  }
  if (t.id === "lp-saved-search") {
    runtime.lexiaPrompt.savedQuery = t.value;
    renderActiveView({ preserveFocus: true });
    return;
  }
  if (t.id === "laws-search") {
    runtime.jurisprudencia.query = t.value;
    renderActiveView({ preserveFocus: true });
    return;
  }
  if (t.id === "exp-search-input") {
    runtime.expedientesFilter.query = t.value;
    renderActiveView({ preserveFocus: true });
    return;
  }
  if (t.id === "cnt-search") {
    runtime.contactsFilter.query = t.value;
    renderActiveView({ preserveFocus: true });
    return;
  }
  if (t.id === "manual-search") {
    runtime.manual.query = t.value;
    renderActiveView({ preserveFocus: true });
    return;
  }

  // Other live bindings
  if (t.id === "doc-employer") runtime.documentos.partyA = t.value;
  if (t.id === "doc-employee") runtime.documentos.partyB = t.value;
  if (t.id === "crm-client") runtime.gestion.client = t.value;
  if (t.id === "crm-rate") runtime.gestion.hourlyRate = sanitizePositiveInt(t.value, 350000);
  if (t.id === "live-notes-area") runtime.lexiaLive.notes = t.value;
  if (t.id === "priv-raw-input") runtime.avanzadas.rawText = t.value;
  if (t.id === "edisc-input") {
    runtime.avanzadas.ediscoveryInput = t.value;
    renderActiveView({ preserveFocus: true });
  }
  if (t.id === "cmp-workers-input") {
    appState.complianceWorkers = Math.max(1, sanitizePositiveInt(t.value, 1));
    saveAppState(appState);
    renderActiveView({ preserveFocus: true });
  }
});

// ======================= CHANGE HANDLERS =======================

document.addEventListener("change", (e) => {
  const t = e.target;
  if (handleLiveFieldUpdate(t)) return;

  if (t.id === "exp-fuero-select") {
    runtime.expedientesFilter.fuero = t.value;
    renderActiveView();
    return;
  }
  if (t.id === "exp-risk-select") {
    runtime.expedientesFilter.riesgo = t.value;
    renderActiveView();
    return;
  }

  if (t.id === "case-status-select") {
    const exp = appState.expedientes.find((ex) => ex.id === t.dataset.caseId);
    if (exp) {
      exp.estadoProcesal = t.value;
      saveAppState(appState);
      notify("Estado procesal actualizado.");
    }
    return;
  }
  if (t.id === "case-risk-select") {
    const exp = appState.expedientes.find((ex) => ex.id === t.dataset.caseId);
    if (exp) {
      exp.riesgo = t.value;
      saveAppState(appState);
      notify("Nivel de riesgo actualizado.");
    }
    return;
  }

  if (t.dataset.toggleCaseTask) {
    const exp = appState.expedientes.find((ex) => ex.id === appState.selectedCaseId);
    const task = exp?.tareas.find((tk) => tk.id === t.dataset.toggleCaseTask);
    if (task) {
      task.done = t.checked;
      saveAppState(appState);
      renderActiveView();
    }
    return;
  }

  if (t.dataset.toggleCal) {
    const ev = appState.calendario.find((item) => item.id === t.dataset.toggleCal);
    if (ev) {
      ev.completed = t.checked;
      saveAppState(appState);
      renderActiveView();
    }
    return;
  }

  if (t.dataset.toggleClause) {
    const cid = t.dataset.toggleClause;
    if (t.checked) {
      if (!runtime.documentos.selectedClauses.includes(cid)) runtime.documentos.selectedClauses.push(cid);
    } else {
      runtime.documentos.selectedClauses = runtime.documentos.selectedClauses.filter((id) => id !== cid);
    }
    return;
  }

  if (t.dataset.toggleCmp) {
    const item = appState.complianceChecks.find((c) => c.id === t.dataset.toggleCmp);
    if (item) {
      item.isCompliant = t.checked;
      saveAppState(appState);
      renderActiveView();
    }
    return;
  }

  if (t.id === "cfg-import-json") {
    const file = t.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      try {
        appState = parseAndValidateBackupJson(reader.result);
        saveAppState(appState);
        applyThemeAndProfile();
        notify("Respaldo JSON importado correctamente.");
        renderActiveView();
      } catch (err) {
        notify(err.message || "Error al importar el archivo JSON.");
      }
      t.value = "";
    };
    reader.readAsText(file);
  }
});

// ======================= SUBMIT HANDLERS =======================

document.addEventListener("submit", async (e) => {
  const form = e.target;
  e.preventDefault();

  if (form.id === "home-chat-form") {
    const input = document.getElementById("home-chat-input");
    const val = input?.value || "";
    if (input) input.value = "";
    await submitChatPrompt(val);
    return;
  }

  if (form.id === "full-chat-form") {
    const input = document.getElementById("full-chat-input");
    const val = input?.value || "";
    if (input) input.value = "";
    await submitChatPrompt(val);
    return;
  }

  if (form.id === "lp-fields-form") {
    const tpl = getTemplateById(runtime.lexiaPrompt.templateId);
    const check = validateTemplateFields(tpl, runtime.lexiaPrompt.fieldValues);
    if (!check.valid) {
      runtime.lexiaPrompt.validationError = `Completá todos los campos obligatorios: ${check.missing.map((m) => m.label).join(", ")}`;
      renderActiveView();
      return;
    }
    runtime.lexiaPrompt.validationError = "";
    runtime.lexiaPrompt.generatedPrompt = buildLexiaPrompt({
      template: tpl,
      fieldValues: runtime.lexiaPrompt.fieldValues,
      selectedRole: runtime.lexiaPrompt.selectedRole,
      customNormReference: runtime.lexiaPrompt.customNormReference
    });
    runtime.lexiaPrompt.step = 4;
    renderActiveView();
    return;
  }

  if (form.id === "lp-edit-saved-form") {
    const fd = new FormData(form);
    const id = String(fd.get("id") || "");
    const title = String(fd.get("title") || "").trim();
    const promptText = String(fd.get("promptText") || "").trim();
    const saved = appState.savedPrompts.find((p) => p.id === id);
    if (saved && title && promptText) {
      saved.title = title;
      saved.promptText = promptText;
      saved.updatedAt = new Date().toLocaleDateString("es-PY");
      saveAppState(appState);
      runtime.lexiaPrompt.editingPromptId = null;
      notify("Prompt actualizado.");
      renderActiveView();
    }
    return;
  }

  if (form.id === "jurisp-ai-form") {
    const q = document.getElementById("jurisp-ai-input")?.value?.trim() || "";
    if (!q || runtime.jurisprudencia.aiLoading) return;
    runtime.jurisprudencia.aiQuery = q;
    runtime.jurisprudencia.aiLoading = true;
    renderActiveView();
    const res = await queryLexiaAi({
      contextType: "jurisprudencia",
      prompt: `Analiza la doctrina y criterios jurisprudenciales paraguayos vigentes (CSJ) sobre: "${q}". Indica normativa aplicable y remite a https://www.csj.gov.py/jurisprudencia/ y https://www.bacn.gov.py/leyes-paraguayas.`
    });
    runtime.jurisprudencia.aiLoading = false;
    runtime.jurisprudencia.aiResult = res;
    if (res.mode) {
      runtime.aiMode = res.mode;
      updateAiStatusBadge();
    }
    renderActiveView();
    return;
  }

  if (form.id === "case-add-doc-form") {
    const docName = document.getElementById("case-new-doc")?.value?.trim();
    const exp = appState.expedientes.find((ex) => ex.id === appState.selectedCaseId);
    if (exp && docName) {
      exp.documentos.push(docName);
      saveAppState(appState);
      notify("Documento agregado al expediente.");
      renderActiveView();
    }
    return;
  }

  if (form.id === "case-add-task-form") {
    const title = document.getElementById("case-new-task")?.value?.trim();
    const exp = appState.expedientes.find((ex) => ex.id === appState.selectedCaseId);
    if (exp && title) {
      exp.tareas.push({ id: `tk-${Date.now()}`, title, done: false });
      saveAppState(appState);
      notify("Tarea añadida.");
      renderActiveView();
    }
    return;
  }

  if (form.id === "new-case-form") {
    const numero = document.getElementById("nc-numero")?.value?.trim();
    const fuero = document.getElementById("nc-fuero")?.value;
    const caratula = document.getElementById("nc-caratula")?.value?.trim();
    const juzgado = document.getElementById("nc-juzgado")?.value?.trim();
    const secretaria = document.getElementById("nc-secretaria")?.value?.trim() || "Secretaría N° 1";
    const estado = document.getElementById("nc-estado")?.value || "En trámite";
    const riesgo = document.getElementById("nc-riesgo")?.value || "Medio";
    const diasRaw = document.getElementById("nc-dias")?.value?.trim();
    const dias = diasRaw ? sanitizePositiveInt(diasRaw, null) : null;
    const resolucion = document.getElementById("nc-resolucion")?.value?.trim() || "Ingreso inicial de expediente en sistema LEX IA.";
    const doc = document.getElementById("nc-doc")?.value?.trim();

    if (!numero || !caratula || !juzgado) {
      notify("Completá número, carátula y juzgado obligatorios.");
      return;
    }

    const newCase = {
      id: `EXP-${Date.now()}`,
      numeroExpediente: numero,
      caratula,
      juzgado,
      secretaria,
      fuero,
      estadoProcesal: estado,
      riesgo,
      ultimaResolucion: resolucion,
      fechaUltimaActuacion: new Date().toLocaleDateString("es-PY"),
      diasParaVencimientoPlazo: dias,
      alertaPlazo: dias !== null ? `Vencimiento programado en ${dias} días hábiles` : null,
      documentos: doc ? [doc] : ["Carpeta procesal inicial"],
      tareas: [{ id: `tk-${Date.now()}`, title: "Verificar foliación y cédulas iniciales", done: false }]
    };

    appState.expedientes.unshift(newCase);
    appState.selectedCaseId = newCase.id;
    saveAppState(appState);
    notify("Expediente registrado correctamente.");
    navigateTo("detalle-caso");
    return;
  }

  if (form.id === "vig-analyze-form") {
    const expNumber = document.getElementById("vig-num")?.value?.trim();
    const fuero = document.getElementById("vig-fuero")?.value;
    const query = document.getElementById("vig-query")?.value?.trim();
    if (!expNumber || runtime.vigilancia.loading) return;

    runtime.vigilancia.expNumber = expNumber;
    runtime.vigilancia.fuero = fuero;
    runtime.vigilancia.query = query;
    runtime.vigilancia.loading = true;
    renderActiveView();

    const res = await queryLexiaAi({
      contextType: "vigilancia",
      prompt: `Analiza la vigilancia judicial CSJ para el expediente N° ${expNumber} (Fuero: ${fuero}). Consulta: ${query || "Diagnóstico general de plazos procesales y próximos pasos según C.P.C. Paraguay"}.`
    });
    runtime.vigilancia.loading = false;
    runtime.vigilancia.result = res;
    if (res.mode) {
      runtime.aiMode = res.mode;
      updateAiStatusBadge();
    }
    renderActiveView();
    return;
  }

  if (form.id === "cal-add-form") {
    const title = document.getElementById("cal-title")?.value?.trim();
    const date = document.getElementById("cal-date")?.value;
    const time = document.getElementById("cal-time")?.value || "09:00";
    const type = document.getElementById("cal-type")?.value || "Audiencia";
    const expRef = document.getElementById("cal-exp")?.value?.trim() || "";
    if (!title || !date) return;

    appState.calendario.unshift({
      id: `ev-${Date.now()}`,
      title,
      date,
      time,
      type,
      expedienteRef: expRef,
      notes: "",
      completed: false
    });
    saveAppState(appState);
    notify("Evento agendado en Calendario Judicial.");
    renderActiveView();
    return;
  }

  if (form.id === "contact-add-form") {
    const name = document.getElementById("cnt-name")?.value?.trim();
    const role = document.getElementById("cnt-role")?.value || "Cliente";
    const docId = document.getElementById("cnt-doc")?.value?.trim() || "";
    const phone = document.getElementById("cnt-phone")?.value?.trim() || "";
    const email = document.getElementById("cnt-email")?.value?.trim() || "";
    if (!name) return;

    appState.contactos.unshift({
      id: `c-${Date.now()}`,
      name,
      role,
      docId,
      phone,
      email,
      notes: ""
    });
    saveAppState(appState);
    notify("Contacto guardado.");
    renderActiveView();
    return;
  }

  if (form.id === "contact-platform-form") {
    const msg = document.getElementById("cp-msg")?.value?.trim();
    if (!msg) return;
    notify(`Solicitud preparada. Visitá ${PLATFORM_DOMAIN} para confirmación institucional.`);
    form.reset();
    return;
  }

  if (form.id === "config-save-form") {
    const prevOwner = getActiveUserOwnerId(appState);
    appState.preferences.lawyerName = document.getElementById("cfg-name")?.value?.trim() || appState.preferences.lawyerName;
    appState.preferences.userEmail = document.getElementById("cfg-email")?.value?.trim() || appState.preferences.userEmail;
    appState.preferences.lawFirmName = document.getElementById("cfg-firm")?.value?.trim() || appState.preferences.lawFirmName;
    appState.preferences.matriculaCsj = document.getElementById("cfg-matricula")?.value?.trim() || appState.preferences.matriculaCsj;
    appState.preferences.profileMode = document.getElementById("cfg-profile")?.value || "profesional";
    appState.preferences.useDarkTheme = document.getElementById("cfg-theme")?.value === "dark";
    const nextOwner = getActiveUserOwnerId(appState);
    if (prevOwner !== nextOwner && Array.isArray(appState.savedPrompts)) {
      appState.savedPrompts.forEach((p) => {
        if (p.ownerId === prevOwner) p.ownerId = nextOwner;
      });
    }
    saveAppState(appState);
    applyThemeAndProfile();
    notify("Configuración guardada.");
    renderActiveView();
  }
});

// Keyboard shortcuts: Enter-to-send in Lexia chat, Escape to close modals/drawer, Enter/Space on template card
document.addEventListener("keydown", (e) => {
  if (e.key === "Enter" && !e.shiftKey && (e.target.id === "home-chat-input" || e.target.id === "full-chat-input")) {
    e.preventDefault();
    e.target.closest("form")?.requestSubmit();
    return;
  }

  if (e.key === "Escape") {
    let closed = false;
    if (runtime.lexiaPrompt.previewTemplateId) {
      runtime.lexiaPrompt.previewTemplateId = null;
      closed = true;
    }
    if (runtime.lexiaPrompt.viewingPromptId) {
      runtime.lexiaPrompt.viewingPromptId = null;
      closed = true;
    }
    if (runtime.lexiaPrompt.editingPromptId) {
      runtime.lexiaPrompt.editingPromptId = null;
      closed = true;
    }
    if (closed) {
      renderActiveView();
      return;
    }
    closeMobileSidebar();
    return;
  }

  if ((e.key === "Enter" || e.key === " ") && e.target.dataset?.lpTemplate) {
    e.preventDefault();
    runtime.lexiaPrompt.templateId = e.target.dataset.lpTemplate;
    runtime.lexiaPrompt.fieldValues = {};
    runtime.lexiaPrompt.validationError = "";
    renderActiveView();
  }
});

// ======================= INITIALIZATION =======================

function resolveViewFromLocation() {
  const hashView = window.location.hash.replace("#", "").trim();
  const pathView = window.location.pathname.replace(/^\/+|\/+$/g, "").trim();
  return VALID_VIEWS.has(hashView) ? hashView : VALID_VIEWS.has(pathView) ? pathView : "inicio";
}

function bootstrap() {
  document.getElementById("theme-toggle-btn")?.addEventListener("click", () => {
    appState.preferences.useDarkTheme = !appState.preferences.useDarkTheme;
    saveAppState(appState);
    applyThemeAndProfile();
    renderActiveView();
  });

  document.getElementById("profile-select")?.addEventListener("change", (e) => {
    appState.preferences.profileMode = e.target.value;
    saveAppState(appState);
    applyThemeAndProfile();
    if (appState.preferences.profileMode === "general" && PRO_ONLY_VIEWS.has(runtime.activeView)) {
      navigateTo("inicio");
    } else {
      renderActiveView();
    }
    notify(`Vista cambiada a ${appState.preferences.profileMode === "profesional" ? "Profesional" : "General"}.`);
  });

  document.getElementById("mobile-menu-btn")?.addEventListener("click", openMobileSidebar);
  document.getElementById("mobile-backdrop")?.addEventListener("click", closeMobileSidebar);

  window.addEventListener("hashchange", () => {
    const nextView = resolveViewFromLocation();
    if (nextView !== runtime.activeView) {
      navigateTo(nextView, { syncUrl: false });
    }
  });

  const candidate = resolveViewFromLocation();
  applyThemeAndProfile();
  navigateTo(candidate, { syncUrl: false });

  checkAiEndpointStatus().then((status) => {
    runtime.aiMode = status.mode;
    updateAiStatusBadge();
    if (runtime.activeView === "inicio") renderActiveView();
  });
}

bootstrap();

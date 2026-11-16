import test from "node:test";
import assert from "node:assert/strict";
import { createRequire } from "node:module";
import fs from "node:fs";
import path from "node:path";

import {
  CURRENT_JORNAL_MINIMO,
  SALARIO_MINIMO_LEGAL,
  calculateExecutiveInterest,
  calculateJudicialFee,
  calculateLaborSettlement,
  calculateMTESSFine,
  formatGuaranies
} from "../public/js/legal-engine.js";

import {
  ETHICAL_DO_LIST,
  ETHICAL_DO_NOT_LIST,
  FINAL_WARNING_LINE,
  GOLDEN_RULES,
  LEXIAPROMPT_AREAS,
  LEXIAPROMPT_TEMPLATES,
  MANDATORY_REMINDER_LINE,
  OFFICIAL_PORTAL_SOURCES,
  buildLexiaPrompt,
  validateTemplateFields
} from "../public/js/lexiaprompt-catalog.js";

import {
  analyzeEDiscoveryText,
  anonymizeLegalText,
  reidentifyLegalText
} from "../public/js/privacy-engine.js";

import {
  MANUAL_CHAPTERS,
  NAV_ITEMS,
  PARAGUAYAN_LAWS
} from "../public/js/legal-data.js";

import {
  exportStateBackupJson,
  loadAppState,
  parseAndValidateBackupJson
} from "../public/js/storage.js";

const require = createRequire(import.meta.url);
const chatHandler = require("../api/chat.js");

function createMockRes() {
  const res = {
    statusCode: 200,
    headers: {},
    body: null,
    ended: false,
    setHeader(k, v) {
      this.headers[k] = v;
    },
    status(code) {
      this.statusCode = code;
      return this;
    },
    json(payload) {
      this.body = payload;
      this.ended = true;
      return this;
    },
    end() {
      this.ended = true;
      return this;
    }
  };
  return res;
}

test("LegalEngine: valores oficiales vigentes y honorarios Ley 1376/88", () => {
  assert.equal(CURRENT_JORNAL_MINIMO, 117077);
  assert.equal(SALARIO_MINIMO_LEGAL, 3512310);

  const fee1 = calculateJudicialFee({ claimAmountGs: 100000000, matter: "Civil", instance: "1ra Instancia (5% a 20%)" });
  assert.equal(fee1.amountGuaranies, 12000000);
  assert.equal(fee1.rangeMinGs, 5000000);
  assert.equal(fee1.rangeMaxGs, 20000000);

  const feeExec = calculateJudicialFee({ claimAmountGs: 100000000, matter: "Ejecutivo", instance: "Juicio Ejecutivo (Art. 34)" });
  assert.equal(feeExec.amountGuaranies, 8000000);

  const feeSinCuantia = calculateJudicialFee({ claimAmountGs: 0, matter: "Civil", instance: "Sin Cuantía" });
  assert.equal(feeSinCuantia.amountGuaranies, 50 * 117077);
  assert.ok(formatGuaranies(117077).includes("117"));
});

test("LegalEngine: liquidación laboral Ley 213/93, multas MTESS e intereses", () => {
  const despido = calculateLaborSettlement({
    monthlySalaryGs: 3512310,
    seniorityYears: 3,
    seniorityDaysFraction: 0,
    departureReason: "Despido Injustificado",
    unpaidMonthsCurrentYear: 12
  });
  assert.equal(despido.preavisoDays, 45);
  assert.equal(despido.indemnizacionDays, 45);
  assert.equal(despido.aguinaldoProporcionalGs, 3512310);
  assert.ok(despido.totalSettlementGs > 10000000);

  const renuncia = calculateLaborSettlement({
    monthlySalaryGs: 3512310,
    seniorityYears: 3,
    departureReason: "Renuncia Voluntaria",
    unpaidMonthsCurrentYear: 6
  });
  assert.equal(renuncia.preavisoGs, 0);
  assert.equal(renuncia.indemnizacionGs, 0);

  const fine = calculateMTESSFine("Gravísima", 4);
  assert.equal(fine.totalJornales, 100);
  assert.equal(fine.totalGs, 100 * 117077);

  const interest = calculateExecutiveInterest(10000000, 36.5, 100);
  assert.equal(interest, 1000000);
});

test("LexiaPrompt: 7 áreas, 14 plantillas, 8 URLs oficiales y validaciones estrictas", () => {
  assert.equal(LEXIAPROMPT_AREAS.length, 7);
  assert.equal(LEXIAPROMPT_TEMPLATES.length, 14);
  assert.equal(GOLDEN_RULES.length, 4);
  assert.equal(ETHICAL_DO_NOT_LIST.length, 8);
  assert.equal(ETHICAL_DO_LIST.length, 9);

  const expectedUrls = [
    "https://www.bacn.gov.py/leyes-paraguayas",
    "https://www.pj.gov.py/",
    "https://www.csj.gov.py/gestion/",
    "https://www.csj.gov.py/portal",
    "https://apps.csj.gov.py/login",
    "https://apps.csj.gov.py/ingresos-judiciales",
    "https://www.csj.gov.py/jurisprudencia/",
    "https://www.csj.gov.py/legislacion/"
  ];
  assert.deepEqual(OFFICIAL_PORTAL_SOURCES.map((s) => s.url), expectedUrls);

  for (const area of LEXIAPROMPT_AREAS) {
    const count = LEXIAPROMPT_TEMPLATES.filter((t) => t.areaId === area.id).length;
    assert.equal(count, 2, `Área ${area.id} debe tener exactamente 2 plantillas`);
  }

  const tpl = LEXIAPROMPT_TEMPLATES[0];
  const emptyValidation = validateTemplateFields(tpl, {});
  assert.equal(emptyValidation.valid, false);
  assert.equal(emptyValidation.missing.length, tpl.fields.length);

  const values = Object.fromEntries(tpl.fields.map((f) => [f.key, "Valor de prueba"]));
  const fullValidation = validateTemplateFields(tpl, values);
  assert.equal(fullValidation.valid, true);

  const built = buildLexiaPrompt({
    template: tpl,
    fieldValues: values,
    selectedRole: "Abogado litigante",
    customNormReference: ""
  });
  assert.ok(built.includes("NO inventes ninguna norma"));
  assert.ok(built.includes(FINAL_WARNING_LINE));
  assert.ok(built.includes(MANDATORY_REMINDER_LINE));
  assert.ok(built.includes("https://www.bacn.gov.py/leyes-paraguayas"));
});

test("PrivacyEngine & E-Discovery: anonimización y re-identificación Ley 7593/25", () => {
  const raw = "Sr. Juan Pérez, C.I. N° 3.456.789, RUC 80012345-6, tel +595 981 555-210, juan@estudio.py. Pago Gs. 50.000.000 el 12/03/2026 según Art. 439 C.P.C.";
  const anon = anonymizeLegalText(raw);
  assert.ok(anon.count >= 4);
  assert.ok(!anon.anonymized.includes("3.456.789"));
  assert.ok(!anon.anonymized.includes("80012345-6"));
  assert.ok(!anon.anonymized.includes("juan@estudio.py"));

  const restored = reidentifyLegalText(anon.anonymized, anon.map);
  assert.equal(restored, raw);

  const disc = analyzeEDiscoveryText(raw);
  assert.ok(disc.dates.includes("12/03/2026"));
  assert.ok(disc.amounts.length >= 1);
  assert.ok(disc.laws.length >= 1);
});

test("Storage & Catálogos: manual de 9 capítulos, leyes y respaldo JSON", () => {
  assert.equal(MANUAL_CHAPTERS.length, 9);
  assert.equal(PARAGUAYAN_LAWS.length, 10);
  const navIds = new Set(NAV_ITEMS.map((n) => n.id));
  for (const ch of MANUAL_CHAPTERS) {
    assert.ok(navIds.has(ch.targetView) || ch.targetView === "detalle-caso");
  }

  const state = loadAppState();
  const exported = exportStateBackupJson(state);
  const imported = parseAndValidateBackupJson(exported);
  assert.equal(imported.preferences.lawFirmName, state.preferences.lawFirmName);
  assert.equal(imported.expedientes.length, state.expedientes.length);
});

test("Serverless /api/chat.js: GET estado, validación 400/405 y respaldo jurídico local", async () => {
  const prevKey = process.env.GEMINI_API_KEY;
  delete process.env.GEMINI_API_KEY;

  try {
    const getRes = createMockRes();
    await chatHandler({ method: "GET" }, getRes);
    assert.equal(getRes.statusCode, 200);
    assert.equal(getRes.body.ok, true);
    assert.equal(getRes.body.mode, "local_fallback");

    const badRes = createMockRes();
    await chatHandler({ method: "POST", body: { prompt: "   " } }, badRes);
    assert.equal(badRes.statusCode, 400);

    const methodRes = createMockRes();
    await chatHandler({ method: "DELETE" }, methodRes);
    assert.equal(methodRes.statusCode, 405);

    const postRes = createMockRes();
    await chatHandler(
      { method: "POST", body: { prompt: "¿Cómo se calculan los honorarios según la Ley 1376/88?" } },
      postRes
    );
    assert.equal(postRes.statusCode, 200);
    assert.equal(postRes.body.ok, true);
    assert.ok(postRes.body.text.includes("1376/88"));
    assert.ok(Array.isArray(postRes.body.verificationLinks));
    assert.ok(postRes.body.verificationLinks.length >= 3);
  } finally {
    if (prevKey !== undefined) process.env.GEMINI_API_KEY = prevKey;
  }
});

import {
  renderAsistenteView,
  renderInicioView
} from "../public/js/views/home-and-chat.js";
import { renderLexiaPromptView } from "../public/js/views/lexiaprompt-view.js";
import {
  renderCalculatorsView,
  renderJurisprudenciaView
} from "../public/js/views/calculators-and-laws.js";
import {
  renderCalendarioView,
  renderContactosView,
  renderDashboardView,
  renderDetalleCasoView,
  renderExpedientesView,
  renderNuevoCasoView,
  renderReportesView,
  renderVigilanciaCsjView
} from "../public/js/views/crm-views.js";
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
} from "../public/js/views/studio-and-manual.js";

test("Serverless /api/chat.js: OPTIONS, límite de 6000 caracteres, JSON inválido y tópicos PY", async () => {
  const prevKey = process.env.GEMINI_API_KEY;
  delete process.env.GEMINI_API_KEY;
  try {
    const optRes = createMockRes();
    await chatHandler({ method: "OPTIONS" }, optRes);
    assert.equal(optRes.statusCode, 204);

    const invalidJsonRes = createMockRes();
    await chatHandler({ method: "POST", body: "{bad-json" }, invalidJsonRes);
    assert.equal(invalidJsonRes.statusCode, 400);

    const longRes = createMockRes();
    await chatHandler({ method: "POST", body: { prompt: "a".repeat(6001) } }, longRes);
    assert.equal(longRes.statusCode, 400);

    for (const [query, expectedToken] of [
      ["Despido injustificado preaviso Ley 213", "213/93"],
      ["Juicio ejecutivo pagaré Art. 439 CPC", "439"],
      ["Asistencia alimenticia niñez Ley 1680", "1680/01"],
      ["Acción de amparo constitucional Art 134", "134"],
      ["Vigilancia de expediente con embargo 451", "451"]
    ]) {
      const r = createMockRes();
      await chatHandler({ method: "POST", body: { prompt: query } }, r);
      assert.equal(r.statusCode, 200);
      assert.ok(r.body.text.includes(expectedToken), `Debe incluir '${expectedToken}' para '${query}'`);
    }
  } finally {
    if (prevKey !== undefined) process.env.GEMINI_API_KEY = prevKey;
  }
});

test("Renderizado completo de las 23 vistas SPA sin errores ni etiquetas vacías", () => {
  const state = loadAppState();
  state.chatMessages = [{ id: "m1", sender: "assistant", text: "Consulta activa", verificationLinks: [] }];
  const runtime = {
    aiMode: "local_fallback",
    isChatLoading: false,
    homeCalc: { tab: "honorarios", feeAmount: 100000000, feeMatter: "Civil y Comercial", feeInstance: "1ra Instancia (5% a 20%)", laborSalary: 3512310, laborYears: 3, laborReason: "Despido Injustificado" },
    calculators: { tab: "honorarios", feeAmount: 100000000, feeMatter: "Civil y Comercial", feeInstance: "1ra Instancia (5% a 20%)", laborSalary: 3512310, laborYears: 3, laborFraction: 0, laborReason: "Despido Injustificado", laborMonths: 10, laborDayHours: 0, laborNightHours: 0, execPrincipal: 50000000, execRate: 24, execDays: 90, fineDegree: "Grave", fineWorkers: 10 },
    lexiaPrompt: { tab: "generator", step: 1, areaId: LEXIAPROMPT_AREAS[0].id, templateId: LEXIAPROMPT_TEMPLATES[0].id, selectedRole: "Abogado litigante", customNormReference: "", fieldValues: {}, validationError: "", generatedPrompt: "", libraryQuery: "", libraryAreaFilter: "all", savedQuery: "", previewTemplateId: null, viewingPromptId: null, editingPromptId: null, tipIndex: 0 },
    jurisprudencia: { query: "", category: "Todas", aiQuery: "", aiLoading: false, aiResult: null },
    expedientesFilter: { query: "", fuero: "Todos", riesgo: "Todos" },
    caseAiLoading: false,
    caseAiAnalysis: "",
    vigilancia: { expNumber: "145/2025", fuero: "Civil y Comercial", query: "", loading: false, result: null },
    calendarFilter: "Todos",
    contactsFilter: { query: "", role: "Todos" },
    documentos: { selectedTemplateId: "alquiler", partyA: "A", partyB: "B", selectedClauses: ["cl-1"], builtContract: "" },
    gestion: { client: "Cliente", hourlyRate: 350000, seconds: 65, running: false },
    lexiaLive: { seconds: 10, running: false, dictating: false, notes: "Notas" },
    avanzadas: { tab: "privacidad", rawText: "C.I. N° 1.234.567", anonymizedText: "", tokenMap: {}, tokenCount: 0, ediscoveryInput: "Art. 439 CPC" },
    academyAnswers: { q1: 1 },
    manual: { query: "", category: "Todos" }
  };

  const outputs = [
    renderInicioView(state, runtime),
    renderAsistenteView(state, runtime),
    renderLexiaPromptView(state, runtime),
    renderCalculatorsView(state, runtime),
    renderJurisprudenciaView(state, runtime),
    renderDashboardView(state),
    renderExpedientesView(state, runtime),
    renderDetalleCasoView(state, runtime),
    renderNuevoCasoView(),
    renderVigilanciaCsjView(state, runtime),
    renderCalendarioView(state, runtime),
    renderContactosView(state, runtime),
    renderReportesView(state),
    renderDocumentosView(runtime),
    renderGestionView(state, runtime),
    renderLexiaLiveView(runtime),
    renderAvanzadasView(state, runtime),
    renderAcademiaView(runtime),
    renderMarketplaceView(),
    renderPlanesView(),
    renderContactoView(state),
    renderConfiguracionView(state),
    renderManualView(runtime)
  ];

  assert.equal(outputs.length, 23);
  for (const html of outputs) {
    assert.equal(typeof html, "string");
    assert.ok(html.length > 200);
    assert.ok(!html.includes("undefined"), "No debe renderizar 'undefined' literal en el HTML");
  }
});

test("Integridad de archivos estáticos, modo oscuro CSS y configuración de Vercel", () => {
  const vercelCfg = JSON.parse(fs.readFileSync(path.resolve("vercel.json"), "utf8"));
  assert.equal(vercelCfg.outputDirectory, "public");
  assert.equal(vercelCfg.env.GEMINI_MODEL, "gemini-2.5-flash");
  assert.ok(vercelCfg.functions["api/chat.js"]);
  assert.equal(vercelCfg.functions["api/chat.js"].maxDuration, 30);
  assert.ok(vercelCfg.rewrites.some((r) => r.source === "/api/(.*)" && r.destination === "/api/$1"));

  const css = fs.readFileSync(path.resolve("public/styles.css"), "utf8");
  assert.ok(css.includes('[data-theme="dark"] .welcome'));
  assert.ok(css.includes('[data-theme="dark"] .welcome-media'));
  assert.ok(css.includes("var(--surface-alt)"));
  assert.ok(css.includes("var(--bg)"));

  assert.ok(chatHandler.SYSTEM_INSTRUCTION.includes("República del Paraguay"));
  assert.ok(chatHandler.SYSTEM_INSTRUCTION.includes("SI LA CONSULTA NO TIENE FUNDAMENTO LEGAL EN PARAGUAY"));
  assert.ok(chatHandler.SYSTEM_INSTRUCTION.includes("https://www.bacn.gov.py/leyes-paraguayas"));
  assert.ok(chatHandler.SYSTEM_INSTRUCTION.includes("https://www.csj.gov.py/legislacion/"));

  const ungrounded = chatHandler.buildLocalLegalFallback("Regulación de impuestos municipales en Marte");
  assert.ok(ungrounded.text.includes("No se identificó"));
  assert.ok(ungrounded.text.includes("https://www.bacn.gov.py/leyes-paraguayas"));
  assert.ok(ungrounded.text.includes("https://www.csj.gov.py/legislacion/"));

  assert.ok(fs.existsSync(path.resolve("public/index.html")));
  assert.ok(fs.existsSync(path.resolve("public/styles.css")));
  assert.ok(fs.existsSync(path.resolve("public/favicon.svg")));
  assert.ok(fs.existsSync(path.resolve("public/images/lex_banner_light.png")));
  assert.ok(!fs.existsSync(path.resolve("public/images/lex_banner_chrome.jpg")));
  assert.ok(fs.existsSync(path.resolve("public/images/lex_office_marble.jpg")));
  assert.ok(fs.existsSync(path.resolve("public/images/lex_emblem_scale.jpg")));
  assert.ok(fs.existsSync(path.resolve("public/images/lex_emblem_circle.jpg")));
});

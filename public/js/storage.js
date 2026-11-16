/**
 * Capa de Persistencia Local (localStorage) para LEX IA Paraguay (www.lexiapy.com)
 * Gestiona preferencias, perfil Claro/Oscuro, historial, expedientes, agenda, contactos y Mis Prompts.
 */

import {
  INITIAL_EXPEDIENTES,
  INITIAL_CALENDARIO,
  INITIAL_CONTACTOS,
  COMPLIANCE_ITEMS
} from "./legal-data.js";

const STORAGE_KEY = "lexiapy_web_state_v1";

function createMemoryStorage() {
  const store = new Map();
  return {
    getItem: (k) => (store.has(k) ? store.get(k) : null),
    setItem: (k, v) => store.set(k, String(v)),
    removeItem: (k) => store.delete(k)
  };
}

function getStorage() {
  try {
    if (typeof window !== "undefined" && window.localStorage) {
      return window.localStorage;
    }
  } catch {
    // fallback if storage disabled
  }
  return createMemoryStorage();
}

export function createDefaultState() {
  return {
    version: 1,
    preferences: {
      lawyerName: "Dr./Dra. Carlos Paranderi",
      userEmail: "cparanderi91@gmail.com",
      lawFirmName: "Estudio Jurídico LEX IA Paraguay",
      matriculaCsj: "Matrícula CSJ N° 18.420",
      profileMode: "profesional", // "general" | "profesional"
      useDarkTheme: false, // Claro por defecto como www.lexiapy.com
      alertsEnabled: true,
      daysAdvanceWarning: 5
    },
    expedientes: JSON.parse(JSON.stringify(INITIAL_EXPEDIENTES)),
    selectedCaseId: INITIAL_EXPEDIENTES[0].id,
    calendario: JSON.parse(JSON.stringify(INITIAL_CALENDARIO)),
    contactos: JSON.parse(JSON.stringify(INITIAL_CONTACTOS)),
    calculationHistory: [],
    savedPrompts: [],
    complianceChecks: JSON.parse(JSON.stringify(COMPLIANCE_ITEMS)),
    complianceWorkers: 12,
    chatMessages: [],
    timeLogs: [
      {
        id: "tl-1",
        client: "Banco Continental S.A.E.C.A.",
        seconds: 1845,
        hourlyRateGs: 350000,
        amountGs: 179375,
        createdAt: "03/03/2026 10:30"
      }
    ]
  };
}

export function loadAppState() {
  const storage = getStorage();
  const defaults = createDefaultState();
  try {
    const raw = storage.getItem(STORAGE_KEY);
    if (!raw) return defaults;
    const parsed = JSON.parse(raw);
    return {
      ...defaults,
      ...parsed,
      preferences: { ...defaults.preferences, ...(parsed.preferences || {}) },
      expedientes: Array.isArray(parsed.expedientes) && parsed.expedientes.length ? parsed.expedientes : defaults.expedientes,
      calendario: Array.isArray(parsed.calendario) ? parsed.calendario : defaults.calendario,
      contactos: Array.isArray(parsed.contactos) ? parsed.contactos : defaults.contactos,
      calculationHistory: Array.isArray(parsed.calculationHistory) ? parsed.calculationHistory : [],
      savedPrompts: Array.isArray(parsed.savedPrompts) ? parsed.savedPrompts : [],
      complianceChecks: Array.isArray(parsed.complianceChecks) && parsed.complianceChecks.length ? parsed.complianceChecks : defaults.complianceChecks,
      chatMessages: Array.isArray(parsed.chatMessages) ? parsed.chatMessages : [],
      timeLogs: Array.isArray(parsed.timeLogs) ? parsed.timeLogs : defaults.timeLogs
    };
  } catch {
    return defaults;
  }
}

export function saveAppState(state) {
  const storage = getStorage();
  try {
    storage.setItem(STORAGE_KEY, JSON.stringify(state));
    return true;
  } catch {
    return false;
  }
}

export function resetAppState() {
  const fresh = createDefaultState();
  saveAppState(fresh);
  return fresh;
}

export function getActiveUserOwnerId(state) {
  return (state?.preferences?.userEmail || state?.preferences?.lawyerName || "usuario_local").trim().toLowerCase();
}

export function exportStateBackupJson(state) {
  return JSON.stringify(
    {
      exportedAt: new Date().toISOString(),
      platform: "LEX IA Paraguay (www.lexiapy.com)",
      data: state
    },
    null,
    2
  );
}

export function parseAndValidateBackupJson(jsonString) {
  const parsed = JSON.parse(String(jsonString || ""));
  const candidate = parsed?.data || parsed;
  if (!candidate || typeof candidate !== "object" || !candidate.preferences) {
    throw new Error("El archivo JSON no corresponde a un respaldo válido de LEX IA Paraguay.");
  }
  const defaults = createDefaultState();
  return {
    ...defaults,
    ...candidate,
    preferences: { ...defaults.preferences, ...candidate.preferences }
  };
}

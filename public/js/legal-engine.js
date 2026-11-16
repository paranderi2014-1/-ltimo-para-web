/**
 * Motor Matemático y Normativo LEX IA Paraguay (www.lexiapy.com)
 * Implementación exacta de Ley 1376/88, Ley 213/93, Ley 1337/88 C.P.C. y Res. MTESS N° 670/2026.
 */

export const CURRENT_JORNAL_MINIMO = 117077;
export const SALARIO_MINIMO_LEGAL = 3512310;
export const JORNAL_RESOLUTION = "Resolución MTESS N° 670/2026 (Vigente)";

export function formatGuaranies(amount) {
  const num = Math.round(Number(amount) || 0);
  return `Gs. ${new Intl.NumberFormat("es-PY").format(num)}`;
}

export function sanitizePositiveInt(value, fallback = 0) {
  const parsed = Number.parseInt(String(value ?? "").replace(/[^\d-]/g, ""), 10);
  if (!Number.isFinite(parsed) || parsed < 0) return fallback;
  return parsed;
}

export function sanitizePositiveFloat(value, fallback = 0) {
  const normalized = String(value ?? "").replace(",", ".").replace(/[^\d.-]/g, "");
  const parsed = Number.parseFloat(normalized);
  if (!Number.isFinite(parsed) || parsed < 0) return fallback;
  return parsed;
}

/**
 * Calcula honorarios profesionales según Ley N° 1376/88
 */
export function calculateJudicialFee({ claimAmountGs, matter = "Civil y Comercial", instance = "1ra Instancia (5% a 20%)" }) {
  const amount = Math.max(0, Math.trunc(Number(claimAmountGs) || 0));
  const inst = String(instance || "");

  if (/2da/i.test(inst)) {
    const baseFirst = Math.trunc(amount * 0.12);
    const fee = Math.trunc(baseFirst * 0.30);
    const minGs = Math.trunc(amount * 0.05 * 0.25);
    const maxGs = Math.trunc(amount * 0.20 * 0.35);
    return {
      title: `Honorario 2da Instancia (${matter})`,
      amountGuaranies: fee,
      percentageApplied: 3.6,
      rangeMinGs: minGs,
      rangeMaxGs: maxGs,
      legalArticle: "Art. 33 Ley 1376/88 (25% a 35% de 1ra Instancia)",
      modality: "Porcentaje escalonado de alzada",
      detailNotes: "Estimado sobre base promedio de primera instancia (12%)."
    };
  }

  if (/ejecutivo/i.test(inst)) {
    const fee = Math.trunc(amount * 0.08);
    return {
      title: `Honorario Juicio Ejecutivo (${matter})`,
      amountGuaranies: fee,
      percentageApplied: 8.0,
      rangeMinGs: Math.trunc(amount * 0.08),
      rangeMaxGs: Math.trunc(amount * 0.15),
      legalArticle: "Art. 34 Ley 1376/88 (Reducción a 1/3, piso legal 8%)",
      modality: "Piso legal con reducción",
      detailNotes: "Procesos ejecutivos con oposición u obtención de cobro."
    };
  }

  if (/sin cuant[ií]a/i.test(inst) || amount === 0) {
    const baseJornales = 50;
    const totalGs = baseJornales * CURRENT_JORNAL_MINIMO;
    return {
      title: `Honorario sin Cuantía (${matter})`,
      amountGuaranies: totalGs,
      percentageApplied: 0.0,
      rangeMinGs: totalGs,
      rangeMaxGs: totalGs * 2,
      legalArticle: `Arts. 44 y ss. Ley 1376/88 (50 Jornales Mínimos de ${formatGuaranies(CURRENT_JORNAL_MINIMO)})`,
      modality: "Jornales fijos legales",
      detailNotes: "Actuación procesal sin cuantía pecuniaria determinada."
    };
  }

  const fee = Math.trunc(amount * 0.12);
  return {
    title: `Honorario Primera Instancia (${matter})`,
    amountGuaranies: fee,
    percentageApplied: 12.0,
    rangeMinGs: Math.trunc(amount * 0.05),
    rangeMaxGs: Math.trunc(amount * 0.20),
    legalArticle: "Art. 32 Ley 1376/88 (Rango 5% a 20%)",
    modality: "Porcentual sobre cuantía",
    detailNotes: "Aplicado sobre el monto de la demanda o condena."
  };
}

/**
 * Calcula liquidación laboral según Ley N° 213/93 (Código del Trabajo de Paraguay)
 */
export function calculateLaborSettlement({
  monthlySalaryGs,
  seniorityYears = 0,
  seniorityDaysFraction = 0,
  departureReason = "Despido Injustificado",
  unpaidMonthsCurrentYear = 12,
  extraHoursDaytime = 0,
  extraHoursNighttime = 0
}) {
  const salary = Math.max(0, Math.trunc(Number(monthlySalaryGs) || 0));
  const years = Math.max(0, Math.trunc(Number(seniorityYears) || 0));
  const fraction = Math.max(0, Math.min(364, Math.trunc(Number(seniorityDaysFraction) || 0)));
  const monthsProp = Math.max(1, Math.min(12, Math.trunc(Number(unpaidMonthsCurrentYear) || 12)));
  const dayHours = Math.max(0, Math.trunc(Number(extraHoursDaytime) || 0));
  const nightHours = Math.max(0, Math.trunc(Number(extraHoursNighttime) || 0));

  const dailySalary = Math.trunc(salary / 30);
  const hourlyWage = Math.trunc(dailySalary / 8);

  let preavisoDays = 0;
  let preavisoArticle = "";
  if (departureReason === "Despido Justificado" || departureReason === "Renuncia Voluntaria") {
    preavisoDays = 0;
    preavisoArticle = "No corresponde por causal de salida (Arts. 84/86 C.T.)";
  } else if (years < 1) {
    preavisoDays = 30;
    preavisoArticle = "Art. 87 inc. a) C.T. (Hasta 1 año: 30 días)";
  } else if (years <= 4) {
    preavisoDays = 45;
    preavisoArticle = "Art. 87 inc. b) C.T. (De 1 a 5 años: 45 días)";
  } else if (years <= 9) {
    preavisoDays = 60;
    preavisoArticle = "Art. 87 inc. c) C.T. (De 5 a 10 años: 60 días)";
  } else {
    preavisoDays = 90;
    preavisoArticle = "Art. 87 inc. d) C.T. (Más de 10 años: 90 días)";
  }
  const preavisoGs = preavisoDays * dailySalary;

  let indemnizacionDays = 0;
  let indemnizacionArticle = "No aplicable según causal de egreso (Arts. 81/84 C.T.)";
  if (departureReason === "Despido Injustificado") {
    const effectiveYears = fraction >= 180 ? years + 1 : Math.max(1, years);
    indemnizacionDays = effectiveYears * 15;
    indemnizacionArticle = "Art. 91 C.T. (15 salarios por año o fracción > 6 meses)";
  }
  const indemnizacionGs = indemnizacionDays * dailySalary;

  const aguinaldoProporcionalGs = Math.trunc((salary * monthsProp) / 12);
  const aguinaldoArticle = "Art. 243 C.T. (Doceava parte de remuneraciones del año)";

  let vacacionesDays = 30;
  if (years < 5) vacacionesDays = 12;
  else if (years < 10) vacacionesDays = 18;
  const vacacionesProporcionalesGs = Math.trunc(vacacionesDays * dailySalary * (monthsProp / 12));
  const vacacionesArticle = `Arts. 218 y 224 C.T. (${vacacionesDays} días base por antigüedad)`;

  const horasDiurnasGs = Math.trunc(dayHours * hourlyWage * 1.5);
  const horasNocturnasGs = Math.trunc(nightHours * hourlyWage * 2.0);
  const horasExtrasGs = horasDiurnasGs + horasNocturnasGs;

  const totalSettlementGs =
    preavisoGs +
    indemnizacionGs +
    aguinaldoProporcionalGs +
    vacacionesProporcionalesGs +
    horasExtrasGs;

  return {
    grossSalary: salary,
    dailySalary,
    hourlyWage,
    seniorityYears: years,
    seniorityDaysFraction: fraction,
    reason: departureReason,
    unpaidMonthsCurrentYear: monthsProp,
    preavisoGs,
    preavisoDays,
    preavisoArticle,
    indemnizacionGs,
    indemnizacionDays,
    indemnizacionArticle,
    aguinaldoProporcionalGs,
    aguinaldoArticle,
    vacacionesProporcionalesGs,
    vacacionesDays,
    vacacionesArticle,
    horasExtrasGs,
    totalSettlementGs
  };
}

/**
 * Multas laborales según Decreto N° 1989/24
 */
export function calculateMTESSFine(infractionDegree, workerCount) {
  let baseJornales = 25;
  if (infractionDegree === "Leve") baseJornales = 3;
  else if (infractionDegree === "Grave") baseJornales = 10;

  const workers = Math.max(1, Math.trunc(Number(workerCount) || 1));
  const totalJornales = baseJornales * workers;
  return {
    totalJornales,
    totalGs: totalJornales * CURRENT_JORNAL_MINIMO
  };
}

/**
 * Intereses moratorios/judiciales en Juicios Ejecutivos (Art. 459-466 C.P.C.)
 */
export function calculateExecutiveInterest(principalGs, annualRatePercent, days) {
  const principal = Math.max(0, Number(principalGs) || 0);
  const rate = Math.max(0, Number(annualRatePercent) || 0);
  const d = Math.max(0, Math.trunc(Number(days) || 0));
  const dailyRate = rate / 100 / 365;
  return Math.trunc(principal * dailyRate * d);
}

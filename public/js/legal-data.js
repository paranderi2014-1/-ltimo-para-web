/**
 * Corpus Normativo, Catálogos de Módulos y Manual Completo LEX IA Paraguay (www.lexiapy.com)
 */

export const PLATFORM_DOMAIN = "www.lexiapy.com";
export const PLATFORM_URL = "https://www.lexiapy.com";

export const DEFAULT_CHAT_SUGGESTIONS = [
  "¿Cómo se calculan los honorarios según la Ley 1376/88?",
  "¿Qué indemnización corresponde por despido injustificado (Ley 213/93)?",
  "¿Qué títulos traen aparejada ejecución según el Art. 439 C.P.C.?",
  "¿Cuáles son los plazos para oponer excepciones en un juicio ejecutivo?",
  "¿Cómo se computa el jornal mínimo legal según Res. MTESS 670/2026?",
  "¿Cómo se fija la asistencia alimenticia según la Ley 1680/01?"
];

export const PARAGUAYAN_LAWS = [
  {
    id: "cn-1992",
    codeNumber: "Constitución Nacional (1992)",
    title: "Constitución de la República del Paraguay",
    category: "Constitucional",
    summary: "Carta Magna vigente. Garantías constitucionales, debido proceso (Art. 16 y 17), amparo (Art. 134), hábeas data y supremacía constitucional (Art. 137).",
    keyArticles: ["Art. 16 Defensa en juicio", "Art. 17 Derechos procesales", "Art. 134 Amparo", "Art. 137 Supremacía"],
    officialUrl: "https://www.bacn.gov.py/leyes-paraguayas",
    sourceLabel: "BACN Leyes Paraguayas"
  },
  {
    id: "ley-1376-88",
    codeNumber: "Ley N° 1376/88",
    title: "Arancel de Honorarios de Abogados y Procuradores",
    category: "Aranceles",
    summary: "Regula el cálculo de honorarios profesionales en actuaciones judiciales y extrajudiciales en todo el territorio nacional.",
    keyArticles: ["Art. 32 1ra Instancia (5%-20%)", "Art. 33 2da Instancia (25%-35%)", "Art. 34 Ejecutivos (8% piso)", "Arts. 44 y ss. Sin cuantía"],
    officialUrl: "https://www.bacn.gov.py/leyes-paraguayas",
    sourceLabel: "BACN Leyes Paraguayas"
  },
  {
    id: "ley-213-93",
    codeNumber: "Ley N° 213/93",
    title: "Código del Trabajo de la República del Paraguay",
    category: "Laboral",
    summary: "Normativa sustantiva de relaciones individuales y colectivas de trabajo, jornada, salario mínimo, despido, preaviso e indemnización.",
    keyArticles: ["Art. 84 Retiro justificado", "Art. 87 Preaviso", "Art. 91 Indemnización", "Art. 218 Vacaciones", "Art. 243 Aguinaldo"],
    officialUrl: "https://www.bacn.gov.py/leyes-paraguayas",
    sourceLabel: "BACN Leyes Paraguayas"
  },
  {
    id: "ley-1337-88",
    codeNumber: "Ley N° 1337/88",
    title: "Código Procesal Civil (C.P.C.)",
    category: "Civil y Procesal",
    summary: "Regula la jurisdicción, plazos procesales, juicios ordinarios, preparatorios y juicios ejecutivos ante los tribunales civiles.",
    keyArticles: ["Art. 147 Cómputo de plazos", "Art. 235 Excepciones previas", "Art. 439 Títulos ejecutivos", "Art. 448 Excepciones ejecutivas", "Art. 451 Embargo"],
    officialUrl: "https://www.csj.gov.py/legislacion/",
    sourceLabel: "Digesto CSJ"
  },
  {
    id: "ley-1183-85",
    codeNumber: "Ley N° 1183/85",
    title: "Código Civil Paraguayo",
    category: "Civil y Comercial",
    summary: "Régimen general de las personas, contratos civiles y comerciales, obligaciones, locación de inmuebles, responsabilidad civil y derechos reales.",
    keyArticles: ["Art. 715 Fuerza obligatoria contratos", "Art. 803 Locación", "Art. 1507 Títulos de crédito", "Art. 1833 Responsabilidad civil"],
    officialUrl: "https://www.bacn.gov.py/leyes-paraguayas",
    sourceLabel: "BACN Leyes Paraguayas"
  },
  {
    id: "ley-1680-01",
    codeNumber: "Ley N° 1680/01",
    title: "Código de la Niñez y la Adolescencia",
    category: "Niñez y Familia",
    summary: "Protección integral del niño y adolescente, prestación de asistencia alimenticia, régimen de convivencia y patria potestad.",
    keyArticles: ["Art. 3 Interés superior del niño", "Art. 97 Asistencia alimenticia", "Art. 185 Procedimiento alimentario"],
    officialUrl: "https://www.bacn.gov.py/leyes-paraguayas",
    sourceLabel: "BACN Leyes Paraguayas"
  },
  {
    id: "ley-5777-16",
    codeNumber: "Ley N° 5777/16",
    title: "Protección Integral a las Mujeres contra toda forma de Violencia",
    category: "Familia y Penal",
    summary: "Medidas de protección urgentes, juzgados especializados y protocolos de actuación judicial ante hechos de violencia.",
    keyArticles: ["Art. 21 Medidas de protección", "Art. 39 Procedimiento especial"],
    officialUrl: "https://www.bacn.gov.py/leyes-paraguayas",
    sourceLabel: "BACN Leyes Paraguayas"
  },
  {
    id: "ley-1334-98",
    codeNumber: "Ley N° 1334/98",
    title: "De Defensa del Consumidor y del Usuario",
    category: "Consumo",
    summary: "Protección de derechos del consumidor ante proveedores, reclamos administrativos ante SEDECO y nulidad de cláusulas abusivas.",
    keyArticles: ["Art. 6 Derechos básicos", "Art. 28 Cláusulas abusivas", "Art. 39 Procedimiento SEDECO"],
    officialUrl: "https://www.bacn.gov.py/leyes-paraguayas",
    sourceLabel: "BACN Leyes Paraguayas"
  },
  {
    id: "ley-7593-25",
    codeNumber: "Ley N° 7593/25",
    title: "Protección de Datos Personales y Privacidad Digital",
    category: "Privacidad y TI",
    summary: "Estándares de consentimiento informado, anonimización de datos sensibles (C.I., RUC) y deber de secreto profesional en entornos IA.",
    keyArticles: ["Art. 5 Consentimiento", "Art. 14 Datos sensibles", "Art. 22 Transferencia segura"],
    officialUrl: "https://www.csj.gov.py/legislacion/",
    sourceLabel: "Digesto CSJ"
  },
  {
    id: "res-mtess-670-26",
    codeNumber: "Res. MTESS N° 670/2026 & Dec. 1989/24",
    title: "Jornal Mínimo Legal y Régimen Sancionador Laboral",
    category: "Laboral",
    summary: "Fija el jornal mínimo legal vigente en Gs. 117.077 diarios (Salario mínimo Gs. 3.512.310) y la escala de multas administrativas por infracciones.",
    keyArticles: ["Jornal diario: Gs. 117.077", "Salario base: Gs. 3.512.310", "Multas Dec. 1989/24: 3 a 25 jornales"],
    officialUrl: "https://www.pj.gov.py/",
    sourceLabel: "Poder Judicial / MTESS"
  }
];

export const INITIAL_EXPEDIENTES = [
  {
    id: "EXP-2025-145",
    numeroExpediente: "145/2025",
    caratula: "BANCO CONTINENTAL S.A.E.C.A. C/ DISTRIBUIDORA DEL ESTE S.R.L. S/ ACCIÓN PREPARATORIA DE JUICIO EJECUTIVO",
    juzgado: "Juzgado de 1ra Instancia en lo Civil y Comercial del 3er Turno - Capital",
    secretaria: "Secretaría N° 5",
    fuero: "Civil y Comercial",
    estadoProcesal: "Intimación y Embargo",
    riesgo: "Alto",
    ultimaResolucion: "A.I. N° 412 de fecha 28/02/2026: Líbrese mandamiento de intimación de pago y embargo ejecutivo sobre bienes muebles registrables hasta cubrir la suma de Gs. 150.000.000 más gastos de justicia.",
    fechaUltimaActuacion: "28/02/2026",
    diasParaVencimientoPlazo: 3,
    alertaPlazo: "Vence plazo para trabar embargo preventivo o citar de remate (Art. 443 C.P.C.)",
    documentos: [
      "Pagaré original a la orden (Gs. 150.000.000)",
      "A.I. N° 412 Mandamiento de Intimación",
      "Oficio a la Dirección General de Registros Públicos"
    ],
    tareas: [
      { id: "t1", title: "Diligenciar mandamiento con Oficial de Justicia", done: false },
      { id: "t2", title: "Anotar embargo preventivo ante DGRP", done: false }
    ]
  },
  {
    id: "EXP-2024-892",
    numeroExpediente: "892/2024",
    caratula: "CARLOS ALBERTO BENÍTEZ C/ TRANSPORTE METROPOLITANO S.A. S/ COBRO DE GUARANÍES EN DIVERSOS CONCEPTOS LABORALES",
    juzgado: "Juzgado de 1ra Instancia en lo Laboral del 2do Turno - Asunción",
    secretaria: "Secretaría N° 3",
    fuero: "Laboral",
    estadoProcesal: "Etapa Probatoria",
    riesgo: "Medio",
    ultimaResolucion: "Providencia del 03/03/2026: Fíjese audiencia para declaración testifical del actor y absolución de posiciones del representante legal para el día 18/03/2026 a las 09:30 hs.",
    fechaUltimaActuacion: "03/03/2026",
    diasParaVencimientoPlazo: 5,
    alertaPlazo: "Plazo de 5 días para notificación por cédula en el domicilio procesal (Art. 82 C.P.T.)",
    documentos: [
      "Demanda laboral y planilla de liquidación Ley 213/93",
      "Extracto de aportes IPS",
      "Acta de audiencia de conciliación"
    ],
    tareas: [
      { id: "t3", title: "Notificar por cédula citación a absolución", done: true },
      { id: "t4", title: "Preparar pliego de posiciones (Art. 138 C.P.T.)", done: false }
    ]
  },
  {
    id: "EXP-2025-334",
    numeroExpediente: "334/2025",
    caratula: "MARÍA ELENA GÓMEZ C/ JORGE LUIS MENDOZA S/ PRESTACIÓN DE ALIMENTOS",
    juzgado: "Juzgado de la Niñez y la Adolescencia del 1er Turno - San Lorenzo",
    secretaria: "Secretaría N° 1",
    fuero: "Niñez y Adolescencia",
    estadoProcesal: "Autos para Sentencia",
    riesgo: "Bajo",
    ultimaResolucion: "Providencia del 25/02/2026: Cumplido el informe socio-ambiental de la CODENI y acreditados los ingresos en cuenta judicial BNF, pasen los autos a Despacho para dictar Sentencia Definitiva.",
    fechaUltimaActuacion: "25/02/2026",
    diasParaVencimientoPlazo: null,
    alertaPlazo: null,
    documentos: [
      "Certificado de nacimiento legalizado",
      "Informe socio-ambiental CODENI",
      "Acreditación de ingresos"
    ],
    tareas: [
      { id: "t5", title: "Verificar firma de S.D. en Judisoft", done: false }
    ]
  },
  {
    id: "EXP-2023-512",
    numeroExpediente: "512/2023",
    caratula: "AGROGANADERA DEL CHACO S.A. C/ CONSORCIO VIAL CHAQUEÑO S/ CUMPLIMIENTO DE CONTRATO E INDEMNIZACIÓN DE DAÑOS",
    juzgado: "Juzgado de 1ra Instancia en lo Civil y Comercial del 6to Turno - Capital",
    secretaria: "Secretaría N° 11",
    fuero: "Civil y Comercial",
    estadoProcesal: "Traslado de Excepciones",
    riesgo: "Alto",
    ultimaResolucion: "A.I. N° 98 del 20/02/2026: De las excepciones de incompetencia de jurisdicción y falta de acción opuestas por la demandada, córrase traslado al actor por el término de ley.",
    fechaUltimaActuacion: "20/02/2026",
    diasParaVencimientoPlazo: 2,
    alertaPlazo: "URGENTE: Faltan 48 hs para contestar traslado de excepciones previas (Art. 235 C.P.C.)",
    documentos: [
      "Escrito de excepciones previas",
      "Contrato comercial con cláusula de jurisdicción Capital"
    ],
    tareas: [
      { id: "t6", title: "Presentar contestación de traslado Art. 235 C.P.C.", done: false }
    ]
  },
  {
    id: "EXP-2026-078",
    numeroExpediente: "78/2026",
    caratula: "MINISTERIO PÚBLICO C/ R.M.O. S/ APROPIACIÓN Y ESTAFA",
    juzgado: "Juzgado Penal de Garantías N° 4 - Asunción",
    secretaria: "Secretaría Única",
    fuero: "Penal",
    estadoProcesal: "En trámite",
    riesgo: "Medio",
    ultimaResolucion: "Acta del 01/03/2026: Audiencia de imposición de medidas cautelares (Art. 242 C.P.P.). Se dispone arresto domiciliario y caución juratoria.",
    fechaUltimaActuacion: "01/03/2026",
    diasParaVencimientoPlazo: 10,
    alertaPlazo: "Plazo para requerimiento conclusivo de la Fiscalía (Art. 347 C.P.P.)",
    documentos: [
      "Acta de imputación fiscal",
      "Resolución de medidas sustitutivas",
      "Comprobantes de arraigo"
    ],
    tareas: [
      { id: "t7", title: "Controlar fecha límite de acusación Art. 347 C.P.P.", done: false }
    ]
  },
  {
    id: "EXP-2024-421",
    numeroExpediente: "421/2024",
    caratula: "FINANCIERA RÍO S.A. C/ OSVALDO PAREDES S/ EJECUCIÓN HIPOTECARIA",
    juzgado: "Juzgado de 1ra Instancia en lo Civil y Comercial del 1er Turno - Luque",
    secretaria: "Secretaría N° 2",
    fuero: "Civil y Comercial",
    estadoProcesal: "Autos para Sentencia",
    riesgo: "Bajo",
    ultimaResolucion: "Providencia del 26/02/2026: Con el informe de la Dirección General de los Registros Públicos que acredita subsistencia de hipoteca, autos para Sentencia de Remate.",
    fechaUltimaActuacion: "26/02/2026",
    diasParaVencimientoPlazo: null,
    alertaPlazo: null,
    documentos: [
      "Escritura Pública de Constitución de Hipoteca",
      "Certificado de condiciones de dominio DGRP"
    ],
    tareas: [
      { id: "t8", title: "Solicitar designación de rematador tras S.D.", done: false }
    ]
  }
];

export const INITIAL_CALENDARIO = [
  {
    id: "ev-1",
    title: "Vencimiento Traslado Excepciones Previas (Art. 235 C.P.C.)",
    date: "2026-11-18",
    time: "09:00",
    type: "Vencimiento",
    expedienteRef: "512/2023",
    notes: "Presentación obligatoria vía expediente electrónico CSJ.",
    completed: false
  },
  {
    id: "ev-2",
    title: "Audiencia de Absolución de Posiciones y Testifical",
    date: "2026-11-22",
    time: "09:30",
    type: "Audiencia",
    expedienteRef: "892/2024",
    notes: "Juzgado Laboral 2do Turno, Secretaría N° 3.",
    completed: false
  },
  {
    id: "ev-3",
    title: "Diligenciamiento de Mandamiento de Embargo",
    date: "2026-11-20",
    time: "10:30",
    type: "Diligencia",
    expedienteRef: "145/2025",
    notes: "Coordinar Oficial de Justicia y tasación previa.",
    completed: false
  },
  {
    id: "ev-4",
    title: "Control de Requerimiento Conclusivo Fiscalía",
    date: "2026-11-28",
    time: "11:00",
    type: "Vencimiento",
    expedienteRef: "78/2026",
    notes: "Juzgado Penal de Garantías N° 4 - Asunción.",
    completed: true
  }
];

export const INITIAL_CONTACTOS = [
  {
    id: "c-1",
    name: "Juzgado Civil y Comercial 3er Turno — Sec. N° 5",
    role: "Juzgado",
    phone: "(021) 424-100 Int. 2305",
    email: "sec5.civil3.capital@pj.gov.py",
    docId: "Poder Judicial - Palacio de Justicia Sajonia",
    notes: "Horario de atención presencial 07:00 a 13:00 hs."
  },
  {
    id: "c-2",
    name: "Banco Continental S.A.E.C.A. (Dpto. Contencioso)",
    role: "Cliente",
    phone: "+595 981 555-210",
    email: "juridico@continental.example.py",
    docId: "RUC 80012345-6",
    notes: "Cartera de juicios ejecutivos y ejecuciones hipotecarias."
  },
  {
    id: "c-3",
    name: "Carlos Alberto Benítez",
    role: "Cliente",
    phone: "+595 971 440-882",
    email: "cbenitez@cliente.example.py",
    docId: "C.I. N° 3.456.789",
    notes: "Causa laboral N° 892/2024."
  },
  {
    id: "c-4",
    name: "Fiscalía Barrial N° 3 — Asunción",
    role: "Fiscalía",
    phone: "(021) 415-6000",
    email: "fiscalia.barrial3@ministeriopublico.gov.py",
    docId: "Ministerio Público PY",
    notes: "Seguimiento de causas penales en etapa preparatoria."
  },
  {
    id: "c-5",
    name: "Dra. Sofia Villalba (Corresponsal Ciudad del Este)",
    role: "Corresponsal",
    phone: "+595 983 221-904",
    email: "svillalba@estudio.example.py",
    docId: "Matrícula CSJ N° 19.442",
    notes: "Diligenciamiento de oficios y exhortos en Alto Paraná."
  }
];

export const COMPLIANCE_ITEMS = [
  { id: "cmp-1", requirement: "Inscripción Patronal vigente en MTESS e IPS", normSource: "Ley N° 213/93 & Decreto 1989/24", penaltyDegree: "Gravísima", isCompliant: true },
  { id: "cmp-2", requirement: "Contratos individuales de trabajo firmados y comunicados", normSource: "Art. 18 y 43 Código del Trabajo", penaltyDegree: "Grave", isCompliant: true },
  { id: "cmp-3", requirement: "Libro de Sueldos, Jornales y Registro de Vacaciones al día", normSource: "Res. MTESS Registro Obrero Patronal", penaltyDegree: "Grave", isCompliant: false },
  { id: "cmp-4", requirement: "Pago íntegro de salario mínimo vigente (Gs. 3.512.310)", normSource: "Res. MTESS N° 670/2026", penaltyDegree: "Gravísima", isCompliant: true },
  { id: "cmp-5", requirement: "Control de jornada ordinaria y liquidación de horas extras", normSource: "Arts. 193, 234 y 235 C.T.", penaltyDegree: "Leve", isCompliant: false },
  { id: "cmp-6", requirement: "Reglamento Interno aprobado y visible para trabajadores", normSource: "Arts. 350 y ss. C.T.", penaltyDegree: "Leve", isCompliant: true }
];

export const GUIDED_DOCUMENT_TEMPLATES = [
  {
    id: "alquiler",
    title: "Contrato de Alquiler (Locación)",
    norm: "Arts. 803 y ss. Código Civil (Ley 1183/85)",
    summary: "Plazo, canon mensual en Gs., depósito de garantía, gastos y entrega del inmueble.",
    draftSkeleton: "CONTRATO DE LOCACIÓN DE INMUEBLE URBANO (www.lexiapy.com)\nConforme a los Arts. 803 a 844 del Código Civil Paraguayo (Ley N° 1183/85).\nObjeto, canon locativo mensual en Guaraníes, plazo contractual, garantía, conservación y jurisdicción ordinaria de la República del Paraguay."
  },
  {
    id: "trabajo",
    title: "Contrato Individual de Trabajo",
    norm: "Ley N° 213/93 Código del Trabajo",
    summary: "Jornada ordinaria, salario mínimo vigente, funciones y período de prueba.",
    draftSkeleton: "CONTRATO INDIVIDUAL DE TRABAJO (www.lexiapy.com)\nBajo la Ley N° 213/93 y Res. MTESS N° 670/2026.\nIndividualización de funciones, jornada máxima legal, remuneración base en Guaraníes, período de prueba e inscripción obligatoria en IPS y MTESS."
  },
  {
    id: "sedeco",
    title: "Nota de Reclamo ante SEDECO",
    norm: "Ley N° 1334/98 Defensa del Consumidor",
    summary: "Relato de hechos, petición concreta, devolución o reparación y pruebas.",
    draftSkeleton: "SEÑOR/A MINISTRO/A SECRETARIO/A EJECUTIVO/A DE LA SEDECO\nReclamo formal amparado en los Arts. 6, 28 y 39 de la Ley N° 1334/98 de Defensa del Consumidor y del Usuario. Exposición de hechos, prueba documental y petitorio expreso."
  },
  {
    id: "compraventa",
    title: "Contrato de Compraventa",
    norm: "Arts. 737 y ss. Código Civil (Ley 1183/85)",
    summary: "Individualización del bien, precio pactado, forma de pago y tradición.",
    draftSkeleton: "CONTRATO PRIVADO DE COMPRAVENTA (www.lexiapy.com)\nRegido por los Arts. 737 y siguientes del Código Civil de la República del Paraguay. Descripción precisa del bien, precio total, mora, evicción y jurisdicción competente."
  },
  {
    id: "testamento",
    title: "Minuta de Testamento",
    norm: "Arts. 2608 y ss. Código Civil Paraguayo",
    summary: "Disposición de última voluntad, bienes, legítima hereditaria y beneficiarios.",
    draftSkeleton: "MINUTA ORIENTATIVA DE DISPOSICIÓN TESTAMENTARIA\nSujeta a protocolización notarial ante Escribano Público y estricto respeto de la legítima hereditaria conforme a los Arts. 2597 y 2608 del Código Civil Paraguayo."
  }
];

export const CONTRACT_CLAUSES = [
  { id: "cl-1", title: "Comparecencia y Capacidad de las Partes", category: "Encabezado Civil/Laboral", summary: "Individualización completa con C.I./RUC y constitución de domicilios especiales en Paraguay.", mandatory: true, selected: true },
  { id: "cl-2", title: "Objeto y Prestación de Servicios / Cargo", category: "Objeto Contractual", summary: "Delimitación precisa de obligaciones principales y lugar de cumplimiento.", mandatory: true, selected: true },
  { id: "cl-3", title: "Remuneración en Guaraníes y Forma de Pago", category: "Patrimonial (Art. 232 C.T.)", summary: "Monto expresado en moneda nacional (Gs.), periodicidad y comprobante legal.", mandatory: true, selected: true },
  { id: "cl-4", title: "Jornada Ordinaria, Descansos y Horas Extras", category: "Ley N° 213/93", summary: "Tope de 8 hs diarias / 48 hs semanales y recargos del 50% diurno / 100% nocturno.", mandatory: false, selected: true },
  { id: "cl-5", title: "Período de Prueba Legal (30/60 días)", category: "Art. 58 Código del Trabajo", summary: "Regla de evaluación recíproca durante los primeros días de vínculo laboral.", mandatory: false, selected: false },
  { id: "cl-6", title: "Confidencialidad y Protección de Datos (Ley 7593/25)", category: "Privacidad y Secreto", summary: "Reserva estricta sobre cartera de clientes, expedientes y datos personales.", mandatory: false, selected: true },
  { id: "cl-7", title: "Mora Automática, Rescisión y Cláusula Penal", category: "Código Civil (Ley 1183/85)", summary: "Consecuencias ante incumplimiento y facultad resolutoria expresa.", mandatory: false, selected: false },
  { id: "cl-8", title: "Jurisdicción y Competencia Tribunales del Paraguay", category: "C.P.C. / C.P.T.", summary: "Sometimiento expreso a los juzgados de la circunscripción pactada.", mandatory: true, selected: true }
];

export const ACADEMY_LESSONS = [
  {
    title: "Ley N° 1376/88 — Regulación de Honorarios",
    summary: "Escala del 5% al 20% en 1ra instancia (Art. 32), alzada del 25% al 35% (Art. 33) y piso mínimo del 8% en juicios ejecutivos (Art. 34).",
    ref: "Arts. 32, 33 y 34 Ley 1376/88"
  },
  {
    title: "Ley N° 213/93 — Preaviso, Indemnización y Estabilidad",
    summary: "Cómputo escalonado de preaviso (Art. 87), 15 salarios por año (Art. 91) y estabilidad especial adquirida a los 10 años continuos (Art. 94).",
    ref: "Arts. 87, 91 y 94 C.T."
  },
  {
    title: "Art. 439 C.P.C. — Títulos Ejecutivos y Embargo",
    summary: "Requisitos de liquidez y exigibilidad del pagaré a la orden y cheque protestado, citación de reconocimiento (Art. 442) y 5 días para excepciones (Art. 451).",
    ref: "Arts. 439, 442 y 451 C.P.C."
  }
];

export const ACADEMY_QUIZ = [
  {
    id: "q1",
    question: "Según el Art. 451 del Código Procesal Civil de Paraguay, ¿cuál es el plazo perentorio para oponer excepciones tras la citación de remate?",
    options: ["3 días hábiles", "5 días perentorios", "10 días hábiles"],
    correctIndex: 1,
    explanation: "Correcto según el Art. 451 C.P.C.: el ejecutado dispone de 5 días perentorios e improrrogables para oponer excepciones legítimas."
  },
  {
    id: "q2",
    question: "Conforme al Art. 91 del Código del Trabajo (Ley 213/93), ¿cuántos salarios diarios corresponden por año de antigüedad en despido injustificado?",
    options: ["15 salarios diarios por año o fracción > 6 meses", "30 salarios diarios fijos por año", "10 salarios diarios sin considerar fracción"],
    correctIndex: 0,
    explanation: "El Art. 91 del Código del Trabajo establece 15 salarios diarios por cada año de servicio o fracción superior a seis meses."
  },
  {
    id: "q3",
    question: "¿Qué porcentaje mínimo legal fija el Art. 32 de la Ley 1376/88 para honorarios en 1ra Instancia en procesos con cuantía?",
    options: ["Entre el 5% y el 20%", "Entre el 1% y el 5%", "Siempre 25% fijo"],
    correctIndex: 0,
    explanation: "El Art. 32 de la Ley 1376/88 establece una escala de entre el 5% y el 20% sobre el monto del litigio o condena."
  }
];

export const PLANS_CATALOG = [
  {
    name: "LEX IA General",
    sub: "Acceso Ciudadano & Estudiantes",
    badge: "Gratis / Libre",
    features: [
      "Chat Lexia IA con fuentes BACN, PJ y CSJ",
      "LexiaPrompt: 7 áreas y 14 plantillas anti-alucinación",
      "Calculadoras de Honorarios (1376/88) y Laboral (213/93)",
      "Base de Leyes Paraguayas y Academia Jurídica"
    ]
  },
  {
    name: "LEX IA Profesional",
    sub: "Abogados Litigantes Independientes",
    badge: "Recomendado",
    features: [
      "Todo lo del plan General +",
      "Tablero, Lista y Detalle de Expedientes persistentes",
      "Vigilancia CSJ con análisis asistido por Gemini IA",
      "Calendario Judicial, Directorio y Reportes PDF A4"
    ]
  },
  {
    name: "LEX IA Estudio & Empresas",
    sub: "Firmas Jurídicas y Departamentos Legales",
    badge: "Corporativo",
    features: [
      "Todo lo del plan Profesional +",
      "Gestión CRM, Cronómetro de Horas y Redactor Contractual de Cláusulas",
      "Auditoría Compliance MTESS (Decreto 1989/24)",
      "Anonimización Local Zero-Cloud (Ley N° 7593/25)"
    ]
  }
];

export const MANUAL_CHAPTERS = [
  {
    id: "identidad_modos",
    number: "01",
    title: "Identidad, Modos Claro/Oscuro y Perfiles",
    category: "Inicio e IA",
    routeHint: "Inicio y Barra Lateral",
    targetView: "inicio",
    meaning: "LEX IA Paraguay (www.lexiapy.com) es una plataforma jurídica empresarial en tiempo real diseñada específicamente para el derecho vigente de la República del Paraguay, bajo el principio de Supervisión Humana Primero.",
    containsList: [
      "Modo Claro Ejecutivo (inspirado en www.lexiapy.com) por defecto y Modo Oscuro Corporativo (Navy Profundo & Oro) intercambiable desde la barra superior (Sol/Luna) o Configuración.",
      "Selector de Vista de Trabajo en la barra lateral: 'General' (consultas ciudadanas, LexiaPrompt, calculadoras, base legal y academia) y 'Profesional' (desbloquea Expedientes, Tablero, Vigilancia CSJ, Gestión de Estudio y Herramientas Avanzadas).",
      "Indicador de conexión en tiempo real ('Gemini En Vivo' o 'Respaldo Normativo PY') y almacenamiento persistente local con copia de respaldo JSON."
    ],
    howToUseSteps: [
      "Hacé clic en el botón Tema (Sol/Luna) arriba a la derecha para alternar instantáneamente entre Modo Claro y Modo Oscuro.",
      "Usá el selector 'Vista de trabajo' en el panel izquierdo para elegir entre 'General' y 'Profesional'.",
      "Hacé clic en el logo LEXIA PARAGUAY o en Inicio para volver al tablero principal en cualquier momento."
    ],
    legalBasis: "Principio de Supervisión Humana Primero & Ley N° 7593/25"
  },
  {
    id: "lexia_chat",
    number: "02",
    title: "Asistente Jurídico Lexia IA (Chat en Vivo)",
    category: "Inicio e IA",
    routeHint: "Portada Principal y /asistente",
    targetView: "asistente",
    meaning: "Lexia es el asistente de inteligencia artificial jurídica conectado en tiempo real a Gemini API vía función serverless segura (/api/chat) y respaldado por un motor normativo paraguayo local.",
    containsList: [
      "Ventana protagonista de chat directamente en la portada de Inicio y módulo dedicado de pantalla amplia en 'Asistente IA'.",
      "Consultas rápidas sugeridas sobre honorarios, despido injustificado, títulos ejecutivos, jornal vigente y asistencia alimenticia.",
      "Botones automáticos de Verificación Oficial debajo de cada respuesta para cotejar directamente en BACN, Poder Judicial y CSJ."
    ],
    howToUseSteps: [
      "Escribí tu consulta jurídica en el cuadro de texto de Lexia y presioná Enter o 'Consultar a Lexia'.",
      "Usá cualquiera de los chips sugeridos para probar consultas jurídicas instantáneas.",
      "Hacé clic en los enlaces oficiales debajo de la respuesta para abrir el texto legal en BACN, PJ o CSJ."
    ],
    legalBasis: "Constitución Nacional 1992, Códigos Paraguayos y 8 Portales Oficiales"
  },
  {
    id: "calculadoras_pdf",
    number: "03",
    title: "Calculadoras en Vivo, Pestañas e Informes PDF",
    category: "Calculadoras y PDF",
    routeHint: "Inicio (Calculadora en Vivo) y Calculadoras y PDF",
    targetView: "calculadoras",
    meaning: "Calculadoras jurídicas de precisión en Guaraníes con actualización matemática instantánea mientras escribís, historial persistente y generación de informe formal A4 imprimible como PDF.",
    containsList: [
      "Calculadora rápida en vivo integrada en Inicio (con cambio directo entre Ley 1376/88 y Ley 213/93).",
      "Módulo completo con 4 pestañas: Honorarios (Ley 1376/88), Liquidación Laboral (Ley 213/93), Intereses/Multas MTESS e Historial Guardado.",
      "Valores oficiales actualizados: Jornal mínimo vigente Gs. 117.077 (Res. MTESS N° 670/2026) y salario mínimo base Gs. 3.512.310.",
      "Botón 'Informe PDF' que genera un documento A4 formal con membrete www.lexiapy.com listo para guardar como PDF o imprimir."
    ],
    howToUseSteps: [
      "Ingresá el monto o salario mensual en Guaraníes y seleccioná la instancia judicial o causal de egreso.",
      "Observá el desglose completo por artículo (preaviso, indemnización, aguinaldo, vacaciones o rangos 5%-20%).",
      "Tocá 'Guardar en Historial' o 'Exportar Informe PDF' para generar el dictamen documental."
    ],
    legalBasis: "Ley N° 1376/88, Ley N° 213/93 y Res. MTESS N° 670/2026"
  },
  {
    id: "tablero_expedientes",
    number: "04",
    title: "Tablero de Casos, Expedientes, Detalle y Registro",
    category: "Gestión de Casos",
    routeHint: "Tablero, Expedientes, Detalle y Nuevo Caso",
    targetView: "dashboard",
    meaning: "CRM judicial completo en navegador para administrar causas, plazos perentorios, documentos, tareas pendientes y dictámenes de estrategia procesal.",
    containsList: [
      "Tablero de Casos: KPIs en vivo de expedientes activos, riesgo alto, audiencias pendientes y gráfico por fuero.",
      "Lista de Expedientes: Buscador por carátula/número/juzgado más filtros por fuero y riesgo.",
      "Nuevo Caso: Formulario validado para incorporar nuevos expedientes judiciales al instante.",
      "Detalle del Caso: Gestión de documentos, tareas marcables, cambio de estado procesal y dictamen procesal con Lexia IA."
    ],
    howToUseSteps: [
      "Cambiá la Vista de Trabajo a 'Profesional' en el menú lateral para habilitar el entorno CRM.",
      "Entrá a Tablero o Expedientes para revisar alertas urgentes o creá una causa nueva en 'Registrar Nuevo Caso'.",
      "Hacé clic en cualquier expediente para abrir su ficha detallada y sumar documentos o tareas."
    ],
    legalBasis: "Código Procesal Civil (Ley 1337/88) y Código de Organización Judicial"
  },
  {
    id: "vigilancia_csj",
    number: "05",
    title: "Vigilancia de Expedientes CSJ & Análisis IA",
    category: "Legislación y CSJ",
    routeHint: "Vigilancia CSJ",
    targetView: "vigilancia",
    meaning: "Herramienta de monitoreo y análisis procesal para evaluar causas tramitadas ante la Corte Suprema de Justicia y juzgados paraguayos.",
    containsList: [
      "Analizador en tiempo real por número de expediente, fuero y consulta procesal específica.",
      "Listado de expedientes vigilados con días restantes para vencimiento de plazos perentorios.",
      "Accesos directos a Gestión CSJ, Portal CSJ, Judisoft Login y Tasas / Ingresos Judiciales."
    ],
    howToUseSteps: [
      "Ingresá un número/año de expediente (ej. 145/2025) y el fuero correspondiente en el analizador.",
      "Presioná 'Analizar Estado Procesal' para recibir el diagnóstico de plazos en días hábiles.",
      "Abrí Gestión CSJ o Judisoft Login desde los botones oficiales para contrastar el movimiento real."
    ],
    legalBasis: "Arts. 147, 172 y 451 C.P.C. • Acordadas CSJ Paraguay"
  },
  {
    id: "base_legal_jurisprudencia",
    number: "06",
    title: "Base de Leyes, Jurisprudencia y 8 Portales Oficiales",
    category: "Legislación y CSJ",
    routeHint: "Legislación y Jurisprudencia",
    targetView: "jurisprudencia",
    meaning: "Biblioteca jurídica paraguaya conectada directamente a las 8 fuentes primarias oficiales de legislación y jurisprudencia del Estado.",
    containsList: [
      "10 cuerpos normativos esenciales resumidos con sus artículos clave (CN 1992, 1376/88, 213/93, 1337/88, 1183/85, 1680/01, 5777/16, 1334/98, 7593/25, MTESS 670/2026).",
      "Buscador interactivo de legislación y sintetizador de criterios jurisprudenciales de la CSJ asistido por Lexia IA.",
      "Tarjetas directas a los 8 Portales Oficiales: BACN, Poder Judicial, CSJ Gestión, Portal CSJ, Login Judisoft, Ingresos Judiciales, Jurisprudencia CSJ y Legislación CSJ."
    ],
    howToUseSteps: [
      "Filtrá por categoría o escribí un número de ley en el buscador.",
      "Hacé clic en 'Explicar con Lexia IA' en cualquier norma para obtener aplicación práctica.",
      "Abrí cualquiera de los 8 portales oficiales en una pestaña nueva para verificar el texto vigente."
    ],
    legalBasis: "BACN (bacn.gov.py), Poder Judicial (pj.gov.py) y CSJ (csj.gov.py)"
  },
  {
    id: "calendario_contactos_reportes",
    number: "07",
    title: "Calendario Judicial, Contactos y Reportes",
    category: "Gestión de Casos",
    routeHint: "Agenda, Contactos, Reportes y Configuración",
    targetView: "calendario",
    meaning: "Módulos operativos para controlar audiencias y plazos, organizar el directorio judicial, generar gráficos estadísticos y exportar respaldo.",
    containsList: [
      "Calendario Judicial: Alta de audiencias y vencimientos, filtro por estado y marcado de cumplimiento.",
      "Directorio de Contactos: Fichas de clientes, juzgados, fiscalías y corresponsales filtrables al instante.",
      "Reportes Estadísticos: Gráficos SVG en vivo por fuero y riesgo + Reporte Ejecutivo imprimible a PDF.",
      "Configuración: Datos de matrícula CSJ, tema visual, perfil y exportación/importación JSON."
    ],
    howToUseSteps: [
      "Agregá audiencias o vencimientos desde Calendario y márcalos al completarlos.",
      "Administrá tu red de juzgados y clientes en Contactos.",
      "Descargá tu copia de seguridad JSON periódicamente desde Configuración."
    ],
    legalBasis: "Gestión Profesional del Estudio • www.lexiapy.com"
  },
  {
    id: "facultades_y_modulos_estudio",
    number: "08",
    title: "Documentos, Lexia Live y Herramientas Avanzadas",
    category: "Módulos Estudio",
    routeHint: "Documentos, Gestión, Lexia Live y Avanzadas",
    targetView: "documentos",
    meaning: "Suite complementaria con redactor contractual, cronómetro CRM facturable, asistente de audiencias en vivo, compliance MTESS y privacidad digital.",
    containsList: [
      "Documentos: Plantillas guiadas paraguayas + Generador de Contratos con cláusulas seleccionables y exportación PDF.",
      "Gestión Profesional: Cronómetro de horas facturables en tiempo real con registro por cliente.",
      "Lexia Live: Control de tiempo de audiencia, dictado por voz (si el navegador lo soporta), minuta y análisis IA.",
      "Herramientas Avanzadas: Compliance MTESS Dec. 1989/24, Anonimización Local Ley 7593/25, Juicios Ejecutivos Art. 439 CPC y E-Discovery."
    ],
    howToUseSteps: [
      "En Documentos, combiná cláusulas obligatorias y opcionales para ensamblar e imprimir contratos.",
      "En Herramientas Avanzadas -> Privacidad, anonimizá cédulas y RUCs antes de copiar texto a cualquier IA.",
      "En Compliance MTESS, tildá los requisitos cumplidos para calcular el riesgo real en jornales."
    ],
    legalBasis: "Ley 1183/85, Ley 1334/98, Dec. 1989/24 y Ley 7593/25"
  },
  {
    id: "lexiaprompt_manual",
    number: "09",
    title: "LexiaPrompt — Generador de Prompts Jurídicos PY",
    category: "Inicio e IA",
    routeHint: "LexiaPrompt",
    targetView: "lexiaprompt",
    meaning: "Ingeniería de prompts jurídicos profesionales para Paraguay. No redacta documentos definitivos por sí solo, sino instrucciones estructuradas, verificables y anti-alucinación para usar en Gemini, ChatGPT o Claude.",
    containsList: [
      "Generador en 4 pasos: 7 Áreas del Derecho, 14 Plantillas Especializadas, Datos Obligatorios del Caso y Prompt Verificable.",
      "Biblioteca de 14 plantillas filtrable por área con vista previa y carga directa al asistente.",
      "Mis Prompts Guardados por usuario con edición, búsqueda, copia instantánea y eliminación.",
      "8 Fuentes Oficiales de verificación, Guía Ética (Qué NO y Qué SÍ hacer), 4 Reglas de Oro y Consejo del Día."
    ],
    howToUseSteps: [
      "Entrá a LexiaPrompt y hacé clic en 'Crear Mi Primer Prompt' o 'Ver Plantillas'.",
      "Completá el asistente de 4 pasos respetando todos los campos obligatorios.",
      "Copiá el prompt generado (verás el aviso 'Prompt copiado') o guardalo en tu biblioteca personal."
    ],
    legalBasis: "BACN, Poder Judicial y CSJ Paraguay • Supervisión Humana Primero"
  }
];

export const NAV_ITEMS = [
  { group: "PLATAFORMA", id: "inicio", icon: "⌂", label: "Inicio", proOnly: false },
  { group: "PLATAFORMA", id: "asistente", icon: "✦", label: "Asistente Lexia IA", proOnly: false },
  { group: "PLATAFORMA", id: "lexiaprompt", icon: "⚡", label: "LexiaPrompt PY", proOnly: false },
  { group: "PLATAFORMA", id: "calculadoras", icon: "∑", label: "Calculadoras y PDF", proOnly: false },
  { group: "PLATAFORMA", id: "documentos", icon: "▤", label: "Documentos y Contratos", proOnly: false },
  { group: "PLATAFORMA", id: "jurisprudencia", icon: "§", label: "Legislación y Jurisprudencia", proOnly: false },

  { group: "ENTORNO PROFESIONAL", id: "dashboard", icon: "◫", label: "Tablero de Casos", proOnly: true },
  { group: "ENTORNO PROFESIONAL", id: "expedientes", icon: "▣", label: "Lista de Expedientes", proOnly: true },
  { group: "ENTORNO PROFESIONAL", id: "nuevo-caso", icon: "＋", label: "Registrar Nuevo Caso", proOnly: true },
  { group: "ENTORNO PROFESIONAL", id: "vigilancia", icon: "⚖", label: "Vigilancia CSJ", proOnly: true },
  { group: "ENTORNO PROFESIONAL", id: "calendario", icon: "◷", label: "Calendario Judicial", proOnly: true },
  { group: "ENTORNO PROFESIONAL", id: "contactos", icon: "⚇", label: "Directorio de Contactos", proOnly: true },
  { group: "ENTORNO PROFESIONAL", id: "reportes", icon: "▥", label: "Reportes y Métricas", proOnly: true },
  { group: "ENTORNO PROFESIONAL", id: "gestion", icon: "◪", label: "Gestión Profesional CRM", proOnly: true },
  { group: "ENTORNO PROFESIONAL", id: "lexia-live", icon: "◉", label: "Lexia Live Audiencias", proOnly: true },
  { group: "ENTORNO PROFESIONAL", id: "avanzadas", icon: "⌘", label: "Herramientas Avanzadas", proOnly: true },

  { group: "RECURSOS", id: "manual", icon: "☰", label: "Manual de Funciones", proOnly: false },
  { group: "RECURSOS", id: "academia", icon: "▱", label: "Academia Jurídica", proOnly: false },
  { group: "RECURSOS", id: "marketplace", icon: "◇", label: "Marketplace", proOnly: true },
  { group: "RECURSOS", id: "planes", icon: "◈", label: "Planes LEX IA", proOnly: false },
  { group: "RECURSOS", id: "contacto", icon: "✉", label: "Contacto Institucional", proOnly: false },
  { group: "RECURSOS", id: "configuracion", icon: "⚙", label: "Configuración", proOnly: false }
];

export const MODULE_DIRECTORY = [
  { id: "asistente", icon: "✦", title: "Asistente Lexia IA", desc: "Consultas jurídicas en tiempo real ancladas a leyes paraguayas y fuentes oficiales.", proOnly: false },
  { id: "lexiaprompt", icon: "⚡", title: "LexiaPrompt PY", desc: "Generador en 4 pasos de prompts verificables y anti-alucinación para 7 áreas del derecho.", proOnly: false },
  { id: "calculadoras", icon: "∑", title: "Calculadoras y PDF", desc: "Honorarios Ley 1376/88, Liquidación Laboral Ley 213/93, historial y PDF A4.", proOnly: false },
  { id: "documentos", icon: "▤", title: "Documentos y Contratos", desc: "Plantillas guiadas y redactor de contratos paraguayos con exportación.", proOnly: false },
  { id: "jurisprudencia", icon: "§", title: "Legislación y Jurisprudencia", desc: "Corpus normativo paraguayo, análisis de fallos CSJ y los 8 portales oficiales.", proOnly: false },
  { id: "manual", icon: "☰", title: "Manual de Funciones", desc: "Guía interactiva de 9 capítulos con significado y uso paso a paso de toda la web.", proOnly: false },
  { id: "dashboard", icon: "◫", title: "Tablero de Casos", desc: "KPIs en vivo, vencimientos críticos y distribución por fuero judicial.", proOnly: true },
  { id: "expedientes", icon: "▣", title: "Expedientes y Vigilancia CSJ", desc: "Gestión integral de causas, documentos, tareas y monitoreo procesal.", proOnly: true },
  { id: "calendario", icon: "◷", title: "Calendario, Contactos y Reportes", desc: "Agenda judicial, directorio de juzgados/clientes y reportes gráficos.", proOnly: true },
  { id: "gestion", icon: "◪", title: "Gestión CRM & Time-Tracking", desc: "Cronómetro de honorarios por hora en Guaraníes y registro de sesiones.", proOnly: true },
  { id: "lexia-live", icon: "◉", title: "Lexia Live Audiencias", desc: "Temporizador de alegatos, minuta en vivo y evaluación estratégica IA.", proOnly: true },
  { id: "avanzadas", icon: "⌘", title: "Suite Avanzada & Ley 7593/25", desc: "Anonimización local, Compliance MTESS Dec. 1989/24, Ejecutivos y E-Discovery.", proOnly: true },
  { id: "academia", icon: "▱", title: "Academia Jurídica", desc: "Lecciones clave y evaluación práctica sobre plazos procesales y laborales.", proOnly: false },
  { id: "planes", icon: "◈", title: "Planes y Servicios", desc: "Opciones de acceso para ciudadanía, abogados independientes y estudios.", proOnly: false }
];

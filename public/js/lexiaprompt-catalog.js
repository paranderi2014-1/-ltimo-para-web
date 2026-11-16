/**
 * Catálogo y Motor de LexiaPrompt — Prompts Jurídicos Profesionales para Paraguay
 * 7 Áreas del Derecho · 14 Plantillas Profesionales · 8 Fuentes Oficiales Obligatorias
 */

export const OFFICIAL_PORTAL_SOURCES = [
  {
    id: "bacn",
    title: "Leyes Paraguayas - BACN",
    shortName: "BACN Leyes",
    description: "Biblioteca y Archivo Central del Congreso Nacional de Paraguay.",
    url: "https://www.bacn.gov.py/leyes-paraguayas",
    category: "Legislación"
  },
  {
    id: "pj",
    title: "Poder Judicial",
    shortName: "Poder Judicial",
    description: "Portal institucional oficial de la República del Paraguay.",
    url: "https://www.pj.gov.py/",
    category: "Institucional"
  },
  {
    id: "csj_gestion",
    title: "CSJ Gestión",
    shortName: "Gestión CSJ",
    description: "Sistema de consulta de causas y gestión de despachos judiciales.",
    url: "https://www.csj.gov.py/gestion/",
    category: "Expedientes"
  },
  {
    id: "csj_portal",
    title: "CSJ Portal",
    shortName: "Portal CSJ",
    description: "Portal principal de la Corte Suprema de Justicia de Paraguay.",
    url: "https://www.csj.gov.py/portal",
    category: "Institucional"
  },
  {
    id: "csj_login",
    title: "CSJ Aplicaciones - Login",
    shortName: "Login CSJ",
    description: "Acceso autenticado al expediente judicial electrónico (Judisoft).",
    url: "https://apps.csj.gov.py/login",
    category: "Trámites"
  },
  {
    id: "csj_ingresos",
    title: "CSJ Ingresos Judiciales",
    shortName: "Tasas CSJ",
    description: "Liquidación y pago electrónico de tasas judiciales.",
    url: "https://apps.csj.gov.py/ingresos-judiciales",
    category: "Tasas"
  },
  {
    id: "csj_jurisprudencia",
    title: "CSJ Jurisprudencia",
    shortName: "Jurisprudencia CSJ",
    description: "Buscador oficial de Acuerdos y Sentencias de la CSJ.",
    url: "https://www.csj.gov.py/jurisprudencia/",
    category: "Jurisprudencia"
  },
  {
    id: "csj_legislacion",
    title: "CSJ Legislación",
    shortName: "Digesto CSJ",
    description: "Acordadas, resoluciones y digesto normativo vigente.",
    url: "https://www.csj.gov.py/legislacion/",
    category: "Legislación"
  }
];

export const sourceById = (id) => OFFICIAL_PORTAL_SOURCES.find((s) => s.id === id) || OFFICIAL_PORTAL_SOURCES[0];

export const MANDATORY_REMINDER_LINE =
  "Verificar toda cita con fuentes oficiales antes de su uso profesional. La IA es un asistente de apoyo, no sustituye el criterio del abogado.";

export const FINAL_WARNING_LINE = "Verificar antes de usar en un procedimiento legal.";

export const PROFESSIONAL_ROLES = [
  "Abogado litigante",
  "Abogado asesor / corporativo",
  "Defensor",
  "Fiscal",
  "Magistrado / Juez"
];

export const GOLDEN_RULES = [
  { number: 1, title: "Sé específico", description: "Incluye jurisdicción, normativa aplicable y hechos relevantes." },
  { number: 2, title: "Define el rol", description: "Especifica si actúas como juez, fiscal, defensor o abogado." },
  { number: 3, title: "Exige fuentes", description: "Pide citas verificables y advierte contra la invención." },
  { number: 4, title: "Verifica siempre", description: "Contrasta toda respuesta con fuentes oficiales de Paraguay." }
];

export const DAILY_TIPS = [
  "Especifica el rol profesional (magistrado, fiscal, defensor, abogado litigante) para respuestas más precisas.",
  "Cuando no recuerdes el artículo exacto del Código Civil o C.P.C., indica que la IA debe señalar la necesidad de verificar en BACN y CSJ Legislación.",
  "Incluye siempre montos en Guaraníes (Gs.), plazos en días hábiles o corridos y la circunscripción judicial correspondiente.",
  "Solicita explícitamente una tabla de riesgos procesales o vacíos probatorios al final de cada instrucción para revisar con criterio humano.",
  "Nunca ingreses nombres completos ni números de C.I. o RUC reales en IAs públicas; usa iniciales o la herramienta de Anonimización Ley 7593/25."
];

export const ETHICAL_DO_NOT_LIST = [
  "Inventar jurisprudencia, leyes o citas falsas.",
  "Presentar contenido de IA como trabajo propio sin revisión.",
  "Redactar sentencias o contratos sin revisión humana.",
  "Confiar ciegamente sin verificar fuentes.",
  "Tomar decisiones judiciales autónomas con IA.",
  "Delegar completamente el razonamiento jurídico.",
  "Usar IA para sustituir dictámenes periciales.",
  "Usar sistemas opacos sin informar a las partes."
];

export const ETHICAL_DO_LIST = [
  "Verificar toda cita con fuentes oficiales.",
  "Revisar el contenido antes de presentarlo.",
  "Contrastar con BACN y CSJ.",
  "Mantener supervisión humana en todo momento.",
  "Asegurar que la decisión final sea humana.",
  "Responsabilizarte por el contenido generado.",
  "Documentar el uso de IA cuando corresponda.",
  "Proteger confidencialidad y datos personales.",
  "Mantener transparencia."
];

export const LEXIAPROMPT_AREAS = [
  { id: "civil", displayName: "Civil", primarySourceId: "bacn", secondarySourceId: "csj_legislacion" },
  { id: "penal", displayName: "Penal", primarySourceId: "bacn", secondarySourceId: "csj_gestion" },
  { id: "laboral", displayName: "Laboral", primarySourceId: "bacn", secondarySourceId: "pj" },
  { id: "comercial", displayName: "Comercial", primarySourceId: "bacn", secondarySourceId: "csj_jurisprudencia" },
  { id: "administrativo", displayName: "Administrativo", primarySourceId: "csj_legislacion", secondarySourceId: "bacn" },
  { id: "constitucional", displayName: "Constitucional", primarySourceId: "csj_jurisprudencia", secondarySourceId: "bacn" },
  { id: "ninez", displayName: "Niñez y Adolescencia", primarySourceId: "bacn", secondarySourceId: "csj_portal" }
];

export const LEXIAPROMPT_TEMPLATES = [
  // CIVIL (2)
  {
    id: "civil_contrato_alquiler",
    areaId: "civil",
    title: "Contrato de Alquiler",
    shortDescription: "Genera una instrucción precisa para estructurar y revisar cláusulas de locación de inmuebles conforme al Código Civil Paraguayo.",
    tags: ["Locación", "Código Civil", "Inmuebles"],
    specialtyFocus: "derecho contractual y locación de inmuebles",
    concreteTask: "Estructurar un proyecto técnico de cláusulas de contrato de locación civil/comercial en Paraguay e identificar riesgos legales y garantías exigibles, para revisión del abogado.",
    legalContextHint: "República del Paraguay — Código Civil Paraguayo (Ley N° 1183/85, régimen de locación de cosas) y Ley Procesal Civil para desalojo en caso de incumplimiento.",
    requiredStructure: [
      "Identificación de las partes y capacidad legal (sin datos inventados).",
      "Objeto del contrato, ubicación y destino permitido del inmueble.",
      "Plazo contractual y reglas de prórroga o rescisión anticipada.",
      "Precio del canon en Guaraníes, fecha y modalidad de pago, e IVA si correspondiere.",
      "Depósito de garantía, condiciones de devolución e inventario de entrega.",
      "Obligaciones de conservación, reparaciones, impuestos y servicios públicos.",
      "Mora automática, cláusula penal y jurisdicción ordinaria competente en Paraguay.",
      "Checklist final de verificación documental (título de propiedad, C.I., poderes)."
    ],
    outputFormat: "Borrador estructurado por cláusulas numeradas + tabla de riesgos contractuales para validación del profesional.",
    includesSummary: [
      "Rol técnico civilista en Paraguay",
      "8 datos patrimoniales y contractuales del caso",
      "Cláusula anti-invención normativa",
      "Anclaje directo a BACN y CSJ Legislación"
    ],
    fields: [
      { key: "tipo_inmueble", label: "Tipo de inmueble", placeholder: "Ej. Casa habitación / Local comercial / Departamento", required: true, multiline: false },
      { key: "datos_arrendador", label: "Datos del arrendador (iniciales o rol)", placeholder: "Ej. A.R., persona física, domiciliado en Asunción", required: true, multiline: false },
      { key: "datos_arrendatario", label: "Datos del arrendatario", placeholder: "Ej. M.G., persona física/jurídica, domiciliado en Lambaré", required: true, multiline: false },
      { key: "monto_alquiler_gs", label: "Monto del alquiler en Guaraníes (Gs.)", placeholder: "Ej. Gs. 3.500.000 mensuales", required: true, multiline: false },
      { key: "duracion_contrato", label: "Duración del contrato", placeholder: "Ej. 12 meses / 24 meses", required: true, multiline: false },
      { key: "ubicacion_inmueble", label: "Ubicación del inmueble", placeholder: "Ej. Barrio Villa Morra, Asunción", required: true, multiline: false },
      { key: "deposito_garantia", label: "Depósito de garantía", placeholder: "Ej. 1 mes equivalente a Gs. 3.500.000", required: true, multiline: false },
      { key: "uso_destinado", label: "Uso destinado", placeholder: "Ej. Vivienda familiar / Oficina comercial", required: true, multiline: false }
    ]
  },
  {
    id: "civil_analisis_contrato",
    areaId: "civil",
    title: "Análisis de Contrato",
    shortDescription: "Instrucción técnica para auditar cláusulas abusivas, nulidades, mora y riesgos procesales en contratos civiles paraguayos.",
    tags: ["Auditoría", "Cláusulas", "Riesgos"],
    specialtyFocus: "derecho de las obligaciones y análisis contractual",
    concreteTask: "Analizar un contrato civil bajo el ordenamiento jurídico paraguayo, detectar cláusulas abusivas o ambiguas, evaluar riesgos patrimoniales y proponer mejoras de redacción.",
    legalContextHint: "República del Paraguay — Principio de autonomía de la voluntad y fuerza obligatoria de los contratos según Código Civil Paraguayo.",
    requiredStructure: [
      "Resumen ejecutivo del objeto contractual y posición de nuestro representado.",
      "Matriz de riesgos (Alto, Medio, Bajo) por cada cláusula crítica.",
      "Verificación de equilibrio contractual, mora, intereses y cláusula penal.",
      "Observaciones sobre competencia territorial, arbitraje o vía ejecutiva.",
      "Propuesta de redacción alternativa por cláusula observada."
    ],
    outputFormat: "Memorando jurídico con tabla comparativa (Cláusula / Riesgo / Sugerencia técnica) + checklist de verificación.",
    includesSummary: [
      "Evaluación de riesgos y nulidades civiles",
      "Matriz comparativa de cláusulas",
      "Exigencia de citas verificables en BACN"
    ],
    fields: [
      { key: "tipo_contrato", label: "Tipo de contrato a analizar", placeholder: "Ej. Compraventa / Locación de servicios / Mutuo", required: true, multiline: false },
      { key: "parte_representada", label: "Parte representada y objetivo", placeholder: "Ej. Comprador / Acreedor / Prestador", required: true, multiline: false },
      { key: "cuantia_gs", label: "Cuantía o monto involucrado (Gs.)", placeholder: "Ej. Gs. 120.000.000", required: true, multiline: false },
      { key: "clausulas_criticas", label: "Cláusulas o puntos conflictivos", placeholder: "Ej. Penalidad por retraso, rescisión unilateral, garantía", required: true, multiline: true },
      { key: "jurisdiccion_pactada", label: "Circunscripción o jurisdicción pactada", placeholder: "Ej. Tribunales de Capital (Asunción)", required: true, multiline: false }
    ]
  },

  // PENAL (2)
  {
    id: "penal_denuncia",
    areaId: "penal",
    title: "Denuncia Penal",
    shortDescription: "Genera una instrucción rigurosa para estructurar el relato fáctico, tipificación preliminar y diligencias ante el Ministerio Público.",
    tags: ["Ministerio Público", "Código Penal", "Denuncia"],
    specialtyFocus: "derecho penal y procesal penal paraguayo",
    concreteTask: "Asistir en la estructuración técnica de una noticia criminis o denuncia penal conforme a los requisitos del Código Procesal Penal de Paraguay, identificando elementos probatorios a ofrecer.",
    legalContextHint: "República del Paraguay — Código Penal y Código Procesal Penal vigentes ante el Ministerio Público.",
    requiredStructure: [
      "Identificación de calidad procesal del denunciante o víctima.",
      "Relación circunstanciada de los hechos (tiempo, modo y lugar).",
      "Análisis preliminar de eventuales tipos penales (verificando en fuente oficial).",
      "Individualización de presuntos autores/partícipes conocidos o por determinar.",
      "Nómina de evidencias documentales, testimoniales o periciales a solicitar.",
      "Medidas cautelares o urgentes de preservación de pruebas."
    ],
    outputFormat: "Esquema ordenado de escrito de denuncia penal + tabla de evidencias y diligencias urgentes.",
    includesSummary: [
      "Estructura procesal penal del Paraguay",
      "Control de no invención de tipos penales",
      "Anclaje a BACN y CSJ Gestión"
    ],
    fields: [
      { key: "fiscalia_circunscripcion", label: "Fiscalía / Circunscripción judicial", placeholder: "Ej. Fiscalía Barrial N° 3 / Asunción", required: true, multiline: false },
      { key: "tipo_hecho", label: "Naturaleza del hecho denunciado", placeholder: "Ej. Presunta estafa / Apropiación / Lesión de confianza", required: true, multiline: false },
      { key: "fecha_lugar", label: "Fecha y lugar aproximado de los hechos", placeholder: "Ej. 10/10/2026, Asunción", required: true, multiline: false },
      { key: "relato_hechos", label: "Síntesis objetiva de los hechos", placeholder: "Describí cronológicamente lo sucedido sin datos confidenciales reales", required: true, multiline: true },
      { key: "evidencias_disponibles", label: "Evidencias o elementos disponibles", placeholder: "Ej. Comprobantes de transferencia, mensajes, testigos", required: true, multiline: true }
    ]
  },
  {
    id: "penal_defensa",
    areaId: "penal",
    title: "Defensa Penal",
    shortDescription: "Prompt para diseñar teoría del caso defensiva, control de plazos procesales, nulidades y medidas sustitutivas.",
    tags: ["Teoría del Caso", "Garantías", "Defensa"],
    specialtyFocus: "litigación penal estratégica y garantías constitucionales",
    concreteTask: "Elaborar una matriz estratégica de defensa técnica en sede penal paraguaya: análisis de imputación, garantías del debido proceso, teoría del caso y salidas procesales.",
    legalContextHint: "República del Paraguay — Constitución Nacional (garantías procesales), Código Penal y Código Procesal Penal.",
    requiredStructure: [
      "Análisis fáctico y jurídico del acta de imputación o acusación.",
      "Control de prescripción, extinción de la acción y plazos de etapa preparatoria.",
      "Evaluación de medidas cautelares y alternativas/sustitutivas a la prisión.",
      "Debilidades probatorias de la teoría acusatoria y nulidades absolutas/relativas.",
      "Plan de pruebas de descargo y testigos."
    ],
    outputFormat: "Memorando estratégico de defensa técnica + cuadro de hipótesis fácticas, jurídicas y probatorias.",
    includesSummary: [
      "Control de garantías constitucionales",
      "Evaluación de medidas sustitutivas",
      "Verificación obligatoria en CSJ y BACN"
    ],
    fields: [
      { key: "etapa_procesal", label: "Etapa procesal actual", placeholder: "Ej. Audiencia de imposición de medidas / Etapa preparatoria", required: true, multiline: false },
      { key: "hecho_imputado", label: "Calificación provisoria o hecho atribuido", placeholder: "Ej. Supuesto incumplimiento / Lesión / Otro", required: true, multiline: false },
      { key: "circunstancias_defensa", label: "Puntos clave o coartada defensiva", placeholder: "Describí inconsistencias o elementos favorables", required: true, multiline: true },
      { key: "situacion_libertad", label: "Situación de libertad y arraigo", placeholder: "Ej. En libertad ambulatoria con arraigo acreditado", required: true, multiline: false }
    ]
  },

  // LABORAL (2)
  {
    id: "laboral_demanda",
    areaId: "laboral",
    title: "Demanda Laboral",
    shortDescription: "Instrucción para estructurar demanda por cobro de guaraníes laborales e indemnizaciones conforme al Código del Trabajo.",
    tags: ["Ley 213/93", "Despido", "Rubros"],
    specialtyFocus: "derecho laboral y procesal del trabajo en Paraguay",
    concreteTask: "Organizar la estructura procesal de una demanda laboral ante el Juzgado de Primera Instancia en lo Laboral, verificando rubros reclamables, carga probatoria y prescripción.",
    legalContextHint: "República del Paraguay — Código del Trabajo (Ley N° 213/93) y Código Procesal del Trabajo.",
    requiredStructure: [
      "Objeto de la demanda y determinación de competencia laboral.",
      "Relación cronológica del vínculo (fecha de ingreso, cargo, salario, causal de término).",
      "Detalle conceptual de rubros reclamables (preaviso, indemnización, aguinaldo, vacaciones).",
      "Análisis de carga de la prueba del despido o retiro justificado.",
      "Ofrecimiento de pruebas (instrumental, testifical, absolución de posiciones, pericial contable).",
      "Alertas de prescripción laboral a verificar por el abogado."
    ],
    outputFormat: "Esquema técnico de demanda laboral + tabla de rubros y checklist probatorio.",
    includesSummary: [
      "Enfoque Ley N° 213/93 y C.P.T.",
      "Control de rubros sin inventar valores",
      "Verificación en BACN y Poder Judicial"
    ],
    fields: [
      { key: "trabajador_iniciales", label: "Trabajador (iniciales o rol)", placeholder: "Ej. J.P., ex-cajero administrativo", required: true, multiline: false },
      { key: "empleador_tipo", label: "Empleador (razón genérica o rubro)", placeholder: "Ej. Empresa comercial S.A.", required: true, multiline: false },
      { key: "antiguedad", label: "Fecha de ingreso y antigüedad", placeholder: "Ej. Ingreso 01/03/2022, 4 años", required: true, multiline: false },
      { key: "salario_gs", label: "Salario mensual percibido (Gs.)", placeholder: "Ej. Gs. 3.512.310", required: true, multiline: false },
      { key: "causal_termino", label: "Causal de terminación invocada", placeholder: "Ej. Despido injustificado verbal / Retiro justificado", required: true, multiline: false }
    ]
  },
  {
    id: "laboral_contrato_trabajo",
    areaId: "laboral",
    title: "Contrato de Trabajo",
    shortDescription: "Prompt para estructurar un contrato individual de trabajo ajustado a la jornada, remuneración e IPS en Paraguay.",
    tags: ["Contrato", "MTESS", "IPS"],
    specialtyFocus: "contratación laboral y cumplimiento normativo MTESS",
    concreteTask: "Diseñar el esquema de cláusulas de un contrato individual de trabajo en Paraguay cumpliendo normas sobre jornada ordinaria, período de prueba, remuneración e inscripción ante IPS/MTESS.",
    legalContextHint: "República del Paraguay — Código del Trabajo (Ley N° 213/93) y normativa administrativa laboral vigente.",
    requiredStructure: [
      "Comparecencia e individualización de empleador y trabajador.",
      "Cargo, funciones específicas y lugar de prestación de servicios.",
      "Modalidad (tiempo indefinido o plazo determinado justificado) y período de prueba.",
      "Jornada diaria/semanal, descansos y regulación de horas extraordinarias.",
      "Salario en Guaraníes, periodicidad de pago y prohibición de descuentos ilegales.",
      "Obligaciones de confidencialidad, seguridad ocupacional y seguridad social (IPS)."
    ],
    outputFormat: "Guía estructurada de cláusulas laborales + lista de verificación de cumplimiento ante MTESS e IPS.",
    includesSummary: [
      "Jornada, salario y período de prueba PY",
      "Checklist de cumplimiento MTESS/IPS",
      "Anclaje oficial a BACN y PJ"
    ],
    fields: [
      { key: "cargo_funciones", label: "Cargo y funciones del trabajador", placeholder: "Ej. Analista contable administrativo", required: true, multiline: false },
      { key: "modalidad_plazo", label: "Modalidad contractual", placeholder: "Ej. Tiempo indefinido / Plazo fijo 6 meses", required: true, multiline: false },
      { key: "salario_acordado_gs", label: "Remuneración mensual en Guaraníes", placeholder: "Ej. Gs. 4.200.000", required: true, multiline: false },
      { key: "horario_jornada", label: "Horario y jornada laboral", placeholder: "Ej. Lunes a viernes 08:00 a 17:00, sábado 08:00 a 12:00", required: true, multiline: false },
      { key: "lugar_trabajo", label: "Lugar de prestación de servicios", placeholder: "Ej. Sede Central, San Lorenzo", required: true, multiline: false }
    ]
  },

  // COMERCIAL (2)
  {
    id: "comercial_constitucion_sociedad",
    areaId: "comercial",
    title: "Constitución de Sociedad",
    shortDescription: "Instrucción para planificar estatutos, aportes de capital, administración y trámites registrales societarios en Paraguay.",
    tags: ["S.A. / S.R.L. / EAS", "Estatutos", "Societario"],
    specialtyFocus: "derecho societario y corporativo paraguayo",
    concreteTask: "Elaborar una guía jurídica estructurada para la constitución de una sociedad comercial en Paraguay (estatutos esenciales, órganos de gobierno, quórum y pasos ante Abogacía del Tesoro / Registros Públicos).",
    legalContextHint: "República del Paraguay — Código Civil (sociedades), Ley N° 6480/20 (EAS) y normativas registrales/tributarias vigentes.",
    requiredStructure: [
      "Comparativa de tipo societario elegido frente a las necesidades del negocio.",
      "Cláusulas estatutarias obligatorias (denominación, objeto, domicilio, duración).",
      "Estructura de capital social en Guaraníes, integración de aportes y transmisión de cuotas/acciones.",
      "Régimen de administración, representación legal, uso de firma social y sindicatura.",
      "Asambleas, mayorías y resolución de conflictos entre socios.",
      "Hoja de ruta de inscripción (Escritura/SUACE, Abogacía del Tesoro, DNIT/RUC, Municipalidad)."
    ],
    outputFormat: "Informe técnico de estructuración societaria + checklist de cláusulas y trámites.",
    includesSummary: [
      "Estructura societaria paraguaya",
      "Cláusulas de capital y gobierno corporativo",
      "Verificación en BACN y CSJ Jurisprudencia"
    ],
    fields: [
      { key: "tipo_sociedad", label: "Tipo societario proyectado", placeholder: "Ej. S.R.L. / S.A. / EAS", required: true, multiline: false },
      { key: "actividad_objeto", label: "Actividad comercial u objeto social", placeholder: "Ej. Comercialización e importación de insumos médicos", required: true, multiline: false },
      { key: "capital_social_gs", label: "Capital social proyectado (Gs.)", placeholder: "Ej. Gs. 100.000.000", required: true, multiline: false },
      { key: "cantidad_socios", label: "Cantidad de socios y distribución", placeholder: "Ej. 2 socios (50% / 50%)", required: true, multiline: false },
      { key: "administracion_modelo", label: "Administración y firma social", placeholder: "Ej. Gerencia conjunta o indistinta", required: true, multiline: false }
    ]
  },
  {
    id: "comercial_proteccion_consumidor",
    areaId: "comercial",
    title: "Protección al Consumidor",
    shortDescription: "Prompt para estructurar reclamos, descargos o auditoría de contratos de adhesión bajo la Ley 1334/98 y SEDECO.",
    tags: ["SEDECO", "Ley 1334/98", "Consumo"],
    specialtyFocus: "derecho del consumidor y regulación comercial en Paraguay",
    concreteTask: "Analizar un conflicto de consumo en Paraguay, identificar derechos vulnerados o cláusulas abusivas, y estructurar estrategia administrativa ante SEDECO o acción judicial.",
    legalContextHint: "República del Paraguay — Ley N° 1334/98 De Defensa del Consumidor y del Usuario y resoluciones de SEDECO.",
    requiredStructure: [
      "Calificación de la relación de consumo (consumidor final y proveedor).",
      "Análisis del deber de información, garantía legal o nulidad de cláusulas abusivas.",
      "Vías de reclamo: conciliación/procedimiento ante SEDECO vs. vía judicial.",
      "Pruebas documentales necesarias (factura, comprobantes, reclamo previo, publicidad).",
      "Petitorio técnico (restitución, rescisión, cumplimiento forzado o resarcimiento)."
    ],
    outputFormat: "Dictamen jurídico estructurado con checklist probatorio y pasos ante SEDECO.",
    includesSummary: [
      "Marco Ley N° 1334/98 (SEDECO)",
      "Detección de cláusulas abusivas",
      "Anclaje a BACN y CSJ Jurisprudencia"
    ],
    fields: [
      { key: "posicion_caso", label: "Posición procesal", placeholder: "Ej. Consumidor reclamante / Proveedor en descargo", required: true, multiline: false },
      { key: "bien_servicio", label: "Producto o servicio cuestionado", placeholder: "Ej. Servicio de telecomunicaciones / Automóvil 0km", required: true, multiline: false },
      { key: "monto_reclamo_gs", label: "Monto de la operación o perjuicio (Gs.)", placeholder: "Ej. Gs. 8.500.000", required: true, multiline: false },
      { key: "descripcion_incumplimiento", label: "Detalle del problema o cláusula cuestionada", placeholder: "Describí fallas de garantía, cobro indebido o publicidad", required: true, multiline: true }
    ]
  },

  // ADMINISTRATIVO (2)
  {
    id: "admin_recurso",
    areaId: "administrativo",
    title: "Recurso Administrativo",
    shortDescription: "Prompt para analizar actos administrativos, plazos de reconsideración/jerárquico y agotamiento de vía previa al Tribunal de Cuentas.",
    tags: ["Acto Administrativo", "Reconsideración", "Tribunal de Cuentas"],
    specialtyFocus: "derecho administrativo y contencioso-administrativo paraguayo",
    concreteTask: "Examinar la legitimidad de un acto administrativo en Paraguay, evaluar vicios de competencia, motivación o procedimiento, y estructurar un recurso de reconsideración o jerárquico previo a la demanda contencioso-administrativa.",
    legalContextHint: "República del Paraguay — Constitución Nacional, Ley N° 1462/35 (procedimiento contencioso-administrativo), Ley N° 6715/21 (Procedimientos Administrativos) y normativa orgánica del ente emisor.",
    requiredStructure: [
      "Identificación del acto administrativo impugnado y fecha de notificación fehaciente.",
      "Verificación de plazos perentorios de impugnación y agotamiento de vía administrativa.",
      "Análisis de elementos de validez del acto (competencia, objeto, forma, motivación, finalidad).",
      "Fundamentación jurídica de nulidad o anulabilidad.",
      "Solicitud de suspensión de efectos del acto administrativo (si correspondiere).",
      "Reserva expresa de acción ante el Tribunal de Cuentas."
    ],
    outputFormat: "Memorando de estrategia recursiva + esquema de escrito administrativo + tabla de control de plazos.",
    includesSummary: [
      "Control de validez del acto administrativo",
      "Ruta previa al Tribunal de Cuentas",
      "Verificación en CSJ Legislación y BACN"
    ],
    fields: [
      { key: "institucion_emisora", label: "Institución u órgano emisor", placeholder: "Ej. Municipalidad / Ministerio / DNIT / Subsecretaría", required: true, multiline: false },
      { key: "acto_impugnado", label: "Resolución o acto impugnado", placeholder: "Ej. Resolución N° .../2026 de sanción o rechazo", required: true, multiline: false },
      { key: "fecha_notificacion", label: "Fecha de notificación", placeholder: "Ej. 10/11/2026", required: true, multiline: false },
      { key: "vicios_alegados", label: "Vicios o agravios detectados", placeholder: "Ej. Falta de motivación, violación del derecho a la defensa", required: true, multiline: true }
    ]
  },
  {
    id: "admin_licitacion_publica",
    areaId: "administrativo",
    title: "Licitación Pública",
    shortDescription: "Instrucción para revisar pliegos (PBC), impugnaciones, protestas ante DNCP y ejecución contractual estatal.",
    tags: ["DNCP", "Contrataciones", "Ley 7021/22"],
    specialtyFocus: "contrataciones públicas del Paraguay",
    concreteTask: "Evaluar un Pliego de Bases y Condiciones (PBC), una descalificación o una adjudicación en el marco del sistema nacional de contrataciones públicas del Paraguay (DNCP), sugiriendo protestas o consultas.",
    legalContextHint: "República del Paraguay — Ley N° 7021/22 de Suministro y Contrataciones Públicas y reglamentaciones vigentes de la DNCP.",
    requiredStructure: [
      "Identificación del ID de llamado, modalidad de contratación y etapa del proceso.",
      "Revisión de requisitos de admisibilidad, capacidad técnica/financiera y criterios de evaluación.",
      "Detección de cláusulas restrictivas de la competencia o errores en el informe de evaluación.",
      "Análisis de procedencia de consultas al PBC, protesta ante la DNCP o reconsideración.",
      "Cálculo y verificación de garantías (mantenimiento de oferta / fiel cumplimiento)."
    ],
    outputFormat: "Informe técnico de revisión licitatoria + checklist de documentos de oferta/protesta.",
    includesSummary: [
      "Enfoque Ley N° 7021/22 y DNCP",
      "Detección de barreras en el PBC",
      "Anclaje a CSJ Legislación y BACN"
    ],
    fields: [
      { key: "entidad_convocante", label: "Entidad convocante e ID de llamado", placeholder: "Ej. MOPC - ID N° 450123", required: true, multiline: false },
      { key: "objeto_licitacion", label: "Objeto de la contratación", placeholder: "Ej. Provisión de equipos / Obra pública / Consultoría", required: true, multiline: false },
      { key: "etapa_problema", label: "Etapa actual o incidencia", placeholder: "Ej. Evaluación de ofertas / Descalificación / Multa contractual", required: true, multiline: true },
      { key: "monto_oferta_gs", label: "Monto de la oferta o contrato (Gs.)", placeholder: "Ej. Gs. 850.000.000", required: true, multiline: false }
    ]
  },

  // CONSTITUCIONAL (2)
  {
    id: "constitucional_inconstitucionalidad",
    areaId: "constitucional",
    title: "Acción de Inconstitucionalidad",
    shortDescription: "Prompt para fundamentar lesión constitucional, agravio concreto y admisibilidad ante la Sala Constitucional de la CSJ.",
    tags: ["Sala Constitucional", "Art. 132 CN", "CSJ"],
    specialtyFocus: "derecho constitucional y control de constitucionalidad ante la CSJ",
    concreteTask: "Estructurar la argumentación jurídica de una Acción (o Excepción) de Inconstitucionalidad contra normas o resoluciones judiciales en Paraguay, cuidando requisitos estrictos de admisibilidad ante la Sala Constitucional.",
    legalContextHint: "República del Paraguay — Constitución Nacional (1992) y Título del Código Procesal Civil sobre impugnación de inconstitucionalidad ante la CSJ.",
    requiredStructure: [
      "Individualización precisa de la norma, decreto o sentencia definitiva/AI impugnada.",
      "Acreditación de legitimación activa y lesión concreta, actual o inminente.",
      "Análisis de oportunidad procesal y agotamiento de recursos ordinarios (si fuere sentencia).",
      "Confrontación directa entre la norma/acto atacado y los artículos constitucionales vulnerados.",
      "Evaluación de solicitud de suspensión de efectos.",
      "Criterios de admisibilidad de la Sala Constitucional de la CSJ a verificar en fallos oficiales."
    ],
    outputFormat: "Esquema técnico constitucional + cuadro de confrontación normativa (Norma impugnada vs. Art. CN lesionado).",
    includesSummary: [
      "Control de admisibilidad Sala Constitucional",
      "Confrontación con la Constitución 1992",
      "Verificación en CSJ Jurisprudencia y BACN"
    ],
    fields: [
      { key: "objeto_impugnacion", label: "Objeto impugnado (ley, ordenanza o resolución)", placeholder: "Ej. A.I. N° .../2026 del Tribunal de Apelación / Ordenanza", required: true, multiline: false },
      { key: "derechos_vulnerados", label: "Derechos o garantías constitucionales afectados", placeholder: "Ej. Debido proceso, defensa en juicio, igualdad, propiedad", required: true, multiline: false },
      { key: "agravio_concreto", label: "Agravio concreto y arbitrariedad", placeholder: "Explicá cómo causa perjuicio directo y actual al justiciable", required: true, multiline: true },
      { key: "estado_plazo", label: "Fecha de notificación y recursos previos", placeholder: "Ej. Notificado hace 4 días; sin recurso ordinario pendiente", required: true, multiline: false }
    ]
  },
  {
    id: "constitucional_amparo",
    areaId: "constitucional",
    title: "Amparo Constitucional",
    shortDescription: "Instrucción para evaluar urgencia, acto manifiestamente ilegítimo e inexistencia de vías ordinarias según el Art. 134 CN.",
    tags: ["Art. 134 CN", "Urgencia", "Garantías"],
    specialtyFocus: "garantías constitucionales sumarias y amparo en Paraguay",
    concreteTask: "Evaluar la viabilidad y estructurar una Acción de Amparo Constitucional en Paraguay, verificando urgencia extrema, legitimidad del acto u omisión y ausencia de remedio ordinario eficaz.",
    legalContextHint: "República del Paraguay — Constitución Nacional (Art. 134) y regulación procesal del juicio sumario de amparo en el C.P.C.",
    requiredStructure: [
      "Identificación de autoridad pública o particular autor del acto u omisión lesiva.",
      "Demostración de urgencia manifiesta y daño grave o irreparable.",
      "Justificación de insuficiencia o ineficacia de las vías administrativas o judiciales ordinarias.",
      "Plazo de caducidad desde el conocimiento del acto lesivo (a verificar según norma vigente).",
      "Medida cautelar de urgencia (Art. 565 C.P.C. o equivalente vigente a verificar).",
      "Pruebas sumarias inmediatas para acompañar la presentación."
    ],
    outputFormat: "Dictamen de viabilidad de Amparo + guía paso a paso del escrito sumario + checklist de urgencia.",
    includesSummary: [
      "Presupuestos del Art. 134 CN",
      "Análisis de urgencia y vía ordinaria",
      "Anclaje a CSJ Jurisprudencia y BACN"
    ],
    fields: [
      { key: "sujeto_pasivo", label: "Autoridad o particular demandado", placeholder: "Ej. Entidad pública / Aseguradora / Instituto", required: true, multiline: false },
      { key: "acto_omision", label: "Acto u omisión manifiestamente ilegítima", placeholder: "Ej. Negativa urgente de cobertura / Retención arbitraria", required: true, multiline: true },
      { key: "urgencia_dano", label: "Justificación de urgencia y daño irreparable", placeholder: "Ej. Riesgo inminente a la salud / Vencimiento de plazo crítico", required: true, multiline: true },
      { key: "fecha_conocimiento", label: "Fecha en que tomó conocimiento del hecho", placeholder: "Ej. Ayer / Hace 3 días", required: true, multiline: false }
    ]
  },

  // NIÑEZ Y ADOLESCENCIA (2)
  {
    id: "ninez_guarda_custodia",
    areaId: "ninez",
    title: "Guarda y Custodia",
    shortDescription: "Prompt centrado en el Interés Superior del Niño (Ley 1680/01) para estructurar convivencia, tenencia y guarda judicial.",
    tags: ["Ley 1680/01", "Convivencia", "Interés Superior"],
    specialtyFocus: "derecho de la niñez y adolescencia en Paraguay",
    concreteTask: "Estructurar un análisis y esquema procesal sobre Guarda, Régimen de Convivencia y Relacionamiento ante el Juzgado de la Niñez y la Adolescencia de Paraguay, priorizando el Interés Superior del Niño.",
    legalContextHint: "República del Paraguay — Código de la Niñez y la Adolescencia (Ley N° 1680/01) y Convención sobre los Derechos del Niño.",
    requiredStructure: [
      "Aplicación concreta del Principio del Interés Superior del Niño (Ley 1680/01).",
      "Evaluación del entorno familiar, escolar, habitacional y afectivo del niño/adolescente.",
      "Derecho del niño a ser oído según su edad y madurez.",
      "Propuesta detallada de régimen de convivencia y días/horarios de relacionamiento.",
      "Pruebas psicosociales, informes socioambientales, escolares y médicos a solicitar."
    ],
    outputFormat: "Guía técnica procesal + propuesta de esquema de convivencia + checklist psicosocial.",
    includesSummary: [
      "Enfoque Interés Superior del Niño (Ley 1680/01)",
      "Evaluación de pruebas socioambientales",
      "Verificación en BACN y Portal CSJ"
    ],
    fields: [
      { key: "rol_solicitante", label: "Parte solicitante (progenitor, abuelos, tutor)", placeholder: "Ej. Madre / Padre / Abuelos maternos", required: true, multiline: false },
      { key: "edad_nna", label: "Edad o rango etario del niño/adolescente", placeholder: "Ej. 7 años (sin nombres reales)", required: true, multiline: false },
      { key: "situacion_actual", label: "Situación actual de convivencia y vínculo", placeholder: "Describí con quién vive y cómo se desarrolla su rutina escolar", required: true, multiline: true },
      { key: "regimen_propuesto", label: "Régimen de guarda o relacionamiento pretendido", placeholder: "Ej. Convivencia principal y régimen amplio fines de semana alternos", required: true, multiline: false }
    ]
  },
  {
    id: "ninez_adopcion",
    areaId: "ninez",
    title: "Adopción",
    shortDescription: "Instrucción rigurosa sobre idoneidad, declaración de estado de adoptabilidad y etapas ante el Centro de Adopciones y Juzgado.",
    tags: ["Centro de Adopciones", "Adoptabilidad", "Ley 6486/20"],
    specialtyFocus: "procedimientos de adopción y cuidados alternativos en Paraguay",
    concreteTask: "Orientar técnicamente sobre los requisitos, etapas administrativas y judiciales del proceso de adopción en Paraguay, garantizando estricto apego a la Ley N° 6486/20 y Ley N° 1680/01.",
    legalContextHint: "República del Paraguay — Ley de Cuidados Alternativos y Adopción (Ley N° 6486/20) y Código de la Niñez y la Adolescencia (Ley N° 1680/01).",
    requiredStructure: [
      "Distinción entre mantenimiento del vínculo familiar, cuidados alternativos y adopción.",
      "Requisitos de idoneidad y evaluación ante el Centro de Adopciones (MINNA).",
      "Presupuestos de la declaración judicial de estado de adoptabilidad.",
      "Etapa de vinculación y seguimiento post-adoptivo.",
      "Efectos jurídicos de la sentencia de adopción y confidencialidad de identidad/origen."
    ],
    outputFormat: "Hoja de ruta legal paso a paso (fase administrativa + fase judicial) + checklist documental oficial.",
    includesSummary: [
      "Marco Ley 6486/20 y Ley 1680/01",
      "Etapas ante Centro de Adopciones y Juzgado",
      "Verificación en BACN y Portal CSJ"
    ],
    fields: [
      { key: "modalidad_adopcion", label: "Modalidad o contexto de adopción", placeholder: "Ej. Adopción nacional matrimonio / Adopción por integración", required: true, multiline: false },
      { key: "estado_tramite", label: "Etapa o consulta actual", placeholder: "Ej. Inicio de carpeta de postulación ante Centro de Adopciones", required: true, multiline: false },
      { key: "circunstancias_clave", label: "Antecedentes relevantes (sin datos identificatorios)", placeholder: "Ej. Tiempo de cuidados alternativos / Situación familiar", required: true, multiline: true }
    ]
  }
];

export function getAreaById(areaId) {
  return LEXIAPROMPT_AREAS.find((a) => a.id === areaId) || LEXIAPROMPT_AREAS[0];
}

export function getTemplatesByArea(areaId) {
  return LEXIAPROMPT_TEMPLATES.filter((t) => t.areaId === areaId);
}

export function getTemplateById(templateId) {
  return LEXIAPROMPT_TEMPLATES.find((t) => t.id === templateId) || LEXIAPROMPT_TEMPLATES[0];
}

export function validateTemplateFields(template, fieldValues = {}) {
  const missing = [];
  for (const field of template.fields) {
    if (field.required) {
      const value = String(fieldValues[field.key] ?? "").trim();
      if (!value) missing.push(field);
    }
  }
  return { valid: missing.length === 0, missing };
}

export function buildLexiaPrompt({ template, fieldValues = {}, selectedRole = "Abogado litigante", customNormReference = "" }) {
  const area = getAreaById(template.areaId);
  const primary = sourceById(area.primarySourceId);
  const secondary = sourceById(area.secondarySourceId);
  const trimmedNorm = String(customNormReference || "").trim();

  const normDirective = trimmedNorm
    ? `Normativa referencial indicada por el usuario para verificar: ${trimmedNorm}. Contrasta su vigencia antes de utilizarla.`
    : "El usuario no especificó un número de ley o artículo concreto. NO inventes ninguna norma: solicita al usuario que indique la norma exacta o señala expresamente qué leyes deben consultarse en https://www.bacn.gov.py/leyes-paraguayas y en https://www.csj.gov.py/legislacion/.";

  const caseDataLines = template.fields
    .map((spec, idx) => {
      const val = String(fieldValues[spec.key] ?? "").trim() || "[No especificado]";
      return `${idx + 1}. ${spec.label}: ${val}`;
    })
    .join("\n");

  const structureLines = template.requiredStructure
    .map((step, idx) => `${idx + 1}. ${step}`)
    .join("\n");

  return [
    `=== INSTRUCCIÓN JURÍDICA PROFESIONAL (${template.title.toUpperCase()}) ===`,
    "",
    "1. ROL TÉCNICO:",
    `Actúa como un abogado especializado en ${area.displayName} paraguayo con experiencia en ${template.specialtyFocus}, adoptando el enfoque técnico de ${String(selectedRole || "Abogado litigante").toLowerCase()}.`,
    "",
    "2. TAREA CONCRETA:",
    template.concreteTask,
    "Importante: No simules firmar ni emitir un documento definitivo listo para presentar sin revisión; entrega una propuesta técnica estructurada para análisis y supervisión humana del abogado.",
    "",
    "3. CONTEXTO JURÍDICO Y JURISDICCIONAL:",
    "- Jurisdicción: República del Paraguay.",
    `- Marco general: ${template.legalContextHint}`,
    `- ${normDirective}`,
    "",
    "4. DATOS DEL CASO PROPORCIONADOS:",
    caseDataLines,
    "",
    "5. ESTRUCTURA REQUERIDA EN TU RESPUESTA:",
    structureLines,
    "",
    "6. REQUISITOS ESTRICTOS DE FUENTES Y PROHIBICIÓN DE INVENCIÓN:",
    "Utiliza únicamente normativa paraguaya vigente. Cita ley, artículo y fuente oficial. No inventes jurisprudencia, artículos, números de leyes, plazos ni montos. Si no estás seguro de una norma o si falta precisión normativa, indícalo expresamente, solicita la norma exacta al usuario y remite a verificar en https://www.bacn.gov.py/leyes-paraguayas y https://www.csj.gov.py/legislacion/.",
    "",
    "7. FUENTE OFICIAL DE VERIFICACIÓN RECOMENDADA PARA ESTA ÁREA:",
    `- Fuente principal (${primary.shortName}): ${primary.url}`,
    `- Fuente complementaria (${secondary.shortName}): ${secondary.url}`,
    "",
    "8. FORMATO DE SALIDA:",
    template.outputFormat,
    "",
    "9. ADVERTENCIA Y RECORDATORIO OBLIGATORIO:",
    FINAL_WARNING_LINE,
    MANDATORY_REMINDER_LINE
  ].join("\n");
}

export function buildTemplatePreviewPrompt(template) {
  const sampleValues = {};
  for (const field of template.fields) {
    sampleValues[field.key] = `[COMPLETAR: ${field.label}]`;
  }
  return buildLexiaPrompt({
    template,
    fieldValues: sampleValues,
    selectedRole: "Abogado litigante",
    customNormReference: ""
  });
}

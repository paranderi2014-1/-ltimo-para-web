package com.example.data.legal

enum class LexiaPromptArea(
    val id: String,
    val displayName: String,
    val filterChipLabel: String,
    val primaryOfficialSource: OfficialPortalSource,
    val secondaryOfficialSource: OfficialPortalSource
) {
    CIVIL(
        id = "civil",
        displayName = "Civil",
        filterChipLabel = "Civil",
        primaryOfficialSource = OfficialLegalSources.allSources.first { it.id == "bacn" },
        secondaryOfficialSource = OfficialLegalSources.allSources.first { it.id == "csj_legislacion" }
    ),
    PENAL(
        id = "penal",
        displayName = "Penal",
        filterChipLabel = "Penal",
        primaryOfficialSource = OfficialLegalSources.allSources.first { it.id == "bacn" },
        secondaryOfficialSource = OfficialLegalSources.allSources.first { it.id == "csj_gestion" }
    ),
    LABORAL(
        id = "laboral",
        displayName = "Laboral",
        filterChipLabel = "Laboral",
        primaryOfficialSource = OfficialLegalSources.allSources.first { it.id == "bacn" },
        secondaryOfficialSource = OfficialLegalSources.allSources.first { it.id == "pj" }
    ),
    COMERCIAL(
        id = "comercial",
        displayName = "Comercial",
        filterChipLabel = "Comercial",
        primaryOfficialSource = OfficialLegalSources.allSources.first { it.id == "bacn" },
        secondaryOfficialSource = OfficialLegalSources.allSources.first { it.id == "csj_jurisprudencia" }
    ),
    ADMINISTRATIVO(
        id = "administrativo",
        displayName = "Administrativo",
        filterChipLabel = "Administrativo",
        primaryOfficialSource = OfficialLegalSources.allSources.first { it.id == "csj_legislacion" },
        secondaryOfficialSource = OfficialLegalSources.allSources.first { it.id == "bacn" }
    ),
    CONSTITUCIONAL(
        id = "constitucional",
        displayName = "Constitucional",
        filterChipLabel = "Constitucional",
        primaryOfficialSource = OfficialLegalSources.allSources.first { it.id == "csj_jurisprudencia" },
        secondaryOfficialSource = OfficialLegalSources.allSources.first { it.id == "bacn" }
    ),
    NINEZ(
        id = "ninez",
        displayName = "Niñez y Adolescencia",
        filterChipLabel = "Niñez",
        primaryOfficialSource = OfficialLegalSources.allSources.first { it.id == "bacn" },
        secondaryOfficialSource = OfficialLegalSources.allSources.first { it.id == "csj_portal" }
    )
}

data class PromptFieldSpec(
    val key: String,
    val label: String,
    val placeholder: String,
    val required: Boolean = true,
    val singleLine: Boolean = true,
    val helperText: String = ""
)

data class LexiaPromptTemplate(
    val id: String,
    val area: LexiaPromptArea,
    val title: String,
    val shortDescription: String,
    val tags: List<String>,
    val specialtyFocus: String,
    val concreteTask: String,
    val legalContextHint: String,
    val requiredStructure: List<String>,
    val outputFormat: String,
    val includesSummary: List<String>,
    val fields: List<PromptFieldSpec>
)

data class LexiaGoldenRule(
    val number: Int,
    val title: String,
    val description: String
)

data class OfficialVerificationPortal(
    val title: String,
    val url: String,
    val category: String,
    val reminderNote: String = "Usar para verificar antes de presentar cualquier escrito."
)

object LexiaPromptCatalog {

    const val MANDATORY_REMINDER_LINE =
        "Verificar toda cita con fuentes oficiales antes de su uso profesional. La IA es un asistente de apoyo, no sustituye el criterio del abogado."

    const val FINAL_WARNING_LINE =
        "Verificar antes de usar en un procedimiento legal."

    val professionalRoles = listOf(
        "Abogado litigante",
        "Abogado asesor / corporativo",
        "Defensor",
        "Fiscal",
        "Magistrado / Juez"
    )

    val goldenRules = listOf(
        LexiaGoldenRule(
            number = 1,
            title = "Sé específico",
            description = "Incluye jurisdicción, normativa aplicable y hechos relevantes."
        ),
        LexiaGoldenRule(
            number = 2,
            title = "Define el rol",
            description = "Especifica si actúas como juez, fiscal, defensor o abogado."
        ),
        LexiaGoldenRule(
            number = 3,
            title = "Exige fuentes",
            description = "Pide citas verificables y advierte contra la invención."
        ),
        LexiaGoldenRule(
            number = 4,
            title = "Verifica siempre",
            description = "Contrasta toda respuesta con fuentes oficiales de Paraguay."
        )
    )

    val dailyTips = listOf(
        "Especifica el rol profesional (magistrado, fiscal, defensor, abogado litigante) para respuestas más precisas.",
        "Cuando no recuerdes el artículo exacto del Código Civil o C.P.C., indica que la IA debe señalar la necesidad de verificar en BACN y CSJ Legislación.",
        "Incluye siempre montos en Guaraníes (Gs.), plazos en días hábiles o corridos y la circunscripción judicial correspondiente.",
        "Solicita explícitamente una tabla de riesgos procesales o vacíos probatorios al final de cada instrucción para revisar con criterio humano.",
        "Nunca ingreses nombres completos ni números de C.I. o RUC reales en IAs públicas; usa iniciales o pseudónimos antes de copiar el prompt."
    )

    val ethicalDoNotList = listOf(
        "Inventar jurisprudencia, leyes o citas falsas.",
        "Presentar contenido de IA como trabajo propio sin revisión.",
        "Redactar sentencias o contratos sin revisión humana.",
        "Confiar ciegamente sin verificar fuentes.",
        "Tomar decisiones judiciales autónomas con IA.",
        "Delegar completamente el razonamiento jurídico.",
        "Usar IA para sustituir dictámenes periciales.",
        "Usar sistemas opacos sin informar a las partes."
    )

    val ethicalDoList = listOf(
        "Verificar toda cita con fuentes oficiales.",
        "Revisar el contenido antes de presentarlo.",
        "Contrastar con BACN y CSJ.",
        "Mantener supervisión humana en todo momento.",
        "Asegurar que la decisión final sea humana.",
        "Responsabilizarte por el contenido generado.",
        "Documentar el uso de IA cuando corresponda.",
        "Proteger confidencialidad y datos personales.",
        "Mantener transparencia."
    )

    val officialVerificationPortals = listOf(
        OfficialVerificationPortal("Leyes Paraguayas - BACN", OfficialLegalSources.URL_BACN, "Legislación Nacional"),
        OfficialVerificationPortal("Poder Judicial", OfficialLegalSources.URL_PJ, "Portal Institucional"),
        OfficialVerificationPortal("CSJ Gestión", OfficialLegalSources.URL_CSJ_GESTION, "Seguimiento de Causas"),
        OfficialVerificationPortal("CSJ Portal", OfficialLegalSources.URL_CSJ_PORTAL, "Corte Suprema de Justicia"),
        OfficialVerificationPortal("CSJ Aplicaciones - Login", OfficialLegalSources.URL_CSJ_LOGIN, "Judisoft / Expediente Electrónico"),
        OfficialVerificationPortal("CSJ Ingresos Judiciales", OfficialLegalSources.URL_CSJ_INGRESOS, "Tasas Judiciales"),
        OfficialVerificationPortal("CSJ Jurisprudencia", OfficialLegalSources.URL_CSJ_JURISPRUDENCIA, "Acuerdos y Sentencias"),
        OfficialVerificationPortal("CSJ Legislación", OfficialLegalSources.URL_CSJ_LEGISLACION, "Digesto y Acordadas")
    )

    val templates: List<LexiaPromptTemplate> = listOf(
        // ==================== CIVIL (2) ====================
        LexiaPromptTemplate(
            id = "civil_contrato_alquiler",
            area = LexiaPromptArea.CIVIL,
            title = "Contrato de Alquiler",
            shortDescription = "Genera una instrucción precisa para estructurar y revisar cláusulas de locación de inmuebles conforme al Código Civil Paraguayo.",
            tags = listOf("Locación", "Código Civil", "Inmuebles"),
            specialtyFocus = "derecho contractual y locación de inmuebles",
            concreteTask = "Estructurar un proyecto técnico de cláusulas de contrato de locación civil/comercial en Paraguay e identificar riesgos legales y garantías exigibles, para revisión del abogado.",
            legalContextHint = "República del Paraguay — Código Civil Paraguayo (Ley N° 1183/85, régimen de locación de cosas) y Ley Procesal Civil para desalojo en caso de incumplimiento.",
            requiredStructure = listOf(
                "Identificación de las partes y capacidad legal (sin datos inventados).",
                "Objeto del contrato, ubicación y destino permitido del inmueble.",
                "Plazo contractual y reglas de prórroga o rescisión anticipada.",
                "Precio del canon en Guaraníes, fecha y modalidad de pago, e IVA si correspondiere.",
                "Depósito de garantía, condiciones de devolución e inventario de entrega.",
                "Obligaciones de conservación, reparaciones, impuestos y servicios públicos.",
                "Mora automática, cláusula penal y jurisdicción ordinaria competente en Paraguay.",
                "Checklist final de verificación documental (título de propiedad, C.I., poderes)."
            ),
            outputFormat = "Borrador estructurado por cláusulas numeradas + tabla de riesgos contractuales para validación del profesional.",
            includesSummary = listOf(
                "Rol técnico civilista en Paraguay",
                "8 datos patrimoniales y contractuales del caso",
                "Cláusula anti-invención normativa",
                "Anclaje directo a BACN y CSJ Legislación"
            ),
            fields = listOf(
                PromptFieldSpec("tipo_inmueble", "Tipo de inmueble", "Ej. Casa habitación / Local comercial / Departamento"),
                PromptFieldSpec("datos_arrendador", "Datos del arrendador (sin datos sensibles reales o en iniciales)", "Ej. A.R., persona física, domiciliado en Asunción"),
                PromptFieldSpec("datos_arrendatario", "Datos del arrendatario", "Ej. M.G., persona física/jurídica, domiciliado en Lambaré"),
                PromptFieldSpec("monto_alquiler_gs", "Monto del alquiler en Guaraníes (Gs.)", "Ej. Gs. 3.500.000 mensuales"),
                PromptFieldSpec("duracion_contrato", "Duración del contrato", "Ej. 12 meses / 24 meses"),
                PromptFieldSpec("ubicacion_inmueble", "Ubicación del inmueble", "Ej. Barrio Villa Morra, Asunción"),
                PromptFieldSpec("deposito_garantia", "Depósito de garantía", "Ej. 1 mes equivalente a Gs. 3.500.000"),
                PromptFieldSpec("uso_destinado", "Uso destinado", "Ej. Vivienda familiar / Oficina comercial")
            )
        ),
        LexiaPromptTemplate(
            id = "civil_analisis_contrato",
            area = LexiaPromptArea.CIVIL,
            title = "Análisis de Contrato",
            shortDescription = "Instrucción técnica para auditar cláusulas abusivas, nulidades, mora y riesgos procesales en contratos civiles paraguayos.",
            tags = listOf("Auditoría", "Cláusulas", "Riesgos"),
            specialtyFocus = "derecho de las obligaciones y análisis contractual",
            concreteTask = "Analizar un contrato civil bajo el ordenamiento jurídico paraguayo, detectar cláusulas abusivas o ambiguas, evaluar riesgos patrimoniales y proponer mejoras de redacción.",
            legalContextHint = "República del Paraguay — Principio de autonomía de la voluntad y fuerza obligatoria de los contratos según Código Civil Paraguayo.",
            requiredStructure = listOf(
                "Resumen ejecutivo del objeto contractual y posición de nuestro representado.",
                "Matriz de riesgos (Alto, Medio, Bajo) por cada cláusula crítica.",
                "Verificación de equilibrio contractual, mora, intereses y cláusula penal.",
                "Observaciones sobre competencia territorial, arbitraje o vía ejecutiva.",
                "Propuesta de redacción alternativa por cláusula observada."
            ),
            outputFormat = "Memorando jurídico con tabla comparativa (Cláusula / Riesgo / Sugerencia técnica) + checklist de verificación.",
            includesSummary = listOf(
                "Evaluación de riesgos y nulidades civiles",
                "Matriz comparativa de cláusulas",
                "Exigencia de citas verificables en BACN"
            ),
            fields = listOf(
                PromptFieldSpec("tipo_contrato", "Tipo de contrato a analizar", "Ej. Compraventa / Locación de servicios / Mutuo"),
                PromptFieldSpec("parte_representada", "Parte representada y objetivo", "Ej. Comprador / Acreedor / Prestador"),
                PromptFieldSpec("cuantia_gs", "Cuantía o monto involucrado (Gs.)", "Ej. Gs. 120.000.000"),
                PromptFieldSpec("clausulas_criticas", "Cláusulas o puntos conflictivos", "Ej. Penalidad por retraso, rescisión unilateral, garantía", singleLine = false),
                PromptFieldSpec("jurisdiccion_pactada", "Circunscripción o jurisdicción pactada", "Ej. Tribunales de Capital (Asunción)")
            )
        ),

        // ==================== PENAL (2) ====================
        LexiaPromptTemplate(
            id = "penal_denuncia",
            area = LexiaPromptArea.PENAL,
            title = "Denuncia Penal",
            shortDescription = "Genera una instrucción rigurosa para estructurar el relato fáctico, tipificación preliminar y diligencias ante el Ministerio Público.",
            tags = listOf("Ministerio Público", "Código Penal", "Denuncia"),
            specialtyFocus = "derecho penal y procesal penal paraguayo",
            concreteTask = "Asistir en la estructuración técnica de una noticia criminis o denuncia penal conforme a los requisitos del Código Procesal Penal de Paraguay, identificando elementos probatorios a ofrecer.",
            legalContextHint = "República del Paraguay — Código Penal y Código Procesal Penal vigentes ante el Ministerio Público.",
            requiredStructure = listOf(
                "Identificación de calidad procesal del denunciante o víctima.",
                "Relación circunstanciada de los hechos (tiempo, modo y lugar).",
                "Análisis preliminar de eventuales tipos penales (verificando en fuente oficial).",
                "Individualización de presuntos autores/partícipes conocidos o por determinar.",
                "Nómina de evidencias documentales, testimoniales o periciales a solicitar.",
                "Medidas cautelares o urgentes de preservación de pruebas."
            ),
            outputFormat = "Esquema ordenado de escrito de denuncia penal + tabla de evidencias y diligencias urgentes.",
            includesSummary = listOf(
                "Estructura procesal penal del Paraguay",
                "Control de no invención de tipos penales",
                "Anclaje a BACN y CSJ Gestión"
            ),
            fields = listOf(
                PromptFieldSpec("fiscalia_circunscripcion", "Fiscalía / Circunscripción judicial", "Ej. Fiscalía Barrial N° 3 / Asunción"),
                PromptFieldSpec("tipo_hecho", "Naturaleza del hecho denunciado", "Ej. Presunta estafa / Apropiación / Lesión de confianza"),
                PromptFieldSpec("fecha_lugar", "Fecha y lugar aproximado de los hechos", "Ej. 10/10/2026, Asunción"),
                PromptFieldSpec("relato_hechos", "Síntesis objetiva de los hechos", "Describí cronológicamente lo sucedido sin datos confidenciales reales", singleLine = false),
                PromptFieldSpec("evidencias_disponibles", "Evidencias o elementos disponibles", "Ej. Comprobantes de transferencia, mensajes, testigos", singleLine = false)
            )
        ),
        LexiaPromptTemplate(
            id = "penal_defensa",
            area = LexiaPromptArea.PENAL,
            title = "Defensa Penal",
            shortDescription = "Prompt para diseñar teoría del caso defensiva, control de plazos procesales, nulidades y medidas sustitutivas.",
            tags = listOf("Teoría del Caso", "Garantías", "Defensa"),
            specialtyFocus = "litigación penal estratégica y garantías constitucionales",
            concreteTask = "Elaborar una matriz estratégica de defensa técnica en sede penal paraguaya: análisis de imputación, garantías del debido proceso, teoría del caso y salidas procesales.",
            legalContextHint = "República del Paraguay — Constitución Nacional (garantías procesales), Código Penal y Código Procesal Penal.",
            requiredStructure = listOf(
                "Análisis fáctico y jurídico del acta de imputación o acusación.",
                "Control de prescripción, extinción de la acción y plazos de etapa preparatoria.",
                "Evaluación de medidas cautelares y alternativas/sustitutivas a la prisión.",
                "Debilidades probatorias de la teoría acusatoria y nulidades absolutas/relativas.",
                "Plan de pruebas de descargo y testigos."
            ),
            outputFormat = "Memorando estratégico de defensa técnica + cuadro de hipótesis fácticas, jurídicas y probatorias.",
            includesSummary = listOf(
                "Control de garantías constitucionales",
                "Evaluación de medidas sustitutivas",
                "Verificación obligatoria en CSJ y BACN"
            ),
            fields = listOf(
                PromptFieldSpec("etapa_procesal", "Etapa procesal actual", "Ej. Audiencia de imposición de medidas / Etapa preparatoria / Preliminar"),
                PromptFieldSpec("hecho_imputado", "Calificación provisoria o hecho atribuido", "Ej. Supuesto incumplimiento / Lesión / Otro"),
                PromptFieldSpec("circunstancias_defensa", "Puntos clave o coartada defensiva", "Describí inconsistencias o elementos favorables", singleLine = false),
                PromptFieldSpec("situacion_libertad", "Situación de libertad y arraigo", "Ej. En libertad ambulatoria con arraigo acreditado")
            )
        ),

        // ==================== LABORAL (2) ====================
        LexiaPromptTemplate(
            id = "laboral_demanda",
            area = LexiaPromptArea.LABORAL,
            title = "Demanda Laboral",
            shortDescription = "Instrucción para estructurar demanda por cobro de guaraníes laborales e indemnizaciones conforme al Código del Trabajo.",
            tags = listOf("Ley 213/93", "Despido", "Rubros"),
            specialtyFocus = "derecho laboral y procesal del trabajo en Paraguay",
            concreteTask = "Organizar la estructura procesal de una demanda laboral ante el Juzgado de Primera Instancia en lo Laboral, verificando rubros reclamables, carga probatoria y prescripción.",
            legalContextHint = "República del Paraguay — Código del Trabajo (Ley N° 213/93) y Código Procesal del Trabajo.",
            requiredStructure = listOf(
                "Objeto de la demanda y determinación de competencia laboral.",
                "Relación cronológica del vínculo (fecha de ingreso, cargo, salario, causal de término).",
                "Detalle conceptual de rubros reclamables (preaviso, indemnización, aguinaldo, vacaciones).",
                "Análisis de carga de la prueba del despido o retiro justificado.",
                "Ofrecimiento de pruebas (instrumental, testifical, absolución de posiciones, pericial contable).",
                "Alertas de prescripción laboral a verificar por el abogado."
            ),
            outputFormat = "Esquema técnico de demanda laboral + tabla de rubros y checklist probatorio.",
            includesSummary = listOf(
                "Enfoque Ley N° 213/93 y C.P.T.",
                "Control de rubros sin inventar valores",
                "Verificación en BACN y Poder Judicial"
            ),
            fields = listOf(
                PromptFieldSpec("trabajador_iniciales", "Trabajador (iniciales o rol)", "Ej. J.P., ex-cajero administrativo"),
                PromptFieldSpec("empleador_tipo", "Empleador (razón genérica o rubro)", "Ej. Empresa comercial S.A."),
                PromptFieldSpec("antiguedad", "Fecha de ingreso y antigüedad", "Ej. Ingreso 01/03/2022, 4 años"),
                PromptFieldSpec("salario_gs", "Salario mensual percibido (Gs.)", "Ej. Gs. 3.512.310"),
                PromptFieldSpec("causal_termino", "Causal de terminación invocada", "Ej. Despido injustificado verbal / Retiro justificado")
            )
        ),
        LexiaPromptTemplate(
            id = "laboral_contrato_trabajo",
            area = LexiaPromptArea.LABORAL,
            title = "Contrato de Trabajo",
            shortDescription = "Prompt para estructurar un contrato individual de trabajo ajustado a la jornada, remuneración e IPS en Paraguay.",
            tags = listOf("Contrato", "MTESS", "IPS"),
            specialtyFocus = "contratación laboral y cumplimiento normativo MTESS",
            concreteTask = "Diseñar el esquema de cláusulas de un contrato individual de trabajo en Paraguay cumpliendo normas sobre jornada ordinaria, período de prueba, remuneración e inscripción ante IPS/MTESS.",
            legalContextHint = "República del Paraguay — Código del Trabajo (Ley N° 213/93) y normativa administrativa laboral vigente.",
            requiredStructure = listOf(
                "Comparecencia e individualización de empleador y trabajador.",
                "Cargo, funciones específicas y lugar de prestación de servicios.",
                "Modalidad (tiempo indefinido o plazo determinado justificado) y período de prueba.",
                "Jornada diaria/semanal, descansos y regulación de horas extraordinarias.",
                "Salario en Guaraníes, periodicidad de pago y prohibición de descuentos ilegales.",
                "Obligaciones de confidencialidad, seguridad ocupacional y seguridad social (IPS)."
            ),
            outputFormat = "Guía estructurada de cláusulas laborales + lista de verificación de cumplimiento ante MTESS e IPS.",
            includesSummary = listOf(
                "Jornada, salario y período de prueba PY",
                "Checklist de cumplimiento MTESS/IPS",
                "Anclaje oficial a BACN y PJ"
            ),
            fields = listOf(
                PromptFieldSpec("cargo_funciones", "Cargo y funciones del trabajador", "Ej. Analista contable administrativo"),
                PromptFieldSpec("modalidad_plazo", "Modalidad contractual", "Ej. Tiempo indefinido / Plazo fijo 6 meses"),
                PromptFieldSpec("salario_acordado_gs", "Remuneración mensual en Guaraníes", "Ej. Gs. 4.200.000"),
                PromptFieldSpec("horario_jornada", "Horario y jornada laboral", "Ej. Lunes a viernes 08:00 a 17:00, sábado 08:00 a 12:00"),
                PromptFieldSpec("lugar_trabajo", "Lugar de prestación de servicios", "Ej. Sede Central, San Lorenzo")
            )
        ),

        // ==================== COMERCIAL (2) ====================
        LexiaPromptTemplate(
            id = "comercial_constitucion_sociedad",
            area = LexiaPromptArea.COMERCIAL,
            title = "Constitución de Sociedad",
            shortDescription = "Instrucción para planificar estatutos, aportes de capital, administración y trámites registrales societarios en Paraguay.",
            tags = listOf("S.A. / S.R.L. / EAS", "Estatutos", "Societario"),
            specialtyFocus = "derecho societario y corporativo paraguayo",
            concreteTask = "Elaborar una guía jurídica estructurada para la constitución de una sociedad comercial en Paraguay (estatutos esenciales, órganos de gobierno, quórum y pasos ante Abogacía del Tesoro / Registros Públicos).",
            legalContextHint = "República del Paraguay — Código Civil (sociedades), Ley N° 6480/20 (EAS) y normativas registrales/tributarias vigentes.",
            requiredStructure = listOf(
                "Comparativa de tipo societario elegido frente a las necesidades del negocio.",
                "Cláusulas estatutarias obligatorias (denominación, objeto, domicilio, duración).",
                "Estructura de capital social en Guaraníes, integración de aportes y transmisión de cuotas/acciones.",
                "Régimen de administración, representación legal, uso de firma social y sindicatura.",
                "Asambleas, mayorías y resolución de conflictos entre socios.",
                "Hoja de ruta de inscripción (Escritura/SUACE, Abogacía del Tesoro, DNIT/RUC, Municipalidad)."
            ),
            outputFormat = "Informe técnico de estructuración societaria + checklist de cláusulas y trámites.",
            includesSummary = listOf(
                "Estructura societaria paraguaya",
                "Cláusulas de capital y gobierno corporativo",
                "Verificación en BACN y CSJ Jurisprudencia"
            ),
            fields = listOf(
                PromptFieldSpec("tipo_sociedad", "Tipo societario proyectado", "Ej. S.R.L. / S.A. / EAS"),
                PromptFieldSpec("actividad_objeto", "Actividad comercial u objeto social", "Ej. Comercialización e importación de insumos médicos"),
                PromptFieldSpec("capital_social_gs", "Capital social proyectado (Gs.)", "Ej. Gs. 100.000.000"),
                PromptFieldSpec("cantidad_socios", "Cantidad de socios y distribución", "Ej. 2 socios (50% / 50%)"),
                PromptFieldSpec("administracion_modelo", "Administración y firma social", "Ej. Gerencia conjunta o indistinta")
            )
        ),
        LexiaPromptTemplate(
            id = "comercial_proteccion_consumidor",
            area = LexiaPromptArea.COMERCIAL,
            title = "Protección al Consumidor",
            shortDescription = "Prompt para estructurar reclamos, descargos o auditoría de contratos de adhesión bajo la Ley 1334/98 y SEDECO.",
            tags = listOf("SEDECO", "Ley 1334/98", "Consumo"),
            specialtyFocus = "derecho del consumidor y regulación comercial en Paraguay",
            concreteTask = "Analizar un conflicto de consumo en Paraguay, identificar derechos vulnerados o cláusulas abusivas, y estructurar estrategia administrativa ante SEDECO o acción judicial.",
            legalContextHint = "República del Paraguay — Ley N° 1334/98 De Defensa del Consumidor y del Usuario y resoluciones de SEDECO.",
            requiredStructure = listOf(
                "Calificación de la relación de consumo (consumidor final y proveedor).",
                "Análisis del deber de información, garantía legal o nulidad de cláusulas abusivas.",
                "Vías de reclamo: conciliación/procedimiento ante SEDECO vs. vía judicial.",
                "Pruebas documentales necesarias (factura, comprobantes, reclamo previo, publicidad).",
                "Petitorio técnico (restitución, rescisión, cumplimiento forzado o resarcimiento)."
            ),
            outputFormat = "Dictamen jurídico estructurado con checklist probatorio y pasos ante SEDECO.",
            includesSummary = listOf(
                "Marco Ley N° 1334/98 (SEDECO)",
                "Detección de cláusulas abusivas",
                "Anclaje a BACN y CSJ Jurisprudencia"
            ),
            fields = listOf(
                PromptFieldSpec("posicion_caso", "Posición procesal", "Ej. Consumidor reclamante / Proveedor en descargo"),
                PromptFieldSpec("bien_servicio", "Producto o servicio cuestionado", "Ej. Servicio de telecomunicaciones / Automóvil 0km / Tarjeta"),
                PromptFieldSpec("monto_reclamo_gs", "Monto de la operación o perjuicio (Gs.)", "Ej. Gs. 8.500.000"),
                PromptFieldSpec("descripcion_incumplimiento", "Detalle del problema o cláusula cuestionada", "Describí fallas de garantía, cobro indebido o publicidad", singleLine = false)
            )
        ),

        // ==================== ADMINISTRATIVO (2) ====================
        LexiaPromptTemplate(
            id = "admin_recurso",
            area = LexiaPromptArea.ADMINISTRATIVO,
            title = "Recurso Administrativo",
            shortDescription = "Prompt para analizar actos administrativos, plazos de reconsideración/jerárquico y agotamiento de vía previa al Tribunal de Cuentas.",
            tags = listOf("Acto Administrativo", "Reconsideración", "Tribunal de Cuentas"),
            specialtyFocus = "derecho administrativo y contencioso-administrativo paraguayo",
            concreteTask = "Examinar la legitimidad de un acto administrativo en Paraguay, evaluar vicios de competencia, motivación o procedimiento, y estructurar un recurso de reconsideración o jerárquico previo a la demanda contencioso-administrativa.",
            legalContextHint = "República del Paraguay — Constitución Nacional, Ley N° 1462/35 (procedimiento contencioso-administrativo), Ley N° 6715/21 (Procedimientos Administrativos) y normativa orgánica del ente emisor.",
            requiredStructure = listOf(
                "Identificación del acto administrativo impugnado y fecha de notificación fehaciente.",
                "Verificación de plazos perentorios de impugnación y agotamiento de vía administrativa.",
                "Análisis de elementos de validez del acto (competencia, objeto, forma, motivación, finalidad).",
                "Fundamentación jurídica de nulidad o anulabilidad.",
                "Solicitud de suspensión de efectos del acto administrativo (si correspondiere).",
                "Reserva expresa de acción ante el Tribunal de Cuentas."
            ),
            outputFormat = "Memorando de estrategia recursiva + esquema de escrito administrativo + tabla de control de plazos.",
            includesSummary = listOf(
                "Control de validez del acto administrativo",
                "Ruta previa al Tribunal de Cuentas",
                "Verificación en CSJ Legislación y BACN"
            ),
            fields = listOf(
                PromptFieldSpec("institucion_emisora", "Institución u órgano emisor", "Ej. Municipalidad / Ministerio / DNIT / Subsecretaría"),
                PromptFieldSpec("acto_impugnado", "Resolución o acto impugnado", "Ej. Resolución N° .../2026 de sanción o rechazo"),
                PromptFieldSpec("fecha_notificacion", "Fecha de notificación", "Ej. 10/11/2026"),
                PromptFieldSpec("vicios_alegados", "Vicios o agravios detectados", "Ej. Falta de motivación, violación del derecho a la defensa", singleLine = false)
            )
        ),
        LexiaPromptTemplate(
            id = "admin_licitacion_publica",
            area = LexiaPromptArea.ADMINISTRATIVO,
            title = "Licitación Pública",
            shortDescription = "Instrucción para revisar pliegos (PBC), impugnaciones, protestas ante DNCP y ejecución contractual estatal.",
            tags = listOf("DNCP", "Contrataciones", "Ley 7021/22"),
            specialtyFocus = "contrataciones públicas del Paraguay",
            concreteTask = "Evaluar un Pliego de Bases y Condiciones (PBC), una descalificación o una adjudicación en el marco del sistema nacional de contrataciones públicas del Paraguay (DNCP), sugiriendo protestas o consultas.",
            legalContextHint = "República del Paraguay — Ley N° 7021/22 de Suministro y Contrataciones Públicas y reglamentaciones vigentes de la DNCP.",
            requiredStructure = listOf(
                "Identificación del ID de llamado, modalidad de contratación y etapa del proceso.",
                "Revisión de requisitos de admisibilidad, capacidad técnica/financiera y criterios de evaluación.",
                "Detección de cláusulas restrictivas de la competencia o errores en el informe de evaluación.",
                "Análisis de procedencia de consultas al PBC, protesta ante la DNCP o reconsideración.",
                "Cálculo y verificación de garantías (mantenimiento de oferta / fiel cumplimiento)."
            ),
            outputFormat = "Informe técnico de revisión licitatoria + checklist de documentos de oferta/protesta.",
            includesSummary = listOf(
                "Enfoque Ley N° 7021/22 y DNCP",
                "Detección de barreras en el PBC",
                "Anclaje a CSJ Legislación y BACN"
            ),
            fields = listOf(
                PromptFieldSpec("entidad_convocante", "Entidad convocante e ID de llamado", "Ej. MOPC - ID N° 450123"),
                PromptFieldSpec("objeto_licitacion", "Objeto de la contratación", "Ej. Provisión de equipos / Obra pública / Consultoría"),
                PromptFieldSpec("etapa_problema", "Etapa actual o incidencia", "Ej. Evaluación de ofertas / Descalificación / Multa contractual", singleLine = false),
                PromptFieldSpec("monto_oferta_gs", "Monto de la oferta o contrato (Gs.)", "Ej. Gs. 850.000.000")
            )
        ),

        // ==================== CONSTITUCIONAL (2) ====================
        LexiaPromptTemplate(
            id = "constitucional_inconstitucionalidad",
            area = LexiaPromptArea.CONSTITUCIONAL,
            title = "Acción de Inconstitucionalidad",
            shortDescription = "Prompt para fundamentar lesión constitucional, agravio concreto y admisibilidad ante la Sala Constitucional de la CSJ.",
            tags = listOf("Sala Constitucional", "Art. 132 CN", "CSJ"),
            specialtyFocus = "derecho constitucional y control de constitucionalidad ante la CSJ",
            concreteTask = "Estructurar la argumentación jurídica de una Acción (o Excepción) de Inconstitucionalidad contra normas o resoluciones judiciales en Paraguay, cuidando requisitos estrictos de admisibilidad ante la Sala Constitucional.",
            legalContextHint = "República del Paraguay — Constitución Nacional (1992) y Título del Código Procesal Civil sobre impugnación de inconstitucionalidad ante la CSJ.",
            requiredStructure = listOf(
                "Individualización precisa de la norma, decreto o sentencia definitiva/AI impugnada.",
                "Acreditación de legitimación activa y lesión concreta, actual o inminente.",
                "Análisis de oportunidad procesal y agotamiento de recursos ordinarios (si fuere sentencia).",
                "Confrontación directa entre la norma/acto atacado y los artículos constitucionales vulnerados.",
                "Evaluación de solicitud de suspensión de efectos.",
                "Criterios de admisibilidad de la Sala Constitucional de la CSJ a verificar en fallos oficiales."
            ),
            outputFormat = "Esquema técnico constitucional + cuadro de confrontación normativa (Norma impugnada vs. Art. CN lesionado).",
            includesSummary = listOf(
                "Control de admisibilidad Sala Constitucional",
                "Confrontación con la Constitución 1992",
                "Verificación en CSJ Jurisprudencia y BACN"
            ),
            fields = listOf(
                PromptFieldSpec("objeto_impugnacion", "Objeto impugnado (ley, ordenanza o resolución judicial)", "Ej. A.I. N° .../2026 del Tribunal de Apelación / Ordenanza"),
                PromptFieldSpec("derechos_vulnerados", "Derechos o garantías constitucionales afectados", "Ej. Debido proceso, defensa en juicio, igualdad, propiedad"),
                PromptFieldSpec("agravio_concreto", "Agravio concreto y arbitrariedad", "Explicá cómo causa perjuicio directo y actual al justiciable", singleLine = false),
                PromptFieldSpec("estado_plazo", "Fecha de notificación y recursos previos", "Ej. Notificado hace 4 días; sin recurso ordinario pendiente")
            )
        ),
        LexiaPromptTemplate(
            id = "constitucional_amparo",
            area = LexiaPromptArea.CONSTITUCIONAL,
            title = "Amparo Constitucional",
            shortDescription = "Instrucción para evaluar urgencia, acto manifiestamente ilegítimo e inexistencia de vías ordinarias según el Art. 134 CN.",
            tags = listOf("Art. 134 CN", "Urgencia", "Garantías"),
            specialtyFocus = "garantías constitucionales sumarias y amparo en Paraguay",
            concreteTask = "Evaluar la viabilidad y estructurar una Acción de Amparo Constitucional en Paraguay, verificando urgencia extrema, legitimidad del acto u omisión y ausencia de remedio ordinario eficaz.",
            legalContextHint = "República del Paraguay — Constitución Nacional (Art. 134) y regulación procesal del juicio sumario de amparo en el C.P.C.",
            requiredStructure = listOf(
                "Identificación de autoridad pública o particular autor del acto u omisión lesiva.",
                "Demostración de urgencia manifiesta y daño grave o irreparable.",
                "Justificación de insuficiencia o ineficacia de las vías administrativas o judiciales ordinarias.",
                "Plazo de caducidad desde el conocimiento del acto lesivo (a verificar según norma vigente).",
                "Medida cautelar de urgencia (Art. 565 C.P.C. o equivalente vigente a verificar).",
                "Pruebas sumarias inmediatas para acompañar la presentación."
            ),
            outputFormat = "Dictamen de viabilidad de Amparo + guía paso a paso del escrito sumario + checklist de urgencia.",
            includesSummary = listOf(
                "Presupuestos del Art. 134 CN",
                "Análisis de urgencia y vía ordinaria",
                "Anclaje a CSJ Jurisprudencia y BACN"
            ),
            fields = listOf(
                PromptFieldSpec("sujeto_pasivo", "Autoridad o particular demandado", "Ej. Entidad pública / Aseguradora / Instituto"),
                PromptFieldSpec("acto_omision", "Acto u omisión manifiestamente ilegítima", "Ej. Negativa urgente de cobertura / Retención arbitraria", singleLine = false),
                PromptFieldSpec("urgencia_dano", "Justificación de urgencia y daño irreparable", "Ej. Riesgo inminente a la salud / Vencimiento de plazo crítico", singleLine = false),
                PromptFieldSpec("fecha_conocimiento", "Fecha en que tomó conocimiento del hecho", "Ej. Ayer / Hace 3 días")
            )
        ),

        // ==================== NIÑEZ Y ADOLESCENCIA (2) ====================
        LexiaPromptTemplate(
            id = "ninez_guarda_custodia",
            area = LexiaPromptArea.NINEZ,
            title = "Guarda y Custodia",
            shortDescription = "Prompt centrado en el Interés Superior del Niño (Ley 1680/01) para estructurar convivencia, tenencia y guarda judicial.",
            tags = listOf("Ley 1680/01", "Convivencia", "Interés Superior"),
            specialtyFocus = "derecho de la niñez y adolescencia en Paraguay",
            concreteTask = "Estructurar un análisis y esquema procesal sobre Guarda, Régimen de Convivencia y Relacionamiento ante el Juzgado de la Niñez y la Adolescencia de Paraguay, priorizando el Interés Superior del Niño.",
            legalContextHint = "República del Paraguay — Código de la Niñez y la Adolescencia (Ley N° 1680/01) y Convención sobre los Derechos del Niño.",
            requiredStructure = listOf(
                "Aplicación concreta del Principio del Interés Superior del Niño (Ley 1680/01).",
                "Evaluación del entorno familiar, escolar, habitacional y afectivo del niño/adolescente.",
                "Derecho del niño a ser oído según su edad y madurez.",
                "Propuesta detallada de régimen de convivencia y días/horarios de relacionamiento.",
                "Pruebas psicosociales, informes socioambientales, escolares y médicos a solicitar."
            ),
            outputFormat = "Guía técnica procesal + propuesta de esquema de convivencia + checklist psicosocial.",
            includesSummary = listOf(
                "Enfoque Interés Superior del Niño (Ley 1680/01)",
                "Evaluación de pruebas socioambientales",
                "Verificación en BACN y Portal CSJ"
            ),
            fields = listOf(
                PromptFieldSpec("rol_solicitante", "Parte solicitante (progenitor, abuelos, tutor)", "Ej. Madre / Padre / Abuelos maternos"),
                PromptFieldSpec("edad_nna", "Edad o rango etario del niño/adolescente (sin nombre real)", "Ej. 7 años"),
                PromptFieldSpec("situacion_actual", "Situación actual de convivencia y vínculo", "Describí con quién vive y cómo se desarrolla su rutina escolar", singleLine = false),
                PromptFieldSpec("regimen_propuesto", "Régimen de guarda o relacionamiento pretendido", "Ej. Convivencia principal y régimen amplio fines de semana alternos")
            )
        ),
        LexiaPromptTemplate(
            id = "ninez_adopcion",
            area = LexiaPromptArea.NINEZ,
            title = "Adopción",
            shortDescription = "Instrucción rigurosa sobre idoneidad, declaración de estado de adoptabilidad y etapas ante el Centro de Adopciones y Juzgado.",
            tags = listOf("Centro de Adopciones", "Adoptabilidad", "Ley 6486/20"),
            specialtyFocus = "procedimientos de adopción y cuidados alternativos en Paraguay",
            concreteTask = "Orientar técnicamente sobre los requisitos, etapas administrativas y judiciales del proceso de adopción en Paraguay, garantizando estricto apego a la Ley N° 6486/20 y Ley N° 1680/01.",
            legalContextHint = "República del Paraguay — Ley de Cuidados Alternativos y Adopción (Ley N° 6486/20) y Código de la Niñez y la Adolescencia (Ley N° 1680/01).",
            requiredStructure = listOf(
                "Distinción entre mantenimiento del vínculo familiar, cuidados alternativos y adopción.",
                "Requisitos de idoneidad y evaluación ante el Centro de Adopciones (MINNA).",
                "Presupuestos de la declaración judicial de estado de adoptabilidad.",
                "Etapa de vinculación y seguimiento post-adoptivo.",
                "Efectos jurídicos de la sentencia de adopción y confidencialidad de identidad/origen."
            ),
            outputFormat = "Hoja de ruta legal paso a paso (fase administrativa + fase judicial) + checklist documental oficial.",
            includesSummary = listOf(
                "Marco Ley 6486/20 y Ley 1680/01",
                "Etapas ante Centro de Adopciones y Juzgado",
                "Verificación en BACN y Portal CSJ"
            ),
            fields = listOf(
                PromptFieldSpec("modalidad_adopcion", "Modalidad o contexto de adopción", "Ej. Adopción nacional matrimonio / Adopción por integración"),
                PromptFieldSpec("estado_tramite", "Etapa o consulta actual", "Ej. Inicio de carpeta de postulación ante Centro de Adopciones"),
                PromptFieldSpec("circunstancias_clave", "Antecedentes relevantes (sin datos identificatorios)", "Ej. Tiempo de cuidados alternativos / Situación familiar", singleLine = false)
            )
        )
    )
}

object LexiaPromptEngine {

    fun buildPrompt(
        template: LexiaPromptTemplate,
        fieldValues: Map<String, String>,
        selectedRole: String,
        customNormReference: String
    ): String {
        val primaryUrl = template.area.primaryOfficialSource.url
        val secondaryUrl = template.area.secondaryOfficialSource.url
        val hasNormRef = customNormReference.trim().isNotEmpty()

        val normDirective = if (hasNormRef) {
            "Normativa referencial indicada por el usuario para verificar: ${customNormReference.trim()}. Contrasta su vigencia antes de utilizarla."
        } else {
            "El usuario no especificó un número de ley o artículo concreto. NO inventes ninguna norma: solicita al usuario que indique la norma exacta o señala expresamente qué leyes deben consultarse en ${OfficialLegalSources.URL_BACN} y en ${OfficialLegalSources.URL_CSJ_LEGISLACION}."
        }

        val caseDataLines = template.fields.mapIndexed { index, spec ->
            val value = fieldValues[spec.key]?.trim().orEmpty().ifEmpty { "[No especificado]" }
            "${index + 1}. ${spec.label}: $value"
        }.joinToString("\n")

        val structureLines = template.requiredStructure.mapIndexed { idx, step ->
            "${idx + 1}. $step"
        }.joinToString("\n")

        return buildString {
            appendLine("=== INSTRUCCIÓN JURÍDICA PROFESIONAL (${template.title.uppercase()}) ===")
            appendLine()
            appendLine("1. ROL TÉCNICO:")
            appendLine("Actúa como un abogado especializado en ${template.area.displayName} paraguayo con experiencia en ${template.specialtyFocus}, adoptando el enfoque técnico de ${selectedRole.lowercase()}.")
            appendLine()
            appendLine("2. TAREA CONCRETA:")
            appendLine(template.concreteTask)
            appendLine("Importante: No simules firmar ni emitir un documento definitivo listo para presentar sin revisión; entrega una propuesta técnica estructurada para análisis y supervisión humana del abogado.")
            appendLine()
            appendLine("3. CONTEXTO JURÍDICO Y JURISDICCIONAL:")
            appendLine("- Jurisdicción: República del Paraguay.")
            appendLine("- Marco general: ${template.legalContextHint}")
            appendLine("- $normDirective")
            appendLine()
            appendLine("4. DATOS DEL CASO PROPORCIONADOS:")
            appendLine(caseDataLines)
            appendLine()
            appendLine("5. ESTRUCTURA REQUERIDA EN TU RESPUESTA:")
            appendLine(structureLines)
            appendLine()
            appendLine("6. REQUISITOS ESTRICTOS DE FUENTES Y PROHIBICIÓN DE INVENCIÓN:")
            appendLine("Utiliza únicamente normativa paraguaya vigente. Cita ley, artículo y fuente oficial. No inventes jurisprudencia, artículos, números de leyes, plazos ni montos. Si no estás seguro de una norma o si falta precisión normativa, indícalo expresamente, solicita la norma exacta al usuario y remite a verificar en ${OfficialLegalSources.URL_BACN} y ${OfficialLegalSources.URL_CSJ_LEGISLACION}.")
            appendLine()
            appendLine("7. FUENTE OFICIAL DE VERIFICACIÓN RECOMENDADA PARA ESTA ÁREA:")
            appendLine("- Fuente principal (${template.area.primaryOfficialSource.shortName}): $primaryUrl")
            appendLine("- Fuente complementaria (${template.area.secondaryOfficialSource.shortName}): $secondaryUrl")
            appendLine()
            appendLine("8. FORMATO DE SALIDA:")
            appendLine(template.outputFormat)
            appendLine()
            appendLine("9. ADVERTENCIA Y RECORDATORIO OBLIGATORIO:")
            appendLine(LexiaPromptCatalog.FINAL_WARNING_LINE)
            append(LexiaPromptCatalog.MANDATORY_REMINDER_LINE)
        }
    }

    fun buildTemplatePreviewPrompt(template: LexiaPromptTemplate): String {
        val sampleValues = template.fields.associate { it.key to "[COMPLETAR: ${it.label}]" }
        return buildPrompt(
            template = template,
            fieldValues = sampleValues,
            selectedRole = "Abogado litigante",
            customNormReference = ""
        )
    }
}

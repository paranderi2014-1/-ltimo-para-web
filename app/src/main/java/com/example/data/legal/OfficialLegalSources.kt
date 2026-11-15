package com.example.data.legal

data class OfficialPortalSource(
    val id: String,
    val title: String,
    val shortName: String,
    val description: String,
    val url: String,
    val category: String
)

data class ParaguayanLawEntry(
    val id: String,
    val codeNumber: String,
    val title: String,
    val category: String,
    val summary: String,
    val keyArticles: List<String>,
    val officialUrl: String,
    val sourceLabel: String
)

/**
 * Registro centralizado de las fuentes oficiales de legislación y servicios judiciales
 * de la República del Paraguay, vinculadas al ecosistema LEX IA (www.lexiapy.com).
 */
object OfficialLegalSources {

    const val PLATFORM_DOMAIN = "www.lexiapy.com"
    const val PLATFORM_URL = "https://www.lexiapy.com"

    const val URL_BACN = "https://www.bacn.gov.py/leyes-paraguayas"
    const val URL_PJ = "https://www.pj.gov.py/"
    const val URL_CSJ_GESTION = "https://www.csj.gov.py/gestion/"
    const val URL_CSJ_PORTAL = "https://www.csj.gov.py/portal"
    const val URL_CSJ_LOGIN = "https://apps.csj.gov.py/login"
    const val URL_CSJ_INGRESOS = "https://apps.csj.gov.py/ingresos-judiciales"
    const val URL_CSJ_JURISPRUDENCIA = "https://www.csj.gov.py/jurisprudencia/"
    const val URL_CSJ_LEGISLACION = "https://www.csj.gov.py/legislacion/"

    val allSources = listOf(
        OfficialPortalSource(
            id = "bacn",
            title = "BACN — Leyes Paraguayas",
            shortName = "BACN Leyes",
            description = "Biblioteca y Archivo Central del Congreso Nacional de Paraguay.",
            url = URL_BACN,
            category = "Legislación"
        ),
        OfficialPortalSource(
            id = "pj",
            title = "Poder Judicial del Paraguay",
            shortName = "Poder Judicial",
            description = "Portal institucional oficial de la República del Paraguay.",
            url = URL_PJ,
            category = "Institucional"
        ),
        OfficialPortalSource(
            id = "csj_gestion",
            title = "CSJ — Gestión Judicial",
            shortName = "Gestión CSJ",
            description = "Sistema de consulta de causas y gestión de despachos judiciales.",
            url = URL_CSJ_GESTION,
            category = "Expedientes"
        ),
        OfficialPortalSource(
            id = "csj_portal",
            title = "CSJ — Portal Oficial",
            shortName = "Portal CSJ",
            description = "Portal principal de la Corte Suprema de Justicia de Paraguay.",
            url = URL_CSJ_PORTAL,
            category = "Institucional"
        ),
        OfficialPortalSource(
            id = "csj_login",
            title = "CSJ — Acceso Judisoft / Login",
            shortName = "Login CSJ",
            description = "Acceso autenticado al expediente judicial electrónico.",
            url = URL_CSJ_LOGIN,
            category = "Trámites"
        ),
        OfficialPortalSource(
            id = "csj_ingresos",
            title = "CSJ — Ingresos Judiciales",
            shortName = "Tasas CSJ",
            description = "Liquidación y pago electrónico de tasas judiciales.",
            url = URL_CSJ_INGRESOS,
            category = "Tasas"
        ),
        OfficialPortalSource(
            id = "csj_jurisprudencia",
            title = "CSJ — Jurisprudencia",
            shortName = "Jurisprudencia",
            description = "Buscador oficial de Acuerdos y Sentencias de la CSJ.",
            url = URL_CSJ_JURISPRUDENCIA,
            category = "Jurisprudencia"
        ),
        OfficialPortalSource(
            id = "csj_legislacion",
            title = "CSJ — Legislación y Digesto",
            shortName = "Digesto CSJ",
            description = "Acordadas, resoluciones y digesto normativo vigente.",
            url = URL_CSJ_LEGISLACION,
            category = "Legislación"
        )
    )

    val paraguayanLawsCorpus = listOf(
        ParaguayanLawEntry(
            id = "cn-1992",
            codeNumber = "Constitución Nacional (1992)",
            title = "Constitución de la República del Paraguay",
            category = "Constitucional",
            summary = "Carta Magna vigente. Garantías constitucionales, debido proceso (Art. 16 y 17), amparo (Art. 134), hábeas data y supremacía constitucional (Art. 137).",
            keyArticles = listOf("Art. 16 Defensa en juicio", "Art. 17 Derechos procesales", "Art. 134 Amparo", "Art. 137 Supremacía"),
            officialUrl = URL_BACN,
            sourceLabel = "BACN Leyes Paraguayas"
        ),
        ParaguayanLawEntry(
            id = "ley-1376-88",
            codeNumber = "Ley N° 1376/88",
            title = "Arancel de Honorarios de Abogados y Procuradores",
            category = "Aranceles",
            summary = "Regula el cálculo de honorarios profesionales en actuaciones judiciales y extrajudiciales en todo el territorio nacional.",
            keyArticles = listOf("Art. 32 1ra Instancia (5%-20%)", "Art. 33 2da Instancia (25%-35%)", "Art. 34 Ejecutivos (8% piso)", "Arts. 44 y ss. Sin cuantía"),
            officialUrl = URL_BACN,
            sourceLabel = "BACN Leyes Paraguayas"
        ),
        ParaguayanLawEntry(
            id = "ley-213-93",
            codeNumber = "Ley N° 213/93",
            title = "Código del Trabajo de la República del Paraguay",
            category = "Laboral",
            summary = "Normativa sustantiva de relaciones individuales y colectivas de trabajo, jornada, salario mínimo, despido, preaviso e indemnización.",
            keyArticles = listOf("Art. 84 Retiro justificado", "Art. 87 Preaviso", "Art. 91 Indemnización", "Art. 218 Vacaciones", "Art. 243 Aguinaldo"),
            officialUrl = URL_BACN,
            sourceLabel = "BACN Leyes Paraguayas"
        ),
        ParaguayanLawEntry(
            id = "ley-1337-88",
            codeNumber = "Ley N° 1337/88",
            title = "Código Procesal Civil (C.P.C.)",
            category = "Civil y Procesal",
            summary = "Regula la jurisdicción, plazos procesales, juicios ordinarios, preparatorios y juicios ejecutivos ante los tribunales civiles.",
            keyArticles = listOf("Art. 147 Cómputo de plazos", "Art. 235 Excepciones previas", "Art. 439 Títulos ejecutivos", "Art. 448 Excepciones ejecutivas", "Art. 451 Embargo"),
            officialUrl = URL_CSJ_LEGISLACION,
            sourceLabel = "Digesto CSJ"
        ),
        ParaguayanLawEntry(
            id = "ley-1183-85",
            codeNumber = "Ley N° 1183/85",
            title = "Código Civil Paraguayo",
            category = "Civil y Comercial",
            summary = "Régimen general de las personas, contratos civiles y comerciales, obligaciones, locación de inmuebles, responsabilidad civil y derechos reales.",
            keyArticles = listOf("Art. 715 Fuerza obligatoria contratos", "Art. 803 Locación", "Art. 1507 Títulos de crédito", "Art. 1833 Responsabilidad civil"),
            officialUrl = URL_BACN,
            sourceLabel = "BACN Leyes Paraguayas"
        ),
        ParaguayanLawEntry(
            id = "ley-1680-01",
            codeNumber = "Ley N° 1680/01",
            title = "Código de la Niñez y la Adolescencia",
            category = "Niñez y Familia",
            summary = "Protección integral del niño y adolescente, prestación de asistencia alimenticia, régimen de convivencia y patria potestad.",
            keyArticles = listOf("Art. 3 Interés superior del niño", "Art. 97 Asistencia alimenticia", "Art. 185 Procedimiento alimentario"),
            officialUrl = URL_BACN,
            sourceLabel = "BACN Leyes Paraguayas"
        ),
        ParaguayanLawEntry(
            id = "ley-5777-16",
            codeNumber = "Ley N° 5777/16",
            title = "Protección Integral a las Mujeres contra toda forma de Violencia",
            category = "Familia y Penal",
            summary = "Medidas de protección urgentes, juzgados especializados y protocolos de actuación judicial ante hechos de violencia.",
            keyArticles = listOf("Art. 21 Medidas de protección", "Art. 39 Procedimiento especial"),
            officialUrl = URL_BACN,
            sourceLabel = "BACN Leyes Paraguayas"
        ),
        ParaguayanLawEntry(
            id = "ley-1334-98",
            codeNumber = "Ley N° 1334/98",
            title = "De Defensa del Consumidor y del Usuario",
            category = "Consumo",
            summary = "Protección de derechos del consumidor ante proveedores, reclamos administrativos ante SEDECO y nulidad de cláusulas abusivas.",
            keyArticles = listOf("Art. 6 Derechos básicos", "Art. 28 Cláusulas abusivas", "Art. 39 Procedimiento SEDECO"),
            officialUrl = URL_BACN,
            sourceLabel = "BACN Leyes Paraguayas"
        ),
        ParaguayanLawEntry(
            id = "ley-7593-25",
            codeNumber = "Ley N° 7593/25",
            title = "Protección de Datos Personales y Privacidad Digital",
            category = "Privacidad y TI",
            summary = "Estándares de consentimiento informado, anonimización de datos sensibles (C.I., RUC) y deber de secreto profesional en entornos IA.",
            keyArticles = listOf("Art. 5 Consentimiento", "Art. 14 Datos sensibles", "Art. 22 Transferencia segura"),
            officialUrl = URL_CSJ_LEGISLACION,
            sourceLabel = "Digesto CSJ"
        ),
        ParaguayanLawEntry(
            id = "res-mtess-670-26",
            codeNumber = "Res. MTESS N° 670/2026 & Dec. 1989/24",
            title = "Jornal Mínimo Legal y Régimen Sancionador Laboral",
            category = "Laboral",
            summary = "Fija el jornal mínimo legal vigente en Gs. 117.077 diarios (Salario mínimo Gs. 3.512.310) y la escala de multas administrativas por infracciones.",
            keyArticles = listOf("Jornal diario: Gs. 117.077", "Salario base: Gs. 3.512.310", "Multas Dec. 1989/24: 3 a 25 jornales"),
            officialUrl = URL_PJ,
            sourceLabel = "Poder Judicial / MTESS"
        )
    )
}

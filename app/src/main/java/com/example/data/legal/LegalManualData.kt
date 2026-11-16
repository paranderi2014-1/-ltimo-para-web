package com.example.data.legal

import com.example.data.model.LegalFaculty
import com.example.viewmodel.AppNavigationScreen

data class ManualSectionGuide(
    val id: String,
    val number: String,
    val title: String,
    val category: String,
    val routeHint: String,
    val meaning: String,
    val containsList: List<String>,
    val howToUseSteps: List<String>,
    val legalBasis: String,
    val targetScreen: AppNavigationScreen? = null,
    val targetFaculty: LegalFaculty? = null
)

/**
 * Enciclopedia y Manual Completo de Instrucciones y Funciones de LEX IA Paraguay (www.lexiapy.com).
 * Explica el significado, contenido y uso paso a paso de toda la plataforma web y móvil.
 */
object LegalManualData {

    val categories = listOf(
        "Todos",
        "Inicio e IA",
        "Calculadoras y PDF",
        "Gestión de Casos",
        "Legislación y CSJ",
        "Módulos Estudio"
    )

    val sections: List<ManualSectionGuide> = listOf(
        ManualSectionGuide(
            id = "identidad_modos",
            number = "01",
            title = "Identidad, Modos Claro/Oscuro y Perfiles",
            category = "Inicio e IA",
            routeHint = "/inicio y Menú Lateral",
            meaning = "LEX IA Paraguay (www.lexiapy.com) es un ecosistema jurídico empresarial en tiempo real diseñado específicamente para el derecho vigente de la República del Paraguay, bajo el principio de Supervisión Humana Primero.",
            containsList = listOf(
                "Selector de Modo Claro (Ejecutivo Blanco/Navy como www.lexiapy.com) y Modo Oscuro (Navy Profundo & Oro) accesible con un toque desde la barra superior (icono Sol/Luna) o en Configuración.",
                "Selector de Vista de Trabajo en el menú lateral: 'General' (consultas ciudadanas, calculadoras, base legal y academia) y 'Profesional' (desbloquea Expedientes, Vigilancia CSJ, Gestión de Estudio, Reportes y Herramientas Avanzadas).",
                "Indicador 'Portal Seguro Judicial' y estado operativo en tiempo real."
            ),
            howToUseSteps = listOf(
                "Tocá el botón Sol/Luna en la esquina superior derecha para alternar instantáneamente entre Modo Claro y Modo Oscuro.",
                "Abrí el menú hamburguesa (☰) arriba a la izquierda para cambiar entre vista 'General' y 'Profesional'.",
                "Usá el botón Inicio (casita) o el logotipo LEX IA para volver a la portada principal en cualquier momento."
            ),
            legalBasis = "Principio de Supervisión Humana Primero & Ley N° 7593/25",
            targetScreen = AppNavigationScreen.HomeGrid
        ),
        ManualSectionGuide(
            id = "lexia_chat",
            number = "02",
            title = "Asistente Jurídico Lexia IA (Chat en Vivo)",
            category = "Inicio e IA",
            routeHint = "/inicio (Sección Principal) y /asistente",
            meaning = "Lexia es el motor de inteligencia artificial jurídica conectado a Gemini 3.8 Flash con contexto normativo paraguayo en tiempo real. Orienta sobre leyes, plazos procesales, fórmulas y jurisprudencia sin inventar normas.",
            containsList = listOf(
                "Ventana principal de conversación amplia directamente en la portada de inicio y botón de expansión a pantalla completa (/asistente).",
                "Respuestas por streaming en tiempo real con cita de artículos específicos de leyes vigentes en Paraguay.",
                "Prompts rápidos sugeridos (Honorarios 1376/88, Despido 213/93, Títulos Ejecutivos Art. 439 CPC, Jornal MTESS, Asistencia Alimenticia Ley 1680/01).",
                "Chips dinámicos de Verificación Oficial debajo de cada respuesta para abrir BACN, PJ o CSJ."
            ),
            howToUseSteps = listOf(
                "Escribí tu consulta jurídica en el campo inferior de Lexia o tocá cualquiera de las preguntas sugeridas.",
                "Observá la respuesta transmitiéndose en tiempo real con su fundamentación legal.",
                "Tocá los botones de 'Verificación en portales oficiales' debajo de la respuesta para abrir el texto legal en BACN, CSJ o Poder Judicial.",
                "Usá el icono de pantalla completa (↗) si querés trabajar en vista dedicada o el icono de escoba para limpiar el chat."
            ),
            legalBasis = "Constitución Nacional 1992, Códigos Paraguayo y 8 Portales Oficiales",
            targetScreen = AppNavigationScreen.LexiaChat
        ),
        ManualSectionGuide(
            id = "calculadoras_pdf",
            number = "03",
            title = "Calculadoras en Vivo, Pestañas e Informes PDF",
            category = "Calculadoras y PDF",
            routeHint = "/inicio (Calculadora en Vivo), /honorarios y /historial",
            meaning = "Herramienta matemática y normativa de precisión para estimar honorarios profesionales de abogados y procuradores y liquidaciones laborales en Guaraníes, con generación de informe formal PDF.",
            containsList = listOf(
                "Calculadora rápida en vivo integrada en la pantalla de inicio (con cambio instantáneo entre Ley 1376/88 y Ley 213/93).",
                "Módulo completo con 3 pestañas Material 3: Honorarios (Ley 1376/88), Liquidación Laboral (Ley 213/93) e Historial Room.",
                "Cálculo automático de rangos mínimo y máximo (Arts. 32, 33, 34 y 44 Ley 1376/88) y jornales vigentes (Gs. 117.077 según Res. MTESS 670/2026).",
                "Desglose laboral completo: preaviso (Art. 87), indemnización por despido injustificado o retiro justificado (Arts. 84/91), aguinaldo proporcional (Art. 243), vacaciones (Art. 218) y horas extras (Art. 234).",
                "Generador de PDF nativo A4 con encabezado LEX IA Paraguay y botón para compartir por WhatsApp, correo o imprimir."
            ),
            howToUseSteps = listOf(
                "Ingresá la cuantía del litigio (o salario mensual en laboral), seleccioná instancia o causal y verificá el resultado al instante.",
                "Tocá 'Guardar' para almacenar el cálculo de forma persistente en la base de datos local Room.",
                "Tocá 'Informe PDF' para generar el documento formal A4 y compartirlo con tu cliente o contraparte.",
                "Entrá a 'Historial Room' para consultar cálculos anteriores, reabrirlos en la calculadora o volver a exportar el PDF."
            ),
            legalBasis = "Ley N° 1376/88, Ley N° 213/93 y Res. MTESS N° 670/2026",
            targetFaculty = LegalFaculty.HONORARIOS
        ),
        ManualSectionGuide(
            id = "tablero_expedientes",
            number = "04",
            title = "Tablero de Casos, Expedientes, Detalle y Registro",
            category = "Gestión de Casos",
            routeHint = "/dashboard, /expedientes, /detalle-caso, /nuevo-caso",
            meaning = "Sistema CRM judicial para administrar toda la cartera de causas del estudio jurídico: desde el resumen ejecutivo hasta el seguimiento minucioso de documentos y tareas de cada expediente.",
            containsList = listOf(
                "Tablero de Casos (/dashboard): KPIs de expedientes activos, alertas de riesgo alto o plazos críticos, audiencias pendientes y distribución visual por fuero.",
                "Lista de Expedientes (/expedientes): Buscador por número, carátula o cliente, más chips de filtro por fuero (Civil, Laboral, Niñez, Penal) y nivel de riesgo.",
                "Registro de Caso (/nuevo-caso): Formulario completo para dar de alta número de expediente, carátula, fuero, juzgado, secretaría, fecha de vencimiento y documentos iniciales.",
                "Detalle del Caso (/detalle-caso): Ficha integral con resumen de hechos, lista editable de documentos y tareas, cambio de estado procesal y dictamen asistido por Gemini."
            ),
            howToUseSteps = listOf(
                "Ingresá al Tablero (/dashboard) para visualizar vencimientos urgentes y métricas generales.",
                "Tocá 'Nuevo Caso' (+ / /nuevo-caso) para cargar un nuevo expediente en la base local Room.",
                "En Lista de Expedientes (/expedientes), filtrá por fuero o buscá por carátula y tocá cualquier tarjeta para abrir su Detalle (/detalle-caso).",
                "Dentro de Detalle del Caso podés adjuntar documentos, sumar tareas, cambiar el estado procesal o pedir un análisis de estrategia con IA."
            ),
            legalBasis = "Código Procesal Civil (Ley 1337/88) y Código de Organización Judicial",
            targetScreen = AppNavigationScreen.Dashboard
        ),
        ManualSectionGuide(
            id = "vigilancia_csj",
            number = "05",
            title = "Vigilancia de Expedientes CSJ & Análisis Gemini",
            category = "Legislación y CSJ",
            routeHint = "/vigilancia",
            meaning = "Módulo de monitoreo judicial para analizar cualquier número de expediente en la Corte Suprema de Justicia, evaluar riesgos de caducidad o plazos perentorios y acceder al expediente electrónico.",
            containsList = listOf(
                "Analizador personalizado con Gemini SDK: ingresás cualquier número de expediente (ej. 145/2025), elegís el fuero y obtenés diagnóstico procesal y próximos pasos.",
                "Listado de causas monitoreadas con indicador de última actuación y días restantes para vencimiento.",
                "Botones directos a Gestión Judicial CSJ, Portal CSJ, Login Judisoft y Tasas / Ingresos Judiciales."
            ),
            howToUseSteps = listOf(
                "Escribí el número/año de expediente y seleccioná el fuero en la tarjeta de análisis con Gemini.",
                "Tocá 'Analizar Estado Procesal con Gemini' para recibir la interpretación de plazos y diligencias.",
                "Usá los botones de portales oficiales para verificar la providencia original en el sistema de la CSJ."
            ),
            legalBasis = "Arts. 147, 172 y 451 C.P.C. • Acordadas CSJ Paraguay",
            targetScreen = AppNavigationScreen.VigilanciaCsj
        ),
        ManualSectionGuide(
            id = "base_legal_jurisprudencia",
            number = "06",
            title = "Base de Leyes, Jurisprudencia y 8 Portales Oficiales",
            category = "Legislación y CSJ",
            routeHint = "/base-legal y /jurisprudencia",
            meaning = "Biblioteca normativa paraguaya conectada directamente a las fuentes primarias del Estado paraguayo para consulta rápida de leyes, decretos, acordadas y fallos.",
            containsList = listOf(
                "Corpus de leyes vigentes (CN 1992, Ley 1376/88, Ley 213/93, Ley 1337/88 CPC, Ley 1183/85 Código Civil, Ley 1680/01 Niñez, Ley 5777/16, Ley 1334/98 SEDECO, Ley 7593/25 Privacidad, Res. MTESS 670/2026).",
                "Explicación práctica generada con Gemini para cualquier ley o artículo consultado.",
                "Acceso directo a los 8 Portales Oficiales: BACN, PJ, CSJ Gestión, Portal CSJ, Judisoft Login, Ingresos Judiciales, Jurisprudencia CSJ y Legislación CSJ.",
                "Módulo de Jurisprudencia con buscador y resumen de Acuerdos y Sentencias de la CSJ."
            ),
            howToUseSteps = listOf(
                "Abrí Base de Leyes (/base-legal), filtrá por categoría o escribí un número de ley o tema.",
                "Tocá 'Explicar con Gemini IA' en cualquier norma para obtener ejemplos aplicados.",
                "Tocá cualquier tarjeta de los 8 Portales Oficiales para abrir el sitio gubernamental correspondiente."
            ),
            legalBasis = "BACN (bacn.gov.py), Poder Judicial (pj.gov.py) y CSJ (csj.gov.py)",
            targetScreen = AppNavigationScreen.BaseLegal
        ),
        ManualSectionGuide(
            id = "calendario_contactos_reportes",
            number = "07",
            title = "Calendario Judicial, Contactos y Reportes",
            category = "Gestión de Casos",
            routeHint = "/calendario, /contactos, /reportes, /configuracion",
            meaning = "Suite administrativa para controlar audiencias y plazos, centralizar contactos judiciales, medir la carga de trabajo mensual con gráficos y personalizar alertas.",
            containsList = listOf(
                "Calendario Judicial (/calendario): Agenda de audiencias, vencimientos perentorios y diligencias vinculadas a expedientes, con marcador de completado.",
                "Directorio de Contactos (/contactos): Fichas de clientes, juzgados, fiscalías y abogados corresponsales con RUC/Matrícula, teléfono y correo.",
                "Reporte de Actividad (/reportes): Gráficos de barras en Canvas por fuero y riesgo, carga de trabajo mensual y exportación de Reporte PDF.",
                "Configuración (/configuracion): Datos del abogado y estudio, matrícula CSJ, perfil General/Profesional, Tema Claro/Oscuro y horarios de alerta CSJ."
            ),
            howToUseSteps = listOf(
                "En Calendario (/calendario), tocá '+' para agendar audiencias o vencimientos y marcá los cumplidos.",
                "En Contactos (/contactos), filtrá por rol o agregá nuevos juzgados, fiscalías o clientes.",
                "En Reportes (/reportes), revisá la distribución gráfica y tocá 'Exportar Reporte PDF' para informes gerenciales.",
                "En Configuración (/configuracion), actualizá tu matrícula CSJ, tema visual y anticipación de alertas en días hábiles."
            ),
            legalBasis = "Organización Profesional del Estudio • www.lexiapy.com",
            targetScreen = AppNavigationScreen.CalendarioJudicial
        ),
        ManualSectionGuide(
            id = "facultades_y_modulos_estudio",
            number = "08",
            title = "Facultades Especializadas y Módulos Empresariales",
            category = "Módulos Estudio",
            routeHint = "/documentos, /ejecutivos, /compliance, /privacidad, /gestion, /lexia-live, /avanzadas, /academia, /planes, /contacto",
            meaning = "Conjunto de herramientas especializadas para redacción contractual, juicios ejecutivos, auditoría laboral MTESS, anonimización de datos sensibles, audiencias en vivo y capacitación.",
            containsList = listOf(
                "Documentos & Contratos LEX IA: Plantillas paraguayas (Alquiler, Trabajo, SEDECO, Compraventa, Testamento) y redactor de 92 cláusulas.",
                "Juicios Ejecutivos (Art. 439 CPC): Verificación de títulos y cálculo de intereses moratorios/punitorios.",
                "Compliance MTESS (Dec. 1989/24): Checklist interactivo de obligaciones laborales y cálculo de riesgo de multas en jornales.",
                "Privacidad Ley 7593/25: Anonimización y re-identificación local de Cédula de Identidad, RUC y nombres antes de enviar a la nube.",
                "Lexia Live, Gestión CRM (cronómetro de horas facturables), Academia (lecciones y tests), Marketplace, Planes, Contacto y Arquitectura Cloud."
            ),
            howToUseSteps = listOf(
                "Desde el Inicio o el Menú Lateral, seleccioná cualquier facultad o módulo integrado.",
                "En Documentos, elegí una plantilla y tocá 'Completar Redacción con Lexia IA' para generar el borrador completo.",
                "En Privacidad, pegá un escrito con datos sensibles y presioná 'Anonimizar' para proteger la identidad del cliente."
            ),
            legalBasis = "Ley 1183/85, Ley 1334/98, Dec. 1989/24, Ley 7593/25",
            targetScreen = AppNavigationScreen.Documentos
        ),
        ManualSectionGuide(
            id = "lexiaprompt_manual",
            number = "09",
            title = "LexiaPrompt — Generador de Prompts Jurídicos PY",
            category = "Inicio e IA",
            routeHint = "/lexiaprompt",
            meaning = "Ingeniería de prompts jurídicos para profesionales del derecho en Paraguay. No redacta escritos definitivos por sí mismo, sino que construye instrucciones estructuradas, verificables y anti-alucinación listas para copiar en ChatGPT, Claude o Gemini.",
            containsList = listOf(
                "Generador guiado en 4 pasos (7 Áreas del Derecho, 14 Plantillas Profesionales, Detalles del Caso con validación obligatoria, y Prompt Final listo para copiar).",
                "Biblioteca de 14 plantillas con buscador, filtros por área y vista previa de qué incluye y campos requeridos.",
                "Mis Prompts Guardados en base de datos por usuario con opciones para buscar, ver, editar, copiar y eliminar.",
                "Bloque dedicado a las 8 Fuentes Oficiales de Verificación, Guía Ética (Qué NO y Qué SÍ hacer), 4 Reglas de Oro y Consejo del Día rotativo."
            ),
            howToUseSteps = listOf(
                "Entrá a LexiaPrompt (/lexiaprompt) desde la portada o menú lateral y elegí 'Crear Mi Primer Prompt' o 'Ver Plantillas'.",
                "Completá los 4 pasos: Área del Derecho, Plantilla específica, Detalles obligatorios del caso y generación del Prompt.",
                "Usá 'Copiar Prompt' para llevar la instrucción verificable a tu IA externa o 'Guardar Prompt' para conservarlo en Mis Prompts."
            ),
            legalBasis = "BACN, Poder Judicial y CSJ Paraguay • Supervisión Humana Primero",
            targetScreen = AppNavigationScreen.LexiaPrompt
        )
    )
}

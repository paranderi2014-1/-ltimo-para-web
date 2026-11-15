package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.legal.CsjSurveillanceEngine
import com.example.data.legal.OfficialLegalSources
import com.example.data.legal.ParaguayanLawEntry
import com.example.data.model.CsjExpediente
import com.example.data.model.JurisprudenceRuling
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

sealed interface AiQueryUiState {
    data object Idle : AiQueryUiState
    data object Loading : AiQueryUiState
    data class Streaming(val text: String) : AiQueryUiState
    data class Success(val text: String) : AiQueryUiState
    data class Error(val message: String) : AiQueryUiState
}

/**
 * ViewModel especializado que gestiona el cliente de la Gemini API mediante Firebase AI Logic
 * para la vigilancia procesal de causas de la CSJ, análisis de jurisprudencia y consulta de base legal paraguaya.
 */
class LegalAiViewModel : ViewModel() {

    companion object {
        private const val TAG = "LegalAiViewModel"
        private const val TIMEOUT_MILLIS = 60_000L
    }

    private val csjSurveillanceModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    "Eres el Motor de Inteligencia Procesal de LEX IA Paraguay (${OfficialLegalSources.PLATFORM_DOMAIN}), especializado en la vigilancia " +
                        "de causas judiciales y expedientes tramitados ante la Corte Suprema de Justicia (CSJ) y tribunales paraguayos.\n\n" +
                        "Marco normativo obligatorio de referencia:\n" +
                        "• Código Procesal Civil de Paraguay (Ley 1337/88) - plazos perentorios, excepciones, embargos y recursos.\n" +
                        "• Código Procesal Laboral (Ley 742/61) y Código del Trabajo (Ley 213/93).\n" +
                        "• Código Procesal Penal (Ley 1286/98).\n" +
                        "• Ley N° 1376/88 de Arancel de Abogados y Procuradores.\n" +
                        "• Portales oficiales del Poder Judicial: ${OfficialLegalSources.URL_CSJ_PORTAL}, ${OfficialLegalSources.URL_CSJ_GESTION}, ${OfficialLegalSources.URL_CSJ_LOGIN} y ${OfficialLegalSources.URL_CSJ_INGRESOS}.\n\n" +
                        "Para cada análisis procesal debes estructurar tu respuesta en:\n" +
                        "1. DIAGNÓSTICO DEL ESTADO PROCESAL: Identificación de la fase exacta del expediente.\n" +
                        "2. CÓMPUTO DE PLAZOS Y RIESGO DE PERENCIÓN: Alertas de vencimientos, días hábiles vs corridos (Art. 147 CPC).\n" +
                        "3. PLAN DE ACCIÓN ESTRATÉGICO: Diligencias judiciales inmediatas, oficios necesarios y fundamentos legales con cita de artículos."
                )
            }
        )
    }

    private val jurisprudenceModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    "Eres el Analista de Jurisprudencia y Base Legal de LEX IA Paraguay (${OfficialLegalSources.PLATFORM_DOMAIN}), experto en la doctrina judicial " +
                        "de la Corte Suprema de Justicia de la República del Paraguay y en el digesto legislativo nacional (${OfficialLegalSources.URL_BACN} y ${OfficialLegalSources.URL_CSJ_LEGISLACION}).\n\n" +
                        "Tus funciones consisten en:\n" +
                        "1. Extraer con precisión la Ratio Decidendi (criterio vinculante) y los Obiter Dicta de Acuerdos y Sentencias (A. y S.).\n" +
                        "2. Evaluar la concordancia de fallos y leyes con la Constitución Nacional (1992), Código Civil, Código del Trabajo Ley 213/93 y Código Procesal Civil.\n" +
                        "3. Identificar líneas jurisprudenciales constantes de la CSJ (${OfficialLegalSources.URL_CSJ_JURISPRUDENCIA}).\n" +
                        "4. Brindar argumentos sólidos para su invocación en escritos de demanda, contestación o recursos.\n" +
                        "Sé conciso, técnico y cita textualmente las normas y sentencias aplicables."
                )
            }
        )
    }

    private val _csjSurveillanceUiState = MutableStateFlow<AiQueryUiState>(AiQueryUiState.Idle)
    val csjSurveillanceUiState: StateFlow<AiQueryUiState> = _csjSurveillanceUiState.asStateFlow()

    private val _jurisprudenceUiState = MutableStateFlow<AiQueryUiState>(AiQueryUiState.Idle)
    val jurisprudenceUiState: StateFlow<AiQueryUiState> = _jurisprudenceUiState.asStateFlow()

    private val _lawExplanationUiState = MutableStateFlow<AiQueryUiState>(AiQueryUiState.Idle)
    val lawExplanationUiState: StateFlow<AiQueryUiState> = _lawExplanationUiState.asStateFlow()

    private val _selectedExpediente = MutableStateFlow<CsjExpediente?>(null)
    val selectedExpediente: StateFlow<CsjExpediente?> = _selectedExpediente.asStateFlow()

    private val _selectedRuling = MutableStateFlow<JurisprudenceRuling?>(null)
    val selectedRuling: StateFlow<JurisprudenceRuling?> = _selectedRuling.asStateFlow()

    private val _selectedLaw = MutableStateFlow<ParaguayanLawEntry?>(null)
    val selectedLaw: StateFlow<ParaguayanLawEntry?> = _selectedLaw.asStateFlow()

    fun selectExpediente(expediente: CsjExpediente?) {
        _selectedExpediente.value = expediente
        if (expediente == null) {
            _csjSurveillanceUiState.value = AiQueryUiState.Idle
        }
    }

    fun selectRuling(ruling: JurisprudenceRuling?) {
        _selectedRuling.value = ruling
        if (ruling == null) {
            _jurisprudenceUiState.value = AiQueryUiState.Idle
        }
    }

    fun clearCsjState() {
        _csjSurveillanceUiState.value = AiQueryUiState.Idle
        _selectedExpediente.value = null
    }

    fun clearJurisprudenceState() {
        _jurisprudenceUiState.value = AiQueryUiState.Idle
        _selectedRuling.value = null
    }

    fun clearLawExplanationState() {
        _lawExplanationUiState.value = AiQueryUiState.Idle
        _selectedLaw.value = null
    }

    fun analyzeExpedienteStream(expediente: CsjExpediente, userQuery: String? = null) {
        _selectedExpediente.value = expediente
        _csjSurveillanceUiState.value = AiQueryUiState.Loading

        viewModelScope.launch {
            val prompt = buildString {
                append("Analiza el siguiente expediente judicial tramitado en tribunales de Paraguay:\n\n")
                append("• Expediente N°: ${expediente.numeroExpediente}\n")
                append("• Carátula: ${expediente.caratula}\n")
                append("• Juzgado: ${expediente.juzgado} (${expediente.secretaria})\n")
                append("• Fuero: ${expediente.fuero}\n")
                append("• Estado Procesal: ${expediente.estadoProcesal}\n")
                append("• Última Resolución / Actuación: ${expediente.ultimaResolucion} (Fecha: ${expediente.fechaUltimaActuacion})\n")
                if (expediente.diasParaVencimientoPlazo != null) {
                    append("• ALERTA DE PLAZO: ${expediente.alertaPlazo} - Quedan ${expediente.diasParaVencimientoPlazo} días para su vencimiento.\n")
                }
                if (!userQuery.isNullOrBlank()) {
                    append("\nConsulta procesal específica del abogado litigante: \"$userQuery\"\n")
                }
                append("\nEmite el dictamen procesal fundamentado conforme a la legislación paraguaya.")
            }

            streamIntoState(
                model = csjSurveillanceModel,
                prompt = prompt,
                targetState = _csjSurveillanceUiState,
                timeoutError = "El análisis procesal superó el tiempo límite de 60 segundos. Por favor, reintente.",
                fallbackBuilder = { CsjSurveillanceEngine.analyzeExpedienteWithGemini(expediente, userQuery) }
            )
        }
    }

    /**
     * Analiza cualquier número de expediente ingresado manualmente por el usuario (Vigilancia CSJ y Detalle de Caso).
     */
    fun analyzeCustomExpedienteNumberStream(
        caseNumber: String,
        fuero: String,
        extraContext: String = ""
    ) {
        val cleanNumber = caseNumber.trim().ifEmpty { "S/N" }
        val synthetic = CsjExpediente(
            id = "custom-$cleanNumber",
            numeroExpediente = cleanNumber,
            caratula = if (extraContext.isNotBlank()) extraContext else "Expediente Judicial N° $cleanNumber — Consulta Directa CSJ",
            juzgado = "Sistema de Gestión CSJ Paraguay ($fuero)",
            secretaria = "Consulta Asistida LEX IA",
            fuero = fuero,
            estadoProcesal = "Verificación de Estado Procesal",
            ultimaResolucion = extraContext.ifBlank { "Consulta de movimiento y plazos procesales vigentes para el expediente $cleanNumber." },
            fechaUltimaActuacion = "Consulta en tiempo real",
            diasParaVencimientoPlazo = null,
            alertaPlazo = null,
            analisisIaRecomendado = "Análisis procesal asistido por Gemini SDK para el expediente N° $cleanNumber en el fuero $fuero."
        )
        _selectedExpediente.value = synthetic
        _csjSurveillanceUiState.value = AiQueryUiState.Loading

        viewModelScope.launch {
            val prompt = buildString {
                append("Realiza un análisis procesal preventivo de vigilancia CSJ para el expediente N° $cleanNumber del fuero $fuero en Paraguay.\n")
                if (extraContext.isNotBlank()) {
                    append("Contexto / Carátula / Observaciones proporcionadas: $extraContext\n")
                }
                append("Indica:\n")
                append("1. Pasos para verificar movimientos oficiales en ${OfficialLegalSources.URL_CSJ_GESTION} y ${OfficialLegalSources.URL_CSJ_LOGIN}.\n")
                append("2. Plazos críticos habituales y riesgos de perención de instancia (Art. 172 CPC / Art. 147 CPC o código aplicable al fuero $fuero).\n")
                append("3. Recomendaciones procesales y verificación de tasas en ${OfficialLegalSources.URL_CSJ_INGRESOS}.")
            }

            streamIntoState(
                model = csjSurveillanceModel,
                prompt = prompt,
                targetState = _csjSurveillanceUiState,
                timeoutError = "El análisis del expediente N° $cleanNumber superó los 60 segundos.",
                fallbackBuilder = { CsjSurveillanceEngine.analyzeExpedienteWithGemini(synthetic, extraContext) }
            )
        }
    }

    fun consultCsjProcedural(userQuery: String) {
        if (userQuery.isBlank()) return
        _csjSurveillanceUiState.value = AiQueryUiState.Loading

        viewModelScope.launch {
            val prompt = "Consulta sobre derecho procesal y tramitación de causas en la CSJ de Paraguay: \"$userQuery\".\n" +
                "Indica los artículos aplicables del C.P.C. / C.P.T. / C.P.P., la instancia competente y las defensas admisibles."

            streamIntoState(
                model = csjSurveillanceModel,
                prompt = prompt,
                targetState = _csjSurveillanceUiState,
                timeoutError = "Tiempo de espera agotado al consultar la API de Gemini."
            )
        }
    }

    fun analyzeJurisprudenceStream(ruling: JurisprudenceRuling, userQuery: String? = null) {
        _selectedRuling.value = ruling
        _jurisprudenceUiState.value = AiQueryUiState.Loading

        viewModelScope.launch {
            val prompt = buildString {
                append("Realiza un análisis dogmático y práctico del siguiente fallo de la Corte Suprema de Justicia de Paraguay:\n\n")
                append("• Acuerdo y Sentencia: ${ruling.number}\n")
                append("• Tribunal / Sala: ${ruling.tribunal}\n")
                append("• Fecha: ${ruling.date}\n")
                append("• Materia: ${ruling.matter}\n")
                append("• Ministro Preopinante: ${ruling.reportingJudge}\n")
                append("• Síntesis: ${ruling.abstractText}\n")
                append("• Criterio del Tribunal (Ratio Decidendi): ${ruling.courtRatioDecidendi}\n")
                append("• Argumentos de las Partes: ${ruling.partiesArguments}\n")
                append("• Artículos Aplicados: ${ruling.matchedArticles.joinToString(", ")}\n")
                if (!userQuery.isNullOrBlank()) {
                    append("\nPregunta específica del letrado: \"$userQuery\"\n")
                }
                append("\nEstructura tu análisis destacando:")
                append("\n1. La regla de derecho consagrada (Ratio Decidendi).")
                append("\n2. Cómo puede utilizarse este precedente en juicios similares en Paraguay.")
                append("\n3. Posibles excepciones o límites al criterio judicial.")
            }

            streamIntoState(
                model = jurisprudenceModel,
                prompt = prompt,
                targetState = _jurisprudenceUiState,
                timeoutError = "El análisis de jurisprudencia superó los 60 segundos. Por favor, reintente."
            )
        }
    }

    fun consultJurisprudenceTopic(topicQuery: String) {
        if (topicQuery.isBlank()) return
        _jurisprudenceUiState.value = AiQueryUiState.Loading

        viewModelScope.launch {
            val prompt = "Consulta doctrinaria sobre jurisprudencia de la CSJ de Paraguay: \"$topicQuery\".\n" +
                "Explica el criterio predominante de las Salas de la Corte Suprema, con mención de artículos aplicables de leyes paraguayas."

            streamIntoState(
                model = jurisprudenceModel,
                prompt = prompt,
                targetState = _jurisprudenceUiState,
                timeoutError = "Tiempo de espera agotado al consultar la API de Gemini."
            )
        }
    }

    /**
     * Consulta y explicación de una ley/decreto paraguayo para la página Base de Leyes (/base-legal).
     */
    fun explainParaguayanLawStream(law: ParaguayanLawEntry, question: String? = null) {
        _selectedLaw.value = law
        _lawExplanationUiState.value = AiQueryUiState.Loading

        viewModelScope.launch {
            val prompt = buildString {
                append("Explica con rigor jurídico para un abogado en Paraguay la norma: ${law.codeNumber} — ${law.title}.\n")
                append("Categoría: ${law.category}\n")
                append("Artículos clave: ${law.keyArticles.joinToString(", ")}\n")
                append("Portal oficial de referencia: ${law.officialUrl}\n")
                if (!question.isNullOrBlank()) {
                    append("Pregunta específica: \"$question\"\n")
                }
                append("Estructura la explicación en: 1) Ámbito de aplicación vigente, 2) Artículos y plazos esenciales, 3) Recomendación práctica en litigios en Paraguay.")
            }

            streamIntoState(
                model = jurisprudenceModel,
                prompt = prompt,
                targetState = _lawExplanationUiState,
                timeoutError = "El análisis normativo superó el límite de 60 segundos.",
                fallbackBuilder = {
                    "${law.codeNumber} — ${law.title}\n\n${law.summary}\n\nArtículos destacados:\n• ${law.keyArticles.joinToString("\n• ")}\n\nFuente oficial: ${law.officialUrl}"
                }
            )
        }
    }

    private suspend fun streamIntoState(
        model: com.google.firebase.ai.GenerativeModel,
        prompt: String,
        targetState: MutableStateFlow<AiQueryUiState>,
        timeoutError: String,
        fallbackBuilder: (suspend () -> String)? = null
    ) {
        val accumulated = StringBuilder()
        try {
            withTimeout(TIMEOUT_MILLIS) {
                model.generateContentStream(prompt).collect { chunk ->
                    val text = chunk.text.orEmpty()
                    accumulated.append(text)
                    targetState.value = AiQueryUiState.Streaming(accumulated.toString())
                }
            }
            if (accumulated.isNotBlank()) {
                targetState.value = AiQueryUiState.Success(accumulated.toString())
            } else if (fallbackBuilder != null) {
                targetState.value = AiQueryUiState.Success(fallbackBuilder())
            } else {
                targetState.value = AiQueryUiState.Error("El modelo Gemini devolvió una respuesta vacía.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini stream timed out", e)
            if (fallbackBuilder != null && accumulated.isBlank()) {
                targetState.value = AiQueryUiState.Success(fallbackBuilder())
            } else {
                targetState.value = AiQueryUiState.Error(timeoutError)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini stream failed", e)
            if (fallbackBuilder != null) {
                targetState.value = AiQueryUiState.Success(fallbackBuilder())
            } else {
                targetState.value = AiQueryUiState.Error(
                    e.localizedMessage ?: "Error al conectar con la API de Gemini."
                )
            }
        }
    }
}

package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.FacultyRecordEntity
import com.example.data.db.SavedCalculationEntity
import com.example.data.legal.LegalEngine
import com.example.data.model.FeeCalculationResult
import com.example.data.model.FeeVariables
import com.example.data.model.LaborSettlementResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CalculatorUiState(
    // Control de navegación por pestañas de Material 3
    val selectedTab: Int = 0, // 0: Ley 1376/88 Honorarios, 1: Ley 213/93 Laboral, 2: Historial Room

    // --- PESTAÑA 1: HONORARIOS PROFESIONALES (LEY N° 1376/88) ---
    val claimAmountInput: String = "50000000",
    val matter: String = "Civil y Comercial",
    val instance: String = "1ra Instancia (5% a 20%)",
    val clientName: String = "",
    val caseNumber: String = "",
    val jornalesCount: Int = 30, // Para trámites sin cuantía (Art. 44 Ley 1376/88)
    val isExtraordinaryWork: Boolean = false,
    val calculationResult: FeeCalculationResult? = null,

    // --- PESTAÑA 2: LIQUIDACIÓN LABORAL (LEY N° 213/93) ---
    val laborSalaryInput: String = "3512310", // Salario mínimo legal vigente
    val laborSeniorityYears: Int = 3,
    val laborSeniorityDays: Int = 185,
    val laborReason: String = "Despido Injustificado",
    val laborWorkerName: String = "",
    val laborEmployerName: String = "",
    val laborExtraHoursDay: Int = 8,
    val laborExtraHoursNight: Int = 2,
    val laborSettlementResult: LaborSettlementResult? = null,

    // Datos generales de referencia
    val currentJornalMinimo: Long = LegalEngine.CURRENT_JORNAL_MINIMO,
    val feedbackMessage: String? = null
)

/**
 * ViewModel que centraliza y gestiona las dos normativas principales de cálculo jurídico en Paraguay:
 * 1. Ley N° 1376/88 - Arancel de Abogados y Procuradores.
 * 2. Ley N° 213/93 - Código del Trabajo de la República del Paraguay (Liquidaciones de Despido/Renuncia).
 */
class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val facultyDao = db.facultyDao()
    private val calculationDao = db.calculationDao()

    val savedCalculations: StateFlow<List<SavedCalculationEntity>> = calculationDao
        .getAllCalculations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        performFeeCalculation()
        performLaborCalculation()
    }

    // --- CONTROL DE PESTAÑAS (MATERIAL 3 TABS) ---
    fun selectTab(tabIndex: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = tabIndex)
    }

    fun clearFeedback() {
        _uiState.value = _uiState.value.copy(feedbackMessage = null)
    }

    // --- MÉTODOS DE LA LEY 1376/88 (HONORARIOS) ---
    fun updateClaimAmount(input: String) {
        val sanitized = input.filter { it.isDigit() }
        _uiState.value = _uiState.value.copy(claimAmountInput = sanitized)
        performFeeCalculation()
    }

    fun updateMatter(matter: String) {
        _uiState.value = _uiState.value.copy(matter = matter)
        performFeeCalculation()
    }

    fun updateInstance(instance: String) {
        _uiState.value = _uiState.value.copy(instance = instance)
        performFeeCalculation()
    }

    fun updateClientName(name: String) {
        _uiState.value = _uiState.value.copy(clientName = name)
    }

    fun updateCaseNumber(number: String) {
        _uiState.value = _uiState.value.copy(caseNumber = number)
    }

    fun updateJornalesCount(count: Int) {
        _uiState.value = _uiState.value.copy(jornalesCount = count.coerceAtLeast(1))
        performFeeCalculation()
    }

    fun toggleExtraordinaryWork() {
        _uiState.value = _uiState.value.copy(isExtraordinaryWork = !_uiState.value.isExtraordinaryWork)
        performFeeCalculation()
    }

    fun performFeeCalculation() {
        val claimAmount = _uiState.value.claimAmountInput.toLongOrNull() ?: 0L
        val matter = _uiState.value.matter
        val instance = _uiState.value.instance
        val extraordinary = _uiState.value.isExtraordinaryWork

        val result = if (instance == "Sin Cuantía (Arts. 44 y ss.)") {
            val totalGs = _uiState.value.jornalesCount * LegalEngine.CURRENT_JORNAL_MINIMO
            val adjusted = if (extraordinary) (totalGs * 1.30).toLong() else totalGs
            FeeCalculationResult(
                title = "Honorario por Actuación sin Cuantía ($matter)",
                amountGuaranies = adjusted,
                percentageApplied = 0.0,
                rangeMinGs = (_uiState.value.jornalesCount * LegalEngine.CURRENT_JORNAL_MINIMO),
                rangeMaxGs = (_uiState.value.jornalesCount * LegalEngine.CURRENT_JORNAL_MINIMO * 2),
                legalArticle = "Arts. 44 y ss. Ley 1376/88 (${_uiState.value.jornalesCount} Jornales Mínimos)",
                modality = "Jornales fijos legales (Gs. ${LegalEngine.CURRENT_JORNAL_MINIMO}/día)",
                detailNotes = if (extraordinary) "Incluye recargo del 30% por labor compleja." else "Base legal sin cuantía pecuniaria fija."
            )
        } else {
            val baseResult = LegalEngine.calculateJudicialFee(
                claimAmountGs = claimAmount,
                matter = matter,
                instance = instance
            )
            if (extraordinary) {
                baseResult.copy(
                    amountGuaranies = (baseResult.amountGuaranies * 1.30).toLong(),
                    percentageApplied = baseResult.percentageApplied * 1.30,
                    detailNotes = "${baseResult.detailNotes} (Con recargo del 30% por labor extraordinaria)."
                )
            } else {
                baseResult
            }
        }

        _uiState.value = _uiState.value.copy(calculationResult = result)
    }

    fun saveFeeCalculationToRoom() {
        val result = _uiState.value.calculationResult ?: return
        viewModelScope.launch {
            val title = if (_uiState.value.clientName.isNotBlank()) {
                "${result.title} - ${_uiState.value.clientName}"
            } else {
                result.title
            }

            val claimAmount = _uiState.value.claimAmountInput.toLongOrNull() ?: 0L

            facultyDao.insertRecord(
                FacultyRecordEntity(
                    facultyCode = "honorarios",
                    title = title,
                    summary = "Cuantía: ${LegalEngine.formatGuaranies(claimAmount)} • ${result.modality}",
                    amountGs = result.amountGuaranies,
                    legalReference = result.legalArticle,
                    tags = "ley 1376/88, arancel, ${_uiState.value.matter.lowercase()}"
                )
            )

            calculationDao.insertCalculation(
                SavedCalculationEntity(
                    title = title,
                    facultyCode = "honorarios",
                    calculationType = "HONORARIOS_LEY_1376",
                    clientOrWorkerName = _uiState.value.clientName,
                    caseOrDocNumber = _uiState.value.caseNumber,
                    matterOrReason = _uiState.value.matter,
                    instanceOrSeniority = _uiState.value.instance,
                    baseAmountGs = claimAmount,
                    amountGs = result.amountGuaranies,
                    summary = "Cuantía: ${LegalEngine.formatGuaranies(claimAmount)} | Instancia: ${_uiState.value.instance}",
                    breakdownDetails = "Rango estimado: ${LegalEngine.formatGuaranies(result.rangeMinGs)} a ${LegalEngine.formatGuaranies(result.rangeMaxGs)} (${"%.1f".format(result.percentageApplied)}%)",
                    legalArticle = result.legalArticle
                )
            )

            _uiState.value = _uiState.value.copy(
                feedbackMessage = "Honorario profesional guardado con éxito en Room Database (Modo Offline)."
            )
        }
    }

    fun saveCalculationToRoom() = saveFeeCalculationToRoom()

    // --- MÉTODOS DE LA LEY 213/93 (LIQUIDACIÓN LABORAL) ---
    fun updateLaborSalary(input: String) {
        val sanitized = input.filter { it.isDigit() }
        _uiState.value = _uiState.value.copy(laborSalaryInput = sanitized)
        performLaborCalculation()
    }

    fun updateLaborSeniorityYears(years: Int) {
        _uiState.value = _uiState.value.copy(laborSeniorityYears = years.coerceAtLeast(0))
        performLaborCalculation()
    }

    fun updateLaborSeniorityDays(days: Int) {
        _uiState.value = _uiState.value.copy(laborSeniorityDays = days.coerceIn(0, 365))
        performLaborCalculation()
    }

    fun updateLaborReason(reason: String) {
        _uiState.value = _uiState.value.copy(laborReason = reason)
        performLaborCalculation()
    }

    fun updateLaborWorkerName(name: String) {
        _uiState.value = _uiState.value.copy(laborWorkerName = name)
    }

    fun updateLaborEmployerName(name: String) {
        _uiState.value = _uiState.value.copy(laborEmployerName = name)
    }

    fun updateLaborExtraHours(day: Int, night: Int) {
        _uiState.value = _uiState.value.copy(
            laborExtraHoursDay = day.coerceAtLeast(0),
            laborExtraHoursNight = night.coerceAtLeast(0)
        )
        performLaborCalculation()
    }

    fun performLaborCalculation() {
        val salary = _uiState.value.laborSalaryInput.toLongOrNull() ?: 0L
        val result = LegalEngine.calculateLaborSettlement(
            monthlySalaryGs = salary,
            seniorityYears = _uiState.value.laborSeniorityYears,
            seniorityDaysFraction = _uiState.value.laborSeniorityDays,
            departureReason = _uiState.value.laborReason,
            extraHoursDaytime = _uiState.value.laborExtraHoursDay,
            extraHoursNighttime = _uiState.value.laborExtraHoursNight
        )
        _uiState.value = _uiState.value.copy(laborSettlementResult = result)
    }

    fun saveLaborCalculationToRoom() {
        val result = _uiState.value.laborSettlementResult ?: return
        viewModelScope.launch {
            val title = if (_uiState.value.laborWorkerName.isNotBlank()) {
                "Liquidación: ${_uiState.value.laborWorkerName} (${result.reason})"
            } else {
                "Liquidación Laboral (${result.reason})"
            }

            val breakdown = "Preaviso: ${LegalEngine.formatGuaranies(result.preavisoGs)} (${result.preavisoDays}d) | " +
                "Indemnización: ${LegalEngine.formatGuaranies(result.indemnizacionGs)} (${result.indemnizacionDays}d) | " +
                "Aguinaldo: ${LegalEngine.formatGuaranies(result.aguinaldoProporcionalGs)} | " +
                "Vacaciones: ${LegalEngine.formatGuaranies(result.vacacionesProporcionalesGs)}"

            facultyDao.insertRecord(
                FacultyRecordEntity(
                    facultyCode = "laboral",
                    title = title,
                    summary = "Salario: ${LegalEngine.formatGuaranies(result.grossSalary)} • Total: ${LegalEngine.formatGuaranies(result.totalSettlementGs)}",
                    amountGs = result.totalSettlementGs,
                    legalReference = "Arts. 87, 91, 218 y 243 Ley 213/93 Código del Trabajo",
                    tags = "ley 213/93, laboral, despido, liquidacion"
                )
            )

            calculationDao.insertCalculation(
                SavedCalculationEntity(
                    title = title,
                    facultyCode = "laboral",
                    calculationType = "LIQUIDACION_LEY_213",
                    clientOrWorkerName = _uiState.value.laborWorkerName.ifEmpty { "Trabajador / Dependiente" },
                    caseOrDocNumber = _uiState.value.laborEmployerName.ifEmpty { "Exp. Laboral" },
                    matterOrReason = result.reason,
                    instanceOrSeniority = "${result.seniorityYears} años, ${result.seniorityDays} días",
                    baseAmountGs = result.grossSalary,
                    amountGs = result.totalSettlementGs,
                    summary = "Salario: ${LegalEngine.formatGuaranies(result.grossSalary)} | Antigüedad: ${result.seniorityYears}a ${result.seniorityDays}d",
                    breakdownDetails = breakdown,
                    legalArticle = "Arts. 87, 91, 218, 243 Ley 213/93"
                )
            )

            _uiState.value = _uiState.value.copy(
                feedbackMessage = "Liquidación laboral guardada exitosamente en Room Database."
            )
        }
    }

    fun deleteSavedCalculation(id: Int) {
        viewModelScope.launch {
            calculationDao.deleteCalculation(id)
            facultyDao.deleteRecord(id)
        }
    }

    /**
     * Carga un cálculo del historial de Room de vuelta en la calculadora interactiva
     * y sitúa automáticamente la pestaña correspondiente.
     */
    fun loadCalculationFromHistory(calculation: SavedCalculationEntity) {
        if (calculation.calculationType == "LIQUIDACION_LEY_213") {
            _uiState.value = _uiState.value.copy(
                selectedTab = 1, // Pestaña Laboral
                laborSalaryInput = calculation.baseAmountGs.toString(),
                laborReason = calculation.matterOrReason.ifEmpty { "Despido Injustificado" },
                laborWorkerName = calculation.clientOrWorkerName,
                laborEmployerName = calculation.caseOrDocNumber,
                feedbackMessage = "Liquidación laboral cargada desde el historial para continuar editando."
            )
            performLaborCalculation()
        } else {
            _uiState.value = _uiState.value.copy(
                selectedTab = 0, // Pestaña Honorarios
                claimAmountInput = calculation.baseAmountGs.toString(),
                matter = calculation.matterOrReason.ifEmpty { "Civil y Comercial" },
                instance = calculation.instanceOrSeniority.ifEmpty { "1ra Instancia (5% a 20%)" },
                clientName = calculation.clientOrWorkerName,
                caseNumber = calculation.caseOrDocNumber,
                feedbackMessage = "Cálculo de honorarios cargado desde el historial para continuar editando."
            )
            performFeeCalculation()
        }
    }
}

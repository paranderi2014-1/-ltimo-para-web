package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.SavedPromptEntity
import com.example.data.legal.LexiaPromptArea
import com.example.data.legal.LexiaPromptCatalog
import com.example.data.legal.LexiaPromptEngine
import com.example.data.legal.LexiaPromptTemplate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class LexiaPromptSectionTab(val label: String) {
    HOME("Inicio LexiaPrompt"),
    GENERATOR("Generador"),
    TEMPLATES("Plantillas"),
    SAVED("Mis Prompts"),
    SOURCES("Fuentes Oficiales"),
    ETHICS("Guía Ética")
}

data class LexiaPromptUiState(
    val activeTab: LexiaPromptSectionTab = LexiaPromptSectionTab.HOME,
    val generatorStep: Int = 1,
    val selectedArea: LexiaPromptArea = LexiaPromptArea.CIVIL,
    val selectedTemplate: LexiaPromptTemplate = LexiaPromptCatalog.templates.first(),
    val selectedRole: String = LexiaPromptCatalog.professionalRoles.first(),
    val customNormReference: String = "",
    val fieldValues: Map<String, String> = emptyMap(),
    val fieldErrors: Map<String, String> = emptyMap(),
    val generatedPrompt: String = "",
    val templateSearchQuery: String = "",
    val templateAreaFilter: String = "Todas",
    val previewTemplateModal: LexiaPromptTemplate? = null,
    val savedSearchQuery: String = "",
    val savedAreaFilter: String = "Todas",
    val dailyTipIndex: Int = 0,
    val feedbackMessage: String? = null
)

class LexiaPromptViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val savedPromptDao = db.savedPromptDao()

    val savedPrompts: StateFlow<List<SavedPromptEntity>> = savedPromptDao
        .getAllPrompts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(LexiaPromptUiState())
    val uiState: StateFlow<LexiaPromptUiState> = _uiState.asStateFlow()

    fun selectTab(tab: LexiaPromptSectionTab) {
        _uiState.value = _uiState.value.copy(activeTab = tab)
    }

    fun startNewPromptWizard() {
        val defaultArea = LexiaPromptArea.CIVIL
        val defaultTemplate = LexiaPromptCatalog.templates.first { it.area == defaultArea }
        _uiState.value = _uiState.value.copy(
            activeTab = LexiaPromptSectionTab.GENERATOR,
            generatorStep = 1,
            selectedArea = defaultArea,
            selectedTemplate = defaultTemplate,
            fieldValues = emptyMap(),
            fieldErrors = emptyMap(),
            customNormReference = "",
            generatedPrompt = ""
        )
    }

    fun selectArea(area: LexiaPromptArea, advanceStep: Boolean = false) {
        val firstTemplate = LexiaPromptCatalog.templates.first { it.area == area }
        _uiState.value = _uiState.value.copy(
            selectedArea = area,
            selectedTemplate = firstTemplate,
            fieldValues = emptyMap(),
            fieldErrors = emptyMap(),
            generatorStep = if (advanceStep) 2 else _uiState.value.generatorStep
        )
    }

    fun selectTemplateForWizard(template: LexiaPromptTemplate, goToStep3: Boolean = true) {
        _uiState.value = _uiState.value.copy(
            activeTab = LexiaPromptSectionTab.GENERATOR,
            selectedArea = template.area,
            selectedTemplate = template,
            fieldValues = emptyMap(),
            fieldErrors = emptyMap(),
            previewTemplateModal = null,
            generatorStep = if (goToStep3) 3 else 2
        )
    }

    fun goToGeneratorStep(step: Int) {
        _uiState.value = _uiState.value.copy(
            generatorStep = step.coerceIn(1, 4),
            fieldErrors = emptyMap()
        )
    }

    fun updateRole(role: String) {
        _uiState.value = _uiState.value.copy(selectedRole = role)
    }

    fun updateCustomNormReference(norm: String) {
        _uiState.value = _uiState.value.copy(customNormReference = norm)
    }

    fun updateFieldValue(key: String, value: String) {
        val updatedValues = _uiState.value.fieldValues.toMutableMap().apply { put(key, value) }
        val updatedErrors = _uiState.value.fieldErrors.toMutableMap().apply { remove(key) }
        _uiState.value = _uiState.value.copy(
            fieldValues = updatedValues,
            fieldErrors = updatedErrors
        )
    }

    fun validateAndGeneratePrompt() {
        val current = _uiState.value
        val errors = mutableMapOf<String, String>()
        current.selectedTemplate.fields.forEach { field ->
            if (field.required && current.fieldValues[field.key].isNullOrBlank()) {
                errors[field.key] = "Campo obligatorio: completá ${field.label.lowercase()}."
            }
        }
        if (errors.isNotEmpty()) {
            _uiState.value = current.copy(
                fieldErrors = errors,
                feedbackMessage = "Completá los ${errors.size} campo(s) obligatorio(s) para generar el prompt."
            )
            return
        }

        val promptText = LexiaPromptEngine.buildPrompt(
            template = current.selectedTemplate,
            fieldValues = current.fieldValues,
            selectedRole = current.selectedRole,
            customNormReference = current.customNormReference
        )
        _uiState.value = current.copy(
            fieldErrors = emptyMap(),
            generatedPrompt = promptText,
            generatorStep = 4
        )
    }

    fun saveCurrentPrompt(ownerUser: String) {
        val current = _uiState.value
        if (current.generatedPrompt.isBlank()) return
        val summary = current.selectedTemplate.fields
            .take(3)
            .mapNotNull { spec ->
                val v = current.fieldValues[spec.key]?.trim().orEmpty()
                if (v.isNotEmpty()) "${spec.label}: $v" else null
            }
            .joinToString(" • ")
            .ifEmpty { current.selectedTemplate.shortDescription }

        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val normalizedOwner = ownerUser.trim().ifEmpty { "Usuario LEX IA" }

        viewModelScope.launch {
            savedPromptDao.insertPrompt(
                SavedPromptEntity(
                    ownerUser = normalizedOwner,
                    area = current.selectedTemplate.area.filterChipLabel,
                    promptType = current.selectedTemplate.title,
                    templateId = current.selectedTemplate.id,
                    dateLabel = dateStr,
                    caseDataSummary = summary,
                    generatedPromptText = current.generatedPrompt
                )
            )
            _uiState.value = _uiState.value.copy(
                feedbackMessage = "Prompt guardado en Mis Prompts ($normalizedOwner)."
            )
        }
    }

    fun updateSavedPrompt(item: SavedPromptEntity, newTitle: String, newText: String) {
        if (newText.isBlank()) return
        viewModelScope.launch {
            savedPromptDao.updatePrompt(
                item.copy(
                    promptType = newTitle.trim().ifEmpty { item.promptType },
                    generatedPromptText = newText.trim()
                )
            )
            _uiState.value = _uiState.value.copy(feedbackMessage = "Prompt actualizado en base de datos.")
        }
    }

    fun deleteSavedPrompt(id: Int) {
        viewModelScope.launch {
            savedPromptDao.deletePrompt(id)
            _uiState.value = _uiState.value.copy(feedbackMessage = "Prompt eliminado.")
        }
    }

    fun updateTemplateSearch(query: String) {
        _uiState.value = _uiState.value.copy(templateSearchQuery = query)
    }

    fun updateTemplateAreaFilter(areaFilter: String) {
        _uiState.value = _uiState.value.copy(templateAreaFilter = areaFilter)
    }

    fun openTemplatePreview(template: LexiaPromptTemplate?) {
        _uiState.value = _uiState.value.copy(previewTemplateModal = template)
    }

    fun updateSavedSearch(query: String) {
        _uiState.value = _uiState.value.copy(savedSearchQuery = query)
    }

    fun updateSavedAreaFilter(areaFilter: String) {
        _uiState.value = _uiState.value.copy(savedAreaFilter = areaFilter)
    }

    fun nextDailyTip() {
        val next = (_uiState.value.dailyTipIndex + 1) % LexiaPromptCatalog.dailyTips.size
        _uiState.value = _uiState.value.copy(dailyTipIndex = next)
    }

    fun notifyPromptCopied() {
        _uiState.value = _uiState.value.copy(feedbackMessage = "Prompt copiado")
    }

    fun clearFeedback() {
        _uiState.value = _uiState.value.copy(feedbackMessage = null)
    }
}

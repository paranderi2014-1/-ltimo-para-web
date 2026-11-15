package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.JudicialEventEntity
import com.example.data.db.LegalCaseEntity
import com.example.data.db.LegalContactEntity
import com.example.data.db.UserPreferencesEntity
import com.example.data.legal.LegalWorkspaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel para la gestión integral de casos (/dashboard, /expedientes, /detalle-caso, /nuevo-caso),
 * calendario judicial (/calendario), directorio de contactos (/contactos), reportes (/reportes)
 * y configuración (/configuracion).
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class WorkspaceViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = LegalWorkspaceRepository(
        caseDao = db.legalCaseDao(),
        eventDao = db.judicialEventDao(),
        contactDao = db.legalContactDao(),
        prefsDao = db.userPreferencesDao()
    )

    val cases: StateFlow<List<LegalCaseEntity>> = repository.allCases
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<JudicialEventEntity>> = repository.allEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contacts: StateFlow<List<LegalContactEntity>> = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preferences: StateFlow<UserPreferencesEntity> = repository.preferences
        .map { it ?: UserPreferencesEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferencesEntity())

    private val _selectedCaseId = MutableStateFlow<Int?>(null)
    val selectedCaseId: StateFlow<Int?> = _selectedCaseId.asStateFlow()

    val selectedCase: StateFlow<LegalCaseEntity?> = _selectedCaseId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.observeCase(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _workspaceFeedback = MutableStateFlow<String?>(null)
    val workspaceFeedback: StateFlow<String?> = _workspaceFeedback.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    fun selectCase(caseId: Int) {
        _selectedCaseId.value = caseId
    }

    fun clearFeedback() {
        _workspaceFeedback.value = null
    }

    fun addCase(caseEntity: LegalCaseEntity, onCreated: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.insertCase(caseEntity)
            _selectedCaseId.value = id.toInt()
            _workspaceFeedback.value = "Expediente N° ${caseEntity.numeroExpediente} registrado en Room."
            onCreated(id)
        }
    }

    fun updateCase(caseEntity: LegalCaseEntity) {
        viewModelScope.launch {
            repository.updateCase(caseEntity)
            _workspaceFeedback.value = "Expediente actualizado."
        }
    }

    fun addDocumentToCase(caseEntity: LegalCaseEntity, documentName: String) {
        if (documentName.isBlank()) return
        val existing = caseEntity.documentosAsociados
            .split("|")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val updatedDocs = (existing + documentName.trim()).joinToString("|")
        viewModelScope.launch {
            repository.updateCase(caseEntity.copy(documentosAsociados = updatedDocs))
            _workspaceFeedback.value = "Documento '$documentName' adjuntado al caso."
        }
    }

    fun addTaskToCase(caseEntity: LegalCaseEntity, taskText: String) {
        if (taskText.isBlank()) return
        val existing = caseEntity.tareasPendientes
            .split("|")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val updatedTasks = (existing + taskText.trim()).joinToString("|")
        viewModelScope.launch {
            repository.updateCase(caseEntity.copy(tareasPendientes = updatedTasks))
            _workspaceFeedback.value = "Tarea añadida al expediente."
        }
    }

    fun deleteCase(id: Int) {
        viewModelScope.launch {
            repository.deleteCase(id)
            if (_selectedCaseId.value == id) _selectedCaseId.value = null
            _workspaceFeedback.value = "Expediente eliminado del repositorio local."
        }
    }

    fun addEvent(event: JudicialEventEntity) {
        viewModelScope.launch {
            repository.insertEvent(event)
            _workspaceFeedback.value = "Evento judicial '${event.title}' agendado."
        }
    }

    fun toggleEventCompleted(event: JudicialEventEntity) {
        viewModelScope.launch {
            repository.updateEvent(event.copy(isCompleted = !event.isCompleted))
        }
    }

    fun deleteEvent(id: Int) {
        viewModelScope.launch {
            repository.deleteEvent(id)
            _workspaceFeedback.value = "Evento eliminado del calendario judicial."
        }
    }

    fun addContact(contact: LegalContactEntity) {
        viewModelScope.launch {
            repository.insertContact(contact)
            _workspaceFeedback.value = "Contacto '${contact.fullName}' guardado en el directorio."
        }
    }

    fun deleteContact(id: Int) {
        viewModelScope.launch {
            repository.deleteContact(id)
            _workspaceFeedback.value = "Contacto eliminado."
        }
    }

    fun updatePreferences(prefs: UserPreferencesEntity) {
        viewModelScope.launch {
            repository.savePreferences(prefs)
            _workspaceFeedback.value = "Preferencias de LEX IA guardadas."
        }
    }

    fun setProfileMode(mode: String) {
        val current = preferences.value
        viewModelScope.launch {
            repository.savePreferences(current.copy(profileMode = mode))
            _workspaceFeedback.value = "Vista de trabajo cambiada a perfil $mode."
        }
    }

    fun toggleDarkTheme() {
        val current = preferences.value
        viewModelScope.launch {
            repository.savePreferences(current.copy(useDarkTheme = !current.useDarkTheme))
        }
    }
}

package com.example.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Entidad unificada para persistencia offline de las 12 facultades legales
 */
@Entity(tableName = "faculty_records")
data class FacultyRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val facultyCode: String,
    val title: String,
    val summary: String,
    val amountGs: Long = 0L,
    val legalReference: String,
    val tags: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface FacultyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: FacultyRecordEntity): Long

    @Query("SELECT * FROM faculty_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<FacultyRecordEntity>>

    @Query("SELECT * FROM faculty_records WHERE facultyCode = :facultyCode ORDER BY timestamp DESC")
    fun getRecordsByFaculty(facultyCode: String): Flow<List<FacultyRecordEntity>>

    @Query("SELECT COUNT(*) FROM faculty_records WHERE facultyCode = :facultyCode")
    fun getCountByFaculty(facultyCode: String): Flow<Int>

    @Query("DELETE FROM faculty_records WHERE id = :id")
    suspend fun deleteRecord(id: Int)

    @Query("DELETE FROM faculty_records WHERE facultyCode = :facultyCode")
    suspend fun clearFacultyRecords(facultyCode: String)

    @Query("DELETE FROM faculty_records")
    suspend fun clearAll()
}

/**
 * Entidad de cálculos previos (honorarios Ley 1376/88 y liquidaciones laborales Ley 213/93)
 */
@Entity(tableName = "saved_calculations")
data class SavedCalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val facultyCode: String = "honorarios",
    val calculationType: String = "HONORARIOS_LEY_1376",
    val clientOrWorkerName: String = "",
    val caseOrDocNumber: String = "",
    val matterOrReason: String = "",
    val instanceOrSeniority: String = "",
    val baseAmountGs: Long = 0L,
    val amountGs: Long = 0L,
    val summary: String = "",
    val breakdownDetails: String = "",
    val legalArticle: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface CalculationDao {
    @Query("SELECT * FROM saved_calculations ORDER BY timestamp DESC")
    fun getAllCalculations(): Flow<List<SavedCalculationEntity>>

    @Query("SELECT * FROM saved_calculations WHERE calculationType = :type ORDER BY timestamp DESC")
    fun getCalculationsByType(type: String): Flow<List<SavedCalculationEntity>>

    @Query("SELECT * FROM saved_calculations WHERE id = :id")
    suspend fun getCalculationById(id: Int): SavedCalculationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculation(item: SavedCalculationEntity): Long

    @Query("DELETE FROM saved_calculations WHERE id = :id")
    suspend fun deleteCalculation(id: Int)

    @Query("DELETE FROM saved_calculations")
    suspend fun clearAll()
}

/**
 * Expedientes jurídicos gestionados (/dashboard, /expedientes, /detalle-caso, /nuevo-caso)
 */
@Entity(tableName = "legal_cases")
data class LegalCaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val numeroExpediente: String,
    val caratula: String,
    val fuero: String,              // Civil y Comercial, Laboral, Penal, Niñez, Contencioso
    val circunscripcion: String,    // Capital, Central, Alto Paraná, Itapúa, etc.
    val juzgado: String,
    val secretaria: String,
    val estadoProcesal: String,     // En trámite, Etapa Probatoria, Autos para Sentencia, etc.
    val riesgoNivel: String,        // Alto, Medio, Bajo
    val clienteNombre: String,
    val abogadoResponsable: String,
    val fechaIngreso: String,
    val proximoVencimiento: String,
    val diasRestantes: Int = 5,
    val resumenHechos: String,
    val documentosAsociados: String = "", // Lista separada por "|"
    val tareasPendientes: String = "",    // Lista separada por "|"
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface LegalCaseDao {
    @Query("SELECT * FROM legal_cases ORDER BY createdAt DESC")
    fun getAllCases(): Flow<List<LegalCaseEntity>>

    @Query("SELECT COUNT(*) FROM legal_cases")
    suspend fun getCasesCount(): Int

    @Query("SELECT * FROM legal_cases WHERE id = :id")
    fun getCaseById(id: Int): Flow<LegalCaseEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(item: LegalCaseEntity): Long

    @Update
    suspend fun updateCase(item: LegalCaseEntity)

    @Query("DELETE FROM legal_cases WHERE id = :id")
    suspend fun deleteCase(id: Int)
}

/**
 * Eventos del Calendario Judicial (/calendario)
 */
@Entity(tableName = "judicial_events")
data class JudicialEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val caseId: Int? = null,
    val caseNumber: String,
    val title: String,
    val eventType: String, // Audiencia, Vencimiento, Notificación, Diligencia
    val dateStr: String,   // dd/MM/yyyy
    val timeStr: String,   // HH:mm hs
    val location: String,
    val notes: String = "",
    val isCompleted: Boolean = false
)

@Dao
interface JudicialEventDao {
    @Query("SELECT * FROM judicial_events ORDER BY id DESC")
    fun getAllEvents(): Flow<List<JudicialEventEntity>>

    @Query("SELECT COUNT(*) FROM judicial_events")
    suspend fun getEventsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(item: JudicialEventEntity): Long

    @Update
    suspend fun updateEvent(item: JudicialEventEntity)

    @Query("DELETE FROM judicial_events WHERE id = :id")
    suspend fun deleteEvent(id: Int)
}

/**
 * Directorio de Contactos Jurídicos (/contactos)
 */
@Entity(tableName = "legal_contacts")
data class LegalContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val role: String, // Cliente, Juzgado, Fiscalía, Abogado
    val organization: String,
    val phone: String,
    val email: String,
    val address: String = "",
    val matriculaOrRuc: String = "",
    val notes: String = ""
)

@Dao
interface LegalContactDao {
    @Query("SELECT * FROM legal_contacts ORDER BY fullName ASC")
    fun getAllContacts(): Flow<List<LegalContactEntity>>

    @Query("SELECT COUNT(*) FROM legal_contacts")
    suspend fun getContactsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(item: LegalContactEntity): Long

    @Query("DELETE FROM legal_contacts WHERE id = :id")
    suspend fun deleteContact(id: Int)
}

/**
 * Preferencias de Usuario y Configuración de Alertas (/configuracion)
 */
@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey val id: Int = 1,
    val lawyerName: String = "Dr./Dra. Profesional LEX IA",
    val lawFirmName: String = "Estudio Jurídico LEX IA Paraguay",
    val matriculaCsj: String = "Mat. CSJ N° 12.450",
    val profileMode: String = "Profesional", // "General" o "Profesional"
    val alertsEnabled: Boolean = true,
    val alertSchedule: String = "07:01, 09:30 y 13:01 hs (PY)",
    val daysAdvanceWarning: Int = 3,
    val useDarkTheme: Boolean = false
)

@Dao
interface UserPreferencesDao {
    @Query("SELECT * FROM user_preferences WHERE id = 1")
    fun observePreferences(): Flow<UserPreferencesEntity?>

    @Query("SELECT * FROM user_preferences WHERE id = 1")
    suspend fun getPreferencesOnce(): UserPreferencesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePreferences(prefs: UserPreferencesEntity)
}

/**
 * Prompts jurídicos generados y guardados por usuario en LexiaPrompt (/lexiaprompt)
 */
@Entity(tableName = "saved_prompts")
data class SavedPromptEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ownerUser: String,
    val area: String,
    val promptType: String,
    val templateId: String,
    val dateLabel: String,
    val caseDataSummary: String,
    val generatedPromptText: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface SavedPromptDao {
    @Query("SELECT * FROM saved_prompts ORDER BY createdAt DESC")
    fun getAllPrompts(): Flow<List<SavedPromptEntity>>

    @Query("SELECT * FROM saved_prompts WHERE ownerUser = :ownerUser ORDER BY createdAt DESC")
    fun getPromptsByUser(ownerUser: String): Flow<List<SavedPromptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrompt(prompt: SavedPromptEntity): Long

    @Update
    suspend fun updatePrompt(prompt: SavedPromptEntity)

    @Query("DELETE FROM saved_prompts WHERE id = :id")
    suspend fun deletePrompt(id: Int)
}

@Database(
    entities = [
        FacultyRecordEntity::class,
        SavedCalculationEntity::class,
        LegalCaseEntity::class,
        JudicialEventEntity::class,
        LegalContactEntity::class,
        UserPreferencesEntity::class,
        SavedPromptEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun facultyDao(): FacultyDao
    abstract fun calculationDao(): CalculationDao
    abstract fun legalCaseDao(): LegalCaseDao
    abstract fun judicialEventDao(): JudicialEventDao
    abstract fun legalContactDao(): LegalContactDao
    abstract fun userPreferencesDao(): UserPreferencesDao
    abstract fun savedPromptDao(): SavedPromptDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lex_ia_paraguay.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

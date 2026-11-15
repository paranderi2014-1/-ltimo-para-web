package com.example.data.legal

import com.example.data.db.JudicialEventDao
import com.example.data.db.JudicialEventEntity
import com.example.data.db.LegalCaseDao
import com.example.data.db.LegalCaseEntity
import com.example.data.db.LegalContactDao
import com.example.data.db.LegalContactEntity
import com.example.data.db.UserPreferencesDao
import com.example.data.db.UserPreferencesEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio unificado para el espacio de trabajo legal en Room (Casos, Calendario, Contactos, Preferencias).
 */
class LegalWorkspaceRepository(
    private val caseDao: LegalCaseDao,
    private val eventDao: JudicialEventDao,
    private val contactDao: LegalContactDao,
    private val prefsDao: UserPreferencesDao
) {
    val allCases: Flow<List<LegalCaseEntity>> = caseDao.getAllCases()
    val allEvents: Flow<List<JudicialEventEntity>> = eventDao.getAllEvents()
    val allContacts: Flow<List<LegalContactEntity>> = contactDao.getAllContacts()
    val preferences: Flow<UserPreferencesEntity?> = prefsDao.observePreferences()

    fun observeCase(id: Int): Flow<LegalCaseEntity?> = caseDao.getCaseById(id)

    suspend fun insertCase(caseEntity: LegalCaseEntity): Long = caseDao.insertCase(caseEntity)

    suspend fun updateCase(caseEntity: LegalCaseEntity) = caseDao.updateCase(caseEntity)

    suspend fun deleteCase(id: Int) = caseDao.deleteCase(id)

    suspend fun insertEvent(event: JudicialEventEntity): Long = eventDao.insertEvent(event)

    suspend fun updateEvent(event: JudicialEventEntity) = eventDao.updateEvent(event)

    suspend fun deleteEvent(id: Int) = eventDao.deleteEvent(id)

    suspend fun insertContact(contact: LegalContactEntity): Long = contactDao.insertContact(contact)

    suspend fun deleteContact(id: Int) = contactDao.deleteContact(id)

    suspend fun savePreferences(prefs: UserPreferencesEntity) = prefsDao.savePreferences(prefs)

    suspend fun seedInitialDataIfEmpty() {
        if (prefsDao.getPreferencesOnce() == null) {
            prefsDao.savePreferences(UserPreferencesEntity())
        }

        if (caseDao.getCasesCount() == 0) {
            val initialCases = listOf(
                LegalCaseEntity(
                    numeroExpediente = "145/2025",
                    caratula = "BANCO CONTINENTAL S.A.E.C.A. C/ DISTRIBUIDORA DEL ESTE S.R.L. S/ JUICIO EJECUTIVO",
                    fuero = "Civil y Comercial",
                    circunscripcion = "Capital (Asunción)",
                    juzgado = "Juzgado 1ra Inst. Civil y Comercial 3er Turno",
                    secretaria = "Secretaría N° 5",
                    estadoProcesal = "Intimación y Embargo",
                    riesgoNivel = "Alto",
                    clienteNombre = "Banco Continental S.A.E.C.A.",
                    abogadoResponsable = "Estudio LEX IA",
                    fechaIngreso = "15/02/2025",
                    proximoVencimiento = "18/11/2026",
                    diasRestantes = 3,
                    resumenHechos = "Cobro compulsivo de pagaré a la orden vencido por Gs. 150.000.000. Mandamiento de intimación y embargo ejecutivo librado (Art. 443 C.P.C.).",
                    documentosAsociados = "Pagaré Original.pdf|Poder General Judicial.pdf|A.I. N° 412 Mandamiento.pdf",
                    tareasPendientes = "Diligenciar mandamiento con Oficial de Justicia|Solicitar oficio a DGRP"
                ),
                LegalCaseEntity(
                    numeroExpediente = "892/2024",
                    caratula = "CARLOS ALBERTO BENÍTEZ C/ TRANSPORTE METROPOLITANO S.A. S/ COBRO LABORAL",
                    fuero = "Laboral",
                    circunscripcion = "Capital (Asunción)",
                    juzgado = "Juzgado 1ra Inst. del Trabajo 2do Turno",
                    secretaria = "Secretaría N° 3",
                    estadoProcesal = "Etapa Probatoria",
                    riesgoNivel = "Medio",
                    clienteNombre = "Carlos Alberto Benítez",
                    abogadoResponsable = "Estudio LEX IA",
                    fechaIngreso = "10/08/2024",
                    proximoVencimiento = "22/11/2026",
                    diasRestantes = 7,
                    resumenHechos = "Demanda de indemnización por despido injustificado, falta de aporte al IPS y horas extras (Arts. 84, 91 y 234 Ley 213/93).",
                    documentosAsociados = "Demanda Laboral.pdf|Liquidación Ley 213-93.pdf|Extracto IPS.pdf",
                    tareasPendientes = "Preparar pliego de absolución de posiciones|Notificar a testigos por cédula"
                ),
                LegalCaseEntity(
                    numeroExpediente = "512/2023",
                    caratula = "AGROGANADERA DEL CHACO S.A. C/ CONSORCIO VIAL CHAQUEÑO S/ CUMPLIMIENTO DE CONTRATO",
                    fuero = "Civil y Comercial",
                    circunscripcion = "Capital (Asunción)",
                    juzgado = "Juzgado 1ra Inst. Civil y Comercial 6to Turno",
                    secretaria = "Secretaría N° 11",
                    estadoProcesal = "Traslado de Excepciones",
                    riesgoNivel = "Alto",
                    clienteNombre = "Agroganadera del Chaco S.A.",
                    abogadoResponsable = "Estudio LEX IA",
                    fechaIngreso = "22/05/2023",
                    proximoVencimiento = "16/11/2026",
                    diasRestantes = 2,
                    resumenHechos = "Cumplimiento de contrato de obra e indemnización de daños. Corre traslado de excepciones previas de incompetencia (Art. 235 C.P.C.).",
                    documentosAsociados = "Contrato de Obra.pdf|A.I. N° 98 Traslado.pdf|Pericia Técnica.pdf",
                    tareasPendientes = "Contestar traslado antes de las 48 hs|Adjuntar cláusula de prórroga de jurisdicción"
                ),
                LegalCaseEntity(
                    numeroExpediente = "334/2025",
                    caratula = "MARÍA ELENA GÓMEZ C/ JORGE LUIS MENDOZA S/ ASISTENCIA ALIMENTICIA",
                    fuero = "Niñez y Adolescencia",
                    circunscripcion = "Central (San Lorenzo)",
                    juzgado = "Juzgado de la Niñez y Adolescencia 1er Turno",
                    secretaria = "Secretaría N° 1",
                    estadoProcesal = "Autos para Sentencia",
                    riesgoNivel = "Bajo",
                    clienteNombre = "María Elena Gómez",
                    abogadoResponsable = "Estudio LEX IA",
                    fechaIngreso = "04/03/2025",
                    proximoVencimiento = "30/11/2026",
                    diasRestantes = 15,
                    resumenHechos = "Fijación de prestación de asistencia alimenticia conforme al Art. 97 y 185 de la Ley 1680/01. Informe socioambiental agregado.",
                    documentosAsociados = "Certificado de Nacimiento.pdf|Informe CODENI.pdf|Extracto BNF.pdf",
                    tareasPendientes = "Urge dictado de Sentencia Definitiva"
                )
            )
            initialCases.forEach { caseDao.insertCase(it) }
        }

        if (eventDao.getEventsCount() == 0) {
            val initialEvents = listOf(
                JudicialEventEntity(
                    caseNumber = "512/2023",
                    title = "Vencimiento traslado excepciones previas (Art. 235 CPC)",
                    eventType = "Vencimiento",
                    dateStr = "16/11/2026",
                    timeStr = "09:00 hs",
                    location = "Juzgado Civil 6to Turno - Palacio de Justicia Asunción",
                    notes = "Plazo perentorio improrrogable. Presentar vía expediente electrónico CSJ."
                ),
                JudicialEventEntity(
                    caseNumber = "145/2025",
                    title = "Diligencia de intimación de pago y embargo ejecutivo",
                    eventType = "Diligencia",
                    dateStr = "18/11/2026",
                    timeStr = "10:30 hs",
                    location = "Ciudad del Este / Oficialía de Justicia",
                    notes = "Coordinar con Oficial de Justicia designado en autos."
                ),
                JudicialEventEntity(
                    caseNumber = "892/2024",
                    title = "Audiencia de absolución de posiciones y testifical",
                    eventType = "Audiencia",
                    dateStr = "22/11/2026",
                    timeStr = "09:30 hs",
                    location = "Juzgado Laboral 2do Turno - Sala de Audiencias 3",
                    notes = "Comparecencia obligatoria del actor y representante legal bajo apercibimiento Art. 138 CPT."
                )
            )
            initialEvents.forEach { eventDao.insertEvent(it) }
        }

        if (contactDao.getContactsCount() == 0) {
            val initialContacts = listOf(
                LegalContactEntity(
                    fullName = "Palacio de Justicia — Mesa de Entrada CSJ",
                    role = "Juzgado",
                    organization = "Corte Suprema de Justicia",
                    phone = "(021) 439-4000",
                    email = "mesadeentrada@pj.gov.py",
                    address = "Testanova y Mariano Roque Alonso, Sajonia, Asunción",
                    matriculaOrRuc = "80001679-4",
                    notes = "Atención de 07:00 a 13:00 hs. Verificación en www.csj.gov.py/portal"
                ),
                LegalContactEntity(
                    fullName = "Banco Continental S.A.E.C.A. (Dpto. Jurídico)",
                    role = "Cliente",
                    organization = "Banca Corporativa",
                    phone = "(021) 618-3000",
                    email = "legales@bancontinental.com.py",
                    address = "Avda. Mariscal López N° 1812, Asunción",
                    matriculaOrRuc = "80001234-5",
                    notes = "Cliente corporativo - Cartera de juicios ejecutivos."
                ),
                LegalContactEntity(
                    fullName = "Unidad Penal N° 4 — Fiscalía Sede 1",
                    role = "Fiscalía",
                    organization = "Ministerio Público del Paraguay",
                    phone = "(021) 415-6000",
                    email = "unidad4@ministeriopublico.gov.py",
                    address = "Chile y Jejuí, Asunción",
                    notes = "Causas penales preparatorias y medidas cautelares."
                ),
                LegalContactEntity(
                    fullName = "Dr. Marcos Villalba — Corresponsal Alto Paraná",
                    role = "Abogado",
                    organization = "Estudio Villalba & Asoc.",
                    phone = "(0981) 555-321",
                    email = "mvillalba@lexiapy.com",
                    address = "Avda. San Blas Km 3, Ciudad del Este",
                    matriculaOrRuc = "Mat. CSJ N° 19.840",
                    notes = "Diligenciamiento de exhortos y mandamientos en Alto Paraná."
                )
            )
            initialContacts.forEach { contactDao.insertContact(it) }
        }
    }
}

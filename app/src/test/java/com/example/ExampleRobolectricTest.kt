package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.AppDatabase
import com.example.data.db.LegalCaseEntity
import com.example.data.legal.LegalEngine
import com.example.util.LegalPdfGenerator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("LEX IA Paraguay", appName)
    }

    @Test
    fun `generate pdf reports for fee and labor settlement`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val feeResult = LegalEngine.calculateJudicialFee(50_000_000L, "Civil y Comercial", "1ra Instancia (5% a 20%)")
        val feePdf = LegalPdfGenerator.generateFeeReportPdf(
            context = context,
            result = feeResult,
            claimAmountGs = 50_000_000L,
            matter = "Civil y Comercial",
            instance = "1ra Instancia (5% a 20%)",
            clientName = "Cliente Prueba",
            caseNumber = "100/2026"
        )
        assertTrue(feePdf.exists())
        assertTrue(feePdf.length() > 100L)

        val laborResult = LegalEngine.calculateLaborSettlement(3_512_310L, 2, 10, "Despido Injustificado")
        val laborPdf = LegalPdfGenerator.generateLaborSettlementPdf(
            context = context,
            result = laborResult,
            workerName = "Juan Pérez",
            employerName = "Empresa S.A."
        )
        assertTrue(laborPdf.exists())
        assertTrue(laborPdf.length() > 100L)
    }

    @Test
    fun `room database persists legal cases`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val insertedId = db.legalCaseDao().insertCase(
                LegalCaseEntity(
                    numeroExpediente = "999/2026",
                    caratula = "PRUEBA C/ TEST S/ ORDINARIO",
                    fuero = "Civil y Comercial",
                    circunscripcion = "Capital",
                    juzgado = "Juzgado 1er Turno",
                    secretaria = "Sec. 1",
                    estadoProcesal = "En trámite",
                    riesgoNivel = "Medio",
                    clienteNombre = "Cliente Test",
                    abogadoResponsable = "LEX IA",
                    fechaIngreso = "14/11/2026",
                    proximoVencimiento = "30/11/2026",
                    resumenHechos = "Hechos de prueba"
                )
            )
            assertTrue(insertedId > 0)
            val all = db.legalCaseDao().getAllCases().first()
            assertEquals(1, all.size)
            assertEquals("999/2026", all.first().numeroExpediente)
        } finally {
            db.close()
        }
    }

    @Test
    fun `generate manual pdf report creates valid file`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manualPdf = LegalPdfGenerator.generateManualPdf(context)
        assertTrue(manualPdf.exists())
        assertTrue(manualPdf.length() > 100L)
    }

    @Test
    fun `room database persists updates and deletes saved prompts per user`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.savedPromptDao()
            val id = dao.insertPrompt(
                com.example.data.db.SavedPromptEntity(
                    ownerUser = "Dra. Pérez",
                    area = "Civil",
                    promptType = "Contrato de Alquiler",
                    templateId = "civil_contrato_alquiler",
                    dateLabel = "15/11/2026",
                    caseDataSummary = "Departamento • Asunción",
                    generatedPromptText = "Actúa como un abogado especializado en Civil paraguayo..."
                )
            )
            assertTrue(id > 0)
            val list = dao.getPromptsByUser("Dra. Pérez").first()
            assertEquals(1, list.size)
            dao.updatePrompt(list.first().copy(promptType = "Contrato de Alquiler Editado"))
            val updated = dao.getPromptsByUser("Dra. Pérez").first()
            assertEquals("Contrato de Alquiler Editado", updated.first().promptType)
            dao.deletePrompt(updated.first().id)
            assertTrue(dao.getPromptsByUser("Dra. Pérez").first().isEmpty())
        } finally {
            db.close()
        }
    }
}

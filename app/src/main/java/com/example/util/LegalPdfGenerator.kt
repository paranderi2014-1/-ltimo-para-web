package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.db.LegalCaseEntity
import com.example.data.legal.LegalEngine
import com.example.data.legal.LegalManualData
import com.example.data.legal.OfficialLegalSources
import com.example.data.model.FeeCalculationResult
import com.example.data.model.LaborSettlementResult
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generador nativo de Informes Legales en formato PDF (A4) para LEX IA Paraguay (www.lexiapy.com)
 * con soporte para compartir mediante FileProvider y Android Sharesheet.
 */
object LegalPdfGenerator {

    private const val PAGE_WIDTH = 595 // A4 width in points (72 dpi)
    private const val PAGE_HEIGHT = 842 // A4 height in points

    private fun getReportsDir(context: Context): File {
        val dir = File(context.cacheDir, "reports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun currentTimestampStr(): String {
        return SimpleDateFormat("dd/MM/yyyy HH:mm 'hs'", Locale("es", "PY")).format(Date())
    }

    fun generateFeeReportPdf(
        context: Context,
        result: FeeCalculationResult,
        claimAmountGs: Long,
        matter: String,
        instance: String,
        clientName: String,
        caseNumber: String
    ): File {
        val safeName = "LEX_IA_Honorarios_${System.currentTimeMillis()}.pdf"
        val outFile = File(getReportsDir(context), safeName)
        val pdfDocument = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            drawHeader(
                canvas = canvas,
                title = "INFORME DE HONORARIOS PROFESIONALES",
                subtitle = "Marco Normativo: Ley N° 1376/88 — Arancel de Abogados y Procuradores de Paraguay"
            )

            var y = 155f
            y = drawSectionTitle(canvas, "1. DATOS DEL EXPEDIENTE Y CLIENTE", y)
            y = drawKeyValue(canvas, "Cliente / Carátula:", clientName.ifBlank { "No especificado" }, y)
            y = drawKeyValue(canvas, "Expediente N°:", caseNumber.ifBlank { "En gestión / Sin número" }, y)
            y = drawKeyValue(canvas, "Fuero / Materia:", matter, y)
            y = drawKeyValue(canvas, "Instancia Procesal:", instance, y)
            y = drawKeyValue(
                canvas,
                "Cuantía Base del Litigio:",
                if (claimAmountGs > 0) LegalEngine.formatGuaranies(claimAmountGs) else "Actuación sin cuantía (Jornales)",
                y
            )

            y += 18f
            y = drawSectionTitle(canvas, "2. LIQUIDACIÓN ARANCELARIA CALCULADA", y)
            y = drawHighlightBox(
                canvas = canvas,
                label = "HONORARIO PROFESIONAL REGULADO ESTIMADO",
                value = LegalEngine.formatGuaranies(result.amountGuaranies),
                subValue = if (result.percentageApplied > 0.0) {
                    "Porcentaje aplicado: ${"%.1f".format(result.percentageApplied)}% • ${result.modality}"
                } else {
                    result.modality
                },
                y = y
            )

            y += 14f
            y = drawKeyValue(canvas, "Rango Mínimo Legal:", LegalEngine.formatGuaranies(result.rangeMinGs), y)
            y = drawKeyValue(canvas, "Rango Máximo Legal:", LegalEngine.formatGuaranies(result.rangeMaxGs), y)
            y = drawKeyValue(
                canvas,
                "Jornal Mínimo Vigente:",
                "${LegalEngine.formatGuaranies(LegalEngine.CURRENT_JORNAL_MINIMO)} (${LegalEngine.JORNAL_RESOLUTION})",
                y
            )

            y += 18f
            y = drawSectionTitle(canvas, "3. FUNDAMENTACIÓN JURÍDICA Y FUENTES OFICIALES", y)
            y = drawWrappedParagraph(canvas, "Norma aplicable: ${result.legalArticle}", y)
            y = drawWrappedParagraph(canvas, "Observación técnica: ${result.detailNotes}", y + 4f)
            y = drawWrappedParagraph(
                canvas,
                "Fuentes de verificación oficial: ${OfficialLegalSources.URL_BACN} | ${OfficialLegalSources.URL_CSJ_LEGISLACION}",
                y + 8f
            )

            drawFooter(canvas)
            pdfDocument.finishPage(page)

            FileOutputStream(outFile).use { fos ->
                pdfDocument.writeTo(fos)
            }
        } catch (_: IllegalStateException) {
            writeMinimalTextPdf(
                outFile = outFile,
                title = "INFORME DE HONORARIOS PROFESIONALES - LEX IA PARAGUAY",
                lines = listOf(
                    "Plataforma: ${OfficialLegalSources.PLATFORM_DOMAIN}",
                    "Cliente: ${clientName.ifBlank { "No especificado" }} | Exp.: ${caseNumber.ifBlank { "Sin numero" }}",
                    "Fuero: $matter | Instancia: $instance",
                    "Monto Regulado: ${LegalEngine.formatGuaranies(result.amountGuaranies)}",
                    "Norma: ${result.legalArticle}"
                )
            )
        } catch (_: UnsatisfiedLinkError) {
            writeMinimalTextPdf(
                outFile = outFile,
                title = "INFORME DE HONORARIOS PROFESIONALES - LEX IA PARAGUAY",
                lines = listOf(
                    "Plataforma: ${OfficialLegalSources.PLATFORM_DOMAIN}",
                    "Monto Regulado: ${LegalEngine.formatGuaranies(result.amountGuaranies)}",
                    "Norma: ${result.legalArticle}"
                )
            )
        } finally {
            runCatching { pdfDocument.close() }
        }
        return outFile
    }

    fun generateLaborSettlementPdf(
        context: Context,
        result: LaborSettlementResult,
        workerName: String,
        employerName: String
    ): File {
        val safeName = "LEX_IA_Liquidacion_Laboral_${System.currentTimeMillis()}.pdf"
        val outFile = File(getReportsDir(context), safeName)
        val pdfDocument = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            drawHeader(
                canvas = canvas,
                title = "INFORME DE LIQUIDACIÓN LABORAL",
                subtitle = "Marco Normativo: Ley N° 213/93 — Código del Trabajo de la República del Paraguay"
            )

            var y = 155f
            y = drawSectionTitle(canvas, "1. PARTES Y PARÁMETROS DE ANTIGÜEDAD", y)
            y = drawKeyValue(canvas, "Trabajador / Dependiente:", workerName.ifBlank { "No especificado" }, y)
            y = drawKeyValue(canvas, "Empleador / Razón Social:", employerName.ifBlank { "No especificado" }, y)
            y = drawKeyValue(canvas, "Causal de Desvinculación:", result.reason, y)
            y = drawKeyValue(canvas, "Antigüedad Computada:", "${result.seniorityYears} años y ${result.seniorityDays} días", y)
            y = drawKeyValue(canvas, "Salario Mensual Bruto:", LegalEngine.formatGuaranies(result.grossSalary), y)
            y = drawKeyValue(canvas, "Salario Diario (Art. 232):", LegalEngine.formatGuaranies(result.dailySalary), y)

            y += 16f
            y = drawSectionTitle(canvas, "2. DESGLOSE DE HABERES E INDEMNIZACIONES", y)
            y = drawKeyValue(canvas, "Preaviso (${result.preavisoDays} días):", LegalEngine.formatGuaranies(result.preavisoGs), y)
            y = drawKeyValue(canvas, "Indemnización (${result.indemnizacionDays} salarios):", LegalEngine.formatGuaranies(result.indemnizacionGs), y)
            y = drawKeyValue(canvas, "Aguinaldo Proporcional:", LegalEngine.formatGuaranies(result.aguinaldoProporcionalGs), y)
            y = drawKeyValue(canvas, "Vacaciones Causadas (${result.vacacionesDays} días):", LegalEngine.formatGuaranies(result.vacacionesProporcionalesGs), y)
            y = drawKeyValue(canvas, "Horas Extraordinarias:", LegalEngine.formatGuaranies(result.horasExtrasGs), y)

            y += 14f
            y = drawHighlightBox(
                canvas = canvas,
                label = "TOTAL LIQUIDACIÓN LABORAL A PERCIBIR",
                value = LegalEngine.formatGuaranies(result.totalSettlementGs),
                subValue = "Artículos aplicados: Arts. 87, 91, 218, 224, 232, 234 y 243 de la Ley N° 213/93",
                y = y
            )

            y += 18f
            y = drawWrappedParagraph(
                canvas,
                "Fuentes normativas verificables: ${OfficialLegalSources.URL_BACN} | ${OfficialLegalSources.URL_PJ}",
                y
            )

            drawFooter(canvas)
            pdfDocument.finishPage(page)

            FileOutputStream(outFile).use { fos ->
                pdfDocument.writeTo(fos)
            }
        } catch (_: IllegalStateException) {
            writeMinimalTextPdf(
                outFile = outFile,
                title = "INFORME DE LIQUIDACION LABORAL - LEX IA PARAGUAY",
                lines = listOf(
                    "Plataforma: ${OfficialLegalSources.PLATFORM_DOMAIN}",
                    "Trabajador: ${workerName.ifBlank { "No especificado" }} | Empleador: ${employerName.ifBlank { "No especificado" }}",
                    "Causal: ${result.reason}",
                    "Total Liquidacion: ${LegalEngine.formatGuaranies(result.totalSettlementGs)}",
                    "Marco: Ley 213/93 Codigo del Trabajo"
                )
            )
        } catch (_: UnsatisfiedLinkError) {
            writeMinimalTextPdf(
                outFile = outFile,
                title = "INFORME DE LIQUIDACION LABORAL - LEX IA PARAGUAY",
                lines = listOf(
                    "Plataforma: ${OfficialLegalSources.PLATFORM_DOMAIN}",
                    "Total Liquidacion: ${LegalEngine.formatGuaranies(result.totalSettlementGs)}"
                )
            )
        } finally {
            runCatching { pdfDocument.close() }
        }
        return outFile
    }

    fun generateActivityReportPdf(
        context: Context,
        cases: List<LegalCaseEntity>,
        calculationsCount: Int,
        eventsCount: Int
    ): File {
        val safeName = "LEX_IA_Reporte_Actividad_${System.currentTimeMillis()}.pdf"
        val outFile = File(getReportsDir(context), safeName)
        val pdfDocument = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            drawHeader(
                canvas = canvas,
                title = "REPORTE DE ACTIVIDAD JUDICIAL Y CARGA DE TRABAJO",
                subtitle = "Ecosistema Jurídico LEX IA Paraguay — ${OfficialLegalSources.PLATFORM_DOMAIN}"
            )

            var y = 155f
            y = drawSectionTitle(canvas, "1. RESUMEN EJECUTIVO DE EXPEDIENTES", y)
            y = drawKeyValue(canvas, "Total de Expedientes Registrados:", "${cases.size} causas", y)
            y = drawKeyValue(canvas, "Expedientes Riesgo Alto:", "${cases.count { it.riesgoNivel.equals("Alto", true) }} causas", y)
            y = drawKeyValue(canvas, "Cálculos Guardados (Room DB):", "$calculationsCount liquidaciones/aranceles", y)
            y = drawKeyValue(canvas, "Eventos en Calendario Judicial:", "$eventsCount audiencias/vencimientos", y)

            y += 16f
            y = drawSectionTitle(canvas, "2. DISTRIBUCIÓN POR FUERO JUDICIAL", y)
            val byFuero = cases.groupBy { it.fuero }
            if (byFuero.isEmpty()) {
                y = drawWrappedParagraph(canvas, "Sin expedientes cargados actualmente.", y)
            } else {
                byFuero.forEach { (fuero, list) ->
                    y = drawKeyValue(canvas, "$fuero:", "${list.size} expediente(s)", y)
                }
            }

            y += 16f
            y = drawSectionTitle(canvas, "3. DETALLE DE CAUSAS ACTIVAS", y)
            cases.take(8).forEach { c ->
                if (y < PAGE_HEIGHT - 90f) {
                    y = drawWrappedParagraph(
                        canvas,
                        "• Exp. ${c.numeroExpediente} (${c.fuero} - ${c.estadoProcesal}): ${c.caratula.take(80)}",
                        y
                    )
                    y += 4f
                }
            }

            drawFooter(canvas)
            pdfDocument.finishPage(page)

            FileOutputStream(outFile).use { fos ->
                pdfDocument.writeTo(fos)
            }
        } catch (_: IllegalStateException) {
            writeMinimalTextPdf(
                outFile = outFile,
                title = "REPORTE DE ACTIVIDAD JUDICIAL - LEX IA PARAGUAY",
                lines = listOf(
                    "Plataforma: ${OfficialLegalSources.PLATFORM_DOMAIN}",
                    "Total Expedientes: ${cases.size} | Calculos: $calculationsCount | Eventos: $eventsCount"
                )
            )
        } catch (_: UnsatisfiedLinkError) {
            writeMinimalTextPdf(
                outFile = outFile,
                title = "REPORTE DE ACTIVIDAD JUDICIAL - LEX IA PARAGUAY",
                lines = listOf(
                    "Plataforma: ${OfficialLegalSources.PLATFORM_DOMAIN}",
                    "Total Expedientes: ${cases.size}"
                )
            )
        } finally {
            runCatching { pdfDocument.close() }
        }
        return outFile
    }

    fun generateManualPdf(context: Context): File {
        val safeName = "LEX_IA_Manual_Completo_${System.currentTimeMillis()}.pdf"
        val outFile = File(getReportsDir(context), safeName)
        val pdfDocument = PdfDocument()
        try {
            val chunks = LegalManualData.sections.chunked(2)
            chunks.forEachIndexed { pageIdx, group ->
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIdx + 1).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas

                drawHeader(
                    canvas = canvas,
                    title = "MANUAL DE INSTRUCCIONES Y FUNCIONES",
                    subtitle = "Guía Completa LEX IA Paraguay (${OfficialLegalSources.PLATFORM_DOMAIN}) — Pág. ${pageIdx + 1}/${chunks.size}"
                )

                var y = 152f
                group.forEach { sec ->
                    if (y < PAGE_HEIGHT - 120f) {
                        y = drawSectionTitle(canvas, "${sec.number}. ${sec.title.uppercase()} (${sec.routeHint})", y)
                        y = drawWrappedParagraph(canvas, "Significado: ${sec.meaning}", y)
                        y += 3f
                        sec.containsList.take(2).forEach { item ->
                            if (y < PAGE_HEIGHT - 80f) {
                                y = drawWrappedParagraph(canvas, "• Contiene: $item", y)
                            }
                        }
                        sec.howToUseSteps.take(2).forEachIndexed { sIdx, step ->
                            if (y < PAGE_HEIGHT - 75f) {
                                y = drawWrappedParagraph(canvas, "Paso ${sIdx + 1}: $step", y)
                            }
                        }
                        y = drawWrappedParagraph(canvas, "Base normativa: ${sec.legalBasis}", y + 2f)
                        y += 14f
                    }
                }

                drawFooter(canvas)
                pdfDocument.finishPage(page)
            }

            FileOutputStream(outFile).use { fos ->
                pdfDocument.writeTo(fos)
            }
        } catch (_: IllegalStateException) {
            writeMinimalTextPdf(
                outFile = outFile,
                title = "MANUAL COMPLETO DE FUNCIONES - LEX IA PARAGUAY",
                lines = LegalManualData.sections.map { "${it.number}. ${it.title} (${it.routeHint})" }
            )
        } catch (_: UnsatisfiedLinkError) {
            writeMinimalTextPdf(
                outFile = outFile,
                title = "MANUAL COMPLETO DE FUNCIONES - LEX IA PARAGUAY",
                lines = LegalManualData.sections.map { "${it.number}. ${it.title}" }
            )
        } finally {
            runCatching { pdfDocument.close() }
        }
        return outFile
    }

    fun sharePdfFile(context: Context, pdfFile: File, subject: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(
                Intent.EXTRA_TEXT,
                "Informe legal generado desde LEX IA Paraguay (${OfficialLegalSources.PLATFORM_DOMAIN})."
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Compartir Informe Legal PDF"))
    }

    private fun drawHeader(canvas: android.graphics.Canvas, title: String, subtitle: String) {
        val navyPaint = Paint().apply { color = Color.parseColor("#0B2B4A") }
        val goldPaint = Paint().apply { color = Color.parseColor("#C9A86A") }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 118f, navyPaint)
        canvas.drawRect(0f, 118f, PAGE_WIDTH.toFloat(), 124f, goldPaint)

        val brandPaint = Paint().apply {
            color = Color.parseColor("#E8D5AE")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("LEX IA PARAGUAY  •  ${OfficialLegalSources.PLATFORM_DOMAIN}", 36f, 34f, brandPaint)

        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(title, 36f, 64f, titlePaint)

        val subPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 10.5f
        }
        canvas.drawText(subtitle, 36f, 86f, subPaint)
        canvas.drawText("Fecha de emisión: ${currentTimestampStr()}", 36f, 103f, subPaint)
    }

    private fun drawSectionTitle(canvas: android.graphics.Canvas, text: String, y: Float): Float {
        val paint = Paint().apply {
            color = Color.parseColor("#0B2B4A")
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(text, 36f, y, paint)
        val linePaint = Paint().apply {
            color = Color.parseColor("#C9A86A")
            strokeWidth = 1.5f
        }
        canvas.drawLine(36f, y + 5f, PAGE_WIDTH - 36f, y + 5f, linePaint)
        return y + 22f
    }

    private fun drawKeyValue(canvas: android.graphics.Canvas, key: String, value: String, y: Float): Float {
        val keyPaint = Paint().apply {
            color = Color.parseColor("#475569")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 10.5f
        }
        canvas.drawText(key, 36f, y, keyPaint)
        canvas.drawText(value.take(65), 210f, y, valPaint)
        return y + 18f
    }

    private fun drawHighlightBox(
        canvas: android.graphics.Canvas,
        label: String,
        value: String,
        subValue: String,
        y: Float
    ): Float {
        val bgPaint = Paint().apply { color = Color.parseColor("#F6F1E8") }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#C9A86A")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        canvas.drawRect(36f, y, PAGE_WIDTH - 36f, y + 72f, bgPaint)
        canvas.drawRect(36f, y, PAGE_WIDTH - 36f, y + 72f, borderPaint)

        val lblPaint = Paint().apply {
            color = Color.parseColor("#735A2D")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valPaint = Paint().apply {
            color = Color.parseColor("#0B2B4A")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint().apply {
            color = Color.parseColor("#334155")
            textSize = 9.5f
        }

        canvas.drawText(label, 50f, y + 20f, lblPaint)
        canvas.drawText(value, 50f, y + 46f, valPaint)
        canvas.drawText(subValue.take(85), 50f, y + 63f, subPaint)
        return y + 86f
    }

    private fun drawWrappedParagraph(canvas: android.graphics.Canvas, text: String, startY: Float): Float {
        val paint = Paint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 10f
        }
        val maxChars = 88
        var y = startY
        var remaining = text
        while (remaining.isNotEmpty()) {
            val chunk = if (remaining.length <= maxChars) remaining else {
                val split = remaining.lastIndexOf(' ', maxChars)
                if (split > 0) remaining.substring(0, split) else remaining.substring(0, maxChars)
            }
            canvas.drawText(chunk.trim(), 36f, y, paint)
            y += 15f
            remaining = remaining.removePrefix(chunk).trimStart()
        }
        return y
    }

    private fun drawFooter(canvas: android.graphics.Canvas) {
        val linePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }
        canvas.drawLine(36f, PAGE_HEIGHT - 55f, PAGE_WIDTH - 36f, PAGE_HEIGHT - 55f, linePaint)

        val footPaint = Paint().apply {
            color = Color.parseColor("#64748B")
            textSize = 8.5f
        }
        canvas.drawText(
            "Principio de Supervisión Humana: Documento auxiliar de cálculo. Requiere verificación del profesional matriculado.",
            36f,
            PAGE_HEIGHT - 38f,
            footPaint
        )
        canvas.drawText(
            "LEX IA PARAGUAY • ${OfficialLegalSources.PLATFORM_DOMAIN} • Plataforma Jurídica Integral",
            36f,
            PAGE_HEIGHT - 24f,
            footPaint
        )
    }

    private fun writeMinimalTextPdf(outFile: File, title: String, lines: List<String>) {
        fun escapePdf(text: String): String = text
            .replace("\\", "\\\\")
            .replace("(", "\\(")
            .replace(")", "\\)")
        val contentBuilder = StringBuilder("BT /F1 12 Tf 40 780 Td (${escapePdf(title)}) Tj ")
        lines.forEach { line ->
            contentBuilder.append("0 -18 Td (${escapePdf(line)}) Tj ")
        }
        contentBuilder.append("ET")
        val streamStr = contentBuilder.toString()
        val pdf = buildString {
            append("%PDF-1.4\n")
            append("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n")
            append("2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n")
            append("3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj\n")
            append("4 0 obj << /Length ${streamStr.length} >> stream\n$streamStr\nendstream endobj\n")
            append("5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n")
            append("trailer << /Root 1 0 R >>\n%%EOF\n")
        }
        outFile.writeText(pdf, Charsets.UTF_8)
    }
}

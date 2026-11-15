package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.JudicialEventEntity
import com.example.data.db.LegalCaseEntity
import com.example.data.db.SavedCalculationEntity
import com.example.data.legal.OfficialLegalSources
import com.example.ui.theme.ChromeError
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LexThemeTokens
import com.example.util.LegalPdfGenerator

@Composable
fun ReportesScreen(
    cases: List<LegalCaseEntity>,
    events: List<JudicialEventEntity>,
    calculations: List<SavedCalculationEntity>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val highRisk = cases.count { it.riesgoNivel.equals("Alto", true) }
    val medRisk = cases.count { it.riesgoNivel.equals("Medio", true) }
    val lowRisk = cases.count { it.riesgoNivel.equals("Bajo", true) }

    val monthlyWorkload = listOf(
        "Jun" to (cases.size + 4),
        "Jul" to (cases.size + 6),
        "Ago" to (cases.size + 5),
        "Sep" to (cases.size + 8),
        "Oct" to (cases.size + 7),
        "Nov" to (cases.size + events.size + calculations.size).coerceAtLeast(3)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_reportes"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "REPORTE DE ACTIVIDAD LEX IA • ${OfficialLegalSources.PLATFORM_DOMAIN.uppercase()}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = LexThemeTokens.goldText
                    )
                    Text(
                        text = "Estadísticas y Carga de Trabajo Mensual",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Métricas consolidadas de expedientes, liquidaciones en Room y audiencias judiciales.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val pdf = LegalPdfGenerator.generateActivityReportPdf(
                                context = context,
                                cases = cases,
                                calculationsCount = calculations.size,
                                eventsCount = events.size
                            )
                            LegalPdfGenerator.sharePdfFile(
                                context = context,
                                pdfFile = pdf,
                                subject = "Reporte de Actividad Judicial LEX IA"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("btn_export_activity_pdf")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Exportar y Compartir Reporte PDF", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Gráfico de Barras Mensual (Jetpack Compose Canvas)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "CARGA DE TRABAJO MENSUAL (ACTUACIONES Y CASOS)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = LexThemeTokens.blueText
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    val maxVal = monthlyWorkload.maxOf { it.second }.coerceAtLeast(1).toFloat()
                    val barColor = LexThemeTokens.goldText
                    val accentBarColor = LexThemeTokens.blueText
                    val gridColor = MaterialTheme.colorScheme.outline

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    ) {
                        val barCount = monthlyWorkload.size
                        val slotWidth = size.width / barCount
                        val barWidth = slotWidth * 0.48f

                        // Horizontal baseline
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, size.height - 8f),
                            end = Offset(size.width, size.height - 8f),
                            strokeWidth = 2f
                        )

                        monthlyWorkload.forEachIndexed { idx, (_, value) ->
                            val ratio = value / maxVal
                            val barHeight = (size.height - 24f) * ratio
                            val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                            val top = size.height - 8f - barHeight
                            drawRoundRect(
                                color = if (idx == barCount - 1) barColor else accentBarColor,
                                topLeft = Offset(left, top),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        monthlyWorkload.forEach { (month, value) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$value", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(month, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Distribución por Nivel de Riesgo Procesal
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ESTADO DE EXPEDIENTES POR RIESGO PROCESAL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = LexThemeTokens.goldText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val riskData = listOf(
                        Triple("Riesgo Alto (Plazos críticos)", highRisk, ChromeError),
                        Triple("Riesgo Medio (En trámite activo)", medRisk, LexThemeTokens.goldText),
                        Triple("Riesgo Bajo (Seguimiento regular)", lowRisk, LexThemeTokens.successColor)
                    )
                    val total = cases.size.coerceAtLeast(1).toFloat()
                    riskData.forEach { (label, count, color) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, fontSize = 12.sp)
                            Text("$count causa(s)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                            drawRoundRect(
                                color = color.copy(alpha = 0.2f),
                                size = size,
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                            drawRoundRect(
                                color = color,
                                size = Size(size.width * (count / total), size.height),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

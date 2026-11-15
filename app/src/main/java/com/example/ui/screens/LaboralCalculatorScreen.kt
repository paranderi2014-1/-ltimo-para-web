package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.legal.LegalEngine
import com.example.ui.theme.ChromeBlueAccent
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.ChromeBorderBright
import com.example.ui.theme.ChromeSilverBright
import com.example.ui.theme.ChromeSilverMuted
import com.example.ui.theme.ChromeSilverSatin
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurfaceContainer
import com.example.util.LegalPdfGenerator
import com.example.viewmodel.CalculatorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaboralCalculatorScreen(
    calculatorViewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by calculatorViewModel.uiState.collectAsStateWithLifecycle()

    var reasonExpanded by remember { mutableStateOf(false) }
    val reasons = listOf(
        "Despido Injustificado",
        "Despido Justificado",
        "Renuncia Voluntaria",
        "Vencimiento Contrato",
        "Retiro Justificado (Culpa Patronal)"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Banner Material 3 para Ley 213/93 Código del Trabajo
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = NavySurfaceContainer),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ChromeBorderBright, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NavyPrimary,
                        modifier = Modifier
                            .size(44.dp)
                            .border(1.dp, ChromeSilverSatin, RoundedCornerShape(10.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Work,
                            contentDescription = "Maletín laboral",
                            tint = ChromeSilverBright,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Liquidación Laboral (Ley N° 213/93)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = ChromeSilverBright
                        )
                        Text(
                            text = "Código del Trabajo de la República del Paraguay",
                            fontSize = 11.sp,
                            color = ChromeSilverSatin
                        )
                        Text(
                            text = "Salario Mínimo Legal Base: Gs. 3.512.310 (Jornal: Gs. 117.077)",
                            fontSize = 10.sp,
                            color = ChromeBlueAccent
                        )
                    }
                }
            }
        }

        // Salario Mensual Bruto
        item {
            OutlinedTextField(
                value = uiState.laborSalaryInput,
                onValueChange = { calculatorViewModel.updateLaborSalary(it) },
                label = { Text("Salario Mensual Bruto (Gs.)", color = ChromeSilverSatin) },
                placeholder = { Text("Ej. 3.512.310", color = ChromeSilverMuted) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ChromeSilverBright,
                    unfocusedBorderColor = ChromeBorder,
                    focusedTextColor = ChromeSilverBright,
                    unfocusedTextColor = ChromeSilverBright
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_labor_salary"),
                singleLine = true
            )
        }

        // Motivo de Salida (Dropdown M3)
        item {
            ExposedDropdownMenuBox(
                expanded = reasonExpanded,
                onExpandedChange = { reasonExpanded = !reasonExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = uiState.laborReason,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Causal de Desvinculación", color = ChromeSilverSatin) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = reasonExpanded) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChromeSilverBright,
                        unfocusedBorderColor = ChromeBorder,
                        focusedTextColor = ChromeSilverBright,
                        unfocusedTextColor = ChromeSilverBright
                    ),
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = reasonExpanded,
                    onDismissRequest = { reasonExpanded = false }
                ) {
                    reasons.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item, color = ChromeSilverBright) },
                            onClick = {
                                calculatorViewModel.updateLaborReason(item)
                                reasonExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Antigüedad: Años y Días Fracción
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = uiState.laborSeniorityYears.toString(),
                    onValueChange = { calculatorViewModel.updateLaborSeniorityYears(it.toIntOrNull() ?: 0) },
                    label = { Text("Años de Antigüedad", color = ChromeSilverSatin) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChromeSilverBright,
                        unfocusedBorderColor = ChromeBorder,
                        focusedTextColor = ChromeSilverBright,
                        unfocusedTextColor = ChromeSilverBright
                    ),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = uiState.laborSeniorityDays.toString(),
                    onValueChange = { calculatorViewModel.updateLaborSeniorityDays(it.toIntOrNull() ?: 0) },
                    label = { Text("Días Fracción", color = ChromeSilverSatin) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChromeSilverBright,
                        unfocusedBorderColor = ChromeBorder,
                        focusedTextColor = ChromeSilverBright,
                        unfocusedTextColor = ChromeSilverBright
                    ),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }

        // Horas Extraordinarias Diurnas y Nocturnas (Art. 234)
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = uiState.laborExtraHoursDay.toString(),
                    onValueChange = {
                        calculatorViewModel.updateLaborExtraHours(
                            it.toIntOrNull() ?: 0,
                            uiState.laborExtraHoursNight
                        )
                    },
                    label = { Text("Horas Ext. Diurnas (+50%)", color = ChromeSilverSatin) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChromeSilverBright,
                        unfocusedBorderColor = ChromeBorder,
                        focusedTextColor = ChromeSilverBright,
                        unfocusedTextColor = ChromeSilverBright
                    ),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = uiState.laborExtraHoursNight.toString(),
                    onValueChange = {
                        calculatorViewModel.updateLaborExtraHours(
                            uiState.laborExtraHoursDay,
                            it.toIntOrNull() ?: 0
                        )
                    },
                    label = { Text("Horas Ext. Nocturnas (+100%)", color = ChromeSilverSatin) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChromeSilverBright,
                        unfocusedBorderColor = ChromeBorder,
                        focusedTextColor = ChromeSilverBright,
                        unfocusedTextColor = ChromeSilverBright
                    ),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }

        // Datos del Trabajador / Empleador para Guardar en Historial
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = uiState.laborWorkerName,
                    onValueChange = { calculatorViewModel.updateLaborWorkerName(it) },
                    label = { Text("Nombre del Trabajador", color = ChromeSilverSatin) },
                    placeholder = { Text("Ej. Juan Pérez", color = ChromeSilverMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChromeSilverBright,
                        unfocusedBorderColor = ChromeBorder,
                        focusedTextColor = ChromeSilverBright,
                        unfocusedTextColor = ChromeSilverBright
                    ),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = uiState.laborEmployerName,
                    onValueChange = { calculatorViewModel.updateLaborEmployerName(it) },
                    label = { Text("Empleador / Empresa", color = ChromeSilverSatin) },
                    placeholder = { Text("Ej. Empresa S.A.", color = ChromeSilverMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChromeSilverBright,
                        unfocusedBorderColor = ChromeBorder,
                        focusedTextColor = ChromeSilverBright,
                        unfocusedTextColor = ChromeSilverBright
                    ),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }

        // Tarjeta de Resultados Desglosados Material 3
        item {
            uiState.laborSettlementResult?.let { res ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, ChromeBorderBright, RoundedCornerShape(16.dp))
                        .testTag("card_labor_result")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "TOTAL LIQUIDACIÓN A PERCIBIR",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChromeSilverSatin,
                                letterSpacing = 1.sp
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = NavyPrimary
                            ) {
                                Text(
                                    text = res.reason,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChromeSilverBright,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = LegalEngine.formatGuaranies(res.totalSettlementGs),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = ChromeSilverBright
                        )

                        Text(
                            text = "Salario diario de cálculo base: ${LegalEngine.formatGuaranies(res.dailySalary)} (Base Art. 232)",
                            fontSize = 11.sp,
                            color = ChromeSilverMuted
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = ChromeBorder.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(10.dp))

                        // Desglose de rubros laborales
                        LaborBreakdownRow(
                            concept = "Preaviso Legal (${res.preavisoDays} días)",
                            amountGs = res.preavisoGs,
                            article = res.preavisoArticle
                        )

                        LaborBreakdownRow(
                            concept = "Indemnización por Despido (${res.indemnizacionDays} salarios)",
                            amountGs = res.indemnizacionGs,
                            article = res.indemnizacionArticle
                        )

                        LaborBreakdownRow(
                            concept = "Aguinaldo Proporcional",
                            amountGs = res.aguinaldoProporcionalGs,
                            article = res.aguinaldoArticle
                        )

                        LaborBreakdownRow(
                            concept = "Vacaciones Causadas (${res.vacacionesDays} días)",
                            amountGs = res.vacacionesProporcionalesGs,
                            article = res.vacacionesArticle
                        )

                        if (res.horasExtrasGs > 0) {
                            LaborBreakdownRow(
                                concept = "Horas Extraordinarias",
                                amountGs = res.horasExtrasGs,
                                article = "Art. 234 (Recargos 50% y 100%)"
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(NavySurfaceContainer)
                                .border(1.dp, ChromeBorder, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = ChromeSilverBright,
                                    modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Principio Protectorio e Indubio Pro Operario: La indemnización legal no admite renuncia ni quita según el Art. 9 de la Ley N° 213/93.",
                                    fontSize = 10.sp,
                                    color = ChromeSilverMuted,
                                    lineHeight = 14.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { calculatorViewModel.saveLaborCalculationToRoom() },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ChromeBorderBright, RoundedCornerShape(10.dp))
                                .testTag("btn_save_labor_room")
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkAdd,
                                contentDescription = null,
                                tint = ChromeSilverBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Guardar Liquidación en Room Database", color = ChromeSilverBright)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = {
                                val pdf = LegalPdfGenerator.generateLaborSettlementPdf(
                                    context = context,
                                    result = res,
                                    workerName = uiState.laborWorkerName,
                                    employerName = uiState.laborEmployerName
                                )
                                LegalPdfGenerator.sharePdfFile(
                                    context = context,
                                    pdfFile = pdf,
                                    subject = "Liquidación Laboral LEX IA — ${res.reason}"
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_share_labor_pdf")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "Compartir PDF",
                                tint = GoldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generar y Compartir Liquidación PDF", color = GoldAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LaborBreakdownRow(
    concept: String,
    amountGs: Long,
    article: String
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = concept,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = ChromeSilverBright
            )
            Text(
                text = LegalEngine.formatGuaranies(amountGs),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (amountGs > 0) ChromeSilverBright else ChromeSilverMuted
            )
        }
        Text(
            text = article,
            fontSize = 10.sp,
            color = ChromeBlueAccent
        )
    }
}

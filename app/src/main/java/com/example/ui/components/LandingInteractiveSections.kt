package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.legal.LexiaChatEngine
import com.example.data.legal.OfficialLegalSources
import com.example.data.model.MessageSender
import com.example.ui.theme.ChromeBlueAccent
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.ChromeBorderBright
import com.example.ui.theme.ChromeSilverBright
import com.example.ui.theme.ChromeSilverMuted
import com.example.ui.theme.ChromeSilverSatin
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDarkSurface
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurfaceContainer
import com.example.util.LegalPdfGenerator
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.LexUiState
import com.example.viewmodel.LexViewModel

/**
 * Sección principal de chat de IA "Lexia" diseñada para ocupar la mayor parte de la pantalla
 * de inicio con respuestas en tiempo real ancladas a las 8 fuentes oficiales del Paraguay.
 */
@Composable
fun LandingLexiaHeroChatCard(
    uiState: LexUiState,
    viewModel: LexViewModel,
    onOpenFullScreenChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val chatScrollState = rememberLazyListState()

    LaunchedEffect(uiState.chatMessages.size, uiState.isChatThinking) {
        if (uiState.chatMessages.isNotEmpty()) {
            chatScrollState.animateScrollToItem(uiState.chatMessages.size - 1)
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = NavyDarkSurface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, GoldAccent),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("landing_lexia_hero_chat")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavySurfaceContainer)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NavyDarkSurface,
                        border = BorderStroke(1.dp, GoldAccent),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Lexia IA",
                            tint = GoldAccent,
                            modifier = Modifier.padding(7.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Lexia IA",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ChromeSilverBright
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = GoldAccent.copy(alpha = 0.2f),
                                border = BorderStroke(0.5.dp, GoldAccent)
                            ) {
                                Text(
                                    text = "TIEMPO REAL • PY",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldLight,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Legislación Paraguaya Actualizada • ${OfficialLegalSources.PLATFORM_DOMAIN}",
                            fontSize = 10.sp,
                            color = ChromeSilverSatin
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.clearChat() }) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Reiniciar Lexia",
                            tint = ChromeSilverMuted
                        )
                    }
                    IconButton(
                        onClick = onOpenFullScreenChat,
                        modifier = Modifier.testTag("btn_expand_lexia_chat")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = "Pantalla completa Lexia",
                            tint = GoldAccent
                        )
                    }
                }
            }

            // Messages viewport (near-full-screen prominence: ~340-400dp scrollable area inside the hero card)
            LazyColumn(
                state = chatScrollState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.chatMessages, key = { it.id }) { message ->
                    val isUser = message.sender == MessageSender.USER
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUser) NavyPrimary else NavyCard
                            ),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isUser) GoldAccent.copy(alpha = 0.7f) else ChromeBorder
                            ),
                            modifier = Modifier.fillMaxWidth(0.94f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = message.text,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    color = ChromeSilverBright
                                )
                                message.legalCitation?.let { cite ->
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = cite,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = GoldLight
                                    )
                                }
                                if (message.verificationLinks.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        message.verificationLinks.forEach { link ->
                                            AssistChip(
                                                onClick = {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.url)))
                                                },
                                                label = { Text(link.title, fontSize = 10.sp, color = ChromeSilverBright) },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.OpenInBrowser,
                                                        contentDescription = null,
                                                        tint = GoldAccent,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                },
                                                colors = AssistChipDefaults.assistChipColors(containerColor = NavySurfaceContainer),
                                                border = AssistChipDefaults.assistChipBorder(enabled = true, borderColor = ChromeBorderBright)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.isChatThinking) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 6.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = GoldAccent, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Lexia investigando en BACN, CSJ y PJ...",
                                fontSize = 11.sp,
                                color = GoldLight
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = ChromeBorder)

            // Quick suggested prompts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LexiaChatEngine.defaultSuggestedPrompts.forEach { prompt ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = NavySurfaceContainer,
                        border = BorderStroke(1.dp, ChromeBorder),
                        modifier = Modifier.clickable { viewModel.sendChatMessage(prompt) }
                    ) {
                        Text(
                            text = prompt,
                            fontSize = 11.sp,
                            color = ChromeSilverSatin,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Live Input Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.chatInput,
                    onValueChange = { viewModel.updateChatInput(it) },
                    placeholder = {
                        Text(
                            "Preguntá a Lexia sobre leyes, plazos o juicios en Paraguay...",
                            fontSize = 12.sp,
                            color = ChromeSilverMuted
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = ChromeBorder,
                        focusedTextColor = ChromeSilverBright,
                        unfocusedTextColor = ChromeSilverBright,
                        focusedContainerColor = NavyCard,
                        unfocusedContainerColor = NavyCard
                    ),
                    shape = RoundedCornerShape(22.dp),
                    maxLines = 2,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("landing_input_lexia_chat")
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = { viewModel.sendChatMessage() },
                    enabled = uiState.chatInput.isNotBlank() && !uiState.isChatThinking,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (uiState.chatInput.isNotBlank()) GoldAccent else NavySurfaceContainer)
                        .border(1.dp, GoldAccent, CircleShape)
                        .testTag("landing_btn_send_lexia")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar consulta a Lexia",
                        tint = if (uiState.chatInput.isNotBlank()) NavyDarkSurface else ChromeSilverMuted
                    )
                }
            }
        }
    }
}

/**
 * Calculadora de Honorarios y Liquidación en Vivo integrada en la Landing de www.lexiapy.com
 */
@Composable
fun LandingLiveFeeCalculatorCard(
    calculatorViewModel: CalculatorViewModel,
    onOpenFullCalculator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val calcState by calculatorViewModel.uiState.collectAsStateWithLifecycle()
    var modeTab by remember { mutableIntStateOf(0) } // 0: Honorarios Ley 1376/88, 1: Laboral Ley 213/93

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.7f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("landing_live_calculator_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Calculate, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Calculadora LEX IA en Vivo",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Ley N° 1376/88 & Ley N° 213/93 • ${OfficialLegalSources.PLATFORM_DOMAIN}",
                            fontSize = 10.sp,
                            color = ChromeBlueAccent
                        )
                    }
                }
                Text(
                    text = "Completa →",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent,
                    modifier = Modifier.clickable { onOpenFullCalculator() }.testTag("btn_open_full_calc_from_landing")
                )
            }

            // Mode switcher chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = modeTab == 0,
                    onClick = { modeTab = 0 },
                    label = { Text("Honorarios (Ley 1376/88)", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldAccent, selectedLabelColor = NavyDarkSurface)
                )
                FilterChip(
                    selected = modeTab == 1,
                    onClick = { modeTab = 1 },
                    label = { Text("Laboral (Ley 213/93)", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldAccent, selectedLabelColor = NavyDarkSurface)
                )
            }

            if (modeTab == 0) {
                OutlinedTextField(
                    value = calcState.claimAmountInput,
                    onValueChange = { calculatorViewModel.updateClaimAmount(it) },
                    label = { Text("Cuantía del Litigio en Guaraníes (Gs.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("landing_input_fee_claim")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("1ra Instancia (5% a 20%)", "2da Instancia (25%-35%)", "Juicio Ejecutivo (Art. 34)").forEach { inst ->
                        FilterChip(
                            selected = calcState.instance == inst,
                            onClick = { calculatorViewModel.updateFeeInstanceCompat(calculatorViewModel, inst) },
                            label = { Text(inst, fontSize = 10.sp) }
                        )
                    }
                }
                calcState.calculationResult?.let { res ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NavyDarkSurface,
                        border = BorderStroke(1.dp, GoldAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("HONORARIO REGULADO ESTIMADO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldLight)
                            Text(
                                text = LegalEngine.formatGuaranies(res.amountGuaranies),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = ChromeSilverBright
                            )
                            Text(
                                text = "${res.legalArticle} • Rango: ${LegalEngine.formatGuaranies(res.rangeMinGs)} a ${LegalEngine.formatGuaranies(res.rangeMaxGs)}",
                                fontSize = 11.sp,
                                color = ChromeSilverSatin
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { calculatorViewModel.saveCalculationToRoom() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Guardar", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                val pdf = LegalPdfGenerator.generateFeeReportPdf(
                                    context = context,
                                    result = res,
                                    claimAmountGs = calcState.claimAmountInput.toLongOrNull() ?: 0L,
                                    matter = calcState.matter,
                                    instance = calcState.instance,
                                    clientName = calcState.clientName,
                                    caseNumber = calcState.caseNumber
                                )
                                LegalPdfGenerator.sharePdfFile(context, pdf, "Informe Honorarios LEX IA")
                            },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, GoldAccent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Informe PDF", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = calcState.laborSalaryInput,
                    onValueChange = { calculatorViewModel.updateLaborSalary(it) },
                    label = { Text("Salario Mensual Bruto (Gs.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("landing_input_labor_salary")
                )
                calcState.laborSettlementResult?.let { res ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NavyDarkSurface,
                        border = BorderStroke(1.dp, GoldAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("TOTAL LIQUIDACIÓN LABORAL (${res.reason.uppercase()})", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldLight)
                            Text(
                                text = LegalEngine.formatGuaranies(res.totalSettlementGs),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = ChromeSilverBright
                            )
                            Text(
                                text = "Preaviso: ${LegalEngine.formatGuaranies(res.preavisoGs)} • Indemnización: ${LegalEngine.formatGuaranies(res.indemnizacionGs)}",
                                fontSize = 11.sp,
                                color = ChromeSilverSatin
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { calculatorViewModel.saveLaborCalculationToRoom() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Guardar", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                val pdf = LegalPdfGenerator.generateLaborSettlementPdf(
                                    context = context,
                                    result = res,
                                    workerName = calcState.laborWorkerName,
                                    employerName = calcState.laborEmployerName
                                )
                                LegalPdfGenerator.sharePdfFile(context, pdf, "Liquidación Laboral LEX IA")
                            },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, GoldAccent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Informe PDF", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun CalculatorViewModel.updateFeeInstanceCompat(vm: CalculatorViewModel, instance: String) {
    vm.updateInstance(instance)
}

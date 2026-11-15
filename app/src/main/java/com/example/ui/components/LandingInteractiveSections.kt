package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.filled.Send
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.legal.LegalEngine
import com.example.data.legal.LexiaChatEngine
import com.example.data.legal.OfficialLegalSources
import com.example.data.model.MessageSender
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.ChromeBorderBright
import com.example.ui.theme.ChromeSilverBright
import com.example.ui.theme.ChromeSilverMuted
import com.example.ui.theme.ChromeSilverSatin
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LexThemeTokens
import com.example.ui.theme.LightLine
import com.example.ui.theme.LightSurfaceMuted
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDarkSurface
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurfaceContainer
import com.example.util.LegalPdfGenerator
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.LexUiState
import com.example.viewmodel.LexViewModel

/**
 * Sección principal de chat de IA "Lexia" con soporte dual Modo Claro (www.lexiapy.com)
 * y Modo Oscuro (Navy & Oro), conectada en tiempo real a las 8 fuentes oficiales de Paraguay.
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
    val isDark = LexThemeTokens.isDark

    val cardContainer = if (isDark) NavyDarkSurface else Color.White
    val assistantBubbleBg = if (isDark) NavyCard else LightSurfaceMuted
    val userBubbleBg = if (isDark) NavyPrimary else NavyDarkSurface
    val assistantTextColor = if (isDark) ChromeSilverBright else MaterialTheme.colorScheme.onSurface
    val dividerColor = if (isDark) ChromeBorder else LightLine

    LaunchedEffect(uiState.chatMessages.size, uiState.isChatThinking) {
        if (uiState.chatMessages.isNotEmpty()) {
            chatScrollState.animateScrollToItem(uiState.chatMessages.size - 1)
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = cardContainer),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.2.dp, if (isDark) GoldAccent else GoldAccent.copy(alpha = 0.85f)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 6.dp else 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("landing_lexia_hero_chat")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Corporate Header Bar (Navy Institutional in both modes)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isDark) NavySurfaceContainer else NavyDarkSurface)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Image(
                        painter = painterResource(id = R.drawable.lex_emblem_scale),
                        contentDescription = "Lexia IA",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .border(1.dp, GoldAccent, CircleShape)
                    )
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
                            tint = ChromeSilverSatin
                        )
                    }
                    IconButton(
                        onClick = onOpenFullScreenChat,
                        modifier = Modifier.testTag("btn_expand_lexia_chat")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = "Pantalla completa Lexia",
                            tint = GoldLight
                        )
                    }
                }
            }

            // Messages viewport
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
                                containerColor = if (isUser) userBubbleBg else assistantBubbleBg
                            ),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isUser) GoldAccent.copy(alpha = 0.7f) else dividerColor
                            ),
                            modifier = Modifier.fillMaxWidth(0.94f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = message.text,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    color = if (isUser) Color.White else assistantTextColor
                                )
                                message.legalCitation?.let { cite ->
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = cite,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isUser || isDark) GoldLight else LexThemeTokens.goldText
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
                                                label = {
                                                    Text(
                                                        text = link.title,
                                                        fontSize = 10.sp,
                                                        color = if (isDark) ChromeSilverBright else NavyDarkSurface
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.OpenInBrowser,
                                                        contentDescription = null,
                                                        tint = LexThemeTokens.goldText,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                },
                                                colors = AssistChipDefaults.assistChipColors(
                                                    containerColor = if (isDark) NavySurfaceContainer else Color.White
                                                ),
                                                border = AssistChipDefaults.assistChipBorder(
                                                    enabled = true,
                                                    borderColor = if (isDark) ChromeBorderBright else LightLine
                                                )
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
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = LexThemeTokens.goldText, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Lexia investigando en BACN, CSJ y PJ...",
                                fontSize = 11.sp,
                                color = LexThemeTokens.goldText
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = dividerColor)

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
                        color = if (isDark) NavySurfaceContainer else LightSurfaceMuted,
                        border = BorderStroke(1.dp, dividerColor),
                        modifier = Modifier.clickable { viewModel.sendChatMessage(prompt) }
                    ) {
                        Text(
                            text = prompt,
                            fontSize = 11.sp,
                            color = if (isDark) ChromeSilverSatin else NavyDarkSurface,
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
                            color = if (isDark) ChromeSilverMuted else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isDark) GoldAccent else NavyDarkSurface,
                        unfocusedBorderColor = dividerColor,
                        focusedTextColor = assistantTextColor,
                        unfocusedTextColor = assistantTextColor,
                        focusedContainerColor = if (isDark) NavyCard else LightSurfaceMuted,
                        unfocusedContainerColor = if (isDark) NavyCard else LightSurfaceMuted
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
                        .background(
                            if (uiState.chatInput.isNotBlank()) {
                                if (isDark) GoldAccent else NavyDarkSurface
                            } else {
                                if (isDark) NavySurfaceContainer else LightSurfaceMuted
                            }
                        )
                        .border(1.dp, if (isDark) GoldAccent else NavyDarkSurface, CircleShape)
                        .testTag("landing_btn_send_lexia")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar consulta a Lexia",
                        tint = if (uiState.chatInput.isNotBlank()) {
                            if (isDark) NavyDarkSurface else Color.White
                        } else {
                            if (isDark) ChromeSilverMuted else MaterialTheme.colorScheme.onSurfaceVariant
                        }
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
    val isDark = LexThemeTokens.isDark

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, if (isDark) GoldAccent.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 4.dp else 2.dp),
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
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Calculate,
                            contentDescription = null,
                            tint = LexThemeTokens.goldText,
                            modifier = Modifier.padding(7.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Calculadora LEX IA en Vivo",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Ley N° 1376/88 & Ley N° 213/93 • ${OfficialLegalSources.PLATFORM_DOMAIN}",
                            fontSize = 10.sp,
                            color = LexThemeTokens.blueText
                        )
                    }
                }
                Text(
                    text = "Completa →",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LexThemeTokens.goldText,
                    modifier = Modifier.clickable { onOpenFullCalculator() }.testTag("btn_open_full_calc_from_landing")
                )
            }

            // Mode switcher chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = modeTab == 0,
                    onClick = { modeTab = 0 },
                    label = { Text("Honorarios (Ley 1376/88)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                FilterChip(
                    selected = modeTab == 1,
                    onClick = { modeTab = 1 },
                    label = { Text("Laboral (Ley 213/93)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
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
                            onClick = { calculatorViewModel.updateInstance(inst) },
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
                            Text("Guardar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                            border = BorderStroke(1.dp, LexThemeTokens.goldText),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = LexThemeTokens.goldText, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Informe PDF", color = LexThemeTokens.goldText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                            Text("Guardar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                            border = BorderStroke(1.dp, LexThemeTokens.goldText),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = LexThemeTokens.goldText, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Informe PDF", color = LexThemeTokens.goldText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

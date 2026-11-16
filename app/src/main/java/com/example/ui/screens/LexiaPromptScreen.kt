package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.UserPreferencesEntity
import com.example.data.legal.LexiaPromptArea
import com.example.data.legal.LexiaPromptCatalog
import com.example.data.legal.OfficialLegalSources
import com.example.ui.theme.ChromeError
import com.example.ui.theme.ChromeSilverBright
import com.example.ui.theme.ChromeSilverSatin
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LexThemeTokens
import com.example.ui.theme.NavyDarkSurface
import com.example.ui.theme.NavySurfaceContainer
import com.example.viewmodel.LexiaPromptSectionTab
import com.example.viewmodel.LexiaPromptUiState
import com.example.viewmodel.LexiaPromptViewModel

@Composable
fun LexiaPromptScreen(
    promptViewModel: LexiaPromptViewModel,
    preferences: UserPreferencesEntity,
    modifier: Modifier = Modifier
) {
    val uiState by promptViewModel.uiState.collectAsStateWithLifecycle()
    val savedPrompts by promptViewModel.savedPrompts.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            promptViewModel.clearFeedback()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("screen_lexiaprompt")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp)
                .align(Alignment.TopCenter)
        ) {
            // Navegación Simple Superior de LexiaPrompt
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LexiaPromptSectionTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            val icon = when (tab) {
                                LexiaPromptSectionTab.HOME -> Icons.Default.Home
                                LexiaPromptSectionTab.GENERATOR -> Icons.Default.AutoAwesome
                                LexiaPromptSectionTab.TEMPLATES -> Icons.Default.LibraryBooks
                                LexiaPromptSectionTab.SAVED -> Icons.Default.Bookmark
                                LexiaPromptSectionTab.SOURCES -> Icons.Default.AccountBalance
                                LexiaPromptSectionTab.ETHICS -> Icons.Default.VerifiedUser
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { promptViewModel.selectTab(tab) },
                                leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp)) },
                                label = {
                                    val badge = if (tab == LexiaPromptSectionTab.SAVED && savedPrompts.isNotEmpty()) {
                                        " (${savedPrompts.size})"
                                    } else ""
                                    Text("${tab.label}$badge", fontSize = 11.5.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                                },
                                modifier = Modifier.testTag("lexiaprompt_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    when (uiState.activeTab) {
                        LexiaPromptSectionTab.HOME -> {
                            LexiaPromptHomeSection(
                                uiState = uiState,
                                savedCount = savedPrompts.size,
                                viewModel = promptViewModel
                            )
                        }
                        LexiaPromptSectionTab.GENERATOR -> {
                            LexiaPromptGeneratorSection(
                                uiState = uiState,
                                ownerUser = preferences.lawyerName,
                                viewModel = promptViewModel
                            )
                        }
                        LexiaPromptSectionTab.TEMPLATES -> {
                            LexiaPromptTemplatesSection(
                                uiState = uiState,
                                viewModel = promptViewModel
                            )
                        }
                        LexiaPromptSectionTab.SAVED -> {
                            LexiaPromptSavedSection(
                                uiState = uiState,
                                savedPrompts = savedPrompts,
                                activeUserName = preferences.lawyerName,
                                viewModel = promptViewModel
                            )
                        }
                        LexiaPromptSectionTab.SOURCES -> {
                            LexiaPromptSourcesSection()
                        }
                        LexiaPromptSectionTab.ETHICS -> {
                            LexiaPromptEthicsSection(
                                uiState = uiState,
                                viewModel = promptViewModel
                            )
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun LexiaPromptHomeSection(
    uiState: LexiaPromptUiState,
    savedCount: Int,
    viewModel: LexiaPromptViewModel
) {
    val currentTip = LexiaPromptCatalog.dailyTips[uiState.dailyTipIndex % LexiaPromptCatalog.dailyTips.size]

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. PÁGINA PRINCIPAL HERO DE LEXIAPROMPT
        Card(
            colors = CardDefaults.cardColors(containerColor = NavyDarkSurface),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, GoldAccent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = NavySurfaceContainer,
                    border = BorderStroke(0.8.dp, GoldAccent)
                ) {
                    Text(
                        text = "INGENIERÍA DE PROMPTS JURÍDICOS • ${OfficialLegalSources.PLATFORM_DOMAIN.uppercase()}",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldLight,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "LexiaPrompt - Prompts Jurídicos Profesionales para Paraguay",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ChromeSilverBright,
                    lineHeight = 25.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Genera instrucciones precisas, estructuradas y ancladas a fuentes oficiales paraguayas para obtener mejores resultados de la IA.",
                    fontSize = 12.5.sp,
                    color = ChromeSilverSatin,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.startNewPromptWizard() },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("btn_create_first_prompt")
                    ) {
                        Text(
                            text = "Crear Mi Primer Prompt",
                            color = NavyDarkSurface,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = { viewModel.selectTab(LexiaPromptSectionTab.TEMPLATES) },
                        border = BorderStroke(1.dp, GoldLight),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("btn_view_templates_home")
                    ) {
                        Text(
                            text = "Ver Plantillas",
                            color = GoldLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Indicadores Principales: 7 Áreas del Derecho, 14 Plantillas Profesionales, Fuentes Oficiales de Paraguay
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PromptStatBadge("7", "Áreas del Derecho", Modifier.weight(1f)) {
                viewModel.selectTab(LexiaPromptSectionTab.GENERATOR)
            }
            PromptStatBadge("14", "Plantillas Profesionales", Modifier.weight(1f)) {
                viewModel.selectTab(LexiaPromptSectionTab.TEMPLATES)
            }
            PromptStatBadge("8", "Fuentes Oficiales de Paraguay", Modifier.weight(1f)) {
                viewModel.selectTab(LexiaPromptSectionTab.SOURCES)
            }
        }

        // Principio Central
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WarningAmber, contentDescription = null, tint = LexThemeTokens.goldText, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PRINCIPIO CENTRAL DE USO PROFESIONAL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.goldText)
                }
                Text(
                    text = "LexiaPrompt no redacta escritos finales por sí mismo ni sustituye al abogado: construye la instrucción técnica perfecta para usar en ChatGPT, Claude o Gemini, prohibiendo inventar leyes, artículos, jurisprudencia, plazos o montos.",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Accesos rápidos a Mis Prompts, Fuentes Oficiales y Guía Ética
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { viewModel.selectTab(LexiaPromptSectionTab.SAVED) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Mis Prompts ($savedCount)", fontSize = 11.sp)
            }
            OutlinedButton(
                onClick = { viewModel.selectTab(LexiaPromptSectionTab.ETHICS) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Guía Ética", fontSize = 11.sp)
            }
        }

        // 7. CONSEJOS Y REGLAS DE ORO + CONSEJO DEL DÍA
        GoldenRulesAndDailyTipBlock(
            currentTip = currentTip,
            onNextTip = { viewModel.nextDailyTip() }
        )
    }
}

@Composable
private fun PromptStatBadge(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = LexThemeTokens.goldText)
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LexiaPromptGeneratorSection(
    uiState: LexiaPromptUiState,
    ownerUser: String,
    viewModel: LexiaPromptViewModel
) {
    val context = LocalContext.current
    var roleMenuExpanded by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("lexiaprompt_generator_section")
    ) {
        // Indicador de 4 Pasos
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "GENERADOR DE PROMPT EN 4 PASOS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = LexThemeTokens.goldText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val steps = listOf(
                        1 to "1. Área",
                        2 to "2. Tipo",
                        3 to "3. Detalles",
                        4 to "4. Prompt"
                    )
                    steps.forEach { (num, title) ->
                        val active = uiState.generatorStep == num
                        val done = uiState.generatorStep > num
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (num <= uiState.generatorStep || (num == 4 && uiState.generatedPrompt.isNotBlank())) {
                                    viewModel.goToGeneratorStep(num)
                                }
                            },
                            leadingIcon = if (done) {
                                { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp)) }
                            } else null,
                            label = { Text(title, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) },
                            modifier = Modifier.testTag("wizard_step_chip_$num")
                        )
                    }
                }
            }
        }

        when (uiState.generatorStep) {
            // PASO 1 — ÁREA DEL DERECHO (7 ÁREAS)
            1 -> {
                Text("Paso 1: Seleccioná el Área del Derecho", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                LexiaPromptArea.entries.forEach { area ->
                    val count = LexiaPromptCatalog.templates.count { it.area == area }
                    val isSelected = uiState.selectedArea == area
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) GoldAccent else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectArea(area, advanceStep = true) }
                            .testTag("step1_area_${area.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Gavel, contentDescription = null, tint = LexThemeTokens.goldText, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(area.displayName, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "$count plantillas • Fuente: ${area.primaryOfficialSource.shortName} & ${area.secondaryOfficialSource.shortName}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Seleccionar", tint = LexThemeTokens.blueText)
                        }
                    }
                }
            }

            // PASO 2 — TIPO DE PROMPT (2 PLANTILLAS POR ÁREA)
            2 -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Paso 2: Elegí el Tipo (${uiState.selectedArea.displayName})",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    TextButton(onClick = { viewModel.goToGeneratorStep(1) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Área", fontSize = 11.sp)
                    }
                }
                val templatesInArea = LexiaPromptCatalog.templates.filter { it.area == uiState.selectedArea }
                templatesInArea.forEach { tpl ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectTemplateForWizard(tpl, goToStep3 = true) }
                            .testTag("step2_template_${tpl.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(tpl.title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Text(tpl.shortDescription, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "Formato: ${tpl.outputFormat}",
                                fontSize = 11.sp,
                                color = LexThemeTokens.blueText,
                                fontWeight = FontWeight.Medium
                            )
                            Button(
                                onClick = { viewModel.selectTemplateForWizard(tpl, goToStep3 = true) },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Continuar al Paso 3", color = NavyDarkSurface, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // PASO 3 — DETALLES DEL CASO CON VALIDACIÓN OBLIGATORIA
            3 -> {
                val tpl = uiState.selectedTemplate
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Paso 3: Detalles del Caso", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        Text("${tpl.area.displayName} • ${tpl.title}", fontSize = 12.sp, color = LexThemeTokens.goldText, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { viewModel.goToGeneratorStep(2) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Plantilla", fontSize = 11.sp)
                    }
                }

                // Selector de Rol Profesional y Normativa Referencial
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ExposedDropdownMenuBox(
                            expanded = roleMenuExpanded,
                            onExpandedChange = { roleMenuExpanded = !roleMenuExpanded }
                        ) {
                            OutlinedTextField(
                                value = uiState.selectedRole,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Rol profesional que debe asumir la IA") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleMenuExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = roleMenuExpanded,
                                onDismissRequest = { roleMenuExpanded = false }
                            ) {
                                LexiaPromptCatalog.professionalRoles.forEach { role ->
                                    DropdownMenuItem(
                                        text = { Text(role) },
                                        onClick = {
                                            viewModel.updateRole(role)
                                            roleMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = uiState.customNormReference,
                            onValueChange = { viewModel.updateCustomNormReference(it) },
                            label = { Text("Norma paraguaya específica (Opcional)") },
                            placeholder = { Text("Si no la indicás, el prompt exigirá verificar en BACN y CSJ Legislación") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("input_optional_norm")
                        )

                        HorizontalDivider()

                        Text(
                            text = "CAMPOS OBLIGATORIOS DEL CASO (*)",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = LexThemeTokens.blueText
                        )

                        tpl.fields.forEach { field ->
                            val currentValue = uiState.fieldValues[field.key].orEmpty()
                            val errorMsg = uiState.fieldErrors[field.key]
                            OutlinedTextField(
                                value = currentValue,
                                onValueChange = { viewModel.updateFieldValue(field.key, it) },
                                label = {
                                    Text("${field.label}${if (field.required) " *" else ""}", fontSize = 12.sp)
                                },
                                placeholder = { Text(field.placeholder, fontSize = 11.5.sp) },
                                isError = errorMsg != null,
                                supportingText = errorMsg?.let { err ->
                                    { Text(err, color = ChromeError, fontSize = 11.sp) }
                                },
                                singleLine = field.singleLine,
                                minLines = if (field.singleLine) 1 else 3,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("prompt_field_${field.key}")
                            )
                        }

                        Button(
                            onClick = { viewModel.validateAndGeneratePrompt() },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_generate_prompt")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NavyDarkSurface, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Generar Prompt Jurídico Verificable",
                                color = NavyDarkSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // PASO 4 — PROMPT GENERADO LISTO PARA COPIAR Y GUARDAR
            4 -> {
                Text("Paso 4: Prompt Jurídico Generado", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, GoldAccent),
                    modifier = Modifier.fillMaxWidth().testTag("card_generated_prompt")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${uiState.selectedArea.displayName} • ${uiState.selectedTemplate.title}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = LexThemeTokens.goldText
                            )
                            Text(
                                text = "Listo para ChatGPT / Claude / Gemini",
                                fontSize = 10.sp,
                                color = LexThemeTokens.blueText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = LexThemeTokens.subtleContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SelectionContainer {
                                Text(
                                    text = uiState.generatedPrompt,
                                    fontSize = 11.5.sp,
                                    lineHeight = 17.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(12.dp).testTag("text_generated_prompt")
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    copyPromptTextToClipboard(context, uiState.generatedPrompt) {
                                        viewModel.notifyPromptCopied()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("btn_copy_generated_prompt")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = NavyDarkSurface, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Copiar Prompt", color = NavyDarkSurface, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Button(
                                onClick = { viewModel.saveCurrentPrompt(ownerUser) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("btn_save_generated_prompt")
                            ) {
                                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Guardar Prompt", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { viewModel.startNewPromptWizard() },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("btn_create_another_prompt")
                            ) {
                                Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Crear Otro Prompt", fontSize = 11.5.sp)
                            }
                            OutlinedButton(
                                onClick = { viewModel.selectTab(LexiaPromptSectionTab.TEMPLATES) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("btn_step4_view_templates")
                            ) {
                                Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ver Plantillas", fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.SavedPromptEntity
import com.example.data.legal.LexiaPromptCatalog
import com.example.data.legal.LexiaPromptEngine
import com.example.data.legal.LexiaPromptTemplate
import com.example.ui.theme.ChromeError
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LexThemeTokens
import com.example.ui.theme.NavyDarkSurface
import com.example.viewmodel.LexiaPromptUiState
import com.example.viewmodel.LexiaPromptViewModel

internal fun copyPromptTextToClipboard(context: Context, text: String, onCopied: () -> Unit) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("LexiaPrompt", text))
    onCopied()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LexiaPromptTemplatesSection(
    uiState: LexiaPromptUiState,
    viewModel: LexiaPromptViewModel
) {
    val context = LocalContext.current
    val areaFilters = listOf("Todas", "Civil", "Penal", "Laboral", "Comercial", "Administrativo", "Constitucional", "Niñez")

    val filtered = remember(uiState.templateSearchQuery, uiState.templateAreaFilter) {
        LexiaPromptCatalog.templates.filter { tpl ->
            val q = uiState.templateSearchQuery.trim().lowercase()
            val matchesArea = uiState.templateAreaFilter == "Todas" ||
                tpl.area.filterChipLabel.equals(uiState.templateAreaFilter, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                tpl.title.lowercase().contains(q) ||
                tpl.shortDescription.lowercase().contains(q) ||
                tpl.area.displayName.lowercase().contains(q) ||
                tpl.tags.any { it.lowercase().contains(q) }
            matchesArea && matchesQuery
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("lexiaprompt_templates_section")
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "BIBLIOTECA DE PLANTILLAS JURÍDICAS (${filtered.size} / ${LexiaPromptCatalog.templates.size})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LexThemeTokens.goldText
                )
                OutlinedTextField(
                    value = uiState.templateSearchQuery,
                    onValueChange = { viewModel.updateTemplateSearch(it) },
                    placeholder = { Text("Buscar plantillas...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar plantillas") },
                    trailingIcon = {
                        if (uiState.templateSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateTemplateSearch("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_search_templates")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    areaFilters.forEach { area ->
                        FilterChip(
                            selected = uiState.templateAreaFilter == area,
                            onClick = { viewModel.updateTemplateAreaFilter(area) },
                            label = { Text(area, fontSize = 11.sp) },
                            modifier = Modifier.testTag("filter_template_$area")
                        )
                    }
                }
            }
        }

        filtered.forEach { template ->
            TemplateCatalogCard(
                template = template,
                onViewTemplate = { viewModel.openTemplatePreview(template) },
                onUseTemplate = { viewModel.selectTemplateForWizard(template, goToStep3 = true) }
            )
        }
    }

    uiState.previewTemplateModal?.let { tpl ->
        val previewText = remember(tpl.id) { LexiaPromptEngine.buildTemplatePreviewPrompt(tpl) }
        AlertDialog(
            onDismissRequest = { viewModel.openTemplatePreview(null) },
            title = {
                Column {
                    Text(tpl.area.displayName.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.goldText)
                    Text(tpl.title, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier.height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text("Qué incluye esta plantilla:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.blueText)
                        Spacer(modifier = Modifier.height(4.dp))
                        tpl.includesSummary.forEach { inc ->
                            Text("• $inc", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    item {
                        Text("Campos requeridos en el formulario:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.blueText)
                        Spacer(modifier = Modifier.height(4.dp))
                        tpl.fields.forEach { field ->
                            Text("• ${field.label}${if (field.required) " (Obligatorio)" else ""}", fontSize = 11.5.sp)
                        }
                    }
                    item {
                        Text("Estructura completa de la plantilla de prompt:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.goldText)
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = LexThemeTokens.subtleContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SelectionContainer {
                                Text(
                                    text = previewText,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.selectTemplateForWizard(tpl, goToStep3 = true) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Usar Esta Plantilla")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = {
                        copyPromptTextToClipboard(context, previewText) {
                            viewModel.notifyPromptCopied()
                        }
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copiar Plantilla", fontSize = 11.sp)
                    }
                    TextButton(onClick = { viewModel.openTemplatePreview(null) }) {
                        Text("Cerrar", fontSize = 11.sp)
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TemplateCatalogCard(
    template: LexiaPromptTemplate,
    onViewTemplate: () -> Unit,
    onUseTemplate: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth().testTag("template_card_${template.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = template.area.displayName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = "${template.fields.size} campos guiados",
                    fontSize = 10.sp,
                    color = LexThemeTokens.goldText,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(template.title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = template.shortDescription,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                template.tags.forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LexThemeTokens.subtleContainer,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(tag, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onViewTemplate,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).testTag("btn_view_template_${template.id}")
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Ver Plantilla", fontSize = 11.5.sp)
                }
                Button(
                    onClick = onUseTemplate,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).testTag("btn_use_template_${template.id}")
                ) {
                    Text("Usar Esta Plantilla", color = NavyDarkSurface, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun LexiaPromptSavedSection(
    uiState: LexiaPromptUiState,
    savedPrompts: List<SavedPromptEntity>,
    activeUserName: String,
    viewModel: LexiaPromptViewModel
) {
    val context = LocalContext.current
    val areaFilters = listOf("Todas", "Civil", "Penal", "Laboral", "Comercial", "Administrativo", "Constitucional", "Niñez")

    var viewingPrompt by remember { mutableStateOf<SavedPromptEntity?>(null) }
    var editingPrompt by remember { mutableStateOf<SavedPromptEntity?>(null) }
    var editTitleInput by remember { mutableStateOf("") }
    var editTextInput by remember { mutableStateOf("") }

    val userPrompts = remember(savedPrompts, activeUserName) {
        val byUser = savedPrompts.filter {
            it.ownerUser.equals(activeUserName, ignoreCase = true) || activeUserName.isBlank()
        }
        byUser.ifEmpty { savedPrompts }
    }

    val filtered = remember(userPrompts, uiState.savedSearchQuery, uiState.savedAreaFilter) {
        userPrompts.filter { item ->
            val q = uiState.savedSearchQuery.trim().lowercase()
            val matchesArea = uiState.savedAreaFilter == "Todas" || item.area.equals(uiState.savedAreaFilter, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                item.promptType.lowercase().contains(q) ||
                item.area.lowercase().contains(q) ||
                item.caseDataSummary.lowercase().contains(q) ||
                item.generatedPromptText.lowercase().contains(q)
            matchesArea && matchesQuery
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("lexiaprompt_saved_section")
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "MIS PROMPTS GUARDADOS • USUARIO: ${activeUserName.uppercase()}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = LexThemeTokens.goldText
                )
                OutlinedTextField(
                    value = uiState.savedSearchQuery,
                    onValueChange = { viewModel.updateSavedSearch(it) },
                    placeholder = { Text("Buscar en mis prompts guardados...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                    trailingIcon = {
                        if (uiState.savedSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSavedSearch("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_search_saved_prompts")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    areaFilters.forEach { area ->
                        FilterChip(
                            selected = uiState.savedAreaFilter == area,
                            onClick = { viewModel.updateSavedAreaFilter(area) },
                            label = { Text(area, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().testTag("empty_saved_prompts_card")
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = LexThemeTokens.goldText, modifier = Modifier.size(36.dp))
                    Text(
                        text = "No tienes prompts guardados. Crea tu primer prompt jurídico con nuestro generador.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Button(
                        onClick = { viewModel.startNewPromptWizard() },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("btn_empty_create_prompt")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = NavyDarkSurface, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Crear Prompt", color = NavyDarkSurface, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            filtered.forEach { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().testTag("saved_prompt_card_${item.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${item.area} • ${item.dateLabel}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(item.ownerUser, fontSize = 10.sp, color = LexThemeTokens.goldText, fontWeight = FontWeight.Medium)
                        }
                        Text(item.promptType, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = item.caseDataSummary,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    copyPromptTextToClipboard(context, item.generatedPromptText) {
                                        viewModel.notifyPromptCopied()
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copiar", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copiar", fontSize = 11.sp)
                            }
                            OutlinedButton(
                                onClick = { viewingPrompt = item },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Visibility, contentDescription = "Ver", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ver", fontSize = 11.sp)
                            }
                            IconButton(
                                onClick = {
                                    editTitleInput = item.promptType
                                    editTextInput = item.generatedPromptText
                                    editingPrompt = item
                                }
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = LexThemeTokens.blueText)
                            }
                            IconButton(onClick = { viewModel.deleteSavedPrompt(item.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = ChromeError)
                            }
                        }
                    }
                }
            }
        }
    }

    viewingPrompt?.let { prompt ->
        AlertDialog(
            onDismissRequest = { viewingPrompt = null },
            title = { Text("${prompt.area}: ${prompt.promptType}", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    item {
                        SelectionContainer {
                            Text(prompt.generatedPromptText, fontSize = 11.5.sp, lineHeight = 17.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    copyPromptTextToClipboard(context, prompt.generatedPromptText) {
                        viewModel.notifyPromptCopied()
                    }
                }) {
                    Text("Copiar Prompt")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewingPrompt = null }) { Text("Cerrar") }
            }
        )
    }

    editingPrompt?.let { prompt ->
        AlertDialog(
            onDismissRequest = { editingPrompt = null },
            title = { Text("Editar Prompt Guardado", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editTitleInput,
                        onValueChange = { editTitleInput = it },
                        label = { Text("Título / Tipo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editTextInput,
                        onValueChange = { editTextInput = it },
                        label = { Text("Texto completo del prompt") },
                        minLines = 7,
                        maxLines = 12,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateSavedPrompt(prompt, editTitleInput, editTextInput)
                    editingPrompt = null
                }) {
                    Text("Guardar Cambios")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingPrompt = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun LexiaPromptSourcesSection() {
    val context = LocalContext.current
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().testTag("lexiaprompt_sources_section")
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "FUENTES OFICIALES DE VERIFICACIÓN",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = LexThemeTokens.goldText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Portales oficiales del Congreso Nacional, Poder Judicial y Corte Suprema de Justicia del Paraguay. Tocá cualquier tarjeta para abrirla y contrastar toda norma o fallo.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LexiaPromptCatalog.officialVerificationPortals.forEachIndexed { index, portal ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(portal.url)))
                    }
                    .testTag("official_source_card_${index + 1}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = portal.title,
                            tint = LexThemeTokens.goldText,
                            modifier = Modifier.padding(9.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(portal.category.uppercase(), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.goldText)
                        Text(portal.title, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        Text(portal.url, fontSize = 11.sp, color = LexThemeTokens.blueText)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = portal.reminderNote,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Default.OpenInBrowser, contentDescription = "Abrir portal", tint = LexThemeTokens.blueText)
                }
            }
        }
    }
}

@Composable
fun LexiaPromptEthicsSection(
    uiState: LexiaPromptUiState,
    viewModel: LexiaPromptViewModel
) {
    val currentTip = LexiaPromptCatalog.dailyTips[uiState.dailyTipIndex % LexiaPromptCatalog.dailyTips.size]

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("lexiaprompt_ethics_section")
    ) {
        // Guía Ética Header
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = LexThemeTokens.goldText, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Guía Ética: Uso Responsable de IA en el Derecho",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = LexiaPromptCatalog.MANDATORY_REMINDER_LINE,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Bloque Qué NO debes hacer
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, ChromeError.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Block, contentDescription = null, tint = ChromeError, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Qué NO debes hacer", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = ChromeError)
                }
                HorizontalDivider()
                LexiaPromptCatalog.ethicalDoNotList.forEach { item ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text("✕ ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ChromeError)
                        Text(item, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }
            }
        }

        // Bloque Qué SÍ debes hacer
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, LexThemeTokens.successColor.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LexThemeTokens.successColor, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Qué SÍ debes hacer", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = LexThemeTokens.successColor)
                }
                HorizontalDivider()
                LexiaPromptCatalog.ethicalDoList.forEach { item ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text("✓ ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.successColor)
                        Text(item, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }
            }
        }

        // Consejos y Reglas de Oro + Consejo del Día
        GoldenRulesAndDailyTipBlock(
            currentTip = currentTip,
            onNextTip = { viewModel.nextDailyTip() }
        )
    }
}

@Composable
fun GoldenRulesAndDailyTipBlock(
    currentTip: String,
    onNextTip: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Gavel, contentDescription = null, tint = LexThemeTokens.goldText, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("CONSEJOS Y REGLAS DE ORO", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = LexThemeTokens.goldText)
                }
                LexiaPromptCatalog.goldenRules.forEach { rule ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = LexThemeTokens.subtleContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "${rule.number}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(rule.title, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                Text(rule.description, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, GoldAccent),
            modifier = Modifier.fillMaxWidth().testTag("card_daily_tip")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = LexThemeTokens.goldText, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("CONSEJO DEL DÍA", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = LexThemeTokens.goldText)
                    }
                    TextButton(onClick = onNextTip) {
                        Icon(Icons.Default.Refresh, contentDescription = "Siguiente consejo", modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Siguiente", fontSize = 11.sp)
                    }
                }
                Text(currentTip, fontSize = 12.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

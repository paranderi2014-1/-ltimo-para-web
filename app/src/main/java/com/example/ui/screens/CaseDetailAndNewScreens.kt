package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.LegalCaseEntity
import com.example.data.legal.OfficialLegalSources
import com.example.ui.theme.ChromeError
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LexThemeTokens
import com.example.viewmodel.AiQueryUiState
import com.example.viewmodel.LegalAiViewModel
import com.example.viewmodel.WorkspaceViewModel

@Composable
fun DetalleCasoScreen(
    caseEntity: LegalCaseEntity?,
    workspaceViewModel: WorkspaceViewModel,
    legalAiViewModel: LegalAiViewModel,
    onDeletedOrBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val aiState by legalAiViewModel.csjSurveillanceUiState.collectAsStateWithLifecycle()
    var showAddDocDialog by remember { mutableStateOf(false) }
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var showAiModal by remember { mutableStateOf(false) }
    var newDocName by remember { mutableStateOf("") }
    var newTaskText by remember { mutableStateOf("") }

    if (caseEntity == null) {
        Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Seleccioná un expediente para ver su detalle.", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = onDeletedOrBack) { Text("Volver a Expedientes") }
            }
        }
        return
    }

    val docs = remember(caseEntity.documentosAsociados) {
        caseEntity.documentosAsociados.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    }
    val tasks = remember(caseEntity.tareasPendientes) {
        caseEntity.tareasPendientes.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_detalle_caso"),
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
                                text = "EXP. N° ${caseEntity.numeroExpediente}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        IconButton(onClick = {
                            workspaceViewModel.deleteCase(caseEntity.id)
                            onDeletedOrBack()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar Caso", tint = ChromeError)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = caseEntity.caratula,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Fuero: ${caseEntity.fuero} • Circunscripción: ${caseEntity.circunscripcion}", fontSize = 12.sp, color = LexThemeTokens.blueText)
                    Text("${caseEntity.juzgado} (${caseEntity.secretaria})", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Estado Procesal", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(caseEntity.estadoProcesal, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Próximo Vencimiento", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${caseEntity.proximoVencimiento} (${caseEntity.diasRestantes}d)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.goldText)
                        }
                    }
                }
            }
        }

        // Acciones Gemini & CSJ
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        showAiModal = true
                        legalAiViewModel.analyzeCustomExpedienteNumberStream(
                            caseNumber = caseEntity.numeroExpediente,
                            fuero = caseEntity.fuero,
                            extraContext = "${caseEntity.caratula}. Estado: ${caseEntity.estadoProcesal}. Hechos: ${caseEntity.resumenHechos}"
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).testTag("btn_detalle_gemini_analyze")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Dictamen Gemini", color = MaterialTheme.colorScheme.onPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(OfficialLegalSources.URL_CSJ_GESTION)))
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Consultar CSJ", fontSize = 12.sp)
                }
            }
        }

        // Hechos y Datos del Cliente
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("HECHOS Y SÍNTESIS JURÍDICA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.goldText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(caseEntity.resumenHechos, fontSize = 12.sp, lineHeight = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Cliente: ${caseEntity.clienteNombre} • Responsable: ${caseEntity.abogadoResponsable}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Fecha de Ingreso: ${caseEntity.fechaIngreso} • Nivel de Riesgo: ${caseEntity.riesgoNivel}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Documentos Asociados
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("DOCUMENTOS ASOCIADOS (${docs.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.blueText)
                        TextButton(onClick = { showAddDocDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Adjuntar", fontSize = 11.sp)
                        }
                    }
                    if (docs.isEmpty()) {
                        Text("Sin documentos adjuntos.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        docs.forEach { doc ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Description, contentDescription = null, tint = LexThemeTokens.goldText, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(doc, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Tareas y Fechas Clave
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("TAREAS Y DILIGENCIAS (${tasks.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.blueText)
                        TextButton(onClick = { showAddTaskDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Agregar", fontSize = 11.sp)
                        }
                    }
                    if (tasks.isEmpty()) {
                        Text("No hay tareas pendientes.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        tasks.forEach { task ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LexThemeTokens.blueText, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(task, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDocDialog) {
        AlertDialog(
            onDismissRequest = { showAddDocDialog = false },
            title = { Text("Adjuntar Documento al Caso") },
            text = {
                OutlinedTextField(
                    value = newDocName,
                    onValueChange = { newDocName = it },
                    label = { Text("Nombre del documento (ej. Escrito_Alegatos.pdf)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    workspaceViewModel.addDocumentToCase(caseEntity, newDocName)
                    newDocName = ""
                    showAddDocDialog = false
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDocDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showAddTaskDialog) {
        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("Nueva Tarea / Diligencia") },
            text = {
                OutlinedTextField(
                    value = newTaskText,
                    onValueChange = { newTaskText = it },
                    label = { Text("Descripción de la diligencia") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    workspaceViewModel.addTaskToCase(caseEntity, newTaskText)
                    newTaskText = ""
                    showAddTaskDialog = false
                }) { Text("Agregar") }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showAiModal) {
        AlertDialog(
            onDismissRequest = {
                showAiModal = false
                legalAiViewModel.clearCsjState()
            },
            title = { Text("Análisis Procesal Gemini — Exp. ${caseEntity.numeroExpediente}", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    item {
                        when (val s = aiState) {
                            AiQueryUiState.Loading -> CircularProgressIndicator()
                            is AiQueryUiState.Streaming -> Text(s.text, fontSize = 12.sp, lineHeight = 18.sp)
                            is AiQueryUiState.Success -> Text(s.text, fontSize = 12.sp, lineHeight = 18.sp)
                            is AiQueryUiState.Error -> Text(s.message, color = ChromeError, fontSize = 12.sp)
                            AiQueryUiState.Idle -> {}
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showAiModal = false
                    legalAiViewModel.clearCsjState()
                }) { Text("Cerrar") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevoCasoScreen(
    workspaceViewModel: WorkspaceViewModel,
    onCaseSaved: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var numero by remember { mutableStateOf("") }
    var caratula by remember { mutableStateOf("") }
    var fuero by remember { mutableStateOf("Civil y Comercial") }
    var circunscripcion by remember { mutableStateOf("Capital (Asunción)") }
    var juzgado by remember { mutableStateOf("Juzgado 1ra Inst. 1er Turno") }
    var secretaria by remember { mutableStateOf("Secretaría N° 1") }
    var estado by remember { mutableStateOf("En trámite") }
    var riesgo by remember { mutableStateOf("Medio") }
    var cliente by remember { mutableStateOf("") }
    var vencimiento by remember { mutableStateOf("28/11/2026") }
    var hechos by remember { mutableStateOf("") }
    var docsIniciales by remember { mutableStateOf("Demanda Inicial.pdf|Poder Judicial.pdf") }

    var fueroMenu by remember { mutableStateOf(false) }
    var riesgoMenu by remember { mutableStateOf(false) }
    val fueros = listOf("Civil y Comercial", "Laboral", "Niñez y Adolescencia", "Penal", "Contencioso")
    val riesgos = listOf("Alto", "Medio", "Bajo")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_nuevo_caso"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "REGISTRO DE NUEVO EXPEDIENTE • ${OfficialLegalSources.PLATFORM_DOMAIN.uppercase()}",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = LexThemeTokens.goldText
            )
            Text(
                text = "Alta de Caso Legal y Documentos",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
        }

        item {
            OutlinedTextField(
                value = numero,
                onValueChange = { numero = it },
                label = { Text("N° de Expediente (ej. 618/2026)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_new_case_number")
            )
        }
        item {
            OutlinedTextField(
                value = caratula,
                onValueChange = { caratula = it },
                label = { Text("Carátula del Juicio") },
                placeholder = { Text("Ej. PÉREZ, JUAN C/ EMPRESA X S.A. S/ INDEMNIZACIÓN") },
                modifier = Modifier.fillMaxWidth().testTag("input_new_case_caratula")
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(
                    expanded = fueroMenu,
                    onExpandedChange = { fueroMenu = !fueroMenu },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = fuero,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fuero") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fueroMenu) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = fueroMenu, onDismissRequest = { fueroMenu = false }) {
                        fueros.forEach { item ->
                            DropdownMenuItem(text = { Text(item) }, onClick = { fuero = item; fueroMenu = false })
                        }
                    }
                }
                ExposedDropdownMenuBox(
                    expanded = riesgoMenu,
                    onExpandedChange = { riesgoMenu = !riesgoMenu },
                    modifier = Modifier.weight(0.75f)
                ) {
                    OutlinedTextField(
                        value = riesgo,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Riesgo") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = riesgoMenu) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = riesgoMenu, onDismissRequest = { riesgoMenu = false }) {
                        riesgos.forEach { item ->
                            DropdownMenuItem(text = { Text(item) }, onClick = { riesgo = item; riesgoMenu = false })
                        }
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = cliente,
                onValueChange = { cliente = it },
                label = { Text("Cliente / Representado") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = juzgado,
                    onValueChange = { juzgado = it },
                    label = { Text("Juzgado / Tribunal") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = secretaria,
                    onValueChange = { secretaria = it },
                    label = { Text("Secretaría") },
                    singleLine = true,
                    modifier = Modifier.weight(0.7f)
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = circunscripcion,
                    onValueChange = { circunscripcion = it },
                    label = { Text("Circunscripción") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = vencimiento,
                    onValueChange = { vencimiento = it },
                    label = { Text("Próx. Vencimiento") },
                    singleLine = true,
                    modifier = Modifier.weight(0.8f)
                )
            }
        }
        item {
            OutlinedTextField(
                value = estado,
                onValueChange = { estado = it },
                label = { Text("Estado Procesal Inicial") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = hechos,
                onValueChange = { hechos = it },
                label = { Text("Resumen de Hechos y Pretensión") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = docsIniciales,
                onValueChange = { docsIniciales = it },
                label = { Text("Documentos Asociados (separados por |)") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    val entity = LegalCaseEntity(
                        numeroExpediente = numero.trim().ifEmpty { "S/N-2026" },
                        caratula = caratula.trim().ifEmpty { "EXPEDIENTE SIN CARÁTULA" },
                        fuero = fuero,
                        circunscripcion = circunscripcion,
                        juzgado = juzgado,
                        secretaria = secretaria,
                        estadoProcesal = estado,
                        riesgoNivel = riesgo,
                        clienteNombre = cliente.ifBlank { "Cliente Particular" },
                        abogadoResponsable = "Estudio LEX IA",
                        fechaIngreso = "Hoy",
                        proximoVencimiento = vencimiento,
                        diasRestantes = if (riesgo == "Alto") 3 else 10,
                        resumenHechos = hechos.ifBlank { "Registro inicial ingresado en LEX IA Paraguay." },
                        documentosAsociados = docsIniciales,
                        tareasPendientes = "Verificar providencia inicial en Gestión CSJ"
                    )
                    workspaceViewModel.addCase(entity) { createdId ->
                        onCaseSaved(createdId.toInt())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("btn_save_new_case")
            ) {
                Icon(Icons.Default.Save, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Guardar Expediente en Room",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

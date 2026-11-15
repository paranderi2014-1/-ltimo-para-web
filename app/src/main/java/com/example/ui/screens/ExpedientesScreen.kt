package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.LegalCaseEntity
import com.example.data.legal.OfficialLegalSources
import com.example.ui.theme.ChromeError
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LexThemeTokens

@Composable
fun ExpedientesScreen(
    cases: List<LegalCaseEntity>,
    onOpenCaseDetail: (Int) -> Unit,
    onNavigateToNewCase: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var selectedFuero by remember { mutableStateOf("Todos") }
    var selectedRisk by remember { mutableStateOf("Todos") }

    val fueros = listOf("Todos", "Civil y Comercial", "Laboral", "Niñez y Adolescencia", "Penal", "Contencioso")
    val risks = listOf("Todos", "Alto", "Medio", "Bajo")

    val filtered = remember(cases, query, selectedFuero, selectedRisk) {
        cases.filter { c ->
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                c.numeroExpediente.lowercase().contains(q) ||
                c.caratula.lowercase().contains(q) ||
                c.clienteNombre.lowercase().contains(q) ||
                c.juzgado.lowercase().contains(q)
            val matchesFuero = selectedFuero == "Todos" || c.fuero.equals(selectedFuero, ignoreCase = true)
            val matchesRisk = selectedRisk == "Todos" || c.riesgoNivel.equals(selectedRisk, ignoreCase = true)
            matchesQuery && matchesFuero && matchesRisk
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_expedientes")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search & Header
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text(
                    text = "LISTA DE EXPEDIENTES LEX IA • ${OfficialLegalSources.PLATFORM_DOMAIN}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = LexThemeTokens.goldText
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar por N°, carátula, cliente o juzgado...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar expediente") },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_search_expedientes")
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    fueros.forEach { f ->
                        FilterChip(
                            selected = selectedFuero == f,
                            onClick = { selectedFuero = f },
                            label = { Text(f, fontSize = 11.sp) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Riesgo:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    risks.forEach { r ->
                        FilterChip(
                            selected = selectedRisk == r,
                            onClick = { selectedRisk = r },
                            label = { Text(r, fontSize = 11.sp) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FolderShared,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No hay expedientes que coincidan con el filtro.", fontWeight = FontWeight.Bold)
                        Text("Tocá '+' para registrar un nuevo caso en Room.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        ExpedienteWorkspaceCard(
                            item = item,
                            onClick = { onOpenCaseDetail(item.id) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onNavigateToNewCase,
            containerColor = GoldAccent,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("fab_new_case")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Registrar Nuevo Caso")
        }
    }
}

@Composable
private fun ExpedienteWorkspaceCard(
    item: LegalCaseEntity,
    onClick: () -> Unit
) {
    val riskColor = when (item.riesgoNivel.lowercase()) {
        "alto" -> ChromeError
        "medio" -> LexThemeTokens.goldText
        else -> LexThemeTokens.successColor
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("card_case_${item.id}")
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
                        text = "Exp. N° ${item.numeroExpediente}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = riskColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, riskColor)
                    ) {
                        Text(
                            text = "Riesgo ${item.riesgoNivel}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = riskColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            text = item.fuero,
                            fontSize = 10.sp,
                            color = LexThemeTokens.blueText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.caratula,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${item.juzgado} • ${item.circunscripcion}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cliente: ${item.clienteNombre} • Vence: ${item.proximoVencimiento}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Abrir detalle",
                    tint = LexThemeTokens.goldText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.JurisprudenceRuling
import com.example.ui.theme.ChromeBlueAccent
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.ChromeBorderBright
import com.example.ui.theme.ChromeSilverBright
import com.example.ui.theme.ChromeSilverMuted
import com.example.ui.theme.ChromeSilverSatin
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDarkSurface
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurfaceContainer
import com.example.viewmodel.AiQueryUiState
import com.example.viewmodel.LegalAiViewModel
import com.example.viewmodel.LexUiState
import com.example.viewmodel.LexViewModel

@Composable
fun JurisprudenciaScreen(
    uiState: LexUiState,
    viewModel: LexViewModel,
    legalAiViewModel: LegalAiViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val filters = listOf("Todas", "Laboral", "Civil y Comercial", "Constitucional")
    val aiState by legalAiViewModel.jurisprudenceUiState.collectAsStateWithLifecycle()
    var aiQueryInput by remember { mutableStateOf("") }
    var showAiResultCard by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Banner Superior
        Card(
            colors = CardDefaults.cardColors(containerColor = NavySurfaceContainer),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ChromeBorderBright, RoundedCornerShape(14.dp))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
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
                        imageVector = Icons.Default.AccountBalance,
                        contentDescription = "Jurisprudencia CSJ",
                        tint = ChromeSilverBright,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Jurisprudencia CSJ Paraguay",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = ChromeSilverBright
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = ChromeBlueAccent.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "GEMINI 3.8",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChromeSilverBright,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "Doctrina judicial oficial y análisis de Ratio Decidendi",
                        fontSize = 11.sp,
                        color = ChromeSilverMuted
                    )
                }
            }
        }

        // Búsqueda Asistida por Gemini API
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = uiState.jurisprudenceSearch,
                onValueChange = {
                    viewModel.updateJurisprudenceSearch(it)
                    aiQueryInput = it
                },
                placeholder = {
                    Text(
                        "Buscar fallo, tema o consultar doctrina...",
                        fontSize = 12.sp,
                        color = ChromeSilverMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = ChromeSilverBright
                    )
                },
                trailingIcon = {
                    if (uiState.jurisprudenceSearch.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateJurisprudenceSearch("") }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Limpiar", tint = ChromeSilverMuted)
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_jurisprudence_search"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Button(
                onClick = {
                    val query = uiState.jurisprudenceSearch.ifBlank { "Criterio de la Sala Civil y Laboral sobre daños e intereses" }
                    showAiResultCard = true
                    legalAiViewModel.consultJurisprudenceTopic(query)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("btn_ai_jurisprudence_consult")
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = ChromeSilverBright
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("IA", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ChromeSilverBright)
            }
        }

        // Tarjeta Desplegable de Consulta Gemini si está activa
        if (showAiResultCard) {
            Card(
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ChromeBorderBright, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = ChromeBlueAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Dictamen Doctrinario (Gemini 3.8 Flash)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = ChromeSilverBright
                            )
                        }

                        IconButton(
                            onClick = {
                                showAiResultCard = false
                                legalAiViewModel.clearJurisprudenceState()
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar",
                                tint = ChromeSilverMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    when (val state = aiState) {
                        is AiQueryUiState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 12.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = ChromeSilverBright,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Analizando doctrina y Acuerdos y Sentencias de la CSJ...",
                                    fontSize = 11.sp,
                                    color = ChromeSilverMuted
                                )
                            }
                        }

                        is AiQueryUiState.Streaming -> {
                            Text(
                                text = state.text,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = ChromeSilverBright
                            )
                        }

                        is AiQueryUiState.Success -> {
                            Text(
                                text = state.text,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = ChromeSilverBright
                            )
                        }

                        is AiQueryUiState.Error -> {
                            Text(
                                text = "Aviso: ${state.message}",
                                fontSize = 11.sp,
                                color = Color(0xFFFCA5A5)
                            )
                        }

                        AiQueryUiState.Idle -> {
                            Text(
                                text = "Presione el botón IA para analizar el criterio judicial con Gemini.",
                                fontSize = 11.sp,
                                color = ChromeSilverMuted
                            )
                        }
                    }
                }
            }
        }

        // Filtros por Materia
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { filter ->
                FilterChip(
                    selected = uiState.jurisprudenceFilter == filter,
                    onClick = { viewModel.updateJurisprudenceFilter(filter) },
                    label = { Text(filter, fontSize = 12.sp) }
                )
            }
        }

        Text(
            text = "${uiState.jurisprudenceList.size} Acuerdos y Sentencias encontrados en CSJ",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = ChromeSilverSatin
        )

        // Lista de Fallos
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(uiState.jurisprudenceList, key = { it.id }) { ruling ->
                RulingCard(
                    ruling = ruling,
                    onClick = { viewModel.openRulingDetail(ruling) }
                )
            }
        }
    }

    // Modal de Detalle con Análisis Gemini Asistido
    uiState.selectedRulingModal?.let { ruling ->
        AlertDialog(
            onDismissRequest = {
                viewModel.openRulingDetail(null)
                legalAiViewModel.clearJurisprudenceState()
            },
            containerColor = NavyDarkSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = ChromeBlueAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = ruling.number,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = ChromeSilverBright
                    )
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = ruling.tribunal,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ChromeBlueAccent
                        )
                        Text(
                            text = "Fecha: ${ruling.date} • Preopinante: ${ruling.reportingJudge}",
                            fontSize = 11.sp,
                            color = ChromeSilverMuted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        HorizontalDivider(color = ChromeBorder)
                    }

                    item {
                        Text(
                            text = "CRITERIO DEL TRIBUNAL (Ratio Decidendi):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChromeSilverSatin
                        )
                        Text(
                            text = ruling.courtRatioDecidendi,
                            fontSize = 12.sp,
                            color = ChromeSilverBright,
                            lineHeight = 17.sp
                        )
                    }

                    item {
                        Text(
                            text = "ARGUMENTOS DE LAS PARTES:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChromeSilverMuted
                        )
                        Text(
                            text = ruling.partiesArguments,
                            fontSize = 12.sp,
                            color = ChromeSilverSatin,
                            lineHeight = 16.sp
                        )
                    }

                    item {
                        Text(
                            text = "Normas y Artículos Aplicados:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChromeSilverSatin
                        )
                        ruling.matchedArticles.forEach { art ->
                            Text(
                                text = "• $art",
                                fontSize = 11.sp,
                                color = ChromeBlueAccent
                            )
                        }
                    }

                    // Botón para generar análisis doctrinario con Gemini
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = {
                                legalAiViewModel.analyzeJurisprudenceStream(ruling)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_analyze_ruling_gemini")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = ChromeSilverBright
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Analizar Doctrina y Ratio Decidendi con Gemini",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChromeSilverBright
                            )
                        }
                    }

                    // Despliegue del análisis Gemini en el diálogo
                    item {
                        when (val state = aiState) {
                            is AiQueryUiState.Loading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = ChromeSilverBright,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Desglosando precedentes con Gemini...",
                                        fontSize = 11.sp,
                                        color = ChromeSilverMuted
                                    )
                                }
                            }

                            is AiQueryUiState.Streaming -> {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = NavyCard,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, ChromeBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = state.text,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp,
                                        color = ChromeSilverBright,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            is AiQueryUiState.Success -> {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = NavyCard,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, ChromeBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = state.text,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp,
                                        color = ChromeSilverBright,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            is AiQueryUiState.Error -> {
                                Text(
                                    text = "Error al analizar: ${state.message}",
                                    fontSize = 11.sp,
                                    color = Color(0xFFFCA5A5)
                                )
                            }

                            AiQueryUiState.Idle -> {}
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.openRulingDetail(null)
                        legalAiViewModel.clearJurisprudenceState()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Cerrar", color = ChromeSilverBright)
                }
            }
        )
    }
}

@Composable
private fun RulingCard(
    ruling: JurisprudenceRuling,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ChromeBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag("card_ruling_${ruling.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = NavyPrimary,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ChromeBorderBright)
                ) {
                    Text(
                        text = ruling.number,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChromeSilverBright,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = ruling.date,
                    fontSize = 10.sp,
                    color = ChromeSilverMuted
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = ruling.matter,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = ChromeSilverBright
            )
            Text(
                text = ruling.abstractText,
                fontSize = 11.sp,
                color = ChromeSilverMuted,
                maxLines = 3,
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Preopinante: ${ruling.reportingJudge}",
                    fontSize = 10.sp,
                    color = ChromeSilverMuted
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = "PDF Oficial",
                        tint = ChromeBlueAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Ver Fallo y Análisis",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChromeBlueAccent
                    )
                }
            }
        }
    }
}

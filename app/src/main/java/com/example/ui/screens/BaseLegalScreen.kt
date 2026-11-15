package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.legal.OfficialLegalSources
import com.example.data.legal.ParaguayanLawEntry
import com.example.ui.theme.ChromeError
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LexThemeTokens
import com.example.viewmodel.AiQueryUiState
import com.example.viewmodel.LegalAiViewModel

@Composable
fun BaseLegalScreen(
    legalAiViewModel: LegalAiViewModel,
    onOpenJurisprudenciaModule: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todas") }

    val selectedLaw by legalAiViewModel.selectedLaw.collectAsStateWithLifecycle()
    val aiState by legalAiViewModel.lawExplanationUiState.collectAsStateWithLifecycle()

    val categories = listOf(
        "Todas", "Constitucional", "Aranceles", "Laboral", "Civil y Procesal",
        "Civil y Comercial", "Niñez y Familia", "Consumo", "Privacidad y TI"
    )

    val filteredLaws = remember(searchQuery, selectedCategory) {
        OfficialLegalSources.paraguayanLawsCorpus.filter { law ->
            val q = searchQuery.trim().lowercase()
            val matchesCat = selectedCategory == "Todas" || law.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                law.codeNumber.lowercase().contains(q) ||
                law.title.lowercase().contains(q) ||
                law.summary.lowercase().contains(q) ||
                law.keyArticles.any { it.lowercase().contains(q) }
            matchesCat && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_base_legal"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.lex_ia_launcher_fg_1794208179399),
                            contentDescription = "Escudo Jurídico LEX IA Paraguay",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "BASE DE LEYES Y JURISPRUDENCIA • ${OfficialLegalSources.PLATFORM_DOMAIN.uppercase()}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = LexThemeTokens.goldText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Digesto Normativo Oficial de Paraguay",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Consultá leyes vigentes, decretos MTESS y fallos de la CSJ con enlaces directos a los 8 portales oficiales.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onOpenJurisprudenciaModule,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.AccountBalance, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ir al Buscador de Acuerdos y Sentencias CSJ", fontSize = 12.sp)
                    }
                }
            }
        }

        // 8 Fuentes Oficiales de Legislación y Servicios PY
        item {
            Text(
                text = "PORTALES OFICIALES DE PARAGUAY (8 FUENTES ANCLADAS)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = LexThemeTokens.blueText
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OfficialLegalSources.allSources.forEach { src ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .width(190.dp)
                            .clickable {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(src.url)))
                            }
                            .testTag("portal_card_${src.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(src.category.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.goldText)
                                Icon(Icons.Default.OpenInBrowser, contentDescription = src.title, tint = LexThemeTokens.blueText, modifier = Modifier.size(14.dp))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(src.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(src.description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        }
                    }
                }
            }
        }

        // Búsqueda y Filtros
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar ley, decreto, artículo o tema (ej. 1376, despido, pagaré)...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar ley") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_search_base_legal")
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 11.sp) }
                    )
                }
            }
        }

        items(filteredLaws, key = { it.id }) { law ->
            LawCorpusCard(
                law = law,
                onExplainWithGemini = {
                    legalAiViewModel.explainParaguayanLawStream(
                        law = law,
                        question = searchQuery.ifBlank { null }
                    )
                },
                onOpenOfficialUrl = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(law.officialUrl)))
                }
            )
        }
    }

    if (selectedLaw != null) {
        val law = selectedLaw!!
        AlertDialog(
            onDismissRequest = { legalAiViewModel.clearLawExplanationState() },
            title = {
                Text("${law.codeNumber} — Análisis LEX IA", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            },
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
                Button(onClick = { legalAiViewModel.clearLawExplanationState() }) { Text("Cerrar") }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(law.officialUrl)))
                }) {
                    Text("Ver en ${law.sourceLabel}")
                }
            }
        )
    }
}

@Composable
private fun LawCorpusCard(
    law: ParaguayanLawEntry,
    onExplainWithGemini: () -> Unit,
    onOpenOfficialUrl: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_law_${law.id}")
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
                        text = law.codeNumber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(law.category, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = LexThemeTokens.goldText)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MenuBook, contentDescription = null, tint = LexThemeTokens.blueText, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(law.title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(law.summary, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 17.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                law.keyArticles.forEach { art ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(art, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onExplainWithGemini,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Consultar Gemini", color = MaterialTheme.colorScheme.onPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onOpenOfficialUrl,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(law.sourceLabel, fontSize = 11.sp)
                }
            }
        }
    }
}

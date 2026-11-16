package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.legal.LegalManualData
import com.example.data.legal.ManualSectionGuide
import com.example.data.legal.OfficialLegalSources
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LexThemeTokens
import com.example.ui.theme.NavyDarkSurface
import com.example.ui.theme.NavySurfaceContainer
import com.example.util.LegalPdfGenerator
import com.example.viewmodel.LexViewModel

@Composable
fun ManualScreen(
    lexViewModel: LexViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todos") }
    var expandedIds by remember { mutableStateOf(setOf("identidad_modos", "lexia_chat")) }

    val filteredSections = remember(searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        LegalManualData.sections.filter { sec ->
            val catOk = selectedCategory == "Todos" || sec.category == selectedCategory
            val queryOk = q.isEmpty() ||
                sec.title.lowercase().contains(q) ||
                sec.meaning.lowercase().contains(q) ||
                sec.routeHint.lowercase().contains(q) ||
                sec.legalBasis.lowercase().contains(q) ||
                sec.containsList.any { it.lowercase().contains(q) } ||
                sec.howToUseSteps.any { it.lowercase().contains(q) }
            catOk && queryOk
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("screen_manual"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Corporate Manual Header Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Image(
                        painter = painterResource(
                            id = if (LexThemeTokens.isDark) R.drawable.lex_ia_launcher_fg_1794208179399 else R.drawable.lex_banner_light
                        ),
                        contentDescription = "Banner corporativo LEX IA Paraguay",
                        contentScale = if (LexThemeTokens.isDark) ContentScale.Fit else ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (LexThemeTokens.isDark) NavyDarkSurface else Color.Transparent)
                            .height(110.dp)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(NavyDarkSurface, NavySurfaceContainer)))
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = GoldLight, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "MANUAL OFICIAL DE INSTRUCCIONES Y FUNCIONES",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = GoldLight
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Guía Completa de ${OfficialLegalSources.PLATFORM_DOMAIN}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Explicación detallada del significado, contenido, fundamento normativo paraguayo y uso paso a paso de cada módulo del ecosistema LEX IA.",
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = Color(0xFFD5E0E9)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val pdf = LegalPdfGenerator.generateManualPdf(context)
                                    LegalPdfGenerator.sharePdfFile(context, pdf, "Manual Completo LEX IA Paraguay")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("btn_export_manual_pdf")
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = NavyDarkSurface, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Exportar Manual PDF", color = NavyDarkSurface, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    expandedIds = if (expandedIds.size == LegalManualData.sections.size) {
                                        emptySet()
                                    } else {
                                        LegalManualData.sections.map { it.id }.toSet()
                                    }
                                },
                                border = BorderStroke(1.dp, GoldLight),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (expandedIds.size == LegalManualData.sections.size) "Contraer Todo" else "Expandir Todo",
                                    color = GoldLight,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search & Filter Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar función, ley, pantalla o instrucción...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_manual_search")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LegalManualData.categories.forEach { cat ->
                    val selected = selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        // Sections List
        items(filteredSections, key = { it.id }) { sec ->
            val isExpanded = sec.id in expandedIds
            ManualSectionCard(
                section = sec,
                expanded = isExpanded,
                onToggleExpand = {
                    expandedIds = if (isExpanded) expandedIds - sec.id else expandedIds + sec.id
                },
                onNavigateToFeature = {
                    when {
                        sec.targetFaculty != null -> lexViewModel.openFaculty(sec.targetFaculty)
                        sec.targetScreen != null -> lexViewModel.navigateTo(sec.targetScreen)
                    }
                }
            )
        }
    }
}

@Composable
private fun ManualSectionCard(
    section: ManualSectionGuide,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onNavigateToFeature: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (expanded) 1.5.dp else 1.dp,
            color = if (expanded) GoldAccent else MaterialTheme.colorScheme.outline
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (expanded) 4.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("manual_section_${section.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        text = section.number,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = section.category.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = LexThemeTokens.goldText,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = section.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Ubicación: ${section.routeHint}",
                        fontSize = 11.sp,
                        color = LexThemeTokens.blueText,
                        fontWeight = FontWeight.Medium
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Contraer" else "Expandir",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    // Significado
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = LexThemeTokens.subtleContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "SIGNIFICADO Y PROPÓSITO",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = LexThemeTokens.goldText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = section.meaning,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Qué contiene
                    Text(
                        text = "QUÉ CONTIENE ESTA SECCIÓN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = LexThemeTokens.blueText
                    )
                    section.containsList.forEach { item ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = LexThemeTokens.successColor,
                                modifier = Modifier.padding(top = 2.dp).size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = item,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Cómo usar paso a paso
                    Text(
                        text = "INSTRUCCIONES DE USO PASO A PASO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = LexThemeTokens.goldText
                    )
                    section.howToUseSteps.forEachIndexed { idx, step ->
                        Row(verticalAlignment = Alignment.Top) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(20.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${idx + 1}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = step,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Base legal & Acción directa
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Gavel,
                                contentDescription = null,
                                tint = LexThemeTokens.goldText,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = section.legalBasis,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (section.targetScreen != null || section.targetFaculty != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onNavigateToFeature,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Abrir", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

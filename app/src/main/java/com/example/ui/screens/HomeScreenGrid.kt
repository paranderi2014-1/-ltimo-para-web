package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.UserPreferencesEntity
import com.example.data.legal.OfficialLegalSources
import com.example.data.model.LegalFaculty
import com.example.ui.components.LandingLexiaHeroChatCard
import com.example.ui.components.LandingLiveFeeCalculatorCard
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.ChromeSilverBright
import com.example.ui.theme.ChromeSilverSatin
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LexThemeTokens
import com.example.ui.theme.NavyDarkSurface
import com.example.ui.theme.NavySurfaceContainer
import com.example.viewmodel.AppNavigationScreen
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.LexUiState
import com.example.viewmodel.LexViewModel

private data class PlatformModuleCardData(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: AppNavigationScreen,
    val professionalOnly: Boolean = false
)

@Composable
fun HomeScreenGrid(
    uiState: LexUiState,
    viewModel: LexViewModel,
    calculatorViewModel: CalculatorViewModel,
    preferences: UserPreferencesEntity,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isProfessional = preferences.profileMode.equals("Profesional", ignoreCase = true)
    val isDark = LexThemeTokens.isDark

    val quickCards = listOf(
        Triple("LexiaPrompt", "Generador de prompts jurídicos PY", AppNavigationScreen.LexiaPrompt to Icons.Default.AutoAwesome),
        Triple("LEX IA Tablero", "Resumen de casos activos", AppNavigationScreen.Dashboard to Icons.Default.Dashboard),
        Triple("LEX IA Base Legal", "Leyes y portales oficiales PY", AppNavigationScreen.BaseLegal to Icons.Default.AccountBalance),
        Triple("LEX IA Manual de Uso", "Guía y funciones paso a paso", AppNavigationScreen.Manual to Icons.Default.MenuBook)
    )

    val platformModules = listOf(
        PlatformModuleCardData("lexiaprompt", "LEX IA LexiaPrompt", "14 plantillas y 7 áreas (/lexiaprompt)", Icons.Default.AutoAwesome, AppNavigationScreen.LexiaPrompt, false),
        PlatformModuleCardData("manual", "LEX IA Manual Completo", "Instrucciones y guía (/manual)", Icons.Default.MenuBook, AppNavigationScreen.Manual, false),
        PlatformModuleCardData("dashboard", "LEX IA Tablero de Casos", "KPIs y vencimientos (/dashboard)", Icons.Default.Dashboard, AppNavigationScreen.Dashboard, true),
        PlatformModuleCardData("expedientes", "LEX IA Expedientes", "Búsqueda y filtros (/expedientes)", Icons.Default.FolderOpen, AppNavigationScreen.Expedientes, true),
        PlatformModuleCardData("base_legal", "LEX IA Base de Leyes", "Corpus y 8 portales (/base-legal)", Icons.Default.AccountBalance, AppNavigationScreen.BaseLegal, false),
        PlatformModuleCardData("calendario", "LEX IA Calendario Judicial", "Audiencias y plazos (/calendario)", Icons.Default.CalendarMonth, AppNavigationScreen.CalendarioJudicial, false),
        PlatformModuleCardData("contactos", "LEX IA Contactos", "Clientes y juzgados (/contactos)", Icons.Default.Contacts, AppNavigationScreen.DirectorioContactos, true),
        PlatformModuleCardData("reportes", "LEX IA Reportes & PDF", "Gráficos mensuales (/reportes)", Icons.Default.Assessment, AppNavigationScreen.ReporteActividad, true),
        PlatformModuleCardData("documentos", "LEX IA Documentos", "Plantillas guiadas y redactor", Icons.Default.Description, AppNavigationScreen.Documentos, false),
        PlatformModuleCardData("gestion", "LEX IA Gestión Estudio", "Estudio, horas y CRM", Icons.Default.FolderOpen, AppNavigationScreen.GestionProfesional, true),
        PlatformModuleCardData("lexia_live", "LEX IA Live", "Asistencia en audiencias", Icons.Default.Mic, AppNavigationScreen.LexiaLive, true),
        PlatformModuleCardData("academia", "LEX IA Academia", "Lecciones y tests jurídicos", Icons.Default.School, AppNavigationScreen.Academia, false),
        PlatformModuleCardData("marketplace", "LEX IA Marketplace", "Integraciones y paquetes", Icons.Default.Store, AppNavigationScreen.Marketplace, true),
        PlatformModuleCardData("planes", "LEX IA Planes", "General, Profesional y Estudios", Icons.Default.WorkspacePremium, AppNavigationScreen.Planes, false),
        PlatformModuleCardData("config", "LEX IA Configuración", "Perfil y alertas (/configuracion)", Icons.Default.Settings, AppNavigationScreen.Configuracion, false)
    ).filter { isProfessional || !it.professionalOnly }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_screen_grid"),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Corporate Hero Showcase (www.lexiapy.com — Adaptive Light/Dark Banner + Portal Seguro Status)
        item(span = { GridItemSpan(2) }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, if (isDark) GoldAccent.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 4.dp else 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // Corporate banner image matching Light/Dark mode
                    Image(
                        painter = painterResource(
                            id = if (isDark) R.drawable.lex_ia_launcher_fg_1794208179399 else R.drawable.lex_banner_light
                        ),
                        contentDescription = "Identidad Corporativa LEX IA Paraguay",
                        contentScale = if (isDark) ContentScale.Fit else ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isDark) NavyDarkSurface else Color.Transparent)
                            .height(104.dp)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(listOf(NavyDarkSurface, NavySurfaceContainer))
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                border = BorderStroke(0.5.dp, GoldAccent)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = GoldLight, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Portal Seguro Judicial",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldLight
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF34D399))
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Tiempo real • ${preferences.profileMode}",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ChromeSilverBright
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Tu espacio jurídico paraguayo, en un solo lugar.",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ChromeSilverBright
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Consultá a Lexia IA, calculá honorarios Ley 1376/88 en vivo y gestioná expedientes con respaldo oficial del BACN, PJ y CSJ.",
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = ChromeSilverSatin
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.openLexiaChat() },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Abrir Chat Lexia", color = NavyDarkSurface, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { viewModel.navigateTo(AppNavigationScreen.Manual) },
                                border = BorderStroke(1.dp, GoldLight),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("btn_hero_open_manual")
                            ) {
                                Icon(Icons.Default.MenuBook, contentDescription = null, tint = GoldLight, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Manual de Uso", color = GoldLight, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 2. Chat Principal Lexia IA
        item(span = { GridItemSpan(2) }) {
            LandingLexiaHeroChatCard(
                uiState = uiState,
                viewModel = viewModel,
                onOpenFullScreenChat = { viewModel.openLexiaChat() }
            )
        }

        // 3. Calculadora de Honorarios y Liquidación en Vivo
        item(span = { GridItemSpan(2) }) {
            LandingLiveFeeCalculatorCard(
                calculatorViewModel = calculatorViewModel,
                onOpenFullCalculator = { viewModel.openFaculty(LegalFaculty.HONORARIOS) }
            )
        }

        // 4. Showcase Empresarial LEX IA (Imagen de Estudio Jurídico)
        item(span = { GridItemSpan(2) }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 3.dp else 1.5.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.navigateTo(AppNavigationScreen.Dashboard) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.lex_office_marble),
                        contentDescription = "Despacho Jurídico Corporativo LEX IA",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 96.dp, height = 82.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SUITE EMPRESARIAL • ${OfficialLegalSources.PLATFORM_DOMAIN.uppercase()}",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = LexThemeTokens.goldText
                        )
                        Text(
                            text = "Estudio Jurídico Digital Paraguay",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tablero de casos, vencimientos CSJ, directorio, calendario judicial y reportes PDF.",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = LexThemeTokens.goldText)
                }
            }
        }

        // 5. Acceso Rápido
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACCESO RÁPIDO LEX IA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LexThemeTokens.goldText,
                    letterSpacing = 1.sp
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .clickable { viewModel.openCalculationHistory() }
                        .testTag("btn_grid_open_history")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.History, contentDescription = "Historial", tint = LexThemeTokens.goldText, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Historial Room", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        items(quickCards) { (title, sub, routePair) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(13.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.navigateTo(routePair.first) }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(routePair.second, contentDescription = title, tint = LexThemeTokens.goldText, modifier = Modifier.padding(6.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(sub, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
        }

        // 6. Módulos Integrados del Ecosistema LEX IA
        item(span = { GridItemSpan(2) }) {
            Text(
                text = "MÓDULOS INTEGRADOS (${platformModules.size})",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = LexThemeTokens.blueText,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        items(platformModules, key = { it.id }) { mod ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(13.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.navigateTo(mod.route) }
                    .testTag("home_module_${mod.id}")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(mod.icon, contentDescription = mod.title, tint = LexThemeTokens.goldText, modifier = Modifier.size(20.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = LexThemeTokens.blueText, modifier = Modifier.size(14.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(mod.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                    Text(mod.description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
        }

        // 7. Las 12 Facultades Legales LEX IA
        item(span = { GridItemSpan(2) }) {
            Text(
                text = "LAS 12 FACULTADES ESPECIALIZADAS LEX IA",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = LexThemeTokens.goldText,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        items(LegalFaculty.entries, key = { it.code }) { faculty ->
            FacultyGridItem(
                faculty = faculty,
                isDark = isDark,
                onClick = { viewModel.openFaculty(faculty) }
            )
        }

        // 8. Fuentes Oficiales de Paraguay (8 enlaces requeridos)
        item(span = { GridItemSpan(2) }) {
            Text(
                text = "FUENTES OFICIALES DE LEGISLACIÓN PARAGUAYA",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = LexThemeTokens.blueText,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        items(OfficialLegalSources.allSources, key = { it.id }) { src ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(src.url)))
                    }
                    .testTag("home_source_${src.id}")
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
                    Text(src.shortName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                    Text(src.url.removePrefix("https://"), fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
        }

        // 9. Footer Institucional www.lexiapy.com
        item(span = { GridItemSpan(2) }) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = NavyDarkSurface,
                border = BorderStroke(1.dp, ChromeBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 12.dp)
                    .clickable {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(OfficialLegalSources.PLATFORM_URL)))
                    }
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "LEX IA PARAGUAY • ${OfficialLegalSources.PLATFORM_DOMAIN}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldLight
                    )
                    Text(
                        text = "Ecosistema jurídico empresarial en tiempo real anclado a BACN, Poder Judicial y CSJ • Supervisión Humana Primero",
                        fontSize = 10.sp,
                        color = ChromeSilverSatin
                    )
                }
            }
        }
    }
}

@Composable
private fun FacultyGridItem(
    faculty: LegalFaculty,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("grid_faculty_${faculty.code}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) NavySurfaceContainer else MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .size(36.dp)
                        .border(1.dp, GoldAccent.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = faculty.icon,
                        contentDescription = faculty.title,
                        tint = LexThemeTokens.goldText,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                if (faculty.badge.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = LexThemeTokens.subtleContainer,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = faculty.badge,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = LexThemeTokens.blueText,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "LEX IA ${faculty.title}",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )

            Text(
                text = faculty.subtitle,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = faculty.normReference,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = LexThemeTokens.goldText,
                maxLines = 1
            )
        }
    }
}

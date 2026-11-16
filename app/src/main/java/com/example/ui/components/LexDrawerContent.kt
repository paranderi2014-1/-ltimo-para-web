package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.UserPreferencesEntity
import com.example.data.legal.OfficialLegalSources
import com.example.data.model.LegalFaculty
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.ChromeSilverBright
import com.example.ui.theme.ChromeSilverMuted
import com.example.ui.theme.ChromeSilverSatin
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.NavyDarkSurface
import com.example.ui.theme.NavySurfaceContainer
import com.example.viewmodel.AppNavigationScreen

private data class DrawerNavItem(
    val title: String,
    val icon: ImageVector,
    val screen: AppNavigationScreen,
    val testTag: String
)

@Composable
fun LexDrawerContent(
    currentScreen: AppNavigationScreen,
    preferences: UserPreferencesEntity,
    onNavigate: (AppNavigationScreen) -> Unit,
    onOpenCalculatorFaculty: () -> Unit,
    onProfileModeChange: (String) -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isProfessional = preferences.profileMode.equals("Profesional", ignoreCase = true)

    val platformItems = listOf(
        DrawerNavItem("Inicio LEX IA", Icons.Default.Home, AppNavigationScreen.HomeGrid, "nav_inicio"),
        DrawerNavItem("Asistente IA Lexia", Icons.Default.AutoAwesome, AppNavigationScreen.LexiaChat, "nav_asistente"),
        DrawerNavItem("LexiaPrompt (/lexiaprompt)", Icons.Default.Description, AppNavigationScreen.LexiaPrompt, "nav_lexiaprompt"),
        DrawerNavItem("Manual de Uso (/manual)", Icons.Default.MenuBook, AppNavigationScreen.Manual, "nav_manual"),
        DrawerNavItem("Documentos LEX IA", Icons.Default.Description, AppNavigationScreen.Documentos, "nav_documentos"),
        DrawerNavItem("Base de Leyes (/base-legal)", Icons.Default.AccountBalance, AppNavigationScreen.BaseLegal, "nav_base_legal"),
        DrawerNavItem("Historial Room", Icons.Default.History, AppNavigationScreen.CalculationHistory, "nav_historial")
    )

    val caseManagementItems = listOf(
        DrawerNavItem("Tablero de Casos (/dashboard)", Icons.Default.Dashboard, AppNavigationScreen.Dashboard, "nav_dashboard"),
        DrawerNavItem("Lista de Expedientes (/expedientes)", Icons.Default.FolderOpen, AppNavigationScreen.Expedientes, "nav_expedientes"),
        DrawerNavItem("Nuevo Caso (/nuevo-caso)", Icons.Default.AddCircleOutline, AppNavigationScreen.NuevoCaso, "nav_nuevo_caso"),
        DrawerNavItem("Calendario Judicial (/calendario)", Icons.Default.CalendarMonth, AppNavigationScreen.CalendarioJudicial, "nav_calendario"),
        DrawerNavItem("Directorio Contactos (/contactos)", Icons.Default.Contacts, AppNavigationScreen.DirectorioContactos, "nav_contactos"),
        DrawerNavItem("Reporte de Actividad (/reportes)", Icons.Default.Assessment, AppNavigationScreen.ReporteActividad, "nav_reportes")
    )

    val professionalItems = listOf(
        DrawerNavItem("Vigilancia CSJ", Icons.Default.NotificationsActive, AppNavigationScreen.VigilanciaCsj, "nav_vigilancia"),
        DrawerNavItem("Gestión Profesional", Icons.Default.Work, AppNavigationScreen.GestionProfesional, "nav_gestion"),
        DrawerNavItem("Lexia Live", Icons.Default.Mic, AppNavigationScreen.LexiaLive, "nav_lexia_live"),
        DrawerNavItem("Herramientas Avanzadas", Icons.Default.Build, AppNavigationScreen.HerramientasAvanzadas, "nav_avanzadas"),
        DrawerNavItem("Marketplace LEX IA", Icons.Default.Store, AppNavigationScreen.Marketplace, "nav_marketplace")
    )

    val resourceItems = listOf(
        DrawerNavItem("Academia LEX IA", Icons.Default.School, AppNavigationScreen.Academia, "nav_academia"),
        DrawerNavItem("Planes LEX IA", Icons.Default.WorkspacePremium, AppNavigationScreen.Planes, "nav_planes"),
        DrawerNavItem("Configuración (/configuracion)", Icons.Default.Settings, AppNavigationScreen.Configuracion, "nav_configuracion"),
        DrawerNavItem("Contacto (${OfficialLegalSources.PLATFORM_DOMAIN})", Icons.Default.Email, AppNavigationScreen.Contacto, "nav_contacto")
    )

    ModalDrawerSheet(
        drawerContainerColor = NavyDarkSurface,
        drawerContentColor = ChromeSilverBright,
        modifier = modifier.width(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .background(NavyDarkSurface)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            // Brand Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onNavigate(AppNavigationScreen.HomeGrid) }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.lex_emblem_scale),
                        contentDescription = "LEX IA Paraguay",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, GoldAccent, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "LEX IA",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp,
                            color = ChromeSilverBright
                        )
                        Text(
                            text = OfficialLegalSources.PLATFORM_DOMAIN.uppercase(),
                            fontSize = 9.sp,
                            letterSpacing = 1.2.sp,
                            color = GoldLight
                        )
                    }
                }
                IconButton(onClick = onToggleTheme, modifier = Modifier.testTag("drawer_toggle_theme")) {
                    Icon(
                        imageVector = if (preferences.useDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Cambiar Tema",
                        tint = GoldAccent
                    )
                }
            }

            // Vista de Trabajo Switcher (General vs Profesional)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = NavySurfaceContainer,
                border = BorderStroke(1.dp, ChromeBorder),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "VISTA DE TRABAJO",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = ChromeSilverSatin
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("General", "Profesional").forEach { mode ->
                            val selected = preferences.profileMode.equals(mode, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { onProfileModeChange(mode) },
                                label = { Text(mode, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAccent,
                                    selectedLabelColor = NavyDarkSurface,
                                    containerColor = NavyDarkSurface,
                                    labelColor = ChromeSilverSatin
                                ),
                                modifier = Modifier.testTag("drawer_profile_$mode")
                            )
                        }
                    }
                    Text(
                        text = if (isProfessional) "Todos los módulos profesionales activos" else "Vista simplificada para consultas y cálculos",
                        fontSize = 10.sp,
                        color = ChromeSilverMuted
                    )
                }
            }

            DrawerSectionLabel("PLATAFORMA")
            platformItems.forEach { item ->
                DrawerNavRow(
                    title = item.title,
                    icon = item.icon,
                    selected = currentScreen == item.screen,
                    testTag = item.testTag,
                    onClick = { onNavigate(item.screen) }
                )
            }
            DrawerNavRow(
                title = "Calculadoras y PDF",
                icon = Icons.Default.Calculate,
                selected = currentScreen is AppNavigationScreen.FacultyDetail && currentScreen.faculty == LegalFaculty.HONORARIOS,
                testTag = "nav_calculadoras",
                onClick = onOpenCalculatorFaculty
            )

            DrawerSectionLabel("GESTIÓN DE CASOS")
            caseManagementItems.forEach { item ->
                DrawerNavRow(
                    title = item.title,
                    icon = item.icon,
                    selected = currentScreen == item.screen,
                    testTag = item.testTag,
                    onClick = { onNavigate(item.screen) }
                )
            }

            if (isProfessional) {
                DrawerSectionLabel("ENTORNO PROFESIONAL")
                professionalItems.forEach { item ->
                    DrawerNavRow(
                        title = item.title,
                        icon = item.icon,
                        selected = currentScreen == item.screen,
                        testTag = item.testTag,
                        onClick = { onNavigate(item.screen) }
                    )
                }
            }

            DrawerSectionLabel("RECURSOS")
            resourceItems.forEach { item ->
                DrawerNavRow(
                    title = item.title,
                    icon = item.icon,
                    selected = currentScreen == item.screen,
                    testTag = item.testTag,
                    onClick = { onNavigate(item.screen) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = ChromeBorder)
            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(GoldAccent)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = OfficialLegalSources.PLATFORM_DOMAIN,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChromeSilverBright
                    )
                    Text(
                        text = "Gemini SDK + 8 Fuentes Oficiales PY",
                        fontSize = 10.sp,
                        color = ChromeSilverMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
        color = ChromeSilverMuted,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp, start = 8.dp)
    )
}

@Composable
private fun DrawerNavRow(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) Color.White.copy(alpha = 0.12f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (selected) GoldAccent else GoldLight.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else ChromeSilverSatin
            )
        }
    }
}

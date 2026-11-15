package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.UserPreferencesEntity
import com.example.data.legal.OfficialLegalSources
import com.example.ui.theme.ChromeBlueAccent
import com.example.ui.theme.GoldAccent
import com.example.viewmodel.WorkspaceViewModel

@Composable
fun ConfiguracionScreen(
    preferences: UserPreferencesEntity,
    workspaceViewModel: WorkspaceViewModel,
    modifier: Modifier = Modifier
) {
    var lawyerName by remember(preferences.lawyerName) { mutableStateOf(preferences.lawyerName) }
    var lawFirmName by remember(preferences.lawFirmName) { mutableStateOf(preferences.lawFirmName) }
    var matricula by remember(preferences.matriculaCsj) { mutableStateOf(preferences.matriculaCsj) }
    var profileMode by remember(preferences.profileMode) { mutableStateOf(preferences.profileMode) }
    var alertsEnabled by remember(preferences.alertsEnabled) { mutableStateOf(preferences.alertsEnabled) }
    var alertSchedule by remember(preferences.alertSchedule) { mutableStateOf(preferences.alertSchedule) }
    var daysWarning by remember(preferences.daysAdvanceWarning) { mutableFloatStateOf(preferences.daysAdvanceWarning.toFloat()) }
    var useDarkTheme by remember(preferences.useDarkTheme) { mutableStateOf(preferences.useDarkTheme) }

    LaunchedEffect(preferences) {
        lawyerName = preferences.lawyerName
        lawFirmName = preferences.lawFirmName
        matricula = preferences.matriculaCsj
        profileMode = preferences.profileMode
        alertsEnabled = preferences.alertsEnabled
        alertSchedule = preferences.alertSchedule
        daysWarning = preferences.daysAdvanceWarning.toFloat()
        useDarkTheme = preferences.useDarkTheme
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_configuracion"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "CONFIGURACIÓN LEX IA • ${OfficialLegalSources.PLATFORM_DOMAIN.uppercase()}",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = GoldAccent
            )
            Text(
                text = "Preferencias Personales y Alertas Legales",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
        }

        // Perfil Profesional
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("PERFIL DEL PROFESIONAL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                    }
                    OutlinedTextField(
                        value = lawyerName,
                        onValueChange = { lawyerName = it },
                        label = { Text("Nombre del Abogado / Usuario") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = lawFirmName,
                        onValueChange = { lawFirmName = it },
                        label = { Text("Estudio Jurídico / Organización") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = matricula,
                        onValueChange = { matricula = it },
                        label = { Text("Matrícula CSJ Paraguay") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Vista de Trabajo & Apariencia
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = ChromeBlueAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("VISTA DE TRABAJO Y TEMA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ChromeBlueAccent)
                    }
                    Text("Perfil de Módulos (General vs Profesional)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("General", "Profesional").forEach { mode ->
                            FilterChip(
                                selected = profileMode == mode,
                                onClick = { profileMode = mode },
                                label = { Text(mode) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (useDarkTheme) "Modo Oscuro Corporativo (Navy & Oro)" else "Modo Claro Ejecutivo (www.lexiapy.com)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text("Cambiá al instante entre la vista clara y nocturna", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = useDarkTheme,
                            onCheckedChange = {
                                useDarkTheme = it
                                workspaceViewModel.updatePreferences(
                                    preferences.copy(useDarkTheme = it)
                                )
                            },
                            modifier = Modifier.testTag("switch_dark_theme")
                        )
                    }
                }
            }
        }

        // Notificaciones Legales CSJ
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("NOTIFICACIONES LEGALES Y PLAZOS CSJ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Alertas de Movimientos CSJ", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Monitoreo automático de vencimientos perentorios", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = alertsEnabled,
                            onCheckedChange = { alertsEnabled = it }
                        )
                    }
                    OutlinedTextField(
                        value = alertSchedule,
                        onValueChange = { alertSchedule = it },
                        label = { Text("Horarios de sincronización judicial") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Anticipación de alerta de vencimientos: ${daysWarning.toInt()} días hábiles",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Slider(
                        value = daysWarning,
                        onValueChange = { daysWarning = it },
                        valueRange = 1f..15f,
                        steps = 13
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    workspaceViewModel.updatePreferences(
                        UserPreferencesEntity(
                            id = 1,
                            lawyerName = lawyerName,
                            lawFirmName = lawFirmName,
                            matriculaCsj = matricula,
                            profileMode = profileMode,
                            alertsEnabled = alertsEnabled,
                            alertSchedule = alertSchedule,
                            daysAdvanceWarning = daysWarning.toInt(),
                            useDarkTheme = useDarkTheme
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("btn_save_preferences")
            ) {
                Icon(Icons.Default.Save, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Guardar Configuración en Room",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

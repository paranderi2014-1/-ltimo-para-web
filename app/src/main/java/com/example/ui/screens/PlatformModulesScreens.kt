package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.legal.OfficialLegalSources
import com.example.data.model.LegalFaculty
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LexThemeTokens
import com.example.viewmodel.AppNavigationScreen
import com.example.viewmodel.LexUiState
import com.example.viewmodel.LexViewModel
import kotlinx.coroutines.delay

private data class GuidedTemplate(
    val id: String,
    val title: String,
    val norm: String,
    val summary: String,
    val draftSkeleton: String
)

@Composable
fun DocumentosLexIaScreen(
    uiState: LexUiState,
    lexViewModel: LexViewModel,
    modifier: Modifier = Modifier
) {
    val templates = remember {
        listOf(
            GuidedTemplate(
                id = "alquiler",
                title = "Contrato de Alquiler (Locación)",
                norm = "Arts. 803 y ss. Código Civil (Ley 1183/85)",
                summary = "Plazo, canon mensual en Gs., depósito de garantía, gastos y entrega del inmueble.",
                draftSkeleton = "CONTRATO DE LOCACIÓN DE INMUEBLE URBANO (${OfficialLegalSources.PLATFORM_DOMAIN})\nConforme a los Arts. 803 a 844 del Código Civil Paraguayo (Ley N° 1183/85).\nObjeto, canon locativo mensual, plazo, garantía y jurisdicción en la República del Paraguay."
            ),
            GuidedTemplate(
                id = "trabajo",
                title = "Contrato Individual de Trabajo",
                norm = "Ley N° 213/93 Código del Trabajo",
                summary = "Jornada ordinaria, salario mínimo vigente, funciones y período de prueba.",
                draftSkeleton = "CONTRATO INDIVIDUAL DE TRABAJO (${OfficialLegalSources.PLATFORM_DOMAIN})\nBajo la Ley N° 213/93 y Res. MTESS N° 670/2026.\nJornada máxima, remuneración base, registro en IPS y MTESS."
            ),
            GuidedTemplate(
                id = "sedeco",
                title = "Nota de Reclamo ante SEDECO",
                norm = "Ley N° 1334/98 Defensa del Consumidor",
                summary = "Relato de hechos, petición concreta, devolución o reparación y pruebas.",
                draftSkeleton = "SEÑOR/A MINISTRO/A SECRETARIO/A EJECUTIVO/A DE LA SEDECO\nReclamo formal amparado en los Arts. 6, 28 y 39 de la Ley N° 1334/98 de Defensa del Consumidor y del Usuario."
            ),
            GuidedTemplate(
                id = "compraventa",
                title = "Contrato de Compraventa",
                norm = "Arts. 737 y ss. Código Civil (Ley 1183/85)",
                summary = "Individualización del bien, precio pactado, forma de pago y tradición.",
                draftSkeleton = "CONTRATO PRIVADO DE COMPRAVENTA (${OfficialLegalSources.PLATFORM_DOMAIN})\nRegido por los Arts. 737 y siguientes del Código Civil de la República del Paraguay."
            ),
            GuidedTemplate(
                id = "testamento",
                title = "Minuta de Testamento",
                norm = "Arts. 2608 y ss. Código Civil Paraguayo",
                summary = "Disposición de última voluntad, bienes, legítima hereditaria y beneficiarios.",
                draftSkeleton = "MINUTA ORIENTATIVA DE DISPOSICIÓN TESTAMENTARIA\nSujeta a protocolización notarial y respeto de la legítima hereditaria (Arts. 2597 y 2608 C.C.P.)."
            )
        )
    }
    var selectedTemplate by remember { mutableStateOf<GuidedTemplate?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("screen_documentos"),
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
                    Text(
                        text = "DOCUMENTOS Y REDACCIÓN LEX IA • ${OfficialLegalSources.PLATFORM_DOMAIN.uppercase()}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                    Text("Plantillas Guiadas y Redactor Profesional", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text(
                        text = "Seleccioná una plantilla paraguaya o abrí el generador completo de 92 cláusulas contractuales.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { lexViewModel.openFaculty(LegalFaculty.CONTRATOS) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Redactor 92 Cláusulas", color = MaterialTheme.colorScheme.onPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { lexViewModel.openFaculty(LegalFaculty.ESCRITOS) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Escritos Judiciales", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        items(templates, key = { it.id }) { tpl ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (selectedTemplate?.id == tpl.id) GoldAccent else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth().clickable { selectedTemplate = tpl }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Description, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tpl.title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(tpl.norm, fontSize = 11.sp, color = LexThemeTokens.blueText, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(tpl.summary, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        selectedTemplate?.let { tpl ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, GoldAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("BORRADOR ESTRUCTURAL: ${tpl.title.uppercase()}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(tpl.draftSkeleton, fontSize = 12.sp, lineHeight = 18.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                lexViewModel.sendChatMessage("Redacta un borrador completo en Paraguay de: ${tpl.title} (${tpl.norm})")
                                lexViewModel.openLexiaChat()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Completar Redacción con Lexia IA", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GestionProfesionalScreen(
    lexViewModel: LexViewModel,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        Triple("Tablero de Casos (/dashboard)", "KPIs, plazos críticos y estado general del estudio", AppNavigationScreen.Dashboard),
        Triple("Lista de Expedientes (/expedientes)", "Búsqueda y filtros por fuero y riesgo", AppNavigationScreen.Expedientes),
        Triple("Registrar Nuevo Caso (/nuevo-caso)", "Alta de expediente, carátula y documentos", AppNavigationScreen.NuevoCaso),
        Triple("Calendario Judicial (/calendario)", "Audiencias, diligencias y vencimientos CPC", AppNavigationScreen.CalendarioJudicial),
        Triple("Directorio de Contactos (/contactos)", "Clientes, juzgados, fiscalías y colegas", AppNavigationScreen.DirectorioContactos),
        Triple("Reporte de Actividad (/reportes)", "Gráficos mensuales y exportación PDF", AppNavigationScreen.ReporteActividad)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("screen_gestion_profesional"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.lex_office_marble),
                        contentDescription = "Gestión Estudio Jurídico LEX IA",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(115.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "GESTIÓN PROFESIONAL LEX IA • ${OfficialLegalSources.PLATFORM_DOMAIN.uppercase()}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = LexThemeTokens.goldText
                        )
                        Text("Organización Integral del Estudio Jurídico", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        Text("Accedé al entorno completo de casos, agenda judicial, contactos, métricas y time-tracking.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        items(items) { (title, desc, route) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().clickable { lexViewModel.navigateTo(route) }
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, tint = LexThemeTokens.goldText)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = LexThemeTokens.blueText)
                }
            }
        }

        item {
            Button(
                onClick = { lexViewModel.openFaculty(LegalFaculty.GESTION) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Abrir Cronómetro de Facturación CRM", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun LexiaLiveScreen(
    lexViewModel: LexViewModel,
    modifier: Modifier = Modifier
) {
    var isRecording by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(0) }
    var notes by remember { mutableStateOf("Audiencia de conciliación y sustanciación de prueba testifical ante Juzgado Civil...") }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000L)
            seconds += 1
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("screen_lexia_live"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GoldAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("LEXIA LIVE • ASISTENCIA EN AUDIENCIAS (${OfficialLegalSources.PLATFORM_DOMAIN})", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                    Text("Asistente en Tiempo Real para Audiencias", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text("Control de tiempo de alegatos, minuta en vivo y consulta instantánea a Lexia IA durante audiencias.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { isRecording = !isRecording },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isRecording) MaterialTheme.colorScheme.error else GoldAccent),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(if (isRecording) Icons.Default.Stop else Icons.Default.Mic, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isRecording) "Detener Sesión (${seconds}s)" else "Iniciar Sesión de Audiencia",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Minuta y Objeciones en Vivo") },
                minLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    lexViewModel.sendChatMessage("Analiza estratégicamente estas notas de audiencia en Paraguay y sugiere objeciones procesales: $notes")
                    lexViewModel.openLexiaChat()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Evaluar Minuta con Lexia IA (Gemini)")
            }
        }
    }
}

@Composable
fun HerramientasAvanzadasScreen(
    lexViewModel: LexViewModel,
    modifier: Modifier = Modifier
) {
    val tools = listOf(
        Triple("Vigilancia Procesal CSJ", "Monitoreo de expedientes y análisis Gemini SDK", { lexViewModel.openVigilanciaCsj() }),
        Triple("Privacidad & Anonimización", "Cumplimiento Ley 7593/25 Zero-Cloud PII", { lexViewModel.openFaculty(LegalFaculty.PRIVACIDAD) }),
        Triple("Revisión E-Discovery IA", "Clasificación documental y auditoría de pruebas", { lexViewModel.openFaculty(LegalFaculty.REVISION) }),
        Triple("Análisis Predictivo IA", "Estimación procesal en 2da Instancia CSJ", { lexViewModel.openFaculty(LegalFaculty.PREDICCION) }),
        Triple("Litigios Laborales", "Tablero de audiencias CPT y plazos", { lexViewModel.openFaculty(LegalFaculty.LITIGIOS_LABORALES) }),
        Triple("Compliance MTESS", "Auditoría Decreto 1989/24 y cálculo de multas", { lexViewModel.openFaculty(LegalFaculty.COMPLIANCE) }),
        Triple("Juicios Ejecutivos CPC", "Pagarés, cheques y liquidación Art. 439 CPC", { lexViewModel.openFaculty(LegalFaculty.EJECUTIVOS) }),
        Triple("Arquitectura Cloud & API", "Infraestructura técnica multi-región LEX IA", { lexViewModel.openFaculty(LegalFaculty.ARQUITECTURA_CLOUD) })
    )

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("screen_avanzadas"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "HERRAMIENTAS AVANZADAS LEX IA • ${OfficialLegalSources.PLATFORM_DOMAIN.uppercase()}",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = GoldAccent
            )
            Text("Suite Profesional Complementaria", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text("Transcripción, vigilancia, firma, privacidad Ley 7593/25, predicción, revisión e infraestructura cloud.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        items(tools) { (title, desc, action) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().clickable { action() }
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = GoldAccent)
                }
            }
        }
    }
}

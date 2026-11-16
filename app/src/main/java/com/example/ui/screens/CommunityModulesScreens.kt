package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Store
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.legal.OfficialLegalSources
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LexThemeTokens
import com.example.ui.theme.NavyDarkSurface
import com.example.viewmodel.AppNavigationScreen
import com.example.viewmodel.LexViewModel

@Composable
fun AcademiaLexIaScreen(
    lexViewModel: LexViewModel,
    modifier: Modifier = Modifier
) {
    val lessons = remember {
        listOf(
            Triple("Ley N° 1376/88 — Regulación de Honorarios", "Escala del 5% al 20% en 1ra instancia (Art. 32) y reducciones en juicios ejecutivos (Art. 34).", "Art. 32 y 34 Ley 1376/88"),
            Triple("Ley N° 213/93 — Preaviso e Indemnización", "Cómputo de antigüedad, 15 salarios por año (Art. 91) y estabilidad especial a los 10 años (Art. 94).", "Arts. 87, 91 y 94 C.T."),
            Triple("Art. 439 C.P.C. — Títulos Ejecutivos", "Requisitos del pagaré a la orden, cheque protestado y plazo perentorio de 5 días para excepciones.", "Arts. 439 y 451 C.P.C.")
        )
    }

    var quizAnswered by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("screen_academia"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("ACADEMIA LEX IA • ${OfficialLegalSources.PLATFORM_DOMAIN.uppercase()}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
            Text("Guías, Lecciones y Tests Jurídicos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }

        items(lessons) { (title, summary, ref) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.School, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(summary, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(ref, fontSize = 11.sp, color = LexThemeTokens.blueText, fontWeight = FontWeight.SemiBold)
                        OutlinedButton(onClick = {
                            lexViewModel.sendChatMessage("Explica detalladamente para estudio jurídico: $title ($ref)")
                            lexViewModel.openLexiaChat()
                        }) {
                            Text("Profundizar con Lexia", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GoldAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("TEST RÁPIDO DE EVALUACIÓN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.goldText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Según el Art. 451 del Código Procesal Civil de Paraguay, ¿cuál es el plazo perentorio para oponer excepciones tras la citación de remate?", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    val options = listOf("3 días hábiles", "5 días perentorios", "10 días hábiles")
                    options.forEachIndexed { idx, opt ->
                        OutlinedButton(
                            onClick = { quizAnswered = idx },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                if (quizAnswered == idx) (if (idx == 1) LexThemeTokens.successColor else MaterialTheme.colorScheme.error)
                                else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                        ) {
                            Text(opt, fontSize = 12.sp)
                        }
                    }
                    quizAnswered?.let { ans ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (ans == 1) "¡Correcto! Art. 451 C.P.C.: 5 días perentorios." else "Respuesta correcta: 5 días perentorios (Art. 451 C.P.C.).",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (ans == 1) LexThemeTokens.successColor else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MarketplaceLexIaScreen(
    lexViewModel: LexViewModel,
    modifier: Modifier = Modifier
) {
    val addons = listOf(
        Triple("Conector Gestión CSJ & Expediente Electrónico", "Acceso directo a consultas de despachos y tasas en apps.csj.gov.py", { lexViewModel.openVigilanciaCsj() }),
        Triple("Paquete de 92 Cláusulas Paraguayas", "Contratos laborales Ley 213/93 y civiles Ley 1183/85", { lexViewModel.navigateTo(AppNavigationScreen.Documentos) }),
        Triple("Motor de Liquidación Laboral y PDF", "Cálculos certificados con exportación PDF para tribunales", { lexViewModel.navigateTo(AppNavigationScreen.ReporteActividad) })
    )
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("screen_marketplace"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("MARKETPLACE LEX IA • ${OfficialLegalSources.PLATFORM_DOMAIN.uppercase()}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
            Text("Módulos y Servicios Profesionales", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }
        items(addons) { (title, desc, action) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().clickable { action() }
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Store, contentDescription = null, tint = GoldAccent)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun PlanesLexIaScreen(
    onOpenPlatformSite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val plans = listOf(
        Triple("LEX IA General", "Acceso Ciudadano & Estudiantes", listOf("Chat Lexia IA con fuentes BACN/CSJ", "Calculadoras de Honorarios y Laboral", "Base de Leyes Paraguayas", "Academia Jurídica")),
        Triple("LEX IA Profesional", "Abogados Litigantes Independientes", listOf("Todo lo de General +", "Tablero y Lista de Expedientes Room", "Vigilancia CSJ + Dictámenes Gemini", "Exportación e Informes PDF")),
        Triple("LEX IA Estudio & Empresas", "Firmas Jurídicas y Compliance", listOf("Todo lo de Profesional +", "Múltiples causas y Reportes Canvas", "Compliance MTESS Dec. 1989/24", "Anonimización Ley 7593/25"))
    )
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("screen_planes"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(
                        id = if (LexThemeTokens.isDark) R.drawable.lex_ia_launcher_fg_1794208179399 else R.drawable.lex_banner_light
                    ),
                    contentDescription = "Planes Corporativos LEX IA",
                    contentScale = if (LexThemeTokens.isDark) ContentScale.Fit else ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (LexThemeTokens.isDark) NavyDarkSurface else Color.Transparent)
                        .height(92.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("PLANES Y SERVICIOS • ${OfficialLegalSources.PLATFORM_DOMAIN.uppercase()}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.goldText)
            Text("Soluciones para Cada Perfil Jurídico", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }
        items(plans) { (name, sub, features) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = LexThemeTokens.goldText)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(name, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            Text(sub, fontSize = 11.sp, color = LexThemeTokens.blueText)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    features.forEach { feat ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LexThemeTokens.successColor, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(feat, fontSize = 12.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onOpenPlatformSite,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Consultar en ${OfficialLegalSources.PLATFORM_DOMAIN}", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ContactoLexIaScreen(
    onNavigateToConfig: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("screen_contacto"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GoldAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.lex_office_marble),
                        contentDescription = "Oficina Institucional LEX IA Paraguay",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    )
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("CANALES INSTITUCIONALES LEX IA PARAGUAY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.goldText)
                        Text(OfficialLegalSources.PLATFORM_DOMAIN, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        Text("Plataforma Jurídica Inteligente adaptada íntegramente a la legislación vigente de la República del Paraguay.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(OfficialLegalSources.PLATFORM_URL))) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.OpenInBrowser, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Visitar ${OfficialLegalSources.PLATFORM_DOMAIN}", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = onNavigateToConfig, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Text("Configurar Perfil y Alertas Legales")
                        }
                    }
                }
            }
        }

        item {
            Text("ENLACES OFICIALES INTEGRADOS EN LEX IA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LexThemeTokens.blueText)
        }

        items(OfficialLegalSources.allSources, key = { it.id }) { src ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().clickable {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(src.url)))
                }
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(src.title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(src.url, fontSize = 11.sp, color = LexThemeTokens.blueText)
                    }
                    Icon(Icons.Default.OpenInBrowser, contentDescription = src.title, tint = LexThemeTokens.goldText, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

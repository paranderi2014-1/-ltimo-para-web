package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.SavedCalculationEntity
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
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.LexUiState
import com.example.viewmodel.LexViewModel

data class LegalCalculatorTab(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val testTag: String
)

/**
 * Pantalla principal con estructura de pestañas (Tabs) en Material 3 que separa
 * limpiamente el cálculo de honorarios profesionales de abogados (Ley 1376/88)
 * y la liquidación laboral por despido o renuncia (Ley 213/93), junto con el
 * historial persistente en Room Database.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HonorariosScreen(
    uiState: LexUiState,
    viewModel: LexViewModel,
    calculatorViewModel: CalculatorViewModel,
    savedCalculations: List<SavedCalculationEntity>,
    modifier: Modifier = Modifier
) {
    val calcUiState by calculatorViewModel.uiState.collectAsStateWithLifecycle()

    val tabs = listOf(
        LegalCalculatorTab(
            title = "Honorarios",
            subtitle = "Ley 1376/88",
            icon = Icons.Default.Scale,
            testTag = "tab_honorarios_1376"
        ),
        LegalCalculatorTab(
            title = "Laboral",
            subtitle = "Ley 213/93",
            icon = Icons.Default.Work,
            testTag = "tab_laboral_213"
        ),
        LegalCalculatorTab(
            title = "Historial",
            subtitle = "Room DB",
            icon = Icons.Default.History,
            testTag = "tab_historial_calculos"
        )
    )

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Cabecera con pestañas Material 3 (PrimaryTabRow)
        PrimaryTabRow(
            selectedTabIndex = calcUiState.selectedTab,
            containerColor = NavyDarkSurface,
            contentColor = ChromeSilverBright,
            modifier = Modifier.fillMaxWidth().testTag("tabrow_legal_calculator")
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = calcUiState.selectedTab == index
                Tab(
                    selected = isSelected,
                    onClick = {
                        calculatorViewModel.selectTab(index)
                        viewModel.selectSubTab(index)
                    },
                    modifier = Modifier.testTag(tab.testTag),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            if (index == 2 && savedCalculations.isNotEmpty()) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = ChromeBlueAccent,
                                            contentColor = NavyDarkSurface
                                        ) {
                                            Text(
                                                text = savedCalculations.size.toString(),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.title,
                                        tint = if (isSelected) ChromeSilverBright else ChromeSilverMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title,
                                    tint = if (isSelected) ChromeSilverBright else ChromeSilverMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Column {
                                Text(
                                    text = tab.title,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) ChromeSilverBright else ChromeSilverMuted
                                )
                                Text(
                                    text = tab.subtitle,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = if (isSelected) ChromeSilverSatin else ChromeSilverMuted.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                )
            }
        }

        // Contenido de la pestaña activa
        Box(modifier = Modifier.fillMaxSize()) {
            when (calcUiState.selectedTab) {
                0 -> {
                    // Pestaña 1: Cálculo de Honorarios Profesionales (Ley N° 1376/88)
                    HonorariosCalculatorScreen(
                        calculatorViewModel = calculatorViewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                1 -> {
                    // Pestaña 2: Liquidación Laboral (Ley N° 213/93 Código del Trabajo)
                    LaboralCalculatorScreen(
                        calculatorViewModel = calculatorViewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                2 -> {
                    // Pestaña 3: Historial de cálculos persistido en Room
                    CalculationHistoryScreen(
                        calculatorViewModel = calculatorViewModel,
                        lexViewModel = viewModel,
                        onNavigateBack = { calculatorViewModel.selectTab(0) },
                        onReopenHonorarios = { calculatorViewModel.selectTab(0) },
                        onReopenLaboral = { calculatorViewModel.selectTab(1) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

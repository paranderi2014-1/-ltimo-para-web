package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.legal.LegalEngine
import com.example.data.legal.OfficialLegalSources
import com.example.data.model.LegalFaculty
import com.example.ui.components.FacultyTabBar
import com.example.ui.components.LexDrawerContent
import com.example.ui.components.LexTopBar
import com.example.ui.screens.AcademiaLexIaScreen
import com.example.ui.screens.ArquitecturaCloudScreen
import com.example.ui.screens.BaseLegalScreen
import com.example.ui.screens.CalculationHistoryScreen
import com.example.ui.screens.CalendarioJudicialScreen
import com.example.ui.screens.ComplianceScreen
import com.example.ui.screens.ConfiguracionScreen
import com.example.ui.screens.ContactoLexIaScreen
import com.example.ui.screens.ContactosScreen
import com.example.ui.screens.ContratosScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DetalleCasoScreen
import com.example.ui.screens.DocumentosLexIaScreen
import com.example.ui.screens.EjecutivosScreen
import com.example.ui.screens.ExpedientesScreen
import com.example.ui.screens.GestionProfesionalScreen
import com.example.ui.screens.HerramientasAvanzadasScreen
import com.example.ui.screens.HomeScreenGrid
import com.example.ui.screens.HonorariosScreen
import com.example.ui.screens.JurisprudenciaScreen
import com.example.ui.screens.LexiaChatScreen
import com.example.ui.screens.LexiaLiveScreen
import com.example.ui.screens.LexiaPromptScreen
import com.example.ui.screens.ManualScreen
import com.example.ui.screens.MarketplaceLexIaScreen
import com.example.ui.screens.NuevoCasoScreen
import com.example.ui.screens.OtherFacultiesScreen
import com.example.ui.screens.PlanesLexIaScreen
import com.example.ui.screens.ReportesScreen
import com.example.ui.screens.VigilanciaCsjScreen
import com.example.ui.theme.LexIaTheme
import com.example.util.configureAppCheck
import com.example.viewmodel.AppNavigationScreen
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.LegalAiViewModel
import com.example.viewmodel.LexViewModel
import com.example.viewmodel.LexiaPromptViewModel
import com.example.viewmodel.WorkspaceViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: LexViewModel by viewModels()
    private val calculatorViewModel: CalculatorViewModel by viewModels()
    private val legalAiViewModel: LegalAiViewModel by viewModels()
    private val workspaceViewModel: WorkspaceViewModel by viewModels()
    private val lexiaPromptViewModel: LexiaPromptViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val preferences by workspaceViewModel.preferences.collectAsStateWithLifecycle()
            LexIaTheme(darkTheme = preferences.useDarkTheme) {
                LexApp(
                    viewModel = viewModel,
                    calculatorViewModel = calculatorViewModel,
                    legalAiViewModel = legalAiViewModel,
                    workspaceViewModel = workspaceViewModel,
                    lexiaPromptViewModel = lexiaPromptViewModel
                )
            }
        }
    }
}

@Composable
fun LexApp(
    viewModel: LexViewModel,
    calculatorViewModel: CalculatorViewModel,
    legalAiViewModel: LegalAiViewModel,
    workspaceViewModel: WorkspaceViewModel,
    lexiaPromptViewModel: LexiaPromptViewModel
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedCalculations by viewModel.savedCalculations.collectAsStateWithLifecycle()
    val calcUiState by calculatorViewModel.uiState.collectAsStateWithLifecycle()
    val cases by workspaceViewModel.cases.collectAsStateWithLifecycle()
    val events by workspaceViewModel.events.collectAsStateWithLifecycle()
    val contacts by workspaceViewModel.contacts.collectAsStateWithLifecycle()
    val preferences by workspaceViewModel.preferences.collectAsStateWithLifecycle()
    val selectedCase by workspaceViewModel.selectedCase.collectAsStateWithLifecycle()
    val workspaceFeedback by workspaceViewModel.workspaceFeedback.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    BackHandler(enabled = drawerState.isOpen || uiState.currentNavigation !is AppNavigationScreen.HomeGrid) {
        if (drawerState.isOpen) {
            coroutineScope.launch { drawerState.close() }
        } else {
            viewModel.navigateBack()
        }
    }

    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    LaunchedEffect(calcUiState.feedbackMessage) {
        calcUiState.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            calculatorViewModel.clearFeedback()
        }
    }

    LaunchedEffect(workspaceFeedback) {
        workspaceFeedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            workspaceViewModel.clearFeedback()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            LexDrawerContent(
                currentScreen = uiState.currentNavigation,
                preferences = preferences,
                onNavigate = { target ->
                    coroutineScope.launch { drawerState.close() }
                    viewModel.navigateTo(target)
                },
                onOpenCalculatorFaculty = {
                    coroutineScope.launch { drawerState.close() }
                    viewModel.openFaculty(LegalFaculty.HONORARIOS)
                },
                onProfileModeChange = { mode ->
                    workspaceViewModel.setProfileMode(mode)
                },
                onToggleTheme = {
                    workspaceViewModel.toggleDarkTheme()
                }
            )
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                when (uiState.currentNavigation) {
                    AppNavigationScreen.LexiaChat,
                    AppNavigationScreen.VigilanciaCsj,
                    AppNavigationScreen.CalculationHistory -> {
                        // Estas pantallas poseen su propia TopAppBar especializada con botón atrás
                    }
                    else -> {
                        LexTopBar(
                            sectionTitle = uiState.currentNavigation.breadcrumbLabel,
                            isDarkTheme = preferences.useDarkTheme,
                            onToggleTheme = { workspaceViewModel.toggleDarkTheme() },
                            onManualClick = { viewModel.navigateTo(AppNavigationScreen.Manual) },
                            onMenuClick = { coroutineScope.launch { drawerState.open() } },
                            onInfoClick = { viewModel.setShowInfoDialog(true) },
                            onHomeClick = if (uiState.currentNavigation is AppNavigationScreen.HomeGrid) null else {
                                { viewModel.navigateToHome() }
                            },
                            onChatClick = { viewModel.openLexiaChat() },
                            onHistoryClick = { viewModel.openCalculationHistory() }
                        )
                    }
                }
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = uiState.currentNavigation,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "ScreenTransition",
                    modifier = Modifier.weight(1f)
                ) { navigationTarget ->
                    when (navigationTarget) {
                        AppNavigationScreen.HomeGrid -> {
                            HomeScreenGrid(
                                uiState = uiState,
                                viewModel = viewModel,
                                calculatorViewModel = calculatorViewModel,
                                preferences = preferences
                            )
                        }

                        AppNavigationScreen.LexiaChat -> {
                            LexiaChatScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onBackClick = { viewModel.navigateBack() },
                                onToggleTheme = { workspaceViewModel.toggleDarkTheme() }
                            )
                        }

                        AppNavigationScreen.VigilanciaCsj -> {
                            VigilanciaCsjScreen(
                                onNavigateBack = { viewModel.navigateBack() },
                                legalAiViewModel = legalAiViewModel
                            )
                        }

                        AppNavigationScreen.CalculationHistory -> {
                            CalculationHistoryScreen(
                                calculatorViewModel = calculatorViewModel,
                                lexViewModel = viewModel,
                                onNavigateBack = { viewModel.navigateBack() },
                                onReopenHonorarios = {
                                    viewModel.openFaculty(LegalFaculty.HONORARIOS)
                                    calculatorViewModel.selectTab(0)
                                },
                                onReopenLaboral = {
                                    viewModel.openFaculty(LegalFaculty.HONORARIOS)
                                    calculatorViewModel.selectTab(1)
                                }
                            )
                        }

                        AppNavigationScreen.Dashboard -> {
                            DashboardScreen(
                                cases = cases,
                                events = events,
                                calculations = savedCalculations,
                                onOpenCaseDetail = { id ->
                                    workspaceViewModel.selectCase(id)
                                    viewModel.openDetalleCaso(id)
                                },
                                onNavigateToNewCase = { viewModel.navigateTo(AppNavigationScreen.NuevoCaso) },
                                onNavigateToCasesList = { viewModel.navigateTo(AppNavigationScreen.Expedientes) },
                                onNavigateToCalendar = { viewModel.navigateTo(AppNavigationScreen.CalendarioJudicial) },
                                onNavigateToReports = { viewModel.navigateTo(AppNavigationScreen.ReporteActividad) }
                            )
                        }

                        AppNavigationScreen.Expedientes -> {
                            ExpedientesScreen(
                                cases = cases,
                                onOpenCaseDetail = { id ->
                                    workspaceViewModel.selectCase(id)
                                    viewModel.openDetalleCaso(id)
                                },
                                onNavigateToNewCase = { viewModel.navigateTo(AppNavigationScreen.NuevoCaso) }
                            )
                        }

                        is AppNavigationScreen.DetalleCaso -> {
                            LaunchedEffect(navigationTarget.caseId) {
                                workspaceViewModel.selectCase(navigationTarget.caseId)
                            }
                            DetalleCasoScreen(
                                caseEntity = selectedCase ?: cases.firstOrNull { it.id == navigationTarget.caseId },
                                workspaceViewModel = workspaceViewModel,
                                legalAiViewModel = legalAiViewModel,
                                onDeletedOrBack = { viewModel.navigateTo(AppNavigationScreen.Expedientes) }
                            )
                        }

                        AppNavigationScreen.NuevoCaso -> {
                            NuevoCasoScreen(
                                workspaceViewModel = workspaceViewModel,
                                onCaseSaved = { createdId ->
                                    workspaceViewModel.selectCase(createdId)
                                    viewModel.openDetalleCaso(createdId)
                                }
                            )
                        }

                        AppNavigationScreen.Configuracion -> {
                            ConfiguracionScreen(
                                preferences = preferences,
                                workspaceViewModel = workspaceViewModel
                            )
                        }

                        AppNavigationScreen.BaseLegal -> {
                            BaseLegalScreen(
                                legalAiViewModel = legalAiViewModel,
                                onOpenJurisprudenciaModule = { viewModel.openFaculty(LegalFaculty.JURISPRUDENCIA) }
                            )
                        }

                        AppNavigationScreen.CalendarioJudicial -> {
                            CalendarioJudicialScreen(
                                events = events,
                                cases = cases,
                                workspaceViewModel = workspaceViewModel
                            )
                        }

                        AppNavigationScreen.DirectorioContactos -> {
                            ContactosScreen(
                                contacts = contacts,
                                workspaceViewModel = workspaceViewModel
                            )
                        }

                        AppNavigationScreen.ReporteActividad -> {
                            ReportesScreen(
                                cases = cases,
                                events = events,
                                calculations = savedCalculations
                            )
                        }

                        AppNavigationScreen.Documentos -> {
                            DocumentosLexIaScreen(
                                uiState = uiState,
                                lexViewModel = viewModel
                            )
                        }

                        AppNavigationScreen.GestionProfesional -> {
                            GestionProfesionalScreen(lexViewModel = viewModel)
                        }

                        AppNavigationScreen.LexiaLive -> {
                            LexiaLiveScreen(lexViewModel = viewModel)
                        }

                        AppNavigationScreen.HerramientasAvanzadas -> {
                            HerramientasAvanzadasScreen(lexViewModel = viewModel)
                        }

                        AppNavigationScreen.Academia -> {
                            AcademiaLexIaScreen(lexViewModel = viewModel)
                        }

                        AppNavigationScreen.Marketplace -> {
                            MarketplaceLexIaScreen(lexViewModel = viewModel)
                        }

                        AppNavigationScreen.Planes -> {
                            PlanesLexIaScreen(
                                onOpenPlatformSite = {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(OfficialLegalSources.PLATFORM_URL)))
                                }
                            )
                        }

                        AppNavigationScreen.Contacto -> {
                            ContactoLexIaScreen(
                                onNavigateToConfig = { viewModel.navigateTo(AppNavigationScreen.Configuracion) }
                            )
                        }

                        AppNavigationScreen.Manual -> {
                            ManualScreen(lexViewModel = viewModel)
                        }

                        AppNavigationScreen.LexiaPrompt -> {
                            LexiaPromptScreen(
                                promptViewModel = lexiaPromptViewModel,
                                preferences = preferences
                            )
                        }

                        is AppNavigationScreen.FacultyDetail -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                FacultyTabBar(
                                    selectedFaculty = uiState.currentFaculty,
                                    onFacultySelected = { viewModel.selectFaculty(it) }
                                )

                                when (uiState.currentFaculty) {
                                    LegalFaculty.HONORARIOS -> HonorariosScreen(
                                        uiState = uiState,
                                        viewModel = viewModel,
                                        calculatorViewModel = calculatorViewModel,
                                        savedCalculations = savedCalculations
                                    )
                                    LegalFaculty.JURISPRUDENCIA -> JurisprudenciaScreen(
                                        uiState = uiState,
                                        viewModel = viewModel,
                                        legalAiViewModel = legalAiViewModel
                                    )
                                    LegalFaculty.VIGILANCIA -> VigilanciaCsjScreen(
                                        onNavigateBack = { viewModel.navigateBack() },
                                        legalAiViewModel = legalAiViewModel
                                    )
                                    LegalFaculty.CONTRATOS -> ContratosScreen(
                                        uiState = uiState,
                                        viewModel = viewModel
                                    )
                                    LegalFaculty.EJECUTIVOS -> EjecutivosScreen(
                                        uiState = uiState,
                                        viewModel = viewModel
                                    )
                                    LegalFaculty.COMPLIANCE -> ComplianceScreen(
                                        uiState = uiState,
                                        viewModel = viewModel
                                    )
                                    LegalFaculty.ARQUITECTURA_CLOUD -> ArquitecturaCloudScreen()
                                    else -> OtherFacultiesScreen(
                                        faculty = uiState.currentFaculty,
                                        uiState = uiState,
                                        viewModel = viewModel
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.showInfoDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.setShowInfoDialog(false) },
            title = {
                Text(
                    text = "Ecosistema LEX IA Paraguay (${OfficialLegalSources.PLATFORM_DOMAIN})",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column {
                    Text(
                        text = "Plataforma jurídica en tiempo real adaptada íntegramente al ordenamiento jurídico de Paraguay.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "\n• Lexia IA: Chat jurídico con Gemini SDK anclado a BACN, Poder Judicial y CSJ.\n• Ley 1376/88 y Ley 213/93: Calculadoras en vivo y exportación de informes PDF.\n• Jornal Mínimo Vigente: ${LegalEngine.formatGuaranies(LegalEngine.CURRENT_JORNAL_MINIMO)} (${LegalEngine.JORNAL_RESOLUTION}).\n• Gestión Completa: Tablero, Expedientes, Calendario, Contactos, Reportes y Configuración en Room DB.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            dismissButton = {
                androidx.compose.material3.OutlinedButton(
                    onClick = {
                        viewModel.setShowInfoDialog(false)
                        viewModel.navigateTo(AppNavigationScreen.Manual)
                    }
                ) {
                    Text("Ver Manual")
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.setShowInfoDialog(false) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Entendido")
                }
            }
        )
    }
}

package com.example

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.legal.LegalEngine
import com.example.data.model.LegalFaculty
import com.example.ui.components.FacultyTabBar
import com.example.ui.components.LexTopBar
import com.example.ui.screens.ArquitecturaCloudScreen
import com.example.ui.screens.CalculationHistoryScreen
import com.example.ui.screens.ComplianceScreen
import com.example.ui.screens.ContratosScreen
import com.example.ui.screens.EjecutivosScreen
import com.example.ui.screens.HomeScreenGrid
import com.example.ui.screens.HonorariosScreen
import com.example.ui.screens.JurisprudenciaScreen
import com.example.ui.screens.LexiaChatScreen
import com.example.ui.screens.OtherFacultiesScreen
import com.example.ui.screens.VigilanciaCsjScreen
import com.example.ui.screens.VigilanciaScreen
import com.example.ui.theme.LexIaTheme
import com.example.util.configureAppCheck
import com.example.viewmodel.AppNavigationScreen
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.LexViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LexViewModel by viewModels()
    private val calculatorViewModel: CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            LexIaTheme {
                LexApp(
                    viewModel = viewModel,
                    calculatorViewModel = calculatorViewModel
                )
            }
        }
    }
}

@Composable
fun LexApp(
    viewModel: LexViewModel,
    calculatorViewModel: CalculatorViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedCalculations by viewModel.savedCalculations.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Interceptar botón atrás del sistema para volver a la cuadrícula de inicio
    BackHandler(enabled = uiState.currentNavigation !is AppNavigationScreen.HomeGrid) {
        viewModel.navigateToHome()
    }

    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            when (uiState.currentNavigation) {
                AppNavigationScreen.HomeGrid -> {
                    LexTopBar(
                        onInfoClick = { viewModel.setShowInfoDialog(true) },
                        onHomeClick = null,
                        onChatClick = { viewModel.openLexiaChat() },
                        onHistoryClick = { viewModel.openCalculationHistory() }
                    )
                }
                AppNavigationScreen.LexiaChat -> {
                    // El chat incluye su propia barra con navegación
                }
                AppNavigationScreen.VigilanciaCsj -> {
                    // Vigilancia CSJ incluye su propia TopAppBar especializada
                }
                AppNavigationScreen.CalculationHistory -> {
                    // Historial incluye su propia TopAppBar especializada
                }
                is AppNavigationScreen.FacultyDetail -> {
                    LexTopBar(
                        onInfoClick = { viewModel.setShowInfoDialog(true) },
                        onHomeClick = { viewModel.navigateToHome() },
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
                            viewModel = viewModel
                        )
                    }

                    AppNavigationScreen.LexiaChat -> {
                        LexiaChatScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onBackClick = { viewModel.navigateToHome() }
                        )
                    }

                    AppNavigationScreen.VigilanciaCsj -> {
                        VigilanciaCsjScreen(
                            onNavigateBack = { viewModel.navigateToHome() }
                        )
                    }

                    AppNavigationScreen.CalculationHistory -> {
                        CalculationHistoryScreen(
                            calculatorViewModel = calculatorViewModel,
                            lexViewModel = viewModel,
                            onNavigateBack = { viewModel.navigateToHome() },
                            onReopenHonorarios = {
                                viewModel.openFaculty(LegalFaculty.HONORARIOS)
                                viewModel.selectSubTab(0)
                            },
                            onReopenLaboral = {
                                viewModel.openFaculty(LegalFaculty.HONORARIOS)
                                viewModel.selectSubTab(1)
                            }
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
                                    viewModel = viewModel
                                )
                                LegalFaculty.VIGILANCIA -> VigilanciaCsjScreen(
                                    onNavigateBack = { viewModel.navigateToHome() }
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

    // Informational Ecosystem Dialog
    if (uiState.showInfoDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.setShowInfoDialog(false) },
            title = {
                Text(
                    text = "Ecosistema LEX IA Paraguay",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column {
                    Text(
                        text = "LEX IA desarrolla tecnología jurídica nacional con rigor normativo para Paraguay.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "\n• LexiaChat: Consultas legales en lenguaje natural con verificación directa en BACN, CSJ y PJ.\n• Ley 1376/88: Arancel de Honorarios de Abogados y Procuradores.\n• Ley 213/93: Código del Trabajo de Paraguay.\n• Res. MTESS 670/2026: Jornal legal vigente (${LegalEngine.formatGuaranies(LegalEngine.CURRENT_JORNAL_MINIMO)}).\n• Persistencia offline con Room Database en el dispositivo.\n• Principio de Supervisión Humana Primero: Ninguna salida de IA se presenta como definitiva sin revisión del profesional.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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

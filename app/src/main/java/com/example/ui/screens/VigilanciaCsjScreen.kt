package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.legal.CsjSurveillanceEngine
import com.example.data.model.CsjExpediente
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VigilanciaCsjScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFuero by remember { mutableStateOf("Todos") }
    var selectedEstado by remember { mutableStateOf("Todos") }

    var selectedExpedienteForAi by remember { mutableStateOf<CsjExpediente?>(null) }
    var aiAnalysisResult by remember { mutableStateOf<String?>(null) }
    var isAnalyzingAi by remember { mutableStateOf(false) }

    val filteredExpedientes = remember(searchQuery, selectedFuero, selectedEstado) {
        CsjSurveillanceEngine.filterExpedientes(
            query = searchQuery,
            selectedFuero = selectedFuero,
            selectedEstado = selectedEstado
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Vigilancia de Causas CSJ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = ChromeSilverBright
                        )
                        Text(
                            text = "Seguimiento judicial y análisis de plazos con Gemini",
                            fontSize = 12.sp,
                            color = ChromeSilverMuted
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("btn_back_vigilancia")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = ChromeSilverBright
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(CsjSurveillanceEngine.CSJ_PORTAL_URL))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.testTag("btn_open_csj_web")
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInBrowser,
                            contentDescription = "Portal CSJ",
                            tint = ChromeSilverBright
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyDarkSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header Hero Banner
            Card(
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .border(1.dp, ChromeBorderBright, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(NavyPrimary)
                            .border(1.dp, ChromeBorderBright, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = ChromeSilverBright,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "MONITOR PROCESAL INTELIGENTE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChromeBlueAccent,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = ChromeBlueAccent.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "GEMINI SDK",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChromeSilverBright,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Vigilancia de resoluciones judiciales y plazos perentorios del C.P.C. y C.P.T.",
                            fontSize = 11.sp,
                            color = ChromeSilverMuted
                        )
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        "Buscar por N° expediente, carátula, juzgado o consultar...",
                        fontSize = 13.sp,
                        color = ChromeSilverMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = ChromeSilverBright
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Limpiar",
                                tint = ChromeSilverMuted
                            )
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = NavySurfaceContainer,
                    unfocusedContainerColor = NavySurfaceContainer,
                    focusedBorderColor = ChromeSilverBright,
                    unfocusedBorderColor = ChromeBorder,
                    focusedTextColor = ChromeSilverBright,
                    unfocusedTextColor = ChromeSilverBright
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("input_search_csj")
            )

            // Fuero Filters Horizontal Scroll
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = null,
                    tint = ChromeSilverMuted,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Fuero:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChromeSilverSatin
                )
                CsjSurveillanceEngine.fuerosDisponibles.forEach { fuero ->
                    val isSelected = selectedFuero == fuero
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFuero = fuero },
                        label = { Text(fuero, fontSize = 11.sp) },
                        shape = RoundedCornerShape(16.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = ChromeSilverBright,
                            containerColor = NavySurfaceContainer,
                            labelColor = ChromeSilverMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) ChromeSilverBright else ChromeBorder,
                            borderWidth = if (isSelected) 1.5.dp else 1.dp
                        ),
                        modifier = Modifier.testTag("filter_fuero_$fuero")
                    )
                }
            }

            // Estado Filters Horizontal Scroll
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Estado:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChromeSilverSatin
                )
                CsjSurveillanceEngine.estadosDisponibles.forEach { estado ->
                    val isSelected = selectedEstado == estado
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedEstado = estado },
                        label = { Text(estado, fontSize = 11.sp) },
                        shape = RoundedCornerShape(16.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = ChromeSilverBright,
                            containerColor = NavySurfaceContainer,
                            labelColor = ChromeSilverMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) ChromeSilverBright else ChromeBorder,
                            borderWidth = if (isSelected) 1.5.dp else 1.dp
                        ),
                        modifier = Modifier.testTag("filter_estado_$estado")
                    )
                }
            }

            // Results count
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filteredExpedientes.size} causas judiciales encontradas",
                    fontSize = 12.sp,
                    color = ChromeSilverMuted
                )
                Text(
                    text = "Datos sincronizados con CSJ Paraguay",
                    fontSize = 10.sp,
                    color = ChromeBlueAccent
                )
            }

            // Expedientes List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredExpedientes, key = { it.id }) { exp ->
                    ExpedienteCard(
                        expediente = exp,
                        onAnalyzeWithAi = {
                            selectedExpedienteForAi = exp
                            isAnalyzingAi = true
                            aiAnalysisResult = null
                            coroutineScope.launch {
                                val result = CsjSurveillanceEngine.analyzeExpedienteWithGemini(
                                    expediente = exp,
                                    userQuery = if (searchQuery.isNotEmpty()) searchQuery else null
                                )
                                aiAnalysisResult = result
                                isAnalyzingAi = false
                            }
                        },
                        onOpenCsjPortal = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(CsjSurveillanceEngine.PJ_GESTION_URL))
                            context.startActivity(intent)
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    // AI Procedural Analysis Dialog
    if (selectedExpedienteForAi != null) {
        val exp = selectedExpedienteForAi!!
        AlertDialog(
            onDismissRequest = {
                selectedExpedienteForAi = null
                aiAnalysisResult = null
                isAnalyzingAi = false
            },
            containerColor = NavyDarkSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = ChromeSilverBright,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Dictamen IA del Estado Procesal",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChromeSilverBright
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Expediente N° ${exp.numeroExpediente}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = ChromeBlueAccent
                    )
                    Text(
                        text = exp.caratula,
                        fontSize = 12.sp,
                        color = ChromeSilverSatin,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = ChromeBorder)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (isAnalyzingAi) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = ChromeSilverBright,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Procesando estado procesal con Gemini 3.8...",
                                fontSize = 12.sp,
                                color = ChromeSilverMuted
                            )
                        }
                    } else if (aiAnalysisResult != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = NavyCard,
                            border = androidx.compose.foundation.BorderStroke(1.dp, ChromeBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = aiAnalysisResult!!,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    color = ChromeSilverBright
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedExpedienteForAi = null
                        aiAnalysisResult = null
                        isAnalyzingAi = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Cerrar", color = ChromeSilverBright)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(CsjSurveillanceEngine.CSJ_PORTAL_URL))
                        context.startActivity(intent)
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ChromeSilverBright)
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInBrowser,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ver en CSJ")
                }
            }
        )
    }
}

@Composable
private fun ExpedienteCard(
    expediente: CsjExpediente,
    onAnalyzeWithAi: () -> Unit,
    onOpenCsjPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ChromeBorder, RoundedCornerShape(12.dp))
            .testTag("card_expediente_${expediente.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            // Header Row: Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = NavyPrimary,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ChromeBorderBright)
                ) {
                    Text(
                        text = "Exp. N° ${expediente.numeroExpediente}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = ChromeSilverBright,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = NavySurfaceContainer,
                        border = androidx.compose.foundation.BorderStroke(1.dp, ChromeBorder)
                    ) {
                        Text(
                            text = expediente.fuero,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = ChromeSilverSatin,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (expediente.diasParaVencimientoPlazo != null) Color(0xFF7F1D1D) else NavySurfaceContainer,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (expediente.diasParaVencimientoPlazo != null) Color(0xFFF87171) else ChromeBorder
                        )
                    ) {
                        Text(
                            text = expediente.estadoProcesal,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (expediente.diasParaVencimientoPlazo != null) Color(0xFFFEE2E2) else ChromeSilverBright,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Carátula
            Text(
                text = expediente.caratula,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = ChromeSilverBright,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Juzgado y Secretaría
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Gavel,
                    contentDescription = null,
                    tint = ChromeSilverMuted,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${expediente.juzgado} • ${expediente.secretaria}",
                    fontSize = 11.sp,
                    color = ChromeSilverMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Última resolución box
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = NavyDarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, ChromeBorder.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ÚLTIMA ACTUACIÓN JUDICIAL",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChromeBlueAccent,
                            letterSpacing = 0.6.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                tint = ChromeSilverMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = expediente.fechaUltimaActuacion,
                                fontSize = 10.sp,
                                color = ChromeSilverMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = expediente.ultimaResolucion,
                        fontSize = 11.sp,
                        color = ChromeSilverSatin,
                        lineHeight = 16.sp
                    )
                }
            }

            // Pending Deadline Warning (if any)
            if (expediente.alertaPlazo != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF450A0A),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = "Alerta",
                            tint = Color(0xFFFCA5A5),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "PLAZO PROCESAL EN CURSO (${expediente.diasParaVencimientoPlazo} días restantes):",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFEE2E2)
                            )
                            Text(
                                text = expediente.alertaPlazo,
                                fontSize = 11.sp,
                                color = Color(0xFFFECACA)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAnalyzeWithAi,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyPrimary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_analyze_exp_${expediente.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = ChromeSilverBright
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Dictamen IA (Gemini)",
                        fontSize = 12.sp,
                        color = ChromeSilverBright,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onOpenCsjPortal,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ChromeSilverBright
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ChromeBorder),
                    modifier = Modifier.testTag("btn_portal_exp_${expediente.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInBrowser,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = ChromeSilverSatin
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "CSJ",
                        fontSize = 12.sp,
                        color = ChromeSilverSatin
                    )
                }
            }
        }
    }
}

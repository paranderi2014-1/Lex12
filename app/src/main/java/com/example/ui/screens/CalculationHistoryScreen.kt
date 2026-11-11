package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.AppDatabase
import com.example.data.db.SavedCalculationEntity
import com.example.data.legal.LegalEngine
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
import com.example.viewmodel.LexViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculationHistoryScreen(
    calculatorViewModel: CalculatorViewModel,
    lexViewModel: LexViewModel,
    onNavigateBack: () -> Unit,
    onReopenHonorarios: () -> Unit,
    onReopenLaboral: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context) }
    val calculationDao = remember { db.calculationDao() }

    val allCalculations by calculationDao.getAllCalculations().collectAsStateWithLifecycle(initialValue = emptyList())

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Todos", "Honorarios (Ley 1376/88)", "Liquidación Laboral (Ley 213/93)")

    val filteredList = remember(allCalculations, selectedTabIndex) {
        when (selectedTabIndex) {
            1 -> allCalculations.filter { it.calculationType == "HONORARIOS_LEY_1376" || it.facultyCode == "honorarios" }
            2 -> allCalculations.filter { it.calculationType == "LIQUIDACION_LEY_213" || it.facultyCode == "laboral" }
            else -> allCalculations
        }
    }

    var itemToDelete by remember { mutableStateOf<SavedCalculationEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Historial de Cálculos",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = ChromeSilverBright
                        )
                        Text(
                            text = "Persistencia local en Room Database (Offline)",
                            fontSize = 12.sp,
                            color = ChromeSilverMuted
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("btn_back_history")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = ChromeSilverBright
                        )
                    }
                },
                actions = {
                    if (allCalculations.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    calculationDao.clearAll()
                                    Toast.makeText(context, "Historial vaciado", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.testTag("btn_clear_all_history")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Borrar todos",
                                tint = ChromeSilverMuted
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyDarkSurface)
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
            // Tabs
            PrimaryTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = NavyDarkSurface,
                contentColor = ChromeSilverBright
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTabIndex == index) ChromeSilverBright else ChromeSilverMuted
                            )
                        },
                        modifier = Modifier.testTag("tab_history_$index")
                    )
                }
            }

            // Results count banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filteredList.size} cálculos guardados",
                    fontSize = 12.sp,
                    color = ChromeSilverMuted
                )
                Text(
                    text = "Almacenamiento seguro en el dispositivo",
                    fontSize = 10.sp,
                    color = ChromeBlueAccent
                )
            }

            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NavyCard),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ChromeBorder, RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = ChromeSilverMuted,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Sin cálculos guardados",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = ChromeSilverBright
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Los cálculos realizados en la Calculadora de Honorarios (Ley 1376/88) o en la Liquidación Laboral se guardarán aquí para consulta offline.",
                                fontSize = 12.sp,
                                color = ChromeSilverMuted,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredList, key = { it.id }) { item ->
                        CalculationHistoryCard(
                            item = item,
                            onReopen = {
                                if (item.calculationType == "LIQUIDACION_LEY_213" || item.facultyCode == "laboral") {
                                    lexViewModel.loadLaborCalculation(item)
                                    onReopenLaboral()
                                } else {
                                    calculatorViewModel.loadCalculationFromHistory(item)
                                    onReopenHonorarios()
                                }
                            },
                            onCopySummary = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Cálculo Legal", "${item.title}\nMonto: ${LegalEngine.formatGuaranies(item.amountGs)}\n${item.summary}\n${item.breakdownDetails}\nFundamento: ${item.legalArticle}")
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Resumen legal copiado al portapapeles", Toast.LENGTH_SHORT).show()
                            },
                            onDelete = { itemToDelete = item }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }

    // Confirm Delete Dialog
    if (itemToDelete != null) {
        val target = itemToDelete!!
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            containerColor = NavyDarkSurface,
            title = {
                Text("Eliminar cálculo", color = ChromeSilverBright, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "¿Deseas eliminar el registro '${target.title}' del historial local?",
                    color = ChromeSilverSatin,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            calculationDao.deleteCalculation(target.id)
                            itemToDelete = null
                            Toast.makeText(context, "Cálculo eliminado", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Eliminar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text("Cancelar", color = ChromeSilverBright)
                }
            }
        )
    }
}

@Composable
private fun CalculationHistoryCard(
    item: SavedCalculationEntity,
    onReopen: () -> Unit,
    onCopySummary: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLabor = item.calculationType == "LIQUIDACION_LEY_213" || item.facultyCode == "laboral"
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val formattedDate = remember(item.timestamp) { dateFormat.format(Date(item.timestamp)) }

    Card(
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ChromeBorder, RoundedCornerShape(12.dp))
            .testTag("card_history_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Type Badge and Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isLabor) Color(0xFF0F766E).copy(alpha = 0.35f) else NavyPrimary,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isLabor) Color(0xFF14B8A6) else ChromeBorderBright)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isLabor) Icons.Default.Work else Icons.Default.Calculate,
                            contentDescription = null,
                            tint = ChromeSilverBright,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isLabor) "Ley 213/93 Laboral" else "Ley 1376/88 Arancel",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChromeSilverBright
                        )
                    }
                }

                Text(
                    text = formattedDate,
                    fontSize = 10.sp,
                    color = ChromeSilverMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title
            Text(
                text = item.title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = ChromeSilverBright
            )

            // Amount Highlight
            Text(
                text = LegalEngine.formatGuaranies(item.amountGs),
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = ChromeSilverBright
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Client / Case info
            if (item.clientOrWorkerName.isNotBlank() || item.caseOrDocNumber.isNotBlank()) {
                Text(
                    text = listOf(item.clientOrWorkerName, item.caseOrDocNumber).filter { it.isNotBlank() }.joinToString(" • "),
                    fontSize = 11.sp,
                    color = ChromeBlueAccent,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Summary
            if (item.summary.isNotBlank()) {
                Text(
                    text = item.summary,
                    fontSize = 11.sp,
                    color = ChromeSilverSatin
                )
            }

            // Breakdown details
            if (item.breakdownDetails.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = NavySurfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.breakdownDetails,
                        fontSize = 10.sp,
                        color = ChromeSilverMuted,
                        modifier = Modifier.padding(6.dp)
                    )
                }
            }

            // Legal Article Citation
            if (item.legalArticle.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Fundamento: ${item.legalArticle}",
                    fontSize = 10.sp,
                    color = ChromeSilverMuted,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = ChromeBorder.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))

            // Actions: Reabrir, Copiar, Borrar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onReopen,
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_reopen_calc_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = ChromeSilverBright
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Reabrir en Calculadora",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChromeSilverBright
                    )
                }

                OutlinedButton(
                    onClick = onCopySummary,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ChromeSilverBright),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ChromeBorder),
                    modifier = Modifier.testTag("btn_copy_calc_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copiar",
                        modifier = Modifier.size(14.dp),
                        tint = ChromeSilverSatin
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("btn_delete_calc_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = ChromeSilverMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

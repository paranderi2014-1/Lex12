package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.SavedCalculationEntity
import com.example.data.legal.LegalEngine
import com.example.viewmodel.LexUiState
import com.example.viewmodel.LexViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HonorariosScreen(
    uiState: LexUiState,
    viewModel: LexViewModel,
    calculatorViewModel: com.example.viewmodel.CalculatorViewModel,
    savedCalculations: List<SavedCalculationEntity>,
    modifier: Modifier = Modifier
) {
    val subTabs = listOf("Calculadora Ley 1376", "Laboral (Ley 213)", "Historial (${savedCalculations.size})")

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = uiState.selectedSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            subTabs.forEachIndexed { index, title ->
                Tab(
                    selected = uiState.selectedSubTab == index,
                    onClick = { viewModel.selectSubTab(index) },
                    modifier = Modifier.testTag("subtab_honorarios_$index"),
                    text = {
                        Text(
                            text = title,
                            fontSize = 13.sp,
                            fontWeight = if (uiState.selectedSubTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        when (uiState.selectedSubTab) {
            0 -> HonorariosCalculatorScreen(calculatorViewModel = calculatorViewModel)
            1 -> LaborSettlementCalculator(uiState, viewModel)
            2 -> CalculationHistoryScreen(
                calculatorViewModel = calculatorViewModel,
                lexViewModel = viewModel,
                onNavigateBack = { viewModel.selectSubTab(0) },
                onReopenHonorarios = { viewModel.selectSubTab(0) },
                onReopenLaboral = { viewModel.selectSubTab(1) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JudicialFeeCalculator(
    uiState: LexUiState,
    viewModel: LexViewModel
) {
    var matterExpanded by remember { mutableStateOf(false) }
    var instanceExpanded by remember { mutableStateOf(false) }

    val matters = listOf("Civil y Comercial", "Laboral", "Juicio Ejecutivo", "Sucesorio", "Contencioso Administrativo")
    val instances = listOf("1ra Instancia (5% a 20%)", "2da Instancia (25%-35%)", "Juicio Ejecutivo (Art. 34)")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Legal Banner
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Calculate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Arancel Profesional de Abogados",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Ley 1376/88 • Jornal Base: ${LegalEngine.formatGuaranies(uiState.currentJornalMinimo)}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = uiState.feeClaimAmountInput,
                onValueChange = { viewModel.updateFeeClaimAmount(it) },
                label = { Text("Cuantía o Monto del Juicio (Gs.)") },
                placeholder = { Text("Ej. 50.000.000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_fee_claim"),
                singleLine = true
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Materia Dropdown
                ExposedDropdownMenuBox(
                    expanded = matterExpanded,
                    onExpandedChange = { matterExpanded = !matterExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = uiState.feeMatter,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Materia") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = matterExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = matterExpanded,
                        onDismissRequest = { matterExpanded = false }
                    ) {
                        matters.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = {
                                    viewModel.updateFeeMatter(item)
                                    matterExpanded = false
                                }
                            )
                        }
                    }
                }

                // Instancia Dropdown
                ExposedDropdownMenuBox(
                    expanded = instanceExpanded,
                    onExpandedChange = { instanceExpanded = !instanceExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = uiState.feeInstance,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Instancia") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = instanceExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = instanceExpanded,
                        onDismissRequest = { instanceExpanded = false }
                    ) {
                        instances.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item, fontSize = 12.sp) },
                                onClick = {
                                    viewModel.updateFeeInstance(item)
                                    instanceExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Calculation Breakdown Card
        item {
            uiState.judicialFeeResult?.let { res ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_judicial_result")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "HONORARIO ESTIMADO",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "${res.percentageApplied}% regulado",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = LegalEngine.formatGuaranies(res.amountGuaranies),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(8.dp))

                        // Rango legal
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Rango Legal Mínimo:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(LegalEngine.formatGuaranies(res.rangeMinGs), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Rango Legal Máximo:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(LegalEngine.formatGuaranies(res.rangeMaxGs), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Fundamento Normativo:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = res.legalArticle,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = res.detailNotes,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { viewModel.saveCurrentCalculation(isLabor = false) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_save_judicial_fee")
                        ) {
                            Icon(imageVector = Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Guardar Cálculo en Historial")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LaborSettlementCalculator(
    uiState: LexUiState,
    viewModel: LexViewModel
) {
    var reasonExpanded by remember { mutableStateOf(false) }
    val reasons = listOf("Despido Injustificado", "Despido Justificado", "Renuncia Voluntaria", "Vencimiento Contrato")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Work,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Liquidación Laboral (Ley 213/93)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Código del Trabajo de Paraguay • Precisión normativa",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = uiState.laborSalaryInput,
                onValueChange = { viewModel.updateLaborSalary(it) },
                label = { Text("Salario Mensual Bruto (Gs.)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_labor_salary"),
                singleLine = true
            )
        }

        item {
            ExposedDropdownMenuBox(
                expanded = reasonExpanded,
                onExpandedChange = { reasonExpanded = !reasonExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = uiState.laborReason,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Motivo de Salida") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = reasonExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = reasonExpanded,
                    onDismissRequest = { reasonExpanded = false }
                ) {
                    reasons.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item) },
                            onClick = {
                                viewModel.updateLaborReason(item)
                                reasonExpanded = false
                            }
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = uiState.laborSeniorityYears.toString(),
                    onValueChange = { viewModel.updateLaborSeniorityYears(it.toIntOrNull() ?: 0) },
                    label = { Text("Años de Antigüedad") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = uiState.laborExtraHoursDay.toString(),
                    onValueChange = { viewModel.updateLaborExtraHours(it.toIntOrNull() ?: 0, uiState.laborExtraHoursNight) },
                    label = { Text("Horas Ext. Diurnas") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }

        // Labor Settlement Breakdown
        item {
            uiState.laborSettlementResult?.let { res ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_labor_result")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "TOTAL LIQUIDACIÓN A PERCIBIR",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = LegalEngine.formatGuaranies(res.totalSettlementGs),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Salario diario de cálculo: ${LegalEngine.formatGuaranies(res.dailySalary)}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(10.dp))

                        // Individual items with articles
                        SettlementItemRow(
                            label = "Preaviso (${res.preavisoDays} días)",
                            amount = res.preavisoGs,
                            article = res.preavisoArticle
                        )
                        SettlementItemRow(
                            label = "Indemnización (${res.indemnizacionDays} salarios)",
                            amount = res.indemnizacionGs,
                            article = res.indemnizacionArticle
                        )
                        SettlementItemRow(
                            label = "Aguinaldo Proporcional",
                            amount = res.aguinaldoProporcionalGs,
                            article = res.aguinaldoArticle
                        )
                        SettlementItemRow(
                            label = "Vacaciones Causadas (${res.vacacionesDays} días)",
                            amount = res.vacacionesProporcionalesGs,
                            article = res.vacacionesArticle
                        )
                        if (res.horasExtrasGs > 0) {
                            SettlementItemRow(
                                label = "Horas Extraordinarias (Art. 234)",
                                amount = res.horasExtrasGs,
                                article = "Recargos legales del 50% y 100%"
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { viewModel.saveCurrentCalculation(isLabor = true) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_save_labor_settlement")
                        ) {
                            Icon(imageVector = Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Guardar Liquidación en Historial")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettlementItemRow(
    label: String,
    amount: Long,
    article: String
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(
                text = LegalEngine.formatGuaranies(amount),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (amount > 0) MaterialTheme.colorScheme.primary else Color.Gray
            )
        }
        Text(
            text = article,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SavedCalculationsList(
    list: List<SavedCalculationEntity>,
    onRemove: (Int) -> Unit
) {
    if (list.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No hay cálculos guardados en la memoria",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Realiza un cálculo y pulsa 'Guardar en Historial'",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(list, key = { it.id }) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = LegalEngine.formatGuaranies(item.amountGs),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = item.summary,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = item.legalArticle,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(onClick = { onRemove(item.id) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

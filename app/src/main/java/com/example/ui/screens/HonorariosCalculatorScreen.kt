package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.legal.LegalEngine
import com.example.ui.theme.ChromeBlueAccent
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.ChromeBorderBright
import com.example.ui.theme.ChromeSilverBright
import com.example.ui.theme.ChromeSilverMuted
import com.example.ui.theme.ChromeSilverSatin
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurfaceContainer
import com.example.viewmodel.CalculatorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HonorariosCalculatorScreen(
    calculatorViewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by calculatorViewModel.uiState.collectAsStateWithLifecycle()

    var matterExpanded by remember { mutableStateOf(false) }
    var instanceExpanded by remember { mutableStateOf(false) }

    val matters = listOf(
        "Civil y Comercial",
        "Laboral",
        "Juicio Ejecutivo",
        "Sucesorio",
        "Contencioso Administrativo"
    )

    val instances = listOf(
        "1ra Instancia (5% a 20%)",
        "2da Instancia (25%-35%)",
        "Juicio Ejecutivo (Art. 34)",
        "Sin Cuantía (Arts. 44 y ss.)"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Banner Institucional en Azul Marino y Plata Cromada
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = NavySurfaceContainer),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ChromeBorderBright, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NavyPrimary,
                        modifier = Modifier
                            .size(44.dp)
                            .border(1.dp, ChromeSilverSatin, RoundedCornerShape(10.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Scale,
                            contentDescription = "Balanza de la Ley 1376/88",
                            tint = ChromeSilverBright,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Calculadora de Honorarios Profesionales",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = ChromeSilverBright
                        )
                        Text(
                            text = "Arancel de Abogados y Procuradores • Ley N° 1376/88",
                            fontSize = 11.sp,
                            color = ChromeSilverSatin
                        )
                        Text(
                            text = "Jornal Mínimo Legal: ${LegalEngine.formatGuaranies(uiState.currentJornalMinimo)} (MTESS 670/2026)",
                            fontSize = 10.sp,
                            color = ChromeBlueAccent
                        )
                    }
                }
            }
        }

        // Variable 1: Cuantía del Juicio
        item {
            if (uiState.instance != "Sin Cuantía (Arts. 44 y ss.)") {
                OutlinedTextField(
                    value = uiState.claimAmountInput,
                    onValueChange = { calculatorViewModel.updateClaimAmount(it) },
                    label = { Text("Cuantía o Monto del Juicio (Gs.)", color = ChromeSilverSatin) },
                    placeholder = { Text("Ej. 50.000.000", color = ChromeSilverMuted) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChromeSilverBright,
                        unfocusedBorderColor = ChromeBorder,
                        focusedTextColor = ChromeSilverBright,
                        unfocusedTextColor = ChromeSilverBright
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_calculator_claim"),
                    singleLine = true
                )
            } else {
                OutlinedTextField(
                    value = uiState.jornalesCount.toString(),
                    onValueChange = { calculatorViewModel.updateJornalesCount(it.toIntOrNull() ?: 1) },
                    label = { Text("Cantidad de Jornales Mínimos (Arts. 44 y ss.)", color = ChromeSilverSatin) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChromeSilverBright,
                        unfocusedBorderColor = ChromeBorder,
                        focusedTextColor = ChromeSilverBright,
                        unfocusedTextColor = ChromeSilverBright
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_calculator_jornales"),
                    singleLine = true
                )
            }
        }

        // Variables 2 y 3: Materia e Instancia
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Materia
                ExposedDropdownMenuBox(
                    expanded = matterExpanded,
                    onExpandedChange = { matterExpanded = !matterExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = uiState.matter,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Materia", color = ChromeSilverSatin) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = matterExpanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChromeSilverBright,
                            unfocusedBorderColor = ChromeBorder,
                            focusedTextColor = ChromeSilverBright,
                            unfocusedTextColor = ChromeSilverBright
                        ),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = matterExpanded,
                        onDismissRequest = { matterExpanded = false }
                    ) {
                        matters.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item, color = ChromeSilverBright) },
                                onClick = {
                                    calculatorViewModel.updateMatter(item)
                                    matterExpanded = false
                                }
                            )
                        }
                    }
                }

                // Instancia Procesal
                ExposedDropdownMenuBox(
                    expanded = instanceExpanded,
                    onExpandedChange = { instanceExpanded = !instanceExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = uiState.instance,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Instancia", color = ChromeSilverSatin) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = instanceExpanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChromeSilverBright,
                            unfocusedBorderColor = ChromeBorder,
                            focusedTextColor = ChromeSilverBright,
                            unfocusedTextColor = ChromeSilverBright
                        ),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = instanceExpanded,
                        onDismissRequest = { instanceExpanded = false }
                    ) {
                        instances.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item, fontSize = 12.sp, color = ChromeSilverBright) },
                                onClick = {
                                    calculatorViewModel.updateInstance(item)
                                    instanceExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Variables Opcionales: Carátula / Cliente
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = uiState.clientName,
                    onValueChange = { calculatorViewModel.updateClientName(it) },
                    label = { Text("Carátula / Cliente", color = ChromeSilverSatin) },
                    placeholder = { Text("Ej. Banco Atlas c/ Gómez", color = ChromeSilverMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChromeSilverBright,
                        unfocusedBorderColor = ChromeBorder,
                        focusedTextColor = ChromeSilverBright,
                        unfocusedTextColor = ChromeSilverBright
                    ),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = uiState.caseNumber,
                    onValueChange = { calculatorViewModel.updateCaseNumber(it) },
                    label = { Text("Exp. N°", color = ChromeSilverSatin) },
                    placeholder = { Text("Ej. 412/2026", color = ChromeSilverMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChromeSilverBright,
                        unfocusedBorderColor = ChromeBorder,
                        focusedTextColor = ChromeSilverBright,
                        unfocusedTextColor = ChromeSilverBright
                    ),
                    modifier = Modifier.width(100.dp),
                    singleLine = true
                )
            }
        }

        // Opción: Labor Extraordinaria (+30%)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(NavySurfaceContainer.copy(alpha = 0.5f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = uiState.isExtraordinaryWork,
                    onCheckedChange = { calculatorViewModel.toggleExtraordinaryWork() }
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "Labor Extraordinaria / Complejidad Especial (+30%)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ChromeSilverBright
                    )
                    Text(
                        text = "Incidencia conforme a la naturaleza y resultado del litigio.",
                        fontSize = 10.sp,
                        color = ChromeSilverMuted
                    )
                }
            }
        }

        // Tarjeta de Resultados (Plata Cromada y Azul Marino)
        item {
            uiState.calculationResult?.let { res ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, ChromeBorderBright, RoundedCornerShape(16.dp))
                        .testTag("card_honorarios_result")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "HONORARIO PROFESIONAL ESTIMADO",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChromeSilverSatin,
                                letterSpacing = 1.sp
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = NavyPrimary
                            ) {
                                Text(
                                    text = if (res.percentageApplied > 0.0) "${"%.1f".format(res.percentageApplied)}% regulado" else "Jornales",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChromeSilverBright,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = LegalEngine.formatGuaranies(res.amountGuaranies),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = ChromeSilverBright
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = ChromeBorder.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Rango Legal Mínimo:", fontSize = 12.sp, color = ChromeSilverMuted)
                            Text(LegalEngine.formatGuaranies(res.rangeMinGs), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ChromeSilverBright)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Rango Legal Máximo:", fontSize = 12.sp, color = ChromeSilverMuted)
                            Text(LegalEngine.formatGuaranies(res.rangeMaxGs), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ChromeSilverBright)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(NavySurfaceContainer)
                                .border(1.dp, ChromeBorder, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Fundamentación Legal:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChromeSilverSatin
                                )
                                Text(
                                    text = res.legalArticle,
                                    fontSize = 12.sp,
                                    color = ChromeSilverBright
                                )
                                Text(
                                    text = res.detailNotes,
                                    fontSize = 11.sp,
                                    color = ChromeSilverMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { calculatorViewModel.saveCalculationToRoom() },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ChromeBorderBright, RoundedCornerShape(10.dp))
                                .testTag("btn_save_calculator_room")
                        ) {
                            Icon(imageVector = Icons.Default.BookmarkAdd, contentDescription = null, tint = ChromeSilverBright, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Guardar en Room Database (Offline)", color = ChromeSilverBright)
                        }
                    }
                }
            }
        }
    }
}

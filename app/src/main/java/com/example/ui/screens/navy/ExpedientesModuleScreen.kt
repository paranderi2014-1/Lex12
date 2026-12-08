package com.example.ui.screens.navy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.ClientEntity
import com.example.data.db.LegalCaseEntity
import com.example.data.db.UserEntity
import com.example.data.security.Permission
import com.example.data.security.RbacPolicy

val CASE_LIFECYCLE_STATES = listOf(
    "Todos",
    "Prospecto",
    "Pendiente de apertura",
    "Activo",
    "En trámite",
    "En espera de actuación",
    "Suspendido",
    "En negociación",
    "Concluido",
    "Cerrado",
    "Archivado"
)

@Composable
fun ExpedientesModuleScreen(
    user: UserEntity,
    cases: List<LegalCaseEntity>,
    clients: List<ClientEntity>,
    globalSearch: String,
    onOpenCase: (String) -> Unit,
    onCreateCaseSmart: (
        clientId: String,
        titleCaratula: String,
        areaDepartment: String,
        matter: String,
        submatter: String,
        fuero: String,
        isJudicial: Boolean,
        judicialNumber: String,
        judicialYear: String,
        courtOrgan: String,
        circunscripcion: String,
        city: String,
        opposingParty: String,
        caseObject: String,
        priority: String,
        initialStatus: String
    ) -> Unit
) {
    var statusFilter by remember { mutableStateOf("Todos") }
    var showCreateDialog by remember { mutableStateOf(false) }

    val canCreate = RbacPolicy.hasPermission(user, Permission.CASE_CREATE) && RbacPolicy.canMutateFirmData(user)
    val clientMap = remember(clients) { clients.associateBy { it.id } }

    val filtered = remember(cases, statusFilter, globalSearch) {
        val q = globalSearch.trim().lowercase()
        cases.filter { c ->
            val matchStatus = statusFilter == "Todos" || c.status == statusFilter
            val matchQuery = q.isEmpty() ||
                c.internalNumber.lowercase().contains(q) ||
                c.judicialNumber.lowercase().contains(q) ||
                c.titleCaratula.lowercase().contains(q) ||
                c.matter.lowercase().contains(q) ||
                c.courtOrgan.lowercase().contains(q)
            matchStatus && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Expedientes (${filtered.size})",
                subtitle = "Numeración interna secuencial separada del identificador judicial oficial",
                action = if (canCreate) {
                    {
                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("btn_new_case_smart")
                        ) {
                            androidx.compose.material3.Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Apertura Inteligente", fontSize = 12.sp)
                        }
                    }
                } else null
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CASE_LIFECYCLE_STATES.forEach { state ->
                    FilterChip(
                        selected = statusFilter == state,
                        onClick = { statusFilter = state },
                        label = { Text(state, fontSize = 11.sp) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                NavyEmptyState(
                    icon = Icons.Default.Gavel,
                    title = "Sin expedientes para mostrar",
                    description = if (clients.isEmpty()) {
                        "Registre primero un cliente en el módulo Clientes antes de abrir un expediente."
                    } else {
                        "Cree un nuevo expediente con Apertura Inteligente o ajuste el filtro de estado."
                    }
                )
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                val clientName = clientMap[item.clientId]?.name ?: "Cliente vinculado"
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenCase(item.id) }
                        .testTag("card_case_${item.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                NavyStatusBadge(item.internalNumber, "info")
                                if (item.judicialNumber.isNotBlank()) {
                                    NavyStatusBadge("Jud. ${item.judicialNumber}", "warning")
                                }
                            }
                            NavyStatusBadge(
                                text = item.status,
                                tone = when (item.status) {
                                    "Cerrado", "Concluido" -> "success"
                                    "Suspendido" -> "error"
                                    else -> "info"
                                }
                            )
                        }
                        Text(
                            text = item.titleCaratula,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Cliente: $clientName • Área: ${item.areaDepartment} • Fuero: ${item.fuero}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Responsable: ${item.leadLawyerName} • Prioridad: ${item.priority}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        SmartCaseOpeningDialog(
            clients = clients,
            defaultArea = user.departmentArea,
            onDismiss = { showCreateDialog = false },
            onConfirm = { clientId, caratula, area, matter, submatter, fuero, isJud, judNum, judYear, organ, circ, city, opp, obj, prio, status ->
                onCreateCaseSmart(clientId, caratula, area, matter, submatter, fuero, isJud, judNum, judYear, organ, circ, city, opp, obj, prio, status)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun SmartCaseOpeningDialog(
    clients: List<ClientEntity>,
    defaultArea: String,
    onDismiss: () -> Unit,
    onConfirm: (
        String, String, String, String, String, String, Boolean,
        String, String, String, String, String, String, String, String, String
    ) -> Unit
) {
    var selectedClientId by remember { mutableStateOf(clients.firstOrNull()?.id ?: "") }
    var caratula by remember { mutableStateOf("") }
    var area by remember { mutableStateOf(defaultArea) }
    var matter by remember { mutableStateOf("Civil y Comercial") }
    var submatter by remember { mutableStateOf("") }
    var fuero by remember { mutableStateOf("Civil y Comercial (Ley 1337/88)") }
    var isJudicial by remember { mutableStateOf(true) }
    var judicialNumber by remember { mutableStateOf("") }
    var judicialYear by remember { mutableStateOf("2026") }
    var courtOrgan by remember { mutableStateOf("") }
    var circunscripcion by remember { mutableStateOf("Capital") }
    var city by remember { mutableStateOf("Asunción") }
    var opposingParty by remember { mutableStateOf("") }
    var caseObject by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Media") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Apertura Inteligente de Expediente", fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                modifier = Modifier.height(420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    if (clients.isEmpty()) {
                        NavyLegalNoticeBanner(
                            text = "No existen clientes registrados. Cree primero un cliente en el módulo Clientes.",
                            isWarning = true
                        )
                    } else {
                        Text("Cliente vinculado:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            clients.forEach { cli ->
                                FilterChip(
                                    selected = selectedClientId == cli.id,
                                    onClick = { selectedClientId = cli.id },
                                    label = { Text(cli.name, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = caratula,
                        onValueChange = { caratula = it },
                        label = { Text("Carátula / Título del asunto *") },
                        modifier = Modifier.fillMaxWidth().testTag("input_case_title")
                    )
                }
                item {
                    OutlinedTextField(
                        value = caseObject,
                        onValueChange = { caseObject = it },
                        label = { Text("Objeto o descripción del asunto *") },
                        modifier = Modifier.fillMaxWidth().testTag("input_case_object")
                    )
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isJudicial, onCheckedChange = { isJudicial = it })
                        Text("Asunto judicializado (desmarcar si es extrajudicial/asesoramiento)", fontSize = 12.sp)
                    }
                }
                if (isJudicial) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = judicialNumber,
                                onValueChange = { judicialNumber = it },
                                label = { Text("N° Judicial oficial") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = judicialYear,
                                onValueChange = { judicialYear = it },
                                label = { Text("Año") },
                                modifier = Modifier.weight(0.6f)
                            )
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = courtOrgan,
                            onValueChange = { courtOrgan = it },
                            label = { Text("Juzgado / Tribunal / Órgano") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = matter,
                            onValueChange = { matter = it },
                            label = { Text("Materia") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = area,
                            onValueChange = { area = it },
                            label = { Text("Área") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = circunscripcion,
                            onValueChange = { circunscripcion = it },
                            label = { Text("Circunscripción") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("Ciudad") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = opposingParty,
                        onValueChange = { opposingParty = it },
                        label = { Text("Contraparte") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Baja", "Media", "Alta", "Crítica").forEach { p ->
                            FilterChip(
                                selected = priority == p,
                                onClick = { priority = p },
                                label = { Text(p, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        selectedClientId, caratula, area, matter, submatter, fuero,
                        isJudicial, judicialNumber, judicialYear, courtOrgan, circunscripcion,
                        city, opposingParty, caseObject, priority, "Activo"
                    )
                },
                enabled = selectedClientId.isNotBlank() && caratula.isNotBlank() && caseObject.isNotBlank(),
                modifier = Modifier.testTag("btn_confirm_case_smart")
            ) {
                Text("Abrir Expediente")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

package com.example.ui.screens.navy

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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

@Composable
fun ClientesModuleScreen(
    user: UserEntity,
    clients: List<ClientEntity>,
    cases: List<LegalCaseEntity>,
    globalSearch: String,
    onCreateClient: (
        name: String, clientType: String, docType: String, docNum: String,
        email: String, phone: String, address: String, city: String,
        legalBasis: String, conflictStatus: String, conflictNotes: String,
        isProspect: Boolean, representatives: String
    ) -> Unit,
    onOpenCase: (String) -> Unit
) {
    var filterProspect by remember { mutableStateOf("Todos") }
    var showCreate by remember { mutableStateOf(false) }

    val canManage = RbacPolicy.hasPermission(user, Permission.CLIENT_MANAGE) && RbacPolicy.canMutateFirmData(user)

    val filtered = remember(clients, filterProspect, globalSearch) {
        val q = globalSearch.trim().lowercase()
        clients.filter { c ->
            val matchType = when (filterProspect) {
                "Activos" -> !c.isProspect
                "Prospectos" -> c.isProspect
                else -> true
            }
            val matchQ = q.isEmpty() || c.name.lowercase().contains(q) || c.documentNumber.lowercase().contains(q)
            matchType && matchQ
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Clientes y Prospección (${filtered.size})",
                subtitle = "Verificación previa de conflicto de intereses, minimización PII y base jurídica (Ley 7593/2025)",
                action = if (canManage) {
                    {
                        Button(onClick = { showCreate = true }, modifier = Modifier.testTag("btn_new_client")) {
                            androidx.compose.material3.Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Alta de Cliente", fontSize = 12.sp)
                        }
                    }
                } else null
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todos", "Activos", "Prospectos").forEach { f ->
                    FilterChip(selected = filterProspect == f, onClick = { filterProspect = f }, label = { Text(f, fontSize = 11.sp) })
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                NavyEmptyState(
                    icon = Icons.Default.Groups,
                    title = "Sin clientes en el directorio",
                    description = "Registre prospectos o clientes con verificación de conflicto de intereses y base jurídica documentada."
                )
            }
        } else {
            items(filtered, key = { it.id }) { client ->
                val linkedCases = cases.filter { it.clientId == client.id }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(client.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            NavyStatusBadge(
                                text = if (client.isProspect) "Prospecto" else "Cliente Activo",
                                tone = if (client.isProspect) "warning" else "success"
                            )
                        }
                        Text("${client.clientType} • ${client.documentType}: ${client.documentNumber} • ${client.city}", fontSize = 12.sp)
                        Text("Base jurídica: ${client.legalBasis} • Conflicto: ${client.conflictCheckStatus}", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                        if (client.representatives.isNotBlank()) {
                            Text("Representantes: ${client.representatives}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (linkedCases.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                linkedCases.take(3).forEach { lc ->
                                    OutlinedButton(onClick = { onOpenCase(lc.id) }) {
                                        Text(lc.internalNumber, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var name by remember { mutableStateOf("") }
        var clientType by remember { mutableStateOf("Persona Jurídica") }
        var docType by remember { mutableStateOf("RUC") }
        var docNum by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var address by remember { mutableStateOf("") }
        var city by remember { mutableStateOf("Asunción") }
        var legalBasis by remember { mutableStateOf("Contrato de prestación de servicios") }
        var conflictStatus by remember { mutableStateOf("Sin Conflicto") }
        var conflictNotes by remember { mutableStateOf("") }
        var isProspect by remember { mutableStateOf(false) }
        var reps by remember { mutableStateOf("") }

        val potentialConflicts = remember(docNum, name, clients) {
            if (docNum.isBlank() && name.length < 3) emptyList()
            else clients.filter {
                (docNum.isNotBlank() && it.documentNumber.equals(docNum.trim(), ignoreCase = true)) ||
                    (name.length >= 3 && it.name.contains(name.trim(), ignoreCase = true))
            }
        }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Alta y Verificación de Cliente", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(modifier = Modifier.height(400.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        if (potentialConflicts.isNotEmpty()) {
                            NavyLegalNoticeBanner(
                                text = "Alerta de posible conflicto / duplicado: ${potentialConflicts.joinToString { "${it.name} (${it.documentNumber})" }}",
                                isWarning = true
                            )
                        }
                    }
                    item { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre completo o Razón Social *") }, modifier = Modifier.fillMaxWidth().testTag("input_client_name")) }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Persona Jurídica" to "RUC", "Persona Física" to "C.I.").forEach { (ct, dt) ->
                                FilterChip(selected = clientType == ct, onClick = { clientType = ct; docType = dt }, label = { Text(ct, fontSize = 11.sp) })
                            }
                        }
                    }
                    item { OutlinedTextField(value = docNum, onValueChange = { docNum = it }, label = { Text("$docType *") }, modifier = Modifier.fillMaxWidth().testTag("input_client_doc")) }
                    item { OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Ciudad") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = reps, onValueChange = { reps = it }, label = { Text("Representantes / Autorizados") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = legalBasis, onValueChange = { legalBasis = it }, label = { Text("Base jurídica del tratamiento") }, modifier = Modifier.fillMaxWidth()) }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = isProspect, onCheckedChange = { isProspect = it })
                            Text("Registrar en etapa de Prospección", fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateClient(name, clientType, docType, docNum, email, phone, address, city, legalBasis, conflictStatus, conflictNotes, isProspect, reps)
                        showCreate = false
                    },
                    enabled = name.isNotBlank() && docNum.isNotBlank(),
                    modifier = Modifier.testTag("btn_confirm_client")
                ) { Text("Guardar Cliente") }
            },
            dismissButton = { OutlinedButton(onClick = { showCreate = false }) { Text("Cancelar") } }
        )
    }
}

package com.example.ui.screens.navy

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.ActuationEntity
import com.example.data.db.CaseRelationEntity
import com.example.data.db.CaseTeamEntity
import com.example.data.db.DocumentEntity
import com.example.data.db.EvidenceEntity
import com.example.data.db.FinanceRecordEntity
import com.example.data.db.LegalCaseEntity
import com.example.data.db.UserEntity
import com.example.data.legal.LegalEngine
import com.example.data.repository.CaseAccessResult
import com.example.data.security.Permission
import com.example.data.security.RbacPolicy
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ExpedienteDetailScreen(
    user: UserEntity,
    access: CaseAccessResult,
    selectedTab: Int,
    actuations: List<ActuationEntity>,
    team: List<CaseTeamEntity>,
    evidences: List<EvidenceEntity>,
    relations: List<CaseRelationEntity>,
    documents: List<DocumentEntity>,
    finances: List<FinanceRecordEntity>,
    allUsers: List<UserEntity>,
    allCases: List<LegalCaseEntity>,
    onSelectTab: (Int) -> Unit,
    onBack: () -> Unit,
    onAddActuation: (type: String, title: String, desc: String, factDate: String, notifDate: String, ref: String, clientVisible: Boolean) -> Unit,
    onSaveStrategy: (obj: String, theory: String, risks: String, proofs: String, plan: String, neg: String, hitos: String, crit: String, unc: String) -> Unit,
    onAddFinance: (type: String, desc: String, amount: Long, status: String, receipt: String) -> Unit,
    onAddDocument: (title: String, category: String, content: String, reason: String, tags: String, ocr: Boolean, clientVisible: Boolean) -> Unit,
    onAddEvidence: (title: String, mediaType: String, origin: String, recDate: String, desc: String, ref: String) -> Unit,
    onAssignMember: (target: UserEntity, roleInCase: String, viewStrat: Boolean, viewFin: Boolean, canEdit: Boolean) -> Unit,
    onLinkRelation: (targetCaseId: String, relationType: String, notes: String) -> Unit,
    onCloseCase: (targetStatus: String, reason: String, checklist: List<String>, reauthPassword: String) -> Unit
) {
    BackHandler { onBack() }
    val c = access.legalCase
    val tabs = listOf(
        "Resumen",
        "Cronología",
        "Estrategia",
        "Costos",
        "Docs & Evidencia",
        "Equipo & Vínculos",
        "Cierre"
    )

    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("btn_back_case_detail")) {
                androidx.compose.material3.Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    NavyStatusBadge(c.internalNumber, "info")
                    if (c.judicialNumber.isNotBlank()) NavyStatusBadge("Jud. ${c.judicialNumber}/${c.judicialYear}", "warning")
                    NavyStatusBadge(c.status, if (c.status == "Cerrado") "success" else "info")
                }
                Text(c.titleCaratula, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                FilterChip(
                    selected = selectedTab == idx,
                    onClick = { onSelectTab(idx) },
                    label = { Text(label, fontSize = 11.sp) },
                    modifier = Modifier.testTag("tab_case_$idx")
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        when (selectedTab) {
            0 -> SummaryTab(c)
            1 -> TimelineTab(user, access, actuations, onAddActuation)
            2 -> StrategyTab(access, onSaveStrategy)
            3 -> FinanceTab(user, access, finances.filter { it.caseId == c.id }, onAddFinance)
            4 -> DocsAndEvidenceTab(access, documents.filter { it.caseId == c.id }, evidences, onAddDocument, onAddEvidence)
            5 -> TeamAndRelationsTab(access, team, relations, allUsers, allCases.filter { it.id != c.id }, onAssignMember, onLinkRelation)
            6 -> ClosureTab(user, c, onCloseCase)
        }
    }
}

@Composable
private fun SummaryTab(c: LegalCaseEntity) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Datos Procesales y Generales", style = MaterialTheme.typography.titleMedium)
                    Text("Objeto: ${c.caseObject}", style = MaterialTheme.typography.bodyMedium)
                    Text("Área / Materia: ${c.areaDepartment} / ${c.matter}", style = MaterialTheme.typography.bodySmall)
                    Text("Fuero: ${c.fuero}", style = MaterialTheme.typography.bodySmall)
                    if (c.isJudicial) {
                        Text("Órgano Judicial: ${c.courtOrgan.ifBlank { "Por completar" }}", style = MaterialTheme.typography.bodySmall)
                        Text("Circunscripción / Ciudad: ${c.circunscripcion} • ${c.city}", style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text("Asunto extrajudicial (no exige datos judiciales §4.2)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    Text("Contraparte: ${c.opposingParty.ifBlank { "No registrada" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Abogado Líder: ${c.leadLawyerName} • Última actuación: ${c.lastActuationDate}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun TimelineTab(
    user: UserEntity,
    access: CaseAccessResult,
    actuations: List<ActuationEntity>,
    onAdd: (String, String, String, String, String, String, Boolean) -> Unit
) {
    var type by remember { mutableStateOf("Presentación") }
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var factDate by remember { mutableStateOf(today) }
    var notifDate by remember { mutableStateOf("") }
    var docRef by remember { mutableStateOf("") }
    var visibleClient by remember { mutableStateOf(false) }

    val canCreate = access.canMutateCase && (RbacPolicy.hasPermission(user, Permission.ACTUACION_CREATE) || RbacPolicy.hasPermission(user, Permission.ACTUACION_CREATE_LIMITED))

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (canCreate) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Registrar Actuación en Cronología (§4.3)", style = MaterialTheme.typography.titleSmall)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Presentación", "Notificación", "Providencia", "Auto Interlocutorio", "Sentencia", "Audiencia", "Recurso", "Acuerdo").forEach { t ->
                                FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t, fontSize = 10.sp) })
                            }
                        }
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título de actuación") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Descripción y fundamento") }, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = factDate, onValueChange = { factDate = it }, label = { Text("Fecha del hecho") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = notifDate, onValueChange = { notifDate = it }, label = { Text("Fecha notificación") }, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(value = docRef, onValueChange = { docRef = it }, label = { Text("Fuente documental / cédula") }, modifier = Modifier.fillMaxWidth())
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = visibleClient, onCheckedChange = { visibleClient = it })
                            Text("Autorizar visibilidad en Portal del Cliente", fontSize = 12.sp)
                        }
                        Button(
                            onClick = {
                                onAdd(type, title, desc, factDate, notifDate, docRef, visibleClient)
                                title = ""; desc = ""; docRef = ""
                            },
                            enabled = title.isNotBlank() && desc.isNotBlank()
                        ) { Text("Agregar a Cronología") }
                    }
                }
            }
        }

        items(actuations, key = { it.id }) { act ->
            val loadedFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(act.loadedAt))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        NavyStatusBadge(act.type, "info")
                        if (act.visibleToClient) NavyStatusBadge("Visible Cliente", "success")
                    }
                    Text(act.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(act.description, fontSize = 12.sp)
                    Text("Hecho: ${act.factDate} | Notificación: ${act.notificationDate.ifBlank { "N/A" }} | Carga: $loadedFmt", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Usuario: ${act.createdByUserName} • Fuente: ${act.sourceDocRef.ifBlank { "Registro directo" }}", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
private fun StrategyTab(
    access: CaseAccessResult,
    onSaveStrategy: (String, String, String, String, String, String, String, String, String) -> Unit
) {
    if (!access.canViewStrategy) {
        NavyLegalNoticeBanner(
            text = "Sección reservada (§4.4 / §13): Su rol no tiene autorización para consultar ni editar la estrategia ni notas internas del expediente.",
            isWarning = true
        )
        return
    }
    val c = access.legalCase
    var objectives by remember(c.id) { mutableStateOf(c.strategyObjectives) }
    var theory by remember(c.id) { mutableStateOf(c.strategyTheory) }
    var risks by remember(c.id) { mutableStateOf(c.strategyRisks) }
    var proofs by remember(c.id) { mutableStateOf(c.strategyAvailableProofs) }
    var plan by remember(c.id) { mutableStateOf(c.strategyPlan) }
    var negotiation by remember(c.id) { mutableStateOf(c.strategyNegotiation) }
    var milestones by remember(c.id) { mutableStateOf(c.strategyNextMilestones) }
    var criteria by remember(c.id) { mutableStateOf(c.riskCriteria) }
    var uncertainty by remember(c.id) { mutableStateOf(c.riskUncertaintyLevel.ifBlank { "Incertidumbre procesal sujeta a prueba y criterio judicial" }) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            NavyLegalNoticeBanner(
                text = "Ficha estratégica reservada: nunca visible en Portal del Cliente. Cualquier evaluación de riesgo es una herramienta de apoyo profesional con criterios e incertidumbre, nunca una predicción objetiva (§3.2 / §4.4)."
            )
        }
        item { OutlinedTextField(value = objectives, onValueChange = { objectives = it }, readOnly = !access.canEditStrategy, label = { Text("Objetivos del caso") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = theory, onValueChange = { theory = it }, readOnly = !access.canEditStrategy, label = { Text("Teoría / Hipótesis de trabajo") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = risks, onValueChange = { risks = it }, readOnly = !access.canEditStrategy, label = { Text("Riesgos identificados") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = proofs, onValueChange = { proofs = it }, readOnly = !access.canEditStrategy, label = { Text("Pruebas disponibles y pendientes") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = plan, onValueChange = { plan = it }, readOnly = !access.canEditStrategy, label = { Text("Estrategia procesal") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = negotiation, onValueChange = { negotiation = it }, readOnly = !access.canEditStrategy, label = { Text("Alternativas de negociación") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = milestones, onValueChange = { milestones = it }, readOnly = !access.canEditStrategy, label = { Text("Próximos hitos") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = criteria, onValueChange = { criteria = it }, readOnly = !access.canEditStrategy, label = { Text("Criterios técnicos del riesgo") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = uncertainty, onValueChange = { uncertainty = it }, readOnly = !access.canEditStrategy, label = { Text("Nivel de incertidumbre") }, modifier = Modifier.fillMaxWidth()) }
        if (access.canEditStrategy) {
            item {
                Button(onClick = { onSaveStrategy(objectives, theory, risks, proofs, plan, negotiation, milestones, criteria, uncertainty) }) {
                    Text("Guardar Estrategia Reservada")
                }
            }
        }
    }
}

@Composable
private fun FinanceTab(
    user: UserEntity,
    access: CaseAccessResult,
    finances: List<FinanceRecordEntity>,
    onAddFinance: (String, String, Long, String, String) -> Unit
) {
    if (!access.canViewFinances) {
        NavyLegalNoticeBanner(
            text = "Información financiera restringida (§4.5 / §14): Su rol no tiene permisos para consultar honorarios, gastos ni facturación de este expediente.",
            isWarning = true
        )
        return
    }
    val canManage = access.canMutateCase && (RbacPolicy.hasPermission(user, Permission.FINANCE_MANAGE) || RbacPolicy.hasPermission(user, Permission.FINANCE_VIEW_GLOBAL))
    var recType by remember { mutableStateOf("Honorario Pactado") }
    var desc by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Pendiente") }
    var receipt by remember { mutableStateOf("") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (canManage) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Registrar Movimiento Financiero del Expediente", style = MaterialTheme.typography.titleSmall)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Honorario Pactado", "Factura Emitida", "Pago Recibido", "Tasa Judicial", "Gasto Operativo").forEach { t ->
                                FilterChip(selected = recType == t, onClick = { recType = t }, label = { Text(t, fontSize = 10.sp) })
                            }
                        }
                        OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Concepto") }, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = amountStr,
                                onValueChange = { amountStr = it.filter(Char::isDigit) },
                                label = { Text("Monto (Gs.)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(value = receipt, onValueChange = { receipt = it }, label = { Text("Comprobante N°") }, modifier = Modifier.weight(1f))
                        }
                        Button(
                            onClick = {
                                onAddFinance(recType, desc, amountStr.toLongOrNull() ?: 0L, status, receipt)
                                desc = ""; amountStr = ""; receipt = ""
                            },
                            enabled = desc.isNotBlank() && (amountStr.toLongOrNull() ?: 0L) > 0L
                        ) { Text("Guardar Registro") }
                    }
                }
            }
        }
        items(finances, key = { it.id }) { fin ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${fin.recordType} • ${fin.status}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(fin.description, fontSize = 12.sp)
                        Text("Comprobante: ${fin.receiptRef.ifBlank { "S/N" }} • Por: ${fin.recordedByName}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(LegalEngine.formatGuaranies(fin.amountGs), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
private fun DocsAndEvidenceTab(
    access: CaseAccessResult,
    docs: List<DocumentEntity>,
    evidences: List<EvidenceEntity>,
    onAddDoc: (String, String, String, String, String, Boolean, Boolean) -> Unit,
    onAddEvidence: (String, String, String, String, String, String) -> Unit
) {
    var docTitle by remember { mutableStateOf("") }
    var docContent by remember { mutableStateOf("") }
    var docCat by remember { mutableStateOf("Escritos") }
    var visibleClient by remember { mutableStateOf(false) }

    var evTitle by remember { mutableStateOf("") }
    var evOrigin by remember { mutableStateOf("") }
    var evRef by remember { mutableStateOf("") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (access.canMutateCase) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Cargar Documento Versionado", style = MaterialTheme.typography.titleSmall)
                        OutlinedTextField(value = docTitle, onValueChange = { docTitle = it }, label = { Text("Título del documento") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = docContent, onValueChange = { docContent = it }, label = { Text("Contenido / Texto jurídico / Referencia") }, modifier = Modifier.fillMaxWidth())
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = visibleClient, onCheckedChange = { visibleClient = it })
                            Text("Compartible en Portal del Cliente", fontSize = 12.sp)
                        }
                        Button(
                            onClick = {
                                onAddDoc(docTitle, docCat, docContent, "Carga en expediente", docCat, false, visibleClient)
                                docTitle = ""; docContent = ""
                            },
                            enabled = docTitle.isNotBlank() && docContent.isNotBlank()
                        ) { Text("Guardar Documento v1") }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Registrar Evidencia con Hash SHA-256 (§4.7)", style = MaterialTheme.typography.titleSmall)
                        OutlinedTextField(value = evTitle, onValueChange = { evTitle = it }, label = { Text("Título de evidencia") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = evOrigin, onValueChange = { evOrigin = it }, label = { Text("Origen y fuente") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = evRef, onValueChange = { evRef = it }, label = { Text("Archivo / Referencia original inalterable") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                onAddEvidence(evTitle, "Prueba Documental", evOrigin, SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()), "Evidencia preservada sin alterar original", evRef)
                                evTitle = ""; evOrigin = ""; evRef = ""
                            },
                            enabled = evTitle.isNotBlank() && evOrigin.isNotBlank()
                        ) { Text("Custodiar Evidencia") }
                    }
                }
            }
        }
        items(docs, key = { it.id }) { d ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${d.title} (v${d.currentVersionNumber})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("${d.category} • Estado: ${d.status} • Firma: ${d.signatureStatus}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        items(evidences, key = { it.id }) { ev ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Evidencia: ${ev.title} (${ev.mediaType})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Origen: ${ev.originSource} • Custodio: ${ev.custodianName}", fontSize = 11.sp)
                    Text("SHA-256: ${ev.sha256Hash.take(24)}... (Original preservado)", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
private fun TeamAndRelationsTab(
    access: CaseAccessResult,
    team: List<CaseTeamEntity>,
    relations: List<CaseRelationEntity>,
    allUsers: List<UserEntity>,
    otherCases: List<LegalCaseEntity>,
    onAssignMember: (UserEntity, String, Boolean, Boolean, Boolean) -> Unit,
    onLinkRelation: (String, String, String) -> Unit
) {
    var selectedUser by remember { mutableStateOf(allUsers.firstOrNull()) }
    var viewStrategy by remember { mutableStateOf(false) }
    var viewFinances by remember { mutableStateOf(false) }
    var selectedRelCase by remember { mutableStateOf(otherCases.firstOrNull()) }
    var relType by remember { mutableStateOf("Litigio conexo") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (access.canMutateCase && allUsers.isNotEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Asignar Miembro al Equipo y ACL", style = MaterialTheme.typography.titleSmall)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            allUsers.forEach { u ->
                                FilterChip(selected = selectedUser?.id == u.id, onClick = { selectedUser = u }, label = { Text(u.fullName.take(22), fontSize = 10.sp) })
                            }
                        }
                        Row {
                            Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = viewStrategy, onCheckedChange = { viewStrategy = it }); Text("Estrategia", fontSize = 11.sp) }
                            Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = viewFinances, onCheckedChange = { viewFinances = it }); Text("Finanzas", fontSize = 11.sp) }
                        }
                        Button(
                            onClick = { selectedUser?.let { onAssignMember(it, RbacPolicy.roleOf(it).displayName, viewStrategy, viewFinances, true) } },
                            enabled = selectedUser != null
                        ) { Text("Asignar al Expediente") }
                    }
                }
            }
        }
        items(team, key = { it.id }) { m ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${m.userName} (${m.roleInCase})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Estado: ${m.assignmentStatus} • Estrategia: ${m.canViewStrategy} • Finanzas: ${m.canViewFinances}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (access.canMutateCase && otherCases.isNotEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Vincular Expediente Relacionado (§4.6 sin herencia ACL)", style = MaterialTheme.typography.titleSmall)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            otherCases.forEach { oc ->
                                FilterChip(selected = selectedRelCase?.id == oc.id, onClick = { selectedRelCase = oc }, label = { Text(oc.internalNumber, fontSize = 10.sp) })
                            }
                        }
                        Button(
                            onClick = { selectedRelCase?.let { onLinkRelation(it.id, relType, "Vínculo procesal sin herencia automática de permisos") } },
                            enabled = selectedRelCase != null
                        ) { Text("Vincular Expediente") }
                    }
                }
            }
        }
        items(relations, key = { it.id }) { rel ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Text("Relación (${rel.relationType}): ${rel.sourceCaseId} ↔ ${rel.targetCaseId} — ${rel.notes}", fontSize = 11.sp, modifier = Modifier.padding(12.dp))
            }
        }
    }
}

@Composable
private fun ClosureTab(
    user: UserEntity,
    c: LegalCaseEntity,
    onCloseCase: (String, String, List<String>, String) -> Unit
) {
    val canClose = RbacPolicy.hasPermission(user, Permission.CASE_CLOSE)
    val checklistOptions = listOf(
        "Informe final elaborado",
        "Liquidación de honorarios y gastos revisada",
        "Documentación del cliente verificada",
        "Tareas pendientes verificadas",
        "Comunicación final al cliente"
    )
    val checked = remember { mutableStateListOf<String>() }
    var targetStatus by remember { mutableStateOf("Cerrado") }
    var reason by remember { mutableStateOf("") }
    var reauthPassword by remember { mutableStateOf("") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            NavyLegalNoticeBanner(
                text = "Cierre y Archivo Inteligente (§4.8 y §17 Etapa 8): Prohibido cerrar automáticamente por inactividad o inferencia de IA. El archivo conserva el historial y no equivale a eliminación."
            )
        }
        if (c.closedAt != null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Registro de Cierre: ${c.status}", fontWeight = FontWeight.Bold)
                        Text("Causal / Motivo: ${c.closureReason}", fontSize = 12.sp)
                        Text("Checklist verificado: ${c.closureChecklistJson}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        if (canClose) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Autorización de Cierre / Archivo", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Concluido", "Cerrado", "Archivado").forEach { s ->
                                FilterChip(selected = targetStatus == s, onClick = { targetStatus = s }, label = { Text(s, fontSize = 11.sp) })
                            }
                        }
                        OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Causal documentada (Sentencia firme, Acuerdo, Desistimiento, etc.) *") }, modifier = Modifier.fillMaxWidth())
                        checklistOptions.forEach { itemLabel ->
                            val isChecked = itemLabel in checked
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = isChecked, onCheckedChange = { if (it) checked.add(itemLabel) else checked.remove(itemLabel) })
                                Text(itemLabel, fontSize = 12.sp)
                            }
                        }
                        OutlinedTextField(
                            value = reauthPassword,
                            onValueChange = { reauthPassword = it },
                            label = { Text("Confirmar contraseña (autenticación reforzada) *") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onCloseCase(targetStatus, reason, checked.toList(), reauthPassword) },
                            enabled = reason.isNotBlank() && checked.size >= 3 && reauthPassword.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            androidx.compose.material3.Icon(Icons.Default.Lock, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Autorizar $targetStatus")
                        }
                    }
                }
            }
        } else {
            item {
                NavyLegalNoticeBanner(text = "Su rol (${RbacPolicy.roleOf(user).displayName}) no tiene autorización para aprobar cierres definitivos (§13.4 / §14).", isWarning = true)
            }
        }
    }
}

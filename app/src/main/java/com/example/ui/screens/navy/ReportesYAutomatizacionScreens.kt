package com.example.ui.screens.navy

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.AgendaEventEntity
import com.example.data.db.DeadlineRecordEntity
import com.example.data.db.FinanceRecordEntity
import com.example.data.db.LegalCaseEntity
import com.example.data.db.NormativeDocumentEntity
import com.example.data.db.NormativeSourceEntity
import com.example.data.db.NormativeUnitEntity
import com.example.data.db.SavedCalculationEntity
import com.example.data.db.TaskEntity
import com.example.data.db.UserEntity
import com.example.data.legal.LegalEngine
import com.example.data.legal.LegalRepository
import com.example.data.model.LexiaChatMessage
import com.example.data.model.MessageSender
import com.example.data.security.Permission
import com.example.data.security.RbacPolicy
import com.example.ui.screens.ComplianceScreen
import com.example.ui.screens.ContratosScreen
import com.example.ui.screens.EjecutivosScreen
import com.example.ui.screens.HonorariosScreen
import com.example.ui.screens.VigilanciaCsjScreen
import com.example.ui.theme.ExecutiveError
import com.example.ui.theme.ExecutiveSuccess
import com.example.ui.theme.ExecutiveWarning
import com.example.ui.theme.PremiumBlueAccent
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.LexUiState
import com.example.viewmodel.LexViewModel
import com.example.viewmodel.NavyExecutiveViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ============================================================================
// MÓDULO 9: REPORTES E INTELIGENCIA JURÍDICA + CALCULADORAS PARAGUAYAS
// ============================================================================

@Composable
fun ReportesInteligenciaScreen(
    currentUser: UserEntity,
    cases: List<LegalCaseEntity>,
    deadlines: List<DeadlineRecordEntity>,
    agendaEvents: List<AgendaEventEntity>,
    tasks: List<TaskEntity>,
    finances: List<FinanceRecordEntity>,
    navyViewModel: NavyExecutiveViewModel,
    lexUiState: LexUiState,
    lexViewModel: LexViewModel,
    calculatorViewModel: CalculatorViewModel,
    savedCalculations: List<SavedCalculationEntity>,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Operativos",
        "Ejecutivos y Riesgo",
        "Exportación Auditada",
        "Calculadoras e Historial"
    )

    Column(modifier = modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    modifier = Modifier.testTag("tab_reportes_$idx"),
                    text = {
                        Text(
                            label,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> OperationalReportsTab(cases, deadlines, agendaEvents, tasks)
            1 -> ExecutiveReportsTab(currentUser, cases, finances)
            2 -> AuditedExportTab(currentUser, cases, deadlines, finances, navyViewModel)
            3 -> HonorariosScreen(
                uiState = lexUiState,
                viewModel = lexViewModel,
                calculatorViewModel = calculatorViewModel,
                savedCalculations = savedCalculations
            )
        }
    }
}

@Composable
private fun OperationalReportsTab(
    cases: List<LegalCaseEntity>,
    deadlines: List<DeadlineRecordEntity>,
    agendaEvents: List<AgendaEventEntity>,
    tasks: List<TaskEntity>
) {
    var matterFilter by remember { mutableStateOf("Todas") }
    val matters = remember(cases) {
        listOf("Todas") + cases.map { it.matter }.filter { it.isNotBlank() }.distinct()
    }
    val filteredCases = remember(cases, matterFilter) {
        if (matterFilter == "Todas") cases else cases.filter { it.matter == matterFilter }
    }
    val openStatuses = setOf("Prospecto", "En Evaluación", "Activo", "En Trámite", "En Etapa Probatoria", "Para Sentencia", "En Recurso", "Suspendido")
    val openCount = filteredCases.count { it.status in openStatuses }
    val closedCount = filteredCases.count { it.status == "Cerrado" || it.status == "Archivado" }
    val fulfilledDeadlines = deadlines.count { it.status == "Cumplido" }
    val activeDeadlines = deadlines.count { it.status == "Vigente" || it.status == "Próximo" }
    val overdueDeadlines = deadlines.count { it.status == "Vencido" }
    val now = System.currentTimeMillis()
    val upcomingHearings = agendaEvents.count { it.eventType == "Audiencia" && it.dateMillis >= now && it.status != "Cancelado" }
    val completedHearings = agendaEvents.count { it.eventType == "Audiencia" && it.status == "Realizado" }
    val overdueTasks = tasks.count { it.status != "Completada" && it.dueDateMillis < now }

    val casesByMatter = filteredCases.groupBy { it.matter.ifBlank { "Sin materia" } }
    val loadByLawyer = filteredCases.groupBy { it.leadLawyerName.ifBlank { "Sin asignar" } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Reportes Operativos Verificables",
                subtitle = "Cada indicador expone fórmula, período, filtro, fuente y advertencias"
            )
        }
        if (cases.isEmpty()) {
            item {
                NavyLegalNoticeBanner(
                    text = "Datos base incompletos: no existen expedientes cargados en Room para su rol/ámbito. Las métricas reflejan exactamente 0 registros reales.",
                    isWarning = true
                )
            }
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                matters.forEach { matter ->
                    FilterChip(
                        selected = matterFilter == matter,
                        onClick = { matterFilter = matter },
                        label = { Text(matter, fontSize = 11.sp) }
                    )
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NavyKpiCard(
                    label = "Abiertos / Activos",
                    value = openCount.toString(),
                    caption = "Cerrados/Archivados: $closedCount",
                    icon = Icons.Default.Gavel,
                    modifier = Modifier.weight(1f)
                )
                NavyKpiCard(
                    label = "Plazos Procesales",
                    value = "$activeDeadlines vig.",
                    caption = "Cumplidos: $fulfilledDeadlines | Venc.: $overdueDeadlines",
                    icon = Icons.Default.CheckCircle,
                    accentColor = if (overdueDeadlines > 0) ExecutiveError else ExecutiveSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NavyKpiCard(
                    label = "Audiencias",
                    value = upcomingHearings.toString(),
                    caption = "Realizadas: $completedHearings",
                    icon = Icons.Default.BarChart,
                    modifier = Modifier.weight(1f)
                )
                NavyKpiCard(
                    label = "Tareas Vencidas",
                    value = overdueTasks.toString(),
                    caption = "De ${tasks.size} tareas totales",
                    icon = Icons.Default.Description,
                    accentColor = if (overdueTasks > 0) ExecutiveWarning else PremiumBlueAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            MetricMethodologyCard(
                title = "Distribución por Materia / Fuero",
                formula = "COUNT(legal_cases WHERE status IN universo_autorizado) GROUP BY matter",
                period = "Corte acumulado vigente",
                filter = "Materia = $matterFilter",
                source = "Tabla Room: legal_cases (solo expedientes autorizados RBAC)",
                incompleteWarning = if (filteredCases.isEmpty()) "Sin registros para este filtro" else "Completa",
                rows = casesByMatter.entries.map { "${it.key}: ${it.value.size} expediente(s)" }
            )
        }
        item {
            MetricMethodologyCard(
                title = "Carga por Abogado Líder",
                formula = "COUNT(legal_cases) GROUP BY leadLawyerName",
                period = "Corte acumulado vigente",
                filter = "Materia = $matterFilter",
                source = "Tabla Room: legal_cases",
                incompleteWarning = if (loadByLawyer.isEmpty()) "Sin asignaciones registradas" else "Completa",
                rows = loadByLawyer.entries.map { "${it.key}: ${it.value.size} asunto(s)" }
            )
        }
    }
}

@Composable
private fun ExecutiveReportsTab(
    currentUser: UserEntity,
    cases: List<LegalCaseEntity>,
    finances: List<FinanceRecordEntity>
) {
    val canViewExecutive = RbacPolicy.hasPermission(currentUser, Permission.REPORT_EXECUTIVE)
    val canViewGlobalFinance = RbacPolicy.hasPermission(currentUser, Permission.FINANCE_VIEW_GLOBAL) ||
        RbacPolicy.hasPermission(currentUser, Permission.FINANCE_VIEW_CASE)

    if (!canViewExecutive && !canViewGlobalFinance) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            NavyEmptyState(
                icon = Icons.Default.Lock,
                title = "Acceso Ejecutivo y Financiero Restringido",
                description = "Su rol (${RbacPolicy.roleOf(currentUser).displayName}) no tiene permiso para visualizar facturación, cobranzas ni reportes ejecutivos."
            )
        }
        return
    }

    val agreedFees = finances.filter { it.recordType == "Honorario Pactado" }.sumOf { it.amountGs }
    val billed = finances.filter { it.recordType == "Factura Emitida" }.sumOf { it.amountGs }
    val collected = finances.filter { it.recordType == "Pago Recibido" }.sumOf { it.amountGs }
    val costsAndFees = finances.filter { it.recordType == "Tasa Judicial" || it.recordType == "Gasto Operativo" }.sumOf { it.amountGs }
    val documentedRisks = cases.filter { it.riskAuthor.isNotBlank() || it.strategyRisks.isNotBlank() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Inteligencia Financiera y Criterio de Riesgo",
                subtitle = "Trazabilidad económica en Guaraníes (PYG) y matriz cualitativa con autoría humana"
            )
        }
        item {
            NavyLegalNoticeBanner(
                text = "Regla §4.4 y §27: Ningún reporte calcula probabilidades automáticas objetivas de éxito procesal. Todo análisis de riesgo indica autor, fecha, criterios e incertidumbre.",
                isWarning = false
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NavyKpiCard(
                    label = "Honorarios Pactados",
                    value = LegalEngine.formatGuaranies(agreedFees),
                    caption = "Facturado: ${LegalEngine.formatGuaranies(billed)}",
                    icon = Icons.Default.BarChart,
                    modifier = Modifier.weight(1f)
                )
                NavyKpiCard(
                    label = "Cobranza Recibida",
                    value = LegalEngine.formatGuaranies(collected),
                    caption = "Gastos/Tasas: ${LegalEngine.formatGuaranies(costsAndFees)}",
                    icon = Icons.Default.CheckCircle,
                    accentColor = ExecutiveSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            MetricMethodologyCard(
                title = "Estado de Cobranza y Rentabilidad Base",
                formula = "SUM(amountGs WHERE recordType = 'Pago Recibido') vs SUM('Honorario Pactado' + 'Gasto Operativo')",
                period = "Histórico acumulado en Room",
                filter = "Organización ${currentUser.orgId}",
                source = "Tabla Room: finance_records (${finances.size} asientos)",
                incompleteWarning = if (finances.isEmpty()) "Sin asientos financieros registrados aún" else "Completa",
                rows = listOf(
                    "Pendiente de cobro sobre pactado: ${LegalEngine.formatGuaranies((agreedFees - collected).coerceAtLeast(0L))}",
                    "Margen neto preliminar (Cobrado - Tasas/Gastos): ${LegalEngine.formatGuaranies(collected - costsAndFees)}"
                )
            )
        }
        item {
            Text(
                "Evaluación Cualitativa de Riesgos Documentados (${documentedRisks.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        if (documentedRisks.isEmpty()) {
            item {
                NavyEmptyState(
                    icon = Icons.Default.Description,
                    title = "Sin evaluaciones de riesgo registradas",
                    description = "Las evaluaciones cualitativas se completan dentro de la pestaña Estrategia de cada expediente autorizado."
                )
            }
        } else {
            items(documentedRisks, key = { it.id }) { c ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${c.internalNumber} • ${c.titleCaratula}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Riesgos: ${c.strategyRisks.ifBlank { "No detallado" }}", fontSize = 12.sp)
                        Text(
                            "Criterios: ${c.riskCriteria.ifBlank { "Sin criterio especificado" }} | Incertidumbre: ${c.riskUncertaintyLevel.ifBlank { "No consignada" }}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Autor: ${c.riskAuthor.ifBlank { "Pendiente de firma humana" }}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditedExportTab(
    currentUser: UserEntity,
    cases: List<LegalCaseEntity>,
    deadlines: List<DeadlineRecordEntity>,
    finances: List<FinanceRecordEntity>,
    navyViewModel: NavyExecutiveViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var anonymizePersonalData by remember { mutableStateOf(true) }
    var formatCsv by remember { mutableStateOf(true) }
    var generatedPreview by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Exportación Auditada (CSV / JSON)",
                subtitle = "Control RBAC previo, anonimización Ley 7593/2025 y registro en AuditLog"
            )
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Anonimizar datos sensibles (Ley 7593/2025)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("Sustituye cédulas, RUC y partes por tokens antes de exportar", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = anonymizePersonalData, onCheckedChange = { anonymizePersonalData = it })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = formatCsv, onClick = { formatCsv = true }, label = { Text("Formato CSV") })
                        FilterChip(selected = !formatCsv, onClick = { formatCsv = false }, label = { Text("Formato JSON") })
                    }
                    Button(
                        onClick = {
                            val rawText = if (formatCsv) {
                                buildString {
                                    appendLine("internal_number,judicial_number,caratula,matter,fuero,status,lead_lawyer")
                                    cases.forEach {
                                        appendLine("\"${it.internalNumber}\",\"${it.judicialNumber}\",\"${it.titleCaratula}\",\"${it.matter}\",\"${it.fuero}\",\"${it.status}\",\"${it.leadLawyerName}\"")
                                    }
                                }
                            } else {
                                buildString {
                                    appendLine("{")
                                    appendLine("  \"generated_by\": \"${currentUser.email}\",")
                                    appendLine("  \"cases_count\": ${cases.size},")
                                    appendLine("  \"deadlines_count\": ${deadlines.size},")
                                    appendLine("  \"finances_count\": ${finances.size},")
                                    appendLine("  \"cases\": [")
                                    cases.forEachIndexed { i, c ->
                                        val comma = if (i < cases.lastIndex) "," else ""
                                        appendLine("    {\"internal\": \"${c.internalNumber}\", \"title\": \"${c.titleCaratula}\", \"status\": \"${c.status}\"}$comma")
                                    }
                                    appendLine("  ]")
                                    appendLine("}")
                                }
                            }
                            val finalOutput = if (anonymizePersonalData) {
                                LegalRepository.anonymizeLegalText(rawText).first
                            } else {
                                rawText
                            }
                            generatedPreview = finalOutput
                            scope.launch {
                                navyViewModel.firmRepository.recordAudit(
                                    user = currentUser,
                                    entityType = "REPORTE_EXPORT",
                                    entityId = if (formatCsv) "CSV" else "JSON",
                                    operation = "EXPORTAR_REPORTE",
                                    result = "PERMITIDO",
                                    motive = "Exportación solicitada por ${currentUser.email}",
                                    details = "cases=${cases.size}; anonimizado=$anonymizePersonalData"
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth().testTag("btn_generate_audited_export")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Generar Exportación Auditada")
                    }
                }
            }
        }
        generatedPreview?.let { preview ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Vista previa auditada", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            IconButton(onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("NAVY_EXPORT", preview))
                                Toast.makeText(context, "Copiado al portapapeles", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copiar exportación")
                            }
                        }
                        Text(preview, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricMethodologyCard(
    title: String,
    formula: String,
    period: String,
    filter: String,
    source: String,
    incompleteWarning: String,
    rows: List<String>
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            if (rows.isEmpty()) {
                Text("Sin registros coincidentes.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                rows.forEach { Text("• $it", fontSize = 12.sp) }
            }
            HorizontalDivider()
            Text("Fórmula: $formula", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Período: $period | Filtro: $filter", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Fuente: $source | Integridad: $incompleteWarning", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

// ============================================================================
// MÓDULO 11: AUTOMATIZACIÓN PROCESAL, PLANTILLAS, CORPUS PARAGUAY Y RAG
// ============================================================================

@Composable
fun AutomatizacionProcesalScreen(
    currentUser: UserEntity,
    cases: List<LegalCaseEntity>,
    sources: List<NormativeSourceEntity>,
    documents: List<NormativeDocumentEntity>,
    selectedDocUnits: List<NormativeUnitEntity>,
    ragMessages: List<LexiaChatMessage>,
    isRagThinking: Boolean,
    isBusy: Boolean,
    navyViewModel: NavyExecutiveViewModel,
    lexUiState: LexUiState,
    lexViewModel: LexViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Flujos y Plantillas",
        "Corpus Paraguay (§19-26)",
        "Asistente RAG",
        "Vigilancia CSJ"
    )

    Column(modifier = modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    modifier = Modifier.testTag("tab_automatizacion_$idx"),
                    text = {
                        Text(
                            label,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> WorkflowsAndTemplatesTab(currentUser, cases, navyViewModel, lexUiState, lexViewModel)
            1 -> ParaguayanLegalCorpusTab(currentUser, sources, documents, selectedDocUnits, isBusy, navyViewModel)
            2 -> RagAssistantTab(ragMessages, isRagThinking, navyViewModel)
            3 -> Column(modifier = Modifier.fillMaxSize()) {
                NavyLegalNoticeBanner(
                    text = "Catálogo local de demostración CSJ. La sincronización en tiempo real con el portal de la Corte Suprema requiere credenciales oficiales externas.",
                    isWarning = true,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
                VigilanciaCsjScreen(
                    onNavigateBack = { selectedTab = 0 },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun WorkflowsAndTemplatesTab(
    currentUser: UserEntity,
    cases: List<LegalCaseEntity>,
    navyViewModel: NavyExecutiveViewModel,
    lexUiState: LexUiState,
    lexViewModel: LexViewModel
) {
    var toolSection by remember { mutableIntStateOf(0) }
    val sections = listOf("Plantillas Editables", "Contratos", "Ejecutivos CPC", "Compliance MTESS")

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sections.forEachIndexed { idx, title ->
                FilterChip(
                    selected = toolSection == idx,
                    onClick = { toolSection = idx },
                    label = { Text(title, fontSize = 11.sp) }
                )
            }
        }

        when (toolSection) {
            0 -> EditableTemplatesView(currentUser, cases, navyViewModel)
            1 -> ContratosScreen(uiState = lexUiState, viewModel = lexViewModel)
            2 -> EjecutivosScreen(uiState = lexUiState, viewModel = lexViewModel)
            3 -> ComplianceScreen(uiState = lexUiState, viewModel = lexViewModel)
        }
    }
}

@Composable
private fun EditableTemplatesView(
    currentUser: UserEntity,
    cases: List<LegalCaseEntity>,
    navyViewModel: NavyExecutiveViewModel
) {
    val context = LocalContext.current
    val templates = remember {
        listOf(
            "Demanda Ordinaria Civil (Art. 215 CPC)" to """
                OBJETO: PROMOVER DEMANDA ORDINARIA DE [COMPLETAR PRETENSIÓN].
                SEÑOR/A JUEZ/A DE PRIMERA INSTANCIA EN LO CIVIL Y COMERCIAL:
                [NOMBRE DEL ABOGADO/A], con Matrícula C.S.J. N° [MATRÍCULA], en nombre y representación de [PARTE ACTORA], constituyendo domicilio procesal en [DOMICILIO], a V.S. respetuosamente digo:
                I. OBJETO: Que vengo a promover demanda ordinaria contra [PARTE DEMANDADA], domiciliado en [DOMICILIO DEMANDADO].
                II. HECHOS: [COMPLETAR RELATO CRONOLÓGICO Y DOCUMENTOS].
                III. DERECHO: Art. 215 del Código Procesal Civil y normas concordantes del Código Civil Paraguayo.
                IV. PETITORIO: Tener por promovida la presente demanda y correr traslado por el término de ley.
                PROVEER DE CONFORMIDAD Y SERÁ JUSTICIA.
            """.trimIndent(),
            "Contestación de Demanda Laboral (CPT)" to """
                OBJETO: CONTESTAR DEMANDA LABORAL Y OPONER EXCEPCIONES.
                SEÑOR/A JUEZ/A DE PRIMERA INSTANCIA EN LO LABORAL:
                [NOMBRE DEL ABOGADO/A], por la representación acreditada de [EMPLEADOR], en los autos caratulados "[CARÁTULA]", a V.S. digo:
                I. NEGATIVA DE HECHOS: Niego todos y cada uno de los hechos que no fueren expresamente reconocidos.
                II. LIQUIDACIÓN Y CUMPLIMIENTO: [COMPLETAR ANTECEDENTES DE IPS, MTESS Y RECIBOS].
                III. PETITORIO: Rechazar la demanda con expresa imposición de costas.
            """.trimIndent(),
            "Escrito de Urgimiento / Pronto Despacho" to """
                OBJETO: SOLICITAR PRONTO DESPACHO PROCESAL.
                SEÑOR/A JUEZ/A:
                [NOMBRE DEL ABOGADO/A], en los autos caratulados "[CARÁTULA]" (Exp. Judicial N° [NÚMERO]), habiendo transcurrido el plazo procesal pendiente desde la actuación de fecha [FECHA], solicito se dicte la resolución correspondiente.
                SERÁ JUSTICIA.
            """.trimIndent()
        )
    }

    var selectedIdx by remember { mutableIntStateOf(0) }
    var editableBody by remember(selectedIdx) { mutableStateOf(templates[selectedIdx].second) }
    var selectedCaseId by remember(cases) { mutableStateOf(cases.firstOrNull()?.id ?: "") }
    val canUploadDoc = RbacPolicy.hasPermission(currentUser, Permission.DOC_UPLOAD)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavyLegalNoticeBanner(
                text = "Borrador procesal editable: requiere revisión, llenado de campos pendientes y verificación de competencia/vigencia por el profesional antes de presentar.",
                isWarning = true
            )
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Flujo Automatizado del Estudio (8 Etapas §17)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("1. Prospección -> 2. Cliente + Conflictos -> 3. Apertura Inteligente (carpeta+equipo+tarea) -> 4. Estrategia Reservada -> 5. Actuaciones -> 6. Plazos -> 7. Cierre Autorizado -> 8. Archivo.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                templates.forEachIndexed { idx, (name, _) ->
                    FilterChip(
                        selected = selectedIdx == idx,
                        onClick = { selectedIdx = idx },
                        label = { Text(name, fontSize = 11.sp) }
                    )
                }
            }
        }
        item {
            OutlinedTextField(
                value = editableBody,
                onValueChange = { editableBody = it },
                label = { Text("Contenido editable de plantilla (${templates[selectedIdx].first})") },
                minLines = 8,
                modifier = Modifier.fillMaxWidth().testTag("input_template_editor")
            )
        }
        if (cases.isNotEmpty() && canUploadDoc) {
            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    cases.take(5).forEach { c ->
                        FilterChip(
                            selected = selectedCaseId == c.id,
                            onClick = { selectedCaseId = c.id },
                            label = { Text(c.internalNumber, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("PLANTILLA_NAVY", editableBody))
                        Toast.makeText(context, "Plantilla copiada para revisión", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copiar")
                }
                if (canUploadDoc && selectedCaseId.isNotBlank()) {
                    Button(
                        onClick = {
                            navyViewModel.saveDocumentVersion(
                                caseId = selectedCaseId,
                                existingDocId = null,
                                title = "${templates[selectedIdx].first} (Borrador)",
                                category = "Escritos",
                                contentText = editableBody,
                                changeReason = "Generado desde plantilla editable — pendiente verificación humana",
                                tags = "plantilla,borrador",
                                ocrApplied = false,
                                visibleToClient = false
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("btn_save_template_to_case")
                    ) {
                        Text("Guardar en Expediente")
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ParaguayanLegalCorpusTab(
    currentUser: UserEntity,
    sources: List<NormativeSourceEntity>,
    documents: List<NormativeDocumentEntity>,
    selectedDocUnits: List<NormativeUnitEntity>,
    isBusy: Boolean,
    navyViewModel: NavyExecutiveViewModel
) {
    var levelFilter by remember { mutableIntStateOf(0) }
    var showProjectsOnly by remember { mutableStateOf(false) }
    var inspectingDoc by remember { mutableStateOf<NormativeDocumentEntity?>(null) }
    var docForValidityModal by remember { mutableStateOf<NormativeDocumentEntity?>(null) }

    val canValidate = RbacPolicy.hasPermission(currentUser, Permission.CORPUS_VALIDATE)
    val filteredSources = remember(sources, levelFilter) {
        if (levelFilter == 0) sources else sources.filter { it.level == levelFilter }
    }
    val filteredDocs = remember(documents, showProjectsOnly) {
        documents.filter { it.isLegislativeProject == showProjectsOnly }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Repositorio Normativo Paraguayo (v0.1)",
                subtitle = "Jerarquía Art. 137 CN, fuentes oficiales Niveles 1–5 y Compuerta §26.8"
            )
        }
        item {
            NavyLegalNoticeBanner(
                text = "La IA NO puede crear vigencia jurídica ni aprobar la compuerta editorial §26.8. Los proyectos legislativos se mantienen estrictamente separados.",
                isWarning = false
            )
        }
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0 to "Todas (${sources.size})", 1 to "N1 Oficial", 2 to "N2 Compil.", 3 to "N3 Entes/PJ", 4 to "N4 Abiertos", 5 to "N5 Contraste").forEach { (lvl, lbl) ->
                    FilterChip(selected = levelFilter == lvl, onClick = { levelFilter = lvl }, label = { Text(lbl, fontSize = 11.sp) })
                }
            }
        }
        item {
            Text("Directorio de Fuentes Jurídicas (${filteredSources.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        items(filteredSources, key = { it.id }) { src ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Nivel ${src.level} • ${src.name}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(src.baseUrl, fontSize = 11.sp, color = PremiumBlueAccent)
                        }
                        OutlinedButton(
                            onClick = { navyViewModel.verifySourceConnectivity(src.id) },
                            enabled = !isBusy,
                            modifier = Modifier.testTag("btn_verify_source_${src.id}")
                        ) {
                            Icon(Icons.Default.NetworkCheck, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Verificar HTTP", fontSize = 11.sp)
                        }
                    }
                    Text(src.lastCheckDetail, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Metadatos Jurídicos v0.1", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = !showProjectsOnly, onClick = { showProjectsOnly = false }, label = { Text("Normas", fontSize = 11.sp) })
                    FilterChip(selected = showProjectsOnly, onClick = { showProjectsOnly = true }, label = { Text("Proyectos (§23.7)", fontSize = 11.sp) })
                }
            }
        }
        items(filteredDocs, key = { it.stableId }) { doc ->
            val tone = when (doc.validityStatus) {
                "vigente", "vigente_con_modificaciones" -> "success"
                "derogada", "derogada_parcialmente", "suspendida" -> "error"
                else -> "warning"
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(doc.shortTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${doc.stableId} • Prelación Art. 137 CN Nivel ${doc.prelacionCn137Level}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        NavyStatusBadge(doc.validityStatus, tone)
                    }
                    Text("Cotejo: ${doc.cotejoStatus} | Editorial: ${doc.editorialState}", fontSize = 11.sp)
                    if (doc.validityBasisNormArticle.isNotBlank()) {
                        Text("Fundamento: ${doc.validityBasisNormArticle}", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                    }
                    if (doc.discrepancyNotes.isNotBlank()) {
                        Text("Discrepancia: ${doc.discrepancyNotes}", fontSize = 10.sp, color = ExecutiveWarning)
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = {
                            navyViewModel.selectCorpusDoc(doc.stableId)
                            inspectingDoc = doc
                        }) {
                            Icon(Icons.Default.LibraryBooks, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Unidades", fontSize = 11.sp)
                        }
                        if (canValidate) {
                            OutlinedButton(onClick = { docForValidityModal = doc }) {
                                Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Validar Vigencia", fontSize = 11.sp)
                            }
                            Button(
                                onClick = { navyViewModel.attemptPublishNormativeDoc(doc.stableId) },
                                modifier = Modifier.testTag("btn_publish_gate_${doc.stableId}")
                            ) {
                                Icon(Icons.Default.Publish, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Compuerta §26.8", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    inspectingDoc?.let { doc ->
        AlertDialog(
            onDismissRequest = {
                inspectingDoc = null
                navyViewModel.selectCorpusDoc(null)
            },
            title = { Text(doc.shortTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Text("URL oficial: ${doc.sourceUrl}", fontSize = 11.sp, color = PremiumBlueAccent)
                        Text("SHA-256: ${doc.fileSha256 ?: "Pendiente"}", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                    if (selectedDocUnits.isEmpty()) {
                        item { Text("No hay unidades indexadas localmente para este documento.", fontSize = 12.sp) }
                    } else {
                        items(selectedDocUnits, key = { it.stableUnitId }) { u ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("${u.unitLabel} — ${u.visibilityLabel}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text(u.textContent, fontSize = 12.sp)
                                    Text("Hash: ${u.textSha256.take(16)}...", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    inspectingDoc = null
                    navyViewModel.selectCorpusDoc(null)
                }) { Text("Cerrar") }
            }
        )
    }

    docForValidityModal?.let { doc ->
        var newStatus by remember { mutableStateOf("vigente") }
        var basis by remember { mutableStateOf(doc.validityBasisNormArticle) }
        AlertDialog(
            onDismissRequest = { docForValidityModal = null },
            title = { Text("Validación Humana de Vigencia (§26.3)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(doc.shortTitle, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("vigente", "vigente_con_modificaciones", "derogada_parcialmente", "derogada", "suspendida").forEach { st ->
                            FilterChip(selected = newStatus == st, onClick = { newStatus = st }, label = { Text(st, fontSize = 10.sp) })
                        }
                    }
                    OutlinedTextField(
                        value = basis,
                        onValueChange = { basis = it },
                        label = { Text("Norma y artículo de fundamento") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    navyViewModel.validateNormativeValidity(doc.stableId, newStatus, basis)
                    docForValidityModal = null
                }) { Text("Registrar Validación") }
            },
            dismissButton = {
                OutlinedButton(onClick = { docForValidityModal = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun RagAssistantTab(
    ragMessages: List<LexiaChatMessage>,
    isRagThinking: Boolean,
    navyViewModel: NavyExecutiveViewModel
) {
    var input by remember { mutableStateOf("") }
    val dateFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        NavyLegalNoticeBanner(
            text = "Asistente RAG Jurídico ('Sin fuente no hay respuesta'): consulta únicamente el corpus paraguayo indexado y etiqueta si el texto es oficial cotejado o pendiente. Requiere revisión del abogado.",
            isWarning = false
        )
        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(ragMessages, key = { it.id }) { msg ->
                val isUser = msg.sender == MessageSender.USER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(0.90f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!isUser) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PremiumBlueAccent, modifier = Modifier.size(15.dp))
                                }
                                Text(
                                    text = if (isUser) "Consulta del Profesional" else "NAVY RAG • Paraguay",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUser) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = dateFormat.format(Date(msg.timestamp)),
                                    fontSize = 10.sp,
                                    color = if (isUser) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = msg.text,
                                fontSize = 13.sp,
                                color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            if (!msg.legalCitation.isNullOrBlank()) {
                                Text(
                                    text = "Cita legal: ${msg.legalCitation}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            if (msg.verificationLinks.isNotEmpty()) {
                                Text(
                                    text = "Fuentes verificables: ${msg.verificationLinks.joinToString(" | ") { "${it.sourceName}: ${it.title}" }}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
            if (isRagThinking) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("Consultando corpus jurídico paraguayo y Gemini...", fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Ej: ¿Qué exige la Ley 7593/2025 o Art. 150 CPC?", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("input_rag_query")
            )
            Button(
                onClick = {
                    val q = input
                    input = ""
                    navyViewModel.sendRagQuery(q)
                },
                enabled = input.isNotBlank() && !isRagThinking,
                modifier = Modifier.testTag("btn_send_rag")
            ) {
                Icon(Icons.Default.Send, contentDescription = "Enviar consulta RAG", modifier = Modifier.size(18.dp))
            }
        }
    }
}

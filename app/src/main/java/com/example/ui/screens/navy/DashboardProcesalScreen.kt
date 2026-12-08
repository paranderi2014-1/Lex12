package com.example.ui.screens.navy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.data.db.AgendaEventEntity
import com.example.data.db.ClientEntity
import com.example.data.db.DeadlineRecordEntity
import com.example.data.db.DocumentEntity
import com.example.data.db.FinanceRecordEntity
import com.example.data.db.LegalCaseEntity
import com.example.data.db.NotificationEntity
import com.example.data.db.TaskEntity
import com.example.data.db.UserEntity
import com.example.data.legal.LegalEngine
import com.example.data.security.NavyModule
import com.example.data.security.Permission
import com.example.data.security.RbacPolicy
import com.example.ui.theme.ExecutiveError
import com.example.ui.theme.ExecutiveSuccess
import com.example.ui.theme.ExecutiveWarning
import com.example.ui.theme.PremiumBlueAccent

@Composable
fun DashboardProcesalScreen(
    user: UserEntity,
    cases: List<LegalCaseEntity>,
    clients: List<ClientEntity>,
    tasks: List<TaskEntity>,
    deadlines: List<DeadlineRecordEntity>,
    events: List<AgendaEventEntity>,
    documents: List<DocumentEntity>,
    notifications: List<NotificationEntity>,
    finances: List<FinanceRecordEntity>,
    onOpenCase: (String) -> Unit,
    onNavigateModule: (NavyModule) -> Unit,
    onAcknowledgeNotification: (String) -> Unit,
    onLoadSampleWorkspace: () -> Unit
) {
    val activeStates = setOf("Activo", "En trámite", "En espera de actuación", "En negociación", "Pendiente de apertura")
    val activeCases = cases.filter { it.status in activeStates }
    val closedCases = cases.filter { it.status == "Concluido" || it.status == "Cerrado" }
    val archivedCases = cases.filter { it.status == "Archivado" }
    val pendingTasks = tasks.filter { it.status != "Completada" }
    val overdueTasks = tasks.filter { it.status == "Vencida" || (it.status != "Completada" && it.dueDateMillis < System.currentTimeMillis()) }
    val unreadAlerts = notifications.filter { !it.isRead }
    val ocrPendingDocs = documents.filter { it.ocrRequiresHumanCheck }

    var mapGroupBy by remember { mutableStateOf("Materia") }
    val groupModes = listOf("Materia", "Ciudad", "Circunscripción", "Juzgado", "Cliente")

    val canViewFinancial = RbacPolicy.hasPermission(user, Permission.FINANCE_VIEW_GLOBAL) ||
        RbacPolicy.hasPermission(user, Permission.FINANCE_VIEW_CASE)
    val canViewExecutive = RbacPolicy.hasPermission(user, Permission.REPORT_EXECUTIVE)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Dashboard Procesal",
                subtitle = "Sala de control operativa • Datos en tiempo real desde persistencia local Room",
                action = {
                    if (cases.isEmpty() && RbacPolicy.canMutateFirmData(user)) {
                        OutlinedButton(
                            onClick = onLoadSampleWorkspace,
                            modifier = Modifier.testTag("btn_load_eval_sample")
                        ) {
                            Text("Cargar escenario de prueba", fontSize = 11.sp)
                        }
                    }
                }
            )
        }

        // 3.1 Resumen general
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NavyKpiCard(
                    label = "Activos",
                    value = activeCases.size.toString(),
                    caption = "Cerrados: ${closedCases.size} | Arch: ${archivedCases.size}",
                    icon = Icons.Default.Gavel,
                    accentColor = PremiumBlueAccent,
                    modifier = Modifier.weight(1f)
                )
                NavyKpiCard(
                    label = "Clientes",
                    value = clients.count { !it.isProspect }.toString(),
                    caption = "Prospectos: ${clients.count { it.isProspect }}",
                    icon = Icons.Default.Groups,
                    accentColor = ExecutiveSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NavyKpiCard(
                    label = "Tareas Pendientes",
                    value = pendingTasks.size.toString(),
                    caption = "Vencidas: ${overdueTasks.size}",
                    icon = Icons.Default.Checklist,
                    accentColor = if (overdueTasks.isNotEmpty()) ExecutiveError else ExecutiveWarning,
                    modifier = Modifier.weight(1f)
                )
                NavyKpiCard(
                    label = "Plazos y Audiencias",
                    value = "${deadlines.size} / ${events.size}",
                    caption = "Docs OCR p/ cotejo: ${ocrPendingDocs.size}",
                    icon = Icons.Default.FolderOpen,
                    accentColor = PremiumBlueAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (cases.isEmpty()) {
            item {
                NavyEmptyState(
                    icon = Icons.Default.Gavel,
                    title = "Cartera sin expedientes cargados",
                    description = "No se muestran cifras ficticias. Cree un cliente y abra un expediente mediante Apertura Inteligente, o cargue el escenario de evaluación para validar el flujo multi-rol.",
                    actionLabel = if (RbacPolicy.hasPermission(user, Permission.CASE_CREATE)) "Ir a Expedientes" else null,
                    onAction = { onNavigateModule(NavyModule.EXPEDIENTES) }
                )
            }
        }

        // 3.3 Vista gerencial (solo roles autorizados)
        if (canViewExecutive || canViewFinancial) {
            item {
                val billedGs = finances.filter { it.recordType == "Factura Emitida" || it.recordType == "Honorario Pactado" }.sumOf { it.amountGs }
                val collectedGs = finances.filter { it.recordType == "Pago Recibido" }.sumOf { it.amountGs }
                val expensesGs = finances.filter { it.recordType == "Tasa Judicial" || it.recordType == "Gasto Operativo" }.sumOf { it.amountGs }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = PremiumBlueAccent
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Vista Gerencial y Financiera (Acceso Autorizado)",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        if (finances.isEmpty()) {
                            Text(
                                text = "Sin movimientos financieros registrados todavía. Las cifras se calcularán desde los registros reales por expediente.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "Honorarios/Facturado: ${LegalEngine.formatGuaranies(billedGs)} • Cobrado: ${LegalEngine.formatGuaranies(collectedGs)} • Gastos/Tasas: ${LegalEngine.formatGuaranies(expensesGs)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        val byLawyer = cases.groupBy { it.leadLawyerName }
                        if (byLawyer.isNotEmpty()) {
                            Text(
                                text = "Carga por responsable: " + byLawyer.entries.joinToString(" | ") { "${it.key}: ${it.value.size}" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 3.4 Centro de alertas (sin borrar historial)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = ExecutiveWarning)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Centro de Alertas (${unreadAlerts.size} sin atender)", style = MaterialTheme.typography.titleMedium)
                        }
                        OutlinedButton(onClick = { onNavigateModule(NavyModule.NOTIFICACIONES) }) {
                            Text("Ver todas", fontSize = 11.sp)
                        }
                    }

                    if (unreadAlerts.isEmpty()) {
                        Text(
                            text = "No hay alertas pendientes de atención en este momento.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        unreadAlerts.take(5).forEach { alert ->
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            if (alert.linkedModule == "expedientes" && !alert.linkedRecordId.isNullOrBlank()) {
                                                onOpenCase(alert.linkedRecordId)
                                            } else {
                                                onNavigateModule(NavyModule.NOTIFICACIONES)
                                            }
                                        }
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        NavyStatusBadge(alert.priority, if (alert.priority == "Alta" || alert.priority == "Crítica") "error" else "warning")
                                        Text(alert.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    Text(alert.message, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Button(
                                    onClick = { onAcknowledgeNotification(alert.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text("Atender", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3.5 Mapa / Agrupación de casos (solo datos válidos, sin inferir domicilios)
        if (cases.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.Icon(Icons.Default.LocationCity, contentDescription = null, tint = PremiumBlueAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Agrupación de Cartera (solo datos válidos registrados)", style = MaterialTheme.typography.titleMedium)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            groupModes.forEach { mode ->
                                FilterChip(
                                    selected = mapGroupBy == mode,
                                    onClick = { mapGroupBy = mode },
                                    label = { Text(mode, fontSize = 11.sp) }
                                )
                            }
                        }
                        val clientMap = clients.associateBy { it.id }
                        val grouped = cases.mapNotNull { c ->
                            val key = when (mapGroupBy) {
                                "Ciudad" -> c.city.takeIf { it.isNotBlank() }
                                "Circunscripción" -> c.circunscripcion.takeIf { it.isNotBlank() }
                                "Juzgado" -> c.courtOrgan.takeIf { it.isNotBlank() }
                                "Cliente" -> clientMap[c.clientId]?.name
                                else -> c.matter.takeIf { it.isNotBlank() }
                            }
                            key?.let { it to c }
                        }.groupBy({ it.first }, { it.second })

                        if (grouped.isEmpty()) {
                            Text(
                                text = "Sin datos válidos de '$mapGroupBy' registrados en los expedientes actuales (no se infieren ubicaciones).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            grouped.forEach { (groupKey, groupCases) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(groupKey, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                    NavyStatusBadge("${groupCases.size} exp.")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

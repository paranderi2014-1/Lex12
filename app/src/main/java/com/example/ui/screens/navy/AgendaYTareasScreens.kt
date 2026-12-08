package com.example.ui.screens.navy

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.AgendaEventEntity
import com.example.data.db.DeadlineRecordEntity
import com.example.data.db.LegalCaseEntity
import com.example.data.db.TaskEntity
import com.example.data.db.UserEntity
import com.example.data.legal.DeadlineCalculationInput
import com.example.data.legal.DeadlineCalculationResult
import com.example.data.legal.DeadlineEngine
import com.example.data.security.RbacPolicy
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AgendaJuridicaScreen(
    user: UserEntity,
    events: List<AgendaEventEntity>,
    deadlines: List<DeadlineRecordEntity>,
    cases: List<LegalCaseEntity>,
    lastDeadlinePreview: DeadlineCalculationResult?,
    onCreateEvent: (caseId: String?, type: String, title: String, dateMillis: Long, dateDisplay: String, timeDisplay: String, organ: String, room: String, participants: String, docs: String) -> Unit,
    onRescheduleEvent: (eventId: String, newMillis: Long, newDate: String, newTime: String, reason: String) -> Unit,
    onPreviewDeadline: (DeadlineCalculationInput) -> Unit,
    onConfirmDeadline: (caseId: String?, DeadlineCalculationInput) -> Unit
) {
    var activeTab by remember { mutableStateOf(0) } // 0=Calendario/Audiencias, 1=Calculador de Plazos §24, 2=Reuniones
    var viewHorizon by remember { mutableStateOf("Mensual") }
    var typeFilter by remember { mutableStateOf("Todos") }
    var showCreateEvent by remember { mutableStateOf(false) }
    var rescheduleTarget by remember { mutableStateOf<AgendaEventEntity?>(null) }

    val canMutate = RbacPolicy.canMutateFirmData(user)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Agenda Jurídica y Plazos",
                subtitle = "Audiencias con historial de reprogramación, reuniones y cómputo configurable por fuero",
                action = if (canMutate) {
                    {
                        Button(onClick = { showCreateEvent = true }, modifier = Modifier.testTag("btn_new_agenda_event")) {
                            androidx.compose.material3.Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Agendar", fontSize = 12.sp)
                        }
                    }
                } else null
            )
        }

        item {
            NavyLegalNoticeBanner(
                text = "Recordatorios (§5.4 / §37): Los eventos y plazos se persisten en Room; los envíos automáticos por correo/push fuera de la aplicación están pendientes de proceso programado en servidor externo.",
                isWarning = false
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Calendario y Audiencias", "Cálculo de Plazos (§24)", "Vencimientos Confirmados").forEachIndexed { idx, label ->
                    FilterChip(selected = activeTab == idx, onClick = { activeTab = idx }, label = { Text(label, fontSize = 11.sp) })
                }
            }
        }

        if (activeTab == 0) {
            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Diaria", "Semanal", "Mensual", "Anual").forEach { v ->
                        FilterChip(selected = viewHorizon == v, onClick = { viewHorizon = v }, label = { Text("Vista $v", fontSize = 10.sp) })
                    }
                    listOf("Todos", "Audiencia", "Reunión Cliente", "Mediación", "Negociación").forEach { t ->
                        FilterChip(selected = typeFilter == t, onClick = { typeFilter = t }, label = { Text(t, fontSize = 10.sp) })
                    }
                }
            }
            val shown = events.filter { typeFilter == "Todos" || it.eventType == typeFilter }
            if (shown.isEmpty()) {
                item {
                    NavyEmptyState(
                        icon = Icons.Default.CalendarMonth,
                        title = "Agenda sin eventos registrados",
                        description = "Programe audiencias, mediaciones o reuniones jurídicas con historial inalterable de reprogramaciones."
                    )
                }
            } else {
                items(shown, key = { it.id }) { ev ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                NavyStatusBadge(ev.eventType, "info")
                                NavyStatusBadge(ev.status, if (ev.status == "Reprogramado") "warning" else "success")
                            }
                            Text(ev.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Fecha: ${ev.dateDisplay} ${ev.timeDisplay} • Órgano/Sala: ${ev.organOrCourt} (${ev.roomOrModalidad})", fontSize = 12.sp)
                            Text("Participantes: ${ev.participants.ifBlank { "Equipo jurídico" }} • Responsable: ${ev.responsibleName}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Recordatorio: ${ev.reminderStatus}", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                            if (ev.rescheduleHistory.isNotBlank()) {
                                Text("Historial de reprogramación (original preservado):\n${ev.rescheduleHistory}", fontSize = 10.sp, color = MaterialTheme.colorScheme.error)
                            }
                            if (canMutate) {
                                OutlinedButton(onClick = { rescheduleTarget = ev }) {
                                    Text("Reprogramar (sin borrar original)", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        } else if (activeTab == 1) {
            item {
                DeadlineCalculatorPanel(
                    user = user,
                    cases = cases,
                    preview = lastDeadlinePreview,
                    onPreview = onPreviewDeadline,
                    onConfirm = onConfirmDeadline
                )
            }
        } else {
            if (deadlines.isEmpty()) {
                item {
                    NavyEmptyState(
                        icon = Icons.Default.CalendarMonth,
                        title = "Sin vencimientos confirmados",
                        description = "Calcule un plazo por fuero en la pestaña 'Cálculo de Plazos (§24)' y confírmelo con firma del abogado."
                    )
                }
            } else {
                items(deadlines, key = { it.id }) { dl ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                NavyStatusBadge(dl.fuero, "info")
                                NavyStatusBadge("Vence: ${dl.dueDate}", "warning")
                            }
                            Text("${dl.procedureType} — ${dl.triggerAct}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Notificación: ${dl.notificationDate} | Confirmado por: ${dl.confirmedByLawyer}", fontSize = 11.sp)
                            Text(dl.gracePeriodNote, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                            Text("Fuente: ${dl.legalSourceAndVersion}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Exclusiones: ${dl.excludedDaysSummary}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showCreateEvent) {
        var title by remember { mutableStateOf("") }
        var eventType by remember { mutableStateOf("Audiencia") }
        var dateDisplay by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) }
        var timeDisplay by remember { mutableStateOf("09:00") }
        var organ by remember { mutableStateOf("") }
        var room by remember { mutableStateOf("Presencial / Sala 1") }
        var participants by remember { mutableStateOf("") }
        var docs by remember { mutableStateOf("") }
        var selectedCaseId by remember { mutableStateOf(cases.firstOrNull()?.id) }

        AlertDialog(
            onDismissRequest = { showCreateEvent = false },
            title = { Text("Nuevo Evento en Agenda Jurídica", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(modifier = Modifier.height(360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Audiencia", "Reunión Cliente", "Reunión Interna", "Mediación", "Negociación", "Entrevista", "Reunión Perito").forEach { t ->
                                FilterChip(selected = eventType == t, onClick = { eventType = t }, label = { Text(t, fontSize = 10.sp) })
                            }
                        }
                    }
                    item { OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título del evento *") }, modifier = Modifier.fillMaxWidth()) }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = dateDisplay, onValueChange = { dateDisplay = it }, label = { Text("Fecha (AAAA-MM-DD)") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = timeDisplay, onValueChange = { timeDisplay = it }, label = { Text("Hora") }, modifier = Modifier.weight(0.7f))
                        }
                    }
                    item { OutlinedTextField(value = organ, onValueChange = { organ = it }, label = { Text("Juzgado / Órgano / Lugar") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Sala / Modalidad") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = participants, onValueChange = { participants = it }, label = { Text("Participantes") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = docs, onValueChange = { docs = it }, label = { Text("Documentación requerida") }, modifier = Modifier.fillMaxWidth()) }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateEvent(selectedCaseId, eventType, title, System.currentTimeMillis(), dateDisplay, timeDisplay, organ, room, participants, docs)
                        showCreateEvent = false
                    },
                    enabled = title.isNotBlank()
                ) { Text("Agendar") }
            },
            dismissButton = { OutlinedButton(onClick = { showCreateEvent = false }) { Text("Cancelar") } }
        )
    }

    rescheduleTarget?.let { ev ->
        var newDate by remember { mutableStateOf(ev.dateDisplay) }
        var newTime by remember { mutableStateOf(ev.timeDisplay) }
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { rescheduleTarget = null },
            title = { Text("Reprogramar preservando fecha original", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Evento: ${ev.title} (Actual: ${ev.dateDisplay} ${ev.timeDisplay})", fontSize = 12.sp)
                    OutlinedTextField(value = newDate, onValueChange = { newDate = it }, label = { Text("Nueva fecha (AAAA-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newTime, onValueChange = { newTime = it }, label = { Text("Nueva hora") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Motivo de reprogramación *") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRescheduleEvent(ev.id, System.currentTimeMillis(), newDate, newTime, reason)
                        rescheduleTarget = null
                    },
                    enabled = reason.isNotBlank()
                ) { Text("Registrar Reprogramación") }
            },
            dismissButton = { OutlinedButton(onClick = { rescheduleTarget = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun DeadlineCalculatorPanel(
    user: UserEntity,
    cases: List<LegalCaseEntity>,
    preview: DeadlineCalculationResult?,
    onPreview: (DeadlineCalculationInput) -> Unit,
    onConfirm: (String?, DeadlineCalculationInput) -> Unit
) {
    var fuero by remember { mutableStateOf(DeadlineEngine.supportedFueros.first()) }
    var procedureType by remember { mutableStateOf("Traslado / Contestación ordinaria") }
    var triggerAct by remember { mutableStateOf("Cédula de notificación electrónica") }
    var notifDate by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) }
    var termDaysStr by remember { mutableStateOf("6") }
    var isCommon by remember { mutableStateOf(false) }
    var excludeJanFair by remember { mutableStateOf(true) }
    var applyGrace9am by remember { mutableStateOf(false) }
    var verifiedRule by remember { mutableStateOf(false) }
    var lawyerConfirm by remember { mutableStateOf(user.fullName) }
    var selectedCaseId by remember { mutableStateOf(cases.firstOrNull()?.id) }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Motor Configurable de Plazos Procesales (§24)", style = MaterialTheme.typography.titleMedium)
            NavyLegalNoticeBanner(
                text = "Sin regla universal ni límite automático a las 18:00. Arts. 145-150 Ley 1337/88 y Ley 7663/2026 requieren cotejo humano antes de confirmar.",
                isWarning = true
            )
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DeadlineEngine.supportedFueros.forEach { f ->
                    FilterChip(selected = fuero == f, onClick = { fuero = f }, label = { Text(f, fontSize = 10.sp) })
                }
            }
            OutlinedTextField(value = procedureType, onValueChange = { procedureType = it }, label = { Text("Tipo de procedimiento / incidente") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = triggerAct, onValueChange = { triggerAct = it }, label = { Text("Acto que inicia el plazo") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = notifDate, onValueChange = { notifDate = it }, label = { Text("Fecha notificación (AAAA-MM-DD)") }, modifier = Modifier.weight(1f))
                OutlinedTextField(
                    value = termDaysStr,
                    onValueChange = { termDaysStr = it.filter(Char::isDigit) },
                    label = { Text("Días de plazo") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.6f)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = isCommon, onCheckedChange = { isCommon = it }); Text("Plazo común (última notificación)", fontSize = 12.sp) }
            Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = excludeJanFair, onCheckedChange = { excludeJanFair = it }); Text("Excluir Feria Judicial de enero (COJ Arts. 362-363, donde aplique)", fontSize = 12.sp) }
            Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = applyGrace9am, onCheckedChange = { applyGrace9am = it }); Text("Mostrar plazo de gracia 09:00 día siguiente (Art. 150 CPC — sujeto a cotejo)", fontSize = 12.sp) }
            Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = verifiedRule, onCheckedChange = { verifiedRule = it }); Text("He cotejado la norma y acordada aplicable al fuero", fontSize = 12.sp) }
            OutlinedTextField(value = lawyerConfirm, onValueChange = { lawyerConfirm = it }, label = { Text("Abogado que confirma el cálculo *") }, modifier = Modifier.fillMaxWidth())

            val input = DeadlineCalculationInput(
                fuero = fuero,
                procedureType = procedureType,
                triggerAct = triggerAct,
                notificationDateIso = notifDate,
                isCommonDeadline = isCommon,
                termDays = termDaysStr.toIntOrNull() ?: 1,
                excludeJudicialFairJan = excludeJanFair,
                applyGracePeriod9amCpc = applyGrace9am,
                verifiedNormativeRule = verifiedRule,
                confirmedByLawyer = lawyerConfirm
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onPreview(input) }, modifier = Modifier.weight(1f)) {
                    Text("Calcular Detalle", fontSize = 12.sp)
                }
                Button(
                    onClick = { onConfirm(selectedCaseId, input) },
                    enabled = RbacPolicy.canMutateFirmData(user) && lawyerConfirm.isNotBlank(),
                    modifier = Modifier.weight(1f).testTag("btn_confirm_deadline")
                ) {
                    Text("Confirmar y Guardar", fontSize = 12.sp)
                }
            }

            preview?.let { res ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Vencimiento calculado: ${res.dueDateIso}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(res.gracePeriodNote, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                        Text("Fuente: ${res.legalSourceAndVersion}", fontSize = 11.sp)
                        Text("Días excluidos: ${res.excludedDaysSummary}", fontSize = 10.sp)
                        Text("Detalle día por día:\n${res.dayByDayBreakdown}", fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun TareasModuleScreen(
    user: UserEntity,
    tasks: List<TaskEntity>,
    cases: List<LegalCaseEntity>,
    users: List<UserEntity>,
    onCreateTask: (caseId: String?, title: String, desc: String, assignee: UserEntity, dueMillis: Long, dueDisplay: String, priority: String) -> Unit,
    onUpdateTaskStatus: (taskId: String, newStatus: String, evidenceNote: String) -> Unit
) {
    var statusFilter by remember { mutableStateOf("Todas") }
    var showCreate by remember { mutableStateOf(false) }
    val canMutate = RbacPolicy.canMutateFirmData(user)

    val filtered = tasks.filter { statusFilter == "Todas" || it.status == statusFilter }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Tareas y Coordinación (${filtered.size})",
                subtitle = "Asignación a abogados y asistentes, supervisión, prioridades y evidencia de cumplimiento",
                action = if (canMutate) {
                    {
                        Button(onClick = { showCreate = true }, modifier = Modifier.testTag("btn_new_task")) {
                            androidx.compose.material3.Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Nueva Tarea", fontSize = 12.sp)
                        }
                    }
                } else null
            )
        }
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Todas", "Pendiente", "En Progreso", "Bloqueada", "Completada", "Vencida").forEach { s ->
                    FilterChip(selected = statusFilter == s, onClick = { statusFilter = s }, label = { Text(s, fontSize = 11.sp) })
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                NavyEmptyState(
                    icon = Icons.Default.Checklist,
                    title = "Sin tareas registradas",
                    description = "Las tareas iniciales se crean automáticamente al abrir un expediente o manualmente aquí."
                )
            }
        } else {
            items(filtered, key = { it.id }) { task ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            NavyStatusBadge(task.priority, if (task.priority == "Alta" || task.priority == "Crítica") "error" else "info")
                            NavyStatusBadge(task.status, if (task.status == "Completada") "success" else "warning")
                        }
                        Text(task.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        if (task.description.isNotBlank()) Text(task.description, fontSize = 12.sp)
                        Text("Asignado a: ${task.assigneeName} • Supervisor: ${task.supervisorName} • Vence: ${task.dueDateDisplay}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (canMutate && task.status != "Completada") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onUpdateTaskStatus(task.id, "En Progreso", "") }) { Text("En Progreso", fontSize = 10.sp) }
                                Button(onClick = { onUpdateTaskStatus(task.id, "Completada", "Cumplida por ${user.fullName}") }) { Text("Completar", fontSize = 10.sp) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var dueDisplay by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() + 3L * 86400_000L))) }
        var priority by remember { mutableStateOf("Media") }
        var assignee by remember { mutableStateOf(users.firstOrNull() ?: user) }
        var caseId by remember { mutableStateOf(cases.firstOrNull()?.id) }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Nueva Tarea Jurídica", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título de tarea *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Instrucciones / Alcance") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = dueDisplay, onValueChange = { dueDisplay = it }, label = { Text("Vencimiento (AAAA-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        users.forEach { u ->
                            FilterChip(selected = assignee.id == u.id, onClick = { assignee = u }, label = { Text(u.fullName.take(18), fontSize = 10.sp) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Baja", "Media", "Alta", "Crítica").forEach { p ->
                            FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p, fontSize = 10.sp) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateTask(caseId, title, desc, assignee, System.currentTimeMillis() + 3L * 86400_000L, dueDisplay, priority)
                        showCreate = false
                    },
                    enabled = title.isNotBlank()
                ) { Text("Asignar") }
            },
            dismissButton = { OutlinedButton(onClick = { showCreate = false }) { Text("Cancelar") } }
        )
    }
}

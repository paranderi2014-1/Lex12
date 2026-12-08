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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Notifications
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
import com.example.data.db.DocumentEntity
import com.example.data.db.DocumentVersionEntity
import com.example.data.db.LegalCaseEntity
import com.example.data.db.NotificationEntity
import com.example.data.db.UserEntity
import com.example.data.security.Permission
import com.example.data.security.RbacPolicy

val DOCUMENT_CATEGORIES = listOf(
    "Todas", "Demandas", "Contestaciones", "Recursos", "Escritos", "Contratos",
    "Poderes", "Dictámenes", "Resoluciones", "Sentencias", "Cédulas y notificaciones",
    "Informes", "Comprobantes", "Documentos del cliente", "Evidencias"
)

@Composable
fun GestionDocumentalScreen(
    user: UserEntity,
    documents: List<DocumentEntity>,
    cases: List<LegalCaseEntity>,
    selectedVersions: List<DocumentVersionEntity>,
    globalSearch: String,
    onSelectDocForVersions: (String?) -> Unit,
    onSaveDocumentVersion: (caseId: String, existingDocId: String?, title: String, category: String, content: String, reason: String, tags: String, ocr: Boolean, visibleToClient: Boolean) -> Unit,
    onRestoreVersion: (docId: String, versionNumber: Int) -> Unit,
    onConfirmOcrAndApprove: (docId: String, approve: Boolean) -> Unit,
    onCreateShareLink: (docId: String) -> Unit,
    onRevokeShareLink: (docId: String) -> Unit
) {
    var catFilter by remember { mutableStateOf("Todas") }
    var showCreateDoc by remember { mutableStateOf(false) }
    var activeVersionsDoc by remember { mutableStateOf<DocumentEntity?>(null) }

    val canUpload = RbacPolicy.hasPermission(user, Permission.DOC_UPLOAD) && RbacPolicy.canMutateFirmData(user)
    val canApprove = RbacPolicy.hasPermission(user, Permission.DOC_APPROVE) && RbacPolicy.canMutateFirmData(user)

    val filtered = remember(documents, catFilter, globalSearch) {
        val q = globalSearch.trim().lowercase()
        documents.filter { d ->
            val matchCat = catFilter == "Todas" || d.category == catFilter
            val matchQ = q.isEmpty() || d.title.lowercase().contains(q) || d.tags.lowercase().contains(q) || d.ocrExtractedText.lowercase().contains(q)
            matchCat && matchQ
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Gestión Documental (${filtered.size})",
                subtitle = "14 categorías jurídicas, versionado sin sobrescritura, cotejo OCR y enlaces privados revocables",
                action = if (canUpload && cases.isNotEmpty()) {
                    {
                        Button(onClick = { showCreateDoc = true }, modifier = Modifier.testTag("btn_new_document")) {
                            androidx.compose.material3.Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Nuevo Documento", fontSize = 12.sp)
                        }
                    }
                } else null
            )
        }

        item {
            NavyLegalNoticeBanner(
                text = "Firma electrónica / digital (§6.5): Capa técnica preparada. Ningún documento se marca como firmado jurídicamente sin validación de proveedor habilitado en Paraguay (pendiente de credenciales externas)."
            )
        }

        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DOCUMENT_CATEGORIES.forEach { c ->
                    FilterChip(selected = catFilter == c, onClick = { catFilter = c }, label = { Text(c, fontSize = 10.sp) })
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                NavyEmptyState(
                    icon = Icons.Default.FolderCopy,
                    title = "Repositorio documental vacío",
                    description = if (cases.isEmpty()) "Abra un expediente primero para almacenar y versionar documentos." else "Cargue un documento jurídico con versionado inalterable."
                )
            }
        } else {
            items(filtered, key = { it.id }) { doc ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            NavyStatusBadge("${doc.category} • v${doc.currentVersionNumber}", "info")
                            NavyStatusBadge(doc.status, if (doc.status == "Aprobado") "success" else "warning")
                        }
                        Text(doc.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Etiquetas: ${doc.tags.ifBlank { "Sin etiquetas" }} • Portal cliente: ${if (doc.visibleToClient) "Autorizado" else "Privado"}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Firma: ${doc.signatureType} — ${doc.signatureStatus}", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)

                        if (doc.ocrRequiresHumanCheck) {
                            NavyLegalNoticeBanner(
                                text = "OCR pendiente de cotejo humano (§6.4): Verifique números de expediente, artículos, fechas, montos, negaciones y plazos contra el original.",
                                isWarning = true
                            )
                        }
                        if (!doc.shareToken.isNullOrBlank()) {
                            Text(
                                text = if (doc.shareRevoked) "Enlace compartido REVOCADO" else "Token privado activo: ${doc.shareToken.take(14)}...",
                                fontSize = 11.sp,
                                color = if (doc.shareRevoked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                            )
                        }

                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                activeVersionsDoc = doc
                                onSelectDocForVersions(doc.id)
                            }) {
                                Text("Versiones (v${doc.currentVersionNumber})", fontSize = 11.sp)
                            }
                            if (doc.ocrRequiresHumanCheck && canUpload) {
                                Button(onClick = { onConfirmOcrAndApprove(doc.id, canApprove) }) {
                                    Text("Cotejar OCR", fontSize = 11.sp)
                                }
                            } else if (canApprove && doc.status != "Aprobado") {
                                Button(onClick = { onConfirmOcrAndApprove(doc.id, true) }) {
                                    Text("Aprobar", fontSize = 11.sp)
                                }
                            }
                            if (canUpload) {
                                if (doc.shareToken.isNullOrBlank() || doc.shareRevoked) {
                                    OutlinedButton(onClick = { onCreateShareLink(doc.id) }) { Text("Enlace Privado", fontSize = 11.sp) }
                                } else {
                                    OutlinedButton(onClick = { onRevokeShareLink(doc.id) }) { Text("Revocar Enlace", fontSize = 11.sp) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDoc && cases.isNotEmpty()) {
        var selectedCaseId by remember { mutableStateOf(cases.first().id) }
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Escritos") }
        var content by remember { mutableStateOf("") }
        var tags by remember { mutableStateOf("") }
        var ocrFlag by remember { mutableStateOf(false) }
        var visibleClient by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showCreateDoc = false },
            title = { Text("Cargar Documento Jurídico", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(modifier = Modifier.height(360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            cases.forEach { c -> FilterChip(selected = selectedCaseId == c.id, onClick = { selectedCaseId = c.id }, label = { Text(c.internalNumber, fontSize = 10.sp) }) }
                        }
                    }
                    item { OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título *") }, modifier = Modifier.fillMaxWidth()) }
                    item {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            DOCUMENT_CATEGORIES.drop(1).forEach { cat -> FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, fontSize = 10.sp) }) }
                        }
                    }
                    item { OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Texto / Contenido indexable *") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = tags, onValueChange = { tags = it }, label = { Text("Etiquetas") }, modifier = Modifier.fillMaxWidth()) }
                    item { Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = ocrFlag, onCheckedChange = { ocrFlag = it }); Text("Texto extraído por OCR (requiere cotejo humano)", fontSize = 11.sp) } }
                    item { Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = visibleClient, onCheckedChange = { visibleClient = it }); Text("Autorizar descarga en Portal del Cliente", fontSize = 11.sp) } }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveDocumentVersion(selectedCaseId, null, title, category, content, "Versión inicial", tags, ocrFlag, visibleClient)
                        showCreateDoc = false
                    },
                    enabled = title.isNotBlank() && content.isNotBlank()
                ) { Text("Guardar v1") }
            },
            dismissButton = { OutlinedButton(onClick = { showCreateDoc = false }) { Text("Cancelar") } }
        )
    }

    activeVersionsDoc?.let { doc ->
        var newContent by remember { mutableStateOf("") }
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { activeVersionsDoc = null; onSelectDocForVersions(null) },
            title = { Text("Historial de Versiones: ${doc.title}", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(modifier = Modifier.height(360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(selectedVersions, key = { it.id }) { ver ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Versión v${ver.versionNumber}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    if (canUpload && ver.versionNumber != doc.currentVersionNumber) {
                                        OutlinedButton(onClick = { onRestoreVersion(doc.id, ver.versionNumber) }) {
                                            Text("Restaurar", fontSize = 10.sp)
                                        }
                                    }
                                }
                                Text("Autor: ${ver.authorName} • Motivo: ${ver.changeReason}", fontSize = 11.sp)
                                Text("SHA-256: ${ver.sha256Hash.take(24)}...", fontSize = 10.sp)
                                Text(ver.contentOrRef.take(180), fontSize = 11.sp)
                            }
                        }
                    }
                    if (canUpload) {
                        item {
                            OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Motivo nueva versión") }, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(value = newContent, onValueChange = { newContent = it }, label = { Text("Nuevo contenido v${doc.currentVersionNumber + 1}") }, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    onSaveDocumentVersion(doc.caseId, doc.id, doc.title, doc.category, newContent, reason, doc.tags, false, doc.visibleToClient)
                                    newContent = ""; reason = ""
                                },
                                enabled = newContent.isNotBlank() && reason.isNotBlank()
                            ) { Text("Agregar Versión (sin sobrescribir)") }
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { activeVersionsDoc = null; onSelectDocForVersions(null) }) { Text("Cerrar") } }
        )
    }
}

@Composable
fun NotificacionesModuleScreen(
    notifications: List<NotificationEntity>,
    onMarkRead: (String) -> Unit
) {
    var catFilter by remember { mutableStateOf("Todas") }
    val filtered = notifications.filter { catFilter == "Todas" || it.category == catFilter }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Centro Único de Notificaciones (${filtered.size})",
                subtitle = "Alertas procesales, administrativas, de equipo y técnicas con trazabilidad de entrega"
            )
        }
        item {
            NavyLegalNoticeBanner(
                text = "Regla obligatoria (§7): Una notificación interna de la aplicación NO sustituye la verificación de una notificación judicial válida en el expediente o en el Portal del Poder Judicial.",
                isWarning = true
            )
        }
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Todas", "Procesal", "Administrativa", "Equipo", "Técnica").forEach { cat ->
                    FilterChip(selected = catFilter == cat, onClick = { catFilter = cat }, label = { Text(cat, fontSize = 11.sp) })
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                NavyEmptyState(
                    icon = Icons.Default.Notifications,
                    title = "Sin notificaciones registradas",
                    description = "Las alertas de apertura, asignaciones, vencimientos y auditoría aparecerán aquí."
                )
            }
        } else {
            items(filtered, key = { it.id }) { n ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                NavyStatusBadge(n.category, "info")
                                NavyStatusBadge(n.deliveryStatus, if (n.isRead) "success" else "warning")
                            }
                            Text(n.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(n.message, fontSize = 12.sp)
                            Text("Canal: ${n.channel} • Prioridad: ${n.priority}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (!n.isRead) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(onClick = { onMarkRead(n.id) }) { Text("Leída", fontSize = 11.sp) }
                        }
                    }
                }
            }
        }
    }
}

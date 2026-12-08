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
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.ActuationEntity
import com.example.data.db.ClientPortalMessageEntity
import com.example.data.db.DocumentEntity
import com.example.data.db.InternalCommentEntity
import com.example.data.db.LegalCaseEntity
import com.example.data.db.UserEntity
import com.example.data.security.RbacPolicy
import com.example.data.security.RoleType

@Composable
fun ColaboracionInternaScreen(
    user: UserEntity,
    cases: List<LegalCaseEntity>,
    selectedCaseId: String?,
    internalComments: List<InternalCommentEntity>,
    onSelectCase: (String) -> Unit,
    onAddInternalComment: (caseId: String, category: String, message: String) -> Unit
) {
    if (RbacPolicy.roleOf(user) == RoleType.CLIENTE) {
        NavyLegalNoticeBanner("Acceso denegado: Colaboración Interna es exclusiva para el equipo del estudio.", isWarning = true)
        return
    }
    var currentCaseId by remember(selectedCaseId, cases) { mutableStateOf(selectedCaseId ?: cases.firstOrNull()?.id) }
    LaunchedEffect(currentCaseId) {
        currentCaseId?.let { onSelectCase(it) }
    }

    var category by remember { mutableStateOf("Nota Privada") }
    var msgText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Colaboración Interna",
                subtitle = "Notas privadas, observaciones jurídicas y chat interno por expediente (aislado del Portal del Cliente)"
            )
        }
        item {
            NavyLegalNoticeBanner("Confidencial (§8): Ninguna nota ni conversación interna se expone al Portal del Cliente.")
        }
        if (cases.isEmpty()) {
            item {
                NavyEmptyState(
                    icon = Icons.Default.Forum,
                    title = "Sin expedientes asignados",
                    description = "Abra o reciba asignación en un expediente para iniciar observaciones y chat interno del equipo."
                )
            }
        } else {
            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    cases.forEach { c ->
                        FilterChip(selected = currentCaseId == c.id, onClick = { currentCaseId = c.id }, label = { Text("${c.internalNumber}", fontSize = 11.sp) })
                    }
                }
            }
            if (RbacPolicy.canMutateFirmData(user) && currentCaseId != null) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Nota Privada", "Observación Jurídica", "Chat Interno").forEach { cat ->
                                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, fontSize = 10.sp) })
                                }
                            }
                            OutlinedTextField(value = msgText, onValueChange = { msgText = it }, label = { Text("Mensaje interno del equipo...") }, modifier = Modifier.fillMaxWidth().testTag("input_internal_comment"))
                            Button(
                                onClick = {
                                    currentCaseId?.let { onAddInternalComment(it, category, msgText) }
                                    msgText = ""
                                },
                                enabled = msgText.isNotBlank(),
                                modifier = Modifier.testTag("btn_send_internal_comment")
                            ) { Text("Publicar en Canal Interno") }
                        }
                    }
                }
            }
            items(internalComments, key = { it.id }) { cmt ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(cmt.authorName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            NavyStatusBadge(cmt.category, "info")
                        }
                        Text(cmt.message, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun PortalClienteScreen(
    user: UserEntity,
    cases: List<LegalCaseEntity>,
    documents: List<DocumentEntity>,
    actuations: List<ActuationEntity>,
    messages: List<ClientPortalMessageEntity>,
    onSelectCase: (String) -> Unit,
    onUploadClientDoc: (caseId: String, title: String, content: String) -> Unit,
    onSendClientMessage: (clientId: String, caseId: String, message: String) -> Unit
) {
    val isClientRole = RbacPolicy.roleOf(user) == RoleType.CLIENTE
    val clientId = user.linkedClientId
    var selectedCase by remember(cases) { mutableStateOf(cases.firstOrNull()) }
    LaunchedEffect(selectedCase?.id) {
        selectedCase?.id?.let { onSelectCase(it) }
    }

    var queryMsg by remember { mutableStateOf("") }
    var docTitle by remember { mutableStateOf("") }
    var docDesc by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Portal del Cliente",
                subtitle = "Espacio aislado: únicamente expedientes propios, actuaciones autorizadas y documentos compartidos"
            )
        }
        item {
            NavyLegalNoticeBanner(
                text = "Seguridad Portal (§10): Sin acceso a notas internas, estrategia reservada, finanzas no autorizadas ni expedientes de terceros. Firma electrónica externa pendiente de integración habilitada en Paraguay."
            )
        }
        if (cases.isEmpty()) {
            item {
                NavyEmptyState(
                    icon = Icons.Default.PersonPin,
                    title = "Sin expedientes habilitados en su Portal",
                    description = if (isClientRole) {
                        "No existen asuntos vinculados a su cuenta ($clientId) o habilitados actualmente."
                    } else {
                        "Vista previa del Portal del Cliente. Vincule un usuario Cliente a un expediente autorizado para operar este portal."
                    }
                )
            }
        } else {
            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    cases.forEach { c ->
                        FilterChip(selected = selectedCase?.id == c.id, onClick = { selectedCase = c }, label = { Text("${c.internalNumber}: ${c.titleCaratula.take(24)}", fontSize = 11.sp) })
                    }
                }
            }

            selectedCase?.let { sc ->
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                NavyStatusBadge(sc.internalNumber, "info")
                                NavyStatusBadge(sc.status, "success")
                            }
                            Text(sc.titleCaratula, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Materia: ${sc.matter} • Última actuación: ${sc.lastActuationDate}", fontSize = 12.sp)
                            Text("Responsable asignado: ${sc.leadLawyerName}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                item { Text("Actuaciones expresamente autorizadas (${actuations.size})", style = MaterialTheme.typography.titleSmall) }
                items(actuations, key = { it.id }) { a ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${a.type}: ${a.title} (${a.factDate})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(a.description, fontSize = 12.sp)
                        }
                    }
                }

                val sharedDocs = documents.filter { it.caseId == sc.id && it.visibleToClient }
                item { Text("Documentos autorizados (${sharedDocs.size})", style = MaterialTheme.typography.titleSmall) }
                items(sharedDocs, key = { it.id }) { d ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${d.title} (v${d.currentVersionNumber})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("${d.category} • ${d.signatureStatus}", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }

                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Enviar Consulta al Estudio", style = MaterialTheme.typography.titleSmall)
                            OutlinedTextField(value = queryMsg, onValueChange = { queryMsg = it }, label = { Text("Escriba su consulta sobre este expediente...") }, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    onSendClientMessage(sc.clientId, sc.id, queryMsg)
                                    queryMsg = ""
                                },
                                enabled = queryMsg.isNotBlank()
                            ) { Text("Enviar Consulta") }
                        }
                    }
                }

                if (!isClientRole || clientId == sc.clientId) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Cargar Archivo / Antecedente del Cliente", style = MaterialTheme.typography.titleSmall)
                                OutlinedTextField(value = docTitle, onValueChange = { docTitle = it }, label = { Text("Nombre del documento") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = docDesc, onValueChange = { docDesc = it }, label = { Text("Detalle o referencia del comprobante/archivo") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        onUploadClientDoc(sc.id, docTitle, docDesc)
                                        docTitle = ""; docDesc = ""
                                    },
                                    enabled = docTitle.isNotBlank() && docDesc.isNotBlank()
                                ) { Text("Subir al Expediente") }
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { m ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("${m.senderName} (${if (m.isFromClient) "Cliente" else "Estudio"})", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text(m.message, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

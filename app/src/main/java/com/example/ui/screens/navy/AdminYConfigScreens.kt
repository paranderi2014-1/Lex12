package com.example.ui.screens.navy

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.AuditLogEntity
import com.example.data.db.OrganizationEntity
import com.example.data.db.UserEntity
import com.example.data.legal.LegalRepository
import com.example.data.security.Permission
import com.example.data.security.RbacPolicy
import com.example.data.security.RoleType
import com.example.ui.theme.ExecutiveError
import com.example.ui.theme.ExecutiveSuccess
import com.example.ui.theme.ExecutiveWarning
import com.example.ui.theme.NavyExecutivePrimary
import com.example.ui.theme.PremiumBlueAccent
import com.example.ui.theme.PureWhite
import com.example.viewmodel.NavyExecutiveViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ============================================================================
// MÓDULO 12: ADMINISTRACIÓN, RBAC, AUDITORÍA INMUTABLE Y CONECTORES PENDIENTES
// ============================================================================

@Composable
fun AdministracionSeguridadScreen(
    currentUser: UserEntity,
    users: List<UserEntity>,
    auditLogs: List<AuditLogEntity>,
    lastBackupJson: String?,
    organization: OrganizationEntity?,
    navyViewModel: NavyExecutiveViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Usuarios y Roles",
        "Matriz RBAC (§14)",
        "Auditoría Inmutable",
        "Respaldo JSON",
        "Conectores Externos"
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
                    modifier = Modifier.testTag("tab_admin_$idx"),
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
            0 -> UsersAndRolesTab(currentUser, users, navyViewModel)
            1 -> RbacMatrixTab()
            2 -> ImmutableAuditTab(currentUser, auditLogs)
            3 -> BackupTab(currentUser, organization, lastBackupJson, navyViewModel)
            4 -> PendingExternalConnectorsTab()
        }
    }
}

@Composable
private fun UsersAndRolesTab(
    currentUser: UserEntity,
    users: List<UserEntity>,
    navyViewModel: NavyExecutiveViewModel
) {
    val canManageUsers = RbacPolicy.hasPermission(currentUser, Permission.ADMIN_USERS)
    var showUpsertDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Control de Usuarios y Roles RBAC",
                subtitle = "8 roles oficiales con principio de mínimo privilegio",
                action = {
                    if (canManageUsers) {
                        Button(
                            onClick = { showUpsertDialog = true },
                            modifier = Modifier.testTag("btn_new_rbac_user")
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Usuario / Rol")
                        }
                    }
                }
            )
        }
        if (!canManageUsers) {
            item {
                NavyLegalNoticeBanner(
                    text = "Modo consulta: la creación o modificación de roles está reservada para el Socio Director con reautenticación.",
                    isWarning = false
                )
            }
        }
        items(users, key = { it.id }) { u ->
            val role = RbacPolicy.roleOf(u)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.fullName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${u.email} • Área: ${u.departmentArea}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        NavyStatusBadge(role.displayName, if (u.isActive) "info" else "error")
                    }
                    Text(role.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (role.requiresEnhancedAuth) {
                        Text("Requiere reautenticación reforzada para cambios críticos (§13)", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }

    if (showUpsertDialog) {
        var fullName by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var area by remember { mutableStateOf("Civil y Comercial") }
        var selectedRole by remember { mutableStateOf(RoleType.ABOGADO_ASOCIADO) }
        var reauthPass by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showUpsertDialog = false },
            title = { Text("Crear / Actualizar Usuario RBAC") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Nombre completo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo corporativo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña usuario (min. 6)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Área / Departamento") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Seleccionar Rol:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RoleType.entries.forEach { role ->
                            FilterChip(selected = selectedRole == role, onClick = { selectedRole = role }, label = { Text(role.displayName, fontSize = 10.sp) })
                        }
                    }
                    OutlinedTextField(
                        value = reauthPass,
                        onValueChange = { reauthPass = it },
                        label = { Text("Reautenticación Director (contraseña actual)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        navyViewModel.upsertUserRole(fullName, email, password, selectedRole, area, null, reauthPass)
                        showUpsertDialog = false
                    },
                    enabled = fullName.isNotBlank() && email.contains("@") && password.length >= 6 && reauthPass.isNotBlank()
                ) { Text("Guardar con Auditoría") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showUpsertDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun RbacMatrixTab() {
    val roles = RoleType.entries
    val keyPermissions = listOf(
        Permission.CASE_VIEW_ALL to "Ver todos los expedientes",
        Permission.CASE_CREATE to "Abrir expedientes",
        Permission.CASE_VIEW_STRATEGY to "Ver estrategia reservada",
        Permission.CASE_CLOSE to "Cerrar / Archivar expedientes",
        Permission.FINANCE_VIEW_GLOBAL to "Finanzas globales",
        Permission.FINANCE_MANAGE to "Gestionar facturación/pagos",
        Permission.DOC_APPROVE to "Aprobar / Cotejar documentos",
        Permission.DOC_SHARE_REVOKE to "Generar/Revocar enlaces",
        Permission.COLLAB_INTERNAL to "Colaboración interna",
        Permission.ADMIN_USERS to "Administrar usuarios/roles",
        Permission.AUDIT_VIEW to "Consultar AuditLog",
        Permission.CORPUS_VALIDATE to "Validar vigencia corpus",
        Permission.CLIENT_PORTAL_ONLY to "Aislado a Portal Cliente"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Matriz Oficial de Permisos (§14)",
                subtitle = "Verificación efectiva en capa repositorio + UI"
            )
        }
        items(roles, key = { it.code }) { role ->
            val dummyUser = UserEntity(
                id = "matrix",
                orgId = "org",
                fullName = role.displayName,
                email = "",
                passwordHash = "",
                roleCode = role.code,
                departmentArea = ""
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(role.displayName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    keyPermissions.forEach { (perm, label) ->
                        val allowed = RbacPolicy.hasPermission(dummyUser, perm)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(label, fontSize = 11.sp)
                            Text(
                                text = if (allowed) "PERMITIDO" else "DENEGADO",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (allowed) ExecutiveSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImmutableAuditTab(
    currentUser: UserEntity,
    auditLogs: List<AuditLogEntity>
) {
    if (!RbacPolicy.hasPermission(currentUser, Permission.AUDIT_VIEW)) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            NavyEmptyState(
                icon = Icons.Default.Lock,
                title = "Auditoría Inmutable Restringida",
                description = "Solo Socio Director, Socio de Área o Auditor Externo autorizado pueden consultar el registro de trazabilidad."
            )
        }
        return
    }

    var filterResult by remember { mutableStateOf("Todos") }
    val filtered = remember(auditLogs, filterResult) {
        if (filterResult == "Todos") auditLogs else auditLogs.filter { it.result == filterResult }
    }
    val fmt = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Registro Inmutable de Auditoría",
                subtitle = "Solo inserción y lectura: login, accesos denegados, cambios RBAC, cierres y enlaces"
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Todos", "PERMITIDO", "DENEGADO", "ERROR").forEach { res ->
                    FilterChip(selected = filterResult == res, onClick = { filterResult = res }, label = { Text(res, fontSize = 11.sp) })
                }
            }
        }
        items(filtered, key = { it.id }) { log ->
            val tone = when (log.result) {
                "PERMITIDO" -> "success"
                "DENEGADO" -> "error"
                else -> "warning"
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${log.operation} • ${log.entityType}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        NavyStatusBadge(log.result, tone)
                    }
                    Text("${log.userName} (${log.userRole}) • ${fmt.format(Date(log.timestamp))}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (log.details.isNotBlank()) {
                        Text(log.details, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun BackupTab(
    currentUser: UserEntity,
    organization: OrganizationEntity?,
    lastBackupJson: String?,
    navyViewModel: NavyExecutiveViewModel
) {
    val context = LocalContext.current
    val canBackup = RbacPolicy.hasPermission(currentUser, Permission.ADMIN_BACKUP)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Respaldo y Retención",
                subtitle = "Exportación íntegra del esquema local Room con trazabilidad"
            )
        }
        if (!canBackup) {
            item {
                NavyEmptyState(
                    icon = Icons.Default.Lock,
                    title = "Permiso requerido",
                    description = "Solo el Socio Director puede generar respaldos completos de la firma."
                )
            }
        } else {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Política de retención configurada: ${organization?.retentionDays ?: 1825} días", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("Cifrado en tránsito/nube requiere infraestructura externa; localmente los datos persisten en Room y se exportan en formato JSON auditable.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(
                            onClick = { navyViewModel.generateBackupExport() },
                            modifier = Modifier.fillMaxWidth().testTag("btn_generate_backup")
                        ) {
                            Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Generar Respaldo JSON Ahora")
                        }
                    }
                }
            }
            lastBackupJson?.let { json ->
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Respaldo Generado", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                IconButton(onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("NAVY_BACKUP", json))
                                    Toast.makeText(context, "JSON copiado", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copiar respaldo")
                                }
                            }
                            Text(json.take(2200) + if (json.length > 2200) "\n... (${json.length} caracteres)" else "", fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PendingExternalConnectorsTab() {
    val pending = remember {
        listOf(
            "Correo Electrónico (SMTP / IMAP Corporativo)" to "Requiere host SMTP/IMAP, puerto TLS y credenciales OAuth2/App Password en backend.",
            "Notificaciones Push y Cron Automático" to "Requiere Firebase Cloud Messaging server key + worker programado en servidor para alertas fuera de la app.",
            "WhatsApp Business API" to "Requiere cuenta Meta Business verificada, WABA ID, token permanente y plantilla aprobada.",
            "Sincronización Google Calendar / Microsoft 365" to "Requiere Client ID OAuth2 de Google Workspace o Azure AD configurado para calendarios.",
            "Firma Electrónica Cualificada Paraguay (Ley 4017/2010 y 6822/2021)" to "Requiere integración con prestador de servicios de certificación acreditado por MIC/MITIC y PIN/certificado del titular.",
            "Consulta Autenticada Portal CSJ / SILpy Backend" to "Requiere credenciales profesionales CSJ/Judisoft y servicio autorizado; en esta app solo hay verificación HTTP pública y catálogo de demostración local.",
            "Sincronización Cloud Multi-Tenant" to "Requiere proyecto Cloud/Firestore con reglas multi-inquilino y autenticación federada (la persistencia actual es local Room en el dispositivo)."
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Conectores Externos (Estado Real)",
                subtitle = "Regla de honestidad: ninguna integración externa se simula como operativa"
            )
        }
        items(pending) { (name, requirement) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.CloudOff, contentDescription = null, tint = ExecutiveWarning, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            NavyStatusBadge("Pendiente credenciales", "warning")
                        }
                        Text(requirement, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

// ============================================================================
// MÓDULO 13: CONFIGURACIÓN, TEMA CLARO/OSCURO Y PRIVACIDAD LEY 7593/2025
// ============================================================================

@Composable
fun ConfiguracionScreen(
    currentUser: UserEntity,
    organization: OrganizationEntity?,
    isDarkTheme: Boolean,
    navyViewModel: NavyExecutiveViewModel,
    modifier: Modifier = Modifier
) {
    val canEditOrg = RbacPolicy.hasPermission(currentUser, Permission.ADMIN_USERS)
    var orgName by remember(organization) { mutableStateOf(organization?.name ?: "Estudio Jurídico Navy Executive — Paraguay") }
    var orgRuc by remember(organization) { mutableStateOf(organization?.ruc ?: "80098765-4") }
    var prefix by remember(organization) { mutableStateOf(organization?.internalCasePrefix ?: "NE-PY") }
    var retentionInput by remember(organization) { mutableStateOf((organization?.retentionDays ?: 1825).toString()) }

    var privacyInput by remember {
        mutableStateOf("El accionante Carlos Benítez, con C.I. 4.123.456 y RUC 80012345-6, promovió demanda contra Estancia del Norte S.A.")
    }
    var privacyOutput by remember { mutableStateOf("") }
    var privacyTokens by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NavySectionHeader(
                title = "Configuración Corporativa y Privacidad",
                subtitle = "Identidad NAVY EXECUTIVE, parámetros de estudio y protección de datos"
            )
        }

        // Modo Claro / Oscuro + Paleta Oficial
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
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Brightness4, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Apariencia Corporativa (Claro / Oscuro)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(
                                    if (isDarkTheme) "Modo Oscuro activo (#0B1F3A + #4D8EFF)" else "Modo Claro activo (#FFFFFF + #0B1F3A + #4D8EFF)",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isDarkTheme,
                            onCheckedChange = { navyViewModel.setDarkTheme(it) },
                            modifier = Modifier.testTag("switch_dark_theme")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PaletteChip("#0B1F3A Navy", NavyExecutivePrimary, PureWhite)
                        PaletteChip("#4D8EFF Blue", PremiumBlueAccent, PureWhite)
                        PaletteChip("#FFFFFF Blanco", PureWhite, NavyExecutivePrimary)
                    }
                }
            }
        }

        // Organización y Feria Judicial
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Datos del Estudio y Reglas Procesales", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    OutlinedTextField(value = orgName, onValueChange = { orgName = it }, enabled = canEditOrg, label = { Text("Nombre del Estudio") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = orgRuc, onValueChange = { orgRuc = it }, enabled = canEditOrg, label = { Text("RUC") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = prefix, onValueChange = { prefix = it }, enabled = canEditOrg, label = { Text("Prefijo Exp.") }, singleLine = true, modifier = Modifier.weight(0.8f))
                    }
                    OutlinedTextField(value = retentionInput, onValueChange = { retentionInput = it.filter(Char::isDigit) }, enabled = canEditOrg, label = { Text("Retención documental (días)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text(
                        "Feria Judicial Paraguay (COJ Arts. 362-363): ${organization?.judicialFairStartMmDd ?: "01-01"} al ${organization?.judicialFairEndMmDd ?: "01-31"} | Gracia Art. 150 CPC: 09:00 hs.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (canEditOrg) {
                        Button(
                            onClick = {
                                navyViewModel.updateOrganizationSettings(
                                    orgName,
                                    orgRuc,
                                    prefix,
                                    retentionInput.toIntOrNull() ?: 1825
                                )
                            },
                            modifier = Modifier.fillMaxWidth().testTag("btn_save_org_settings")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Guardar Parámetros del Estudio")
                        }
                    }
                }
            }
        }

        // Privacidad Ley 7593/2025
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PrivacyTip, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(8.dp))
                        Text("Anonimización Local (Ley 7593/2025)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    OutlinedTextField(
                        value = privacyInput,
                        onValueChange = { privacyInput = it },
                        label = { Text("Texto jurídico con datos personales") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val (anon, map) = LegalRepository.anonymizeLegalText(privacyInput)
                            privacyOutput = anon
                            privacyTokens = map
                        },
                        modifier = Modifier.fillMaxWidth().testTag("btn_run_anonymizer")
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Anonimizar Localmente")
                    }
                    if (privacyOutput.isNotBlank()) {
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(privacyOutput, fontSize = 12.sp)
                                if (privacyTokens.isNotEmpty()) {
                                    Text("Tokens generados: ${privacyTokens.keys.joinToString(", ")}", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Escenario de evaluación bajo demanda explícita (§28 Honestidad)
        if (RbacPolicy.canMutateFirmData(currentUser)) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Datos de Evaluación (Opcional)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Por defecto la app inicia limpia sin expedientes ficticios. Si deseás probar todas las pantallas con un entorno de evaluación, podés cargarlo explícitamente aquí.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedButton(
                            onClick = { navyViewModel.loadSampleWorkspace() },
                            modifier = Modifier.fillMaxWidth().testTag("btn_load_eval_workspace")
                        ) {
                            Icon(Icons.Default.Science, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Cargar Escenario de Evaluación en Room")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaletteChip(label: String, bg: androidx.compose.ui.graphics.Color, fg: androidx.compose.ui.graphics.Color) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = fg)
        }
    }
}

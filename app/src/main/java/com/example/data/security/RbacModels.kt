package com.example.data.security

import com.example.data.db.CaseTeamEntity
import com.example.data.db.LegalCaseEntity
import com.example.data.db.UserEntity
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

/**
 * 13 módulos de navegación principal (Parte I §2)
 */
enum class NavyModule(
    val routeKey: String,
    val title: String,
    val shortTitle: String
) {
    DASHBOARD("dashboard", "Dashboard Procesal", "Dashboard"),
    EXPEDIENTES("expedientes", "Expedientes", "Expedientes"),
    CLIENTES("clientes", "Clientes", "Clientes"),
    AGENDA("agenda", "Agenda Jurídica", "Agenda"),
    TAREAS("tareas", "Tareas", "Tareas"),
    DOCUMENTOS("documentos", "Gestión Documental", "Documentos"),
    NOTIFICACIONES("notificaciones", "Notificaciones", "Alertas"),
    COLABORACION("colaboracion", "Colaboración Interna", "Equipo"),
    REPORTES("reportes", "Reportes e Inteligencia Jurídica", "Reportes"),
    PORTAL_CLIENTE("portal_cliente", "Portal del Cliente", "Portal Cliente"),
    AUTOMATIZACION("automatizacion", "Automatización Procesal", "Automatización"),
    ADMINISTRACION("administracion", "Administración y Seguridad", "Seguridad"),
    CONFIGURACION("configuracion", "Configuración", "Configuración")
}

/**
 * 8 roles oficiales del modelo RBAC (Parte III §13)
 */
enum class RoleType(
    val code: String,
    val displayName: String,
    val description: String,
    val requiresEnhancedAuth: Boolean = false
) {
    SOCIO_DIRECTOR(
        code = "SOCIO_DIRECTOR",
        displayName = "Socio Director",
        description = "Supervisión estratégica, control financiero global, gestión de usuarios, roles y auditoría.",
        requiresEnhancedAuth = true
    ),
    SOCIO_AREA(
        code = "SOCIO_AREA",
        displayName = "Socio de Área",
        description = "Supervisión de su práctica, expedientes del área, aprobación de documentos y reportes departamentales.",
        requiresEnhancedAuth = true
    ),
    ABOGADO_SENIOR(
        code = "ABOGADO_SENIOR",
        displayName = "Abogado Senior",
        description = "Gestión de casos complejos asignados, actuaciones, audiencias, delegación y validación técnica."
    ),
    ABOGADO_ASOCIADO(
        code = "ABOGADO_ASOCIADO",
        displayName = "Abogado Asociado",
        description = "Gestión operativa de expedientes asignados, actuaciones, escritos y audiencias sin cierres definitivos."
    ),
    ASISTENTE_JURIDICO(
        code = "ASISTENTE_JURIDICO",
        displayName = "Asistente Jurídico",
        description = "Soporte documental y procesal, vencimientos y agenda sin estrategia reservada ni finanzas."
    ),
    ASISTENTE_ADMINISTRATIVO(
        code = "ASISTENTE_ADMINISTRATIVO",
        displayName = "Asistente Administrativo",
        description = "Facturación, pagos, comprobantes y datos administrativos sin editar actuaciones jurídicas."
    ),
    CLIENTE(
        code = "CLIENTE",
        displayName = "Cliente",
        description = "Acceso exclusivo al Portal del Cliente para sus propios expedientes y documentos autorizados."
    ),
    AUDITOR_EXTERNO(
        code = "AUDITOR_EXTERNO",
        displayName = "Auditor Externo",
        description = "Acceso temporal de solo lectura al alcance de auditoría asignado, trazabilidad y reportes regulatorios."
    );

    companion object {
        fun fromCode(code: String): RoleType =
            entries.firstOrNull { it.code == code } ?: CLIENTE
    }
}

/**
 * Permisos granulares del sistema (Matriz inicial §14)
 */
enum class Permission {
    CASE_VIEW_ALL,
    CASE_VIEW_AREA,
    CASE_VIEW_ASSIGNED,
    CASE_CREATE,
    CASE_EDIT_PROC,
    CASE_VIEW_STRATEGY,
    CASE_EDIT_STRATEGY,
    CASE_CLOSE,
    CASE_ARCHIVE,
    ACTUACION_CREATE,
    ACTUACION_CREATE_LIMITED,
    FINANCE_VIEW_GLOBAL,
    FINANCE_VIEW_CASE,
    FINANCE_MANAGE,
    CLIENT_VIEW,
    CLIENT_VIEW_ADMIN,
    CLIENT_MANAGE,
    DOC_VIEW,
    DOC_UPLOAD,
    DOC_APPROVE,
    DOC_SHARE_REVOKE,
    EVIDENCE_MANAGE,
    AGENDA_MANAGE,
    TASK_MANAGE,
    COLLAB_INTERNAL,
    REPORT_OPERATIONAL,
    REPORT_EXECUTIVE,
    ADMIN_USERS,
    ADMIN_ROLES,
    ADMIN_BACKUP,
    AUDIT_VIEW,
    CORPUS_VIEW,
    CORPUS_VALIDATE,
    AI_ASSISTANT_USE,
    CLIENT_PORTAL_ONLY
}

object RbacPolicy {

    private val rolePermissions: Map<RoleType, Set<Permission>> = mapOf(
        RoleType.SOCIO_DIRECTOR to Permission.entries.toSet() - Permission.CLIENT_PORTAL_ONLY,
        RoleType.SOCIO_AREA to setOf(
            Permission.CASE_VIEW_AREA,
            Permission.CASE_VIEW_ASSIGNED,
            Permission.CASE_CREATE,
            Permission.CASE_EDIT_PROC,
            Permission.CASE_VIEW_STRATEGY,
            Permission.CASE_EDIT_STRATEGY,
            Permission.CASE_CLOSE,
            Permission.CASE_ARCHIVE,
            Permission.ACTUACION_CREATE,
            Permission.FINANCE_VIEW_CASE,
            Permission.CLIENT_VIEW,
            Permission.CLIENT_MANAGE,
            Permission.DOC_VIEW,
            Permission.DOC_UPLOAD,
            Permission.DOC_APPROVE,
            Permission.DOC_SHARE_REVOKE,
            Permission.EVIDENCE_MANAGE,
            Permission.AGENDA_MANAGE,
            Permission.TASK_MANAGE,
            Permission.COLLAB_INTERNAL,
            Permission.REPORT_OPERATIONAL,
            Permission.REPORT_EXECUTIVE,
            Permission.AUDIT_VIEW,
            Permission.CORPUS_VIEW,
            Permission.CORPUS_VALIDATE,
            Permission.AI_ASSISTANT_USE
        ),
        RoleType.ABOGADO_SENIOR to setOf(
            Permission.CASE_VIEW_ASSIGNED,
            Permission.CASE_CREATE,
            Permission.CASE_EDIT_PROC,
            Permission.CASE_VIEW_STRATEGY,
            Permission.CASE_EDIT_STRATEGY,
            Permission.ACTUACION_CREATE,
            Permission.CLIENT_VIEW,
            Permission.CLIENT_MANAGE,
            Permission.DOC_VIEW,
            Permission.DOC_UPLOAD,
            Permission.DOC_APPROVE,
            Permission.DOC_SHARE_REVOKE,
            Permission.EVIDENCE_MANAGE,
            Permission.AGENDA_MANAGE,
            Permission.TASK_MANAGE,
            Permission.COLLAB_INTERNAL,
            Permission.REPORT_OPERATIONAL,
            Permission.CORPUS_VIEW,
            Permission.CORPUS_VALIDATE,
            Permission.AI_ASSISTANT_USE
        ),
        RoleType.ABOGADO_ASOCIADO to setOf(
            Permission.CASE_VIEW_ASSIGNED,
            Permission.CASE_CREATE,
            Permission.CASE_EDIT_PROC,
            Permission.ACTUACION_CREATE,
            Permission.CLIENT_VIEW,
            Permission.DOC_VIEW,
            Permission.DOC_UPLOAD,
            Permission.EVIDENCE_MANAGE,
            Permission.AGENDA_MANAGE,
            Permission.TASK_MANAGE,
            Permission.COLLAB_INTERNAL,
            Permission.REPORT_OPERATIONAL,
            Permission.CORPUS_VIEW,
            Permission.AI_ASSISTANT_USE
        ),
        RoleType.ASISTENTE_JURIDICO to setOf(
            Permission.CASE_VIEW_ASSIGNED,
            Permission.ACTUACION_CREATE_LIMITED,
            Permission.CLIENT_VIEW,
            Permission.DOC_VIEW,
            Permission.DOC_UPLOAD,
            Permission.EVIDENCE_MANAGE,
            Permission.AGENDA_MANAGE,
            Permission.TASK_MANAGE,
            Permission.COLLAB_INTERNAL,
            Permission.CORPUS_VIEW,
            Permission.AI_ASSISTANT_USE
        ),
        RoleType.ASISTENTE_ADMINISTRATIVO to setOf(
            Permission.CLIENT_VIEW_ADMIN,
            Permission.CLIENT_MANAGE,
            Permission.FINANCE_VIEW_CASE,
            Permission.FINANCE_MANAGE,
            Permission.DOC_VIEW,
            Permission.DOC_UPLOAD,
            Permission.AGENDA_MANAGE,
            Permission.REPORT_OPERATIONAL
        ),
        RoleType.CLIENTE to setOf(
            Permission.CLIENT_PORTAL_ONLY,
            Permission.DOC_VIEW
        ),
        RoleType.AUDITOR_EXTERNO to setOf(
            Permission.CASE_VIEW_ASSIGNED,
            Permission.REPORT_OPERATIONAL,
            Permission.AUDIT_VIEW,
            Permission.DOC_VIEW,
            Permission.CORPUS_VIEW
        )
    )

    fun roleOf(user: UserEntity): RoleType = RoleType.fromCode(user.roleCode)

    fun hasPermission(user: UserEntity, permission: Permission): Boolean {
        if (!user.isActive) return false
        val base = rolePermissions[roleOf(user)].orEmpty()
        return permission in base
    }

    fun canMutateFirmData(user: UserEntity): Boolean {
        val role = roleOf(user)
        return user.isActive && role != RoleType.AUDITOR_EXTERNO && role != RoleType.CLIENTE
    }

    fun canAccessCase(
        user: UserEntity,
        legalCase: LegalCaseEntity,
        userCaseMemberships: List<CaseTeamEntity>
    ): Boolean {
        if (!user.isActive || user.orgId != legalCase.orgId) return false
        val role = roleOf(user)
        val membership = userCaseMemberships.firstOrNull {
            it.caseId == legalCase.id && it.userId == user.id && it.assignmentStatus != "Rechazada"
        }
        return when (role) {
            RoleType.SOCIO_DIRECTOR -> true
            RoleType.SOCIO_AREA -> legalCase.areaDepartment.equals(user.departmentArea, ignoreCase = true) || membership != null
            RoleType.ABOGADO_SENIOR, RoleType.ABOGADO_ASOCIADO, RoleType.ASISTENTE_JURIDICO ->
                membership != null || legalCase.leadLawyerId == user.id
            RoleType.ASISTENTE_ADMINISTRATIVO -> membership != null || legalCase.status != "Prospecto"
            RoleType.CLIENTE -> user.linkedClientId != null && legalCase.clientId == user.linkedClientId
            RoleType.AUDITOR_EXTERNO -> membership != null
        }
    }

    fun canViewCaseStrategy(
        user: UserEntity,
        legalCase: LegalCaseEntity,
        membership: CaseTeamEntity?
    ): Boolean {
        if (!user.isActive || user.orgId != legalCase.orgId) return false
        return when (roleOf(user)) {
            RoleType.SOCIO_DIRECTOR -> true
            RoleType.SOCIO_AREA -> legalCase.areaDepartment.equals(user.departmentArea, ignoreCase = true) || (membership?.canViewStrategy == true)
            RoleType.ABOGADO_SENIOR -> membership != null || legalCase.leadLawyerId == user.id
            RoleType.ABOGADO_ASOCIADO -> membership?.canViewStrategy == true
            RoleType.ASISTENTE_JURIDICO -> false // Prohibido por §13.5 y §14
            RoleType.ASISTENTE_ADMINISTRATIVO -> false
            RoleType.CLIENTE -> false // Prohibido por §4.4 y §10
            RoleType.AUDITOR_EXTERNO -> membership?.canViewStrategy == true
        }
    }

    fun canEditCaseStrategy(
        user: UserEntity,
        legalCase: LegalCaseEntity,
        membership: CaseTeamEntity?
    ): Boolean {
        if (!canMutateFirmData(user)) return false
        return when (roleOf(user)) {
            RoleType.SOCIO_DIRECTOR -> true
            RoleType.SOCIO_AREA -> legalCase.areaDepartment.equals(user.departmentArea, ignoreCase = true) || (membership?.canEdit == true)
            RoleType.ABOGADO_SENIOR -> membership != null || legalCase.leadLawyerId == user.id
            else -> false
        }
    }

    fun canViewCaseFinances(
        user: UserEntity,
        legalCase: LegalCaseEntity,
        membership: CaseTeamEntity?
    ): Boolean {
        if (!user.isActive || user.orgId != legalCase.orgId) return false
        return when (roleOf(user)) {
            RoleType.SOCIO_DIRECTOR -> true
            RoleType.SOCIO_AREA -> legalCase.areaDepartment.equals(user.departmentArea, ignoreCase = true)
            RoleType.ASISTENTE_ADMINISTRATIVO -> true
            RoleType.ABOGADO_SENIOR, RoleType.ABOGADO_ASOCIADO -> membership?.canViewFinances == true
            RoleType.ASISTENTE_JURIDICO -> false // Prohibido por §13.5
            RoleType.CLIENTE -> false // Solo lo expresamente autorizado en Portal
            RoleType.AUDITOR_EXTERNO -> membership?.canViewFinances == true
        }
    }

    fun visibleModulesFor(user: UserEntity): List<NavyModule> {
        if (!user.isActive) return emptyList()
        return when (roleOf(user)) {
            RoleType.SOCIO_DIRECTOR -> NavyModule.entries
            RoleType.SOCIO_AREA -> listOf(
                NavyModule.DASHBOARD,
                NavyModule.EXPEDIENTES,
                NavyModule.CLIENTES,
                NavyModule.AGENDA,
                NavyModule.TAREAS,
                NavyModule.DOCUMENTOS,
                NavyModule.NOTIFICACIONES,
                NavyModule.COLABORACION,
                NavyModule.REPORTES,
                NavyModule.AUTOMATIZACION,
                NavyModule.ADMINISTRACION,
                NavyModule.CONFIGURACION
            )
            RoleType.ABOGADO_SENIOR, RoleType.ABOGADO_ASOCIADO -> listOf(
                NavyModule.DASHBOARD,
                NavyModule.EXPEDIENTES,
                NavyModule.CLIENTES,
                NavyModule.AGENDA,
                NavyModule.TAREAS,
                NavyModule.DOCUMENTOS,
                NavyModule.NOTIFICACIONES,
                NavyModule.COLABORACION,
                NavyModule.REPORTES,
                NavyModule.AUTOMATIZACION,
                NavyModule.CONFIGURACION
            )
            RoleType.ASISTENTE_JURIDICO -> listOf(
                NavyModule.DASHBOARD,
                NavyModule.EXPEDIENTES,
                NavyModule.CLIENTES,
                NavyModule.AGENDA,
                NavyModule.TAREAS,
                NavyModule.DOCUMENTOS,
                NavyModule.NOTIFICACIONES,
                NavyModule.COLABORACION,
                NavyModule.AUTOMATIZACION,
                NavyModule.CONFIGURACION
            )
            RoleType.ASISTENTE_ADMINISTRATIVO -> listOf(
                NavyModule.DASHBOARD,
                NavyModule.CLIENTES,
                NavyModule.AGENDA,
                NavyModule.DOCUMENTOS,
                NavyModule.NOTIFICACIONES,
                NavyModule.REPORTES,
                NavyModule.CONFIGURACION
            )
            RoleType.CLIENTE -> listOf(
                NavyModule.PORTAL_CLIENTE,
                NavyModule.NOTIFICACIONES,
                NavyModule.CONFIGURACION
            )
            RoleType.AUDITOR_EXTERNO -> listOf(
                NavyModule.DASHBOARD,
                NavyModule.EXPEDIENTES,
                NavyModule.DOCUMENTOS,
                NavyModule.REPORTES,
                NavyModule.ADMINISTRACION
            )
        }
    }
}

object CryptoHashUtil {
    private val random = SecureRandom()

    fun sha256Hex(input: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input)
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun sha256Hex(input: String): String = sha256Hex(input.toByteArray(Charsets.UTF_8))

    fun hashPassword(password: String): String {
        val saltBytes = ByteArray(16)
        random.nextBytes(saltBytes)
        val salt = saltBytes.joinToString("") { "%02x".format(it) }
        val hash = sha256Hex("$salt:$password")
        return "$salt:$hash"
    }

    fun verifyPassword(password: String, storedHash: String): Boolean {
        val parts = storedHash.split(":")
        if (parts.size != 2) return false
        val (salt, expectedHash) = parts
        return sha256Hex("$salt:$password") == expectedHash
    }

    fun generateShareToken(): String =
        "${UUID.randomUUID().toString().replace("-", "")}${UUID.randomUUID().toString().replace("-", "").take(12)}"
}

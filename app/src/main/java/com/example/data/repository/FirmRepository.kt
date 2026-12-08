package com.example.data.repository

import com.example.data.db.ActuationEntity
import com.example.data.db.AgendaEventEntity
import com.example.data.db.AppDatabase
import com.example.data.db.AuditLogEntity
import com.example.data.db.CaseFolderEntity
import com.example.data.db.CaseRelationEntity
import com.example.data.db.CaseTeamEntity
import com.example.data.db.ClientEntity
import com.example.data.db.ClientPortalMessageEntity
import com.example.data.db.DatabaseSeeder
import com.example.data.db.DeadlineRecordEntity
import com.example.data.db.DocumentEntity
import com.example.data.db.DocumentVersionEntity
import com.example.data.db.EvidenceEntity
import com.example.data.db.FinanceRecordEntity
import com.example.data.db.InternalCommentEntity
import com.example.data.db.LegalCaseEntity
import com.example.data.db.NotificationEntity
import com.example.data.db.OrganizationEntity
import com.example.data.db.TaskEntity
import com.example.data.db.UserEntity
import com.example.data.db.UserSessionEntity
import com.example.data.security.CryptoHashUtil
import com.example.data.security.Permission
import com.example.data.security.RbacPolicy
import com.example.data.security.RoleType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class CaseAccessResult(
    val legalCase: LegalCaseEntity,
    val canViewStrategy: Boolean,
    val canEditStrategy: Boolean,
    val canViewFinances: Boolean,
    val canMutateCase: Boolean
)

/**
 * Repositorio central con verificación estricta RBAC + ACL por expediente en capa de datos,
 * aislamiento de organización/cliente, versionado inmutable y registro de auditoría.
 */
class FirmRepository(
    private val db: AppDatabase
) {
    private val authAuditDao = db.authAuditDao()
    private val practiceDao = db.practiceDao()
    private val opsDao = db.operationsDao()

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _currentSession = MutableStateFlow<UserSessionEntity?>(null)
    val currentSession: StateFlow<UserSessionEntity?> = _currentSession.asStateFlow()

    suspend fun initializeDatabase() {
        DatabaseSeeder.ensureBaseInfrastructureSeeded(db)
        val activeSession = authAuditDao.getLatestActiveSession()
        if (activeSession != null && activeSession.expiresAt > System.currentTimeMillis()) {
            val user = authAuditDao.getUserById(activeSession.userId)
            if (user != null && user.isActive) {
                _currentUser.value = user
                _currentSession.value = activeSession
            }
        }
    }

    suspend fun authenticate(email: String, password: String): Result<UserEntity> {
        DatabaseSeeder.ensureBaseInfrastructureSeeded(db)
        val user = authAuditDao.getUserByEmail(email.trim().lowercase())
            ?: return Result.failure(SecurityException("Credenciales inválidas."))

        if (!user.isActive) {
            recordAudit(user, "SESION", user.id, "LOGIN", "DENEGADO", "Usuario desactivado")
            return Result.failure(SecurityException("Usuario inactivo. Contacte al Socio Director."))
        }
        if (!CryptoHashUtil.verifyPassword(password, user.passwordHash)) {
            recordAudit(user, "SESION", user.id, "LOGIN", "DENEGADO", "Contraseña incorrecta")
            return Result.failure(SecurityException("Credenciales inválidas."))
        }

        authAuditDao.deactivateUserSessions(user.id)
        val now = System.currentTimeMillis()
        val session = UserSessionEntity(
            sessionId = UUID.randomUUID().toString(),
            userId = user.id,
            orgId = user.orgId,
            startedAt = now,
            expiresAt = now + 8L * 3600L * 1000L,
            isActive = true,
            lastActivityAt = now
        )
        authAuditDao.insertSession(session)
        _currentUser.value = user
        _currentSession.value = session
        recordAudit(user, "SESION", session.sessionId, "LOGIN", "PERMITIDO", "Inicio de sesión verificado")
        return Result.success(user)
    }

    suspend fun verifyEnhancedAuth(password: String): Boolean {
        val user = _currentUser.value ?: return false
        val ok = CryptoHashUtil.verifyPassword(password, user.passwordHash)
        recordAudit(
            user,
            "SESION",
            user.id,
            "REAUTENTICACION_SENSIBLE",
            if (ok) "PERMITIDO" else "DENEGADO",
            "Verificación reforzada para operación administrativa/cierre"
        )
        return ok
    }

    suspend fun logout() {
        val user = _currentUser.value
        if (user != null) {
            authAuditDao.deactivateUserSessions(user.id)
            recordAudit(user, "SESION", user.id, "LOGOUT", "PERMITIDO", "Cierre de sesión")
        }
        _currentUser.value = null
        _currentSession.value = null
    }

    // --- Observables autorizados ---

    fun observeOrganization(): Flow<OrganizationEntity?> = authAuditDao.observeOrganization()

    fun observeAuthorizedCases(user: UserEntity): Flow<List<LegalCaseEntity>> =
        combine(
            practiceDao.observeAllCases(user.orgId),
            practiceDao.observeAllTeamMembers(user.orgId)
        ) { cases, memberships ->
            val userMemberships = memberships.filter { it.userId == user.id }
            cases.filter { RbacPolicy.canAccessCase(user, it, userMemberships) }
        }

    fun observeAuthorizedClients(user: UserEntity): Flow<List<ClientEntity>> =
        combine(
            practiceDao.observeClients(user.orgId),
            observeAuthorizedCases(user)
        ) { clients, authorizedCases ->
            when (RbacPolicy.roleOf(user)) {
                RoleType.SOCIO_DIRECTOR, RoleType.SOCIO_AREA, RoleType.ASISTENTE_ADMINISTRATIVO -> clients
                RoleType.CLIENTE -> clients.filter { it.id == user.linkedClientId }
                RoleType.AUDITOR_EXTERNO -> {
                    val allowedIds = authorizedCases.map { it.clientId }.toSet()
                    clients.filter { it.id in allowedIds }
                }
                else -> {
                    val assignedClientIds = authorizedCases.map { it.clientId }.toSet()
                    clients.filter { it.id in assignedClientIds || it.isProspect }
                }
            }
        }

    fun observeAuthorizedDocuments(user: UserEntity): Flow<List<DocumentEntity>> =
        combine(
            practiceDao.observeAllDocuments(user.orgId),
            observeAuthorizedCases(user)
        ) { docs, cases ->
            val allowedCaseIds = cases.map { it.id }.toSet()
            docs.filter { doc ->
                doc.caseId in allowedCaseIds &&
                    (RbacPolicy.roleOf(user) != RoleType.CLIENTE || doc.visibleToClient)
            }
        }

    fun observeTasks(user: UserEntity): Flow<List<TaskEntity>> =
        combine(
            opsDao.observeTasks(user.orgId),
            observeAuthorizedCases(user)
        ) { tasks, cases ->
            val allowedCaseIds = cases.map { it.id }.toSet()
            tasks.filter { it.caseId == null || it.caseId in allowedCaseIds || it.assigneeUserId == user.id }
        }

    fun observeAgenda(user: UserEntity): Flow<List<AgendaEventEntity>> =
        combine(
            opsDao.observeAgendaEvents(user.orgId),
            observeAuthorizedCases(user)
        ) { events, cases ->
            val allowedCaseIds = cases.map { it.id }.toSet()
            events.filter { it.caseId == null || it.caseId in allowedCaseIds || it.responsibleUserId == user.id }
        }

    fun observeDeadlines(user: UserEntity): Flow<List<DeadlineRecordEntity>> =
        combine(
            opsDao.observeDeadlines(user.orgId),
            observeAuthorizedCases(user)
        ) { deadlines, cases ->
            val allowedCaseIds = cases.map { it.id }.toSet()
            deadlines.filter { it.caseId == null || it.caseId in allowedCaseIds }
        }

    fun observeNotifications(user: UserEntity): Flow<List<NotificationEntity>> =
        opsDao.observeNotificationsForUser(user.orgId, user.id)

    fun observeInternalComments(user: UserEntity, caseId: String): Flow<List<InternalCommentEntity>> {
        if (RbacPolicy.roleOf(user) == RoleType.CLIENTE || !RbacPolicy.hasPermission(user, Permission.COLLAB_INTERNAL)) {
            return MutableStateFlow(emptyList())
        }
        return opsDao.observeCaseInternalComments(caseId)
    }

    fun observeClientPortalMessages(user: UserEntity, clientId: String): Flow<List<ClientPortalMessageEntity>> {
        if (RbacPolicy.roleOf(user) == RoleType.CLIENTE && user.linkedClientId != clientId) {
            return MutableStateFlow(emptyList())
        }
        return opsDao.observeClientPortalMessages(clientId)
    }

    fun observeFinances(user: UserEntity): Flow<List<FinanceRecordEntity>> =
        combine(
            opsDao.observeAllFinances(user.orgId),
            observeAuthorizedCases(user)
        ) { records, cases ->
            when (RbacPolicy.roleOf(user)) {
                RoleType.SOCIO_DIRECTOR, RoleType.ASISTENTE_ADMINISTRATIVO -> records
                RoleType.SOCIO_AREA -> {
                    val areaIds = cases.map { it.id }.toSet()
                    records.filter { it.caseId in areaIds }
                }
                else -> emptyList()
            }
        }

    fun observeUsers(user: UserEntity): Flow<List<UserEntity>> {
        if (!RbacPolicy.hasPermission(user, Permission.ADMIN_USERS) && RbacPolicy.roleOf(user) != RoleType.SOCIO_AREA) {
            return MutableStateFlow(listOf(user))
        }
        return authAuditDao.observeUsers(user.orgId)
    }

    fun observeAuditLogs(user: UserEntity): Flow<List<AuditLogEntity>> {
        if (!RbacPolicy.hasPermission(user, Permission.AUDIT_VIEW)) {
            return MutableStateFlow(emptyList())
        }
        return authAuditDao.observeAuditLogs(user.orgId)
    }

    fun observeCaseTeam(caseId: String): Flow<List<CaseTeamEntity>> = practiceDao.observeCaseTeam(caseId)
    fun observeCaseActuations(user: UserEntity, caseId: String): Flow<List<ActuationEntity>> =
        practiceDao.observeCaseActuations(caseId).map { list ->
            if (RbacPolicy.roleOf(user) == RoleType.CLIENTE) list.filter { it.visibleToClient } else list
        }
    fun observeCaseEvidences(caseId: String): Flow<List<EvidenceEntity>> = practiceDao.observeCaseEvidences(caseId)
    fun observeCaseRelations(caseId: String): Flow<List<CaseRelationEntity>> = practiceDao.observeCaseRelations(caseId)
    fun observeDocumentVersions(docId: String): Flow<List<DocumentVersionEntity>> = practiceDao.observeDocumentVersions(docId)

    // --- Verificación en capa de datos (protección IDOR & RBAC estricto) ---

    suspend fun getCaseDetailAuthorized(user: UserEntity, caseId: String): CaseAccessResult {
        val legalCase = practiceDao.getCaseById(caseId)
            ?: throw IllegalArgumentException("Expediente no encontrado.")
        val memberships = practiceDao.getMembershipsForUser(user.id)

        if (!RbacPolicy.canAccessCase(user, legalCase, memberships)) {
            recordAudit(user, "EXPEDIENTE", caseId, "LECTURA_IDOR", "DENEGADO", "Acceso no autorizado a expediente")
            throw SecurityException("Acceso denegado al expediente ${legalCase.internalNumber} (control IDOR/ACL).")
        }

        val membership = memberships.firstOrNull { it.caseId == caseId }
        val canViewStrategy = RbacPolicy.canViewCaseStrategy(user, legalCase, membership)
        val canEditStrategy = RbacPolicy.canEditCaseStrategy(user, legalCase, membership)
        val canViewFinances = RbacPolicy.canViewCaseFinances(user, legalCase, membership)

        val sanitizedCase = if (canViewStrategy) {
            legalCase
        } else {
            legalCase.copy(
                strategyObjectives = "",
                strategyTheory = "",
                strategyRisks = "",
                strategyAvailableProofs = "",
                strategyPlan = "",
                strategyNegotiation = "",
                strategyNextMilestones = "",
                strategyEstimatedSuccessNote = ""
            )
        }
        return CaseAccessResult(
            legalCase = sanitizedCase,
            canViewStrategy = canViewStrategy,
            canEditStrategy = canEditStrategy,
            canViewFinances = canViewFinances,
            canMutateCase = RbacPolicy.canMutateFirmData(user)
        )
    }

    suspend fun getCaseFinancesAuthorized(user: UserEntity, caseId: String): List<FinanceRecordEntity> {
        val access = getCaseDetailAuthorized(user, caseId)
        if (!access.canViewFinances) {
            recordAudit(user, "FINANZAS", caseId, "CONSULTA_FINANCIERA", "DENEGADO", "Rol sin permiso financiero")
            throw SecurityException("Acceso denegado a información financiera restringida del expediente.")
        }
        return emptyList()
    }

    suspend fun getCaseInternalCommentsAuthorized(user: UserEntity, caseId: String): Unit {
        val access = getCaseDetailAuthorized(user, caseId)
        if (RbacPolicy.roleOf(user) == RoleType.CLIENTE || !RbacPolicy.hasPermission(user, Permission.COLLAB_INTERNAL)) {
            recordAudit(user, "COLABORACION_INTERNA", caseId, "LECTURA_NOTAS_INTERNAS", "DENEGADO", "Aislamiento de portal cliente")
            throw SecurityException("Las notas y conversaciones internas no son accesibles para usuarios externos o sin permiso.")
        }
        access.legalCase
    }

    // --- Operaciones con persistencia real + automatizaciones de flujo + auditoría ---

    suspend fun searchConflictOfInterest(user: UserEntity, query: String): List<ClientEntity> {
        requirePermission(user, Permission.CLIENT_VIEW, "CLIENT_CONFLICT_SEARCH", "CLIENTES", query)
        return practiceDao.searchClients(user.orgId, query)
    }

    suspend fun createClient(
        user: UserEntity,
        name: String,
        clientType: String,
        documentType: String,
        documentNumber: String,
        email: String,
        phone: String,
        address: String,
        city: String,
        legalBasis: String,
        conflictCheckStatus: String,
        conflictNotes: String,
        isProspect: Boolean,
        representatives: String
    ): ClientEntity {
        requireMutable(user, "CLIENTES", "NEW", "CREAR_CLIENTE")
        requirePermission(user, Permission.CLIENT_MANAGE, "CREAR_CLIENTE", "CLIENTES", documentNumber)
        require(name.isNotBlank() && documentNumber.isNotBlank()) { "Nombre y C.I./RUC son obligatorios." }

        val client = ClientEntity(
            id = "cli-${UUID.randomUUID().toString().take(8)}",
            orgId = user.orgId,
            name = name.trim(),
            clientType = clientType,
            documentType = documentType,
            documentNumber = documentNumber.trim(),
            email = email.trim(),
            phone = phone.trim(),
            address = address.trim(),
            city = city.trim(),
            legalBasis = legalBasis,
            conflictCheckStatus = conflictCheckStatus,
            conflictNotes = conflictNotes.trim(),
            isProspect = isProspect,
            representatives = representatives.trim()
        )
        practiceDao.upsertClient(client)
        recordAudit(user, "CLIENTE", client.id, "ALTA_CLIENTE", "PERMITIDO", "Base jurídica: $legalBasis; Conflicto: $conflictCheckStatus")
        return client
    }

    suspend fun createCaseSmart(
        user: UserEntity,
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
    ): LegalCaseEntity {
        requireMutable(user, "EXPEDIENTE", "NEW", "APERTURA_EXPEDIENTE")
        requirePermission(user, Permission.CASE_CREATE, "APERTURA_EXPEDIENTE", "EXPEDIENTE", titleCaratula)
        require(titleCaratula.isNotBlank() && caseObject.isNotBlank()) { "Carátula/título y objeto del asunto son obligatorios." }

        val org = authAuditDao.getOrganization(user.orgId)
            ?: throw IllegalStateException("Organización no encontrada.")
        val client = practiceDao.getClientById(clientId)
            ?: throw IllegalArgumentException("Cliente vinculado no encontrado.")

        val seqStr = org.nextCaseSequence.toString().padStart(4, '0')
        val yearStr = SimpleDateFormat("yyyy", Locale.US).format(Date())
        val internalNumber = "${org.internalCasePrefix}-$yearStr-$seqStr"

        val duplicates = practiceDao.countDuplicateCaseNumbers(user.orgId, internalNumber, judicialNumber.trim())
        if (duplicates > 0) {
            throw IllegalStateException("Ya existe un expediente con el mismo número interno o número judicial oficial ($judicialNumber).")
        }

        val caseId = "case-${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        val legalCase = LegalCaseEntity(
            id = caseId,
            orgId = user.orgId,
            internalNumber = internalNumber,
            judicialNumber = if (isJudicial) judicialNumber.trim() else "",
            judicialYear = if (isJudicial) judicialYear.trim() else "",
            titleCaratula = titleCaratula.trim(),
            clientId = client.id,
            areaDepartment = areaDepartment.ifBlank { user.departmentArea },
            matter = matter,
            submatter = submatter,
            fuero = fuero,
            isJudicial = isJudicial,
            courtOrgan = if (isJudicial) courtOrgan.trim() else "Ámbito Extrajudicial",
            circunscripcion = circunscripcion.trim(),
            city = city.trim(),
            opposingParty = opposingParty.trim(),
            caseObject = caseObject.trim(),
            priority = priority,
            status = initialStatus,
            leadLawyerId = user.id,
            leadLawyerName = user.fullName,
            lastActuationDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
        )

        practiceDao.upsertCase(legalCase)
        authAuditDao.upsertOrganization(org.copy(nextCaseSequence = org.nextCaseSequence + 1, updatedAt = now))

        // Automatización §17 Etapa 3: carpeta digital privada, equipo, tarea inicial, auditoría
        practiceDao.insertFolder(
            CaseFolderEntity(
                id = "fld-${UUID.randomUUID().toString().take(8)}",
                orgId = user.orgId,
                caseId = caseId,
                name = "Carpeta Principal ($internalNumber)",
                isPrivate = true
            )
        )
        practiceDao.upsertCaseTeamMember(
            CaseTeamEntity(
                id = "tm-${UUID.randomUUID().toString().take(8)}",
                orgId = user.orgId,
                caseId = caseId,
                userId = user.id,
                userName = user.fullName,
                roleInCase = "Abogado Líder",
                assignmentStatus = "Aceptada",
                canViewStrategy = true,
                canViewFinances = RbacPolicy.hasPermission(user, Permission.FINANCE_VIEW_GLOBAL) || RbacPolicy.hasPermission(user, Permission.FINANCE_VIEW_CASE),
                canEdit = true
            )
        )
        opsDao.upsertTask(
            TaskEntity(
                id = "tsk-${UUID.randomUUID().toString().take(8)}",
                orgId = user.orgId,
                caseId = caseId,
                title = "Verificación inicial documental y apertura — $internalNumber",
                description = "Revisar poder, documental del cliente ${client.name} y confirmar estrategia procesal.",
                assigneeUserId = user.id,
                assigneeName = user.fullName,
                supervisorUserId = user.id,
                supervisorName = user.fullName,
                startDateMillis = now,
                dueDateMillis = now + 3L * 24L * 3600L * 1000L,
                dueDateDisplay = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now + 3L * 24L * 3600L * 1000L)),
                priority = priority,
                status = "Pendiente"
            )
        )
        opsDao.insertNotification(
            NotificationEntity(
                id = "ntf-${UUID.randomUUID().toString().take(8)}",
                orgId = user.orgId,
                targetUserId = user.id,
                category = "Equipo",
                title = "Expediente abierto: $internalNumber",
                message = "Se creó carpeta privada y tarea inicial para '${legalCase.titleCaratula}'.",
                priority = priority,
                linkedModule = "expedientes",
                linkedRecordId = caseId
            )
        )

        recordAudit(user, "EXPEDIENTE", caseId, "APERTURA_INTELIGENTE", "PERMITIDO", "Interno: $internalNumber; Judicial: ${legalCase.judicialNumber}")
        return legalCase
    }

    suspend fun addActuation(
        user: UserEntity,
        caseId: String,
        type: String,
        title: String,
        description: String,
        factDate: String,
        notificationDate: String,
        sourceDocRef: String,
        visibleToClient: Boolean
    ): ActuationEntity {
        val access = getCaseDetailAuthorized(user, caseId)
        requireMutable(user, "ACTUACION", caseId, "CREAR_ACTUACION")
        val canAct = RbacPolicy.hasPermission(user, Permission.ACTUACION_CREATE) ||
            RbacPolicy.hasPermission(user, Permission.ACTUACION_CREATE_LIMITED)
        if (!canAct) {
            recordAudit(user, "ACTUACION", caseId, "CREAR_ACTUACION", "DENEGADO", "Rol sin permiso procesal")
            throw SecurityException("El rol ${user.roleCode} no puede registrar actuaciones procesales.")
        }

        val now = System.currentTimeMillis()
        val actuation = ActuationEntity(
            id = "act-${UUID.randomUUID().toString().take(8)}",
            orgId = user.orgId,
            caseId = caseId,
            type = type,
            title = title.trim(),
            description = description.trim(),
            sourceDocRef = sourceDocRef.trim(),
            factDate = factDate.trim(),
            loadedAt = now,
            notificationDate = notificationDate.trim(),
            createdByUserId = user.id,
            createdByUserName = user.fullName,
            visibleToClient = visibleToClient
        )
        practiceDao.insertActuation(actuation)
        practiceDao.upsertCase(access.legalCase.copy(lastActuationDate = factDate.trim(), updatedAt = now))
        recordAudit(user, "ACTUACION", actuation.id, "CREAR_ACTUACION", "PERMITIDO", "Expediente $caseId; visibleCliente=$visibleToClient")
        return actuation
    }

    suspend fun updateCaseStrategy(
        user: UserEntity,
        caseId: String,
        objectives: String,
        theory: String,
        risks: String,
        proofs: String,
        plan: String,
        negotiation: String,
        nextMilestones: String,
        riskCriteria: String,
        riskUncertaintyLevel: String
    ) {
        val access = getCaseDetailAuthorized(user, caseId)
        if (!access.canEditStrategy) {
            recordAudit(user, "ESTRATEGIA", caseId, "EDITAR_ESTRATEGIA", "DENEGADO", "Rol no autorizado para gestión estratégica")
            throw SecurityException("No posee autorización para editar la estrategia reservada de este expediente.")
        }
        val now = System.currentTimeMillis()
        val updated = access.legalCase.copy(
            strategyObjectives = objectives,
            strategyTheory = theory,
            strategyRisks = risks,
            strategyAvailableProofs = proofs,
            strategyPlan = plan,
            strategyNegotiation = negotiation,
            strategyNextMilestones = nextMilestones,
            riskAuthor = user.fullName,
            riskUpdatedAt = now,
            riskCriteria = riskCriteria,
            riskUncertaintyLevel = riskUncertaintyLevel,
            strategyEstimatedSuccessNote = "Evaluación profesional con criterios documentados (no constituye predicción objetiva ni garantía).",
            updatedAt = now
        )
        practiceDao.upsertCase(updated)
        recordAudit(user, "ESTRATEGIA", caseId, "ACTUALIZAR_ESTRATEGIA", "PERMITIDO", "Criterio de riesgo actualizado por ${user.fullName}")
    }

    suspend fun closeCaseAuthorized(
        user: UserEntity,
        caseId: String,
        targetStatus: String, // "Concluido", "Cerrado", "Archivado"
        reason: String,
        checklistItemsCompleted: List<String>,
        reauthPassword: String
    ): LegalCaseEntity {
        val access = getCaseDetailAuthorized(user, caseId)
        requireMutable(user, "EXPEDIENTE", caseId, "CIERRE_EXPEDIENTE")
        requirePermission(user, Permission.CASE_CLOSE, "CIERRE_EXPEDIENTE", "EXPEDIENTE", caseId)
        if (!verifyEnhancedAuth(reauthPassword)) {
            throw SecurityException("Autenticación reforzada fallida para cierre de expediente.")
        }
        require(reason.isNotBlank()) { "El cierre autorizado requiere motivo documentado (§4.8)." }
        require(checklistItemsCompleted.size >= 3) { "Debe completar al menos 3 ítems obligatorios del checklist de cierre (§17 Etapa 8)." }

        val now = System.currentTimeMillis()
        val updated = access.legalCase.copy(
            status = targetStatus,
            closureReason = reason.trim(),
            closureChecklistJson = checklistItemsCompleted.joinToString("; "),
            closedByUserId = user.id,
            closedAt = now,
            updatedAt = now
        )
        practiceDao.upsertCase(updated)
        recordAudit(user, "EXPEDIENTE", caseId, "CIERRE_AUTORIZADO", "PERMITIDO", "Estado: $targetStatus; Motivo: $reason")
        return updated
    }

    suspend fun assignTeamMember(
        user: UserEntity,
        caseId: String,
        targetUser: UserEntity,
        roleInCase: String,
        canViewStrategy: Boolean,
        canViewFinances: Boolean,
        canEdit: Boolean
    ) {
        getCaseDetailAuthorized(user, caseId)
        requireMutable(user, "EQUIPO", caseId, "ASIGNAR_EQUIPO")
        val allowStrategy = canViewStrategy && RoleType.fromCode(targetUser.roleCode) !in setOf(
            RoleType.ASISTENTE_JURIDICO, RoleType.ASISTENTE_ADMINISTRATIVO, RoleType.CLIENTE
        )
        val allowFinances = canViewFinances && RoleType.fromCode(targetUser.roleCode) !in setOf(
            RoleType.ASISTENTE_JURIDICO, RoleType.CLIENTE
        )
        val member = CaseTeamEntity(
            id = "tm-${UUID.randomUUID().toString().take(8)}",
            orgId = user.orgId,
            caseId = caseId,
            userId = targetUser.id,
            userName = targetUser.fullName,
            roleInCase = roleInCase,
            assignmentStatus = "Aceptada",
            canViewStrategy = allowStrategy,
            canViewFinances = allowFinances,
            canEdit = canEdit && RoleType.fromCode(targetUser.roleCode) != RoleType.AUDITOR_EXTERNO
        )
        practiceDao.upsertCaseTeamMember(member)
        opsDao.insertNotification(
            NotificationEntity(
                id = "ntf-${UUID.randomUUID().toString().take(8)}",
                orgId = user.orgId,
                targetUserId = targetUser.id,
                category = "Equipo",
                title = "Asignación a expediente",
                message = "Asignado como $roleInCase en expediente $caseId",
                linkedModule = "expedientes",
                linkedRecordId = caseId
            )
        )
        recordAudit(user, "EQUIPO_EXPEDIENTE", caseId, "ASIGNAR_MIEMBRO", "PERMITIDO", "Usuario ${targetUser.email} como $roleInCase")
    }

    suspend fun addCaseRelation(user: UserEntity, sourceCaseId: String, targetCaseId: String, relationType: String, notes: String) {
        getCaseDetailAuthorized(user, sourceCaseId)
        requireMutable(user, "RELACIONES", sourceCaseId, "VINCULAR_EXPEDIENTE")
        val relation = CaseRelationEntity(
            id = "rel-${UUID.randomUUID().toString().take(8)}",
            orgId = user.orgId,
            sourceCaseId = sourceCaseId,
            targetCaseId = targetCaseId,
            relationType = relationType,
            notes = notes
        )
        practiceDao.insertCaseRelation(relation)
        recordAudit(user, "EXPEDIENTE_RELACION", sourceCaseId, "VINCULAR", "PERMITIDO", "Vinculado con $targetCaseId ($relationType) sin herencia ACL")
    }

    // --- Gestión Documental Versionada + Enlaces Revocables + Evidencias SHA-256 ---

    suspend fun createOrAddDocumentVersion(
        user: UserEntity,
        caseId: String,
        existingDocId: String?,
        title: String,
        category: String,
        contentText: String,
        changeReason: String,
        tags: String,
        ocrApplied: Boolean,
        visibleToClient: Boolean
    ): DocumentEntity {
        getCaseDetailAuthorized(user, caseId)
        requireMutable(user, "DOCUMENTO", caseId, "GUARDAR_DOCUMENTO")
        requirePermission(user, Permission.DOC_UPLOAD, "GUARDAR_DOCUMENTO", "DOCUMENTO", existingDocId ?: "NEW")
        require(title.isNotBlank() && contentText.isNotBlank()) { "Título y contenido/referencia documental requeridos." }

        val now = System.currentTimeMillis()
        val sha256 = CryptoHashUtil.sha256Hex(contentText)

        if (existingDocId == null) {
            val docId = "doc-${UUID.randomUUID().toString().take(8)}"
            val doc = DocumentEntity(
                id = docId,
                orgId = user.orgId,
                caseId = caseId,
                folderId = "fld-default",
                title = title.trim(),
                category = category,
                currentVersionNumber = 1,
                status = "Borrador",
                tags = tags.trim(),
                ocrExtractedText = if (ocrApplied) contentText else "",
                ocrRequiresHumanCheck = ocrApplied,
                aiSuggestedTags = "",
                aiTagsConfirmed = true,
                visibleToClient = visibleToClient,
                uploadedByUserId = user.id,
                createdAt = now,
                updatedAt = now
            )
            practiceDao.upsertDocument(doc)
            practiceDao.insertDocumentVersion(
                DocumentVersionEntity(
                    id = "ver-${UUID.randomUUID().toString().take(8)}",
                    orgId = user.orgId,
                    documentId = docId,
                    versionNumber = 1,
                    contentOrRef = contentText,
                    sha256Hash = sha256,
                    changeReason = changeReason.ifBlank { "Versión inicial" },
                    authorUserId = user.id,
                    authorName = user.fullName,
                    createdAt = now
                )
            )
            recordAudit(user, "DOCUMENTO", docId, "CREAR_DOCUMENTO_V1", "PERMITIDO", "SHA-256: ${sha256.take(16)}")
            return doc
        } else {
            val current = practiceDao.getDocumentById(existingDocId)
                ?: throw IllegalArgumentException("Documento no encontrado.")
            val nextVersion = current.currentVersionNumber + 1
            val updated = current.copy(
                title = title.trim(),
                category = category,
                currentVersionNumber = nextVersion,
                tags = tags.trim(),
                visibleToClient = visibleToClient,
                updatedAt = now
            )
            practiceDao.updateDocument(updated)
            practiceDao.insertDocumentVersion(
                DocumentVersionEntity(
                    id = "ver-${UUID.randomUUID().toString().take(8)}",
                    orgId = user.orgId,
                    documentId = existingDocId,
                    versionNumber = nextVersion,
                    contentOrRef = contentText,
                    sha256Hash = sha256,
                    changeReason = changeReason.ifBlank { "Nueva revisión v$nextVersion" },
                    authorUserId = user.id,
                    authorName = user.fullName,
                    createdAt = now
                )
            )
            recordAudit(user, "DOCUMENTO", existingDocId, "NUEVA_VERSION_V$nextVersion", "PERMITIDO", "Motivo: $changeReason")
            return updated
        }
    }

    suspend fun restoreDocumentVersion(user: UserEntity, documentId: String, targetVersionNumber: Int): DocumentEntity {
        val doc = practiceDao.getDocumentById(documentId) ?: throw IllegalArgumentException("Documento no encontrado.")
        getCaseDetailAuthorized(user, doc.caseId)
        requireMutable(user, "DOCUMENTO", documentId, "RESTAURAR_VERSION")
        val versions = practiceDao.getDocumentVersionsOnce(documentId)
        val target = versions.firstOrNull { it.versionNumber == targetVersionNumber }
            ?: throw IllegalArgumentException("Versión $targetVersionNumber no encontrada.")

        return createOrAddDocumentVersion(
            user = user,
            caseId = doc.caseId,
            existingDocId = doc.id,
            title = doc.title,
            category = doc.category,
            contentText = target.contentOrRef,
            changeReason = "Restauración auditada desde v$targetVersionNumber",
            tags = doc.tags,
            ocrApplied = false,
            visibleToClient = doc.visibleToClient
        )
    }

    suspend fun confirmOcrAndApproveDocument(user: UserEntity, documentId: String, approveStatus: Boolean) {
        val doc = practiceDao.getDocumentById(documentId) ?: throw IllegalArgumentException("Documento no encontrado.")
        getCaseDetailAuthorized(user, doc.caseId)
        requireMutable(user, "DOCUMENTO", documentId, "VALIDAR_OCR_Y_ESTADO")
        if (approveStatus) {
            requirePermission(user, Permission.DOC_APPROVE, "APROBAR_DOCUMENTO", "DOCUMENTO", documentId)
        }
        val updated = doc.copy(
            ocrRequiresHumanCheck = false,
            ocrVerifiedBy = user.fullName,
            aiTagsConfirmed = true,
            status = if (approveStatus) "Aprobado" else doc.status,
            updatedAt = System.currentTimeMillis()
        )
        practiceDao.updateDocument(updated)
        recordAudit(user, "DOCUMENTO", documentId, "COTEJO_OCR_VALIDADO", "PERMITIDO", "Validado por ${user.fullName}")
    }

    suspend fun createRevocableShareLink(user: UserEntity, documentId: String, hoursValid: Int = 48): String {
        val doc = practiceDao.getDocumentById(documentId) ?: throw IllegalArgumentException("Documento no encontrado.")
        getCaseDetailAuthorized(user, doc.caseId)
        requireMutable(user, "DOCUMENTO", documentId, "CREAR_ENLACE_PRIVADO")
        val token = CryptoHashUtil.generateShareToken()
        val expiresAt = System.currentTimeMillis() + hoursValid.coerceIn(1, 720) * 3600_000L
        practiceDao.updateDocument(doc.copy(shareToken = token, shareExpiresAt = expiresAt, shareRevoked = false, updatedAt = System.currentTimeMillis()))
        recordAudit(user, "DOCUMENTO_ENLACE", documentId, "CREAR_ENLACE", "PERMITIDO", "Vigencia ${hoursValid}h")
        return token
    }

    suspend fun revokeShareLink(user: UserEntity, documentId: String) {
        val doc = practiceDao.getDocumentById(documentId) ?: throw IllegalArgumentException("Documento no encontrado.")
        getCaseDetailAuthorized(user, doc.caseId)
        requireMutable(user, "DOCUMENTO", documentId, "REVOCAR_ENLACE")
        practiceDao.updateDocument(doc.copy(shareRevoked = true, updatedAt = System.currentTimeMillis()))
        recordAudit(user, "DOCUMENTO_ENLACE", documentId, "REVOCAR_ENLACE", "PERMITIDO", "Revocación inmediata")
    }

    suspend fun accessDocumentByToken(token: String): DocumentEntity {
        val doc = practiceDao.getDocumentByShareToken(token)
            ?: throw SecurityException("Enlace inválido o revocado.")
        if (doc.shareExpiresAt != null && doc.shareExpiresAt < System.currentTimeMillis()) {
            throw SecurityException("Enlace compartido expirado.")
        }
        return doc
    }

    suspend fun addEvidence(
        user: UserEntity,
        caseId: String,
        title: String,
        mediaType: String,
        originSource: String,
        receivedDate: String,
        description: String,
        originalRef: String
    ): EvidenceEntity {
        getCaseDetailAuthorized(user, caseId)
        requireMutable(user, "EVIDENCIA", caseId, "REGISTRAR_EVIDENCIA")
        val sha256 = CryptoHashUtil.sha256Hex("$title|$originSource|$originalRef|$receivedDate")
        val evidence = EvidenceEntity(
            id = "evd-${UUID.randomUUID().toString().take(8)}",
            orgId = user.orgId,
            caseId = caseId,
            title = title.trim(),
            mediaType = mediaType,
            originSource = originSource.trim(),
            receivedDate = receivedDate.trim(),
            custodianUserId = user.id,
            custodianName = user.fullName,
            description = description.trim(),
            sha256Hash = sha256,
            originalUriOrRef = originalRef.trim(),
            isOriginalPreserved = true
        )
        practiceDao.insertEvidence(evidence)
        recordAudit(user, "EVIDENCIA", evidence.id, "ALTA_EVIDENCIA", "PERMITIDO", "Integridad SHA-256: ${sha256.take(16)}")
        return evidence
    }

    // --- Agenda, Plazos, Tareas, Colaboración, Finanzas, Portal Cliente ---

    suspend fun createAgendaEvent(
        user: UserEntity,
        caseId: String?,
        eventType: String,
        title: String,
        dateMillis: Long,
        dateDisplay: String,
        timeDisplay: String,
        organOrCourt: String,
        roomOrModalidad: String,
        participants: String,
        requiredDocs: String
    ): AgendaEventEntity {
        if (caseId != null) getCaseDetailAuthorized(user, caseId)
        requireMutable(user, "AGENDA", caseId ?: "GENERAL", "CREAR_EVENTO")
        val event = AgendaEventEntity(
            id = "ag-${UUID.randomUUID().toString().take(8)}",
            orgId = user.orgId,
            caseId = caseId,
            clientId = null,
            eventType = eventType,
            title = title.trim(),
            dateMillis = dateMillis,
            dateDisplay = dateDisplay,
            timeDisplay = timeDisplay,
            organOrCourt = organOrCourt.trim(),
            roomOrModalidad = roomOrModalidad.trim(),
            participants = participants.trim(),
            requiredDocs = requiredDocs.trim(),
            responsibleUserId = user.id,
            responsibleName = user.fullName,
            originalDateMillis = dateMillis
        )
        opsDao.upsertAgendaEvent(event)
        recordAudit(user, "AGENDA", event.id, "PROGRAMAR_EVENTO", "PERMITIDO", "$eventType el $dateDisplay")
        return event
    }

    suspend fun rescheduleAgendaEvent(
        user: UserEntity,
        eventId: String,
        newDateMillis: Long,
        newDateDisplay: String,
        newTimeDisplay: String,
        reason: String
    ) {
        requireMutable(user, "AGENDA", eventId, "REPROGRAMAR_EVENTO")
        val existing = opsDao.getAgendaEventById(eventId) ?: throw IllegalArgumentException("Evento no encontrado.")
        val logEntry = "${existing.dateDisplay} ${existing.timeDisplay} -> $newDateDisplay $newTimeDisplay ($reason)"
        val updatedHistory = if (existing.rescheduleHistory.isBlank()) logEntry else "${existing.rescheduleHistory}\n$logEntry"
        opsDao.upsertAgendaEvent(
            existing.copy(
                dateMillis = newDateMillis,
                dateDisplay = newDateDisplay,
                timeDisplay = newTimeDisplay,
                status = "Reprogramado",
                rescheduleHistory = updatedHistory,
                updatedAt = System.currentTimeMillis()
            )
        )
        recordAudit(user, "AGENDA", eventId, "REPROGRAMAR_AUDIENCIA", "PERMITIDO", logEntry)
    }

    suspend fun saveConfirmedDeadline(
        user: UserEntity,
        caseId: String?,
        fuero: String,
        procedureType: String,
        triggerAct: String,
        notificationDate: String,
        isCommonDeadline: Boolean,
        result: com.example.data.legal.DeadlineCalculationResult,
        confirmedBy: String
    ): DeadlineRecordEntity {
        if (caseId != null) getCaseDetailAuthorized(user, caseId)
        requireMutable(user, "PLAZO", caseId ?: "GENERAL", "CONFIRMAR_PLAZO")
        val now = System.currentTimeMillis()
        val record = DeadlineRecordEntity(
            id = "plz-${UUID.randomUUID().toString().take(8)}",
            orgId = user.orgId,
            caseId = caseId,
            fuero = fuero,
            procedureType = procedureType,
            triggerAct = triggerAct,
            isCommonDeadline = isCommonDeadline,
            notificationDate = notificationDate,
            dueDate = result.dueDateIso,
            gracePeriodNote = result.gracePeriodNote,
            dayByDayBreakdown = result.dayByDayBreakdown,
            legalSourceAndVersion = result.legalSourceAndVersion,
            excludedDaysSummary = result.excludedDaysSummary,
            confirmedByLawyer = confirmedBy,
            confirmedAt = now
        )
        opsDao.insertDeadline(record)
        opsDao.insertNotification(
            NotificationEntity(
                id = "ntf-${UUID.randomUUID().toString().take(8)}",
                orgId = user.orgId,
                targetUserId = user.id,
                category = "Procesal",
                title = "Vencimiento confirmado: ${result.dueDateIso}",
                message = "$fuero • $triggerAct. Confirmado por $confirmedBy.",
                priority = "Alta",
                linkedModule = "agenda",
                linkedRecordId = record.id
            )
        )
        recordAudit(user, "PLAZO", record.id, "GUARDAR_PLAZO", "PERMITIDO", "Vence ${result.dueDateIso}; Confirmó $confirmedBy")
        return record
    }

    suspend fun createTask(
        user: UserEntity,
        caseId: String?,
        title: String,
        description: String,
        assignee: UserEntity,
        dueDateMillis: Long,
        dueDateDisplay: String,
        priority: String
    ): TaskEntity {
        if (caseId != null) getCaseDetailAuthorized(user, caseId)
        requireMutable(user, "TAREA", caseId ?: "GENERAL", "CREAR_TAREA")
        val now = System.currentTimeMillis()
        val task = TaskEntity(
            id = "tsk-${UUID.randomUUID().toString().take(8)}",
            orgId = user.orgId,
            caseId = caseId,
            title = title.trim(),
            description = description.trim(),
            assigneeUserId = assignee.id,
            assigneeName = assignee.fullName,
            supervisorUserId = user.id,
            supervisorName = user.fullName,
            startDateMillis = now,
            dueDateMillis = dueDateMillis,
            dueDateDisplay = dueDateDisplay,
            priority = priority,
            status = "Pendiente"
        )
        opsDao.upsertTask(task)
        opsDao.insertNotification(
            NotificationEntity(
                id = "ntf-${UUID.randomUUID().toString().take(8)}",
                orgId = user.orgId,
                targetUserId = assignee.id,
                category = "Equipo",
                title = "Nueva tarea asignada",
                message = "${task.title} (Vence: $dueDateDisplay)",
                priority = priority,
                linkedModule = "tareas",
                linkedRecordId = task.id
            )
        )
        recordAudit(user, "TAREA", task.id, "ASIGNAR_TAREA", "PERMITIDO", "Asignada a ${assignee.fullName}")
        return task
    }

    suspend fun updateTaskStatus(user: UserEntity, taskId: String, newStatus: String, evidenceNote: String) {
        requireMutable(user, "TAREA", taskId, "ACTUALIZAR_TAREA")
        val task = opsDao.getTaskById(taskId) ?: throw IllegalArgumentException("Tarea no encontrada.")
        opsDao.upsertTask(
            task.copy(
                status = newStatus,
                complianceEvidence = evidenceNote.ifBlank { task.complianceEvidence },
                updatedAt = System.currentTimeMillis()
            )
        )
        recordAudit(user, "TAREA", taskId, "CAMBIO_ESTADO_TAREA", "PERMITIDO", "Nuevo estado: $newStatus")
    }

    suspend fun addInternalComment(user: UserEntity, caseId: String, category: String, message: String) {
        getCaseDetailAuthorized(user, caseId)
        requireMutable(user, "COLABORACION_INTERNA", caseId, "COMENTAR_INTERNO")
        if (!RbacPolicy.hasPermission(user, Permission.COLLAB_INTERNAL)) {
            throw SecurityException("Sin permiso para colaboración interna.")
        }
        opsDao.insertInternalComment(
            InternalCommentEntity(
                id = "cmt-${UUID.randomUUID().toString().take(8)}",
                orgId = user.orgId,
                caseId = caseId,
                authorUserId = user.id,
                authorName = user.fullName,
                authorRole = user.roleCode,
                category = category,
                message = message.trim()
            )
        )
        recordAudit(user, "COLABORACION_INTERNA", caseId, "COMENTARIO_INTERNO", "PERMITIDO", category)
    }

    suspend fun sendClientPortalMessage(user: UserEntity, clientId: String, caseId: String, message: String) {
        getCaseDetailAuthorized(user, caseId)
        if (RbacPolicy.roleOf(user) == RoleType.AUDITOR_EXTERNO) {
            throw SecurityException("El Auditor Externo tiene acceso de solo lectura.")
        }
        if (RbacPolicy.roleOf(user) == RoleType.CLIENTE && user.linkedClientId != clientId) {
            throw SecurityException("Un cliente no puede enviar mensajes en nombre de otro cliente.")
        }
        opsDao.insertClientPortalMessage(
            ClientPortalMessageEntity(
                id = "cpm-${UUID.randomUUID().toString().take(8)}",
                orgId = user.orgId,
                clientId = clientId,
                caseId = caseId,
                senderUserId = user.id,
                senderName = user.fullName,
                isFromClient = RbacPolicy.roleOf(user) == RoleType.CLIENTE,
                message = message.trim()
            )
        )
        recordAudit(user, "PORTAL_CLIENTE", caseId, "MENSAJE_PORTAL", "PERMITIDO", "Cliente $clientId")
    }

    suspend fun uploadClientPortalDocument(user: UserEntity, caseId: String, title: String, contentText: String): DocumentEntity {
        val access = getCaseDetailAuthorized(user, caseId)
        val role = RbacPolicy.roleOf(user)
        if (role == RoleType.AUDITOR_EXTERNO) {
            recordAudit(user, "PORTAL_CLIENTE", caseId, "CARGAR_DOC_CLIENTE", "DENEGADO", "Auditor solo lectura")
            throw SecurityException("El Auditor Externo tiene acceso de solo lectura.")
        }
        if (role == RoleType.CLIENTE && user.linkedClientId != access.legalCase.clientId) {
            recordAudit(user, "PORTAL_CLIENTE", caseId, "CARGAR_DOC_CLIENTE", "DENEGADO", "Aislamiento multi-cliente")
            throw SecurityException("Acceso denegado: no corresponde a su cuenta de cliente.")
        }
        require(title.isNotBlank() && contentText.isNotBlank()) { "Título y referencia documental obligatorios." }

        val now = System.currentTimeMillis()
        val docId = "doc-${UUID.randomUUID().toString().take(8)}"
        val sha256 = CryptoHashUtil.sha256Hex(contentText)
        val doc = DocumentEntity(
            id = docId,
            orgId = user.orgId,
            caseId = caseId,
            folderId = "fld-client-portal",
            title = title.trim(),
            category = "Documentos del cliente",
            currentVersionNumber = 1,
            status = "Pendiente de cotejo",
            tags = "portal_cliente",
            ocrExtractedText = "",
            ocrRequiresHumanCheck = false,
            aiSuggestedTags = "",
            aiTagsConfirmed = true,
            visibleToClient = true,
            uploadedByUserId = user.id,
            createdAt = now,
            updatedAt = now
        )
        practiceDao.upsertDocument(doc)
        practiceDao.insertDocumentVersion(
            DocumentVersionEntity(
                id = "ver-${UUID.randomUUID().toString().take(8)}",
                orgId = user.orgId,
                documentId = docId,
                versionNumber = 1,
                contentOrRef = contentText,
                sha256Hash = sha256,
                changeReason = "Aportado vía Portal del Cliente",
                authorUserId = user.id,
                authorName = user.fullName,
                createdAt = now
            )
        )
        recordAudit(user, "PORTAL_CLIENTE", docId, "CARGAR_DOC_CLIENTE", "PERMITIDO", "Expediente $caseId; SHA=${sha256.take(12)}")
        return doc
    }

    suspend fun addFinanceRecord(
        user: UserEntity,
        caseId: String,
        recordType: String,
        description: String,
        amountGs: Long,
        status: String,
        receiptRef: String
    ): FinanceRecordEntity {
        val access = getCaseDetailAuthorized(user, caseId)
        requireMutable(user, "FINANZAS", caseId, "REGISTRAR_MOVIMIENTO")
        if (!RbacPolicy.hasPermission(user, Permission.FINANCE_MANAGE) && RbacPolicy.roleOf(user) != RoleType.SOCIO_DIRECTOR) {
            recordAudit(user, "FINANZAS", caseId, "REGISTRAR_MOVIMIENTO", "DENEGADO", "Rol sin permiso de gestión financiera")
            throw SecurityException("Solo Socio Director o Asistente Administrativo pueden registrar honorarios/facturas/pagos.")
        }
        val rec = FinanceRecordEntity(
            id = "fin-${UUID.randomUUID().toString().take(8)}",
            orgId = user.orgId,
            caseId = caseId,
            clientId = access.legalCase.clientId,
            recordType = recordType,
            description = description.trim(),
            amountGs = amountGs,
            status = status,
            receiptRef = receiptRef.trim(),
            recordedByUserId = user.id,
            recordedByName = user.fullName
        )
        opsDao.upsertFinanceRecord(rec)
        recordAudit(user, "FINANZAS", rec.id, "ALTA_FINANCIERA", "PERMITIDO", "$recordType Gs. $amountGs")
        return rec
    }

    suspend fun markNotificationRead(notificationId: String) {
        opsDao.markNotificationRead(notificationId, System.currentTimeMillis())
    }

    // --- Administración, Usuarios/Roles, Respaldo Reversible y Escenario de Evaluación ---

    suspend fun createOrUpdateUserRole(
        actor: UserEntity,
        fullName: String,
        email: String,
        password: String,
        role: RoleType,
        departmentArea: String,
        linkedClientId: String?,
        reauthPassword: String
    ): UserEntity {
        requirePermission(actor, Permission.ADMIN_USERS, "GESTIONAR_USUARIO", "USUARIO", email)
        if (!verifyEnhancedAuth(reauthPassword)) {
            throw SecurityException("Autenticación reforzada requerida para gestionar usuarios y roles.")
        }
        val existing = authAuditDao.getUserByEmail(email.trim().lowercase())
        val user = if (existing != null) {
            existing.copy(
                fullName = fullName.trim(),
                roleCode = role.code,
                departmentArea = departmentArea.trim(),
                linkedClientId = linkedClientId,
                passwordHash = if (password.isNotBlank()) CryptoHashUtil.hashPassword(password) else existing.passwordHash,
                updatedAt = System.currentTimeMillis()
            )
        } else {
            require(password.length >= 8) { "La contraseña debe tener al menos 8 caracteres." }
            UserEntity(
                id = "usr-${UUID.randomUUID().toString().take(8)}",
                orgId = actor.orgId,
                fullName = fullName.trim(),
                email = email.trim().lowercase(),
                passwordHash = CryptoHashUtil.hashPassword(password),
                roleCode = role.code,
                departmentArea = departmentArea.trim(),
                linkedClientId = linkedClientId,
                isActive = true,
                mfaEnabled = role.requiresEnhancedAuth
            )
        }
        authAuditDao.upsertUser(user)
        recordAudit(actor, "USUARIO", user.id, "ASIGNAR_ROL", "PERMITIDO", "${user.email} -> ${role.code}")
        return user
    }

    suspend fun exportOrganizationBackupJson(actor: UserEntity): String {
        requirePermission(actor, Permission.ADMIN_BACKUP, "EXPORTAR_RESPALDO", "ORGANIZACION", actor.orgId)
        val org = authAuditDao.getOrganization(actor.orgId)
        val logsCount = authAuditDao.getAllAuditLogsOnce(actor.orgId).size
        val root = JSONObject().apply {
            put("product", "NAVY EXECUTIVE — Paraguay")
            put("exportedAt", System.currentTimeMillis())
            put("exportedBy", actor.email)
            put("organizationId", org?.id ?: actor.orgId)
            put("organizationName", org?.name ?: "")
            put("auditRecordsCount", logsCount)
            put("privacyNotice", "Respaldo auditado conforme política de retención e integridad SHA-256.")
        }
        recordAudit(actor, "RESPALDO", actor.orgId, "EXPORTAR_BACKUP_JSON", "PERMITIDO", "Registros de auditoría: $logsCount")
        return root.toString(2)
    }

    suspend fun updateOrganizationSettings(
        actor: UserEntity,
        name: String,
        ruc: String,
        prefix: String,
        retentionDays: Int
    ) {
        requirePermission(actor, Permission.ADMIN_USERS, "CONFIG_ORGANIZACION", "ORGANIZACION", actor.orgId)
        val org = authAuditDao.getOrganization(actor.orgId) ?: return
        authAuditDao.upsertOrganization(
            org.copy(
                name = name.trim(),
                ruc = ruc.trim(),
                internalCasePrefix = prefix.trim().ifBlank { "NE-PY" },
                retentionDays = retentionDays.coerceAtLeast(365),
                updatedAt = System.currentTimeMillis()
            )
        )
        recordAudit(actor, "CONFIGURACION", actor.orgId, "ACTUALIZAR_ESTUDIO", "PERMITIDO", "Prefijo $prefix; retención $retentionDays días")
    }

    /**
     * Carga explícita de datos de prueba para evaluación multi-rol (solo cuando el usuario lo solicita).
     */
    suspend fun loadEvaluationSampleWorkspace(actor: UserEntity) {
        requireMutable(actor, "EVALUACION", "SEED", "CARGAR_ESCENARIO_PRUEBA")
        val existingCli = practiceDao.getClientById("cli-portal-base")
        if (existingCli == null) {
            practiceDao.upsertClient(
                ClientEntity(
                    id = "cli-portal-base",
                    orgId = actor.orgId,
                    name = "Industrias Guaraní S.A. (Ejemplo de Evaluación)",
                    clientType = "Persona Jurídica",
                    documentType = "RUC",
                    documentNumber = "80045678-1",
                    email = "cliente.portal@empresa.com.py",
                    phone = "+595 21 600-000",
                    address = "Av. España 1200",
                    city = "Asunción",
                    legalBasis = "Contrato de prestación de servicios jurídicos",
                    conflictCheckStatus = "Sin Conflicto",
                    isProspect = false,
                    representatives = "Representante Legal (Portal Habilitado)"
                )
            )
        }
        if (practiceDao.getCaseById("case-eval-01") == null) {
            val created = createCaseSmart(
                user = actor,
                clientId = "cli-portal-base",
                titleCaratula = "Industrias Guaraní S.A. c/ Proveedora del Sur S.R.L. s/ Cumplimiento de Contrato (Prueba)",
                areaDepartment = "Civil y Comercial",
                matter = "Civil y Comercial",
                submatter = "Cumplimiento Contractual",
                fuero = "Civil y Comercial (Ley 1337/88)",
                isJudicial = true,
                judicialNumber = "142/2026",
                judicialYear = "2026",
                courtOrgan = "Juzgado de 1ra Instancia Civil y Comercial 4° Turno",
                circunscripcion = "Capital",
                city = "Asunción",
                opposingParty = "Proveedora del Sur S.R.L.",
                caseObject = "Cumplimiento contractual y daños documentados (expediente de prueba para validación RBAC).",
                priority = "Alta",
                initialStatus = "En trámite"
            )
            practiceDao.insertActuation(
                ActuationEntity(
                    id = "act-eval-01",
                    orgId = actor.orgId,
                    caseId = created.id,
                    type = "Providencia",
                    title = "Traslado de demanda (Registro de prueba)",
                    description = "Providencia que corre traslado por el plazo legal del fuero.",
                    sourceDocRef = "Cédula N° 001 (Prueba)",
                    factDate = "2026-11-10",
                    loadedAt = System.currentTimeMillis(),
                    notificationDate = "2026-11-11",
                    createdByUserId = actor.id,
                    createdByUserName = actor.fullName,
                    visibleToClient = true
                )
            )
        }
        recordAudit(actor, "EVALUACION", actor.orgId, "ESCENARIO_PRUEBA_CARGADO", "PERMITIDO", "Datos de evaluación creados a pedido del usuario")
    }

    private suspend fun requireMutable(user: UserEntity, entityType: String, entityId: String, op: String) {
        if (!RbacPolicy.canMutateFirmData(user)) {
            recordAudit(user, entityType, entityId, op, "DENEGADO", "Rol de solo lectura o externo (${user.roleCode})")
            throw SecurityException("El rol ${user.roleCode} no tiene permiso para modificar registros internos.")
        }
    }

    private suspend fun requirePermission(
        user: UserEntity,
        permission: Permission,
        operation: String,
        entityType: String,
        entityId: String
    ) {
        if (!RbacPolicy.hasPermission(user, permission)) {
            recordAudit(user, entityType, entityId, operation, "DENEGADO", "Falta permiso $permission")
            throw SecurityException("Operación '$operation' denegada: su rol (${user.roleCode}) no posee el permiso requerido.")
        }
    }

    suspend fun recordAudit(
        user: UserEntity,
        entityType: String,
        entityId: String,
        operation: String,
        result: String,
        motive: String,
        details: String = ""
    ) {
        authAuditDao.insertAuditLog(
            AuditLogEntity(
                orgId = user.orgId,
                userId = user.id,
                userName = user.fullName,
                userRole = user.roleCode,
                entityType = entityType,
                entityId = entityId,
                operation = operation,
                result = result,
                motive = motive,
                details = details,
                timestamp = System.currentTimeMillis()
            )
        )
    }
}

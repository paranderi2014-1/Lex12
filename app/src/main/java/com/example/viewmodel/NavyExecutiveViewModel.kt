package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.ActuationEntity
import com.example.data.db.AgendaEventEntity
import com.example.data.db.AppDatabase
import com.example.data.db.AuditLogEntity
import com.example.data.db.CaseRelationEntity
import com.example.data.db.CaseTeamEntity
import com.example.data.db.ClientEntity
import com.example.data.db.ClientPortalMessageEntity
import com.example.data.db.DeadlineRecordEntity
import com.example.data.db.DocumentEntity
import com.example.data.db.DocumentVersionEntity
import com.example.data.db.EvidenceEntity
import com.example.data.db.FinanceRecordEntity
import com.example.data.db.InternalCommentEntity
import com.example.data.db.JudicialResolutionEntity
import com.example.data.db.LegalCaseEntity
import com.example.data.db.NormativeDocumentEntity
import com.example.data.db.NormativeSourceEntity
import com.example.data.db.NormativeUnitEntity
import com.example.data.db.NotificationEntity
import com.example.data.db.OrganizationEntity
import com.example.data.db.TaskEntity
import com.example.data.db.UserEntity
import com.example.data.legal.DeadlineCalculationInput
import com.example.data.legal.DeadlineCalculationResult
import com.example.data.legal.DeadlineEngine
import com.example.data.legal.LexiaChatEngine
import com.example.data.model.LexiaChatMessage
import com.example.data.model.MessageSender
import com.example.data.repository.CaseAccessResult
import com.example.data.repository.FirmRepository
import com.example.data.repository.LegalCorpusRepository
import com.example.data.security.NavyModule
import com.example.data.security.RbacPolicy
import com.example.data.security.RoleType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class NavyExecutiveViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val firmRepository = FirmRepository(db)
    val corpusRepository = LegalCorpusRepository(db.legalCorpusDao())

    val currentUser: StateFlow<UserEntity?> = firmRepository.currentUser

    private val _isDarkTheme = MutableStateFlow(false) // Light Corporate Navy Executive por defecto; conmutable
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _activeModule = MutableStateFlow(NavyModule.DASHBOARD)
    val activeModule: StateFlow<NavyModule> = _activeModule.asStateFlow()

    private val _selectedCaseId = MutableStateFlow<String?>(null)
    val selectedCaseId: StateFlow<String?> = _selectedCaseId.asStateFlow()

    private val _selectedCaseAccess = MutableStateFlow<CaseAccessResult?>(null)
    val selectedCaseAccess: StateFlow<CaseAccessResult?> = _selectedCaseAccess.asStateFlow()

    private val _selectedCaseTab = MutableStateFlow(0)
    val selectedCaseTab: StateFlow<Int> = _selectedCaseTab.asStateFlow()

    private val _globalSearchQuery = MutableStateFlow("")
    val globalSearchQuery: StateFlow<String> = _globalSearchQuery.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _lastDeadlinePreview = MutableStateFlow<DeadlineCalculationResult?>(null)
    val lastDeadlinePreview: StateFlow<DeadlineCalculationResult?> = _lastDeadlinePreview.asStateFlow()

    private val _lastBackupJson = MutableStateFlow<String?>(null)
    val lastBackupJson: StateFlow<String?> = _lastBackupJson.asStateFlow()

    private val _ragMessages = MutableStateFlow(listOf(LexiaChatEngine.createInitialWelcomeMessage()))
    val ragMessages: StateFlow<List<LexiaChatMessage>> = _ragMessages.asStateFlow()

    private val _isRagThinking = MutableStateFlow(false)
    val isRagThinking: StateFlow<Boolean> = _isRagThinking.asStateFlow()

    val organization: StateFlow<OrganizationEntity?> = firmRepository.observeOrganization()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val authorizedCases: StateFlow<List<LegalCaseEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else firmRepository.observeAuthorizedCases(user)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val authorizedClients: StateFlow<List<ClientEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else firmRepository.observeAuthorizedClients(user)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val authorizedDocuments: StateFlow<List<DocumentEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else firmRepository.observeAuthorizedDocuments(user)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else firmRepository.observeTasks(user)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val agendaEvents: StateFlow<List<AgendaEventEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else firmRepository.observeAgenda(user)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deadlines: StateFlow<List<DeadlineRecordEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else firmRepository.observeDeadlines(user)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else firmRepository.observeNotifications(user)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val finances: StateFlow<List<FinanceRecordEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else firmRepository.observeFinances(user)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val usersList: StateFlow<List<UserEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else firmRepository.observeUsers(user)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else firmRepository.observeAuditLogs(user)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clientPortalMessages: StateFlow<List<ClientPortalMessageEntity>> = currentUser.flatMapLatest { user ->
        val clientId = user?.linkedClientId
        if (user == null || clientId == null) flowOf(emptyList()) else firmRepository.observeClientPortalMessages(user, clientId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Case-contextual streams
    val selectedCaseActuations: StateFlow<List<ActuationEntity>> = _selectedCaseId.flatMapLatest { cid ->
        val user = currentUser.value
        if (cid == null || user == null) emptyFlow() else firmRepository.observeCaseActuations(user, cid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedCaseTeam: StateFlow<List<CaseTeamEntity>> = _selectedCaseId.flatMapLatest { cid ->
        if (cid == null) emptyFlow() else firmRepository.observeCaseTeam(cid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedCaseEvidences: StateFlow<List<EvidenceEntity>> = _selectedCaseId.flatMapLatest { cid ->
        if (cid == null) emptyFlow() else firmRepository.observeCaseEvidences(cid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedCaseRelations: StateFlow<List<CaseRelationEntity>> = _selectedCaseId.flatMapLatest { cid ->
        if (cid == null) emptyFlow() else firmRepository.observeCaseRelations(cid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedCaseInternalComments: StateFlow<List<InternalCommentEntity>> = _selectedCaseId.flatMapLatest { cid ->
        val user = currentUser.value
        if (cid == null || user == null) emptyFlow() else firmRepository.observeInternalComments(user, cid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Corpus Normativo Oficial Paraguay
    val normativeSources: StateFlow<List<NormativeSourceEntity>> = corpusRepository.observeSources()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val normativeDocuments: StateFlow<List<NormativeDocumentEntity>> = corpusRepository.observeDocuments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val judicialResolutions: StateFlow<List<JudicialResolutionEntity>> = corpusRepository.observeResolutions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedCorpusDocId = MutableStateFlow<String?>(null)
    val selectedCorpusDocUnits: StateFlow<List<NormativeUnitEntity>> = _selectedCorpusDocId.flatMapLatest { docId ->
        if (docId == null) flowOf(emptyList()) else corpusRepository.observeUnitsForDoc(docId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedDocVersionsId = MutableStateFlow<String?>(null)
    val selectedDocumentVersions: StateFlow<List<DocumentVersionEntity>> = _selectedDocVersionsId.flatMapLatest { docId ->
        if (docId == null) flowOf(emptyList()) else firmRepository.observeDocumentVersions(docId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            firmRepository.initializeDatabase()
            currentUser.value?.let { alignModuleForUser(it) }
        }
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun setDarkTheme(dark: Boolean) {
        _isDarkTheme.value = dark
    }

    fun updateGlobalSearch(query: String) {
        _globalSearchQuery.value = query
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
        _authError.value = null
    }

    fun navigateToModule(module: NavyModule) {
        val user = currentUser.value ?: return
        val allowed = RbacPolicy.visibleModulesFor(user)
        if (module !in allowed) {
            _feedbackMessage.value = "Acceso denegado: módulo no autorizado para rol ${RbacPolicy.roleOf(user).displayName}."
            return
        }
        if (module != NavyModule.EXPEDIENTES) {
            _selectedCaseId.value = null
            _selectedCaseAccess.value = null
        }
        _activeModule.value = module
    }

    fun openCase(caseId: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            runCatching {
                firmRepository.getCaseDetailAuthorized(user, caseId)
            }.onSuccess { access ->
                _selectedCaseAccess.value = access
                _selectedCaseId.value = caseId
                _activeModule.value = NavyModule.EXPEDIENTES
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "No autorizado para abrir este expediente."
            }
        }
    }

    fun closeCaseDetail() {
        _selectedCaseId.value = null
        _selectedCaseAccess.value = null
    }

    fun selectContextCaseOnly(caseId: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            runCatching { firmRepository.getCaseDetailAuthorized(user, caseId) }
                .onSuccess {
                    _selectedCaseAccess.value = it
                    _selectedCaseId.value = caseId
                }
        }
    }

    fun selectCaseTab(index: Int) {
        _selectedCaseTab.value = index
    }

    fun selectDocumentVersions(docId: String?) {
        _selectedDocVersionsId.value = docId
    }

    fun selectCorpusDoc(docId: String?) {
        _selectedCorpusDocId.value = docId
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isBusy.value = true
            _authError.value = null
            val res = firmRepository.authenticate(email, password)
            _isBusy.value = false
            res.onSuccess { user ->
                alignModuleForUser(user)
                _feedbackMessage.value = "Sesión iniciada: ${user.fullName} (${RbacPolicy.roleOf(user).displayName})"
            }.onFailure { err ->
                _authError.value = err.message ?: "Error de autenticación"
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            firmRepository.logout()
            _selectedCaseId.value = null
            _selectedCaseAccess.value = null
            _activeModule.value = NavyModule.DASHBOARD
        }
    }

    private fun alignModuleForUser(user: UserEntity) {
        val allowed = RbacPolicy.visibleModulesFor(user)
        if (_activeModule.value !in allowed && allowed.isNotEmpty()) {
            _activeModule.value = allowed.first()
        }
    }

    // --- Operaciones de Dominio ---

    fun loadSampleWorkspace() {
        val user = currentUser.value ?: return
        launchGuarded("Escenario de evaluación cargado en Room.") {
            firmRepository.loadEvaluationSampleWorkspace(user)
        }
    }

    fun createClient(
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
    ) {
        val user = currentUser.value ?: return
        launchGuarded("Cliente registrado con trazabilidad.") {
            firmRepository.createClient(
                user, name, clientType, documentType, documentNumber,
                email, phone, address, city, legalBasis, conflictCheckStatus,
                conflictNotes, isProspect, representatives
            )
        }
    }

    fun openCaseSmart(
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
    ) {
        val user = currentUser.value ?: return
        launchGuarded("Expediente abierto con carpeta, equipo y tarea inicial.") {
            val created = firmRepository.createCaseSmart(
                user, clientId, titleCaratula, areaDepartment, matter, submatter,
                fuero, isJudicial, judicialNumber, judicialYear, courtOrgan,
                circunscripcion, city, opposingParty, caseObject, priority, initialStatus
            )
            openCase(created.id)
        }
    }

    fun addActuation(
        caseId: String,
        type: String,
        title: String,
        description: String,
        factDate: String,
        notificationDate: String,
        sourceDocRef: String,
        visibleToClient: Boolean
    ) {
        val user = currentUser.value ?: return
        launchGuarded("Actuación incorporada a la cronología.") {
            firmRepository.addActuation(user, caseId, type, title, description, factDate, notificationDate, sourceDocRef, visibleToClient)
            _selectedCaseAccess.value = firmRepository.getCaseDetailAuthorized(user, caseId)
        }
    }

    fun updateCaseStrategy(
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
        val user = currentUser.value ?: return
        launchGuarded("Hoja estratégica reservada actualizada.") {
            firmRepository.updateCaseStrategy(
                user, caseId, objectives, theory, risks, proofs, plan,
                negotiation, nextMilestones, riskCriteria, riskUncertaintyLevel
            )
            _selectedCaseAccess.value = firmRepository.getCaseDetailAuthorized(user, caseId)
        }
    }

    fun closeCaseAuthorized(
        caseId: String,
        targetStatus: String,
        reason: String,
        checklist: List<String>,
        reauthPassword: String
    ) {
        val user = currentUser.value ?: return
        launchGuarded("Estado de cierre/archivo registrado con auditoría.") {
            firmRepository.closeCaseAuthorized(user, caseId, targetStatus, reason, checklist, reauthPassword)
            _selectedCaseAccess.value = firmRepository.getCaseDetailAuthorized(user, caseId)
        }
    }

    fun assignTeamMember(
        caseId: String,
        targetUser: UserEntity,
        roleInCase: String,
        canViewStrategy: Boolean,
        canViewFinances: Boolean,
        canEdit: Boolean
    ) {
        val user = currentUser.value ?: return
        launchGuarded("Miembro asignado al equipo del expediente.") {
            firmRepository.assignTeamMember(user, caseId, targetUser, roleInCase, canViewStrategy, canViewFinances, canEdit)
        }
    }

    fun addCaseRelation(sourceCaseId: String, targetCaseId: String, relationType: String, notes: String) {
        val user = currentUser.value ?: return
        launchGuarded("Expediente relacionado sin herencia de permisos.") {
            firmRepository.addCaseRelation(user, sourceCaseId, targetCaseId, relationType, notes)
        }
    }

    fun saveDocumentVersion(
        caseId: String,
        existingDocId: String?,
        title: String,
        category: String,
        contentText: String,
        changeReason: String,
        tags: String,
        ocrApplied: Boolean,
        visibleToClient: Boolean
    ) {
        val user = currentUser.value ?: return
        launchGuarded("Documento guardado sin sobrescribir versiones previas.") {
            firmRepository.createOrAddDocumentVersion(
                user, caseId, existingDocId, title, category, contentText, changeReason, tags, ocrApplied, visibleToClient
            )
        }
    }

    fun restoreDocumentVersion(documentId: String, versionNumber: Int) {
        val user = currentUser.value ?: return
        launchGuarded("Versión restaurada creando nueva revisión auditada.") {
            firmRepository.restoreDocumentVersion(user, documentId, versionNumber)
        }
    }

    fun confirmOcrAndApprove(documentId: String, approve: Boolean) {
        val user = currentUser.value ?: return
        launchGuarded("Cotejo humano de documento registrado.") {
            firmRepository.confirmOcrAndApproveDocument(user, documentId, approve)
        }
    }

    fun createShareLink(documentId: String) {
        val user = currentUser.value ?: return
        launchGuarded("Enlace privado revocable generado.") {
            firmRepository.createRevocableShareLink(user, documentId)
        }
    }

    fun revokeShareLink(documentId: String) {
        val user = currentUser.value ?: return
        launchGuarded("Enlace revocado inmediatamente.") {
            firmRepository.revokeShareLink(user, documentId)
        }
    }

    fun addEvidence(
        caseId: String,
        title: String,
        mediaType: String,
        originSource: String,
        receivedDate: String,
        description: String,
        originalRef: String
    ) {
        val user = currentUser.value ?: return
        launchGuarded("Evidencia registrada con hash SHA-256 e integridad preservada.") {
            firmRepository.addEvidence(user, caseId, title, mediaType, originSource, receivedDate, description, originalRef)
        }
    }

    fun createAgendaEvent(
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
    ) {
        val user = currentUser.value ?: return
        launchGuarded("Evento registrado en Agenda Jurídica.") {
            firmRepository.createAgendaEvent(
                user, caseId, eventType, title, dateMillis, dateDisplay, timeDisplay,
                organOrCourt, roomOrModalidad, participants, requiredDocs
            )
        }
    }

    fun rescheduleAgendaEvent(eventId: String, newDateMillis: Long, newDateDisplay: String, newTimeDisplay: String, reason: String) {
        val user = currentUser.value ?: return
        launchGuarded("Reprogramación guardada preservando fecha original.") {
            firmRepository.rescheduleAgendaEvent(user, eventId, newDateMillis, newDateDisplay, newTimeDisplay, reason)
        }
    }

    fun previewDeadline(input: DeadlineCalculationInput) {
        _lastDeadlinePreview.value = DeadlineEngine.calculate(input)
    }

    fun confirmAndSaveDeadline(
        caseId: String?,
        input: DeadlineCalculationInput
    ) {
        val user = currentUser.value ?: return
        val res = DeadlineEngine.calculate(input)
        _lastDeadlinePreview.value = res
        if (!res.canConfirm) {
            _feedbackMessage.value = "Complete el fuero, acto desencadenante y nombre del abogado confirmante."
            return
        }
        launchGuarded("Plazo confirmado y registrado en agenda procesal.") {
            firmRepository.saveConfirmedDeadline(
                user, caseId, input.fuero, input.procedureType, input.triggerAct,
                input.notificationDateIso, input.isCommonDeadline, res, input.confirmedByLawyer
            )
        }
    }

    fun createTask(
        caseId: String?,
        title: String,
        description: String,
        assignee: UserEntity,
        dueDateMillis: Long,
        dueDateDisplay: String,
        priority: String
    ) {
        val user = currentUser.value ?: return
        launchGuarded("Tarea asignada y notificada.") {
            firmRepository.createTask(user, caseId, title, description, assignee, dueDateMillis, dueDateDisplay, priority)
        }
    }

    fun updateTaskStatus(taskId: String, status: String, evidence: String) {
        val user = currentUser.value ?: return
        launchGuarded("Estado de tarea actualizado.") {
            firmRepository.updateTaskStatus(user, taskId, status, evidence)
        }
    }

    fun addInternalComment(caseId: String, category: String, message: String) {
        val user = currentUser.value ?: return
        launchGuarded("Comentario interno registrado (aislado del portal de cliente).") {
            firmRepository.addInternalComment(user, caseId, category, message)
        }
    }

    fun sendClientPortalMessage(clientId: String, caseId: String, message: String) {
        val user = currentUser.value ?: return
        launchGuarded("Mensaje enviado al canal del cliente.") {
            firmRepository.sendClientPortalMessage(user, clientId, caseId, message)
        }
    }

    fun uploadClientPortalDocument(caseId: String, title: String, contentText: String) {
        val user = currentUser.value ?: return
        launchGuarded("Documento recibido y registrado con hash SHA-256.") {
            firmRepository.uploadClientPortalDocument(user, caseId, title, contentText)
        }
    }

    fun addFinanceRecord(
        caseId: String,
        recordType: String,
        description: String,
        amountGs: Long,
        status: String,
        receiptRef: String
    ) {
        val user = currentUser.value ?: return
        launchGuarded("Registro financiero guardado con trazabilidad.") {
            firmRepository.addFinanceRecord(user, caseId, recordType, description, amountGs, status, receiptRef)
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { firmRepository.markNotificationRead(id) }
    }

    fun upsertUserRole(
        fullName: String,
        email: String,
        password: String,
        role: RoleType,
        area: String,
        linkedClientId: String?,
        reauthPassword: String
    ) {
        val actor = currentUser.value ?: return
        launchGuarded("Usuario y rol RBAC actualizados con auditoría.") {
            firmRepository.createOrUpdateUserRole(actor, fullName, email, password, role, area, linkedClientId, reauthPassword)
        }
    }

    fun generateBackupExport() {
        val actor = currentUser.value ?: return
        viewModelScope.launch {
            runCatching { firmRepository.exportOrganizationBackupJson(actor) }
                .onSuccess { json ->
                    _lastBackupJson.value = json
                    _feedbackMessage.value = "Respaldo JSON auditado generado."
                }
                .onFailure { _feedbackMessage.value = it.message }
        }
    }

    fun updateOrganizationSettings(name: String, ruc: String, prefix: String, retentionDays: Int) {
        val actor = currentUser.value ?: return
        launchGuarded("Configuración corporativa guardada.") {
            firmRepository.updateOrganizationSettings(actor, name, ruc, prefix, retentionDays)
        }
    }

    // --- Repositorio Jurídico Paraguayo & RAG ---

    fun verifySourceConnectivity(sourceId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val updated = corpusRepository.checkSourceConnectivity(sourceId)
            _isBusy.value = false
            _feedbackMessage.value = updated?.let { "${it.name}: ${it.lastCheckDetail}" }
                ?: "Fuente no encontrada"
        }
    }

    fun validateNormativeValidity(stableId: String, status: String, basis: String) {
        val actor = currentUser.value ?: return
        viewModelScope.launch {
            corpusRepository.validateDocumentValidity(actor, stableId, status, basis)
                .onSuccess {
                    firmRepository.recordAudit(actor, "CORPUS_NORMATIVO", stableId, "VALIDAR_VIGENCIA", "PERMITIDO", "$status ($basis)")
                    _feedbackMessage.value = "Estado jurídico validado por ${actor.fullName}."
                }
                .onFailure { _feedbackMessage.value = it.message }
        }
    }

    fun attemptPublishNormativeDoc(stableId: String) {
        val actor = currentUser.value ?: return
        viewModelScope.launch {
            corpusRepository.attemptPublishDocument(actor, stableId)
                .onSuccess {
                    firmRepository.recordAudit(actor, "CORPUS_NORMATIVO", stableId, "PUBLICAR_NORMA", "PERMITIDO", "Compuerta §26.8 superada")
                    _feedbackMessage.value = "Documento publicado tras superar compuerta §26.8."
                }
                .onFailure {
                    firmRepository.recordAudit(actor, "CORPUS_NORMATIVO", stableId, "PUBLICAR_NORMA", "DENEGADO", it.message ?: "Bloqueo compuerta")
                    _feedbackMessage.value = it.message
                }
        }
    }

    fun sendRagQuery(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || _isRagThinking.value) return
        val userMsg = LexiaChatMessage(
            id = UUID.randomUUID().toString(),
            sender = MessageSender.USER,
            text = trimmed
        )
        _ragMessages.value = _ragMessages.value + userMsg
        _isRagThinking.value = true
        viewModelScope.launch {
            val reply = LexiaChatEngine.queryWithRagCorpus(trimmed, corpusRepository)
            _ragMessages.value = _ragMessages.value + reply
            _isRagThinking.value = false
        }
    }

    private fun launchGuarded(successMsg: String, block: suspend () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            runCatching { block() }
                .onSuccess { _feedbackMessage.value = successMsg }
                .onFailure { err -> _feedbackMessage.value = err.message ?: "Error al procesar la operación." }
            _isBusy.value = false
        }
    }
}

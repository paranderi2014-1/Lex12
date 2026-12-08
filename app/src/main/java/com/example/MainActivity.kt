package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.security.NavyModule
import com.example.data.security.RbacPolicy
import com.example.ui.navigation.NavyShell
import com.example.ui.screens.navy.AdministracionSeguridadScreen
import com.example.ui.screens.navy.AgendaJuridicaScreen
import com.example.ui.screens.navy.AutomatizacionProcesalScreen
import com.example.ui.screens.navy.ClientesModuleScreen
import com.example.ui.screens.navy.ColaboracionInternaScreen
import com.example.ui.screens.navy.ConfiguracionScreen
import com.example.ui.screens.navy.DashboardProcesalScreen
import com.example.ui.screens.navy.ExpedienteDetailScreen
import com.example.ui.screens.navy.ExpedientesModuleScreen
import com.example.ui.screens.navy.GestionDocumentalScreen
import com.example.ui.screens.navy.LoginScreen
import com.example.ui.screens.navy.NotificacionesModuleScreen
import com.example.ui.screens.navy.PortalClienteScreen
import com.example.ui.screens.navy.ReportesInteligenciaScreen
import com.example.ui.screens.navy.TareasModuleScreen
import com.example.ui.theme.NavyExecutiveTheme
import com.example.util.configureAppCheck
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.LexViewModel
import com.example.viewmodel.NavyExecutiveViewModel

class MainActivity : ComponentActivity() {

    private val navyViewModel: NavyExecutiveViewModel by viewModels()
    private val lexViewModel: LexViewModel by viewModels()
    private val calculatorViewModel: CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val isDarkTheme by navyViewModel.isDarkTheme.collectAsStateWithLifecycle()
            NavyExecutiveTheme(darkTheme = isDarkTheme) {
                NavyExecutiveRoot(
                    navyViewModel = navyViewModel,
                    lexViewModel = lexViewModel,
                    calculatorViewModel = calculatorViewModel
                )
            }
        }
    }
}

@Composable
fun NavyExecutiveRoot(
    navyViewModel: NavyExecutiveViewModel,
    lexViewModel: LexViewModel,
    calculatorViewModel: CalculatorViewModel
) {
    val currentUser by navyViewModel.currentUser.collectAsStateWithLifecycle()
    val isDarkTheme by navyViewModel.isDarkTheme.collectAsStateWithLifecycle()
    val activeModule by navyViewModel.activeModule.collectAsStateWithLifecycle()
    val selectedCaseAccess by navyViewModel.selectedCaseAccess.collectAsStateWithLifecycle()
    val selectedCaseTab by navyViewModel.selectedCaseTab.collectAsStateWithLifecycle()
    val globalSearchQuery by navyViewModel.globalSearchQuery.collectAsStateWithLifecycle()
    val feedbackMessage by navyViewModel.feedbackMessage.collectAsStateWithLifecycle()
    val authError by navyViewModel.authError.collectAsStateWithLifecycle()
    val isBusy by navyViewModel.isBusy.collectAsStateWithLifecycle()

    val organization by navyViewModel.organization.collectAsStateWithLifecycle()
    val authorizedCases by navyViewModel.authorizedCases.collectAsStateWithLifecycle()
    val authorizedClients by navyViewModel.authorizedClients.collectAsStateWithLifecycle()
    val authorizedDocuments by navyViewModel.authorizedDocuments.collectAsStateWithLifecycle()
    val tasks by navyViewModel.tasks.collectAsStateWithLifecycle()
    val agendaEvents by navyViewModel.agendaEvents.collectAsStateWithLifecycle()
    val deadlines by navyViewModel.deadlines.collectAsStateWithLifecycle()
    val notifications by navyViewModel.notifications.collectAsStateWithLifecycle()
    val finances by navyViewModel.finances.collectAsStateWithLifecycle()
    val usersList by navyViewModel.usersList.collectAsStateWithLifecycle()
    val auditLogs by navyViewModel.auditLogs.collectAsStateWithLifecycle()
    val lastDeadlinePreview by navyViewModel.lastDeadlinePreview.collectAsStateWithLifecycle()
    val lastBackupJson by navyViewModel.lastBackupJson.collectAsStateWithLifecycle()

    val selectedCaseActuations by navyViewModel.selectedCaseActuations.collectAsStateWithLifecycle()
    val selectedCaseTeam by navyViewModel.selectedCaseTeam.collectAsStateWithLifecycle()
    val selectedCaseEvidences by navyViewModel.selectedCaseEvidences.collectAsStateWithLifecycle()
    val selectedCaseRelations by navyViewModel.selectedCaseRelations.collectAsStateWithLifecycle()
    val selectedCaseInternalComments by navyViewModel.selectedCaseInternalComments.collectAsStateWithLifecycle()
    val selectedDocVersions by navyViewModel.selectedDocumentVersions.collectAsStateWithLifecycle()
    val clientPortalMessages by navyViewModel.clientPortalMessages.collectAsStateWithLifecycle()

    val normativeSources by navyViewModel.normativeSources.collectAsStateWithLifecycle()
    val normativeDocuments by navyViewModel.normativeDocuments.collectAsStateWithLifecycle()
    val selectedCorpusDocUnits by navyViewModel.selectedCorpusDocUnits.collectAsStateWithLifecycle()
    val ragMessages by navyViewModel.ragMessages.collectAsStateWithLifecycle()
    val isRagThinking by navyViewModel.isRagThinking.collectAsStateWithLifecycle()

    val lexUiState by lexViewModel.uiState.collectAsStateWithLifecycle()
    val savedCalculations by lexViewModel.savedCalculations.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            navyViewModel.clearFeedback()
        }
    }

    LaunchedEffect(lexUiState.feedbackMessage) {
        lexUiState.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            lexViewModel.clearFeedback()
        }
    }

    val user = currentUser
    if (user == null) {
        Box(modifier = Modifier.fillMaxSize()) {
            LoginScreen(
                isDarkTheme = isDarkTheme,
                isBusy = isBusy,
                authError = authError,
                onToggleTheme = { navyViewModel.toggleTheme() },
                onLogin = { email, password -> navyViewModel.login(email, password) }
            )
        }
        return
    }

    val allowedModules = remember(user.roleCode, user.isActive) {
        RbacPolicy.visibleModulesFor(user)
    }
    val homeModule = allowedModules.firstOrNull() ?: NavyModule.DASHBOARD

    BackHandler(enabled = selectedCaseAccess == null && activeModule != homeModule) {
        navyViewModel.navigateToModule(homeModule)
    }

    val breadcrumbTail = remember(activeModule, selectedCaseAccess) {
        if (activeModule == NavyModule.EXPEDIENTES && selectedCaseAccess != null) {
            selectedCaseAccess?.legalCase?.internalNumber
        } else {
            null
        }
    }

    NavyShell(
        user = user,
        activeModule = activeModule,
        breadcrumbTail = breadcrumbTail,
        globalSearchQuery = globalSearchQuery,
        unreadNotificationsCount = notifications.count { !it.isRead },
        isDarkTheme = isDarkTheme,
        snackbarHostState = snackbarHostState,
        onModuleSelected = { navyViewModel.navigateToModule(it) },
        onSearchChange = { navyViewModel.updateGlobalSearch(it) },
        onToggleTheme = { navyViewModel.toggleTheme() },
        onOpenNotifications = { navyViewModel.navigateToModule(NavyModule.NOTIFICACIONES) },
        onLogout = { navyViewModel.logout() }
    ) {
        when (activeModule) {
            NavyModule.DASHBOARD -> DashboardProcesalScreen(
                user = user,
                cases = authorizedCases,
                clients = authorizedClients,
                tasks = tasks,
                deadlines = deadlines,
                events = agendaEvents,
                documents = authorizedDocuments,
                notifications = notifications,
                finances = finances,
                onOpenCase = { navyViewModel.openCase(it) },
                onNavigateModule = { navyViewModel.navigateToModule(it) },
                onAcknowledgeNotification = { navyViewModel.markNotificationRead(it) },
                onLoadSampleWorkspace = { navyViewModel.loadSampleWorkspace() }
            )

            NavyModule.EXPEDIENTES -> {
                val activeAccess = selectedCaseAccess
                if (activeAccess != null) {
                    val caseId = activeAccess.legalCase.id
                    ExpedienteDetailScreen(
                        user = user,
                        access = activeAccess,
                        selectedTab = selectedCaseTab,
                        actuations = selectedCaseActuations,
                        team = selectedCaseTeam,
                        evidences = selectedCaseEvidences,
                        relations = selectedCaseRelations,
                        documents = authorizedDocuments.filter { it.caseId == caseId },
                        finances = finances.filter { it.caseId == caseId },
                        allUsers = usersList,
                        allCases = authorizedCases,
                        onSelectTab = { navyViewModel.selectCaseTab(it) },
                        onBack = { navyViewModel.closeCaseDetail() },
                        onAddActuation = { type, title, desc, factDate, notifDate, ref, clientVisible ->
                            navyViewModel.addActuation(caseId, type, title, desc, factDate, notifDate, ref, clientVisible)
                        },
                        onSaveStrategy = { obj, theory, risks, proofs, plan, neg, hitos, crit, unc ->
                            navyViewModel.updateCaseStrategy(caseId, obj, theory, risks, proofs, plan, neg, hitos, crit, unc)
                        },
                        onAddFinance = { type, desc, amount, status, receipt ->
                            navyViewModel.addFinanceRecord(caseId, type, desc, amount, status, receipt)
                        },
                        onAddDocument = { title, category, content, reason, tags, ocr, clientVisible ->
                            navyViewModel.saveDocumentVersion(caseId, null, title, category, content, reason, tags, ocr, clientVisible)
                        },
                        onAddEvidence = { title, mediaType, origin, recDate, desc, ref ->
                            navyViewModel.addEvidence(caseId, title, mediaType, origin, recDate, desc, ref)
                        },
                        onAssignMember = { target, roleInCase, viewStrat, viewFin, canEdit ->
                            navyViewModel.assignTeamMember(caseId, target, roleInCase, viewStrat, viewFin, canEdit)
                        },
                        onLinkRelation = { targetCaseId, relType, notes ->
                            navyViewModel.addCaseRelation(caseId, targetCaseId, relType, notes)
                        },
                        onCloseCase = { targetStatus, reason, checklist, reauthPass ->
                            navyViewModel.closeCaseAuthorized(caseId, targetStatus, reason, checklist, reauthPass)
                        }
                    )
                } else {
                    ExpedientesModuleScreen(
                        user = user,
                        cases = authorizedCases,
                        clients = authorizedClients,
                        globalSearch = globalSearchQuery,
                        onOpenCase = { navyViewModel.openCase(it) },
                        onCreateCaseSmart = { clientId, titleCaratula, areaDept, matter, submatter, fuero, isJudicial, judicialNum, judicialYear, courtOrgan, circunscripcion, city, opposingParty, caseObject, priority, initialStatus ->
                            navyViewModel.openCaseSmart(
                                clientId, titleCaratula, areaDept, matter, submatter, fuero,
                                isJudicial, judicialNum, judicialYear, courtOrgan, circunscripcion,
                                city, opposingParty, caseObject, priority, initialStatus
                            )
                        }
                    )
                }
            }

            NavyModule.CLIENTES -> ClientesModuleScreen(
                user = user,
                clients = authorizedClients,
                cases = authorizedCases,
                globalSearch = globalSearchQuery,
                onCreateClient = { name, type, docType, docNum, email, phone, address, city, legalBasis, conflictStatus, conflictNotes, isProspect, reps ->
                    navyViewModel.createClient(name, type, docType, docNum, email, phone, address, city, legalBasis, conflictStatus, conflictNotes, isProspect, reps)
                },
                onOpenCase = { navyViewModel.openCase(it) }
            )

            NavyModule.AGENDA -> AgendaJuridicaScreen(
                user = user,
                events = agendaEvents,
                deadlines = deadlines,
                cases = authorizedCases,
                lastDeadlinePreview = lastDeadlinePreview,
                onCreateEvent = { caseId, type, title, dateMillis, dateDisplay, timeDisplay, organ, room, participants, docs ->
                    navyViewModel.createAgendaEvent(caseId, type, title, dateMillis, dateDisplay, timeDisplay, organ, room, participants, docs)
                },
                onRescheduleEvent = { eventId, newMillis, newDate, newTime, reason ->
                    navyViewModel.rescheduleAgendaEvent(eventId, newMillis, newDate, newTime, reason)
                },
                onPreviewDeadline = { navyViewModel.previewDeadline(it) },
                onConfirmDeadline = { caseId, input -> navyViewModel.confirmAndSaveDeadline(caseId, input) }
            )

            NavyModule.TAREAS -> TareasModuleScreen(
                user = user,
                tasks = tasks,
                cases = authorizedCases,
                users = usersList,
                onCreateTask = { caseId, title, desc, assignee, dueMillis, dueDisplay, priority ->
                    navyViewModel.createTask(caseId, title, desc, assignee, dueMillis, dueDisplay, priority)
                },
                onUpdateTaskStatus = { taskId, newStatus, evidence ->
                    navyViewModel.updateTaskStatus(taskId, newStatus, evidence)
                }
            )

            NavyModule.DOCUMENTOS -> GestionDocumentalScreen(
                user = user,
                documents = authorizedDocuments,
                cases = authorizedCases,
                selectedVersions = selectedDocVersions,
                globalSearch = globalSearchQuery,
                onSelectDocForVersions = { navyViewModel.selectDocumentVersions(it) },
                onSaveDocumentVersion = { caseId, existingDocId, title, category, content, reason, tags, ocr, clientVisible ->
                    navyViewModel.saveDocumentVersion(caseId, existingDocId, title, category, content, reason, tags, ocr, clientVisible)
                },
                onRestoreVersion = { docId, verNum -> navyViewModel.restoreDocumentVersion(docId, verNum) },
                onConfirmOcrAndApprove = { docId, approve -> navyViewModel.confirmOcrAndApprove(docId, approve) },
                onCreateShareLink = { navyViewModel.createShareLink(it) },
                onRevokeShareLink = { navyViewModel.revokeShareLink(it) }
            )

            NavyModule.NOTIFICACIONES -> NotificacionesModuleScreen(
                notifications = notifications,
                onMarkRead = { navyViewModel.markNotificationRead(it) }
            )

            NavyModule.COLABORACION -> ColaboracionInternaScreen(
                user = user,
                cases = authorizedCases,
                selectedCaseId = selectedCaseAccess?.legalCase?.id,
                internalComments = selectedCaseInternalComments,
                onSelectCase = { navyViewModel.selectContextCaseOnly(it) },
                onAddInternalComment = { caseId, category, msg ->
                    navyViewModel.addInternalComment(caseId, category, msg)
                }
            )

            NavyModule.REPORTES -> ReportesInteligenciaScreen(
                currentUser = user,
                cases = authorizedCases,
                deadlines = deadlines,
                agendaEvents = agendaEvents,
                tasks = tasks,
                finances = finances,
                navyViewModel = navyViewModel,
                lexUiState = lexUiState,
                lexViewModel = lexViewModel,
                calculatorViewModel = calculatorViewModel,
                savedCalculations = savedCalculations
            )

            NavyModule.PORTAL_CLIENTE -> PortalClienteScreen(
                user = user,
                cases = authorizedCases,
                documents = authorizedDocuments,
                actuations = selectedCaseActuations,
                messages = clientPortalMessages,
                onSelectCase = { navyViewModel.selectContextCaseOnly(it) },
                onUploadClientDoc = { caseId, title, content ->
                    navyViewModel.uploadClientPortalDocument(caseId, title, content)
                },
                onSendClientMessage = { clientId, caseId, msg ->
                    navyViewModel.sendClientPortalMessage(clientId, caseId, msg)
                }
            )

            NavyModule.AUTOMATIZACION -> AutomatizacionProcesalScreen(
                currentUser = user,
                cases = authorizedCases,
                sources = normativeSources,
                documents = normativeDocuments,
                selectedDocUnits = selectedCorpusDocUnits,
                ragMessages = ragMessages,
                isRagThinking = isRagThinking,
                isBusy = isBusy,
                navyViewModel = navyViewModel,
                lexUiState = lexUiState,
                lexViewModel = lexViewModel
            )

            NavyModule.ADMINISTRACION -> AdministracionSeguridadScreen(
                currentUser = user,
                users = usersList,
                auditLogs = auditLogs,
                lastBackupJson = lastBackupJson,
                organization = organization,
                navyViewModel = navyViewModel
            )

            NavyModule.CONFIGURACION -> ConfiguracionScreen(
                currentUser = user,
                organization = organization,
                isDarkTheme = isDarkTheme,
                navyViewModel = navyViewModel
            )
        }
    }
}

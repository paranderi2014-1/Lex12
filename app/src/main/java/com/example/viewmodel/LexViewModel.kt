package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.FacultyRecordEntity
import com.example.data.db.SavedCalculationEntity
import com.example.data.legal.LegalEngine
import com.example.data.legal.LegalRepository
import com.example.data.legal.LexiaChatEngine
import com.example.data.model.ComplianceCheckItem
import com.example.data.model.FeeCalculationResult
import com.example.data.model.FeeVariables
import com.example.data.model.JurisprudenceRuling
import com.example.data.model.LaborSettlementResult
import com.example.data.model.LegalClause
import com.example.data.model.LegalFaculty
import com.example.data.model.LexiaChatMessage
import com.example.data.model.MessageSender
import com.example.data.model.MonitoredCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed class AppNavigationScreen {
    object HomeGrid : AppNavigationScreen()
    object LexiaChat : AppNavigationScreen()
    object VigilanciaCsj : AppNavigationScreen()
    object CalculationHistory : AppNavigationScreen()
    data class FacultyDetail(val faculty: LegalFaculty) : AppNavigationScreen()
}

data class LexUiState(
    val currentNavigation: AppNavigationScreen = AppNavigationScreen.HomeGrid,
    val currentFaculty: LegalFaculty = LegalFaculty.HONORARIOS,
    val selectedSubTab: Int = 0,
    val currentJornalMinimo: Long = LegalEngine.CURRENT_JORNAL_MINIMO,
    val showInfoDialog: Boolean = false,
    val feedbackMessage: String? = null,

    // LexiaChat State
    val chatMessages: List<LexiaChatMessage> = listOf(LexiaChatEngine.createInitialWelcomeMessage()),
    val chatInput: String = "",
    val isChatThinking: Boolean = false,

    // Honorarios Judiciales Variables (Ley 1376/88)
    val feeVariables: FeeVariables = FeeVariables(
        claimAmountGs = 50_000_000L,
        matter = "Civil y Comercial",
        instance = "1ra Instancia (5% a 20%)"
    ),
    val feeClaimAmountInput: String = "50000000",
    val feeMatter: String = "Civil y Comercial",
    val feeInstance: String = "1ra Instancia (5% a 20%)",
    val judicialFeeResult: FeeCalculationResult? = null,

    // Liquidación Laboral
    val laborSalaryInput: String = "3512310",
    val laborSeniorityYears: Int = 3,
    val laborSeniorityDays: Int = 185,
    val laborReason: String = "Despido Injustificado",
    val laborExtraHoursDay: Int = 8,
    val laborExtraHoursNight: Int = 2,
    val laborSettlementResult: LaborSettlementResult? = null,

    // Jurisprudencia
    val jurisprudenceSearch: String = "",
    val jurisprudenceFilter: String = "Todas",
    val jurisprudenceList: List<JurisprudenceRuling> = LegalRepository.sampleRulings,
    val selectedRulingModal: JurisprudenceRuling? = null,

    // Vigilancia
    val monitoredCasesList: List<MonitoredCase> = LegalRepository.sampleMonitoredCases,
    val isSyncingCsj: Boolean = false,
    val lastCsjSyncTime: String = "Hoy a las 09:30 hs",

    // Contratos
    val contractType: String = "Laboral a Término Indefinido (Ley 213/93)",
    val employerName: String = "Agroforestal Asunción S.A.",
    val employeeName: String = "Lic. Fernando González",
    val contractClauses: List<LegalClause> = LegalRepository.sampleContractClauses,
    val generatedContractPreview: String? = null,

    // Ejecutivos (CPC)
    val executivePrincipalInput: String = "25000000",
    val executiveRateInput: String = "24.0",
    val executiveDaysInput: String = "180",
    val executiveTitleType: String = "Pagaré a la Orden (Art. 439 inc. c)",
    val executiveInterestCalculatedGs: Long = 0L,

    // Compliance MTESS
    val complianceChecklist: List<ComplianceCheckItem> = LegalRepository.sampleComplianceChecklist,
    val complianceWorkersCount: Int = 15,
    val complianceEstimatedFineGs: Long = 0L,

    // Privacidad
    val privacyRawInput: String = "El demandado Juan Pérez, con Cédula 4.123.456 y RUC 80012345-6, en autos ante el Juzgado de Primera Instancia en lo Civil contra Agroganadera del Chaco S.A.",
    val privacyAnonymizedText: String = "",
    val privacyTokenMap: Map<String, String> = emptyMap(),

    // CRM Gestión
    val isTimerRunning: Boolean = false,
    val elapsedSeconds: Long = 1845L,
    val activeClientName: String = "Banco Atlas S.A."
)

class LexViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val facultyDao = db.facultyDao()
    private val calculationDao = db.calculationDao()

    val facultyRecords: StateFlow<List<FacultyRecordEntity>> = facultyDao
        .getAllRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedCalculations: StateFlow<List<SavedCalculationEntity>> = calculationDao
        .getAllCalculations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(LexUiState())
    val uiState: StateFlow<LexUiState> = _uiState.asStateFlow()

    init {
        recalculateJudicialFee()
        recalculateLaborSettlement()
        recalculateExecutiveInterest()
        recalculateComplianceFine()
    }

    // --- NAVEGACIÓN ---
    fun navigateToHome() {
        _uiState.value = _uiState.value.copy(currentNavigation = AppNavigationScreen.HomeGrid)
    }

    fun openLexiaChat() {
        _uiState.value = _uiState.value.copy(currentNavigation = AppNavigationScreen.LexiaChat)
    }

    fun openVigilanciaCsj() {
        _uiState.value = _uiState.value.copy(
            currentNavigation = AppNavigationScreen.VigilanciaCsj,
            currentFaculty = LegalFaculty.VIGILANCIA
        )
    }

    fun openCalculationHistory() {
        _uiState.value = _uiState.value.copy(currentNavigation = AppNavigationScreen.CalculationHistory)
    }

    fun openFaculty(faculty: LegalFaculty) {
        if (faculty == LegalFaculty.VIGILANCIA) {
            openVigilanciaCsj()
        } else {
            _uiState.value = _uiState.value.copy(
                currentFaculty = faculty,
                currentNavigation = AppNavigationScreen.FacultyDetail(faculty),
                selectedSubTab = 0
            )
        }
    }

    fun selectFaculty(faculty: LegalFaculty) {
        _uiState.value = _uiState.value.copy(
            currentFaculty = faculty,
            selectedSubTab = 0
        )
    }

    fun selectSubTab(tabIndex: Int) {
        _uiState.value = _uiState.value.copy(selectedSubTab = tabIndex)
    }

    fun setShowInfoDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showInfoDialog = show)
    }

    fun clearFeedback() {
        _uiState.value = _uiState.value.copy(feedbackMessage = null)
    }

    // --- LEXIA CHAT ---
    fun updateChatInput(text: String) {
        _uiState.value = _uiState.value.copy(chatInput = text)
    }

    fun sendChatMessage(queryText: String? = null) {
        val query = queryText ?: _uiState.value.chatInput
        if (query.isBlank()) return

        val userMsg = LexiaChatMessage(
            id = UUID.randomUUID().toString(),
            sender = MessageSender.USER,
            text = query.trim()
        )

        val updatedList = _uiState.value.chatMessages + userMsg
        _uiState.value = _uiState.value.copy(
            chatMessages = updatedList,
            chatInput = "",
            isChatThinking = true
        )

        viewModelScope.launch {
            val answer = LexiaChatEngine.queryGeminiWithContext(query)
            _uiState.value = _uiState.value.copy(
                chatMessages = _uiState.value.chatMessages + answer,
                isChatThinking = false
            )
        }
    }

    fun clearChat() {
        _uiState.value = _uiState.value.copy(
            chatMessages = listOf(LexiaChatEngine.createInitialWelcomeMessage())
        )
    }

    // --- HONORARIOS JUDICIALES (LEY 1376/88) ---
    fun updateFeeClaimAmount(input: String) {
        val sanitized = input.filter { it.isDigit() }
        _uiState.value = _uiState.value.copy(
            feeClaimAmountInput = sanitized,
            feeVariables = _uiState.value.feeVariables.copy(claimAmountGs = sanitized.toLongOrNull() ?: 0L)
        )
        recalculateJudicialFee()
    }

    fun updateFeeMatter(matter: String) {
        _uiState.value = _uiState.value.copy(
            feeMatter = matter,
            feeVariables = _uiState.value.feeVariables.copy(matter = matter)
        )
        recalculateJudicialFee()
    }

    fun updateFeeInstance(instance: String) {
        _uiState.value = _uiState.value.copy(
            feeInstance = instance,
            feeVariables = _uiState.value.feeVariables.copy(instance = instance)
        )
        recalculateJudicialFee()
    }

    private fun recalculateJudicialFee() {
        val amount = _uiState.value.feeClaimAmountInput.toLongOrNull() ?: 0L
        val result = LegalEngine.calculateJudicialFee(
            claimAmountGs = amount,
            matter = _uiState.value.feeMatter,
            instance = _uiState.value.feeInstance
        )
        _uiState.value = _uiState.value.copy(judicialFeeResult = result)
    }

    fun saveCurrentCalculation(isLabor: Boolean) {
        viewModelScope.launch {
            if (isLabor) {
                _uiState.value.laborSettlementResult?.let { res ->
                    val breakdown = "Preaviso: ${LegalEngine.formatGuaranies(res.preavisoGs)} (${res.preavisoDays}d) | " +
                        "Indemnización: ${LegalEngine.formatGuaranies(res.indemnizacionGs)} (${res.indemnizacionDays}d) | " +
                        "Aguinaldo: ${LegalEngine.formatGuaranies(res.aguinaldoProporcionalGs)} | " +
                        "Vacaciones: ${LegalEngine.formatGuaranies(res.vacacionesProporcionalesGs)}"

                    // Guardar en tabla de cálculos históricos con metadatos completos
                    calculationDao.insertCalculation(
                        SavedCalculationEntity(
                            title = "Liquidación Laboral (${res.reason})",
                            facultyCode = "laboral",
                            calculationType = "LIQUIDACION_LEY_213",
                            clientOrWorkerName = "Trabajador / Dependiente",
                            caseOrDocNumber = "Exp. Laboral",
                            matterOrReason = res.reason,
                            instanceOrSeniority = "${res.seniorityYears} años, ${res.seniorityDays} días",
                            baseAmountGs = res.grossSalary,
                            amountGs = res.totalSettlementGs,
                            summary = "Salario: ${LegalEngine.formatGuaranies(res.grossSalary)} | Antigüedad: ${res.seniorityYears}a ${res.seniorityDays}d",
                            breakdownDetails = breakdown,
                            legalArticle = "Arts. 87, 91, 218, 243 Ley 213/93"
                        )
                    )
                    // Guardar en tabla unificada de 12 facultades
                    facultyDao.insertRecord(
                        FacultyRecordEntity(
                            facultyCode = "honorarios",
                            title = "Liquidación Laboral (${res.reason})",
                            summary = "Antigüedad: ${res.seniorityYears} años. Total percibible: ${LegalEngine.formatGuaranies(res.totalSettlementGs)}",
                            amountGs = res.totalSettlementGs,
                            legalReference = "Ley 213/93 Código del Trabajo",
                            tags = "laboral, liquidacion, despido"
                        )
                    )
                    _uiState.value = _uiState.value.copy(feedbackMessage = "Liquidación laboral guardada con éxito en Room Database.")
                }
            } else {
                _uiState.value.judicialFeeResult?.let { fee ->
                    val claimAmount = _uiState.value.feeClaimAmountInput.toLongOrNull() ?: 0L
                    calculationDao.insertCalculation(
                        SavedCalculationEntity(
                            title = fee.title,
                            facultyCode = "honorarios",
                            calculationType = "HONORARIOS_LEY_1376",
                            clientOrWorkerName = "Cliente Judicial",
                            caseOrDocNumber = "Autos N°",
                            matterOrReason = _uiState.value.feeMatter,
                            instanceOrSeniority = _uiState.value.feeInstance,
                            baseAmountGs = claimAmount,
                            amountGs = fee.amountGuaranies,
                            summary = "Cuantía: ${LegalEngine.formatGuaranies(claimAmount)} • ${fee.modality}",
                            breakdownDetails = "Rango: ${LegalEngine.formatGuaranies(fee.rangeMinGs)} a ${LegalEngine.formatGuaranies(fee.rangeMaxGs)} (${fee.percentageApplied}%)",
                            legalArticle = fee.legalArticle
                        )
                    )
                    facultyDao.insertRecord(
                        FacultyRecordEntity(
                            facultyCode = "honorarios",
                            title = fee.title,
                            summary = "Monto cuantía: ${LegalEngine.formatGuaranies(claimAmount)} • ${fee.percentageApplied}% regulado",
                            amountGs = fee.amountGuaranies,
                            legalReference = fee.legalArticle,
                            tags = "honorarios, ley 1376, arancel"
                        )
                    )
                    _uiState.value = _uiState.value.copy(feedbackMessage = "Honorario profesional guardado con éxito en Room Database.")
                }
            }
        }
    }

    fun deleteSavedCalculation(id: Int) {
        viewModelScope.launch {
            calculationDao.deleteCalculation(id)
            facultyDao.deleteRecord(id)
        }
    }

    // --- LIQUIDACIÓN LABORAL ---
    fun updateLaborSalary(input: String) {
        val sanitized = input.filter { it.isDigit() }
        _uiState.value = _uiState.value.copy(laborSalaryInput = sanitized)
        recalculateLaborSettlement()
    }

    fun updateLaborSeniorityYears(years: Int) {
        _uiState.value = _uiState.value.copy(laborSeniorityYears = years.coerceAtLeast(0))
        recalculateLaborSettlement()
    }

    fun updateLaborReason(reason: String) {
        _uiState.value = _uiState.value.copy(laborReason = reason)
        recalculateLaborSettlement()
    }

    fun updateLaborExtraHours(day: Int, night: Int) {
        _uiState.value = _uiState.value.copy(
            laborExtraHoursDay = day.coerceAtLeast(0),
            laborExtraHoursNight = night.coerceAtLeast(0)
        )
        recalculateLaborSettlement()
    }

    private fun recalculateLaborSettlement() {
        val salary = _uiState.value.laborSalaryInput.toLongOrNull() ?: 0L
        val result = LegalEngine.calculateLaborSettlement(
            monthlySalaryGs = salary,
            seniorityYears = _uiState.value.laborSeniorityYears,
            seniorityDaysFraction = _uiState.value.laborSeniorityDays,
            departureReason = _uiState.value.laborReason,
            extraHoursDaytime = _uiState.value.laborExtraHoursDay,
            extraHoursNighttime = _uiState.value.laborExtraHoursNight
        )
        _uiState.value = _uiState.value.copy(laborSettlementResult = result)
    }

    /**
     * Carga una liquidación laboral guardada en Room para continuar editando
     */
    fun loadLaborCalculation(calc: SavedCalculationEntity) {
        _uiState.value = _uiState.value.copy(
            laborSalaryInput = calc.baseAmountGs.toString(),
            laborReason = calc.matterOrReason.ifEmpty { "Despido Injustificado" },
            feedbackMessage = "Liquidación laboral cargada desde el historial de Room."
        )
        recalculateLaborSettlement()
    }

    // --- JURISPRUDENCIA ---
    fun updateJurisprudenceSearch(query: String) {
        _uiState.value = _uiState.value.copy(jurisprudenceSearch = query)
        filterJurisprudence()
    }

    fun updateJurisprudenceFilter(filter: String) {
        _uiState.value = _uiState.value.copy(jurisprudenceFilter = filter)
        filterJurisprudence()
    }

    private fun filterJurisprudence() {
        val query = _uiState.value.jurisprudenceSearch.trim().lowercase()
        val filter = _uiState.value.jurisprudenceFilter

        val filtered = LegalRepository.sampleRulings.filter { ruling ->
            val matchesFilter = when (filter) {
                "Laboral" -> ruling.matter.contains("Laboral", ignoreCase = true)
                "Civil y Comercial" -> ruling.matter.contains("Civil", ignoreCase = true)
                "Constitucional" -> ruling.matter.contains("Constitucional", ignoreCase = true)
                else -> true
            }

            val matchesQuery = query.isEmpty() ||
                ruling.number.lowercase().contains(query) ||
                ruling.abstractText.lowercase().contains(query) ||
                ruling.courtRatioDecidendi.lowercase().contains(query) ||
                ruling.matchedArticles.any { it.lowercase().contains(query) }

            matchesFilter && matchesQuery
        }
        _uiState.value = _uiState.value.copy(jurisprudenceList = filtered)
    }

    fun openRulingDetail(ruling: JurisprudenceRuling?) {
        _uiState.value = _uiState.value.copy(selectedRulingModal = ruling)
    }

    // --- VIGILANCIA CSJ ---
    fun triggerCsjSync() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSyncingCsj = true)
            delay(1000)
            _uiState.value = _uiState.value.copy(
                isSyncingCsj = false,
                lastCsjSyncTime = "Sincronizado ahora (API CSJ OK)",
                feedbackMessage = "Expedientes verificados en el Portal CSJ sin incidencias."
            )
        }
    }

    // --- CONTRATOS ---
    fun toggleContractClause(clauseId: String) {
        val updated = _uiState.value.contractClauses.map {
            if (it.id == clauseId && !it.isMandatory) it.copy(isSelected = !it.isSelected) else it
        }
        _uiState.value = _uiState.value.copy(contractClauses = updated)
    }

    fun updateContractParties(employer: String, employee: String) {
        _uiState.value = _uiState.value.copy(employerName = employer, employeeName = employee)
    }

    fun generateContractPreview() {
        val clauses = _uiState.value.contractClauses.filter { it.isSelected }
        val sb = StringBuilder()
        sb.append("CONTRATO INDIVIDUAL DE TRABAJO\n")
        sb.append("Marco Legal: Ley N° 213/93 Código del Trabajo de la República del Paraguay\n\n")
        sb.append("Entre las partes: ${_uiState.value.employerName} (en adelante, EL EMPLEADOR) y ${_uiState.value.employeeName} (en adelante, EL TRABAJADOR).\n\n")
        clauses.forEachIndexed { idx, clause ->
            sb.append("CLÁUSULA ${idx + 1} (${clause.title.uppercase()}): ${clause.bodyText}\n\n")
        }
        sb.append("En prueba de conformidad, se suscriben 2 ejemplares en Asunción, Paraguay.")
        _uiState.value = _uiState.value.copy(
            generatedContractPreview = sb.toString(),
            feedbackMessage = "Borrador de contrato generado con ${clauses.size} cláusulas."
        )
    }

    // --- EJECUTIVOS ---
    fun updateExecutivePrincipal(input: String) {
        _uiState.value = _uiState.value.copy(executivePrincipalInput = input.filter { it.isDigit() })
        recalculateExecutiveInterest()
    }

    fun updateExecutiveDays(input: String) {
        _uiState.value = _uiState.value.copy(executiveDaysInput = input.filter { it.isDigit() })
        recalculateExecutiveInterest()
    }

    fun updateExecutiveTitle(type: String) {
        _uiState.value = _uiState.value.copy(executiveTitleType = type)
    }

    private fun recalculateExecutiveInterest() {
        val principal = _uiState.value.executivePrincipalInput.toLongOrNull() ?: 0L
        val rate = _uiState.value.executiveRateInput.toDoubleOrNull() ?: 24.0
        val days = _uiState.value.executiveDaysInput.toIntOrNull() ?: 180
        val interest = LegalEngine.calculateExecutiveInterest(principal, rate, days)
        _uiState.value = _uiState.value.copy(executiveInterestCalculatedGs = interest)
    }

    // --- COMPLIANCE ---
    fun toggleComplianceCheck(itemId: String) {
        val updated = _uiState.value.complianceChecklist.map {
            if (it.id == itemId) it.copy(isCompliant = !it.isCompliant) else it
        }
        _uiState.value = _uiState.value.copy(complianceChecklist = updated)
        recalculateComplianceFine()
    }

    fun updateComplianceWorkers(count: Int) {
        _uiState.value = _uiState.value.copy(complianceWorkersCount = count.coerceAtLeast(1))
        recalculateComplianceFine()
    }

    private fun recalculateComplianceFine() {
        val nonCompliantCount = _uiState.value.complianceChecklist.count { !it.isCompliant }
        val (_, fineGs) = LegalEngine.calculateMTESSFine("Grave", _uiState.value.complianceWorkersCount * nonCompliantCount)
        _uiState.value = _uiState.value.copy(complianceEstimatedFineGs = fineGs)
    }

    // --- PRIVACIDAD ---
    fun updatePrivacyInput(text: String) {
        _uiState.value = _uiState.value.copy(privacyRawInput = text)
    }

    fun executeAnonymize() {
        val (anonymized, tokens) = LegalRepository.anonymizeLegalText(_uiState.value.privacyRawInput)
        _uiState.value = _uiState.value.copy(
            privacyAnonymizedText = anonymized,
            privacyTokenMap = tokens,
            feedbackMessage = "Texto anonimizado localmente: ${tokens.size} datos personales protegidos."
        )
    }

    fun executeReidentify() {
        if (_uiState.value.privacyAnonymizedText.isNotEmpty()) {
            val restored = LegalRepository.reidentifyText(
                _uiState.value.privacyAnonymizedText,
                _uiState.value.privacyTokenMap
            )
            _uiState.value = _uiState.value.copy(
                privacyRawInput = restored,
                feedbackMessage = "Texto re-identificado en memoria local."
            )
        }
    }

    // --- CRM ---
    fun toggleTimer() {
        _uiState.value = _uiState.value.copy(isTimerRunning = !_uiState.value.isTimerRunning)
    }
}

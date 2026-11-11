package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.FacultyRecordEntity
import com.example.data.db.SavedCalculationEntity
import com.example.data.legal.LegalEngine
import com.example.data.model.FeeCalculationResult
import com.example.data.model.FeeVariables
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val variables: FeeVariables = FeeVariables(
        claimAmountGs = 50_000_000L,
        matter = "Civil y Comercial",
        instance = "1ra Instancia (5% a 20%)",
        clientName = "Estudio Jurídico & Asociados",
        caseNumber = "452/2026"
    ),
    val claimAmountInput: String = "50000000",
    val matter: String = "Civil y Comercial",
    val instance: String = "1ra Instancia (5% a 20%)",
    val clientName: String = "",
    val caseNumber: String = "",
    val jornalesCount: Int = 30, // Para trámites sin cuantía (Art. 44 Ley 1376/88)
    val isExtraordinaryWork: Boolean = false,
    val calculationResult: FeeCalculationResult? = null,
    val currentJornalMinimo: Long = LegalEngine.CURRENT_JORNAL_MINIMO,
    val feedbackMessage: String? = null
)

/**
 * ViewModel dedicado exclusivamente para la gestión de variables de la Ley 1376/88
 * y el cálculo de honorarios profesionales de abogados y procuradores en Paraguay.
 */
class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val facultyDao = db.facultyDao()
    private val calculationDao = db.calculationDao()

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        performCalculation()
    }

    fun updateClaimAmount(input: String) {
        val sanitized = input.filter { it.isDigit() }
        _uiState.value = _uiState.value.copy(
            claimAmountInput = sanitized,
            variables = _uiState.value.variables.copy(claimAmountGs = sanitized.toLongOrNull() ?: 0L)
        )
        performCalculation()
    }

    fun updateMatter(matter: String) {
        _uiState.value = _uiState.value.copy(
            matter = matter,
            variables = _uiState.value.variables.copy(matter = matter)
        )
        performCalculation()
    }

    fun updateInstance(instance: String) {
        _uiState.value = _uiState.value.copy(
            instance = instance,
            variables = _uiState.value.variables.copy(instance = instance)
        )
        performCalculation()
    }

    fun updateClientName(name: String) {
        _uiState.value = _uiState.value.copy(
            clientName = name,
            variables = _uiState.value.variables.copy(clientName = name)
        )
    }

    fun updateCaseNumber(number: String) {
        _uiState.value = _uiState.value.copy(
            caseNumber = number,
            variables = _uiState.value.variables.copy(caseNumber = number)
        )
    }

    fun updateJornalesCount(count: Int) {
        _uiState.value = _uiState.value.copy(jornalesCount = count.coerceAtLeast(1))
        performCalculation()
    }

    fun toggleExtraordinaryWork() {
        _uiState.value = _uiState.value.copy(isExtraordinaryWork = !_uiState.value.isExtraordinaryWork)
        performCalculation()
    }

    fun clearFeedback() {
        _uiState.value = _uiState.value.copy(feedbackMessage = null)
    }

    fun performCalculation() {
        val claimAmount = _uiState.value.claimAmountInput.toLongOrNull() ?: 0L
        val matter = _uiState.value.matter
        val instance = _uiState.value.instance
        val extraordinary = _uiState.value.isExtraordinaryWork

        val result = if (instance == "Sin Cuantía (Arts. 44 y ss.)") {
            val totalGs = _uiState.value.jornalesCount * LegalEngine.CURRENT_JORNAL_MINIMO
            val adjusted = if (extraordinary) (totalGs * 1.30).toLong() else totalGs
            FeeCalculationResult(
                title = "Honorario por Actuación sin Cuantía ($matter)",
                amountGuaranies = adjusted,
                percentageApplied = 0.0,
                rangeMinGs = (_uiState.value.jornalesCount * LegalEngine.CURRENT_JORNAL_MINIMO),
                rangeMaxGs = (_uiState.value.jornalesCount * LegalEngine.CURRENT_JORNAL_MINIMO * 2),
                legalArticle = "Arts. 44 y ss. Ley 1376/88 (${_uiState.value.jornalesCount} Jornales Mínimos)",
                modality = "Jornales fijos legales (Gs. ${LegalEngine.CURRENT_JORNAL_MINIMO}/día)",
                detailNotes = if (extraordinary) "Incluye recargo del 30% por labor compleja." else "Base legal sin cuantía pecuniaria."
            )
        } else {
            val baseResult = LegalEngine.calculateJudicialFee(
                claimAmountGs = claimAmount,
                matter = matter,
                instance = instance
            )
            if (extraordinary) {
                baseResult.copy(
                    amountGuaranies = (baseResult.amountGuaranies * 1.30).toLong(),
                    percentageApplied = baseResult.percentageApplied * 1.30,
                    detailNotes = "${baseResult.detailNotes} (Con recargo por labor extraordinaria)."
                )
            } else {
                baseResult
            }
        }

        _uiState.value = _uiState.value.copy(calculationResult = result)
    }

    fun saveCalculationToRoom() {
        val result = _uiState.value.calculationResult ?: return
        viewModelScope.launch {
            val title = if (_uiState.value.clientName.isNotBlank()) {
                "${result.title} - ${_uiState.value.clientName}"
            } else {
                result.title
            }

            val claimAmount = _uiState.value.claimAmountInput.toLongOrNull() ?: 0L

            // Guardar en la tabla unificada de las 12 facultades en Room
            facultyDao.insertRecord(
                FacultyRecordEntity(
                    facultyCode = "honorarios",
                    title = title,
                    summary = "Cuantía: ${LegalEngine.formatGuaranies(claimAmount)} • ${result.modality}",
                    amountGs = result.amountGuaranies,
                    legalReference = result.legalArticle,
                    tags = "ley 1376/88, arancel, ${_uiState.value.matter.lowercase()}"
                )
            )

            // Guardar en tabla de cálculos históricos con metadatos completos
            calculationDao.insertCalculation(
                SavedCalculationEntity(
                    title = title,
                    facultyCode = "honorarios",
                    calculationType = "HONORARIOS_LEY_1376",
                    clientOrWorkerName = _uiState.value.clientName,
                    caseOrDocNumber = _uiState.value.caseNumber,
                    matterOrReason = _uiState.value.matter,
                    instanceOrSeniority = _uiState.value.instance,
                    baseAmountGs = claimAmount,
                    amountGs = result.amountGuaranies,
                    summary = "Cuantía: ${LegalEngine.formatGuaranies(claimAmount)} | Instancia: ${_uiState.value.instance}",
                    breakdownDetails = "Rango estimado: ${LegalEngine.formatGuaranies(result.rangeMinGs)} a ${LegalEngine.formatGuaranies(result.rangeMaxGs)} (${result.percentageApplied}%)",
                    legalArticle = result.legalArticle
                )
            )

            _uiState.value = _uiState.value.copy(
                feedbackMessage = "Honorario profesional guardado con éxito en Room Database (Modo Offline)."
            )
        }
    }

    /**
     * Carga un cálculo del historial de Room de vuelta en la calculadora interactiva
     */
    fun loadCalculationFromHistory(calculation: SavedCalculationEntity) {
        _uiState.value = _uiState.value.copy(
            claimAmountInput = calculation.baseAmountGs.toString(),
            matter = calculation.matterOrReason.ifEmpty { "Civil y Comercial" },
            instance = calculation.instanceOrSeniority.ifEmpty { "1ra Instancia (5% a 20%)" },
            clientName = calculation.clientOrWorkerName,
            caseNumber = calculation.caseOrDocNumber,
            feedbackMessage = "Cálculo cargado desde el historial para continuar editando."
        )
        performCalculation()
    }
}

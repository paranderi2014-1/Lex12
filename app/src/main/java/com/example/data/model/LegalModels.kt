package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Las 12 Facultades Legales de LEX IA Paraguay + Vista Técnica Cloud
 */
enum class LegalFaculty(
    val code: String,
    val title: String,
    val subtitle: String,
    val normReference: String,
    val icon: ImageVector,
    val badge: String = ""
) {
    HONORARIOS(
        code = "honorarios",
        title = "Honorarios",
        subtitle = "Cálculos y Aranceles",
        normReference = "Ley 1376/88 & Ley 213/93",
        icon = Icons.Default.Calculate,
        badge = "88+ Actuaciones"
    ),
    JURISPRUDENCIA(
        code = "jurisprudencia",
        title = "Jurisprudencia",
        subtitle = "Investigación CSJ",
        normReference = "Fallos A. y S. Reales",
        icon = Icons.Default.AccountBalance,
        badge = "3.000+ Fallos"
    ),
    VIGILANCIA(
        code = "vigilancia",
        title = "Vigilancia",
        subtitle = "Monitoreo Judicial",
        normReference = "Alertas 7:01, 9:30, 13:01",
        icon = Icons.Default.NotificationsActive,
        badge = "API Directa"
    ),
    CONTRATOS(
        code = "contratos",
        title = "Contratos",
        subtitle = "Gestión Contractual",
        normReference = "Código Civil & C.T.",
        icon = Icons.Default.Description,
        badge = "92 Cláusulas"
    ),
    EJECUTIVOS(
        code = "ejecutivos",
        title = "Ejecutivos",
        subtitle = "Cobranzas y Títulos",
        normReference = "Arts. 439 - 466 C.P.C.",
        icon = Icons.Default.Gavel,
        badge = "Plazos CPC"
    ),
    COMPLIANCE(
        code = "compliance",
        title = "Compliance",
        subtitle = "Auditoría Laboral",
        normReference = "Protocolo MTESS",
        icon = Icons.Default.Shield,
        badge = "Dec. 1989/24"
    ),
    LITIGIOS_LABORALES(
        code = "litigios",
        title = "Litigios",
        subtitle = "Tablero Procesal",
        normReference = "Código Procesal Laboral",
        icon = Icons.AutoMirrored.Filled.Rule,
        badge = "Audiencias"
    ),
    PREDICCION(
        code = "prediccion",
        title = "Predicción",
        subtitle = "Análisis Predictivo",
        normReference = "Intervalo de Confianza",
        icon = Icons.Default.Analytics,
        badge = "IA Segunda Inst."
    ),
    GESTION(
        code = "gestion",
        title = "Gestión CRM",
        subtitle = "Fichas & Time-Tracking",
        normReference = "Honorarios por Hora",
        icon = Icons.Default.Timer,
        badge = "Cronómetro"
    ),
    ESCRITOS(
        code = "escritos",
        title = "Escritos",
        subtitle = "Documentos y Demandas",
        normReference = "Plantillas Jurídicas",
        icon = Icons.Default.Assignment,
        badge = "Automatizado"
    ),
    REVISION(
        code = "revision",
        title = "Revisión",
        subtitle = "E-Discovery Acervos",
        normReference = "Clasificación IA",
        icon = Icons.Default.FindInPage,
        badge = "Documental"
    ),
    PRIVACIDAD(
        code = "privacidad",
        title = "Privacidad",
        subtitle = "Anonimizador Local",
        normReference = "Ley 7593/25 y PII",
        icon = Icons.Default.Lock,
        badge = "Zero-Cloud PII"
    ),
    ARQUITECTURA_CLOUD(
        code = "arquitectura",
        title = "Arquitectura",
        subtitle = "Microservicios & K8s",
        normReference = "Blueprint Multi-Región",
        icon = Icons.Default.CloudQueue,
        badge = "DevOps"
    )
}

/**
 * Variables legales para cálculo de honorarios (Ley 1376/88)
 */
data class FeeVariables(
    val claimAmountGs: Long,
    val matter: String, // "Civil y Comercial", "Laboral", "Ejecutivo", "Sucesorio", "Sin Cuantía"
    val instance: String, // "1ra Instancia (5% a 20%)", "2da Instancia (25%-35%)", "Juicio Ejecutivo (Art. 34)", "Sin Cuantía (Jornales)"
    val clientName: String = "",
    val caseNumber: String = ""
)

/**
 * Resultado del cálculo de honorarios (Ley 1376/88)
 */
data class FeeCalculationResult(
    val title: String,
    val amountGuaranies: Long,
    val percentageApplied: Double,
    val rangeMinGs: Long,
    val rangeMaxGs: Long,
    val legalArticle: String,
    val modality: String,
    val detailNotes: String
)

/**
 * Calculo de Liquidacion Laboral (Ley 213/93)
 */
data class LaborSettlementResult(
    val grossSalary: Long,
    val dailySalary: Long,
    val entryDate: String,
    val exitDate: String,
    val seniorityYears: Int,
    val seniorityDays: Int,
    val reason: String,
    val preavisoGs: Long,
    val preavisoDays: Int,
    val preavisoArticle: String,
    val indemnizacionGs: Long,
    val indemnizacionDays: Int,
    val indemnizacionArticle: String,
    val aguinaldoProporcionalGs: Long,
    val aguinaldoArticle: String,
    val vacacionesProporcionalesGs: Long,
    val vacacionesDays: Int,
    val vacacionesArticle: String,
    val horasExtrasGs: Long,
    val totalSettlementGs: Long
)

/**
 * Jurisprudencia: Acuerdo y Sentencia
 */
data class JurisprudenceRuling(
    val id: String,
    val number: String,
    val year: Int,
    val tribunal: String,
    val sala: String,
    val date: String,
    val reportingJudge: String,
    val matter: String,
    val abstractText: String,
    val courtRatioDecidendi: String,
    val partiesArguments: String,
    val matchedArticles: List<String>,
    val pdfAvailable: Boolean = true
)

/**
 * Vigilancia Judicial: Expedientes monitoreados
 */
data class MonitoredCase(
    val id: String,
    val caseNumber: String,
    val year: Int,
    val title: String,
    val court: String,
    val jurisdiction: String,
    val lastActuationDate: String,
    val lastActuationSummary: String,
    val hasUnreadActuation: Boolean,
    val nextActionRequired: String
)

/**
 * Clausula legal predefinida
 */
data class LegalClause(
    val id: String,
    val category: String,
    val title: String,
    val summary: String,
    val bodyText: String,
    val isMandatory: Boolean = false,
    val isSelected: Boolean = false
)

/**
 * Auditoria MTESS / Multas Dec. 1989/24
 */
data class ComplianceCheckItem(
    val id: String,
    val category: String,
    val requirement: String,
    val normSource: String,
    val isCompliant: Boolean,
    val penaltyDegree: String
)

/**
 * Mensaje de LexiaChat con citas y enlaces de verificación
 */
data class LexiaChatMessage(
    val id: String,
    val sender: MessageSender,
    val text: String,
    val legalCitation: String? = null,
    val verificationLinks: List<VerificationLink> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

enum class MessageSender {
    USER, ASSISTANT
}

data class VerificationLink(
    val title: String,
    val url: String,
    val sourceName: String // "BACN", "CSJ", "PJ"
)

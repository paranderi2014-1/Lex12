package com.example.data.legal

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DeadlineCalculationInput(
    val fuero: String,
    val procedureType: String,
    val triggerAct: String,
    val notificationDateIso: String, // yyyy-MM-dd
    val isCommonDeadline: Boolean = false,
    val lastCommonNotificationIso: String? = null,
    val termDays: Int,
    val countBusinessDaysOnly: Boolean = true,
    val excludeJudicialFairJan: Boolean = true,
    val applyGracePeriod9amCpc: Boolean = false,
    val distanceDaysArt149: Int = 0,
    val verifiedNormativeRule: Boolean = false,
    val confirmedByLawyer: String = ""
)

data class DeadlineCalculationResult(
    val startBaseDateIso: String,
    val dueDateIso: String,
    val gracePeriodNote: String,
    val dayByDayBreakdown: String,
    val excludedDaysSummary: String,
    val legalSourceAndVersion: String,
    val warningBanner: String,
    val canConfirm: Boolean
)

/**
 * Motor configurable de cómputo de plazos procesales (Parte V §24).
 * No aplica una regla universal ni una hora límite predeterminada de las 18:00.
 * Exige identificar fuero, acto desencadenante, exclusiones y confirmación de abogado.
 */
object DeadlineEngine {

    val supportedFueros = listOf(
        "Civil y Comercial (Ley 1337/88)",
        "Laboral (C.P.L. Ley 742/61)",
        "Penal (C.P.P. Ley 1286/98 — días corridos/especiales)",
        "Niñez y Adolescencia (Ley 1680/01)",
        "Contencioso Administrativo",
        "Extrajudicial / Contractual"
    )

    // Feriados nacionales fijos de Paraguay (MM-dd); los móviles deben cargarse manualmente en configuración
    private val fixedNationalHolidaysMmDd = setOf(
        "01-01", // Año Nuevo
        "03-01", // Día de los Héroes
        "05-01", // Día del Trabajador
        "05-14", // Independencia Nacional
        "05-15", // Independencia Nacional
        "06-12", // Paz del Chaco
        "08-15", // Fundación de Asunción
        "09-29", // Boquerón
        "12-08", // Virgen de Caacupé
        "12-25"  // Navidad
    )

    fun calculate(
        input: DeadlineCalculationInput,
        additionalBlockedDatesIso: Set<String> = emptySet()
    ): DeadlineCalculationResult {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val baseDateStr = if (input.isCommonDeadline && !input.lastCommonNotificationIso.isNullOrBlank()) {
            input.lastCommonNotificationIso
        } else {
            input.notificationDateIso
        }
        val parsedDate = runCatching { sdf.parse(baseDateStr) }.getOrNull()
            ?: return DeadlineCalculationResult(
                startBaseDateIso = baseDateStr,
                dueDateIso = "Fecha inválida (use AAAA-MM-DD)",
                gracePeriodNote = "No calculable",
                dayByDayBreakdown = "Error de formato de fecha de notificación.",
                excludedDaysSummary = "",
                legalSourceAndVersion = "Sin cálculo válido",
                warningBanner = "Corrija el formato de fecha (AAAA-MM-DD).",
                canConfirm = false
            )

        val cal = Calendar.getInstance().apply { time = parsedDate }
        val totalDaysToCount = (input.termDays.coerceAtLeast(1)) + input.distanceDaysArt149.coerceAtLeast(0)
        val excludedLog = mutableListOf<String>()
        val dayLog = mutableListOf<String>()

        dayLog.add("Día de notificación excluido del cómputo: $baseDateStr" +
            if (input.isCommonDeadline) " (plazo común: referencia última notificación)" else "")

        var counted = 0
        var guardIterations = 0
        val isPenal = input.fuero.startsWith("Penal")
        val useBusinessDays = if (isPenal && !input.verifiedNormativeRule) false else input.countBusinessDaysOnly

        while (counted < totalDaysToCount && guardIterations < 1000) {
            guardIterations++
            cal.add(Calendar.DAY_OF_MONTH, 1)
            val currentIso = sdf.format(cal.time)
            val mmDd = currentIso.substring(5)
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
            val isWeekend = dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY
            val isHoliday = mmDd in fixedNationalHolidaysMmDd
            val isExtraBlocked = currentIso in additionalBlockedDatesIso
            val isJanFair = cal.get(Calendar.MONTH) == Calendar.JANUARY && input.excludeJudicialFairJan && !isPenal

            if (useBusinessDays && (isWeekend || isHoliday || isExtraBlocked || isJanFair)) {
                val reason = when {
                    isJanFair -> "Feria Judicial (COJ Arts. 362-363)"
                    isWeekend -> "Fin de semana"
                    isHoliday -> "Feriado nacional"
                    else -> "Asueto/suspensión registrada"
                }
                excludedLog.add("$currentIso ($reason)")
                continue
            }

            counted++
            dayLog.add("Día $counted/$totalDaysToCount -> $currentIso")
        }

        val dueDateIso = sdf.format(cal.time)

        val graceNote = if (input.applyGracePeriod9amCpc && input.fuero.startsWith("Civil")) {
            // Buscar siguiente día hábil para plazo de gracia Art. 150 CPC (hasta las 9:00 hs)
            val graceCal = Calendar.getInstance().apply { time = cal.time }
            do {
                graceCal.add(Calendar.DAY_OF_MONTH, 1)
                val gIso = sdf.format(graceCal.time)
                val gMmDd = gIso.substring(5)
                val gDow = graceCal.get(Calendar.DAY_OF_WEEK)
                val gJanFair = graceCal.get(Calendar.MONTH) == Calendar.JANUARY && input.excludeJudicialFairJan
            } while (gDow == Calendar.SATURDAY || gDow == Calendar.SUNDAY || gMmDd in fixedNationalHolidaysMmDd || gIso in additionalBlockedDatesIso || gJanFair)
            "Plazo de gracia separado (Art. 150 CPC — sujeto a cotejo): hasta las 09:00 hs del ${sdf.format(graceCal.time)}."
        } else {
            "Sin plazo de gracia aplicado automáticamente (verificar régimen especial o acordada aplicable)."
        }

        val sourceText = when {
            input.fuero.startsWith("Civil") ->
                "Ley 1337/88 (CPC Arts. 145-150) y Ley 879/81 (COJ Arts. 362-363) — Versión pendiente de cotejo concordado y Ley 7663/2026"
            input.fuero.startsWith("Laboral") ->
                "Código Procesal del Trabajo (Ley 742/61) y normas supletorias — verificar días hábiles del fuero"
            input.fuero.startsWith("Penal") ->
                "Código Procesal Penal (Ley 1286/98) — Feria judicial y cómputo especial deben verificarse por separado"
            else ->
                "${input.fuero} — Regla configurada por el profesional responsable"
        }

        val warning = buildString {
            append("Advertencia obligatoria (§24): Este cálculo es una asistencia configurable y NO sustituye el cotejo del texto concordado vigente ni de las acordadas CSJ o modificaciones de la Ley 7663/2026.")
            if (!input.verifiedNormativeRule) {
                append(" Marque la verificación normativa tras revisar la fuente antes de confirmar.")
            }
        }

        return DeadlineCalculationResult(
            startBaseDateIso = baseDateStr,
            dueDateIso = dueDateIso,
            gracePeriodNote = graceNote,
            dayByDayBreakdown = dayLog.joinToString("\n"),
            excludedDaysSummary = if (excludedLog.isEmpty()) "Ningún día excluido." else excludedLog.joinToString(", "),
            legalSourceAndVersion = sourceText,
            warningBanner = warning,
            canConfirm = input.confirmedByLawyer.isNotBlank() && input.fuero.isNotBlank() && input.triggerAct.isNotBlank()
        )
    }
}

package com.example.data.legal

import com.example.data.model.FeeCalculationResult
import com.example.data.model.LaborSettlementResult
import java.text.NumberFormat
import java.util.Locale

object LegalEngine {
    // Current official legal daily wage in Paraguay (Res. MTESS N. 670/2026)
    const val CURRENT_JORNAL_MINIMO: Long = 117_077L
    const val JORNAL_RESOLUTION: String = "Resolución MTESS N° 670/2026 (Vigente)"

    private val numberFormat = NumberFormat.getNumberInstance(Locale("es", "PY"))

    fun formatGuaranies(amount: Long): String {
        return "Gs. ${numberFormat.format(amount)}"
    }

    /**
     * Calcula honorarios profesionales según Ley 1376/88
     */
    fun calculateJudicialFee(
        claimAmountGs: Long,
        matter: String,
        instance: String // "1ra Instancia (5% a 20%)", "2da Instancia (25%-35%)", "Juicio Ejecutivo (Art. 34)"
    ): FeeCalculationResult {
        return when {
            instance.contains("2da", ignoreCase = true) -> {
                // Art. 33: Entre el 25% y 35% del honorario que corresponda a la primera instancia
                val baseFirstInstance = (claimAmountGs * 0.12).toLong() // 12% media
                val feeCalculated = (baseFirstInstance * 0.30).toLong() // 30%
                val minGs = (claimAmountGs * 0.05 * 0.25).toLong()
                val maxGs = (claimAmountGs * 0.20 * 0.35).toLong()
                FeeCalculationResult(
                    title = "Honorario 2da Instancia ($matter)",
                    amountGuaranies = feeCalculated,
                    percentageApplied = 3.6,
                    rangeMinGs = minGs,
                    rangeMaxGs = maxGs,
                    legalArticle = "Art. 33 Ley 1376/88 (25% a 35% de 1ra Instancia)",
                    modality = "Porcentaje escalonado de alzada",
                    detailNotes = "Estimado sobre base promedio de primera instancia (12%)."
                )
            }
            instance.contains("Ejecutivo", ignoreCase = true) -> {
                // Art. 34: reducción a 1/3, mínimo 8%
                val feeCalculated = (claimAmountGs * 0.08).toLong()
                FeeCalculationResult(
                    title = "Honorario Juicio Ejecutivo ($matter)",
                    amountGuaranies = feeCalculated,
                    percentageApplied = 8.0,
                    rangeMinGs = (claimAmountGs * 0.08).toLong(),
                    rangeMaxGs = (claimAmountGs * 0.15).toLong(),
                    legalArticle = "Art. 34 Ley 1376/88 (Reducción a 1/3, piso legal 8%)",
                    modality = "Piso legal con reducción",
                    detailNotes = "Procesos ejecutivos con oposición u obtención de cobro."
                )
            }
            instance.contains("Sin Cuantía", ignoreCase = true) || claimAmountGs == 0L -> {
                // Arts. 44 y ss. Ley 1376/88 (en jornales mínimos)
                val baseJornales = 50
                val totalGs = baseJornales * CURRENT_JORNAL_MINIMO
                FeeCalculationResult(
                    title = "Honorario sin Cuantía ($matter)",
                    amountGuaranies = totalGs,
                    percentageApplied = 0.0,
                    rangeMinGs = totalGs,
                    rangeMaxGs = totalGs * 2,
                    legalArticle = "Arts. 44 y ss. Ley 1376/88 (50 Jornales Mínimos)",
                    modality = "Jornales fijos legales",
                    detailNotes = "Actuación procesal sin cuantía pecuniaria determinada."
                )
            }
            else -> {
                // 1ra Instancia: Art. 32 (5% a 20%)
                val feeCalculated = (claimAmountGs * 0.12).toLong() // 12% promedio habitual
                FeeCalculationResult(
                    title = "Honorario Primera Instancia ($matter)",
                    amountGuaranies = feeCalculated,
                    percentageApplied = 12.0,
                    rangeMinGs = (claimAmountGs * 0.05).toLong(),
                    rangeMaxGs = (claimAmountGs * 0.20).toLong(),
                    legalArticle = "Art. 32 Ley 1376/88 (Rango 5% a 20%)",
                    modality = "Porcentual sobre cuantía",
                    detailNotes = "Aplicado sobre el monto de la demanda o condena."
                )
            }
        }
    }

    /**
     * Calcula liquidación laboral según Ley 213/93 (Código del Trabajo de Paraguay)
     */
    fun calculateLaborSettlement(
        monthlySalaryGs: Long,
        seniorityYears: Int,
        seniorityDaysFraction: Int,
        departureReason: String, // "Despido Injustificado", "Despido Justificado", "Renuncia Voluntaria", "Vencimiento Contrato"
        unpaidMonthsCurrentYear: Int = 12,
        extraHoursDaytime: Int = 0,
        extraHoursNighttime: Int = 0
    ): LaborSettlementResult {
        val dailySalary = (monthlySalaryGs / 30.0).toLong()
        val hourlyWage = (dailySalary / 8.0).toLong()

        // 1. Preaviso (Art. 87 C.T.)
        val (preavisoDays, preavisoArticle) = when {
            departureReason == "Despido Justificado" || departureReason == "Renuncia Voluntaria" -> {
                Pair(0, "No corresponde por causa de salida (Art. 84/86 C.T.)")
            }
            seniorityYears < 1 -> Pair(30, "Art. 87 inc. a) C.T. (Hasta 1 año: 30 días)")
            seniorityYears in 1..4 -> Pair(45, "Art. 87 inc. b) C.T. (De 1 a 5 años: 45 días)")
            seniorityYears in 5..9 -> Pair(60, "Art. 87 inc. c) C.T. (De 5 a 10 años: 60 días)")
            else -> Pair(90, "Art. 87 inc. d) C.T. (Más de 10 años: 90 días)")
        }
        val preavisoGs = preavisoDays * dailySalary

        // 2. Indemnización por despido injustificado (Art. 91 C.T.)
        val (indemnizacionDays, indemnizacionArticle) = when (departureReason) {
            "Despido Injustificado" -> {
                val effectiveYears = if (seniorityDaysFraction >= 180) seniorityYears + 1 else maxOf(1, seniorityYears)
                val days = effectiveYears * 15
                Pair(days, "Art. 91 C.T. (15 salarios por año o fracción > 6 meses)")
            }
            else -> Pair(0, "No aplicable según causal de egreso (Art. 81/84 C.T.)")
        }
        val indemnizacionGs = indemnizacionDays * dailySalary

        // 3. Aguinaldo proporcional (Art. 243 C.T.)
        val aguinaldoProporcionalGs = (monthlySalaryGs * (unpaidMonthsCurrentYear.coerceIn(1, 12)) / 12.0).toLong()
        val aguinaldoArticle = "Art. 243 C.T. (Doceava parte de remuneraciones del año)"

        // 4. Vacaciones proporcionales (Art. 218 y 224 C.T.)
        val vacacionesDays = when {
            seniorityYears < 5 -> 12
            seniorityYears < 10 -> 18
            else -> 30
        }
        val vacacionesProporcionalesGs = (vacacionesDays * dailySalary * (unpaidMonthsCurrentYear / 12.0)).toLong()
        val vacacionesArticle = "Arts. 218 y 224 C.T. ($vacacionesDays días base por antigüedad)"

        // 5. Horas Extras (Art. 234 y 235 C.T.)
        val horasDiurnasGs = (extraHoursDaytime * hourlyWage * 1.5).toLong()
        val horasNocturnasGs = (extraHoursNighttime * hourlyWage * 2.0).toLong()
        val totalHorasExtrasGs = horasDiurnasGs + horasNocturnasGs

        val totalSettlement = preavisoGs + indemnizacionGs + aguinaldoProporcionalGs + vacacionesProporcionalesGs + totalHorasExtrasGs

        return LaborSettlementResult(
            grossSalary = monthlySalaryGs,
            dailySalary = dailySalary,
            entryDate = "Hace $seniorityYears años",
            exitDate = "Fecha Actual",
            seniorityYears = seniorityYears,
            seniorityDays = seniorityDaysFraction,
            reason = departureReason,
            preavisoGs = preavisoGs,
            preavisoDays = preavisoDays,
            preavisoArticle = preavisoArticle,
            indemnizacionGs = indemnizacionGs,
            indemnizacionDays = indemnizacionDays,
            indemnizacionArticle = indemnizacionArticle,
            aguinaldoProporcionalGs = aguinaldoProporcionalGs,
            aguinaldoArticle = aguinaldoArticle,
            vacacionesProporcionalesGs = vacacionesProporcionalesGs,
            vacacionesDays = vacacionesDays,
            vacacionesArticle = vacacionesArticle,
            horasExtrasGs = totalHorasExtrasGs,
            totalSettlementGs = totalSettlement
        )
    }

    /**
     * Calculo de multas laborales según Decreto 1989/24
     */
    fun calculateMTESSFine(
        infractionDegree: String, // "Leve", "Grave", "Gravísima"
        workerCount: Int
    ): Pair<Int, Long> {
        val baseJornalesPerWorker = when (infractionDegree) {
            "Leve" -> 3
            "Grave" -> 10
            else -> 25
        }
        val totalJornales = baseJornalesPerWorker * workerCount.coerceAtLeast(1)
        val totalGs = totalJornales * CURRENT_JORNAL_MINIMO
        return Pair(totalJornales, totalGs)
    }

    /**
     * Intereses judiciales en juicios ejecutivos
     */
    fun calculateExecutiveInterest(
        principalGs: Long,
        annualRatePercent: Double,
        days: Int
    ): Long {
        val dailyRate = (annualRatePercent / 100.0) / 365.0
        return (principalGs * dailyRate * days).toLong()
    }
}

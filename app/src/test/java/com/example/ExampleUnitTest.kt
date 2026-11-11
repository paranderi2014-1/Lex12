package com.example

import com.example.data.legal.LegalEngine
import com.example.data.legal.LegalRepository
import com.example.data.legal.LexiaChatEngine
import com.example.data.model.FeeVariables
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testJudicialFeeFirstInstance() {
        // Ley 1376/88 Art. 32 (5% a 20%)
        val claim = 100_000_000L
        val result = LegalEngine.calculateJudicialFee(claim, "Civil y Comercial", "1ra Instancia (5% a 20%)")
        assertNotNull(result)
        assertEquals(12_000_000L, result.amountGuaranies)
        assertEquals(5_000_000L, result.rangeMinGs)
        assertEquals(20_000_000L, result.rangeMaxGs)
        assertTrue(result.legalArticle.contains("Art. 32"))
    }

    @Test
    fun testFeeVariablesStructure() {
        val variables = FeeVariables(
            claimAmountGs = 50_000_000L,
            matter = "Laboral",
            instance = "1ra Instancia (5% a 20%)",
            clientName = "Empresa Ejemplo S.A.",
            caseNumber = "123/2026"
        )
        assertEquals(50_000_000L, variables.claimAmountGs)
        assertEquals("Laboral", variables.matter)
        assertEquals("Empresa Ejemplo S.A.", variables.clientName)
    }

    @Test
    fun testLaborSettlementUnjustifiedDismissal() {
        val salary = 3_000_000L
        val years = 3
        val result = LegalEngine.calculateLaborSettlement(
            monthlySalaryGs = salary,
            seniorityYears = years,
            seniorityDaysFraction = 10,
            departureReason = "Despido Injustificado"
        )
        assertNotNull(result)
        assertEquals(100_000L, result.dailySalary)
        assertEquals(45, result.preavisoDays)
        assertEquals(4_500_000L, result.preavisoGs)
        assertEquals(45, result.indemnizacionDays)
        assertEquals(4_500_000L, result.indemnizacionGs)
        assertTrue(result.totalSettlementGs > 9_000_000L)
    }

    @Test
    fun testLexiaChatVerificationLinks() {
        val answerHonorarios = LexiaChatEngine.answerQuery("¿Cómo calcular los honorarios con la Ley 1376/88?")
        assertNotNull(answerHonorarios)
        assertTrue(answerHonorarios.text.contains("Ley N° 1376/88"))
        assertTrue(answerHonorarios.verificationLinks.any { it.url.contains("bacn.gov.py") })
        assertTrue(answerHonorarios.verificationLinks.any { it.url.contains("csj.gov.py") })

        val welcome = LexiaChatEngine.createInitialWelcomeMessage()
        assertTrue(welcome.verificationLinks.any { it.url.contains("pj.gov.py") })
    }

    @Test
    fun testPrivacyAnonymizationAndReidentification() {
        val originalText = "El demandado Juan Pérez con Cédula 4.123.456 y RUC 80012345-6 en Asunción"
        val (anonymized, tokens) = LegalRepository.anonymizeLegalText(originalText)
        assertTrue(anonymized.contains("[CEDULA_1]"))
        assertTrue(anonymized.contains("[RUC_1]"))
        assertTrue(anonymized.contains("[PERSONA_1]"))

        val restored = LegalRepository.reidentifyText(anonymized, tokens)
        assertEquals(originalText, restored)
    }

    @Test
    fun testJudicialFeeSecondInstance() {
        // Ley 1376/88 Art. 33 (25% a 35% de 1ra instancia)
        val claim = 100_000_000L
        val result = LegalEngine.calculateJudicialFee(claim, "Civil y Comercial", "2da Instancia (25% a 35% de 1ra)")
        assertNotNull(result)
        // 1ra media = 12M, 30% of 12M = 3.6M
        assertEquals(3_600_000L, result.amountGuaranies)
        assertTrue(result.legalArticle.contains("Art. 33"))
    }

    @Test
    fun testJudicialFeeEjecutivo() {
        // Ley 1376/88 Art. 34 (reducción a 1/3, mínimo 8%)
        val claim = 50_000_000L
        val result = LegalEngine.calculateJudicialFee(claim, "Civil y Comercial", "Juicio Ejecutivo (8% piso)")
        assertNotNull(result)
        assertEquals(4_000_000L, result.amountGuaranies) // 8% of 50M
        assertTrue(result.legalArticle.contains("Art. 34"))
    }

    @Test
    fun testJudicialFeeSinCuantiaJornales() {
        // Ley 1376/88 Arts. 44 y ss. (en jornales mínimos)
        val result = LegalEngine.calculateJudicialFee(0L, "Civil y Comercial", "Juicio Ordinario sin cuantía (50 jornales)")
        assertNotNull(result)
        assertEquals(50 * LegalEngine.CURRENT_JORNAL_MINIMO, result.amountGuaranies)
        assertTrue(result.legalArticle.contains("44"))
    }

    @Test
    fun testCsjExpedienteFilteringByFueroAndQuery() {
        val allCivil = com.example.data.legal.CsjSurveillanceEngine.filterExpedientes(
            query = "",
            selectedFuero = "Civil y Comercial",
            selectedEstado = "Todos"
        )
        assertTrue(allCivil.isNotEmpty())
        assertTrue(allCivil.all { it.fuero == "Civil y Comercial" })

        val searchBanco = com.example.data.legal.CsjSurveillanceEngine.filterExpedientes(
            query = "Continental",
            selectedFuero = "Todos",
            selectedEstado = "Todos"
        )
        assertEquals(1, searchBanco.size)
        assertTrue(searchBanco.first().numeroExpediente == "145/2025")
    }

    @Test
    fun testCsjProceduralAnalysisFallback() = kotlinx.coroutines.runBlocking {
        val exp = com.example.data.legal.CsjSurveillanceEngine.sampleExpedientes.first { it.numeroExpediente == "145/2025" }
        val analysis = com.example.data.legal.CsjSurveillanceEngine.analyzeExpedienteWithGemini(exp, "plazos de embargo")
        assertNotNull(analysis)
        assertTrue(analysis.contains("443") || analysis.contains("C.P.C.") || analysis.contains("embargo"))
    }

    @Test
    fun testSavedCalculationEntityMetadata() {
        val calc = com.example.data.db.SavedCalculationEntity(
            title = "Honorario Primera Instancia - Caso Test",
            facultyCode = "honorarios",
            calculationType = "HONORARIOS_LEY_1376",
            clientOrWorkerName = "Juan Pérez",
            caseOrDocNumber = "Autos 100/2026",
            matterOrReason = "Civil y Comercial",
            instanceOrSeniority = "1ra Instancia",
            baseAmountGs = 100_000_000L,
            amountGs = 12_000_000L,
            summary = "Cuantía 100M",
            breakdownDetails = "Rango: 5M a 20M",
            legalArticle = "Art. 32 Ley 1376/88"
        )
        assertEquals("HONORARIOS_LEY_1376", calc.calculationType)
        assertEquals("Juan Pérez", calc.clientOrWorkerName)
        assertEquals(12_000_000L, calc.amountGs)
        assertEquals("Art. 32 Ley 1376/88", calc.legalArticle)
    }
}



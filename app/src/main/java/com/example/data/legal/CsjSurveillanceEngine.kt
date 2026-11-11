package com.example.data.legal

import android.util.Log
import com.example.data.model.CsjExpediente
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.withTimeout
import java.util.UUID

object CsjSurveillanceEngine {

    private const val TAG = "CsjSurveillanceEngine"

    const val CSJ_PORTAL_URL = "https://www.csj.gov.py/"
    const val PJ_GESTION_URL = "https://www.pj.gov.py/"

    val fuerosDisponibles = listOf("Todos", "Civil y Comercial", "Laboral", "Penal", "Niñez y Adolescencia")
    val estadosDisponibles = listOf("Todos", "Intimación y Embargo", "Etapa Probatoria", "Autos para Sentencia", "En trámite", "Traslado de Excepciones")

    val sampleExpedientes = listOf(
        CsjExpediente(
            id = "EXP-2025-145",
            numeroExpediente = "145/2025",
            caratula = "BANCO CONTINENTAL S.A.E.C.A. C/ DISTRIBUIDORA DEL ESTE S.R.L. S/ ACCIÓN PREPARATORIA DE JUICIO EJECUTIVO",
            juzgado = "Juzgado de 1ra Instancia en lo Civil y Comercial del 3er Turno - Capital",
            secretaria = "Secretaría N° 5",
            fuero = "Civil y Comercial",
            estadoProcesal = "Intimación y Embargo",
            ultimaResolucion = "A.I. N° 412 de fecha 28/02/2026: Líbrese mandamiento de intimación de pago y embargo ejecutivo sobre bienes muebles registrables hasta cubrir la suma de Gs. 150.000.000 más gastos de justicia.",
            fechaUltimaActuacion = "28/02/2026",
            diasParaVencimientoPlazo = 3,
            alertaPlazo = "Vence plazo para trabar embargo preventivo o citar de remate (Art. 443 C.P.C.)",
            analisisIaRecomendado = "Etapa de traba efectiva de medidas cautelares ejecutivas. Corresponde diligenciar mandamiento mediante Oficial de Justicia facultado con auxilio de fuerza pública conforme al Art. 444 del Código Procesal Civil."
        ),
        CsjExpediente(
            id = "EXP-2024-892",
            numeroExpediente = "892/2024",
            caratula = "CARLOS ALBERTO BENÍTEZ C/ TRANSPORTE METROPOLITANO S.A. S/ COBRO DE GUARANÍES EN DIVERSOS CONCEPTOS LABORALES",
            juzgado = "Juzgado de 1ra Instancia en lo Laboral del 2do Turno - Asunción",
            secretaria = "Secretaría N° 3",
            fuero = "Laboral",
            estadoProcesal = "Etapa Probatoria",
            ultimaResolucion = "Providencia del 03/03/2026: Fíjese audiencia para declaración testifical del actor y absolución de posiciones del representante legal para el día 18/03/2026 a las 09:30 hs.",
            fechaUltimaActuacion = "03/03/2026",
            diasParaVencimientoPlazo = 5,
            alertaPlazo = "Plazo de 5 días para notificación por cédula en el domicilio procesal (Art. 82 C.P.T.)",
            analisisIaRecomendado = "Causa laboral en período probatorio estricto. Conforme al Art. 138 C.P.T., la falta de comparecencia a la absolución acarrea apercibimiento de tener por fictamente confesas las posiciones asertivas."
        ),
        CsjExpediente(
            id = "EXP-2025-334",
            numeroExpediente = "334/2025",
            caratula = "MARÍA ELENA GÓMEZ C/ JORGE LUIS MENDOZA S/ PRESTACIÓN DE ALIMENTOS",
            juzgado = "Juzgado de la Niñez y la Adolescencia del 1er Turno - San Lorenzo",
            secretaria = "Secretaría N° 1",
            fuero = "Niñez y Adolescencia",
            estadoProcesal = "Autos para Sentencia",
            ultimaResolucion = "Providencia del 25/02/2026: Cumplido el informe socio-ambiental de la CODENI y acreditados los ingresos en la cuenta judicial BNF, pasen los autos a Despacho para dictar Sentencia Definitiva.",
            fechaUltimaActuacion = "25/02/2026",
            diasParaVencimientoPlazo = null,
            alertaPlazo = null,
            analisisIaRecomendado = "Expediente concluso para Sentencia Definitiva (S.D.). Rige el principio de celeridad procesal e interés superior del niño (Art. 3 Ley 1680/01 Código de la Niñez y la Adolescencia)."
        ),
        CsjExpediente(
            id = "EXP-2023-512",
            numeroExpediente = "512/2023",
            caratula = "AGROGANADERA DEL CHACO S.A. C/ CONSORCIO VIAL CHAQUEÑO S/ CUMPLIMIENTO DE CONTRATO E INDEMNIZACIÓN DE DAÑOS",
            juzgado = "Juzgado de 1ra Instancia en lo Civil y Comercial del 6to Turno - Capital",
            secretaria = "Secretaría N° 11",
            fuero = "Civil y Comercial",
            estadoProcesal = "Traslado de Excepciones",
            ultimaResolucion = "A.I. N° 98 del 20/02/2026: De las excepciones de incompetencia de jurisdicción y falta de acción opuestas por la demandada, córrase traslado al actor por el término de ley.",
            fechaUltimaActuacion = "20/02/2026",
            diasParaVencimientoPlazo = 2,
            alertaPlazo = "URGENTE: Faltan 48 hs para contestar traslado de excepciones previas (Art. 235 C.P.C.)",
            analisisIaRecomendado = "Plazo perentorio de contestación de excepciones previas. Debe evacuarse el traslado desvirtuando la incompetencia mediante la cláusula compromisoria de sumisión a los tribunales de la Capital."
        ),
        CsjExpediente(
            id = "EXP-2026-078",
            numeroExpediente = "78/2026",
            caratula = "MINISTERIO PÚBLICO C/ R.M.O. S/ APROPIACIÓN Y ESTAFA",
            juzgado = "Juzgado Penal de Garantías N° 4 - Asunción",
            secretaria = "Secretaría Única",
            fuero = "Penal",
            estadoProcesal = "En trámite",
            ultimaResolucion = "Acta del 01/03/2026: Audiencia de imposición de medidas cautelares (Art. 242 C.P.P.). Se dispone arresto domiciliario y caución juratoria.",
            fechaUltimaActuacion = "01/03/2026",
            diasParaVencimientoPlazo = 10,
            alertaPlazo = "Plazo para requerimiento conclusivo de la Fiscalía (Art. 347 C.P.P.)",
            analisisIaRecomendado = "Fase preparatoria penal. Control judicial de la investigación fiscal y vencimiento fijado para la acusación o sobreseimiento provisorio conforme al Código Procesal Penal."
        ),
        CsjExpediente(
            id = "EXP-2024-421",
            numeroExpediente = "421/2024",
            caratula = "FINANCIERA RÍO S.A. C/ OSVALDO PAREDES S/ EJECUCIÓN HIPOTECARIA",
            juzgado = "Juzgado de 1ra Instancia en lo Civil y Comercial del 1er Turno - Luque",
            secretaria = "Secretaría N° 2",
            fuero = "Civil y Comercial",
            estadoProcesal = "Autos para Sentencia",
            ultimaResolucion = "Providencia del 26/02/2026: Con el informe de la Dirección General de los Registros Públicos que acredita subsistencia de hipoteca, autos para Sentencia de Remate.",
            fechaUltimaActuacion = "26/02/2026",
            diasParaVencimientoPlazo = null,
            alertaPlazo = null,
            analisisIaRecomendado = "Ejecución especial hipotecaria con base en el Art. 488 C.P.C. Corresponde vigilar la emisión de la S.D. de remate que designará rematador público matriculado."
        )
    )

    private fun logWarn(msg: String, e: Throwable? = null) {
        try {
            Log.w(TAG, msg, e)
        } catch (_: Throwable) {
            println("[$TAG] $msg: ${e?.message}")
        }
    }

    private fun logError(msg: String, e: Throwable? = null) {
        try {
            Log.e(TAG, msg, e)
        } catch (_: Throwable) {
            println("[$TAG] $msg: ${e?.message}")
        }
    }

    private val geminiModel by lazy {
        try {
            Firebase.ai.generativeModel(
                modelName = "gemini-3.8-flash",
                systemInstruction = content {
                    text(
                        "Eres el motor de Vigilancia Judicial Inteligente de LEX IA Paraguay.\n" +
                            "Tu rol es analizar expedientes y causas judiciales tramitadas ante la Corte Suprema de Justicia (CSJ) y tribunales paraguayos.\n" +
                            "Normativa de referencia obligatoria: Código Procesal Civil (Ley 1337/88), Código Procesal Laboral (Ley 742/61), Código Procesal Penal (Ley 1286/98), Ley 1376/88 de Arancel de Abogados.\n" +
                            "Fuentes de consulta oficial vinculadas: $CSJ_PORTAL_URL y $PJ_GESTION_URL.\n" +
                            "Cuando se te consulte sobre un expediente o una situación procesal, debes proporcionar:\n" +
                            "1. Diagnóstico del estado procesal actual.\n" +
                            "2. Plazos legales perentorios aplicables y cómputo de días procesales (días hábiles vs corridos).\n" +
                            "3. Sugerencia estratégica procesal para la parte (actor/demandado) con cita explícita del artículo de la ley paraguaya.\n" +
                            "Sé riguroso, conciso y técnico-jurídico."
                    )
                }
            )
        } catch (e: Exception) {
            logError("Error initializing Gemini generativeModel in CsjSurveillanceEngine", e)
            null
        }
    }

    fun filterExpedientes(
        query: String,
        selectedFuero: String,
        selectedEstado: String
    ): List<CsjExpediente> {
        val q = query.trim().lowercase()
        return sampleExpedientes.filter { exp ->
            val matchFuero = selectedFuero == "Todos" || exp.fuero.equals(selectedFuero, ignoreCase = true)
            val matchEstado = selectedEstado == "Todos" || exp.estadoProcesal.equals(selectedEstado, ignoreCase = true)
            val matchQuery = q.isEmpty() ||
                exp.numeroExpediente.lowercase().contains(q) ||
                exp.caratula.lowercase().contains(q) ||
                exp.juzgado.lowercase().contains(q) ||
                exp.secretaria.lowercase().contains(q) ||
                exp.ultimaResolucion.lowercase().contains(q)

            matchFuero && matchEstado && matchQuery
        }
    }

    suspend fun analyzeExpedienteWithGemini(
        expediente: CsjExpediente,
        userQuery: String? = null
    ): String {
        val promptBuilder = StringBuilder()
        promptBuilder.append("Analiza el siguiente expediente judicial de Paraguay:\n")
        promptBuilder.append("- Causa N°: ${expediente.numeroExpediente}\n")
        promptBuilder.append("- Carátula: ${expediente.caratula}\n")
        promptBuilder.append("- Juzgado: ${expediente.juzgado} (${expediente.secretaria})\n")
        promptBuilder.append("- Fuero: ${expediente.fuero}\n")
        promptBuilder.append("- Estado procesal actual: ${expediente.estadoProcesal}\n")
        promptBuilder.append("- Última resolución dictada: ${expediente.ultimaResolucion}\n")
        if (expediente.diasParaVencimientoPlazo != null) {
            promptBuilder.append("- Alerta de vencimiento: ${expediente.alertaPlazo} (Quedan ${expediente.diasParaVencimientoPlazo} días)\n")
        }
        if (!userQuery.isNullOrBlank()) {
            promptBuilder.append("\nConsulta específica del usuario: $userQuery\n")
        }
        promptBuilder.append("\nProporciona el análisis procesal y la recomendación legal inmediata conforme al C.P.C. / leyes paraguayas.")

        return try {
            val model = geminiModel
            if (model != null) {
                val response = withTimeout(30_000L) {
                    model.generateContent(promptBuilder.toString())
                }
                val text = response.text
                if (!text.isNullOrBlank()) {
                    text
                } else {
                    getLocalDeterministicAnalysis(expediente, userQuery)
                }
            } else {
                getLocalDeterministicAnalysis(expediente, userQuery)
            }
        } catch (e: Exception) {
            logWarn("Gemini inference unavailable, using certified local fallback", e)
            getLocalDeterministicAnalysis(expediente, userQuery)
        }
    }

    private fun getLocalDeterministicAnalysis(
        expediente: CsjExpediente,
        userQuery: String?
    ): String {
        val baseAdvice = when (expediente.estadoProcesal) {
            "Intimación y Embargo" ->
                "DIAGNÓSTICO PROCESAL (Ley 1337/88 C.P.C.):\n" +
                    "• El juicio ejecutivo se encuentra en fase compulsiva de traba de embargo (Art. 443 C.P.C.).\n" +
                    "• Se debe notificar la intimación de pago personalmente o por cédula en el domicilio real del demandado.\n" +
                    "• Tras el embargo, corre el plazo de 5 días para oponer excepciones legítimas (pago documentado, falsedad de título, prescripción; Art. 445 C.P.C.).\n" +
                    "• Sugerencia: Solicitar oficios a la DGRP y a la Dirección de Registro de Automotores para precautelar prelación registral."

            "Etapa Probatoria" ->
                "DIAGNÓSTICO PROCESAL:\n" +
                    "• Plazo ordinario de prueba de 40 días perentorios (Art. 248 C.P.C.) o 20 días en fuero laboral (Art. 115 C.P.T.).\n" +
                    "• Urge diligenciar los oficios a entidades públicas y coordinar la citación de testigos bajo apercibimiento.\n" +
                    "• Todo incidente suscitado no suspenderá el curso del principal salvo expresa disposición judicial (Art. 182 C.P.C.)."

            "Autos para Sentencia" ->
                "DIAGNÓSTICO PROCESAL:\n" +
                    "• La causa ha quedado en estado de dictar Sentencia Definitiva (S.D.).\n" +
                    "• Plazo de los jueces de 1ra Instancia: 40 días hábiles (Art. 162 inc. c C.P.C.).\n" +
                    "• No se admitirán nuevos escritos ni producción de pruebas salvo medidas para mejor proveer que ordene el Juzgado (Art. 164 C.P.C.)."

            "Traslado de Excepciones" ->
                "DIAGNÓSTICO PROCESAL (Urgente):\n" +
                    "• Corre traslado de excepciones previas por 6 días perentorios (Art. 235 C.P.C.).\n" +
                    "• La falta de contestación oportuna precluye el derecho de defensa y genera admisión tácita de los hechos alegados respecto a la admisibilidad de la defensa."

            else ->
                "DIAGNÓSTICO PROCESAL:\n" +
                    "• Causa tramitada bajo el régimen general del Código Procesal Civil.\n" +
                    "• Se recomienda verificar la foliación en secretaría y la carga de notificaciones en el sistema de gestión judicial digital de la CSJ."
        }

        return if (!userQuery.isNullOrBlank()) {
            "$baseAdvice\n\nRespuesta a consulta sobre '${userQuery}':\n" +
                "El expediente '${expediente.numeroExpediente}' responde prioritariamente al estado procesal de '${expediente.estadoProcesal}'. " +
                "Verifique el cómputo de plazos en días hábiles procesales conforme al Art. 147 del C.P.C. (los plazos no corren en días feriados ni sábados/domingos)."
        } else {
            baseAdvice
        }
    }
}

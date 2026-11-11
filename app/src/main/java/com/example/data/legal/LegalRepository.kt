package com.example.data.legal

import com.example.data.model.ComplianceCheckItem
import com.example.data.model.JurisprudenceRuling
import com.example.data.model.LegalClause
import com.example.data.model.MonitoredCase

object LegalRepository {

    val sampleRulings = listOf(
        JurisprudenceRuling(
            id = "as-2025-412",
            number = "Acuerdo y Sentencia N° 412",
            year = 2025,
            tribunal = "Corte Suprema de Justicia - Sala Civil y Comercial",
            sala = "Sala Civil",
            date = "18 de Agosto de 2025",
            reportingJudge = "Dr. Alberto Martínez Simón",
            matter = "Laboral / Retiro Justificado",
            abstractText = "Configuración del retiro justificado por falta de aporte al IPS. El incumplimiento patronal de inscribir o transferir los aportes a la seguridad social faculta al dependiente a considerarse despedido con derecho a indemnizaciones de ley.",
            courtRatioDecidendi = "El Tribunal sostuvo que la falta de ingreso de aportes retenidos al IPS no constituye una mera falta administrativa subsanable, sino un grave quebrantamiento del deber de lealtad y seguridad jurídica previsto en el Art. 84 inc. b) del Código del Trabajo.",
            partiesArguments = "La parte recurrente alegó que existía convenio de pago en cuotas con el ente previsional y que por ende no existió dolo patronal ni despido indirecto.",
            matchedArticles = listOf("Art. 84 inc. b) Código del Trabajo", "Art. 91 Ley 213/93", "Carta Orgánica IPS")
        ),
        JurisprudenceRuling(
            id = "as-2024-89",
            number = "Acuerdo y Sentencia N° 89",
            year = 2024,
            tribunal = "Tribunal de Apelación del Trabajo - Primera Sala de la Capital",
            sala = "Primera Sala",
            date = "04 de Octubre de 2024",
            reportingJudge = "Dra. Alma Méndez de Buongermini",
            matter = "Laboral / Horas Extras y Carga Probatoria",
            abstractText = "La acreditación de horas extraordinarias requiere principio de prueba por escrito o registros fehacientes. Las planillas de asistencia con firma del dependiente constituyen prueba idónea.",
            courtRatioDecidendi = "Se fijó como doctrina que la sola declaración testifical no basta para sustentar el reclamo de jornadas superiores a la máxima legal sin concordancia con las planillas rubricadas conforme al Art. 234 del Código Laboral.",
            partiesArguments = "El trabajador demandó 3 horas extras diarias durante 3 años basándose únicamente en testimonios de dos excompañeros de trabajo.",
            matchedArticles = listOf("Art. 205 C.T.", "Art. 234 Ley 213/93", "Art. 138 C.P.L.")
        ),
        JurisprudenceRuling(
            id = "as-2025-104",
            number = "Acuerdo y Sentencia N° 104",
            year = 2025,
            tribunal = "Corte Suprema de Justicia - Sala Constitucional",
            sala = "Sala Constitucional",
            date = "12 de Junio de 2025",
            reportingJudge = "Dr. César Diesel Junghanns",
            matter = "Civil y Comercial / Juicio Ejecutivo",
            abstractText = "Inhabilidad de título en pagaré a la orden con fecha de vencimiento adulterada. Rechazo de la vía ejecutiva y remisión a juicio ordinario posterior.",
            courtRatioDecidendi = "La Sala concluyó que la falta de literalidad y autonomía ostensible en el cartular impide la fuerza ejecutiva del Art. 439 inc. c) del C.P.C., declarándose procedente la excepción del Art. 448.",
            partiesArguments = "El acreedor ejecutante adujo que la enmienda en la fecha de vencimiento fue salvada de común acuerdo verbal entre las partes libradoras.",
            matchedArticles = listOf("Art. 439 inc. c) C.P.C.", "Art. 448 inc. d) C.P.C.", "Art. 1507 Código Civil")
        ),
        JurisprudenceRuling(
            id = "as-2024-315",
            number = "Acuerdo y Sentencia N° 315",
            year = 2024,
            tribunal = "Tribunal de Apelación en lo Civil y Comercial - Tercera Sala",
            sala = "Tercera Sala",
            date = "22 de Noviembre de 2024",
            reportingJudge = "Dr. Nery Villalba",
            matter = "Aranceles / Honorarios de Abogados",
            abstractText = "Fijación de honorarios en juicios de cuantía indeterminada. Aplicación preferente de los jornales mínimos legales fijados por ley especial arancelaria.",
            courtRatioDecidendi = "El órgano jurisdiccional resolvió que en las acciones declarativas donde no exista contenido económico cuantificable debe estarse estrictamente a las escalas fijadas en los Arts. 44 y ss. de la Ley 1376/88, computando el jornal legal diario fijado por el MTESS a la fecha de la regulación.",
            partiesArguments = "El profesional pretendía la aplicación analógica de un porcentaje sobre el patrimonio total social de la empresa demandada.",
            matchedArticles = listOf("Art. 32 Ley 1376/88", "Art. 44 Ley 1376/88", "Res. MTESS Jornal Minimo")
        )
    )

    val sampleMonitoredCases = listOf(
        MonitoredCase(
            id = "case-001",
            caseNumber = "452 / 2024",
            year = 2024,
            title = "Banco Atlas S.A. c/ Comercial del Este S.R.L. s/ Juicio Ejecutivo",
            court = "Juzgado de 1ra Instancia Civil y Comercial 4° Turno - Asunción",
            jurisdiction = "Civil y Comercial",
            lastActuationDate = "08/11/2026 09:30 hs",
            lastActuationSummary = "Providencia: Agréguese informe de la Dirección General de Registros Públicos s/ embargo.",
            hasUnreadActuation = true,
            nextActionRequired = "Urgir libramiento de mandamiento de embargo complementario (Plazo: 3 días)."
        ),
        MonitoredCase(
            id = "case-002",
            caseNumber = "128 / 2025",
            year = 2025,
            title = "Carlos Gómez c/ Logística Guaraní S.A. s/ Cobro de Guaraníes en Juicio Laboral",
            court = "Juzgado de 1ra Instancia del Trabajo 2° Turno - Asunción",
            jurisdiction = "Laboral",
            lastActuationDate = "07/11/2026 13:01 hs",
            lastActuationSummary = "Resolución A.I. N° 82: Fija fecha para audiencia de conciliación y prosecución.",
            hasUnreadActuation = false,
            nextActionRequired = "Preparar pliego de posiciones y notificar a testigos para el 20/11/2026."
        ),
        MonitoredCase(
            id = "case-003",
            caseNumber = "890 / 2024",
            year = 2024,
            title = "Agroforestal San Pedro S.A. c/ Consorcio Chaco s/ Cumplimiento de Contrato",
            court = "Juzgado Civil y Comercial 11° Turno - Asunción",
            jurisdiction = "Civil y Comercial",
            lastActuationDate = "05/11/2026 07:01 hs",
            lastActuationSummary = "Cédula de notificación electrónica remitida a secretaría con traslado de pericia contable.",
            hasUnreadActuation = false,
            nextActionRequired = "Evacuar traslado de pericia dentro del plazo procesal improrrogable."
        )
    )

    val sampleContractClauses = listOf(
        LegalClause(
            id = "cl-01",
            category = "Disposiciones Generales",
            title = "Capacidad y Personería Jurídica",
            summary = "Declaración de ambas partes sobre facultades legales y representación registral.",
            bodyText = "Las Partes declaran bajo fe de juramento encontrarse legalmente habilitadas y con plena capacidad jurídica de obrar conforme a las leyes de la República del Paraguay.",
            isMandatory = true,
            isSelected = true
        ),
        LegalClause(
            id = "cl-02",
            category = "Jornada y Remuneración",
            title = "Jornada Laboral y Límites Legales (Ley 213/93)",
            summary = "Jornada diurna máxima de 48 horas semanales (8 diarias) según Art. 194 C.T.",
            bodyText = "El Trabajador desempeñará sus funciones dentro del límite de la jornada legal ordinaria no excediendo 8 (ocho) horas diarias ni 48 (cuarenta y ocho) horas semanales, con descanso dominical íntegro.",
            isMandatory = true,
            isSelected = true
        ),
        LegalClause(
            id = "cl-03",
            category = "Seguridad Social",
            title = "Inscripción en IPS y Retenciones Previsionales",
            summary = "Obligación de retención y aporte al Seguro Social del IPS (Art. 84 C.T.).",
            bodyText = "El Empleador dará estricto cumplimiento al régimen del Seguro Social Obligatorio (IPS) desde el primer día de iniciación del servicio, reteniendo el 9% correspondiente al trabajador y aportando el 16.5% patronal.",
            isMandatory = true,
            isSelected = true
        ),
        LegalClause(
            id = "cl-04",
            category = "Confidencialidad",
            title = "Cláusula Estricta de Secreto Comercial y NDA",
            summary = "Protección de secretos comerciales, base de datos y know-how con indemnización pactada.",
            bodyText = "Toda información confidencial técnica, financiera o de clientes a la que el prestador o trabajador acceda durante la relación o con posterioridad a ella, no podrá ser transferida ni divulgada sin autorización previa y por escrito de la titular de los datos.",
            isMandatory = false,
            isSelected = true
        ),
        LegalClause(
            id = "cl-05",
            category = "Jurisdicción y Fuero",
            title = "Sometimiento a Tribunales de Asunción",
            summary = "Elección de fuero y prórroga expresa de jurisdicción a la Capital.",
            bodyText = "Para dirimir cualquier controversia derivada del presente instrumento, las partes fijan domicilios especiales y se someten expresamente a la jurisdicción de los Tribunales Ordinarios de la ciudad de Asunción, renunciando a cualquier otro fuero que pudiera corresponderles.",
            isMandatory = false,
            isSelected = true
        ),
        LegalClause(
            id = "cl-06",
            category = "Propiedad Intelectual",
            title = "Cesión de Derechos de Autor y Creaciones",
            summary = "Cesión automática de obras y desarrollos a favor de la empresa.",
            bodyText = "Todos los derechos patrimoniales sobre creaciones intelectuales, software, invenciones o informes elaborados en ejecución del presente acuerdo pertenecerán de manera exclusiva a la parte contratante conforme a la Ley de Derechos de Autor N° 1328/98.",
            isMandatory = false,
            isSelected = true
        ),
        LegalClause(
            id = "cl-07",
            category = "Compliance y Anticorrupción",
            title = "Cumplimiento Ético y Prevención de Lavado (SEPRELAD)",
            summary = "Declaración de licitud de fondos y cumplimiento normativo antilavado.",
            bodyText = "Las Partes garantizan que sus actividades y los fondos involucrados provienen de fuentes estrictamente lícitas y cumplen con los estándares de debida diligencia de la Ley N° 1015/97 y normas SEPRELAD.",
            isMandatory = false,
            isSelected = false
        )
    )

    val sampleComplianceChecklist = listOf(
        ComplianceCheckItem(
            id = "comp-01",
            category = "Registro y Formalización",
            requirement = "Inscripción en el Registro Obrero Patronal (REOP) del MTESS",
            normSource = "Resolución MTESS N° 198/2023",
            isCompliant = true,
            penaltyDegree = "Grave"
        ),
        ComplianceCheckItem(
            id = "comp-02",
            category = "Seguridad Social",
            requirement = "Inscripción y aportes al día en el Instituto de Previsión Social (IPS)",
            normSource = "Decreto Ley N° 1860/57 y Ley 213/93",
            isCompliant = true,
            penaltyDegree = "Gravísima"
        ),
        ComplianceCheckItem(
            id = "comp-03",
            category = "Documentación Laboral",
            requirement = "Libro de Registro de Sueldos y Jornales y Hojas Resumen Rubricadas",
            normSource = "Art. 232 Ley 213/93",
            isCompliant = false,
            penaltyDegree = "Grave"
        ),
        ComplianceCheckItem(
            id = "comp-04",
            category = "Salud y Seguridad en el Trabajo",
            requirement = "Comité de Salud y Seguridad Ocupacional constituido y registrado",
            normSource = "Ley N° 5804/17 de Salud Ocupacional",
            isCompliant = false,
            penaltyDegree = "Gravísima"
        ),
        ComplianceCheckItem(
            id = "comp-05",
            category = "Remuneración Legal",
            requirement = "Cumplimiento del Salario Mínimo Legal vigente (Gs. 117.077 diario)",
            normSource = "Resolución MTESS N° 670/2026",
            isCompliant = true,
            penaltyDegree = "Gravísima"
        )
    )

    /**
     * Mapeo de anonimizacion local (sin salida del dispositivo)
     */
    fun anonymizeLegalText(rawText: String): Pair<String, Map<String, String>> {
        val mapping = mutableMapOf<String, String>()
        var processed = rawText

        // 1. Regex para RUC paraguayo (ej: 80012345-6)
        val rucRegex = Regex("""\b\d{6,8}-\d\b""")
        var rucIndex = 1
        rucRegex.findAll(processed).forEach { match ->
            val token = "[RUC_$rucIndex]"
            if (!mapping.containsValue(match.value)) {
                mapping[token] = match.value
                processed = processed.replace(match.value, token)
                rucIndex++
            }
        }

        // 2. Regex para Cédulas paraguayas con puntos (ej: 4.123.456 o 1.234.567)
        val cedulaRegex = Regex("""\b\d{1,2}\.\d{3}\.\d{3}\b""")
        var cedulaIndex = 1
        cedulaRegex.findAll(processed).forEach { match ->
            val token = "[CEDULA_$cedulaIndex]"
            if (!mapping.containsValue(match.value)) {
                mapping[token] = match.value
                processed = processed.replace(match.value, token)
                cedulaIndex++
            }
        }

        // Reemplazo de palabras clave comunes
        val keywordsToToken = listOf(
            "Juan Pérez" to "[PERSONA_1]",
            "María González" to "[PERSONA_2]",
            "Carlos Benítez" to "[PERSONA_3]",
            "Agroganadera del Chaco S.A." to "[EMPRESA_1]",
            "Comercial Asunción S.R.L." to "[EMPRESA_2]",
            "Juzgado de Primera Instancia en lo Civil" to "[JUZGADO_1]"
        )

        for ((target, token) in keywordsToToken) {
            if (processed.contains(target, ignoreCase = true)) {
                mapping[token] = target
                processed = processed.replace(Regex(Regex.escape(target), RegexOption.IGNORE_CASE), token)
            }
        }

        return Pair(processed, mapping)
    }

    /**
     * Re-identificacion local
     */
    fun reidentifyText(anonymizedText: String, tokenMap: Map<String, String>): String {
        var restored = anonymizedText
        for ((token, original) in tokenMap) {
            restored = restored.replace(token, original)
        }
        return restored
    }
}

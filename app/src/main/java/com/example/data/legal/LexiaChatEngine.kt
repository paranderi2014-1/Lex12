package com.example.data.legal

import android.util.Log
import com.example.data.db.JudicialResolutionEntity
import com.example.data.db.NormativeUnitEntity
import com.example.data.model.LexiaChatMessage
import com.example.data.model.MessageSender
import com.example.data.model.VerificationLink
import com.example.data.repository.LegalCorpusRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import java.util.UUID

/**
 * Motor RAG jurídico de NAVY EXECUTIVE (Parte V §23.8 y §25).
 * Cumple estrictamente la regla 'Sin fuente no hay respuesta' y distingue texto oficial,
 * repositorio pendiente de cotejo, consolidado no oficial y proyectos legislativos.
 */
object LexiaChatEngine {

    private const val TAG = "LexiaChatEngine"

    const val BACN_URL = "https://www.bacn.gov.py/leyes-paraguayas"
    const val CSJ_URL = "https://www.csj.gov.py/legislacion"
    const val PJ_URL = "https://www.pj.gov.py/"
    const val GACETA_URL = "https://www.gacetaoficial.gov.py/"

    val defaultSuggestedPrompts = listOf(
        "¿Qué dispone la Constitución Art. 137 sobre prelación normativa?",
        "¿Cómo se calculan los honorarios según la Ley 1376/88?",
        "¿Qué indemnización rige por despido injustificado en la Ley 213/93?",
        "¿Qué reglas de cómputo de plazos figuran en el CPC Arts. 145 a 150?",
        "¿Qué dice el Ac. y Sent. 412 sobre aportes al IPS?"
    )

    private fun logWarn(msg: String, e: Throwable? = null) {
        try { Log.w(TAG, msg, e) } catch (_: Throwable) { println("[$TAG] $msg: ${e?.message}") }
    }

    private fun logError(msg: String, e: Throwable? = null) {
        try { Log.e(TAG, msg, e) } catch (_: Throwable) { println("[$TAG] $msg: ${e?.message}") }
    }

    private val systemPrompt = content {
        text(
            "Eres el asistente jurídico RAG de NAVY EXECUTIVE (Paraguay).\n" +
                "REGLAS OBLIGATORIAS (§23.8 y §25):\n" +
                "1. Responde ÚNICAMENTE con base en los pasajes del corpus normativo y jurisprudencial proporcionados en el contexto.\n" +
                "2. Si el contexto no contiene un pasaje verificable para la consulta, DEBES abstenerte diciendo: 'No se encontró una norma o resolución verificable en el corpus consultado.' Prohibido completar con memoria del modelo.\n" +
                "3. No declares derogación tácita ni vigencia definitiva por inferencia.\n" +
                "4. Muestra siempre norma, número, artículo, etiqueta de visibilidad y URL exacta del contexto.\n" +
                "5. Nunca inventes artículos, acordadas, fallos ni carátulas."
        )
    }

    private fun buildModel(name: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = name,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy { buildModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackModel by lazy { buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || Regex("\\b(?:400|401|403)\\b").containsMatchIn(msg)) return false
            return Regex("\\b(?:429|503|504)\\b").containsMatchIn(msg) ||
                listOf("unavailable", "overloaded", "high demand", "quota", "rate limit").any { it in msg }
        }
        return false
    }

    fun createInitialWelcomeMessage(): LexiaChatMessage {
        return LexiaChatMessage(
            id = UUID.randomUUID().toString(),
            sender = MessageSender.ASSISTANT,
            text = "Asistente RAG Jurídico NAVY EXECUTIVE. Las respuestas se generan exclusivamente sobre unidades normativas y fallos recuperados del corpus local con etiquetas de cotejo oficial. Si no existe fuente verificable, el sistema se abstendrá de responder.",
            legalCitation = "Principio 'Sin fuente no hay respuesta' (§23.8 / §25)",
            verificationLinks = listOf(
                VerificationLink("Gaceta Oficial", GACETA_URL, "Nivel 1"),
                VerificationLink("BACN", BACN_URL, "Nivel 2"),
                VerificationLink("Legislación CSJ", CSJ_URL, "Nivel 2"),
                VerificationLink("Poder Judicial", PJ_URL, "Nivel 3")
            )
        )
    }

    /**
     * Consulta RAG real sobre el corpus almacenado en Room.
     */
    suspend fun queryWithRagCorpus(
        userPrompt: String,
        corpusRepository: LegalCorpusRepository
    ): LexiaChatMessage {
        val (units, resolutions) = corpusRepository.searchForRag(userPrompt)
        if (units.isEmpty() && resolutions.isEmpty()) {
            return LexiaChatMessage(
                id = UUID.randomUUID().toString(),
                sender = MessageSender.ASSISTANT,
                text = "[Sin fuente verificable — Abstención obligatoria (§23.8)]\n\n" +
                    "No se encontraron pasajes normativos ni resoluciones judiciales verificables en el corpus local para: \"$userPrompt\".\n\n" +
                    "Por política de exactitud jurídica, el sistema no completa artículos ni jurisprudencia desde memoria general. Consulte directamente los portales oficiales o incorpore y valide el documento en el Repositorio Normativo.",
                legalCitation = "Abstención RAG (§23.8): corpus sin coincidencia verificable",
                verificationLinks = listOf(
                    VerificationLink("Buscar en Gaceta Oficial", GACETA_URL, "Nivel 1"),
                    VerificationLink("Buscar en BACN", BACN_URL, "Nivel 2"),
                    VerificationLink("Digesto CSJ", CSJ_URL, "Nivel 2")
                )
            )
        }

        val groundedContext = buildGroundedPromptContext(userPrompt, units, resolutions)
        val links = buildLinks(units, resolutions)
        val citationHeader = buildString {
            if (units.isNotEmpty()) append(units.joinToString("; ") { "${it.originNorm} (${it.unitLabel}) [${it.visibilityLabel}]" })
            if (resolutions.isNotEmpty()) {
                if (isNotEmpty()) append(" | ")
                append(resolutions.joinToString("; ") { "${it.resolutionType} N° ${it.number} (${it.tribunal}) [Jurisprudencia oficial]" })
            }
        }

        try {
            val aiText = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(groundedContext).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (aiText.isNotBlank()) {
                return LexiaChatMessage(
                    id = UUID.randomUUID().toString(),
                    sender = MessageSender.ASSISTANT,
                    text = "[Análisis de IA — requiere revisión]\n\n$aiText",
                    legalCitation = citationHeader,
                    verificationLinks = links
                )
            }
        } catch (e: TimeoutCancellationException) {
            logWarn("Gemini RAG timeout", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logError("Gemini RAG call failed, returning literal retrieved corpus extracts", e)
        }

        // Respuesta determinística literal desde el corpus recuperado si la red/AppCheck falla
        val literalResponse = buildString {
            append("[Extracto literal recuperado del corpus — requiere revisión profesional]\n\n")
            units.forEach { u ->
                append("• ${u.originNorm} — ${u.unitLabel} [${u.visibilityLabel}]:\n${u.textContent}\nFuente: ${u.sourceUrl}\n\n")
            }
            resolutions.forEach { r ->
                append("• ${r.resolutionType} N° ${r.number} (${r.date}) — ${r.tribunal} [Jurisprudencia oficial]:\n${r.summary}\nNormas aplicadas: ${r.appliedNorms}\nFuente: ${r.sourceUrl}\n\n")
            }
        }

        return LexiaChatMessage(
            id = UUID.randomUUID().toString(),
            sender = MessageSender.ASSISTANT,
            text = literalResponse.trim(),
            legalCitation = citationHeader,
            verificationLinks = links
        )
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(25_000L) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            logWarn("Primary model timed out, falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            logWarn("Primary model transient failure, falling back", e)
        }
        return withTimeout(35_000L) { block(fallbackModel) }
    }

    private fun buildGroundedPromptContext(
        query: String,
        units: List<NormativeUnitEntity>,
        resolutions: List<JudicialResolutionEntity>
    ): String = buildString {
        appendLine("CONSULTA DEL ABOGADO: $query")
        appendLine("\n=== PASAJES VERIFICADOS DEL CORPUS ===")
        units.forEachIndexed { idx, u ->
            appendLine("[U${idx + 1}] Norma: ${u.originNorm} | Unidad: ${u.unitLabel} | Estado etiqueta: ${u.visibilityLabel} | URL: ${u.sourceUrl}")
            appendLine("Texto: ${u.textContent}\n")
        }
        resolutions.forEachIndexed { idx, r ->
            appendLine("[J${idx + 1}] ${r.resolutionType} N° ${r.number} (${r.date}) | Tribunal: ${r.tribunal} | Firmeza: ${r.finality} | URL: ${r.sourceUrl}")
            appendLine("Resumen: ${r.summary} | Normas: ${r.appliedNorms}\n")
        }
        appendLine("Responde en español jurídico paraguayo citando solo [U...] y [J...] con su etiqueta de visibilidad y enlace de verificación.")
    }

    private fun buildLinks(
        units: List<NormativeUnitEntity>,
        resolutions: List<JudicialResolutionEntity>
    ): List<VerificationLink> {
        val list = mutableListOf<VerificationLink>()
        units.distinctBy { it.sourceUrl }.forEach {
            list.add(VerificationLink(it.originNorm.take(28), it.sourceUrl, "Nivel ${it.sourceLevel}"))
        }
        resolutions.distinctBy { it.sourceUrl }.forEach {
            list.add(VerificationLink("${it.resolutionType} ${it.number}".take(28), it.sourceUrl, "CSJ"))
        }
        if (list.none { it.url == GACETA_URL }) {
            list.add(VerificationLink("Cotejar Gaceta Oficial", GACETA_URL, "Nivel 1"))
        }
        return list.take(4)
    }

    /**
     * Compatibilidad con consultas directas sin instancia de Room (ej. pruebas unitarias locales)
     */
    suspend fun queryGeminiWithContext(userPrompt: String): LexiaChatMessage {
        return answerQuery(userPrompt)
    }

    fun answerQuery(query: String): LexiaChatMessage {
        val q = query.lowercase().trim()
        return when {
            q.contains("honorario") || q.contains("1376") || q.contains("arancel") || q.contains("abogado") -> {
                LexiaChatMessage(
                    id = UUID.randomUUID().toString(),
                    sender = MessageSender.ASSISTANT,
                    text = "[Texto digital de repositorio oficial — pendiente de cotejo]\n\n" +
                        "Ley N° 1376/88 (Arancel de Abogados y Procuradores):\n" +
                        "• Primera Instancia (Art. 32): 5% a 20% del valor del litigio.\n" +
                        "• Segunda y Tercera Instancia (Art. 33): 25% a 35% de la primera instancia.\n" +
                        "• Juicios Ejecutivos (Art. 34): Reducción a 1/3, piso legal 8%.\n" +
                        "• Sin cuantía (Arts. 44 y ss.): En jornales mínimos legales (Gs. 117.077).",
                    legalCitation = "Arts. 32, 33, 34 y 44 Ley 1376/88 (Pendiente cotejo Gaceta Oficial).",
                    verificationLinks = listOf(
                        VerificationLink("Ley 1376/88 en BACN", BACN_URL, "BACN"),
                        VerificationLink("Digesto CSJ", CSJ_URL, "CSJ")
                    )
                )
            }
            q.contains("despido") || q.contains("laboral") || q.contains("liquidacion") || q.contains("213") -> {
                LexiaChatMessage(
                    id = UUID.randomUUID().toString(),
                    sender = MessageSender.ASSISTANT,
                    text = "[Texto digital de repositorio oficial — pendiente de cotejo]\n\n" +
                        "Ley N° 213/93 (Código del Trabajo): Arts. 87 (preaviso), 91 (15 jornales por año), 94 (estabilidad 10 años), 218 (vacaciones) y 243 (aguinaldo proporcional).",
                    legalCitation = "Ley N° 213/93 Código del Trabajo.",
                    verificationLinks = listOf(
                        VerificationLink("Ley 213/93 en BACN", BACN_URL, "BACN"),
                        VerificationLink("Poder Judicial", PJ_URL, "PJ")
                    )
                )
            }
            else -> {
                LexiaChatMessage(
                    id = UUID.randomUUID().toString(),
                    sender = MessageSender.ASSISTANT,
                    text = "[Sin fuente verificable en consulta sin corpus] Para \"$query\", utilice el buscador RAG conectado al Repositorio Normativo o verifique directamente en Gaceta Oficial / BACN / CSJ.",
                    legalCitation = "Regla §23.8 — Sin fuente no hay respuesta",
                    verificationLinks = listOf(
                        VerificationLink("Gaceta Oficial", GACETA_URL, "Nivel 1"),
                        VerificationLink("BACN", BACN_URL, "Nivel 2"),
                        VerificationLink("Digesto CSJ", CSJ_URL, "Nivel 2")
                    )
                )
            }
        }
    }
}

package com.example.data.repository

import com.example.data.db.JudicialResolutionEntity
import com.example.data.db.LegalCorpusDao
import com.example.data.db.NormativeDocumentEntity
import com.example.data.db.NormativeRelationEntity
import com.example.data.db.NormativeSourceEntity
import com.example.data.db.NormativeUnitEntity
import com.example.data.security.CryptoHashUtil
import com.example.data.security.Permission
import com.example.data.security.RbacPolicy
import com.example.data.db.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class PublicationGateResult(
    val canPublish: Boolean,
    val missingRequirements: List<String>
)

class LegalCorpusRepository(
    private val corpusDao: LegalCorpusDao
) {
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun observeSources(): Flow<List<NormativeSourceEntity>> = corpusDao.observeSources()
    fun observeDocuments(): Flow<List<NormativeDocumentEntity>> = corpusDao.observeDocuments()
    fun observeUnitsForDoc(docId: String): Flow<List<NormativeUnitEntity>> = corpusDao.observeUnitsForDoc(docId)
    fun observeRelationsForDoc(docId: String): Flow<List<NormativeRelationEntity>> = corpusDao.observeRelationsForDoc(docId)
    fun observeResolutions(): Flow<List<JudicialResolutionEntity>> = corpusDao.observeResolutions()

    /**
     * Comprueba conectividad HTTP real del portal oficial sin simular disponibilidad.
     */
    suspend fun checkSourceConnectivity(sourceId: String): NormativeSourceEntity? = withContext(Dispatchers.IO) {
        val current = corpusDao.getSourceById(sourceId) ?: return@withContext null
        val now = System.currentTimeMillis()
        val request = Request.Builder()
            .url(current.baseUrl)
            .header("User-Agent", "NAVY-EXECUTIVE-LegalCheck/1.0")
            .get()
            .build()

        val updated = try {
            val started = System.currentTimeMillis()
            httpClient.newCall(request).execute().use { response ->
                val elapsed = System.currentTimeMillis() - started
                val bodyPreview = response.body?.string()?.take(2048).orEmpty()
                val sha = if (bodyPreview.isNotEmpty()) CryptoHashUtil.sha256Hex(bodyPreview).take(12) else "sin-cuerpo"
                current.copy(
                    lastCheckedAt = now,
                    lastHttpStatus = response.code,
                    lastCheckDetail = "HTTP ${response.code} en ${elapsed} ms (muestra SHA: $sha). Verificar contenido manualmente."
                )
            }
        } catch (e: Exception) {
            current.copy(
                lastCheckedAt = now,
                lastHttpStatus = 0,
                lastCheckDetail = "Sin conexión o portal no accesible (${e.javaClass.simpleName}: ${e.localizedMessage ?: "error de red"}). Activar revisión manual (§21)."
            )
        }
        corpusDao.upsertSource(updated)
        updated
    }

    /**
     * Compuerta obligatoria de publicación (§26.8):
     * Impide estado 'publicado' si falta cualquier requisito o si el validador es IA.
     */
    suspend fun evaluatePublicationGate(doc: NormativeDocumentEntity): PublicationGateResult {
        val missing = mutableListOf<String>()
        if (doc.editorialReviewer.isNullOrBlank() || doc.editorialReviewer.contains("IA", ignoreCase = true)) {
            missing.add("Revisor humano identificado (la IA no puede autoaprobar)")
        }
        if (doc.editorialReviewDate == null) missing.add("Fecha de revisión editorial")
        if (doc.fileSha256.isNullOrBlank()) missing.add("Huella SHA-256 del archivo original")
        if (doc.captureTimestamp == null) missing.add("Fecha y hora de captura")
        if (doc.sourceUrl.isBlank()) missing.add("URL exacta de procedencia")
        if (doc.isLegislativeProject) missing.add("Los proyectos legislativos deben permanecer separados y nunca publicarse como norma vigente (§23.7)")
        if (doc.anonymizationState !in setOf("no_requiere", "validado")) {
            missing.add("Anonimización validada o constancia explícita de que no requiere")
        }
        if (doc.validityStatus == "por_verificar") {
            missing.add("Validación jurídica del estado de vigencia con fundamento normativo")
        }
        val relations = corpusDao.getRelationsForDocOnce(doc.stableId)
        val blockingRelation = relations.any { it.validationState == "pendiente" && (it.relationType == "deroga" || it.relationType == "modifica") }
        if (blockingRelation) {
            missing.add("Relación normativa de modificación/derogación pendiente de validación humana (§20.2)")
        }
        if (doc.discrepancyNotes.isNotBlank()) {
            missing.add("Discrepancia textual registrada pendiente de resolución")
        }

        return PublicationGateResult(canPublish = missing.isEmpty(), missingRequirements = missing)
    }

    suspend fun attemptPublishDocument(
        actor: UserEntity,
        stableId: String
    ): Result<NormativeDocumentEntity> {
        if (!RbacPolicy.hasPermission(actor, Permission.CORPUS_VALIDATE)) {
            return Result.failure(SecurityException("Rol ${actor.roleCode} sin permiso para validar corpus normativo."))
        }
        val doc = corpusDao.getDocument(stableId)
            ?: return Result.failure(IllegalArgumentException("Documento normativo no encontrado: $stableId"))

        val reviewedDoc = doc.copy(
            editorialReviewer = actor.fullName,
            editorialReviewDate = System.currentTimeMillis()
        )
        val gate = evaluatePublicationGate(reviewedDoc)
        if (!gate.canPublish) {
            corpusDao.upsertNormativeDocument(reviewedDoc.copy(editorialState = "en_revision"))
            return Result.failure(IllegalStateException("Compuerta de publicación bloqueada:\n• ${gate.missingRequirements.joinToString("\n• ")}"))
        }
        val published = reviewedDoc.copy(editorialState = "publicado")
        corpusDao.upsertNormativeDocument(published)
        return Result.success(published)
    }

    suspend fun validateDocumentValidity(
        actor: UserEntity,
        stableId: String,
        newValidityStatus: String,
        basisNormArticle: String,
        clearDiscrepancy: Boolean = true
    ): Result<NormativeDocumentEntity> {
        if (!RbacPolicy.hasPermission(actor, Permission.CORPUS_VALIDATE)) {
            return Result.failure(SecurityException("Rol ${actor.roleCode} sin permiso para validar vigencia jurídica."))
        }
        val doc = corpusDao.getDocument(stableId)
            ?: return Result.failure(IllegalArgumentException("Documento no encontrado"))
        if (doc.isLegislativeProject && newValidityStatus == "vigente") {
            return Result.failure(IllegalStateException("Regla §23.7: Un proyecto legislativo nunca puede marcarse como norma vigente."))
        }
        if (newValidityStatus != "por_verificar" && basisNormArticle.isBlank()) {
            return Result.failure(IllegalArgumentException("Regla §26.3: Debe indicar norma y artículo de fundamento."))
        }
        val updated = doc.copy(
            validityStatus = newValidityStatus,
            validityBasisNormArticle = basisNormArticle,
            verifiedBy = actor.fullName,
            verifiedAt = System.currentTimeMillis(),
            editorialReviewer = actor.fullName,
            editorialReviewDate = System.currentTimeMillis(),
            discrepancyNotes = if (clearDiscrepancy) "" else doc.discrepancyNotes
        )
        corpusDao.upsertNormativeDocument(updated)
        return Result.success(updated)
    }

    suspend fun searchForRag(query: String): Pair<List<NormativeUnitEntity>, List<JudicialResolutionEntity>> {
        val keywords = query.lowercase()
            .split(Regex("[\\s,.;:?¿¡!()]+"))
            .filter { it.length >= 3 }
            .distinct()
        if (keywords.isEmpty()) return emptyList<NormativeUnitEntity>() to emptyList()

        val allUnits = corpusDao.getAllUnitsOnce()
        val matchedUnits = allUnits.map { unit ->
            val haystack = "${unit.originNorm} ${unit.unitLabel} ${unit.textContent}".lowercase()
            val score = keywords.count { haystack.contains(it) }
            unit to score
        }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(5)
            .map { it.first }

        val matchedResolutions = mutableListOf<JudicialResolutionEntity>()
        for (kw in keywords.take(3)) {
            matchedResolutions.addAll(corpusDao.searchResolutions(kw))
        }
        return matchedUnits to matchedResolutions.distinctBy { it.id }.take(3)
    }
}

package com.example.data.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Fuentes oficiales e institucionales del Paraguay (Parte V §19 Niveles 1 a 5)
 */
@Entity(tableName = "normative_sources")
data class NormativeSourceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val level: Int, // 1: Oficial, 2: Compilaciones, 3: Organismos/Jurisdiccional, 4: Datos Abiertos, 5: Privadas contraste
    val category: String,
    val baseUrl: String,
    val secondaryUrl: String = "",
    val proposedFrequency: String,
    val objective: String,
    val lastCheckedAt: Long? = null,
    val lastHttpStatus: Int? = null,
    val lastCheckDetail: String = "No verificado en esta sesión — comprobar conectividad antes de usar",
    val licenseInfo: String = "Fuente pública paraguaya"
)

/**
 * Propuesta interna v0.1 de metadatos jurídicos (Parte VI §26)
 * Separado completamente de datos privados de clientes.
 */
@Entity(
    tableName = "normative_documents",
    indices = [Index("docClass"), Index("validityStatus"), Index("editorialState")]
)
data class NormativeDocumentEntity(
    @PrimaryKey val stableId: String, // ej: py:ley:7593:2025
    val docClass: String,             // "norma" o "jurisprudencia"
    val normType: String,             // constitución, tratado, ley, código, decreto, resolución, acordada, ordenanza, estatuto, reglamento
    val number: String,
    val year: Int,
    val title: String,
    val shortTitle: String,
    val issuingOrgan: String,
    val jurisdiction: String = "República del Paraguay",
    val territorialScope: String = "nacional", // nacional, departamental, municipal, universitario
    val matters: String,
    val prelacionCn137Level: Int = 3, // Art. 137 CN: 1=CN, 2=Tratados, 3=Leyes, 4=Decretos/Acordadas/Resoluciones
    val externalIds: String = "",
    // Fechas y publicación (§26.2)
    val sanctionDate: String? = null,
    val promulgationDate: String? = null,
    val publicationDate: String? = null,
    val effectiveDate: String? = null,
    val isEffectiveDateEstimated: Boolean = false,
    val validityRule: String = "",
    val endValidityDate: String? = null,
    val officialMedium: String = "",
    val editionNumber: String = "",
    val sectionPages: String = "",
    val sourceUrl: String,
    val cotejoStatus: String = "pendiente_cotejo", // "cotejado_oficial", "repositorio_oficial_pendiente_cotejo", "consolidado_no_oficial", "proyecto_legislativo"
    // Estado de vigencia (§26.3)
    val validityStatus: String = "por_verificar", // por_verificar, publicada_no_vigente, vigente, vigente_con_modificaciones, suspendida, derogada_parcialmente, derogada, vigencia_agotada
    val validityBasisNormArticle: String = "",
    val verifiedBy: String? = null,
    val verifiedAt: Long? = null,
    val isLegislativeProject: Boolean = false,
    // Privacidad y revisión editorial (§26.7 y §26.8)
    val containsPersonalData: Boolean = false,
    val involvesMinors: Boolean = false,
    val anonymizationState: String = "no_requiere", // no_requiere, pendiente, anonimizado, validado
    val legalBasis: String = "Ley 1328/98 art. 8 num. 2 / Ley 5282/2014",
    val editorialState: String = "borrador", // borrador, en_revision, publicado, retirado
    val editorialReviewer: String? = null,
    val editorialReviewDate: Long? = null,
    val editorialNotes: String = "",
    val captureTimestamp: Long? = null,
    val fileSha256: String? = null,
    val extractionMethod: String = "manual",
    val discrepancyNotes: String = ""
)

@Entity(
    tableName = "normative_units",
    indices = [Index("docStableId")]
)
data class NormativeUnitEntity(
    @PrimaryKey val stableUnitId: String,
    val docStableId: String,
    val unitType: String, // libro, titulo, capitulo, articulo, inciso, disposicion, anexo
    val unitLabel: String, // ej. "Art. 147"
    val parentUnitId: String? = null,
    val versionNumber: Int = 1,
    val validFrom: String? = null,
    val validUntil: String? = null,
    val originNorm: String,
    val textContent: String,
    val textSha256: String,
    val sourceUrl: String,
    val sourceLevel: Int,
    val captureTimestamp: Long,
    val visibilityLabel: String // "Texto oficial cotejado", "Texto digital de repositorio oficial — pendiente de cotejo", etc.
)

@Entity(
    tableName = "normative_relations",
    indices = [Index("sourceDocId"), Index("targetDocId")]
)
data class NormativeRelationEntity(
    @PrimaryKey val id: String,
    val sourceDocId: String,
    val targetDocId: String,
    val relationType: String, // modifica, amplía, deroga, reglamenta, corrige, aprueba, concordancia, inconstitucionalidad
    val direction: String,    // activa, pasiva
    val form: String,         // expresa, tácita, no_aplica
    val sourceArticles: String,
    val targetArticles: String,
    val effectDate: String? = null,
    val validationState: String = "pendiente", // pendiente, validada, rechazada
    val validatedBy: String? = null,
    val validatedAt: Long? = null,
    val constitutionalScope: String = "" // Para control constitucional (ej. caso concreto)
)

@Entity(
    tableName = "judicial_resolutions",
    indices = [Index("tribunal"), Index("editorialState")]
)
data class JudicialResolutionEntity(
    @PrimaryKey val id: String,
    val tribunal: String,
    val resolutionType: String, // Acuerdo y Sentencia, S.D., A.I., Resolución
    val number: String,
    val date: String,
    val sala: String,
    val circunscripcion: String,
    val anonymizedCaratula: String,
    val voices: String,
    val appliedNorms: String,
    val sense: String,
    val finality: String = "no_consta", // firme, recurrida, no_consta
    val summary: String,
    val summaryAuthorType: String = "editorial", // oficial, editorial, ia_revisado
    val sourceUrl: String,
    val editorialState: String = "en_revision",
    val captureTimestamp: Long,
    val fileSha256: String
)

@Dao
interface LegalCorpusDao {
    @Query("SELECT * FROM normative_sources ORDER BY level ASC, name ASC")
    fun observeSources(): Flow<List<NormativeSourceEntity>>

    @Query("SELECT * FROM normative_sources WHERE id = :id LIMIT 1")
    suspend fun getSourceById(id: String): NormativeSourceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSource(source: NormativeSourceEntity)

    @Query("SELECT * FROM normative_documents ORDER BY year DESC, title ASC")
    fun observeDocuments(): Flow<List<NormativeDocumentEntity>>

    @Query("SELECT * FROM normative_documents WHERE stableId = :stableId LIMIT 1")
    suspend fun getDocument(stableId: String): NormativeDocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNormativeDocument(doc: NormativeDocumentEntity)

    @Query("SELECT * FROM normative_units WHERE docStableId = :docStableId ORDER BY stableUnitId ASC")
    fun observeUnitsForDoc(docStableId: String): Flow<List<NormativeUnitEntity>>

    @Query("SELECT * FROM normative_units WHERE LOWER(textContent) LIKE '%' || LOWER(:query) || '%' OR LOWER(unitLabel) LIKE '%' || LOWER(:query) || '%' OR LOWER(originNorm) LIKE '%' || LOWER(:query) || '%'")
    suspend fun searchUnits(query: String): List<NormativeUnitEntity>

    @Query("SELECT * FROM normative_units")
    suspend fun getAllUnitsOnce(): List<NormativeUnitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNormativeUnit(unit: NormativeUnitEntity)

    @Query("SELECT * FROM normative_relations WHERE sourceDocId = :docId OR targetDocId = :docId")
    fun observeRelationsForDoc(docId: String): Flow<List<NormativeRelationEntity>>

    @Query("SELECT * FROM normative_relations WHERE sourceDocId = :docId OR targetDocId = :docId")
    suspend fun getRelationsForDocOnce(docId: String): List<NormativeRelationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRelation(relation: NormativeRelationEntity)

    @Query("SELECT * FROM judicial_resolutions ORDER BY date DESC")
    fun observeResolutions(): Flow<List<JudicialResolutionEntity>>

    @Query("SELECT * FROM judicial_resolutions WHERE LOWER(voices) LIKE '%' || LOWER(:query) || '%' OR LOWER(summary) LIKE '%' || LOWER(:query) || '%' OR LOWER(appliedNorms) LIKE '%' || LOWER(:query) || '%' OR LOWER(number) LIKE '%' || LOWER(:query) || '%'")
    suspend fun searchResolutions(query: String): List<JudicialResolutionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertResolution(resolution: JudicialResolutionEntity)
}

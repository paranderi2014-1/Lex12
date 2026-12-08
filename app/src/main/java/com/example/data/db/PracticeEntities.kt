package com.example.data.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "clients",
    indices = [Index("orgId"), Index("documentNumber")]
)
data class ClientEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val name: String,
    val clientType: String, // "Persona Física" o "Persona Jurídica"
    val documentType: String, // "C.I." o "RUC"
    val documentNumber: String,
    val email: String,
    val phone: String,
    val address: String,
    val city: String,
    val legalBasis: String, // Ley 7593/2025 base jurídica
    val conflictCheckStatus: String = "Sin Conflicto", // "Pendiente", "Sin Conflicto", "Conflicto Detectado"
    val conflictNotes: String = "",
    val isProspect: Boolean = false,
    val isActive: Boolean = true,
    val representatives: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "client_contacts",
    indices = [Index("clientId")]
)
data class ClientContactEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val clientId: String,
    val fullName: String,
    val roleTitle: String,
    val email: String,
    val phone: String,
    val isAuthorizedRepresentative: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "legal_cases",
    indices = [Index("orgId"), Index("clientId"), Index("internalNumber", unique = true)]
)
data class LegalCaseEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val internalNumber: String,
    val judicialNumber: String = "",
    val judicialYear: String = "",
    val titleCaratula: String,
    val clientId: String,
    val areaDepartment: String,
    val matter: String,
    val submatter: String = "",
    val fuero: String,
    val isJudicial: Boolean = true,
    val courtOrgan: String = "",
    val circunscripcion: String = "",
    val city: String = "",
    val secretariado: String = "",
    val magistrate: String = "",
    val opposingParty: String = "",
    val opposingRole: String = "",
    val caseObject: String,
    val priority: String = "Media", // "Baja", "Media", "Alta", "Crítica"
    val status: String = "Activo", // 10 estados obligatorios §4.8
    val leadLawyerId: String,
    val leadLawyerName: String,
    val lastActuationDate: String = "",
    val nextActuationPlanned: String = "",
    // Gestión estratégica reservada (§4.4)
    val strategyObjectives: String = "",
    val strategyTheory: String = "",
    val strategyRisks: String = "",
    val strategyAvailableProofs: String = "",
    val strategyPlan: String = "",
    val strategyNegotiation: String = "",
    val strategyNextMilestones: String = "",
    val strategyEstimatedSuccessNote: String = "", // Nunca predicción objetiva; con autor, fecha, criterios e incertidumbre
    val riskAuthor: String = "",
    val riskUpdatedAt: Long = 0L,
    val riskCriteria: String = "",
    val riskUncertaintyLevel: String = "",
    // Cierre autorizado (§4.8 y §17 Etapa 8)
    val closureReason: String = "",
    val closureChecklistJson: String = "",
    val closedByUserId: String = "",
    val closedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "case_team_members",
    indices = [Index("caseId"), Index("userId")]
)
data class CaseTeamEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val caseId: String,
    val userId: String,
    val userName: String,
    val roleInCase: String,
    val assignmentStatus: String = "Aceptada", // "Pendiente", "Aceptada", "Rechazada"
    val canViewStrategy: Boolean = false,
    val canViewFinances: Boolean = false,
    val canEdit: Boolean = true,
    val assignedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "case_relations",
    indices = [Index("sourceCaseId"), Index("targetCaseId")]
)
data class CaseRelationEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val sourceCaseId: String,
    val targetCaseId: String,
    val relationType: String, // "Mismo cliente", "Grupo económico", "Contrato", "Litigio conexo", "Antecedente"
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "actuations",
    indices = [Index("caseId"), Index("createdAt")]
)
data class ActuationEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val caseId: String,
    val type: String, // Presentación, Notificación, Providencia, A.I., Sentencia, Audiencia, Recurso, Acuerdo, Reunión, Comunicación, Cambio de Estado
    val title: String,
    val description: String,
    val sourceDocRef: String = "",
    val factDate: String,         // Fecha del hecho
    val loadedAt: Long,           // Fecha de carga en el sistema
    val notificationDate: String = "", // Fecha de notificación judicial/real
    val createdByUserId: String,
    val createdByUserName: String,
    val visibleToClient: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "case_folders",
    indices = [Index("caseId")]
)
data class CaseFolderEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val caseId: String,
    val name: String,
    val isPrivate: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "documents",
    indices = [Index("caseId"), Index("shareToken")]
)
data class DocumentEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val caseId: String,
    val folderId: String,
    val title: String,
    val category: String, // 14 categorías §6.1
    val currentVersionNumber: Int = 1,
    val status: String = "Borrador", // "Borrador", "En Revisión", "Aprobado", "Archivado"
    val tags: String = "",
    val ocrExtractedText: String = "",
    val ocrRequiresHumanCheck: Boolean = false,
    val ocrVerifiedBy: String = "",
    val aiSuggestedTags: String = "",
    val aiTagsConfirmed: Boolean = true,
    val signatureType: String = "Ninguna", // "Ninguna", "Aceptación Interna", "Firma Electrónica", "Firma Digital"
    val signatureStatus: String = "Sin validar — integración externa pendiente",
    val shareToken: String? = null,
    val shareExpiresAt: Long? = null,
    val shareRevoked: Boolean = false,
    val visibleToClient: Boolean = false,
    val uploadedByUserId: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "document_versions",
    indices = [Index("documentId")]
)
data class DocumentVersionEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val documentId: String,
    val versionNumber: Int,
    val contentOrRef: String,
    val sha256Hash: String,
    val changeReason: String,
    val authorUserId: String,
    val authorName: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "evidences",
    indices = [Index("caseId")]
)
data class EvidenceEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val caseId: String,
    val title: String,
    val mediaType: String, // Fotografía, Video, Audio, Informe Técnico, Prueba Documental
    val originSource: String,
    val receivedDate: String,
    val custodianUserId: String,
    val custodianName: String,
    val description: String,
    val sha256Hash: String,
    val originalUriOrRef: String,
    val isOriginalPreserved: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface PracticeDao {
    @Query("SELECT * FROM clients WHERE orgId = :orgId ORDER BY name ASC")
    fun observeClients(orgId: String): Flow<List<ClientEntity>>

    @Query("SELECT * FROM clients WHERE id = :clientId LIMIT 1")
    suspend fun getClientById(clientId: String): ClientEntity?

    @Query("SELECT * FROM clients WHERE orgId = :orgId AND (LOWER(name) LIKE '%' || LOWER(:query) || '%' OR documentNumber LIKE '%' || :query || '%')")
    suspend fun searchClients(orgId: String, query: String): List<ClientEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertClient(client: ClientEntity)

    @Query("SELECT * FROM client_contacts WHERE clientId = :clientId")
    fun observeClientContacts(clientId: String): Flow<List<ClientContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContact(contact: ClientContactEntity)

    @Query("SELECT * FROM legal_cases WHERE orgId = :orgId ORDER BY updatedAt DESC")
    fun observeAllCases(orgId: String): Flow<List<LegalCaseEntity>>

    @Query("SELECT * FROM legal_cases WHERE id = :caseId LIMIT 1")
    suspend fun getCaseById(caseId: String): LegalCaseEntity?

    @Query("SELECT COUNT(*) FROM legal_cases WHERE orgId = :orgId AND (internalNumber = :internalNumber OR (:judicialNumber != '' AND judicialNumber = :judicialNumber))")
    suspend fun countDuplicateCaseNumbers(orgId: String, internalNumber: String, judicialNumber: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCase(legalCase: LegalCaseEntity)

    @Query("SELECT * FROM case_team_members WHERE orgId = :orgId")
    fun observeAllTeamMembers(orgId: String): Flow<List<CaseTeamEntity>>

    @Query("SELECT * FROM case_team_members WHERE caseId = :caseId")
    fun observeCaseTeam(caseId: String): Flow<List<CaseTeamEntity>>

    @Query("SELECT * FROM case_team_members WHERE userId = :userId")
    suspend fun getMembershipsForUser(userId: String): List<CaseTeamEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCaseTeamMember(member: CaseTeamEntity)

    @Query("SELECT * FROM case_relations WHERE sourceCaseId = :caseId OR targetCaseId = :caseId")
    fun observeCaseRelations(caseId: String): Flow<List<CaseRelationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCaseRelation(relation: CaseRelationEntity)

    @Query("SELECT * FROM actuations WHERE caseId = :caseId ORDER BY createdAt DESC")
    fun observeCaseActuations(caseId: String): Flow<List<ActuationEntity>>

    @Query("SELECT * FROM actuations WHERE orgId = :orgId ORDER BY createdAt DESC")
    fun observeAllActuations(orgId: String): Flow<List<ActuationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActuation(actuation: ActuationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolder(folder: CaseFolderEntity)

    @Query("SELECT * FROM case_folders WHERE caseId = :caseId")
    fun observeCaseFolders(caseId: String): Flow<List<CaseFolderEntity>>

    @Query("SELECT * FROM documents WHERE orgId = :orgId ORDER BY updatedAt DESC")
    fun observeAllDocuments(orgId: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE caseId = :caseId ORDER BY updatedAt DESC")
    fun observeCaseDocuments(caseId: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :docId LIMIT 1")
    suspend fun getDocumentById(docId: String): DocumentEntity?

    @Query("SELECT * FROM documents WHERE shareToken = :token AND shareRevoked = 0 LIMIT 1")
    suspend fun getDocumentByShareToken(token: String): DocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDocument(document: DocumentEntity)

    @Update
    suspend fun updateDocument(document: DocumentEntity)

    @Query("SELECT * FROM document_versions WHERE documentId = :documentId ORDER BY versionNumber DESC")
    fun observeDocumentVersions(documentId: String): Flow<List<DocumentVersionEntity>>

    @Query("SELECT * FROM document_versions WHERE documentId = :documentId ORDER BY versionNumber DESC")
    suspend fun getDocumentVersionsOnce(documentId: String): List<DocumentVersionEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDocumentVersion(version: DocumentVersionEntity)

    @Query("SELECT * FROM evidences WHERE caseId = :caseId ORDER BY createdAt DESC")
    fun observeCaseEvidences(caseId: String): Flow<List<EvidenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvidence(evidence: EvidenceEntity)
}

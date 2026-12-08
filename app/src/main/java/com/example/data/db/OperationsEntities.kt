package com.example.data.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "agenda_events",
    indices = [Index("orgId"), Index("dateMillis"), Index("caseId")]
)
data class AgendaEventEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val caseId: String?,
    val clientId: String?,
    val eventType: String, // "Audiencia", "Vencimiento", "Reunión Cliente", "Reunión Interna", "Mediación", "Negociación", "Entrevista", "Reunión Perito"
    val title: String,
    val dateMillis: Long,
    val dateDisplay: String,
    val timeDisplay: String,
    val organOrCourt: String = "",
    val roomOrModalidad: String = "",
    val participants: String = "",
    val requiredDocs: String = "",
    val responsibleUserId: String,
    val responsibleName: String,
    val priority: String = "Media",
    val isSharedAgenda: Boolean = true,
    val status: String = "Programado", // "Programado", "Reprogramado", "Realizado", "Cancelado"
    val originalDateMillis: Long,
    val rescheduleHistory: String = "",
    val outcomeNotes: String = "",
    val reminderChannel: String = "In-App",
    val reminderStatus: String = "Registro local — envío automático requiere servidor",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "deadline_records",
    indices = [Index("orgId"), Index("caseId")]
)
data class DeadlineRecordEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val caseId: String?,
    val fuero: String,
    val procedureType: String,
    val triggerAct: String,
    val isCommonDeadline: Boolean = false,
    val notificationDate: String,
    val dueDate: String,
    val gracePeriodNote: String,
    val dayByDayBreakdown: String,
    val legalSourceAndVersion: String,
    val excludedDaysSummary: String,
    val confirmedByLawyer: String,
    val confirmedAt: Long,
    val status: String = "Vigente", // "Vigente", "Próximo", "Vencido", "Cumplido"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "tasks",
    indices = [Index("orgId"), Index("caseId"), Index("assigneeUserId")]
)
data class TaskEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val caseId: String?,
    val title: String,
    val description: String = "",
    val assigneeUserId: String,
    val assigneeName: String,
    val supervisorUserId: String,
    val supervisorName: String,
    val startDateMillis: Long,
    val dueDateMillis: Long,
    val dueDateDisplay: String,
    val priority: String = "Media",
    val status: String = "Pendiente", // "Pendiente", "En Progreso", "Bloqueada", "Completada", "Vencida"
    val dependencyTaskId: String? = null,
    val complianceEvidence: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Comentarios y chat interno por expediente: visibleToClient siempre false.
 */
@Entity(
    tableName = "internal_comments",
    indices = [Index("caseId")]
)
data class InternalCommentEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val caseId: String,
    val authorUserId: String,
    val authorName: String,
    val authorRole: String,
    val category: String, // "Nota Privada", "Observación Jurídica", "Chat Interno"
    val message: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "client_portal_messages",
    indices = [Index("clientId"), Index("caseId")]
)
data class ClientPortalMessageEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val clientId: String,
    val caseId: String,
    val senderUserId: String,
    val senderName: String,
    val isFromClient: Boolean,
    val message: String,
    val attachmentDocId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "notifications",
    indices = [Index("orgId"), Index("targetUserId")]
)
data class NotificationEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val targetUserId: String,
    val category: String, // "Procesal", "Administrativa", "Equipo", "Técnica"
    val title: String,
    val message: String,
    val priority: String = "Media", // "Baja", "Media", "Alta", "Crítica"
    val channel: String = "In-App",
    val deliveryStatus: String = "Entregada In-App", // o "Pendiente servidor externo" / "Error"
    val linkedModule: String = "dashboard",
    val linkedRecordId: String? = null,
    val isRead: Boolean = false,
    val readAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "finance_records",
    indices = [Index("orgId"), Index("caseId"), Index("clientId")]
)
data class FinanceRecordEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val caseId: String,
    val clientId: String,
    val recordType: String, // "Honorario Pactado", "Factura Emitida", "Pago Recibido", "Tasa Judicial", "Gasto Operativo"
    val description: String,
    val amountGs: Long,
    val status: String = "Pendiente", // "Pendiente", "Facturado", "Pagado", "Anulado"
    val receiptRef: String = "",
    val recordedByUserId: String,
    val recordedByName: String,
    val modificationHistory: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface OperationsDao {
    @Query("SELECT * FROM agenda_events WHERE orgId = :orgId ORDER BY dateMillis ASC")
    fun observeAgendaEvents(orgId: String): Flow<List<AgendaEventEntity>>

    @Query("SELECT * FROM agenda_events WHERE id = :id LIMIT 1")
    suspend fun getAgendaEventById(id: String): AgendaEventEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAgendaEvent(event: AgendaEventEntity)

    @Query("SELECT * FROM deadline_records WHERE orgId = :orgId ORDER BY createdAt DESC")
    fun observeDeadlines(orgId: String): Flow<List<DeadlineRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeadline(deadline: DeadlineRecordEntity)

    @Query("SELECT * FROM tasks WHERE orgId = :orgId ORDER BY dueDateMillis ASC")
    fun observeTasks(orgId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: String): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: TaskEntity)

    @Query("SELECT * FROM internal_comments WHERE caseId = :caseId ORDER BY createdAt ASC")
    fun observeCaseInternalComments(caseId: String): Flow<List<InternalCommentEntity>>

    @Query("SELECT * FROM internal_comments WHERE orgId = :orgId ORDER BY createdAt DESC")
    fun observeOrgInternalComments(orgId: String): Flow<List<InternalCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInternalComment(comment: InternalCommentEntity)

    @Query("SELECT * FROM client_portal_messages WHERE clientId = :clientId ORDER BY createdAt ASC")
    fun observeClientPortalMessages(clientId: String): Flow<List<ClientPortalMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClientPortalMessage(message: ClientPortalMessageEntity)

    @Query("SELECT * FROM notifications WHERE orgId = :orgId AND (targetUserId = :userId OR targetUserId = '*') ORDER BY createdAt DESC")
    fun observeNotificationsForUser(orgId: String, userId: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1, readAt = :readAt WHERE id = :id")
    suspend fun markNotificationRead(id: String, readAt: Long)

    @Query("SELECT * FROM finance_records WHERE orgId = :orgId ORDER BY createdAt DESC")
    fun observeAllFinances(orgId: String): Flow<List<FinanceRecordEntity>>

    @Query("SELECT * FROM finance_records WHERE caseId = :caseId ORDER BY createdAt DESC")
    fun observeCaseFinances(caseId: String): Flow<List<FinanceRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFinanceRecord(record: FinanceRecordEntity)
}

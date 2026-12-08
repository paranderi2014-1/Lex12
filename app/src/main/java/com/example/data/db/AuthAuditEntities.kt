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

@Entity(tableName = "organizations")
data class OrganizationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val ruc: String,
    val address: String,
    val city: String,
    val internalCasePrefix: String = "NE-PY",
    val nextCaseSequence: Int = 1,
    val retentionDays: Int = 1825,
    val judicialFairStartMmDd: String = "01-01",
    val judicialFairEndMmDd: String = "01-31",
    val lightThemeDefault: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "users",
    indices = [Index("orgId"), Index("email", unique = true)]
)
data class UserEntity(
    @PrimaryKey val id: String,
    val orgId: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val roleCode: String,
    val departmentArea: String,
    val linkedClientId: String? = null,
    val isActive: Boolean = true,
    val mfaEnabled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_sessions")
data class UserSessionEntity(
    @PrimaryKey val sessionId: String,
    val userId: String,
    val orgId: String,
    val startedAt: Long,
    val expiresAt: Long,
    val isActive: Boolean = true,
    val lastActivityAt: Long
)

/**
 * Registro de auditoría inmutable: solo inserción y lectura, nunca actualización ni eliminación ordinaria.
 */
@Entity(
    tableName = "audit_logs",
    indices = [Index("orgId"), Index("timestamp"), Index("entityType")]
)
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orgId: String,
    val userId: String,
    val userName: String,
    val userRole: String,
    val entityType: String,
    val entityId: String,
    val operation: String,
    val result: String, // "PERMITIDO", "DENEGADO", "ERROR"
    val motive: String = "",
    val details: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface AuthAuditDao {
    @Query("SELECT * FROM organizations LIMIT 1")
    fun observeOrganization(): Flow<OrganizationEntity?>

    @Query("SELECT * FROM organizations WHERE id = :orgId")
    suspend fun getOrganization(orgId: String): OrganizationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrganization(org: OrganizationEntity)

    @Query("SELECT * FROM users WHERE orgId = :orgId ORDER BY fullName ASC")
    fun observeUsers(orgId: String): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: UserSessionEntity)

    @Query("UPDATE user_sessions SET isActive = 0 WHERE userId = :userId")
    suspend fun deactivateUserSessions(userId: String)

    @Query("SELECT * FROM user_sessions WHERE isActive = 1 ORDER BY startedAt DESC LIMIT 1")
    suspend fun getLatestActiveSession(): UserSessionEntity?

    // Auditoría inmutable: insert + query solamente
    @Insert
    suspend fun insertAuditLog(entry: AuditLogEntity): Long

    @Query("SELECT * FROM audit_logs WHERE orgId = :orgId ORDER BY timestamp DESC LIMIT 200")
    fun observeAuditLogs(orgId: String): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM audit_logs WHERE orgId = :orgId ORDER BY timestamp DESC")
    suspend fun getAllAuditLogsOnce(orgId: String): List<AuditLogEntity>
}

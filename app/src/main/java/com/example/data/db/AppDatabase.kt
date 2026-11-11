package com.example.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/**
 * Entidad unificada para persistencia offline de las 12 facultades legales
 */
@Entity(tableName = "faculty_records")
data class FacultyRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val facultyCode: String,      // "honorarios", "jurisprudencia", "vigilancia", etc.
    val title: String,
    val summary: String,
    val amountGs: Long = 0L,
    val legalReference: String,
    val tags: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface FacultyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: FacultyRecordEntity): Long

    @Query("SELECT * FROM faculty_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<FacultyRecordEntity>>

    @Query("SELECT * FROM faculty_records WHERE facultyCode = :facultyCode ORDER BY timestamp DESC")
    fun getRecordsByFaculty(facultyCode: String): Flow<List<FacultyRecordEntity>>

    @Query("SELECT COUNT(*) FROM faculty_records WHERE facultyCode = :facultyCode")
    fun getCountByFaculty(facultyCode: String): Flow<Int>

    @Query("DELETE FROM faculty_records WHERE id = :id")
    suspend fun deleteRecord(id: Int)

    @Query("DELETE FROM faculty_records WHERE facultyCode = :facultyCode")
    suspend fun clearFacultyRecords(facultyCode: String)

    @Query("DELETE FROM faculty_records")
    suspend fun clearAll()
}

/**
 * Entidad de cálculos previos (honorarios Ley 1376/88 y liquidaciones laborales Ley 213/93)
 */
@Entity(tableName = "saved_calculations")
data class SavedCalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val facultyCode: String = "honorarios", // "honorarios" o "laboral"
    val calculationType: String = "HONORARIOS_LEY_1376", // "HONORARIOS_LEY_1376" o "LIQUIDACION_LEY_213"
    val clientOrWorkerName: String = "",
    val caseOrDocNumber: String = "",
    val matterOrReason: String = "",
    val instanceOrSeniority: String = "",
    val baseAmountGs: Long = 0L,
    val amountGs: Long = 0L,
    val summary: String = "",
    val breakdownDetails: String = "",
    val legalArticle: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface CalculationDao {
    @Query("SELECT * FROM saved_calculations ORDER BY timestamp DESC")
    fun getAllCalculations(): Flow<List<SavedCalculationEntity>>

    @Query("SELECT * FROM saved_calculations WHERE calculationType = :type ORDER BY timestamp DESC")
    fun getCalculationsByType(type: String): Flow<List<SavedCalculationEntity>>

    @Query("SELECT * FROM saved_calculations WHERE id = :id")
    suspend fun getCalculationById(id: Int): SavedCalculationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculation(item: SavedCalculationEntity): Long

    @Query("DELETE FROM saved_calculations WHERE id = :id")
    suspend fun deleteCalculation(id: Int)

    @Query("DELETE FROM saved_calculations")
    suspend fun clearAll()
}

@Database(
    entities = [FacultyRecordEntity::class, SavedCalculationEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun facultyDao(): FacultyDao
    abstract fun calculationDao(): CalculationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lex_ia_paraguay.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

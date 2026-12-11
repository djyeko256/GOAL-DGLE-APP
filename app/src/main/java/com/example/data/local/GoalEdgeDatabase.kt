package com.example.data.local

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

@Entity(tableName = "daily_tips")
data class DailyTipEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val matchId: String,
    val leagueSlug: String,
    val leagueName: String,
    val homeTeam: String,
    val awayTeam: String,
    val homeLogoUrl: String,
    val awayLogoUrl: String,
    val homeForm: String,
    val awayForm: String,
    val homeScore: String,
    val awayScore: String,
    val kickoffDisplay: String,
    val kickoffIso: String,
    val matchStatus: String,
    val statusDetail: String,
    val recommendedPick: String,
    val marketCategory: String,
    val confidencePercent: Int,
    val riskLevel: String,
    val estimatedOdds: Double,
    val isBankerOfDay: Boolean,
    val keyReason: String,
    val alternativeSafePick: String,
    val predictedScore: String,
    val pick1X2: String,
    val odds1X2: Double,
    val conf1X2: Int,
    val pickOvers: String,
    val oddsOvers: Double,
    val confOvers: Int,
    val pickGoalGoal: String,
    val oddsGoalGoal: Double,
    val confGoalGoal: Int,
    val isBookmarked: Boolean = false,
    val outcomeStatus: String = "PENDING",
    val generatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "slip_picks")
data class SlipPickEntity(
    @PrimaryKey val tipId: String,
    val matchTitle: String,
    val leagueName: String,
    val pickLabel: String,
    val marketTag: String,
    val odds: Double,
    val confidencePercent: Int,
    val dateKey: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_analyses")
data class CustomAnalysisEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val homeTeam: String,
    val awayTeam: String,
    val leagueName: String,
    val userNotes: String,
    val safestPick: String,
    val confidencePercent: Int,
    val estimatedOdds: Double,
    val pick1X2: String,
    val odds1X2: Double,
    val conf1X2: Int,
    val pickOvers: String,
    val oddsOvers: Double,
    val confOvers: Int,
    val pickGoalGoal: String,
    val oddsGoalGoal: Double,
    val confGoalGoal: Int,
    val predictedScore: String,
    val tacticalSummary: String,
    val riskFactors: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface GoalEdgeDao {
    @Query("SELECT * FROM daily_tips WHERE dateKey = :dateKey ORDER BY isBankerOfDay DESC, confidencePercent DESC, kickoffIso ASC")
    fun observeTipsByDate(dateKey: String): Flow<List<DailyTipEntity>>

    @Query("SELECT * FROM daily_tips WHERE dateKey = :dateKey")
    suspend fun getTipsByDateOnce(dateKey: String): List<DailyTipEntity>

    @Query("SELECT * FROM daily_tips WHERE id = :tipId LIMIT 1")
    fun observeTipById(tipId: String): Flow<DailyTipEntity?>

    @Query("SELECT * FROM daily_tips WHERE isBookmarked = 1 OR outcomeStatus != 'PENDING' ORDER BY dateKey DESC, confidencePercent DESC")
    fun observeTrackedTips(): Flow<List<DailyTipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTips(tips: List<DailyTipEntity>)

    @Query("UPDATE daily_tips SET isBookmarked = :bookmarked WHERE id = :tipId")
    suspend fun setBookmarked(tipId: String, bookmarked: Boolean)

    @Query("UPDATE daily_tips SET outcomeStatus = :outcome WHERE id = :tipId")
    suspend fun setOutcome(tipId: String, outcome: String)

    @Query("SELECT * FROM slip_picks ORDER BY addedAt DESC")
    fun observeSlipPicks(): Flow<List<SlipPickEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSlipPick(pick: SlipPickEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSlipPicks(picks: List<SlipPickEntity>)

    @Query("DELETE FROM slip_picks WHERE tipId = :tipId")
    suspend fun deleteSlipPick(tipId: String)

    @Query("DELETE FROM slip_picks")
    suspend fun clearSlip()

    @Query("SELECT * FROM custom_analyses ORDER BY createdAt DESC LIMIT 15")
    fun observeCustomAnalyses(): Flow<List<CustomAnalysisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomAnalysis(analysis: CustomAnalysisEntity): Long

    @Query("DELETE FROM custom_analyses WHERE id = :id")
    suspend fun deleteCustomAnalysis(id: Long)

    @Query("DELETE FROM daily_tips WHERE isBookmarked = 0 AND outcomeStatus = 'PENDING'")
    suspend fun clearCachedDailyTips()

    @Query("DELETE FROM custom_analyses")
    suspend fun clearAllCustomAnalyses()
}

@Database(
    entities = [DailyTipEntity::class, SlipPickEntity::class, CustomAnalysisEntity::class],
    version = 2,
    exportSchema = false
)
abstract class GoalEdgeDatabase : RoomDatabase() {
    abstract fun dao(): GoalEdgeDao

    companion object {
        @Volatile
        private var INSTANCE: GoalEdgeDatabase? = null

        fun getInstance(context: Context): GoalEdgeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GoalEdgeDatabase::class.java,
                    "goaledge.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

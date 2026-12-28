package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.DEFAULT_PROJECT_STAGES
import com.example.data.model.HistoryEntryType
import com.example.data.model.IdeaStage
import com.example.data.model.ProjectDifficulty
import com.example.data.model.ProjectStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface IdeaDao {
    @Query("SELECT * FROM ideas ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<IdeaEntity>>

    @Query("SELECT * FROM ideas WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<IdeaEntity?>

    @Query("SELECT * FROM ideas WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): IdeaEntity?

    @Query("SELECT * FROM ideas ORDER BY id ASC")
    suspend fun getAllSnapshot(): List<IdeaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: IdeaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<IdeaEntity>)

    @Update
    suspend fun update(item: IdeaEntity)

    @Delete
    suspend fun delete(item: IdeaEntity)

    @Query("DELETE FROM ideas")
    suspend fun clearAll()
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE ideaId = :ideaId ORDER BY updatedAt DESC")
    fun observeByIdea(ideaId: Long): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE projectId = :projectId ORDER BY updatedAt DESC")
    fun observeByProject(projectId: Long): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE ideaId = :ideaId OR projectId = :projectId ORDER BY updatedAt DESC")
    fun observeByIdeaOrProject(ideaId: Long, projectId: Long): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents ORDER BY id ASC")
    suspend fun getAllSnapshot(): List<DocumentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(doc: DocumentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(docs: List<DocumentEntity>)

    @Update
    suspend fun update(doc: DocumentEntity)

    @Delete
    suspend fun delete(doc: DocumentEntity)

    @Query("UPDATE documents SET projectId = :projectId, updatedAt = :now WHERE ideaId = :ideaId")
    suspend fun linkIdeaDocumentsToProject(ideaId: Long, projectId: Long, now: Long)

    @Query("DELETE FROM documents")
    suspend fun clearAll()
}

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY isActive DESC, updatedAt DESC")
    fun observeAll(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE isActive = 1 LIMIT 1")
    fun observeActive(): Flow<ProjectEntity?>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<ProjectEntity?>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ProjectEntity?

    @Query("SELECT * FROM projects ORDER BY id ASC")
    suspend fun getAllSnapshot(): List<ProjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(project: ProjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(projects: List<ProjectEntity>)

    @Update
    suspend fun update(project: ProjectEntity)

    @Delete
    suspend fun delete(project: ProjectEntity)

    @Query("UPDATE projects SET isActive = 0")
    suspend fun clearActiveFlag()

    @Query("UPDATE projects SET isActive = 1, updatedAt = :now WHERE id = :projectId")
    suspend fun markActive(projectId: Long, now: Long)

    @Query("UPDATE projects SET loggedMinutes = loggedMinutes + :deltaMinutes, updatedAt = :now WHERE id = :projectId")
    suspend fun addLoggedMinutes(projectId: Long, deltaMinutes: Int, now: Long)

    @Query("DELETE FROM projects")
    suspend fun clearAll()

    @Transaction
    suspend fun setActiveProjectAtomic(projectId: Long, now: Long) {
        clearActiveFlag()
        markActive(projectId, now)
    }
}

@Dao
interface ProjectDetailDao {
    // Features
    @Query("SELECT * FROM project_features WHERE projectId = :projectId ORDER BY isEssential DESC, id ASC")
    fun observeFeatures(projectId: Long): Flow<List<ProjectFeatureEntity>>

    @Query("SELECT * FROM project_features ORDER BY id ASC")
    suspend fun getAllFeaturesSnapshot(): List<ProjectFeatureEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeature(feature: ProjectFeatureEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeatures(features: List<ProjectFeatureEntity>)

    @Update
    suspend fun updateFeature(feature: ProjectFeatureEntity)

    @Delete
    suspend fun deleteFeature(feature: ProjectFeatureEntity)

    @Query("DELETE FROM project_features")
    suspend fun clearAllFeatures()

    // Stages
    @Query("SELECT * FROM project_stages WHERE projectId = :projectId ORDER BY orderIndex ASC, id ASC")
    fun observeStages(projectId: Long): Flow<List<ProjectStageEntity>>

    @Query("SELECT * FROM project_stages ORDER BY id ASC")
    suspend fun getAllStagesSnapshot(): List<ProjectStageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStage(stage: ProjectStageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStages(stages: List<ProjectStageEntity>)

    @Update
    suspend fun updateStage(stage: ProjectStageEntity)

    @Delete
    suspend fun deleteStage(stage: ProjectStageEntity)

    @Query("DELETE FROM project_stages")
    suspend fun clearAllStages()

    // History Logs
    @Query("SELECT * FROM project_history_logs WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun observeHistory(projectId: Long): Flow<List<ProjectHistoryLogEntity>>

    @Query("SELECT * FROM project_history_logs ORDER BY id ASC")
    suspend fun getAllHistorySnapshot(): List<ProjectHistoryLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(log: ProjectHistoryLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryAll(logs: List<ProjectHistoryLogEntity>)

    @Query("DELETE FROM project_history_logs")
    suspend fun clearAllHistory()

    // Budget Requests
    @Query("SELECT * FROM budget_requests WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun observeBudgetRequests(projectId: Long): Flow<List<BudgetRequestEntity>>

    @Query("SELECT * FROM budget_requests ORDER BY id ASC")
    suspend fun getAllBudgetRequestsSnapshot(): List<BudgetRequestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudgetRequest(req: BudgetRequestEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudgetRequests(reqs: List<BudgetRequestEntity>)

    @Query("DELETE FROM budget_requests")
    suspend fun clearAllBudgetRequests()
}

@Dao
interface TimeSessionDao {
    @Query("SELECT * FROM time_sessions ORDER BY startedAtEpochMs DESC")
    fun observeAll(): Flow<List<TimeSessionEntity>>

    @Query("SELECT * FROM time_sessions WHERE status IN ('RUNNING', 'PAUSED') ORDER BY startedAtEpochMs DESC LIMIT 1")
    fun observeCurrent(): Flow<TimeSessionEntity?>

    @Query("SELECT * FROM time_sessions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TimeSessionEntity?

    @Query("SELECT * FROM time_sessions WHERE projectId = :projectId ORDER BY startedAtEpochMs DESC")
    fun observeByProject(projectId: Long): Flow<List<TimeSessionEntity>>

    @Query("SELECT * FROM time_sessions WHERE dayKey BETWEEN :startKey AND :endKey ORDER BY startedAtEpochMs DESC")
    fun observeInRange(startKey: Int, endKey: Int): Flow<List<TimeSessionEntity>>

    @Query("SELECT * FROM time_sessions ORDER BY id ASC")
    suspend fun getAllSnapshot(): List<TimeSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: TimeSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<TimeSessionEntity>)

    @Update
    suspend fun update(session: TimeSessionEntity)

    @Delete
    suspend fun delete(session: TimeSessionEntity)

    @Query("DELETE FROM time_sessions")
    suspend fun clearAll()
}

@Dao
interface PlannerTaskDao {
    @Query("SELECT * FROM planner_tasks ORDER BY priorityRank ASC, createdAt ASC")
    fun observeAll(): Flow<List<PlannerTaskEntity>>

    @Query("SELECT * FROM planner_tasks WHERE dayKey = :dayKey ORDER BY priorityRank ASC, createdAt ASC")
    fun observeByDay(dayKey: Int): Flow<List<PlannerTaskEntity>>

    @Query("SELECT * FROM planner_tasks WHERE dayKey IS NULL ORDER BY priorityRank ASC, createdAt DESC")
    fun observeUnscheduled(): Flow<List<PlannerTaskEntity>>

    @Query("SELECT * FROM planner_tasks WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PlannerTaskEntity?

    @Query("SELECT * FROM planner_tasks ORDER BY id ASC")
    suspend fun getAllSnapshot(): List<PlannerTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: PlannerTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<PlannerTaskEntity>)

    @Update
    suspend fun update(task: PlannerTaskEntity)

    @Delete
    suspend fun delete(task: PlannerTaskEntity)

    @Query("DELETE FROM planner_tasks")
    suspend fun clearAll()
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY isPaused ASC, id ASC")
    fun observeAllHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habit_logs ORDER BY dayKey DESC")
    fun observeAllLogs(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE dayKey = :dayKey")
    fun observeLogsForDay(dayKey: Int): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND dayKey = :dayKey LIMIT 1")
    suspend fun getLog(habitId: Long, dayKey: Int): HabitLogEntity?

    @Query("SELECT * FROM habits ORDER BY id ASC")
    suspend fun getAllHabitsSnapshot(): List<HabitEntity>

    @Query("SELECT * FROM habit_logs ORDER BY id ASC")
    suspend fun getAllLogsSnapshot(): List<HabitLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabits(habits: List<HabitEntity>)

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: HabitLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<HabitLogEntity>)

    @Query("DELETE FROM habit_logs")
    suspend fun clearAllLogs()

    @Query("DELETE FROM habits")
    suspend fun clearAllHabits()
}

@Dao
interface MindInboxDao {
    @Query("SELECT * FROM mind_inbox_items ORDER BY isProcessed ASC, createdAt DESC")
    fun observeAll(): Flow<List<MindInboxItemEntity>>

    @Query("SELECT * FROM mind_inbox_items ORDER BY id ASC")
    suspend fun getAllSnapshot(): List<MindInboxItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: MindInboxItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MindInboxItemEntity>)

    @Update
    suspend fun update(item: MindInboxItemEntity)

    @Delete
    suspend fun delete(item: MindInboxItemEntity)

    @Query("DELETE FROM mind_inbox_items")
    suspend fun clearAll()
}

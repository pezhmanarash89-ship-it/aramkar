package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.DocumentType
import com.example.data.model.FeatureStatus
import com.example.data.model.HabitLogStatus
import com.example.data.model.HistoryEntryType
import com.example.data.model.IdeaStage
import com.example.data.model.ProjectDifficulty
import com.example.data.model.ProjectPurpose
import com.example.data.model.ProjectStatus
import com.example.data.model.SessionStatus
import com.example.data.model.StageStatus
import com.example.data.model.TaskStatus
import com.example.data.model.TaskType

@Entity(tableName = "ideas")
data class IdeaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val summary: String = "",
    val category: String = "",
    val note: String = "",
    val stage: String = IdeaStage.RAW.name,
    val convertedProjectId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "projects",
    indices = [Index(value = ["isActive"]), Index(value = ["sourceIdeaId"])]
)
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sourceIdeaId: Long? = null,
    val name: String,
    val description: String = "",
    val goal: String = "",
    val purpose: String = ProjectPurpose.PERSONAL.name,
    val difficulty: String = ProjectDifficulty.MEDIUM.name,
    val status: String = ProjectStatus.READY.name,
    val isActive: Boolean = false,
    val baseBudgetMinutes: Int = ProjectDifficulty.MEDIUM.baseMinutes,
    val approvedBudgetMinutes: Int = ProjectDifficulty.MEDIUM.baseMinutes,
    val loggedMinutes: Int = 0,
    val quarterTag: String = "1405-Q4",
    val startDateEpoch: Long? = null,
    val targetDateEpoch: Long? = null,
    val currentNextAction: String = "",
    val openIssuesSummary: String = "",
    val versionSummary: String = "نسخه ۰.۱ (در دست ساخت)",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "documents",
    indices = [Index(value = ["ideaId"]), Index(value = ["projectId"])]
)
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val ideaId: Long? = null,
    val projectId: Long? = null,
    val title: String,
    val content: String = "",
    val docType: String = DocumentType.IDEA_DOC.name,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "project_features",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["projectId"])]
)
data class ProjectFeatureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long,
    val title: String,
    val description: String = "",
    val isEssential: Boolean = true,
    val targetVersion: String = "v1",
    val status: String = FeatureStatus.REGISTERED.name,
    val estimatedMinutes: Int = 60,
    val actualMinutes: Int = 0,
    val dependsOnFeatureId: Long? = null,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "project_stages",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["projectId"])]
)
data class ProjectStageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long,
    val orderIndex: Int,
    val title: String,
    val description: String = "",
    val status: String = StageStatus.PENDING.name,
    val startedAt: Long? = null,
    val endedAt: Long? = null,
    val spentMinutes: Int = 0,
    val note: String = ""
)

@Entity(
    tableName = "project_history_logs",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["projectId"])]
)
data class ProjectHistoryLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long,
    val entryType: String = HistoryEntryType.ACTIVITY.name,
    val title: String,
    val details: String = "",
    val oldValue: String? = null,
    val newValue: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "budget_requests",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["projectId"])]
)
data class BudgetRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long,
    val initialBudgetMinutes: Int,
    val previousApprovedMinutes: Int,
    val requestedExtraMinutes: Int,
    val newApprovedMinutes: Int,
    val reason: String,
    val decision: String = "APPROVED",
    val deferredFeatureCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "time_sessions",
    indices = [Index(value = ["projectId"]), Index(value = ["dayKey"])]
)
data class TimeSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long? = null,
    val habitId: Long? = null,
    val taskId: Long? = null,
    val activityTitle: String,
    val plannedMinutes: Int = 60,
    val startedAtEpochMs: Long = System.currentTimeMillis(),
    val endedAtEpochMs: Long? = null,
    val pausedTotalMs: Long = 0L,
    val lastPausedAtMs: Long? = null,
    val actualMinutes: Int = 0,
    val isManualAdjustment: Boolean = false,
    val note: String = "",
    val status: String = SessionStatus.RUNNING.name,
    val dayKey: Int = 0
)

@Entity(
    tableName = "planner_tasks",
    indices = [Index(value = ["dayKey"]), Index(value = ["projectId"])]
)
data class PlannerTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val projectId: Long? = null,
    val sourceMindItemId: Long? = null,
    val dayKey: Int? = null,
    val priorityRank: Int = 4,
    val plannedMinutes: Int = 30,
    val actualMinutes: Int = 0,
    val taskType: String = TaskType.PERSONAL.name,
    val status: String = TaskStatus.PENDING.name,
    val parentTaskId: Long? = null,
    val isProtected: Boolean = false,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String = "",
    val targetMinutes: Int = 30,
    val shortVersionMinutes: Int = 10,
    val daysOfWeekMask: Int = 0b1111111, // bit 0 = شنبه ... bit 6 = جمعه
    val weeklyFrequency: Int = 7,
    val isPaused: Boolean = false,
    val category: String = "سلامت",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_logs",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["habitId", "dayKey"], unique = true)]
)
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val habitId: Long,
    val dayKey: Int,
    val status: String = HabitLogStatus.DONE.name,
    val actualMinutes: Int = 0,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mind_inbox_items")
data class MindInboxItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val rawText: String,
    val suggestedTag: String = "",
    val isProcessed: Boolean = false,
    val convertedTargetType: String? = null,
    val convertedTargetId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

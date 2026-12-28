package com.example.data.backup

import androidx.room.withTransaction
import com.example.data.local.AramKarDatabase
import com.example.data.local.BudgetRequestEntity
import com.example.data.local.DocumentEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.IdeaEntity
import com.example.data.local.MindInboxItemEntity
import com.example.data.local.PlannerTaskEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.ProjectFeatureEntity
import com.example.data.local.ProjectHistoryLogEntity
import com.example.data.local.ProjectStageEntity
import com.example.data.local.TimeSessionEntity
import com.example.data.model.DayMode
import com.example.data.prefs.AppPreferences
import com.example.data.prefs.UserSettings
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.first

data class AramKarBackupPayload(
    val schemaVersion: Int = 1,
    val appName: String = "AramKar",
    val exportedAtEpochMs: Long = System.currentTimeMillis(),
    val settings: BackupSettings = BackupSettings(),
    val ideas: List<IdeaEntity> = emptyList(),
    val projects: List<ProjectEntity> = emptyList(),
    val documents: List<DocumentEntity> = emptyList(),
    val features: List<ProjectFeatureEntity> = emptyList(),
    val stages: List<ProjectStageEntity> = emptyList(),
    val historyLogs: List<ProjectHistoryLogEntity> = emptyList(),
    val budgetRequests: List<BudgetRequestEntity> = emptyList(),
    val timeSessions: List<TimeSessionEntity> = emptyList(),
    val plannerTasks: List<PlannerTaskEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val habitLogs: List<HabitLogEntity> = emptyList(),
    val mindInboxItems: List<MindInboxItemEntity> = emptyList()
)

data class BackupSettings(
    val dayMode: String = DayMode.NORMAL.name,
    val dailyTotalAvailableMinutes: Int = 600,
    val fixedWorkMinutes: Int = 0,
    val walkingMinutes: Int = 60,
    val financialMinutes: Int = 90,
    val protectedRestFamilyMinutes: Int = 120,
    val weeklyProjectMinutes: List<Int> = listOf(180, 120, 180, 0, 120, 120, 0)
)

class BackupManager(
    private val db: AramKarDatabase,
    private val prefs: AppPreferences
) {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(AramKarBackupPayload::class.java).indent("  ")

    suspend fun exportToJson(): String {
        val s = prefs.settingsFlow.first()
        val payload = AramKarBackupPayload(
            schemaVersion = 1,
            exportedAtEpochMs = System.currentTimeMillis(),
            settings = BackupSettings(
                dayMode = s.dayMode.name,
                dailyTotalAvailableMinutes = s.dailyTotalAvailableMinutes,
                fixedWorkMinutes = s.fixedWorkMinutes,
                walkingMinutes = s.walkingMinutes,
                financialMinutes = s.financialMinutes,
                protectedRestFamilyMinutes = s.protectedRestFamilyMinutes,
                weeklyProjectMinutes = s.weeklyProjectMinutes
            ),
            ideas = db.ideaDao().getAllSnapshot(),
            projects = db.projectDao().getAllSnapshot(),
            documents = db.documentDao().getAllSnapshot(),
            features = db.projectDetailDao().getAllFeaturesSnapshot(),
            stages = db.projectDetailDao().getAllStagesSnapshot(),
            historyLogs = db.projectDetailDao().getAllHistorySnapshot(),
            budgetRequests = db.projectDetailDao().getAllBudgetRequestsSnapshot(),
            timeSessions = db.timeSessionDao().getAllSnapshot(),
            plannerTasks = db.plannerTaskDao().getAllSnapshot(),
            habits = db.habitDao().getAllHabitsSnapshot(),
            habitLogs = db.habitDao().getAllLogsSnapshot(),
            mindInboxItems = db.mindInboxDao().getAllSnapshot()
        )
        return adapter.toJson(payload)
    }

    suspend fun importFromJson(json: String): Result<AramKarBackupPayload> {
        return runCatching {
            val payload = adapter.fromJson(json)
                ?: throw IllegalArgumentException("فایل پشتیبان معتبر نیست.")
            if (payload.appName != "AramKar" || payload.schemaVersion > 1) {
                throw IllegalArgumentException("نسخه این فایل پشتیبان با برنامه سازگار نیست.")
            }

            db.withTransaction {
                db.projectDetailDao().clearAllBudgetRequests()
                db.projectDetailDao().clearAllHistory()
                db.projectDetailDao().clearAllStages()
                db.projectDetailDao().clearAllFeatures()
                db.habitDao().clearAllLogs()
                db.habitDao().clearAllHabits()
                db.timeSessionDao().clearAll()
                db.plannerTaskDao().clearAll()
                db.mindInboxDao().clearAll()
                db.documentDao().clearAll()
                db.projectDao().clearAll()
                db.ideaDao().clearAll()

                if (payload.ideas.isNotEmpty()) db.ideaDao().insertAll(payload.ideas)
                if (payload.projects.isNotEmpty()) db.projectDao().insertAll(payload.projects)
                if (payload.documents.isNotEmpty()) db.documentDao().insertAll(payload.documents)
                if (payload.features.isNotEmpty()) db.projectDetailDao().insertFeatures(payload.features)
                if (payload.stages.isNotEmpty()) db.projectDetailDao().insertStages(payload.stages)
                if (payload.historyLogs.isNotEmpty()) db.projectDetailDao().insertHistoryAll(payload.historyLogs)
                if (payload.budgetRequests.isNotEmpty()) db.projectDetailDao().insertBudgetRequests(payload.budgetRequests)
                if (payload.timeSessions.isNotEmpty()) db.timeSessionDao().insertAll(payload.timeSessions)
                if (payload.plannerTasks.isNotEmpty()) db.plannerTaskDao().insertAll(payload.plannerTasks)
                if (payload.habits.isNotEmpty()) db.habitDao().insertHabits(payload.habits)
                if (payload.habitLogs.isNotEmpty()) db.habitDao().insertLogs(payload.habitLogs)
                if (payload.mindInboxItems.isNotEmpty()) db.mindInboxDao().insertAll(payload.mindInboxItems)
            }

            val dayMode = runCatching { DayMode.valueOf(payload.settings.dayMode) }
                .getOrDefault(DayMode.NORMAL)
            prefs.updateSettings(
                UserSettings(
                    dayMode = dayMode,
                    dailyTotalAvailableMinutes = payload.settings.dailyTotalAvailableMinutes,
                    fixedWorkMinutes = payload.settings.fixedWorkMinutes,
                    walkingMinutes = payload.settings.walkingMinutes,
                    financialMinutes = payload.settings.financialMinutes,
                    protectedRestFamilyMinutes = payload.settings.protectedRestFamilyMinutes,
                    weeklyProjectMinutes = payload.settings.weeklyProjectMinutes.let {
                        if (it.size == 7) it else listOf(180, 120, 180, 0, 120, 120, 0)
                    }
                )
            )
            payload
        }
    }
}

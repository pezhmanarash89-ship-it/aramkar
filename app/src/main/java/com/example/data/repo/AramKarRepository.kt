package com.example.data.repo

import androidx.room.withTransaction
import com.example.core.util.JalaliCalendar
import com.example.data.backup.BackupManager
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
import com.example.data.model.DEFAULT_PROJECT_STAGES
import com.example.data.model.DayMode
import com.example.data.model.DocumentType
import com.example.data.model.FeatureStatus
import com.example.data.model.HabitLogStatus
import com.example.data.model.HistoryEntryType
import com.example.data.model.IdeaStage
import com.example.data.model.MindConvertTarget
import com.example.data.model.ProjectDifficulty
import com.example.data.model.ProjectPurpose
import com.example.data.model.ProjectStatus
import com.example.data.model.SessionStatus
import com.example.data.model.StageStatus
import com.example.data.model.TaskStatus
import com.example.data.model.TaskType
import com.example.data.prefs.AppPreferences
import com.example.data.prefs.UserSettings
import kotlinx.coroutines.flow.Flow

class AramKarRepository(
    private val db: AramKarDatabase,
    private val prefs: AppPreferences,
    private val backupManager: BackupManager
) {
    // Streams
    val settings: Flow<UserSettings> = prefs.settingsFlow
    val ideas: Flow<List<IdeaEntity>> = db.ideaDao().observeAll()
    val documents: Flow<List<DocumentEntity>> = db.documentDao().observeAll()
    val projects: Flow<List<ProjectEntity>> = db.projectDao().observeAll()
    val activeProject: Flow<ProjectEntity?> = db.projectDao().observeActive()
    val currentSession: Flow<TimeSessionEntity?> = db.timeSessionDao().observeCurrent()
    val allSessions: Flow<List<TimeSessionEntity>> = db.timeSessionDao().observeAll()
    val allTasks: Flow<List<PlannerTaskEntity>> = db.plannerTaskDao().observeAll()
    val habits: Flow<List<HabitEntity>> = db.habitDao().observeAllHabits()
    val habitLogs: Flow<List<HabitLogEntity>> = db.habitDao().observeAllLogs()
    val mindItems: Flow<List<MindInboxItemEntity>> = db.mindInboxDao().observeAll()

    fun observeProject(id: Long): Flow<ProjectEntity?> = db.projectDao().observeById(id)
    fun observeIdea(id: Long): Flow<IdeaEntity?> = db.ideaDao().observeById(id)
    fun observeProjectFeatures(projectId: Long): Flow<List<ProjectFeatureEntity>> =
        db.projectDetailDao().observeFeatures(projectId)
    fun observeProjectStages(projectId: Long): Flow<List<ProjectStageEntity>> =
        db.projectDetailDao().observeStages(projectId)
    fun observeProjectHistory(projectId: Long): Flow<List<ProjectHistoryLogEntity>> =
        db.projectDetailDao().observeHistory(projectId)
    fun observeProjectBudgetRequests(projectId: Long): Flow<List<BudgetRequestEntity>> =
        db.projectDetailDao().observeBudgetRequests(projectId)
    fun observeIdeaDocuments(ideaId: Long): Flow<List<DocumentEntity>> =
        db.documentDao().observeByIdea(ideaId)
    fun observeProjectDocuments(projectId: Long): Flow<List<DocumentEntity>> =
        db.documentDao().observeByProject(projectId)

    // Settings
    suspend fun setDayMode(mode: DayMode) = prefs.setDayMode(mode)
    suspend fun updateSettings(updated: UserSettings) = prefs.updateSettings(updated)

    // Backup
    suspend fun exportBackupJson(): String = backupManager.exportToJson()
    suspend fun importBackupJson(json: String) = backupManager.importFromJson(json)

    // Ideas
    suspend fun quickAddIdea(title: String, summary: String = "", category: String = "", note: String = ""): Long {
        val now = System.currentTimeMillis()
        return db.ideaDao().insert(
            IdeaEntity(
                title = title.trim(),
                summary = summary.trim(),
                category = category.trim(),
                note = note.trim(),
                stage = IdeaStage.RAW.name,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateIdea(idea: IdeaEntity) {
        db.ideaDao().update(idea.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteIdea(idea: IdeaEntity) {
        db.ideaDao().delete(idea)
    }

    suspend fun addDocument(
        title: String,
        content: String,
        docType: DocumentType,
        ideaId: Long? = null,
        projectId: Long? = null
    ): Long {
        val now = System.currentTimeMillis()
        return db.documentDao().insert(
            DocumentEntity(
                ideaId = ideaId,
                projectId = projectId,
                title = title.trim(),
                content = content,
                docType = docType.name,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateDocument(doc: DocumentEntity) {
        db.documentDao().update(doc.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteDocument(doc: DocumentEntity) {
        db.documentDao().delete(doc)
    }

    /**
     * تبدیل اتمی ایده به پروژه با حفظ کامل تمام اسناد و تاریخچه مبدأ
     */
    suspend fun convertIdeaToProjectAtomic(
        ideaId: Long,
        difficulty: ProjectDifficulty,
        purpose: ProjectPurpose,
        goal: String,
        quarterTag: String,
        makeActive: Boolean
    ): Long? {
        val now = System.currentTimeMillis()
        return db.withTransaction {
            val idea = db.ideaDao().getById(ideaId) ?: return@withTransaction null
            if (makeActive) db.projectDao().clearActiveFlag()

            val projectId = db.projectDao().insert(
                ProjectEntity(
                    sourceIdeaId = idea.id,
                    name = idea.title,
                    description = idea.summary.ifBlank { idea.note },
                    goal = goal.trim().ifBlank { "تحقق ایده ثبت‌شده در بانک ایده‌ها" },
                    purpose = purpose.name,
                    difficulty = difficulty.name,
                    status = if (makeActive) ProjectStatus.IN_PROGRESS.name else ProjectStatus.READY.name,
                    isActive = makeActive,
                    baseBudgetMinutes = difficulty.baseMinutes,
                    approvedBudgetMinutes = difficulty.baseMinutes,
                    quarterTag = quarterTag,
                    startDateEpoch = if (makeActive) now else null,
                    currentNextAction = "تعیین امکانات نسخه اول متناسب با سطح ${difficulty.labelFa}",
                    createdAt = now,
                    updatedAt = now
                )
            )

            // Attach all idea documents to the new project without deleting or losing any text
            db.documentDao().linkIdeaDocumentsToProject(idea.id, projectId, now)

            // Update idea stage & link back
            db.ideaDao().update(
                idea.copy(
                    stage = IdeaStage.CONVERTED.name,
                    convertedProjectId = projectId,
                    updatedAt = now
                )
            )

            // Create 12 default build stages
            db.projectDetailDao().insertStages(
                DEFAULT_PROJECT_STAGES.mapIndexed { idx, pair ->
                    ProjectStageEntity(
                        projectId = projectId,
                        orderIndex = idx + 1,
                        title = pair.first,
                        description = pair.second,
                        status = if (idx == 0 && makeActive) StageStatus.IN_PROGRESS.name else StageStatus.PENDING.name
                    )
                }
            )

            // Record conversion history
            db.projectDetailDao().insertHistory(
                ProjectHistoryLogEntity(
                    projectId = projectId,
                    entryType = HistoryEntryType.DECISION.name,
                    title = "تبدیل ایده به پروژه",
                    details = "ایده «${idea.title}» با حفظ کامل مستندات در سطح ${difficulty.labelFa} (${difficulty.baseHours} ساعت) به پروژه تبدیل شد.",
                    createdAt = now
                )
            )
            projectId
        }
    }

    // Projects
    suspend fun createProject(
        name: String,
        description: String,
        goal: String,
        purpose: ProjectPurpose,
        difficulty: ProjectDifficulty,
        quarterTag: String,
        makeActive: Boolean,
        nextAction: String
    ): Long {
        val now = System.currentTimeMillis()
        return db.withTransaction {
            if (makeActive) db.projectDao().clearActiveFlag()
            val projectId = db.projectDao().insert(
                ProjectEntity(
                    name = name.trim(),
                    description = description.trim(),
                    goal = goal.trim(),
                    purpose = purpose.name,
                    difficulty = difficulty.name,
                    status = if (makeActive) ProjectStatus.IN_PROGRESS.name else ProjectStatus.READY.name,
                    isActive = makeActive,
                    baseBudgetMinutes = difficulty.baseMinutes,
                    approvedBudgetMinutes = difficulty.baseMinutes,
                    quarterTag = quarterTag,
                    startDateEpoch = if (makeActive) now else null,
                    currentNextAction = nextAction.trim().ifBlank { "بررسی نیازمندی‌ها و تعیین امکانات نسخه اول" },
                    createdAt = now,
                    updatedAt = now
                )
            )
            db.projectDetailDao().insertStages(
                DEFAULT_PROJECT_STAGES.mapIndexed { idx, pair ->
                    ProjectStageEntity(
                        projectId = projectId,
                        orderIndex = idx + 1,
                        title = pair.first,
                        description = pair.second,
                        status = if (idx == 0 && makeActive) StageStatus.IN_PROGRESS.name else StageStatus.PENDING.name
                    )
                }
            )
            db.projectDetailDao().insertHistory(
                ProjectHistoryLogEntity(
                    projectId = projectId,
                    entryType = HistoryEntryType.DECISION.name,
                    title = "ایجاد پرونده پروژه",
                    details = "پروژه در سطح ${difficulty.labelFa} با بودجه پایه ${difficulty.baseHours} ساعت ایجاد شد.",
                    createdAt = now
                )
            )
            projectId
        }
    }

    suspend fun switchActiveProject(newProjectId: Long) {
        val now = System.currentTimeMillis()
        db.withTransaction {
            val prevActive = db.projectDao().getAllSnapshot().firstOrNull { it.isActive }
            if (prevActive != null && prevActive.id != newProjectId) {
                db.projectDao().update(
                    prevActive.copy(
                        isActive = false,
                        status = if (prevActive.status == ProjectStatus.IN_PROGRESS.name) {
                            ProjectStatus.PAUSED.name
                        } else prevActive.status,
                        updatedAt = now
                    )
                )
                db.projectDetailDao().insertHistory(
                    ProjectHistoryLogEntity(
                        projectId = prevActive.id,
                        entryType = HistoryEntryType.STATUS_CHANGE.name,
                        title = "توقف موقت و حفظ کامل اطلاعات",
                        details = "پروژه فعال تغییر کرد؛ تمام اسناد، امکانات و اقدام بعدی این پروژه حفظ شده‌اند.",
                        createdAt = now
                    )
                )
            }
            db.projectDao().markActive(newProjectId, now)
            val newProj = db.projectDao().getById(newProjectId)
            if (newProj != null && newProj.status in listOf(ProjectStatus.PAUSED.name, ProjectStatus.READY.name)) {
                db.projectDao().update(
                    newProj.copy(
                        isActive = true,
                        status = ProjectStatus.IN_PROGRESS.name,
                        startDateEpoch = newProj.startDateEpoch ?: now,
                        updatedAt = now
                    )
                )
            }
            db.projectDetailDao().insertHistory(
                ProjectHistoryLogEntity(
                    projectId = newProjectId,
                    entryType = HistoryEntryType.STATUS_CHANGE.name,
                    title = "انتخاب به‌عنوان پروژه فعال",
                    details = "این پروژه اکنون تنها پروژه فعال و برجسته در داشبورد آرام‌کار است.",
                    createdAt = now
                )
            )
        }
    }

    suspend fun updateProject(project: ProjectEntity, logEntry: Pair<HistoryEntryType, String>? = null) {
        val now = System.currentTimeMillis()
        db.withTransaction {
            db.projectDao().update(project.copy(updatedAt = now))
            if (logEntry != null) {
                db.projectDetailDao().insertHistory(
                    ProjectHistoryLogEntity(
                        projectId = project.id,
                        entryType = logEntry.first.name,
                        title = logEntry.second,
                        createdAt = now
                    )
                )
            }
        }
    }

    suspend fun deleteProject(project: ProjectEntity) {
        db.projectDao().delete(project)
    }

    // Features
    suspend fun addFeature(
        projectId: Long,
        title: String,
        description: String,
        isEssential: Boolean,
        targetVersion: String,
        estimatedMinutes: Int,
        note: String = ""
    ) {
        val now = System.currentTimeMillis()
        db.withTransaction {
            db.projectDetailDao().insertFeature(
                ProjectFeatureEntity(
                    projectId = projectId,
                    title = title.trim(),
                    description = description.trim(),
                    isEssential = isEssential,
                    targetVersion = targetVersion,
                    status = if (targetVersion == "v2_later") FeatureStatus.DEFERRED_V2.name else FeatureStatus.REGISTERED.name,
                    estimatedMinutes = estimatedMinutes.coerceAtLeast(15),
                    note = note.trim(),
                    createdAt = now
                )
            )
            db.projectDetailDao().insertHistory(
                ProjectHistoryLogEntity(
                    projectId = projectId,
                    entryType = HistoryEntryType.FEATURE_CHANGE.name,
                    title = "افزودن قابلیت: ${title.trim()}",
                    details = "مقصد: ${if (targetVersion == "v1") "نسخه اول" else "نسخه بعد"} • ${if (isEssential) "ضروری" else "فرعی"}",
                    createdAt = now
                )
            )
        }
    }

    suspend fun updateFeature(feature: ProjectFeatureEntity, logTitle: String? = null) {
        val now = System.currentTimeMillis()
        db.withTransaction {
            db.projectDetailDao().updateFeature(feature)
            if (logTitle != null) {
                db.projectDetailDao().insertHistory(
                    ProjectHistoryLogEntity(
                        projectId = feature.projectId,
                        entryType = HistoryEntryType.FEATURE_CHANGE.name,
                        title = logTitle,
                        details = feature.title,
                        createdAt = now
                    )
                )
            }
        }
    }

    suspend fun deferFeatureToV2(feature: ProjectFeatureEntity) {
        updateFeature(
            feature.copy(targetVersion = "v2_later", status = FeatureStatus.DEFERRED_V2.name),
            logTitle = "انتقال امن قابلیت به نسخه بعد"
        )
    }

    suspend fun deleteFeatureApproved(feature: ProjectFeatureEntity) {
        val now = System.currentTimeMillis()
        db.withTransaction {
            db.projectDetailDao().deleteFeature(feature)
            db.projectDetailDao().insertHistory(
                ProjectHistoryLogEntity(
                    projectId = feature.projectId,
                    entryType = HistoryEntryType.FEATURE_CHANGE.name,
                    title = "حذف قابلیت با تأیید کاربر",
                    details = feature.title,
                    createdAt = now
                )
            )
        }
    }

    // Stages
    suspend fun updateStage(stage: ProjectStageEntity) {
        db.projectDetailDao().updateStage(stage)
    }

    suspend fun addCustomStage(projectId: Long, title: String, description: String, nextOrder: Int) {
        db.projectDetailDao().insertStage(
            ProjectStageEntity(
                projectId = projectId,
                orderIndex = nextOrder,
                title = title.trim(),
                description = description.trim()
            )
        )
    }

    // History Log
    suspend fun addHistoryEntry(
        projectId: Long,
        type: HistoryEntryType,
        title: String,
        details: String
    ) {
        db.projectDetailDao().insertHistory(
            ProjectHistoryLogEntity(
                projectId = projectId,
                entryType = type.name,
                title = title.trim(),
                details = details.trim(),
                createdAt = System.currentTimeMillis()
            )
        )
    }

    /**
     * ثبت صریح افزایش بودجه فقط پس از تأیید کاربر همراه با ثبت تاریخچه و علت
     */
    suspend fun approveBudgetIncrease(
        projectId: Long,
        extraHours: Int,
        reason: String,
        featuresToDefer: List<ProjectFeatureEntity> = emptyList()
    ) {
        val now = System.currentTimeMillis()
        val extraMinutes = extraHours.coerceAtLeast(0) * 60
        db.withTransaction {
            val project = db.projectDao().getById(projectId) ?: return@withTransaction
            val prevBudget = project.approvedBudgetMinutes
            val newBudget = prevBudget + extraMinutes

            featuresToDefer.forEach { feat ->
                db.projectDetailDao().updateFeature(
                    feat.copy(targetVersion = "v2_later", status = FeatureStatus.DEFERRED_V2.name)
                )
            }

            if (extraMinutes > 0) {
                db.projectDao().update(project.copy(approvedBudgetMinutes = newBudget, updatedAt = now))
            }

            db.projectDetailDao().insertBudgetRequest(
                BudgetRequestEntity(
                    projectId = projectId,
                    initialBudgetMinutes = project.baseBudgetMinutes,
                    previousApprovedMinutes = prevBudget,
                    requestedExtraMinutes = extraMinutes,
                    newApprovedMinutes = newBudget,
                    reason = reason.trim().ifBlank { "تصمیم آگاهانه کاربر" },
                    decision = if (extraMinutes > 0) "APPROVED" else "DEFERRED_ONLY",
                    deferredFeatureCount = featuresToDefer.size,
                    createdAt = now
                )
            )

            db.projectDetailDao().insertHistory(
                ProjectHistoryLogEntity(
                    projectId = projectId,
                    entryType = HistoryEntryType.BUDGET_CHANGE.name,
                    title = if (extraMinutes > 0) "تأیید افزایش بودجه زمانی" else "حفظ بودجه با انتقال امکانات به نسخه بعد",
                    details = reason.trim().ifBlank { "با تأیید صریح کاربر ثبت شد." },
                    oldValue = "${prevBudget / 60} ساعت",
                    newValue = "${newBudget / 60} ساعت",
                    createdAt = now
                )
            )
        }
    }

    // Focus Timer Sessions (Epoch-based resilient calculation!)
    suspend fun startSession(
        title: String,
        plannedMinutes: Int,
        projectId: Long? = null,
        habitId: Long? = null,
        taskId: Long? = null
    ): Long {
        val now = System.currentTimeMillis()
        return db.withTransaction {
            // Pause any currently running session cleanly without losing data
            val existing = db.timeSessionDao().getAllSnapshot()
                .firstOrNull { it.status == SessionStatus.RUNNING.name }
            if (existing != null) {
                db.timeSessionDao().update(
                    existing.copy(status = SessionStatus.PAUSED.name, lastPausedAtMs = now)
                )
            }
            db.timeSessionDao().insert(
                TimeSessionEntity(
                    projectId = projectId,
                    habitId = habitId,
                    taskId = taskId,
                    activityTitle = title.trim(),
                    plannedMinutes = plannedMinutes.coerceAtLeast(5),
                    startedAtEpochMs = now,
                    pausedTotalMs = 0L,
                    lastPausedAtMs = null,
                    status = SessionStatus.RUNNING.name,
                    dayKey = JalaliCalendar.todayDayKey()
                )
            )
        }
    }

    suspend fun pauseSession(session: TimeSessionEntity) {
        if (session.status != SessionStatus.RUNNING.name) return
        val now = System.currentTimeMillis()
        db.timeSessionDao().update(
            session.copy(status = SessionStatus.PAUSED.name, lastPausedAtMs = now)
        )
    }

    suspend fun resumeSession(session: TimeSessionEntity) {
        if (session.status != SessionStatus.PAUSED.name) return
        val now = System.currentTimeMillis()
        val pausedDelta = session.lastPausedAtMs?.let { (now - it).coerceAtLeast(0L) } ?: 0L
        db.timeSessionDao().update(
            session.copy(
                status = SessionStatus.RUNNING.name,
                pausedTotalMs = session.pausedTotalMs + pausedDelta,
                lastPausedAtMs = null
            )
        )
    }

    suspend fun updateSessionNote(session: TimeSessionEntity, note: String) {
        db.timeSessionDao().update(session.copy(note = note))
    }

    suspend fun finishSession(
        session: TimeSessionEntity,
        manualOverrideMinutes: Int? = null,
        noteOverride: String? = null
    ) {
        val now = System.currentTimeMillis()
        val pausedDelta = if (session.status == SessionStatus.PAUSED.name && session.lastPausedAtMs != null) {
            (now - session.lastPausedAtMs).coerceAtLeast(0L)
        } else 0L
        val elapsedMs = (now - session.startedAtEpochMs - session.pausedTotalMs - pausedDelta).coerceAtLeast(0L)
        val computedMinutes = (elapsedMs / 60_000L).toInt().coerceAtLeast(1)
        val finalMinutes = manualOverrideMinutes?.coerceAtLeast(1) ?: computedMinutes
        val finalNote = noteOverride ?: session.note

        db.withTransaction {
            db.timeSessionDao().update(
                session.copy(
                    endedAtEpochMs = now,
                    pausedTotalMs = session.pausedTotalMs + pausedDelta,
                    lastPausedAtMs = null,
                    actualMinutes = finalMinutes,
                    isManualAdjustment = manualOverrideMinutes != null,
                    note = finalNote,
                    status = SessionStatus.COMPLETED.name
                )
            )
            if (session.projectId != null) {
                db.projectDao().addLoggedMinutes(session.projectId, finalMinutes, now)
                db.projectDetailDao().insertHistory(
                    ProjectHistoryLogEntity(
                        projectId = session.projectId,
                        entryType = HistoryEntryType.ACTIVITY.name,
                        title = "ثبت جلسه تمرکز: ${session.activityTitle}",
                        details = "مدت واقعی: $finalMinutes دقیقه${if (manualOverrideMinutes != null) " (اصلاح دستی تأییدشده)" else ""}${if (finalNote.isNotBlank()) "\nیادداشت: $finalNote" else ""}",
                        createdAt = now
                    )
                )
            }
            if (session.taskId != null) {
                val task = db.plannerTaskDao().getById(session.taskId)
                if (task != null) {
                    db.plannerTaskDao().update(
                        task.copy(actualMinutes = task.actualMinutes + finalMinutes)
                    )
                }
            }
        }
    }

    // Planner Tasks & Schedule Rescue
    suspend fun addTask(
        title: String,
        dayKey: Int?,
        priorityRank: Int,
        plannedMinutes: Int,
        taskType: TaskType,
        projectId: Long? = null,
        isProtected: Boolean = false,
        note: String = ""
    ): Long {
        return db.plannerTaskDao().insert(
            PlannerTaskEntity(
                title = title.trim(),
                projectId = projectId,
                dayKey = dayKey,
                priorityRank = priorityRank,
                plannedMinutes = plannedMinutes.coerceAtLeast(5),
                taskType = taskType.name,
                status = TaskStatus.PENDING.name,
                isProtected = isProtected,
                note = note.trim()
            )
        )
    }

    suspend fun updateTask(task: PlannerTaskEntity) {
        db.plannerTaskDao().update(task)
    }

    suspend fun deleteTask(task: PlannerTaskEntity) {
        db.plannerTaskDao().delete(task)
    }

    suspend fun splitTask(task: PlannerTaskEntity, partOneTitle: String, partTwoTitle: String) {
        val half = (task.plannedMinutes / 2).coerceAtLeast(10)
        db.withTransaction {
            db.plannerTaskDao().update(
                task.copy(title = partOneTitle.trim(), plannedMinutes = half)
            )
            db.plannerTaskDao().insert(
                PlannerTaskEntity(
                    title = partTwoTitle.trim(),
                    projectId = task.projectId,
                    dayKey = task.dayKey,
                    priorityRank = (task.priorityRank + 1).coerceAtMost(5),
                    plannedMinutes = (task.plannedMinutes - half).coerceAtLeast(10),
                    taskType = task.taskType,
                    status = TaskStatus.PENDING.name,
                    parentTaskId = task.id
                )
            )
        }
    }

    // Habits
    suspend fun addHabit(
        name: String,
        description: String,
        targetMinutes: Int,
        shortVersionMinutes: Int,
        daysMask: Int,
        category: String
    ) {
        val count = (0..6).count { (daysMask and (1 shl it)) != 0 }.coerceAtLeast(1)
        db.habitDao().insertHabit(
            HabitEntity(
                name = name.trim(),
                description = description.trim(),
                targetMinutes = targetMinutes.coerceAtLeast(5),
                shortVersionMinutes = shortVersionMinutes.coerceAtLeast(3),
                daysOfWeekMask = daysMask,
                weeklyFrequency = count,
                category = category.trim().ifBlank { "عمومی" }
            )
        )
    }

    suspend fun updateHabit(habit: HabitEntity) {
        db.habitDao().updateHabit(habit)
    }

    suspend fun setHabitStatusForDay(
        habit: HabitEntity,
        dayKey: Int,
        status: HabitLogStatus,
        actualMinutes: Int = habit.targetMinutes
    ) {
        val existing = db.habitDao().getLog(habit.id, dayKey)
        val entry = HabitLogEntity(
            id = existing?.id ?: 0L,
            habitId = habit.id,
            dayKey = dayKey,
            status = status.name,
            actualMinutes = when (status) {
                HabitLogStatus.DONE -> actualMinutes
                HabitLogStatus.SHORT_DONE -> habit.shortVersionMinutes
                else -> 0
            },
            updatedAt = System.currentTimeMillis()
        )
        db.habitDao().upsertLog(entry)
    }

    // Mind Inbox
    suspend fun captureMindItem(text: String, tag: String = "") {
        db.mindInboxDao().insert(
            MindInboxItemEntity(
                rawText = text.trim(),
                suggestedTag = tag.trim(),
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteMindItem(item: MindInboxItemEntity) {
        db.mindInboxDao().delete(item)
    }

    suspend fun convertMindItem(item: MindInboxItemEntity, target: MindConvertTarget): Long? {
        val now = System.currentTimeMillis()
        val today = JalaliCalendar.todayDayKey()
        return db.withTransaction {
            val targetId: Long? = when (target) {
                MindConvertTarget.TASK -> db.plannerTaskDao().insert(
                    PlannerTaskEntity(
                        title = item.rawText.take(80),
                        sourceMindItemId = item.id,
                        dayKey = today,
                        priorityRank = 4,
                        plannedMinutes = 30,
                        taskType = TaskType.PERSONAL.name,
                        note = item.rawText
                    )
                )
                MindConvertTarget.IDEA -> db.ideaDao().insert(
                    IdeaEntity(
                        title = item.rawText.take(80),
                        note = item.rawText,
                        category = item.suggestedTag,
                        stage = IdeaStage.RAW.name,
                        createdAt = now,
                        updatedAt = now
                    )
                )
                MindConvertTarget.PROJECT -> {
                    val pid = db.projectDao().insert(
                        ProjectEntity(
                            name = item.rawText.take(60),
                            description = item.rawText,
                            difficulty = ProjectDifficulty.EASY.name,
                            baseBudgetMinutes = ProjectDifficulty.EASY.baseMinutes,
                            approvedBudgetMinutes = ProjectDifficulty.EASY.baseMinutes,
                            quarterTag = JalaliCalendar.quarterTagForDayKey(today),
                            currentNextAction = "بازبینی سطح دشواری و تعیین امکانات نسخه اول",
                            createdAt = now,
                            updatedAt = now
                        )
                    )
                    db.projectDetailDao().insertStages(
                        DEFAULT_PROJECT_STAGES.mapIndexed { idx, pair ->
                            ProjectStageEntity(projectId = pid, orderIndex = idx + 1, title = pair.first, description = pair.second)
                        }
                    )
                    pid
                }
                MindConvertTarget.NOTE -> db.documentDao().insert(
                    DocumentEntity(
                        title = item.rawText.take(50),
                        content = item.rawText,
                        docType = DocumentType.IDEA_DOC.name,
                        createdAt = now,
                        updatedAt = now
                    )
                )
                MindConvertTarget.REMINDER -> db.plannerTaskDao().insert(
                    PlannerTaskEntity(
                        title = "یادآوری: ${item.rawText.take(70)}",
                        sourceMindItemId = item.id,
                        dayKey = JalaliCalendar.addDays(today, 1),
                        priorityRank = 4,
                        plannedMinutes = 15,
                        taskType = TaskType.PERSONAL.name,
                        note = item.rawText
                    )
                )
            }
            db.mindInboxDao().update(
                item.copy(
                    isProcessed = true,
                    convertedTargetType = target.name,
                    convertedTargetId = targetId
                )
            )
            targetId
        }
    }
}

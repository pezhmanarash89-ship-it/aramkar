package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.util.JalaliCalendar
import com.example.data.backup.BackupManager
import com.example.data.local.AramKarDatabase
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
import com.example.data.model.DocumentType
import com.example.data.model.HabitLogStatus
import com.example.data.model.HistoryEntryType
import com.example.data.model.MindConvertTarget
import com.example.data.model.ProjectDifficulty
import com.example.data.model.ProjectPurpose
import com.example.data.model.SessionStatus
import com.example.data.model.TaskStatus
import com.example.data.model.TaskType
import com.example.data.prefs.AppPreferences
import com.example.data.prefs.UserSettings
import com.example.data.repo.AramKarRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProjectDetailUiState {
    data object Loading : ProjectDetailUiState
    data class Success(
        val project: ProjectEntity,
        val features: List<ProjectFeatureEntity>,
        val stages: List<ProjectStageEntity>,
        val documents: List<DocumentEntity>,
        val historyLogs: List<ProjectHistoryLogEntity>
    ) : ProjectDetailUiState
    data class Error(val message: String) : ProjectDetailUiState
}

sealed interface IdeaDetailUiState {
    data object Loading : IdeaDetailUiState
    data class Success(
        val idea: IdeaEntity,
        val documents: List<DocumentEntity>
    ) : IdeaDetailUiState
    data class Error(val message: String) : IdeaDetailUiState
}

fun calculateSessionElapsedSeconds(session: TimeSessionEntity?, nowMs: Long): Long {
    val s = session ?: return 0L
    val ongoingPause = if (s.status == SessionStatus.PAUSED.name && s.lastPausedAtMs != null) {
        (nowMs - s.lastPausedAtMs).coerceAtLeast(0L)
    } else 0L
    return ((nowMs - s.startedAtEpochMs - s.pausedTotalMs - ongoingPause).coerceAtLeast(0L)) / 1000L
}

data class DayCapacitySummary(
    val totalAvailableMinutes: Int = 600,
    val protectedMinutes: Int = 120,
    val fixedCommittedMinutes: Int = 150,
    val plannedTasksMinutes: Int = 270,
    val remainingMinutes: Int = 180
)

data class MainUiState(
    val settings: UserSettings = UserSettings(),
    val todayDayKey: Int = JalaliCalendar.todayDayKey(),
    val ideas: List<IdeaEntity> = emptyList(),
    val documents: List<DocumentEntity> = emptyList(),
    val projects: List<ProjectEntity> = emptyList(),
    val activeProject: ProjectEntity? = null,
    val currentSession: TimeSessionEntity? = null,
    val allSessions: List<TimeSessionEntity> = emptyList(),
    val allTasks: List<PlannerTaskEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val habitLogs: List<HabitLogEntity> = emptyList(),
    val mindItems: List<MindInboxItemEntity> = emptyList()
) {
    val todayTasks: List<PlannerTaskEntity>
        get() = allTasks.filter { it.dayKey == todayDayKey && it.status != TaskStatus.DEFERRED.name }

    val topThreePriorities: List<PlannerTaskEntity>
        get() = todayTasks.sortedBy { it.priorityRank }.take(3)

    val secondaryTodayTasks: List<PlannerTaskEntity>
        get() = todayTasks.sortedBy { it.priorityRank }.drop(3)

    val unscheduledTasks: List<PlannerTaskEntity>
        get() = allTasks.filter { it.dayKey == null && it.status != TaskStatus.DONE.name }

    val todayHabitLogsMap: Map<Long, HabitLogEntity>
        get() = habitLogs.filter { it.dayKey == todayDayKey }.associateBy { it.habitId }

    val todayCapacity: DayCapacitySummary
        get() = calculateCapacityForDay(todayDayKey)

    fun calculateCapacityForDay(dayKey: Int): DayCapacitySummary {
        val factor = when (settings.dayMode) {
            DayMode.NORMAL -> 1.0f
            DayMode.BUSY -> 0.72f
            DayMode.RECOVERY -> 0.55f
        }
        val total = (settings.dailyTotalAvailableMinutes * factor).toInt()
        val tasksForDay = allTasks.filter {
            it.dayKey == dayKey && it.status != TaskStatus.DONE.name && it.status != TaskStatus.DEFERRED.name
        }
        val scheduledMinutes = tasksForDay.sumOf { it.plannedMinutes }
        val protectedExtra = if (tasksForDay.any { it.isProtected }) 0 else settings.protectedRestFamilyMinutes
        val fixedWork = settings.fixedWorkMinutes
        val committed = scheduledMinutes + protectedExtra + fixedWork
        return DayCapacitySummary(
            totalAvailableMinutes = total,
            protectedMinutes = settings.protectedRestFamilyMinutes,
            fixedCommittedMinutes = fixedWork,
            plannedTasksMinutes = scheduledMinutes,
            remainingMinutes = (total - committed).coerceAtLeast(0)
        )
    }
}

class AramKarViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AramKarDatabase.getInstance(application)
    private val prefs = AppPreferences(application)
    private val backupManager = BackupManager(db, prefs)
    val repo = AramKarRepository(db, prefs, backupManager)

    private val _tickerEpochMs = MutableStateFlow(System.currentTimeMillis())
    val tickerEpochMs: StateFlow<Long> = _tickerEpochMs.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>()
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val projectDetailFlows = mutableMapOf<Long, StateFlow<ProjectDetailUiState>>()
    private val projectRetryTriggers = mutableMapOf<Long, MutableStateFlow<Int>>()
    private val ideaDetailFlows = mutableMapOf<Long, StateFlow<IdeaDetailUiState>>()
    private val ideaRetryTriggers = mutableMapOf<Long, MutableStateFlow<Int>>()

    init {
        @OptIn(ExperimentalCoroutinesApi::class)
        viewModelScope.launch {
            repo.currentSession
                .flatMapLatest { session ->
                    flow {
                        emit(System.currentTimeMillis())
                        if (session != null && session.status == SessionStatus.RUNNING.name) {
                            while (true) {
                                delay(1000L)
                                emit(System.currentTimeMillis())
                            }
                        }
                    }
                }
                .collect { nowMs ->
                    _tickerEpochMs.value = nowMs
                }
        }
    }

    private val baseFlow = combine(
        repo.settings,
        repo.ideas,
        repo.documents,
        repo.projects,
        repo.activeProject
    ) { settings, ideas, docs, projects, active ->
        Triple(settings, Pair(ideas, docs), Pair(projects, active))
    }

    private val secondaryFlow = combine(
        repo.currentSession,
        repo.allSessions,
        repo.allTasks,
        repo.habits,
        repo.habitLogs
    ) { curSess, allSess, tasks, habits, hLogs ->
        Triple(Pair(curSess, allSess), tasks, Pair(habits, hLogs))
    }

    val uiState: StateFlow<MainUiState> = combine(
        baseFlow,
        secondaryFlow,
        repo.mindItems
    ) { base, sec, mind ->
        MainUiState(
            settings = base.first,
            todayDayKey = JalaliCalendar.todayDayKey(),
            ideas = base.second.first,
            documents = base.second.second,
            projects = base.third.first,
            activeProject = base.third.second,
            currentSession = sec.first.first,
            allSessions = sec.first.second,
            allTasks = sec.second,
            habits = sec.third.first,
            habitLogs = sec.third.second,
            mindItems = mind
        )
    }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MainUiState()
        )

    private fun emitMessage(msg: String) {
        viewModelScope.launch { _toastEvents.emit(msg) }
    }

    // Cached per-ID reactive state streams for detail screens
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeProjectDetail(projectId: Long): StateFlow<ProjectDetailUiState> {
        return projectDetailFlows.getOrPut(projectId) {
            if (projectId <= 0L) {
                return@getOrPut MutableStateFlow(
                    ProjectDetailUiState.Error("شناسه پروژه معتبر نیست.")
                )
            }
            val retryTrigger = projectRetryTriggers.getOrPut(projectId) { MutableStateFlow(0) }
            retryTrigger
                .flatMapLatest { attempt ->
                    flow {
                        if (attempt > 0) emit(ProjectDetailUiState.Loading)
                        emitAll(
                            combine(
                                repo.observeProject(projectId),
                                repo.observeProjectFeatures(projectId),
                                repo.observeProjectStages(projectId),
                                repo.observeProjectDocuments(projectId),
                                repo.observeProjectHistory(projectId)
                            ) { project, features, stages, docs, history ->
                                if (project == null) {
                                    ProjectDetailUiState.Error("پرونده پروژه یافت نشد یا ممکن است حذف شده باشد.")
                                } else {
                                    ProjectDetailUiState.Success(
                                        project = project,
                                        features = features,
                                        stages = stages,
                                        documents = docs,
                                        historyLogs = history
                                    )
                                }
                            }.catch { error ->
                                emit(
                                    ProjectDetailUiState.Error(
                                        error.localizedMessage?.takeIf { it.isNotBlank() }
                                            ?: "خطا در بارگذاری اطلاعات پرونده پروژه."
                                    )
                                )
                            }
                        )
                    }
                }
                .distinctUntilChanged()
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000),
                    initialValue = ProjectDetailUiState.Loading
                )
        }
    }

    fun retryProjectDetail(projectId: Long) {
        if (projectId <= 0L) return
        val trigger = projectRetryTriggers.getOrPut(projectId) { MutableStateFlow(0) }
        trigger.value += 1
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeIdeaDetail(ideaId: Long): StateFlow<IdeaDetailUiState> {
        return ideaDetailFlows.getOrPut(ideaId) {
            if (ideaId <= 0L) {
                return@getOrPut MutableStateFlow(
                    IdeaDetailUiState.Error("شناسه ایده معتبر نیست.")
                )
            }
            val retryTrigger = ideaRetryTriggers.getOrPut(ideaId) { MutableStateFlow(0) }
            retryTrigger
                .flatMapLatest { attempt ->
                    flow {
                        if (attempt > 0) emit(IdeaDetailUiState.Loading)
                        emitAll(
                            combine(
                                repo.observeIdea(ideaId),
                                repo.observeIdeaDocuments(ideaId)
                            ) { idea, docs ->
                                if (idea == null) {
                                    IdeaDetailUiState.Error("پرونده ایده یافت نشد یا ممکن است حذف شده باشد.")
                                } else {
                                    IdeaDetailUiState.Success(
                                        idea = idea,
                                        documents = docs
                                    )
                                }
                            }.catch { error ->
                                emit(
                                    IdeaDetailUiState.Error(
                                        error.localizedMessage?.takeIf { it.isNotBlank() }
                                            ?: "خطا در بارگذاری اطلاعات پرونده ایده."
                                    )
                                )
                            }
                        )
                    }
                }
                .distinctUntilChanged()
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000),
                    initialValue = IdeaDetailUiState.Loading
                )
        }
    }

    fun retryIdeaDetail(ideaId: Long) {
        if (ideaId <= 0L) return
        val trigger = ideaRetryTriggers.getOrPut(ideaId) { MutableStateFlow(0) }
        trigger.value += 1
    }

    // Actions - Ideas
    fun quickAddIdea(title: String, summary: String = "", category: String = "", note: String = "") {
        if (title.isBlank()) return
        viewModelScope.launch {
            repo.quickAddIdea(title, summary, category, note)
            emitMessage("ایده جدید در بانک ایده‌ها ثبت شد")
        }
    }

    fun updateIdea(idea: IdeaEntity) = viewModelScope.launch { repo.updateIdea(idea) }
    fun deleteIdea(idea: IdeaEntity) = viewModelScope.launch {
        repo.deleteIdea(idea)
        emitMessage("ایده حذف شد")
    }

    fun addDocument(title: String, content: String, type: DocumentType, ideaId: Long? = null, projectId: Long? = null) {
        if (title.isBlank() && content.isBlank()) return
        viewModelScope.launch {
            repo.addDocument(title.ifBlank { "سند بدون عنوان" }, content, type, ideaId, projectId)
            emitMessage("مستند با موفقیت ذخیره شد")
        }
    }

    fun updateDocument(doc: DocumentEntity) = viewModelScope.launch {
        repo.updateDocument(doc)
        emitMessage("تغییرات مستند ذخیره شد")
    }

    fun deleteDocument(doc: DocumentEntity) = viewModelScope.launch {
        repo.deleteDocument(doc)
        emitMessage("مستند حذف شد")
    }

    fun convertIdeaToProject(
        ideaId: Long,
        difficulty: ProjectDifficulty,
        purpose: ProjectPurpose,
        goal: String,
        quarterTag: String,
        makeActive: Boolean,
        onCreated: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val pid = repo.convertIdeaToProjectAtomic(ideaId, difficulty, purpose, goal, quarterTag, makeActive)
            if (pid != null) {
                emitMessage("ایده با حفظ تمام مستندات به پروژه تبدیل شد")
                onCreated(pid)
            }
        }
    }

    // Actions - Projects
    fun createProject(
        name: String,
        description: String,
        goal: String,
        purpose: ProjectPurpose,
        difficulty: ProjectDifficulty,
        quarterTag: String,
        makeActive: Boolean,
        nextAction: String,
        onCreated: (Long) -> Unit
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val pid = repo.createProject(name, description, goal, purpose, difficulty, quarterTag, makeActive, nextAction)
            emitMessage("پرونده پروژه جدید ساخته شد")
            onCreated(pid)
        }
    }

    fun switchActiveProject(projectId: Long) = viewModelScope.launch {
        repo.switchActiveProject(projectId)
        emitMessage("پروژه فعال تغییر کرد؛ اطلاعات پروژه قبلی حفظ شد")
    }

    fun updateProject(project: ProjectEntity, logEntry: Pair<HistoryEntryType, String>? = null) =
        viewModelScope.launch { repo.updateProject(project, logEntry) }

    fun deleteProject(project: ProjectEntity) = viewModelScope.launch {
        repo.deleteProject(project)
        emitMessage("پروژه حذف شد")
    }

    fun addFeature(
        projectId: Long,
        title: String,
        desc: String,
        isEssential: Boolean,
        targetVersion: String,
        estimatedMinutes: Int,
        note: String = ""
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repo.addFeature(projectId, title, desc, isEssential, targetVersion, estimatedMinutes, note)
            emitMessage("قابلیت جدید ثبت شد")
        }
    }

    fun updateFeature(feature: ProjectFeatureEntity, logTitle: String? = null) =
        viewModelScope.launch { repo.updateFeature(feature, logTitle) }

    fun deferFeatureToV2(feature: ProjectFeatureEntity) = viewModelScope.launch {
        repo.deferFeatureToV2(feature)
        emitMessage("قابلیت با حفظ اطلاعات به نسخه بعد منتقل شد")
    }

    fun deleteFeatureApproved(feature: ProjectFeatureEntity) = viewModelScope.launch {
        repo.deleteFeatureApproved(feature)
        emitMessage("قابلیت حذف شد")
    }

    fun updateStage(stage: ProjectStageEntity) = viewModelScope.launch { repo.updateStage(stage) }

    fun addCustomStage(projectId: Long, title: String, desc: String, nextOrder: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repo.addCustomStage(projectId, title, desc, nextOrder)
            emitMessage("مرحله اختصاصی اضافه شد")
        }
    }

    fun addHistoryEntry(projectId: Long, type: HistoryEntryType, title: String, details: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repo.addHistoryEntry(projectId, type, title, details)
            emitMessage("در تاریخچه پروژه ثبت شد")
        }
    }

    fun approveBudgetIncrease(
        projectId: Long,
        extraHours: Int,
        reason: String,
        featuresToDefer: List<ProjectFeatureEntity>
    ) = viewModelScope.launch {
        repo.approveBudgetIncrease(projectId, extraHours, reason, featuresToDefer)
        emitMessage(
            if (extraHours > 0) "افزایش بودجه با تأیید شما ثبت شد"
            else "امکانات انتخاب‌شده به نسخه بعد منتقل شدند"
        )
    }

    // Actions - Focus Timer
    fun startFocusSession(
        title: String,
        plannedMinutes: Int,
        projectId: Long? = null,
        habitId: Long? = null,
        taskId: Long? = null,
        onStarted: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repo.startSession(title, plannedMinutes, projectId, habitId, taskId)
            _tickerEpochMs.value = System.currentTimeMillis()
            onStarted()
        }
    }

    fun pauseSession(session: TimeSessionEntity) = viewModelScope.launch { repo.pauseSession(session) }
    fun resumeSession(session: TimeSessionEntity) = viewModelScope.launch { repo.resumeSession(session) }
    fun updateSessionNote(session: TimeSessionEntity, note: String) =
        viewModelScope.launch { repo.updateSessionNote(session, note) }

    fun finishSession(session: TimeSessionEntity, manualMinutes: Int? = null, noteOverride: String? = null) {
        viewModelScope.launch {
            repo.finishSession(session, manualMinutes, noteOverride)
            emitMessage("جلسه تمرکز با موفقیت ثبت شد")
        }
    }

    // Actions - Planner & Rescue
    fun addTask(
        title: String,
        dayKey: Int?,
        priorityRank: Int,
        plannedMinutes: Int,
        taskType: TaskType,
        projectId: Long? = null,
        isProtected: Boolean = false,
        note: String = ""
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repo.addTask(title, dayKey, priorityRank, plannedMinutes, taskType, projectId, isProtected, note)
            emitMessage("فعالیت به برنامه اضافه شد")
        }
    }

    fun updateTask(task: PlannerTaskEntity) = viewModelScope.launch { repo.updateTask(task) }
    fun deleteTask(task: PlannerTaskEntity) = viewModelScope.launch {
        repo.deleteTask(task)
        emitMessage("از برنامه حذف شد")
    }

    fun splitTask(task: PlannerTaskEntity, part1: String, part2: String) = viewModelScope.launch {
        if (part1.isBlank() || part2.isBlank()) return@launch
        repo.splitTask(task, part1, part2)
        emitMessage("کار به دو بخش کوچک‌تر تقسیم شد")
    }

    fun smartRescheduleTask(task: PlannerTaskEntity) {
        viewModelScope.launch {
            val state = uiState.value
            val start = JalaliCalendar.addDays(state.todayDayKey, 1)
            val bestDay = (0..6).map { JalaliCalendar.addDays(start, it) }
                .firstOrNull { state.calculateCapacityForDay(it).remainingMinutes >= task.plannedMinutes }
                ?: start
            repo.updateTask(task.copy(dayKey = bestDay, status = TaskStatus.PENDING.name))
            emitMessage("منتقل شد به ${JalaliCalendar.formatShortDayFa(bestDay)} با ظرفیت مناسب")
        }
    }

    // Actions - Habits
    fun addHabit(name: String, desc: String, targetMin: Int, shortMin: Int, daysMask: Int, category: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.addHabit(name, desc, targetMin, shortMin, daysMask, category)
            emitMessage("عادت جدید اضافه شد")
        }
    }

    fun updateHabit(habit: HabitEntity) = viewModelScope.launch { repo.updateHabit(habit) }

    fun setHabitStatus(habit: HabitEntity, dayKey: Int, status: HabitLogStatus, actualMinutes: Int = habit.targetMinutes) =
        viewModelScope.launch { repo.setHabitStatusForDay(habit, dayKey, status, actualMinutes) }

    // Actions - Mind Inbox
    fun captureMindItem(text: String, tag: String = "") {
        if (text.isBlank()) return
        viewModelScope.launch {
            repo.captureMindItem(text, tag)
            emitMessage("در دفتر ذهن ثبت شد")
        }
    }

    fun deleteMindItem(item: MindInboxItemEntity) = viewModelScope.launch { repo.deleteMindItem(item) }

    fun convertMindItem(item: MindInboxItemEntity, target: MindConvertTarget) = viewModelScope.launch {
        repo.convertMindItem(item, target)
        emitMessage("به «${target.labelFa}» تبدیل شد و پیوند آن حفظ گردید")
    }

    // Actions - Settings & Backup
    fun setDayMode(mode: DayMode) = viewModelScope.launch {
        repo.setDayMode(mode)
        emitMessage("حالت روز به «${mode.labelFa}» تغییر کرد")
    }

    fun updateSettings(updated: UserSettings) = viewModelScope.launch {
        repo.updateSettings(updated)
        emitMessage("تنظیمات ذخیره شد")
    }

    suspend fun exportBackupJson(): String = repo.exportBackupJson()

    fun restoreBackupJson(json: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            repo.importBackupJson(json)
                .onSuccess {
                    emitMessage("اطلاعات با موفقیت بازیابی شدند")
                    onResult(true, "بازیابی انجام شد (${it.projects.size} پروژه، ${it.ideas.size} ایده)")
                }
                .onFailure { err ->
                    onResult(false, err.message ?: "خطا در خواندن فایل پشتیبان")
                }
        }
    }
}

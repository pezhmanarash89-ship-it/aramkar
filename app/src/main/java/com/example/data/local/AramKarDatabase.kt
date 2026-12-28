package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.core.util.JalaliCalendar
import com.example.data.model.DEFAULT_PROJECT_STAGES
import com.example.data.model.DocumentType
import com.example.data.model.FeatureStatus
import com.example.data.model.HabitLogStatus
import com.example.data.model.HistoryEntryType
import com.example.data.model.IdeaStage
import com.example.data.model.ProjectDifficulty
import com.example.data.model.ProjectPurpose
import com.example.data.model.ProjectStatus
import com.example.data.model.StageStatus
import com.example.data.model.TaskStatus
import com.example.data.model.TaskType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        IdeaEntity::class,
        ProjectEntity::class,
        DocumentEntity::class,
        ProjectFeatureEntity::class,
        ProjectStageEntity::class,
        ProjectHistoryLogEntity::class,
        BudgetRequestEntity::class,
        TimeSessionEntity::class,
        PlannerTaskEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        MindInboxItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AramKarDatabase : RoomDatabase() {
    abstract fun ideaDao(): IdeaDao
    abstract fun documentDao(): DocumentDao
    abstract fun projectDao(): ProjectDao
    abstract fun projectDetailDao(): ProjectDetailDao
    abstract fun timeSessionDao(): TimeSessionDao
    abstract fun plannerTaskDao(): PlannerTaskDao
    abstract fun habitDao(): HabitDao
    abstract fun mindInboxDao(): MindInboxDao

    companion object {
        @Volatile
        private var INSTANCE: AramKarDatabase? = null

        fun getInstance(context: Context): AramKarDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AramKarDatabase::class.java,
                    "aramkar_database.db"
                )
                    .addCallback(SeedCallback(context.applicationContext))
                    .build()
                    .also { INSTANCE = it }
            }
        }

        private class SeedCallback(private val appContext: Context) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    val database = getInstance(appContext)
                    seedInitialData(database)
                }
            }
        }

        suspend fun seedInitialData(db: AramKarDatabase) {
            val now = System.currentTimeMillis()
            val today = JalaliCalendar.todayDayKey()
            val currentQuarter = JalaliCalendar.quarterTagForDayKey(today)

            // 1. Seed AramKar itself as the primary active project (35h Medium)
            val aramKarId = db.projectDao().insert(
                ProjectEntity(
                    name = "آرام‌کار",
                    description = "سیستم شخصی مدیریت زمان، زندگی، ایده‌ها، عادت‌ها و پروژه‌های ساخت اپلیکیشن",
                    goal = "ساخت همراه روزانه آرام و آفلاین برای پیشبرد هدف ۲۰ اپلیکیشن در سال",
                    purpose = ProjectPurpose.PERSONAL.name,
                    difficulty = ProjectDifficulty.MEDIUM.name,
                    status = ProjectStatus.IN_PROGRESS.name,
                    isActive = true,
                    baseBudgetMinutes = ProjectDifficulty.MEDIUM.baseMinutes,
                    approvedBudgetMinutes = ProjectDifficulty.MEDIUM.baseMinutes,
                    loggedMinutes = 480, // 8 hours logged so far
                    quarterTag = currentQuarter,
                    startDateEpoch = now - 5L * 86_400_000L,
                    targetDateEpoch = now + 20L * 86_400_000L,
                    currentNextAction = "تکمیل آزمایش بانک ایده‌ها و پشتیبان‌گیری JSON",
                    openIssuesSummary = "بررسی نمایش متون طولانی روی صفحه‌نمایش‌های کوچک",
                    versionSummary = "نسخه ۱.۰ (MVP در حال ساخت)",
                    createdAt = now - 5L * 86_400_000L,
                    updatedAt = now
                )
            )

            // Seed 12 default stages for AramKar
            val stages = DEFAULT_PROJECT_STAGES.mapIndexed { idx, pair ->
                ProjectStageEntity(
                    projectId = aramKarId,
                    orderIndex = idx + 1,
                    title = pair.first,
                    description = pair.second,
                    status = when {
                        idx < 4 -> StageStatus.COMPLETED.name
                        idx == 4 -> StageStatus.IN_PROGRESS.name
                        else -> StageStatus.PENDING.name
                    },
                    startedAt = if (idx <= 4) now - (5 - idx) * 86_400_000L else null,
                    endedAt = if (idx < 4) now - (4 - idx) * 86_400_000L else null,
                    spentMinutes = when (idx) {
                        0 -> 90; 1 -> 60; 2 -> 120; 3 -> 60; 4 -> 150; else -> 0
                    }
                )
            }
            db.projectDetailDao().insertStages(stages)

            // Seed starter features (MVP & v2 preserved)
            db.projectDetailDao().insertFeatures(
                listOf(
                    ProjectFeatureEntity(
                        projectId = aramKarId,
                        title = "ثبت سریع ایده و پرونده چندسندی",
                        description = "حفظ کامل مستندات هنگام تبدیل به پروژه",
                        isEssential = true,
                        targetVersion = "v1",
                        status = FeatureStatus.COMPLETED.name,
                        estimatedMinutes = 180,
                        actualMinutes = 160
                    ),
                    ProjectFeatureEntity(
                        projectId = aramKarId,
                        title = "بودجه زمانی ۲۰/۳۵/۵۰ و تأیید افزایش",
                        description = "عدم افزایش خودکار زمان پروژه",
                        isEssential = true,
                        targetVersion = "v1",
                        status = FeatureStatus.IN_PROGRESS.name,
                        estimatedMinutes = 150,
                        actualMinutes = 90
                    ),
                    ProjectFeatureEntity(
                        projectId = aramKarId,
                        title = "تقویم شمسی و نجات برنامه",
                        description = "مدیریت ظرفیت واقعی بدون فشار مضاعف",
                        isEssential = true,
                        targetVersion = "v1",
                        status = FeatureStatus.PENDING.name,
                        estimatedMinutes = 210
                    ),
                    ProjectFeatureEntity(
                        projectId = aramKarId,
                        title = "ویجت صفحه اصلی اندروید",
                        description = "نمایش اولویت اول و تایمر روی لانچر",
                        isEssential = false,
                        targetVersion = "v2_later",
                        status = FeatureStatus.DEFERRED_V2.name,
                        estimatedMinutes = 180,
                        note = "برای حفظ تمرکز روی نسخه اول منتقل شده است"
                    )
                )
            )

            // Seed starter history logs & document
            db.projectDetailDao().insertHistoryAll(
                listOf(
                    ProjectHistoryLogEntity(
                        projectId = aramKarId,
                        entryType = HistoryEntryType.DECISION.name,
                        title = "انتخاب معماری آفلاین Room",
                        details = "برای حفظ آرامش و کارکرد بدون اینترنت، پایگاه داده محلی SQLite با پشتیبان‌گیری دستی انتخاب شد.",
                        createdAt = now - 3L * 86_400_000L
                    ),
                    ProjectHistoryLogEntity(
                        projectId = aramKarId,
                        entryType = HistoryEntryType.ACTIVITY.name,
                        title = "طراحی نهایی صفحه‌ها با پالت کرم و سبز کاجی",
                        details = "تمام صفحه‌ها با فونت Vazirmatn و جهت راست‌چین استاندارد طراحی شدند.",
                        createdAt = now - 86_400_000L
                    )
                )
            )

            db.documentDao().insert(
                DocumentEntity(
                    projectId = aramKarId,
                    title = "منشور آرامش و قوانین کلیدی آرام‌کار",
                    content = "۱. فقط یک پروژه اصلی فعال باشد.\n۲. ورزش، یادگیری، خانواده و استراحت هرگز قربانی ساخت اپلیکیشن نمی‌شوند.\n۳. افزایش بودجه زمانی فقط با تأیید صریح کاربر ثبت می‌شود.",
                    docType = DocumentType.PROJECT_DOC.name,
                    createdAt = now - 4L * 86_400_000L,
                    updatedAt = now - 4L * 86_400_000L
                )
            )

            // 2. Seed one queued project & two ideas
            db.projectDao().insert(
                ProjectEntity(
                    name = "مدیریت هزینه شخصی ساده",
                    description = "ثبت سریع خرج و درآمد روزانه با گزارش ماهانه آرام",
                    goal = "کنترل بودجه شخصی بدون پیچیدگی حسابداری",
                    purpose = ProjectPurpose.PERSONAL.name,
                    difficulty = ProjectDifficulty.MEDIUM.name,
                    status = ProjectStatus.READY.name,
                    isActive = false,
                    baseBudgetMinutes = ProjectDifficulty.MEDIUM.baseMinutes,
                    approvedBudgetMinutes = ProjectDifficulty.MEDIUM.baseMinutes,
                    quarterTag = currentQuarter,
                    currentNextAction = "شروع طراحی امکانات نسخه اول پس از انتشار آرام‌کار",
                    createdAt = now - 2L * 86_400_000L,
                    updatedAt = now - 2L * 86_400_000L
                )
            )

            val idea1Id = db.ideaDao().insert(
                IdeaEntity(
                    title = "دفترچه تمرین و تحلیل بازی شطرنج",
                    summary = "ثبت نکات کلیدی، اشتباهات پرتکرار و الگوهای تاکتیکی",
                    category = "مهارت و سرگرمی",
                    note = "می‌تواند ساده و ۲۰ ساعته باشد.",
                    stage = IdeaStage.REFINING.name,
                    createdAt = now - 2L * 86_400_000L,
                    updatedAt = now - 86_400_000L
                )
            )
            db.documentDao().insert(
                DocumentEntity(
                    ideaId = idea1Id,
                    title = "پرامپت طراحی اولیه با هوش مصنوعی",
                    content = "می‌خواهم یک اپلیکیشن اندروید بسیار ساده و آفلاین برای ثبت نکات کلیدی پس از هر بازی شطرنج طراحی کنم. سقف ساخت ۲۰ ساعت است؛ فقط امکانات ضروری نسخه اول را پیشنهاد بده.",
                    docType = DocumentType.AI_PROMPT.name,
                    createdAt = now - 86_400_000L,
                    updatedAt = now - 86_400_000L
                )
            )

            db.ideaDao().insert(
                IdeaEntity(
                    title = "یادآور کوتاه تمرین دمبل و کشش",
                    summary = "انتخاب سریع برنامه ۱۵ یا ۳۰ دقیقه‌ای در خانه",
                    category = "سلامت",
                    stage = IdeaStage.RAW.name,
                    createdAt = now,
                    updatedAt = now
                )
            )

            // 3. Seed core habits requested in spec
            val walkId = db.habitDao().insertHabit(
                HabitEntity(
                    name = "پیاده‌روی روزانه",
                    description = "پیاده‌روی آرام برای سلامت جسم و رهایی ذهن",
                    targetMinutes = 60,
                    shortVersionMinutes = 20,
                    daysOfWeekMask = 0b1111111,
                    weeklyFrequency = 7,
                    category = "سلامت"
                )
            )
            db.habitDao().insertHabit(
                HabitEntity(
                    name = "ورزش با دمبل",
                    description = "تمرین قدرتی کوتاه و پیوسته در خانه",
                    targetMinutes = 30,
                    shortVersionMinutes = 12,
                    daysOfWeekMask = 0b0101010,
                    weeklyFrequency = 3,
                    category = "سلامت"
                )
            )
            db.habitDao().insertHabit(
                HabitEntity(
                    name = "دولینگو",
                    description = "یادگیری پیوسته زبان روزانه",
                    targetMinutes = 15,
                    shortVersionMinutes = 5,
                    daysOfWeekMask = 0b1111111,
                    weeklyFrequency = 7,
                    category = "یادگیری"
                )
            )
            db.habitDao().insertHabit(
                HabitEntity(
                    name = "شطرنج",
                    description = "تمرین تاکتیک و یک بازی فکری آرام",
                    targetMinutes = 25,
                    shortVersionMinutes = 10,
                    daysOfWeekMask = 0b1111111,
                    weeklyFrequency = 7,
                    category = "مهارت"
                )
            )

            // Mark today's walk done for a welcoming realistic start
            db.habitDao().upsertLog(
                HabitLogEntity(
                    habitId = walkId,
                    dayKey = today,
                    status = HabitLogStatus.DONE.name,
                    actualMinutes = 60
                )
            )

            // 4. Seed today's 3 core priorities + protected family/rest block
            db.plannerTaskDao().insertAll(
                listOf(
                    PlannerTaskEntity(
                        title = "ادامه ساخت اپلیکیشن آرام‌کار",
                        projectId = aramKarId,
                        dayKey = today,
                        priorityRank = 1,
                        plannedMinutes = 120,
                        taskType = TaskType.PROJECT.name,
                        status = TaskStatus.PENDING.name
                    ),
                    PlannerTaskEntity(
                        title = "تحلیل بازارها و مسائل مالی",
                        dayKey = today,
                        priorityRank = 2,
                        plannedMinutes = 90,
                        taskType = TaskType.FINANCIAL.name,
                        status = TaskStatus.PENDING.name
                    ),
                    PlannerTaskEntity(
                        title = "پیاده‌روی روزانه",
                        dayKey = today,
                        priorityRank = 3,
                        plannedMinutes = 60,
                        taskType = TaskType.FIXED_BLOCK.name,
                        status = TaskStatus.DONE.name,
                        actualMinutes = 60
                    ),
                    PlannerTaskEntity(
                        title = "استراحت و زمان خانواده",
                        dayKey = today,
                        priorityRank = 4,
                        plannedMinutes = 120,
                        taskType = TaskType.FIXED_BLOCK.name,
                        status = TaskStatus.PENDING.name,
                        isProtected = true
                    )
                )
            )

            // 5. Seed one initial mind inbox note
            db.mindInboxDao().insert(
                MindInboxItemEntity(
                    rawText = "خرید کتابچه یادداشت ساده برای ایده‌های سفر",
                    suggestedTag = "شخصی"
                )
            )
        }
    }
}

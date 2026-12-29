package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.util.JalaliCalendar
import com.example.core.util.formatMinutesFa
import com.example.core.util.formatTimerSecondsFa
import com.example.core.util.toFa
import com.example.data.local.PlannerTaskEntity
import com.example.data.local.TimeSessionEntity
import com.example.data.model.HabitLogStatus
import com.example.data.model.SessionStatus
import com.example.data.model.TaskStatus
import com.example.ui.MainUiState
import com.example.ui.calculateSessionElapsedSeconds
import kotlinx.coroutines.flow.StateFlow
import com.example.ui.components.AramKarCard
import com.example.ui.components.CalmLinearProgress
import com.example.ui.components.CircularPercentRing
import com.example.ui.components.ForestHillsBackdrop
import com.example.ui.components.StatusPill
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MintSuccessBg
import com.example.ui.theme.MintSuccessText
import com.example.ui.theme.PineGreen
import com.example.ui.theme.SoftSage
import com.example.ui.theme.SoftSageStrong
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmCreamDeep
import com.example.ui.theme.WarmWhite

@Composable
fun HomeScreen(
    state: MainUiState,
    tickerEpochMsFlow: StateFlow<Long>,
    onOpenSettings: () -> Unit,
    onOpenIdeas: () -> Unit,
    onOpenQuickIdeaDialog: () -> Unit,
    onOpenMindInbox: () -> Unit,
    onOpenProject: (Long) -> Unit,
    onOpenFocus: () -> Unit,
    onStartPriorityWork: (String, Int, Long?, Long?) -> Unit,
    onPauseSession: (TimeSessionEntity) -> Unit,
    onResumeSession: (TimeSessionEntity) -> Unit,
    onFinishSession: (TimeSessionEntity) -> Unit,
    onToggleTaskDone: (PlannerTaskEntity) -> Unit,
    onToggleHabitToday: (Long, Boolean) -> Unit,
    onOpenRoutines: () -> Unit
) {
    val activeProject = state.activeProject
    val topPriorities = state.topThreePriorities
    val mainPriority = topPriorities.firstOrNull { it.status != TaskStatus.DONE.name } ?: topPriorities.firstOrNull()
    val todayCapacity = state.todayCapacity
    val todayLogs = state.todayHabitLogsMap
    val activeHabits = state.habits.filter { !it.isPaused }.take(3)
    val doneCount = state.todayTasks.count { it.status == TaskStatus.DONE.name }
    val dayProgress = if (state.todayTasks.isEmpty()) 0f else doneCount.toFloat() / state.todayTasks.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // Serene watercolor forest hills header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
            ) {
                ForestHillsBackdrop(
                    modifier = Modifier.fillMaxSize(),
                    topCanopy = true
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Eco,
                                    contentDescription = "لوگو آرام‌کار",
                                    tint = PineGreen,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "آرام‌کار",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PineGreen
                                )
                            }
                            Text(
                                text = "زندگی آرام‌تر، قدم‌های هدفمندتر",
                                style = MaterialTheme.typography.bodySmall,
                                color = ForestDeep.copy(alpha = 0.8f)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = SoftSage.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, WarmBorder)
                        ) {
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("home_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "تنظیمات",
                                    tint = PineGreen
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = PineGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = JalaliCalendar.formatFullDayFa(state.todayDayKey),
                                style = MaterialTheme.typography.titleSmall,
                                color = ForestDeep
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "سلام، روز آرام و خوبی داشته باشی",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = PineGreen
                            )
                            Spacer(Modifier.width(6.dp))
                            StatusPill(
                                text = state.settings.dayMode.labelFa,
                                backgroundColor = WarmWhite.copy(alpha = 0.92f),
                                contentColor = PineGreen
                            )
                        }
                    }
                }
            }
        }

        // Most Important Priority Today
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                AramKarCard(
                    containerColor = SoftSage,
                    borderColor = SoftSageStrong,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.TrackChanges,
                                    contentDescription = null,
                                    tint = PineGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                StatusPill(
                                    text = "مهم‌ترین اولویت امروز",
                                    backgroundColor = PineGreen,
                                    contentColor = WarmWhite
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = mainPriority?.title
                                    ?: activeProject?.currentNextAction
                                    ?: "یک قدم آرام برای پروژه فعال بردار",
                                style = MaterialTheme.typography.titleMedium,
                                color = ForestDeep,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = InkSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = formatMinutesFa(mainPriority?.plannedMinutes ?: 60),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(
                            onClick = {
                                if (state.currentSession != null) {
                                    onOpenFocus()
                                } else {
                                    onStartPriorityWork(
                                        mainPriority?.title ?: activeProject?.name ?: "کار متمرکز",
                                        mainPriority?.plannedMinutes ?: 60,
                                        mainPriority?.projectId ?: activeProject?.id,
                                        mainPriority?.id
                                    )
                                }
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("home_start_work_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (state.currentSession != null) "ادامه" else "شروع کار",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // Top 3 Priorities Card
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                AramKarCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.FormatListBulleted,
                                contentDescription = null,
                                tint = EmeraldAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "سه اولویت امروز",
                                style = MaterialTheme.typography.titleMedium,
                                color = PineGreen
                            )
                        }
                        StatusPill(
                            text = "پیشرفت ${(dayProgress * 100).toInt().toFa()}٪",
                            backgroundColor = SoftSage,
                            contentColor = PineGreen
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    if (topPriorities.isEmpty()) {
                        Text(
                            text = "امروز هنوز اولویتی ثبت نشده است. با خیال راحت حداکثر ۳ کار اصلی انتخاب کن.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    } else {
                        topPriorities.forEach { task ->
                            val isDone = task.status == TaskStatus.DONE.name
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onToggleTaskDone(task) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (isDone) "انجام‌شده" else "در انتظار",
                                    tint = if (isDone) EmeraldAccent else Color(0xFFBDC2BC),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isDone) InkSecondary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatMinutesFa(task.plannedMinutes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                    if (state.secondaryTodayTasks.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${state.secondaryTodayTasks.size.toFa()} کار فرعی دیگر در تقویم امروز ذخیره شده است.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // Current Activity / Active Project Card
        item {
            val session = state.currentSession
            val nowMs = if (session != null) {
                tickerEpochMsFlow.collectAsStateWithLifecycle().value
            } else {
                0L
            }
            val elapsedSec = if (session != null) {
                calculateSessionElapsedSeconds(session, nowMs)
            } else {
                0L
            }
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                AramKarCard(
                    modifier = Modifier.clickable {
                        if (session != null) onOpenFocus()
                        else if (activeProject != null) onOpenProject(activeProject.id)
                    },
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.MonitorHeart,
                                    contentDescription = null,
                                    tint = EmeraldAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (session != null) "فعالیت جاری" else "پروژه فعال",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PineGreen
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            if (session != null) {
                                Text(
                                    text = session.activityTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${formatTimerSecondsFa(elapsedSec)} از ${formatMinutesFa(session.plannedMinutes)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val isRunning = session.status == SessionStatus.RUNNING.name
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = SoftSage,
                                        modifier = Modifier.testTag("home_pause_resume_button")
                                    ) {
                                        IconButton(
                                            onClick = {
                                                if (isRunning) onPauseSession(session) else onResumeSession(session)
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                contentDescription = if (isRunning) "توقف" else "ادامه",
                                                tint = PineGreen
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = PineGreen
                                    ) {
                                        IconButton(onClick = { onFinishSession(session) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "پایان جلسه",
                                                tint = WarmWhite
                                            )
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = onOpenFocus,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, WarmBorder)
                                    ) {
                                        Text("نمای تمرکز", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            } else if (activeProject != null) {
                                Text(
                                    text = activeProject.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${formatMinutesFa(activeProject.loggedMinutes)} از ${formatMinutesFa(activeProject.approvedBudgetMinutes)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "قدم بعدی: ${activeProject.currentNextAction}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Text(
                                    text = "هنوز پروژه فعالی انتخاب نشده است.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        val progressVal = if (session != null) {
                            (elapsedSec.toFloat() / (session.plannedMinutes * 60f).coerceAtLeast(1f))
                        } else if (activeProject != null && activeProject.approvedBudgetMinutes > 0) {
                            activeProject.loggedMinutes.toFloat() / activeProject.approvedBudgetMinutes
                        } else 0f
                        CircularPercentRing(progress = progressVal, ringSize = 72.dp, strokeWidth = 7.dp)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // Today's Habits Row Card
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                AramKarCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = EmeraldAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "عادت‌های امروز",
                                style = MaterialTheme.typography.titleMedium,
                                color = PineGreen
                            )
                        }
                        TextButton(onClick = onOpenRoutines) {
                            Text("همه روتین‌ها", style = MaterialTheme.typography.labelMedium, color = EmeraldAccent)
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldAccent)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeHabits.forEach { habit ->
                            val log = todayLogs[habit.id]
                            val isDone = log?.status == HabitLogStatus.DONE.name || log?.status == HabitLogStatus.SHORT_DONE.name
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onToggleHabitToday(habit.id, !isDone) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDone) SoftSage else WarmCreamDeep.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, if (isDone) EmeraldAccent.copy(alpha = 0.35f) else WarmBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = habit.name.replace(" روزانه", ""),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PineGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    StatusPill(
                                        text = if (isDone) "انجام شد" else "باقی مانده",
                                        backgroundColor = if (isDone) MintSuccessBg else Color(0xFFE7E4DA),
                                        contentColor = if (isDone) MintSuccessText else InkSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // Real Remaining Daily Capacity Card
        item {
            val usedFraction = if (todayCapacity.totalAvailableMinutes > 0) {
                (1f - todayCapacity.remainingMinutes.toFloat() / todayCapacity.totalAvailableMinutes).coerceIn(0f, 1f)
            } else 0f
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                AramKarCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = EmeraldAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "ظرفیت باقی‌مانده واقعی امروز",
                                style = MaterialTheme.typography.titleSmall,
                                color = PineGreen
                            )
                        }
                        Text(
                            text = formatMinutesFa(todayCapacity.remainingMinutes),
                            style = MaterialTheme.typography.titleLarge,
                            color = PineGreen
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    CalmLinearProgress(progress = usedFraction, height = 8.dp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "با احتساب زمان خانواده/استراحت (${formatMinutesFa(todayCapacity.protectedMinutes)}) و فعالیت‌های برنامه‌ریزی‌شده",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // Quick Capture Action Row: Idea + Mind Inbox
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenQuickIdeaDialog)
                        .testTag("home_quick_idea_button"),
                    shape = RoundedCornerShape(16.dp),
                    color = SoftSage,
                    border = BorderStroke(1.dp, SoftSageStrong)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = "ثبت ایده جدید",
                            tint = PineGreen,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "ثبت ایده جدید",
                            style = MaterialTheme.typography.labelLarge,
                            color = PineGreen,
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenMindInbox)
                        .testTag("home_mind_inbox_button"),
                    shape = RoundedCornerShape(16.dp),
                    color = SoftSage,
                    border = BorderStroke(1.dp, SoftSageStrong)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = "دفتر ذهن",
                            tint = PineGreen,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "دفتر ذهن",
                            style = MaterialTheme.typography.labelLarge,
                            color = PineGreen,
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onOpenIdeas) {
                    Text(
                        text = "مشاهده بانک ایده‌ها (${state.ideas.size.toFa()})",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldAccent
                    )
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.util.JalaliCalendar
import com.example.core.util.formatMinutesFa
import com.example.core.util.toFa
import com.example.data.model.HabitLogStatus
import com.example.data.model.ProjectStatus
import com.example.data.model.SessionStatus
import com.example.data.model.TaskStatus
import com.example.ui.MainUiState
import com.example.ui.components.AramKarCard
import com.example.ui.components.CalmLinearProgress
import com.example.ui.components.CircularPercentRing
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberBg
import com.example.ui.theme.AmberText
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PineGreen
import com.example.ui.theme.SoftSage
import com.example.ui.theme.SoftSageStrong
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmWhite

@Composable
fun ReportsScreen(
    state: MainUiState,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var periodTab by remember { mutableIntStateOf(0) } // 0=هفتگی، 1=ماهانه، 2=سالانه

    val weekDays = JalaliCalendar.weekDayKeys(state.todayDayKey)
    val weekStart = weekDays.first()
    val weekEnd = weekDays.last()
    val completedSessions = state.allSessions.filter { it.status == SessionStatus.COMPLETED.name }
    val weekSessions = completedSessions.filter { it.dayKey in weekStart..weekEnd }
    val weekProjectMin = weekSessions.filter { it.projectId != null }.sumOf { it.actualMinutes }
    val plannedWeekProjectMin = state.settings.weeklyProjectMinutes.sum()
    val weekOtherMin = weekSessions.filter { it.projectId == null }.sumOf { it.actualMinutes }

    val completedProjectsCount = state.projects.count {
        it.status == ProjectStatus.COMPLETED.name || it.status == ProjectStatus.PUBLISHED.name
    }
    val inProgressProjectsCount = state.projects.count {
        it.status == ProjectStatus.IN_PROGRESS.name || it.status == ProjectStatus.READY_FOR_TEST.name || it.status == ProjectStatus.BUG_FIXING.name
    }
    val totalLoggedProjectMin = state.projects.sumOf { it.loggedMinutes }
    val overdueTasksCount = state.allTasks.count {
        it.dayKey != null && it.dayKey < state.todayDayKey && it.status == TaskStatus.PENDING.name
    }
    val weekHabitDone = state.habitLogs.count {
        it.dayKey in weekStart..weekEnd && (it.status == HabitLogStatus.DONE.name || it.status == HabitLogStatus.SHORT_DONE.name)
    }
    val weekHabitExpected = state.habits.filter { !it.isPaused }.sumOf { it.weeklyFrequency }.coerceAtLeast(1)
    val nextWeekFreeCapacity = (0..6).sumOf { idx ->
        val dk = JalaliCalendar.addDays(weekEnd, idx + 1)
        state.calculateCapacityForDay(dk).remainingMinutes
    }

    val recommendation = remember(weekProjectMin, plannedWeekProjectMin, overdueTasksCount, state.activeProject) {
        when {
            overdueTasksCount >= 3 ->
                "بر اساس داده‌ها، ${overdueTasksCount.toFa()} وظیفه عقب‌افتاده داری. پیشنهاد می‌شود این هفته از «نجات برنامه» استفاده کنی و کارهای فرعی را پخش کنی."
            state.activeProject != null && state.activeProject.loggedMinutes > state.activeProject.approvedBudgetMinutes ->
                "پروژه فعال «${state.activeProject.name}» از بودجه تأییدشده گذشته است؛ پیشنهاد می‌شود یک یا دو قابلیت فرعی را به نسخه بعد منتقل کنی یا افزایش بودجه را بررسی نمایی."
            plannedWeekProjectMin > 0 && weekProjectMin < plannedWeekProjectMin / 2 ->
                "زمان ثبت‌شده پروژه در این هفته کمتر از نصف برنامه هفتگی بوده است. اگر هفته شلوغی داشتی، می‌توانید ساعات پیش‌فرض هفته را واقع‌بینانه‌تر تنظیم کنید."
            else ->
                "روند فعلی متعادل و آرام است؛ ترکیب پروژه‌ها با عادت‌های سلامت و زمان خانواده هماهنگی خوبی دارد."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = PineGreen)
            }
            Text("گزارش عملکرد", style = MaterialTheme.typography.headlineMedium, color = PineGreen)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("هفتگی", "ماهانه", "سالانه").forEachIndexed { idx, label ->
                        val active = periodTab == idx
                        Surface(
                            modifier = Modifier.weight(1f).clickable { periodTab = idx },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) PineGreen else WarmWhite,
                            border = BorderStroke(1.dp, if (active) PineGreen else WarmBorder)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) WarmWhite else ForestDeep,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            when (periodTab) {
                // WEEKLY
                0 -> {
                    item {
                        AramKarCard(containerColor = SoftSage, borderColor = SoftSageStrong) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("ساعات پروژه این هفته", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "${formatMinutesFa(weekProjectMin)} از ${formatMinutesFa(plannedWeekProjectMin)}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ForestDeep
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "سایر فعالیت‌های ثبت‌شده: ${formatMinutesFa(weekOtherMin)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                                CircularPercentRing(
                                    progress = if (plannedWeekProjectMin > 0) weekProjectMin.toFloat() / plannedWeekProjectMin else 0f,
                                    ringSize = 72.dp
                                )
                            }
                        }
                    }

                    item {
                        AramKarCard {
                            Text("وضعیت عادت‌ها و تعادل", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                            Spacer(Modifier.height(8.dp))
                            val habitRatio = weekHabitDone.toFloat() / weekHabitExpected
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("ثبت‌های عادت این هفته", style = MaterialTheme.typography.bodyMedium)
                                Text("${weekHabitDone.toFa()} از ${weekHabitExpected.toFa()}", style = MaterialTheme.typography.labelLarge, color = EmeraldAccent)
                            }
                            Spacer(Modifier.height(6.dp))
                            CalmLinearProgress(progress = habitRatio)
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("وظایف عقب‌افتاده: ${overdueTasksCount.toFa()}", style = MaterialTheme.typography.bodySmall, color = if (overdueTasksCount > 0) AmberText else InkSecondary)
                                Text("ظرفیت آزاد هفته بعد: ${formatMinutesFa(nextWeekFreeCapacity)}", style = MaterialTheme.typography.bodySmall, color = EmeraldAccent)
                            }
                        }
                    }

                    item {
                        state.activeProject?.let { active ->
                            val prog = if (active.approvedBudgetMinutes > 0) active.loggedMinutes.toFloat() / active.approvedBudgetMinutes else 0f
                            AramKarCard {
                                Text("پیشرفت پروژه فعال: ${active.name}", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                                Spacer(Modifier.height(8.dp))
                                CalmLinearProgress(progress = prog)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "${formatMinutesFa(active.loggedMinutes)} از ${formatMinutesFa(active.approvedBudgetMinutes)} بودجه تأییدشده",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }

                // MONTHLY
                1 -> {
                    val monthStart = JalaliCalendar.addDays(state.todayDayKey, -29)
                    val monthSessions = completedSessions.filter { it.dayKey in monthStart..state.todayDayKey }
                    val monthTotalMin = monthSessions.sumOf { it.actualMinutes }
                    val monthProjectMin = monthSessions.filter { it.projectId != null }.sumOf { it.actualMinutes }
                    item {
                        AramKarCard(containerColor = SoftSage, borderColor = SoftSageStrong) {
                            Text("جمع‌بندی ۳۰ روز اخیر", style = MaterialTheme.typography.titleMedium, color = PineGreen)
                            Spacer(Modifier.height(8.dp))
                            Text("مجموع زمان ثبت‌شده: ${formatMinutesFa(monthTotalMin)}", style = MaterialTheme.typography.bodyLarge, color = ForestDeep)
                            Text("سهم ساخت اپلیکیشن: ${formatMinutesFa(monthProjectMin)}", style = MaterialTheme.typography.bodyMedium, color = EmeraldAccent)
                            Spacer(Modifier.height(6.dp))
                            Text("پروژه‌های در حال ساخت: ${inProgressProjectsCount.toFa()}  •  تکمیل‌شده: ${completedProjectsCount.toFa()}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                    }
                    item {
                        AramKarCard {
                            Text("توزیع فعالیت‌ها در این دوره", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                            Spacer(Modifier.height(8.dp))
                            val habitTotalMin = state.habitLogs.filter { it.dayKey in monthStart..state.todayDayKey }.sumOf { it.actualMinutes }
                            val totalMix = (monthTotalMin + habitTotalMin).coerceAtLeast(1)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("ساخت اپلیکیشن", style = MaterialTheme.typography.bodySmall)
                                Text(formatMinutesFa(monthProjectMin), style = MaterialTheme.typography.labelSmall)
                            }
                            CalmLinearProgress(progress = monthProjectMin.toFloat() / totalMix)
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("عادت‌ها و سلامت", style = MaterialTheme.typography.bodySmall)
                                Text(formatMinutesFa(habitTotalMin), style = MaterialTheme.typography.labelSmall)
                            }
                            CalmLinearProgress(progress = habitTotalMin.toFloat() / totalMix, color = PineGreen)
                        }
                    }
                }

                // ANNUAL (20-App Goal & 595h + 5h Float)
                2 -> {
                    item {
                        AramKarCard(containerColor = SoftSage, borderColor = SoftSageStrong) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("هدف سالانه ۲۰ اپلیکیشن", style = MaterialTheme.typography.titleMedium, color = PineGreen)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "${completedProjectsCount.toFa()} از ۲۰ اپلیکیشن تکمیل‌شده",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ForestDeep
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "زمان ثبت‌شده کل: ${formatMinutesFa(totalLoggedProjectMin)} از ۶۰۰ ساعت (۵۹۵ ساعت پایه + ۵ ساعت شناور)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                                CircularPercentRing(
                                    progress = completedProjectsCount.toFloat() / 20f,
                                    ringSize = 72.dp
                                )
                            }
                        }
                    }

                    item {
                        AramKarCard {
                            Text("توزیع فصلی پیشنهادی (۵ اپلیکیشن در هر فصل)", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                            Spacer(Modifier.height(10.dp))
                            JalaliCalendar.defaultAnnualQuarters.forEach { qTag ->
                                val qCount = state.projects.count { it.quarterTag == qTag }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(JalaliCalendar.quarterLabelFa(qTag), style = MaterialTheme.typography.bodySmall, color = ForestDeep)
                                    Text("${qCount.toFa()} / ۵ پروژه", style = MaterialTheme.typography.labelSmall, color = EmeraldAccent)
                                }
                                Spacer(Modifier.height(4.dp))
                                CalmLinearProgress(progress = qCount.toFloat() / 5f, height = 6.dp)
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }

            // Data-based recommendation card
            item {
                AramKarCard(containerColor = AmberBg.copy(alpha = 0.55f), borderColor = AmberBg) {
                    StatusPill(text = "پیشنهاد داده‌محور آرام‌کار", backgroundColor = WarmWhite, contentColor = AmberText)
                    Spacer(Modifier.height(8.dp))
                    Text(recommendation, style = MaterialTheme.typography.bodyMedium, color = ForestDeep)
                }
            }
        }
    }
}

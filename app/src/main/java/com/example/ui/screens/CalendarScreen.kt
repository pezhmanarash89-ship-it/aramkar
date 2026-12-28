package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.util.JalaliCalendar
import com.example.core.util.formatMinutesFa
import com.example.core.util.toFa
import com.example.data.local.PlannerTaskEntity
import com.example.data.model.DayMode
import com.example.data.model.TaskStatus
import com.example.data.model.TaskType
import com.example.ui.MainUiState
import com.example.ui.components.AramKarCard
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.CalmLinearProgress
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberBg
import com.example.ui.theme.AmberText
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
import com.example.ui.theme.WarmWhite

@Composable
fun CalendarScreen(
    state: MainUiState,
    onSetDayMode: (DayMode) -> Unit,
    onAddTask: (String, Int?, Int, Int, TaskType, Long?, Boolean) -> Unit,
    onUpdateTask: (PlannerTaskEntity) -> Unit,
    onDeleteTask: (PlannerTaskEntity) -> Unit,
    onSplitTask: (PlannerTaskEntity, String, String) -> Unit,
    onSmartReschedule: (PlannerTaskEntity) -> Unit
) {
    var viewMode by remember { mutableIntStateOf(0) } // 0=روزانه, 1=هفتگی, 2=ماهانه
    var selectedDayKey by remember { mutableIntStateOf(state.todayDayKey) }
    var showAddTask by remember { mutableStateOf(false) }
    var rescueTarget by remember { mutableStateOf<PlannerTaskEntity?>(null) }
    var showRescueSheet by remember { mutableStateOf(false) }

    val dayTasks = remember(state.allTasks, selectedDayKey) {
        state.allTasks.filter { it.dayKey == selectedDayKey }.sortedBy { it.priorityRank }
    }
    val selectedCapacity = state.calculateCapacityForDay(selectedDayKey)
    val persianDayIdx = JalaliCalendar.dayOfWeekPersianIndex(selectedDayKey)
    val plannedProjectMinutesForWeekday = state.settings.weeklyProjectMinutes.getOrElse(persianDayIdx) { 0 }
    val pendingOverdueTasks = dayTasks.filter { it.status == TaskStatus.PENDING.name && !it.isProtected }

    Box(modifier = Modifier.fillMaxSize().background(WarmCream).statusBarsPadding()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تقویم و برنامه‌ریزی", style = MaterialTheme.typography.headlineMedium, color = PineGreen)
                    OutlinedButton(
                        onClick = { showRescueSheet = true },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, EmeraldAccent),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("schedule_rescue_button")
                    ) {
                        Icon(Icons.Rounded.Healing, contentDescription = null, modifier = Modifier.size(18.dp), tint = EmeraldAccent)
                        Spacer(Modifier.width(4.dp))
                        Text("نجات برنامه", style = MaterialTheme.typography.labelMedium, color = PineGreen)
                    }
                }
            }

            // 3 View Mode switcher: روزانه / هفتگی / ماهانه
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("روزانه", "هفتگی", "ماهانه").forEachIndexed { idx, label ->
                        val active = viewMode == idx
                        Surface(
                            modifier = Modifier.weight(1f).clickable { viewMode = idx },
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

            // 3 Daily Modes selector
            item {
                AramKarCard(containerColor = SoftSage, borderColor = SoftSageStrong, contentPadding = PaddingValues(12.dp)) {
                    Text("حالت امروز:", style = MaterialTheme.typography.labelLarge, color = PineGreen)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DayMode.entries.forEach { mode ->
                            FilterChip(
                                selected = state.settings.dayMode == mode,
                                onClick = { onSetDayMode(mode) },
                                label = { Text(mode.labelFa, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PineGreen,
                                    selectedLabelColor = WarmWhite
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(state.settings.dayMode.descFa, style = MaterialTheme.typography.bodySmall, color = ForestDeep)
                }
            }

            // Date Navigator
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        selectedDayKey = JalaliCalendar.addDays(selectedDayKey, if (viewMode == 2) -30 else if (viewMode == 1) -7 else -1)
                    }) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "قبلی", tint = PineGreen)
                    }
                    Text(
                        text = if (viewMode == 2) JalaliCalendar.formatMonthYearFa(selectedDayKey)
                        else JalaliCalendar.formatFullDayFa(selectedDayKey),
                        style = MaterialTheme.typography.titleMedium,
                        color = PineGreen
                    )
                    IconButton(onClick = {
                        selectedDayKey = JalaliCalendar.addDays(selectedDayKey, if (viewMode == 2) 30 else if (viewMode == 1) 7 else 1)
                    }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "بعدی", tint = PineGreen)
                    }
                }
            }

            // WEEKLY VIEW
            if (viewMode == 1) {
                val weekDays = JalaliCalendar.weekDayKeys(selectedDayKey)
                item {
                    val weeklyTotal = state.settings.weeklyProjectMinutes.sum()
                    AramKarCard {
                        Text(
                            "برنامه هفتگی پروژه‌ها: ${formatMinutesFa(weeklyTotal)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = PineGreen
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            weekDays.forEachIndexed { idx, dk ->
                                val j = JalaliCalendar.dayKeyToJalali(dk)
                                val isSelected = dk == selectedDayKey
                                val projMin = state.settings.weeklyProjectMinutes.getOrElse(idx) { 0 }
                                Surface(
                                    modifier = Modifier.weight(1f).padding(horizontal = 2.dp).clickable { selectedDayKey = dk },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) PineGreen else WarmCream
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(JalaliCalendar.weekDayShortName(idx), style = MaterialTheme.typography.labelSmall, color = if (isSelected) WarmWhite else InkSecondary)
                                        Spacer(Modifier.height(2.dp))
                                        Text(j.day.toFa(), style = MaterialTheme.typography.titleSmall, color = if (isSelected) WarmWhite else PineGreen)
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            if (projMin == 0) "آزاد" else "${(projMin / 60).toFa()}س",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) SoftSage else EmeraldAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // MONTHLY VIEW
            if (viewMode == 2) {
                val monthDays = JalaliCalendar.jalaliMonthDayKeys(selectedDayKey)
                item {
                    AramKarCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            (0..6).forEach { wd ->
                                Text(
                                    JalaliCalendar.weekDayShortName(wd),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        val firstOffset = JalaliCalendar.dayOfWeekPersianIndex(monthDays.first())
                        val cells: List<Int?> = List(firstOffset) { null } + monthDays
                        cells.chunked(7).forEach { week ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                                for (i in 0 until 7) {
                                    val dk = week.getOrNull(i)
                                    if (dk == null) {
                                        Spacer(modifier = Modifier.weight(1f).height(40.dp))
                                    } else {
                                        val j = JalaliCalendar.dayKeyToJalali(dk)
                                        val isSel = dk == selectedDayKey
                                        val isToday = dk == state.todayDayKey
                                        val hasTask = state.allTasks.any { it.dayKey == dk }
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isSel) PineGreen else if (isToday) SoftSage else WarmWhite)
                                                .clickable {
                                                    selectedDayKey = dk
                                                    viewMode = 0
                                                },
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                j.day.toFa(),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal),
                                                color = if (isSel) WarmWhite else PineGreen
                                            )
                                            if (hasTask) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isSel) WarmWhite else EmeraldAccent)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Daily Capacity Card
            item {
                val usedRatio = if (selectedCapacity.totalAvailableMinutes > 0) {
                    1f - (selectedCapacity.remainingMinutes.toFloat() / selectedCapacity.totalAvailableMinutes)
                } else 0f
                AramKarCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("ظرفیت باقی‌مانده واقعی", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                            Text(
                                "سهم پروژه این روز در برنامه هفتگی: ${if (plannedProjectMinutesForWeekday == 0) "آزاد / بدون پروژه" else formatMinutesFa(plannedProjectMinutesForWeekday)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        Text(formatMinutesFa(selectedCapacity.remainingMinutes), style = MaterialTheme.typography.titleLarge, color = EmeraldAccent)
                    }
                    Spacer(Modifier.height(8.dp))
                    CalmLinearProgress(progress = usedRatio)
                }
            }

            // Day's Tasks
            if (dayTasks.isEmpty()) {
                item {
                    CalmEmptyState(
                        title = "این روز خالی و آرام است",
                        description = "اگر کاری برای این روز داری با دکمه پایین اضافه کن یا آن را برای استراحت نگه دار.",
                        icon = { Icon(Icons.Rounded.Schedule, contentDescription = null, tint = PineGreen) }
                    )
                }
            } else {
                items(dayTasks, key = { it.id }) { task ->
                    val isDone = task.status == TaskStatus.DONE.name
                    val tt = runCatching { TaskType.valueOf(task.taskType) }.getOrDefault(TaskType.PERSONAL)
                    AramKarCard(
                        containerColor = if (task.isProtected) SoftSage.copy(alpha = 0.7f) else WarmWhite,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val next = if (isDone) TaskStatus.PENDING else TaskStatus.DONE
                                    onUpdateTask(task.copy(status = next.name))
                                }
                            ) {
                                Icon(
                                    imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = "تغییر وضعیت",
                                    tint = if (isDone) EmeraldAccent else InkSecondary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(task.title, style = MaterialTheme.typography.titleSmall, color = if (isDone) InkSecondary else PineGreen)
                                    if (task.isProtected) {
                                        Icon(Icons.Rounded.Lock, contentDescription = "زمان حفاظت‌شده", tint = EmeraldAccent, modifier = Modifier.size(14.dp))
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    StatusPill(
                                        text = if (task.priorityRank <= 3) "اولویت ${task.priorityRank.toFa()}" else tt.labelFa,
                                        backgroundColor = if (task.status == TaskStatus.PARTIAL.name) AmberBg else SoftSage,
                                        contentColor = if (task.status == TaskStatus.PARTIAL.name) AmberText else ForestDeep
                                    )
                                    Text(formatMinutesFa(task.plannedMinutes), style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                }
                            }
                            if (!isDone) {
                                TextButton(onClick = { rescueTarget = task }) {
                                    Text("مدیریت", color = EmeraldAccent, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            // Unscheduled backlog section
            if (state.unscheduledTasks.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("فهرست بدون تاریخ (${state.unscheduledTasks.size.toFa()})", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                }
                items(state.unscheduledTasks, key = { it.id }) { task ->
                    AramKarCard(contentPadding = PaddingValues(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task.title, style = MaterialTheme.typography.bodyMedium, color = ForestDeep)
                                Text(formatMinutesFa(task.plannedMinutes), style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                            }
                            TextButton(onClick = { onUpdateTask(task.copy(dayKey = selectedDayKey)) }) {
                                Text("افزودن به این روز", color = EmeraldAccent)
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showAddTask = true },
            containerColor = PineGreen,
            contentColor = WarmWhite,
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = { Text("فعالیت جدید") },
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
        )
    }

    if (showAddTask) {
        AddPlannerTaskDialog(
            activeProjectId = state.activeProject?.id,
            dayKey = selectedDayKey,
            onDismiss = { showAddTask = false },
            onSave = { title, dk, prio, min, type, projId, isProt ->
                onAddTask(title, dk, prio, min, type, projId, isProt)
                showAddTask = false
            }
        )
    }

    rescueTarget?.let { task ->
        TaskRescueActionDialog(
            task = task,
            onDismiss = { rescueTarget = null },
            onSmartMove = {
                onSmartReschedule(task)
                rescueTarget = null
            },
            onMoveUnscheduled = {
                onUpdateTask(task.copy(dayKey = null))
                rescueTarget = null
            },
            onMarkPartial = {
                onUpdateTask(task.copy(status = TaskStatus.PARTIAL.name))
                rescueTarget = null
            },
            onToggleTopPriority = {
                val newRank = if (task.priorityRank <= 3) 4 else 1
                onUpdateTask(task.copy(priorityRank = newRank))
                rescueTarget = null
            },
            onSplit = { p1, p2 ->
                onSplitTask(task, p1, p2)
                rescueTarget = null
            },
            onRemoveFromDay = {
                onDeleteTask(task)
                rescueTarget = null
            }
        )
    }

    if (showRescueSheet) {
        AlertDialog(
            onDismissRequest = { showRescueSheet = false },
            containerColor = WarmWhite,
            title = { Text("نجات برنامه بدون فشار مضاعف", color = PineGreen) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "یک روز شلوغ نباید فشار فردا را دوچندان کند. ${pendingOverdueTasks.size.toFa()} کار باقی‌مانده قابل تنظیم برای امروز شناسایی شد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestDeep
                    )
                    pendingOverdueTasks.forEach { task ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SoftSage,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(task.title, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                TextButton(onClick = { onSmartReschedule(task) }) {
                                    Text("انتقال هوشمند", color = PineGreen, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingOverdueTasks.filter { it.priorityRank > 2 }.forEach { onSmartReschedule(it) }
                        showRescueSheet = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
                ) { Text("پخش هوشمند کارهای فرعی") }
            },
            dismissButton = { TextButton(onClick = { showRescueSheet = false }) { Text("بستن") } }
        )
    }
}

@Composable
private fun AddPlannerTaskDialog(
    activeProjectId: Long?,
    dayKey: Int,
    onDismiss: () -> Unit,
    onSave: (String, Int?, Int, Int, TaskType, Long?, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var minutesText by remember { mutableStateOf("60") }
    var priorityRank by remember { mutableIntStateOf(2) }
    var taskType by remember { mutableStateOf(TaskType.PERSONAL) }
    var isProtected by remember { mutableStateOf(false) }
    var unscheduled by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmWhite,
        title = { Text("افزودن فعالیت به برنامه", color = PineGreen) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان فعالیت *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = minutesText, onValueChange = { minutesText = it.filter(Char::isDigit) }, label = { Text("زمان برنامه‌ریزی‌شده (دقیقه)") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskType.entries.forEach { t ->
                        FilterChip(selected = taskType == t, onClick = { taskType = t }, label = { Text(t.labelFa, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1 to "اولویت ۱", 2 to "اولویت ۲", 3 to "اولویت ۳", 4 to "فرعی").forEach { (r, l) ->
                        FilterChip(selected = priorityRank == r, onClick = { priorityRank = r }, label = { Text(l, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isProtected, onCheckedChange = { isProtected = it })
                    Text("زمان حفاظت‌شده (خانواده/استراحت)")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = unscheduled, onCheckedChange = { unscheduled = it })
                    Text("فعلاً در فهرست بدون تاریخ ذخیره شود")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title,
                        if (unscheduled) null else dayKey,
                        priorityRank,
                        minutesText.toIntOrNull() ?: 30,
                        taskType,
                        if (taskType == TaskType.PROJECT) activeProjectId else null,
                        isProtected
                    )
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
            ) { Text("افزودن") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun TaskRescueActionDialog(
    task: PlannerTaskEntity,
    onDismiss: () -> Unit,
    onSmartMove: () -> Unit,
    onMoveUnscheduled: () -> Unit,
    onMarkPartial: () -> Unit,
    onToggleTopPriority: () -> Unit,
    onSplit: (String, String) -> Unit,
    onRemoveFromDay: () -> Unit
) {
    var splitMode by remember { mutableStateOf(false) }
    var p1 by remember { mutableStateOf("${task.title} (بخش ۱)") }
    var p2 by remember { mutableStateOf("${task.title} (بخش ۲)") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmWhite,
        title = { Text("مدیریت انعطاف‌پذیر: ${task.title}", color = PineGreen) },
        text = {
            if (!splitMode) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = onSmartMove, modifier = Modifier.fillMaxWidth()) { Text("انتقال به اولین روز با ظرفیت آزاد") }
                    OutlinedButton(onClick = onMoveUnscheduled, modifier = Modifier.fillMaxWidth()) { Text("انتقال به فهرست بدون تاریخ") }
                    OutlinedButton(onClick = onMarkPartial, modifier = Modifier.fillMaxWidth()) { Text("ثبت به‌عنوان انجام بخشی از کار") }
                    OutlinedButton(onClick = onToggleTopPriority, modifier = Modifier.fillMaxWidth()) {
                        Text(if (task.priorityRank <= 3) "انتقال به کارهای فرعی" else "ارتقا به ۳ اولویت اصلی")
                    }
                    OutlinedButton(onClick = { splitMode = true }, modifier = Modifier.fillMaxWidth()) { Text("تقسیم به دو وظیفه کوچک‌تر") }
                    TextButton(onClick = onRemoveFromDay, modifier = Modifier.fillMaxWidth()) { Text("حذف از برنامه", color = MaterialTheme.colorScheme.error) }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = p1, onValueChange = { p1 = it }, label = { Text("بخش اول") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = p2, onValueChange = { p2 = it }, label = { Text("بخش دوم") }, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {
            if (splitMode) {
                Button(onClick = { onSplit(p1, p2) }, colors = ButtonDefaults.buttonColors(containerColor = PineGreen)) {
                    Text("ذخیره تقسیم")
                }
            } else {
                TextButton(onClick = onDismiss) { Text("بستن") }
            }
        },
        dismissButton = {
            if (splitMode) TextButton(onClick = { splitMode = false }) { Text("بازگشت") }
        }
    )
}

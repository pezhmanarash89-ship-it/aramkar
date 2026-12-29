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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.util.JalaliCalendar
import com.example.core.util.formatMinutesFa
import com.example.core.util.toFa
import com.example.data.local.HabitEntity
import com.example.data.model.HabitLogStatus
import com.example.ui.MainUiState
import com.example.ui.components.AramKarCard
import com.example.ui.components.CalmLinearProgress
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
fun RoutinesScreen(
    state: MainUiState,
    onAddHabit: (String, String, Int, Int, Int, String) -> Unit,
    onUpdateHabit: (HabitEntity) -> Unit,
    onSetHabitStatus: (HabitEntity, Int, HabitLogStatus) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val weekDays = JalaliCalendar.weekDayKeys(state.todayDayKey)
    val weekStart = weekDays.first()
    val weekEnd = weekDays.last()
    val activeHabits = state.habits.filter { !it.isPaused }
    val weeklyDoneCount = state.habitLogs.count {
        it.dayKey in weekStart..weekEnd && (it.status == HabitLogStatus.DONE.name || it.status == HabitLogStatus.SHORT_DONE.name)
    }
    val weeklyExpected = activeHabits.sumOf { it.weeklyFrequency }.coerceAtLeast(1)
    val weeklyRatio = (weeklyDoneCount.toFloat() / weeklyExpected).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Repeat, contentDescription = null, tint = PineGreen, modifier = Modifier.size(26.dp))
                Text("روتین‌ها", style = MaterialTheme.typography.headlineMedium, color = PineGreen)
            }
        }

        // Top Soft Sage Weekly Progress Card matching Mind Map
        item {
            AramKarCard(containerColor = SoftSage, borderColor = SoftSageStrong) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(WarmWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = PineGreen)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("پیشرفت این هفته", style = MaterialTheme.typography.titleMedium, color = PineGreen)
                            Text(
                                "${weeklyDoneCount.toFa()} از ${weeklyExpected.toFa()} ثبت هفتگی",
                                style = MaterialTheme.typography.bodySmall,
                                color = ForestDeep
                            )
                        }
                    }
                    Text(
                        "${(weeklyRatio * 100).toInt().toFa()}٪",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = PineGreen
                    )
                }
                Spacer(Modifier.height(10.dp))
                CalmLinearProgress(progress = weeklyRatio, height = 8.dp)
            }
        }

        items(state.habits, key = { it.id }) { habit ->
            val todayLog = state.todayHabitLogsMap[habit.id]
            val status = todayLog?.status?.let { runCatching { HabitLogStatus.valueOf(it) }.getOrNull() }
            val isDoneToday = status == HabitLogStatus.DONE || status == HabitLogStatus.SHORT_DONE
            val icon = when {
                habit.name.contains("پیاده") -> Icons.Rounded.DirectionsWalk
                habit.name.contains("دمبل") || habit.name.contains("ورزش") -> Icons.Rounded.FitnessCenter
                habit.name.contains("دولینگو") || habit.name.contains("زبان") -> Icons.Rounded.School
                habit.name.contains("شطرنج") -> Icons.Rounded.Extension
                else -> Icons.Rounded.Repeat
            }

            AramKarCard(
                containerColor = if (habit.isPaused) WarmCream else WarmWhite,
                borderColor = if (isDoneToday) EmeraldAccent.copy(alpha = 0.45f) else WarmBorder,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDoneToday) SoftSage else WarmCream),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = PineGreen, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(habit.name, style = MaterialTheme.typography.titleSmall, color = PineGreen)
                            if (habit.isPaused) {
                                StatusPill("متوقف", AmberBg, AmberText)
                            }
                        }
                        Text(
                            "حداقل ${formatMinutesFa(habit.targetMinutes)} • کوتاه ${formatMinutesFa(habit.shortVersionMinutes)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    if (!habit.isPaused) {
                        Button(
                            onClick = {
                                val next = if (isDoneToday) HabitLogStatus.SKIPPED else HabitLogStatus.DONE
                                onSetHabitStatus(habit, state.todayDayKey, next)
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDoneToday) EmeraldAccent else SoftSage,
                                contentColor = if (isDoneToday) WarmWhite else PineGreen
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (status == HabitLogStatus.SHORT_DONE) "نسخه کوتاه"
                                else if (status == HabitLogStatus.DONE) "انجام شد"
                                else "ثبت انجام",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Gentle weekly dots + short version + pause icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        weekDays.forEachIndexed { idx, dk ->
                            val l = state.habitLogs.firstOrNull { it.habitId == habit.id && it.dayKey == dk }
                            val st = l?.status?.let { runCatching { HabitLogStatus.valueOf(it) }.getOrNull() }
                            val bg = when (st) {
                                HabitLogStatus.DONE -> PineGreen
                                HabitLogStatus.SHORT_DONE -> EmeraldAccent.copy(alpha = 0.72f)
                                HabitLogStatus.REST_DAY -> SoftSageStrong
                                else -> Color(0xFFECE9DF)
                            }
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(bg)
                                    .clickable {
                                        val next = when (st) {
                                            null, HabitLogStatus.SKIPPED -> HabitLogStatus.DONE
                                            HabitLogStatus.DONE -> HabitLogStatus.SHORT_DONE
                                            HabitLogStatus.SHORT_DONE -> HabitLogStatus.REST_DAY
                                            HabitLogStatus.REST_DAY -> HabitLogStatus.SKIPPED
                                        }
                                        onSetHabitStatus(habit, dk, next)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = JalaliCalendar.weekDayShortName(idx),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (st == HabitLogStatus.DONE || st == HabitLogStatus.SHORT_DONE) WarmWhite else InkSecondary
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!habit.isPaused) {
                            IconButton(onClick = { onSetHabitStatus(habit, state.todayDayKey, HabitLogStatus.SHORT_DONE) }) {
                                Icon(Icons.Rounded.Bolt, contentDescription = "نسخه کوتاه امروز", tint = EmeraldAccent, modifier = Modifier.size(20.dp))
                            }
                        }
                        IconButton(onClick = { onUpdateHabit(habit.copy(isPaused = !habit.isPaused)) }) {
                            Icon(
                                imageVector = if (habit.isPaused) Icons.Rounded.PlayCircle else Icons.Rounded.PauseCircle,
                                contentDescription = if (habit.isPaused) "ادامه عادت" else "توقف موقت",
                                tint = if (habit.isPaused) EmeraldAccent else InkSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Bottom full-width soft sage button matching Mind Map
        item {
            OutlinedButton(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PineGreen.copy(alpha = 0.25f)),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = SoftSage),
                contentPadding = PaddingValues(vertical = 13.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = PineGreen)
                Spacer(Modifier.width(6.dp))
                Text("افزودن عادت جدید", style = MaterialTheme.typography.titleSmall, color = PineGreen)
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var targetMin by remember { mutableStateOf("20") }
        var shortMin by remember { mutableStateOf("10") }
        var category by remember { mutableStateOf("سلامت") }
        var mask by remember { mutableIntStateOf(0b1111111) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = WarmWhite,
            title = { Text("افزودن عادت جدید", color = PineGreen) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("نام عادت *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("توضیح کوتاه") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = targetMin, onValueChange = { targetMin = it.filter(Char::isDigit) }, label = { Text("هدف (دقیقه)") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = shortMin, onValueChange = { shortMin = it.filter(Char::isDigit) }, label = { Text("کوتاه (دقیقه)") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("دسته‌بندی") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("روزهای هفته:", style = MaterialTheme.typography.labelLarge, color = PineGreen)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        (0..6).forEach { idx ->
                            val bit = 1 shl idx
                            val on = (mask and bit) != 0
                            Surface(
                                modifier = Modifier.size(34.dp).clickable { mask = if (on) mask and bit.inv() else mask or bit },
                                shape = CircleShape,
                                color = if (on) PineGreen else SoftSage
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(JalaliCalendar.weekDayShortName(idx), style = MaterialTheme.typography.labelSmall, color = if (on) WarmWhite else ForestDeep)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddHabit(name, desc, targetMin.toIntOrNull() ?: 20, shortMin.toIntOrNull() ?: 10, if (mask == 0) 0b1111111 else mask, category)
                        showAddDialog = false
                    },
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
                ) { Text("ثبت عادت") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("انصراف") } }
        )
    }
}

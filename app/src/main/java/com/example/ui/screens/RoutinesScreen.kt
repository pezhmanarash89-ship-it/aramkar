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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.ui.unit.dp
import com.example.core.util.JalaliCalendar
import com.example.core.util.formatMinutesFa
import com.example.core.util.toFa
import com.example.data.local.HabitEntity
import com.example.data.model.HabitLogStatus
import com.example.ui.MainUiState
import com.example.ui.components.AramKarCard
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
fun RoutinesScreen(
    state: MainUiState,
    onAddHabit: (String, String, Int, Int, Int, String) -> Unit,
    onUpdateHabit: (HabitEntity) -> Unit,
    onSetHabitStatus: (HabitEntity, Int, HabitLogStatus) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val weekDays = JalaliCalendar.weekDayKeys(state.todayDayKey)

    Box(modifier = Modifier.fillMaxSize().background(WarmCream).statusBarsPadding()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text("روتین‌ها و عادت‌ها", style = MaterialTheme.typography.headlineMedium, color = PineGreen)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "ثبات آرام مهم‌تر از کامل‌بودن است؛ انجام‌ندادن یک روز هرگز سابقه را پاک نمی‌کند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            }

            items(state.habits, key = { it.id }) { habit ->
                val todayLog = state.todayHabitLogsMap[habit.id]
                val status = todayLog?.status?.let { runCatching { HabitLogStatus.valueOf(it) }.getOrNull() }
                val doneThisWeek = weekDays.count { dk ->
                    val l = state.habitLogs.firstOrNull { it.habitId == habit.id && it.dayKey == dk }
                    l?.status == HabitLogStatus.DONE.name || l?.status == HabitLogStatus.SHORT_DONE.name
                }

                AramKarCard(
                    containerColor = if (habit.isPaused) WarmCream else WarmWhite,
                    borderColor = if (status == HabitLogStatus.DONE || status == HabitLogStatus.SHORT_DONE) EmeraldAccent.copy(alpha = 0.45f) else WarmBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(habit.name, style = MaterialTheme.typography.titleMedium, color = PineGreen)
                                if (habit.isPaused) {
                                    StatusPill(text = "متوقف موقت", backgroundColor = AmberBg, contentColor = AmberText)
                                }
                            }
                            if (habit.description.isNotBlank()) {
                                Text(habit.description, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "هدف: ${formatMinutesFa(habit.targetMinutes)}  •  نسخه کوتاه: ${formatMinutesFa(habit.shortVersionMinutes)}  •  این هفته: ${doneThisWeek.toFa()} روز",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldAccent
                            )
                        }
                        IconButton(onClick = { onUpdateHabit(habit.copy(isPaused = !habit.isPaused)) }) {
                            Icon(
                                imageVector = if (habit.isPaused) Icons.Rounded.PlayCircle else Icons.Rounded.PauseCircle,
                                contentDescription = if (habit.isPaused) "ادامه عادت" else "توقف موقت",
                                tint = if (habit.isPaused) EmeraldAccent else InkSecondary
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Gentle weekly dots (Saturday .. Friday)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        weekDays.forEachIndexed { idx, dk ->
                            val l = state.habitLogs.firstOrNull { it.habitId == habit.id && it.dayKey == dk }
                            val st = l?.status?.let { runCatching { HabitLogStatus.valueOf(it) }.getOrNull() }
                            val bg = when (st) {
                                HabitLogStatus.DONE -> PineGreen
                                HabitLogStatus.SHORT_DONE -> EmeraldAccent.copy(alpha = 0.7f)
                                HabitLogStatus.REST_DAY -> SoftSageStrong
                                else -> Color(0xFFECE9DF)
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    val next = when (st) {
                                        null, HabitLogStatus.SKIPPED -> HabitLogStatus.DONE
                                        HabitLogStatus.DONE -> HabitLogStatus.SHORT_DONE
                                        HabitLogStatus.SHORT_DONE -> HabitLogStatus.REST_DAY
                                        HabitLogStatus.REST_DAY -> HabitLogStatus.SKIPPED
                                    }
                                    onSetHabitStatus(habit, dk, next)
                                }
                            ) {
                                Box(
                                    modifier = Modifier.size(28.dp).clip(CircleShape).background(bg),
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
                    }

                    if (!habit.isPaused) {
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onSetHabitStatus(habit, state.todayDayKey, HabitLogStatus.DONE) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (status == HabitLogStatus.DONE) EmeraldAccent else PineGreen
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (status == HabitLogStatus.DONE) "انجام شد" else "ثبت کامل", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { onSetHabitStatus(habit, state.todayDayKey, HabitLogStatus.SHORT_DONE) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (status == HabitLogStatus.SHORT_DONE) EmeraldAccent else WarmBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldAccent)
                                Spacer(Modifier.width(4.dp))
                                Text("نسخه کوتاه", style = MaterialTheme.typography.labelMedium, color = ForestDeep)
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = PineGreen,
            contentColor = WarmWhite,
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = { Text("عادت جدید") },
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
        )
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

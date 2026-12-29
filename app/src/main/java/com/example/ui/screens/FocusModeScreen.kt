package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.util.formatMinutesFa
import com.example.core.util.formatTimerSecondsFa
import com.example.data.local.TimeSessionEntity
import com.example.data.model.SessionStatus
import com.example.ui.MainUiState
import com.example.ui.calculateSessionElapsedSeconds
import kotlinx.coroutines.flow.StateFlow
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.PineGreen
import com.example.ui.theme.SoftSage
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmWhite

/**
 * صفحه حالت تمرکز تمام‌صفحه سبز کاجی تیره مطابق مایند مپ آرام‌کار
 */
@Composable
fun FocusModeScreen(
    state: MainUiState,
    tickerEpochMsFlow: StateFlow<Long>,
    onBack: () -> Unit,
    onStartDefault: (String, Int, Long?) -> Unit,
    onPause: (TimeSessionEntity) -> Unit,
    onResume: (TimeSessionEntity) -> Unit,
    onFinish: (TimeSessionEntity, Int?, String?) -> Unit,
    onSaveNote: (TimeSessionEntity, String) -> Unit
) {
    BackHandler(onBack = onBack)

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
    var liveNote by remember(session?.id) { mutableStateOf(session?.note.orEmpty()) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var showManualDialog by remember { mutableStateOf(false) }

    val bgBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF1F4736), PineGreen, ForestDeep)
    )
    val warmRingAccent = Color(0xFFE7DFBC)
    val calmStopRed = Color(0xFFC54A3E)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.Close, contentDescription = "بستن حالت تمرکز", tint = WarmCream)
                }
                if (session != null) {
                    val isRunning = session.status == SessionStatus.RUNNING.name
                    Surface(
                        shape = CircleShape,
                        color = WarmCream.copy(alpha = 0.92f)
                    ) {
                        IconButton(
                            onClick = { if (isRunning) onPause(session) else onResume(session) },
                            modifier = Modifier.testTag("focus_pause_resume")
                        ) {
                            Icon(
                                imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isRunning) "توقف موقت" else "ادامه",
                                tint = PineGreen
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.width(48.dp))
                }
            }

            if (session == null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 48.dp)
                ) {
                    Text(
                        text = "حالت تمرکز آرام",
                        style = MaterialTheme.typography.headlineLarge,
                        color = WarmWhite
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "مدت هر جلسه از روی ساعت واقعی محاسبه می‌شود و با بسته‌شدن برنامه از بین نمی‌رود.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SoftSage,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(32.dp))
                    Button(
                        onClick = {
                            val proj = state.activeProject
                            onStartDefault(proj?.name ?: "کار متمرکز", 60, proj?.id)
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = WarmCream, contentColor = PineGreen),
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("شروع تمرکز ۶۰ دقیقه‌ای", style = MaterialTheme.typography.titleSmall)
                    }
                }
                Spacer(Modifier.height(40.dp))
            } else {
                val plannedSec = (session.plannedMinutes * 60L).coerceAtLeast(60L)
                val progress = (elapsedSec.toFloat() / plannedSec.toFloat()).coerceIn(0f, 1f)
                val isRunning = session.status == SessionStatus.RUNNING.name

                // Center serene timer ring
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    Box(
                        modifier = Modifier.size(264.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 10.dp.toPx()
                            val inset = stroke / 2f
                            val arcSize = Size(size.width - stroke, size.height - stroke)
                            drawArc(
                                color = Color.White.copy(alpha = 0.16f),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = if (isRunning) warmRingAccent else Color(0xFFB3C7BA),
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        ) {
                            Text(
                                text = session.activityTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = SoftSage,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = formatTimerSecondsFa(elapsedSec),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = WarmWhite
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "زمان برنامه‌ریزی‌شده: ${formatMinutesFa(session.plannedMinutes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftSage.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    TextButton(onClick = { showManualDialog = true }) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = SoftSage)
                        Spacer(Modifier.width(4.dp))
                        Text("اصلاح دستی مدت جلسه با تأیید", color = SoftSage)
                    }
                }

                // Bottom full-width pill buttons matching Mind Map: Cream «ثبت یادداشت» + Coral «توقف»
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { showNoteDialog = true },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarmCream,
                            contentColor = PineGreen
                        ),
                        contentPadding = PaddingValues(vertical = 15.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.EditNote, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (liveNote.isBlank()) "ثبت یادداشت" else "مشاهده و ویرایش یادداشت",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }

                    Button(
                        onClick = {
                            onFinish(session, null, liveNote)
                            onBack()
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = calmStopRed,
                            contentColor = WarmWhite
                        ),
                        contentPadding = PaddingValues(vertical = 15.dp),
                        modifier = Modifier.fillMaxWidth().testTag("focus_finish_button")
                    ) {
                        Text("توقف و ثبت زمان", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }

    if (showNoteDialog && session != null) {
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            containerColor = WarmWhite,
            title = { Text("یادداشت حین تمرکز", color = PineGreen) },
            text = {
                OutlinedTextField(
                    value = liveNote,
                    onValueChange = {
                        liveNote = it
                        onSaveNote(session, it)
                    },
                    placeholder = { Text("نکته یا فکری که در حین کار داشتی...") },
                    minLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = { showNoteDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
                ) { Text("ذخیره") }
            }
        )
    }

    if (showManualDialog && session != null) {
        val suggested = (elapsedSec / 60L).toInt().coerceAtLeast(1)
        var manualText by remember { mutableStateOf(suggested.toString()) }
        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            containerColor = WarmWhite,
            title = { Text("اصلاح دستی مدت جلسه", color = PineGreen) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "این زمان جایگزین مدت محاسبه‌شده فعلی می‌شود و با نشان «اصلاح دستی» ثبت خواهد شد.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = manualText,
                        onValueChange = { manualText = it.filter(Char::isDigit) },
                        label = { Text("مدت واقعی (دقیقه)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val min = manualText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                        onFinish(session, min, liveNote)
                        showManualDialog = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
                ) { Text("تأیید و ثبت") }
            },
            dismissButton = { TextButton(onClick = { showManualDialog = false }) { Text("انصراف") } }
        )
    }
}

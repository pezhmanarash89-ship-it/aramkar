package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.util.formatMinutesFa
import com.example.core.util.formatTimerSecondsFa
import com.example.data.local.TimeSessionEntity
import com.example.data.model.SessionStatus
import com.example.ui.MainUiState
import com.example.ui.components.AramKarCard
import com.example.ui.components.CircularPercentRing
import com.example.ui.components.ForestHillsBackdrop
import com.example.ui.components.StatusPill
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
fun FocusModeScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onStartDefault: (String, Int, Long?) -> Unit,
    onPause: (TimeSessionEntity) -> Unit,
    onResume: (TimeSessionEntity) -> Unit,
    onFinish: (TimeSessionEntity, Int?, String?) -> Unit,
    onSaveNote: (TimeSessionEntity, String) -> Unit
) {
    BackHandler(onBack = onBack)

    val session = state.currentSession
    var liveNote by remember(session?.id) { mutableStateOf(session?.note.orEmpty()) }
    var showManualDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(WarmCream)) {
        ForestHillsBackdrop(
            modifier = Modifier.fillMaxWidth().height(260.dp).align(Alignment.BottomCenter),
            topCanopy = false
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.Close, contentDescription = "بستن حالت تمرکز", tint = PineGreen)
                }
                StatusPill(
                    text = state.settings.dayMode.labelFa,
                    backgroundColor = SoftSage,
                    contentColor = ForestDeep
                )
            }

            Spacer(Modifier.height(16.dp))

            if (session == null) {
                Text("حالت تمرکز آرام", style = MaterialTheme.typography.headlineMedium, color = PineGreen)
                Spacer(Modifier.height(8.dp))
                Text(
                    "هر فعالیتی که شروع کنی، زمان آن از روی ساعت واقعی دستگاه ثبت می‌شود و با بسته‌شدن برنامه از بین نمی‌رود.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(32.dp))
                Button(
                    onClick = {
                        val proj = state.activeProject
                        onStartDefault(proj?.name ?: "کار متمرکز", 60, proj?.id)
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                    contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("شروع تمرکز ۶۰ دقیقه‌ای")
                }
            } else {
                val elapsedSec = state.currentSessionElapsedSeconds
                val plannedSec = (session.plannedMinutes * 60L).coerceAtLeast(60L)
                val remainingSec = (plannedSec - elapsedSec).coerceAtLeast(0L)
                val progress = (elapsedSec.toFloat() / plannedSec.toFloat()).coerceIn(0f, 1f)
                val isRunning = session.status == SessionStatus.RUNNING.name

                StatusPill(
                    text = if (isRunning) "در حال تمرکز" else "متوقف‌شده",
                    backgroundColor = if (isRunning) SoftSageStrong else WarmWhite,
                    contentColor = PineGreen
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = session.activityTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PineGreen,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "برنامه‌ریزی‌شده: ${formatMinutesFa(session.plannedMinutes)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )

                Spacer(Modifier.height(28.dp))

                Box(contentAlignment = Alignment.Center) {
                    CircularPercentRing(
                        progress = progress,
                        ringSize = 228.dp,
                        strokeWidth = 12.dp,
                        activeColor = if (isRunning) EmeraldAccent else PineGreen.copy(alpha = 0.45f),
                        centerText = ""
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatTimerSecondsFa(elapsedSec),
                            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                            color = PineGreen
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "باقی‌مانده: ${formatTimerSecondsFa(remainingSec)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }

                Spacer(Modifier.height(28.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SoftSage,
                        border = BorderStroke(1.dp, SoftSageStrong)
                    ) {
                        IconButton(
                            onClick = { if (isRunning) onPause(session) else onResume(session) },
                            modifier = Modifier.size(60.dp).testTag("focus_pause_resume")
                        ) {
                            Icon(
                                imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isRunning) "توقف" else "ادامه",
                                tint = PineGreen,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onFinish(session, null, liveNote)
                            onBack()
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                        modifier = Modifier.testTag("focus_finish_button")
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("پایان و ثبت زمان", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Spacer(Modifier.height(10.dp))
                TextButton(onClick = { showManualDialog = true }) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldAccent)
                    Spacer(Modifier.width(4.dp))
                    Text("اصلاح دستی مدت جلسه با تأیید", color = EmeraldAccent)
                }

                Spacer(Modifier.height(16.dp))

                AramKarCard {
                    Text("یادداشت کوتاه حین فعالیت", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = liveNote,
                        onValueChange = {
                            liveNote = it
                            onSaveNote(session, it)
                        },
                        placeholder = { Text("فکر یا نکته مهمی داشتی همین‌جا بنویس...") },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showManualDialog && session != null) {
        val suggested = (state.currentSessionElapsedSeconds / 60L).toInt().coerceAtLeast(1)
        var manualText by remember { mutableStateOf(suggested.toString()) }
        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            containerColor = WarmWhite,
            title = { Text("اصلاح دستی مدت جلسه", color = PineGreen) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("این زمان جایگزین مدت محاسبه‌شده فعلی می‌شود و با نشان «اصلاح دستی» در تاریخچه ثبت خواهد شد.", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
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

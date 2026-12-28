package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.util.JalaliCalendar
import com.example.core.util.formatMinutesFa
import com.example.core.util.toFa
import com.example.data.prefs.UserSettings
import com.example.ui.MainUiState
import com.example.ui.components.AramKarCard
import com.example.ui.theme.AmberText
import com.example.ui.theme.CoralText
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PineGreen
import com.example.ui.theme.SoftSage
import com.example.ui.theme.SoftSageStrong
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmWhite
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onUpdateSettings: (UserSettings) -> Unit,
    onExportJson: suspend () -> String,
    onRestoreJson: (String, (Boolean, String) -> Unit) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var statusBanner by remember { mutableStateOf<String?>(null) }
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }

    // SAF zero-permission export & import launchers
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = onExportJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("دسترسی به فایل ممکن نشد")
                }.onSuccess {
                    statusBanner = "نسخه پشتیبان کامل (JSON) با موفقیت ذخیره شد."
                }.onFailure { err ->
                    statusBanner = "خطا در ذخیره پشتیبان: ${err.message}"
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { inp ->
                        inp.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("خواندن فایل ممکن نشد")
                }.onSuccess { json ->
                    pendingRestoreJson = json
                }.onFailure { err ->
                    statusBanner = "خطا در خواندن فایل: ${err.message}"
                }
            }
        }
    }

    val weeklyHours = remember(state.settings.weeklyProjectMinutes) {
        mutableStateListOf<String>().apply {
            state.settings.weeklyProjectMinutes.forEach { add((it / 60).toString()) }
        }
    }
    var availableHours by remember(state.settings.dailyTotalAvailableMinutes) {
        mutableStateOf((state.settings.dailyTotalAvailableMinutes / 60).toString())
    }
    var protectedMin by remember(state.settings.protectedRestFamilyMinutes) {
        mutableStateOf(state.settings.protectedRestFamilyMinutes.toString())
    }
    var financialMin by remember(state.settings.financialMinutes) {
        mutableStateOf(state.settings.financialMinutes.toString())
    }
    var workMin by remember(state.settings.fixedWorkMinutes) {
        mutableStateOf(state.settings.fixedWorkMinutes.toString())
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
            Text("تنظیمات و پشتیبان‌گیری", style = MaterialTheme.typography.headlineMedium, color = PineGreen)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Backup & Restore Card
            item {
                AramKarCard(containerColor = SoftSage, borderColor = SoftSageStrong) {
                    Text("پشتیبان‌گیری امن و نسخه‌بندی‌شده (آفلاین)", style = MaterialTheme.typography.titleMedium, color = PineGreen)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "فایل خروجی شامل تمام پروژه‌ها، ایده‌ها، مستندات، تاریخچه، امکانات، جلسات زمانی، وظایف، عادت‌ها و تنظیمات است (نسخه ساختار: ۱).",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestDeep
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { exportLauncher.launch("aramkar-backup-${state.todayDayKey}.json") },
                            colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("backup_export_button")
                        ) {
                            Icon(Icons.Rounded.Backup, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("تهیه پشتیبان")
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("backup_restore_button")
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, tint = PineGreen)
                            Spacer(Modifier.width(6.dp))
                            Text("بازیابی", color = PineGreen)
                        }
                    }
                    if (statusBanner != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(statusBanner!!, style = MaterialTheme.typography.bodySmall, color = EmeraldAccent)
                    }
                }
            }

            // Daily capacity & fixed times
            item {
                AramKarCard {
                    Text("تنظیم ظرفیت واقعی روزانه", style = MaterialTheme.typography.titleMedium, color = PineGreen)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = availableHours,
                            onValueChange = { availableHours = it.filter(Char::isDigit) },
                            label = { Text("ظرفیت کل روز (ساعت)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = protectedMin,
                            onValueChange = { protectedMin = it.filter(Char::isDigit) },
                            label = { Text("خانواده/استراحت (دقیقه)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = financialMin,
                            onValueChange = { financialMin = it.filter(Char::isDigit) },
                            label = { Text("تحلیل مالی (دقیقه)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = workMin,
                            onValueChange = { workMin = it.filter(Char::isDigit) },
                            label = { Text("کار ثابت دیگر (دقیقه)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Weekly 12h Project Schedule Editor
            item {
                AramKarCard {
                    val totalMin = weeklyHours.sumOf { (it.toIntOrNull() ?: 0) * 60 }
                    Text(
                        "برنامه هفتگی پروژه‌ها (مجموع: ${formatMinutesFa(totalMin)})",
                        style = MaterialTheme.typography.titleMedium,
                        color = PineGreen
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("پیش‌فرض پیشنهادی: ۱۲ ساعت در هفته (۵ روز فعالیت پروژه‌ای).", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    Spacer(Modifier.height(10.dp))
                    (0..6).chunked(4).forEach { chunk ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            chunk.forEach { idx ->
                                OutlinedTextField(
                                    value = weeklyHours[idx],
                                    onValueChange = { v -> weeklyHours[idx] = v.filter(Char::isDigit).take(2) },
                                    label = { Text(JalaliCalendar.weekDayName(idx), style = MaterialTheme.typography.labelSmall) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onUpdateSettings(
                                state.settings.copy(
                                    dailyTotalAvailableMinutes = (availableHours.toIntOrNull() ?: 10) * 60,
                                    protectedRestFamilyMinutes = protectedMin.toIntOrNull() ?: 120,
                                    financialMinutes = financialMin.toIntOrNull() ?: 90,
                                    fixedWorkMinutes = workMin.toIntOrNull() ?: 0,
                                    weeklyProjectMinutes = weeklyHours.map { (it.toIntOrNull() ?: 0) * 60 }
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("ذخیره تنظیمات برنامه") }
                }
            }

            item {
                AramKarCard {
                    Text("درباره آرام‌کار", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "نسخه ۱.۰ — کاملاً آفلاین و محلی.\nتمام اطلاعات شما فقط روی گوشی شما نگهداری می‌شوند و هیچ اینترنت یا حساب کاربری الزامی نیست.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "هدف سالانه: ۵۹۵ ساعت پایه (۱۰×۲۰ + ۷×۳۵ + ۳×۵۰) + ۵ ساعت شناور.",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldAccent
                    )
                }
            }
        }
    }

    pendingRestoreJson?.let { json ->
        AlertDialog(
            onDismissRequest = { pendingRestoreJson = null },
            containerColor = WarmWhite,
            title = { Text("هشدار و تأیید بازیابی پشتیبان", color = CoralText) },
            text = {
                Text(
                    "بازیابی این فایل، اطلاعات فعلی روی گوشی را با محتوای فایل پشتیبان جایگزین می‌کند. پیش از ادامه، مطمئن شو نسخه فعلی را در صورت نیاز ذخیره کرده‌ای.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AmberText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRestoreJson(json) { ok, msg ->
                            statusBanner = msg
                        }
                        pendingRestoreJson = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
                ) { Text("تأیید و جایگزینی اطلاعات") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreJson = null }) { Text("انصراف") }
            }
        )
    }
}

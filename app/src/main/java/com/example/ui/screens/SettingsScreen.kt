package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.util.JalaliCalendar
import com.example.core.util.formatMinutesFa
import com.example.data.prefs.UserSettings
import com.example.ui.MainUiState
import com.example.ui.components.AramKarCard
import com.example.ui.theme.AmberText
import com.example.ui.theme.CoralText
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PineGreen
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmWhite
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onOpenRoutines: () -> Unit,
    onUpdateSettings: (UserSettings) -> Unit,
    onExportJson: suspend () -> String,
    onRestoreJson: (String, (Boolean, String) -> Unit) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var statusBanner by remember { mutableStateOf<String?>(null) }
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }
    var showHoursDialog by remember { mutableStateOf(false) }
    var showWeeklyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = PineGreen)
            }
            Text("تنظیمات", style = MaterialTheme.typography.headlineMedium, color = PineGreen, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.Settings, contentDescription = null, tint = PineGreen, modifier = Modifier.padding(end = 12.dp))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (statusBanner != null) {
                item {
                    AramKarCard(contentPadding = PaddingValues(12.dp)) {
                        Text(statusBanner!!, style = MaterialTheme.typography.bodySmall, color = EmeraldAccent)
                    }
                }
            }

            // Grouped clean list matching Mind Map exactly!
            item {
                AramKarCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                    SettingsRow(
                        icon = Icons.Rounded.Schedule,
                        title = "تنظیم ساعات فعالیت",
                        subtitle = "ظرفیت روزانه ${formatMinutesFa(state.settings.dailyTotalAvailableMinutes)} • خانواده ${formatMinutesFa(state.settings.protectedRestFamilyMinutes)}",
                        onClick = { showHoursDialog = true }
                    )
                    HorizontalDivider(color = WarmBorder.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsRow(
                        icon = Icons.Rounded.CalendarMonth,
                        title = "تنظیم روزهای پروژه",
                        subtitle = "مجموع برنامه هفتگی: ${formatMinutesFa(state.settings.weeklyProjectMinutes.sum())}",
                        onClick = { showWeeklyDialog = true }
                    )
                    HorizontalDivider(color = WarmBorder.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsRow(
                        icon = Icons.Rounded.Repeat,
                        title = "مدیریت عادت‌ها",
                        subtitle = "پیاده‌روی، دمبل، دولینگو، شطرنج و عادت‌های شخصی",
                        onClick = onOpenRoutines
                    )
                    HorizontalDivider(color = WarmBorder.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsRow(
                        icon = Icons.Rounded.Today,
                        title = "تاریخ و تقویم",
                        subtitle = "هجری شمسی • امروز: ${JalaliCalendar.formatFullDayFa(state.todayDayKey)}",
                        onClick = {}
                    )
                    HorizontalDivider(color = WarmBorder.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsRow(
                        icon = Icons.Rounded.Palette,
                        title = "تم ظاهری",
                        subtitle = "کرم روشن و سبز کاجی (آرامش‌بخش)",
                        onClick = {}
                    )
                    HorizontalDivider(color = WarmBorder.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsRow(
                        icon = Icons.Rounded.Backup,
                        title = "تهیه نسخه پشتیبان",
                        subtitle = "ذخیره کامل تمام اطلاعات در فایل JSON",
                        tag = "backup_export_button",
                        onClick = { exportLauncher.launch("aramkar-backup-${state.todayDayKey}.json") }
                    )
                    HorizontalDivider(color = WarmBorder.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsRow(
                        icon = Icons.Rounded.Restore,
                        title = "بازیابی اطلاعات",
                        subtitle = "بازگردانی از فایل پشتیبان نسخه‌بندی‌شده (با تأیید)",
                        tag = "backup_restore_button",
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) }
                    )
                    HorizontalDivider(color = WarmBorder.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsRow(
                        icon = Icons.Rounded.Info,
                        title = "درباره آرام‌کار",
                        subtitle = "نسخه ۱.۰ • کاملاً آفلاین و محلی",
                        onClick = { showAboutDialog = true }
                    )
                }
            }
        }
    }

    if (showHoursDialog) {
        var availableHours by remember { mutableStateOf((state.settings.dailyTotalAvailableMinutes / 60).toString()) }
        var protectedMin by remember { mutableStateOf(state.settings.protectedRestFamilyMinutes.toString()) }
        var financialMin by remember { mutableStateOf(state.settings.financialMinutes.toString()) }
        var workMin by remember { mutableStateOf(state.settings.fixedWorkMinutes.toString()) }
        AlertDialog(
            onDismissRequest = { showHoursDialog = false },
            containerColor = WarmWhite,
            title = { Text("تنظیم ساعات فعالیت روزانه", color = PineGreen) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = availableHours, onValueChange = { availableHours = it.filter(Char::isDigit) }, label = { Text("ظرفیت کل روز (ساعت)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = protectedMin, onValueChange = { protectedMin = it.filter(Char::isDigit) }, label = { Text("خانواده و استراحت (دقیقه)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = financialMin, onValueChange = { financialMin = it.filter(Char::isDigit) }, label = { Text("تحلیل مالی روزانه (دقیقه)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = workMin, onValueChange = { workMin = it.filter(Char::isDigit) }, label = { Text("کار ثابت دیگر (دقیقه)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateSettings(
                            state.settings.copy(
                                dailyTotalAvailableMinutes = (availableHours.toIntOrNull() ?: 10) * 60,
                                protectedRestFamilyMinutes = protectedMin.toIntOrNull() ?: 120,
                                financialMinutes = financialMin.toIntOrNull() ?: 90,
                                fixedWorkMinutes = workMin.toIntOrNull() ?: 0
                            )
                        )
                        showHoursDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
                ) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { showHoursDialog = false }) { Text("انصراف") } }
        )
    }

    if (showWeeklyDialog) {
        val weeklyHours = remember(state.settings.weeklyProjectMinutes) {
            mutableStateListOf<String>().apply {
                state.settings.weeklyProjectMinutes.forEach { add((it / 60).toString()) }
            }
        }
        AlertDialog(
            onDismissRequest = { showWeeklyDialog = false },
            containerColor = WarmWhite,
            title = { Text("تنظیم روزهای پروژه (هفتگی)", color = PineGreen) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("پیش‌فرض: ۱۲ ساعت در هفته (۵ روز فعالیت پروژه‌ای).", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    (0..6).chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { idx ->
                                OutlinedTextField(
                                    value = weeklyHours[idx],
                                    onValueChange = { v -> weeklyHours[idx] = v.filter(Char::isDigit).take(2) },
                                    label = { Text("${JalaliCalendar.weekDayName(idx)} (ساعت)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateSettings(
                            state.settings.copy(weeklyProjectMinutes = weeklyHours.map { (it.toIntOrNull() ?: 0) * 60 })
                        )
                        showWeeklyDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
                ) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { showWeeklyDialog = false }) { Text("انصراف") } }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = WarmWhite,
            title = { Text("درباره آرام‌کار", color = PineGreen) },
            text = {
                Text(
                    "آرام‌کار — «زندگی آرام‌تر، قدم‌های هدفمندتر»\n\nنسخه ۱.۰ کاملاً آفلاین و محلی. تمام اطلاعات شما روی گوشی ذخیره می‌شوند و بدون نیاز به اینترنت در دسترس هستند.\n\nهدف سالانه: ۲۰ اپلیکیشن (۱۰ آسان×۲۰ + ۷ متوسط×۳۵ + ۳ سخت×۵۰ = ۵۹۵ ساعت پایه + ۵ ساعت شناور).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ForestDeep
                )
            },
            confirmButton = {
                Button(
                    onClick = { showAboutDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
                ) { Text("بستن") }
            }
        )
    }

    pendingRestoreJson?.let { json ->
        AlertDialog(
            onDismissRequest = { pendingRestoreJson = null },
            containerColor = WarmWhite,
            title = { Text("هشدار و تأیید بازیابی پشتیبان", color = CoralText) },
            text = {
                Text(
                    "بازیابی این فایل، اطلاعات فعلی روی گوشی را با محتوای فایل پشتیبان جایگزین می‌کند. پیش از ادامه مطمئن شو نسخه فعلی را در صورت نیاز ذخیره کرده‌ای.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AmberText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRestoreJson(json) { _, msg -> statusBanner = msg }
                        pendingRestoreJson = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
                ) { Text("تأیید و جایگزینی") }
            },
            dismissButton = { TextButton(onClick = { pendingRestoreJson = null }) { Text("انصراف") } }
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .let { if (tag != null) it.testTag(tag) else it },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = PineGreen, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = PineGreen)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        }
        Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = InkSecondary.copy(alpha = 0.6f))
    }
}

package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoveDown
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.util.JalaliCalendar
import com.example.core.util.formatMinutesFa
import com.example.core.util.toFa
import com.example.data.local.DocumentEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.ProjectFeatureEntity
import com.example.data.local.ProjectHistoryLogEntity
import com.example.data.local.ProjectStageEntity
import com.example.data.model.DocumentType
import com.example.data.model.FeatureStatus
import com.example.data.model.HistoryEntryType
import com.example.data.model.ProjectDifficulty
import com.example.data.model.ProjectStatus
import com.example.data.model.StageStatus
import com.example.ui.ProjectDetailUiState
import com.example.ui.components.AramKarCard
import com.example.ui.components.CalmLinearProgress
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberBg
import com.example.ui.theme.AmberText
import com.example.ui.theme.CoralBg
import com.example.ui.theme.CoralText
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
fun ProjectDetailScreen(
    uiState: ProjectDetailUiState,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onStartFocus: (String, Int, Long) -> Unit,
    onSwitchActive: (Long) -> Unit,
    onUpdateProject: (ProjectEntity, Pair<HistoryEntryType, String>?) -> Unit,
    onAddFeature: (Long, String, String, Boolean, String, Int, String) -> Unit,
    onUpdateFeature: (ProjectFeatureEntity, String?) -> Unit,
    onDeferFeature: (ProjectFeatureEntity) -> Unit,
    onDeleteFeatureApproved: (ProjectFeatureEntity) -> Unit,
    onUpdateStage: (ProjectStageEntity) -> Unit,
    onAddCustomStage: (Long, String, String, Int) -> Unit,
    onAddDocument: (String, String, DocumentType, Long) -> Unit,
    onUpdateDocument: (DocumentEntity) -> Unit,
    onDeleteDocument: (DocumentEntity) -> Unit,
    onAddHistory: (Long, HistoryEntryType, String, String) -> Unit,
    onApproveBudgetIncrease: (Long, Int, String, List<ProjectFeatureEntity>) -> Unit
) {
    BackHandler(onBack = onBack)

    when (uiState) {
        ProjectDetailUiState.Loading -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WarmCream)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = PineGreen)
                    }
                    Text("پرونده پروژه", style = MaterialTheme.typography.titleMedium, color = PineGreen)
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("project_detail_loading"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = PineGreen,
                            trackColor = SoftSageStrong,
                            strokeWidth = 3.dp
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "در حال بارگذاری پرونده پروژه...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    }
                }
            }
            return
        }

        is ProjectDetailUiState.Error -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WarmCream)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = PineGreen)
                    }
                    Text("پرونده پروژه", style = MaterialTheme.typography.titleMedium, color = PineGreen)
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .testTag("project_detail_error"),
                    contentAlignment = Alignment.Center
                ) {
                    AramKarCard(contentPadding = PaddingValues(24.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = "خطا در بارگذاری",
                                tint = CoralText,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "امکان نمایش پرونده پروژه وجود ندارد",
                                style = MaterialTheme.typography.titleMedium,
                                color = PineGreen,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = uiState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(18.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onRetry,
                                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("project_detail_retry_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("تلاش مجدد")
                                }
                                OutlinedButton(
                                    onClick = onBack,
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("بازگشت")
                                }
                            }
                        }
                    }
                }
            }
            return
        }

        is ProjectDetailUiState.Success -> Unit
    }

    val project = uiState.project
    val features = uiState.features
    val stages = uiState.stages
    val documents = uiState.documents
    val historyLogs = uiState.historyLogs

    var selectedTab by remember(project.id) { mutableIntStateOf(0) }
    var showBudgetDialog by remember(project.id) { mutableStateOf(false) }
    var showEditNextActionDialog by remember(project.id) { mutableStateOf(false) }
    var showStatusDialog by remember(project.id) { mutableStateOf(false) }
    var showAddFeatureDialog by remember(project.id) { mutableStateOf(false) }
    var showAddStageDialog by remember(project.id) { mutableStateOf(false) }
    var showAddDocDialog by remember(project.id) { mutableStateOf(false) }
    var editingDoc by remember(project.id) { mutableStateOf<DocumentEntity?>(null) }
    var showAddHistoryDialog by remember(project.id) { mutableStateOf(false) }
    var featureToDelete by remember(project.id) { mutableStateOf<ProjectFeatureEntity?>(null) }
    var docSearch by remember(project.id) { mutableStateOf("") }

    val diff = runCatching { ProjectDifficulty.valueOf(project.difficulty) }
        .getOrDefault(ProjectDifficulty.MEDIUM)
    val status = runCatching { ProjectStatus.valueOf(project.status) }
        .getOrDefault(ProjectStatus.READY)
    val progress = if (project.approvedBudgetMinutes > 0) {
        project.loggedMinutes.toFloat() / project.approvedBudgetMinutes
    } else 0f
    val overBudget = project.loggedMinutes > project.approvedBudgetMinutes
    val remainingMin = (project.approvedBudgetMinutes - project.loggedMinutes).coerceAtLeast(0)
    val tabs = listOf("نمای کلی", "امکانات (${features.size.toFa()})", "مراحل (${stages.size.toFa()})", "مستندات (${documents.size.toFa()})", "تاریخچه")
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = PineGreen)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(project.name, style = MaterialTheme.typography.titleLarge, color = PineGreen, maxLines = 1)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(
                        text = if (project.isActive) "پروژه فعال" else status.labelFa,
                        backgroundColor = if (project.isActive) AmberBg else SoftSage,
                        contentColor = if (project.isActive) AmberText else ForestDeep
                    )
                    StatusPill(
                        text = "${diff.labelFa} • ${formatMinutesFa(project.approvedBudgetMinutes)}",
                        backgroundColor = WarmWhite,
                        contentColor = ForestDeep
                    )
                }
            }
            if (!project.isActive) {
                TextButton(onClick = { onSwitchActive(project.id) }) {
                    Text("فعال‌سازی", color = EmeraldAccent)
                }
            }
        }

        // Top 3-column KPI bar matching Mind Map (مصرف‌شده | بودجه کل | پیشرفت)
        AramKarCard(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        "${(project.loggedMinutes / 60).toFa()}س",
                        style = MaterialTheme.typography.titleLarge,
                        color = PineGreen
                    )
                    Text("مصرف‌شده", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        "${(project.approvedBudgetMinutes / 60).toFa()}س",
                        style = MaterialTheme.typography.titleLarge,
                        color = PineGreen
                    )
                    Text("بودجه کل", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        "${(progress * 100).toInt().coerceAtMost(999).toFa()}٪",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (overBudget) CoralText else EmeraldAccent
                    )
                    Text("پیشرفت", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                }
            }
            Spacer(Modifier.height(8.dp))
            CalmLinearProgress(
                progress = progress,
                height = 7.dp,
                color = if (overBudget) CoralText else EmeraldAccent
            )
        }

        // Scrollable horizontal tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                val active = selectedTab == idx
                Surface(
                    modifier = Modifier.clickable { selectedTab = idx },
                    shape = RoundedCornerShape(50),
                    color = if (active) PineGreen else WarmWhite,
                    border = BorderStroke(1.dp, if (active) PineGreen else WarmBorder)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) WarmWhite else ForestDeep,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                // OVERVIEW
                0 -> {
                    item {
                        AramKarCard(containerColor = SoftSage, borderColor = SoftSageStrong) {
                            Text("از اینجا ادامه بده", style = MaterialTheme.typography.titleMedium, color = PineGreen)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "آخرین فعالیت: ${historyLogs.firstOrNull()?.title ?: "هنوز ثبت نشده"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ForestDeep
                            )
                            if (project.openIssuesSummary.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "مشکل باز: ${project.openIssuesSummary}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AmberText
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "اقدام بعدی: ${project.currentNextAction}",
                                style = MaterialTheme.typography.titleSmall,
                                color = PineGreen
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onStartFocus(project.name, 60, project.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("شروع تمرکز")
                                }
                                OutlinedButton(
                                    onClick = { showEditNextActionDialog = true },
                                    shape = RoundedCornerShape(14.dp)
                                ) { Text("ویرایش اقدام") }
                            }
                        }
                    }

                    item {
                        AramKarCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("کنترل بودجه زمانی", style = MaterialTheme.typography.titleMedium, color = PineGreen)
                                StatusPill(
                                    text = if (overBudget) "نیازمند بررسی" else "تأییدشده",
                                    backgroundColor = if (overBudget) CoralBg else MintSuccessBg,
                                    contentColor = if (overBudget) CoralText else MintSuccessText
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "بودجه اولیه: ${formatMinutesFa(project.baseBudgetMinutes)}  •  تأییدشده فعلی: ${formatMinutesFa(project.approvedBudgetMinutes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                            Spacer(Modifier.height(8.dp))
                            CalmLinearProgress(
                                progress = progress,
                                color = if (overBudget) CoralText else EmeraldAccent
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("مصرف‌شده: ${formatMinutesFa(project.loggedMinutes)}", style = MaterialTheme.typography.bodySmall, color = ForestDeep)
                                Text("باقی‌مانده: ${formatMinutesFa(remainingMin)}", style = MaterialTheme.typography.bodySmall, color = EmeraldAccent)
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { showBudgetDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("گزارش بودجه و درخواست افزایش با تأیید")
                            }
                        }
                    }

                    item {
                        AramKarCard {
                            SectionHeaderRow(
                                title = "مشخصات و وضعیت پرونده",
                                trailing = {
                                    TextButton(onClick = { showStatusDialog = true }) {
                                        Text("تغییر وضعیت", color = EmeraldAccent)
                                    }
                                }
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("هدف: ${project.goal.ifBlank { "ثبت نشده" }}", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(4.dp))
                            Text("وضعیت فعلی: ${status.labelFa}  •  نسخه: ${project.versionSummary}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            Spacer(Modifier.height(4.dp))
                            Text("فصل هدف: ${JalaliCalendar.quarterLabelFa(project.quarterTag)}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                    }
                }

                // FEATURES (MVP vs V2 preserved)
                1 -> {
                    item {
                        SectionHeaderRow(
                            title = "امکانات نسخه اول (MVP)",
                            subtitle = "محدودیت اصلی پروژه، تعداد امکانات نسخه اول است.",
                            trailing = {
                                Button(
                                    onClick = { showAddFeatureDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("افزودن")
                                }
                            }
                        )
                    }
                    val v1 = features.filter { it.targetVersion == "v1" }
                    val v2 = features.filter { it.targetVersion != "v1" }
                    items(v1, key = { it.id }) { feat ->
                        val st = runCatching { FeatureStatus.valueOf(feat.status) }.getOrDefault(FeatureStatus.REGISTERED)
                        val isDone = st == FeatureStatus.COMPLETED || st == FeatureStatus.TESTED
                        AramKarCard(contentPadding = PaddingValues(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        val next = if (isDone) FeatureStatus.IN_PROGRESS else FeatureStatus.COMPLETED
                                        onUpdateFeature(feat.copy(status = next.name), "تغییر وضعیت قابلیت: ${next.labelFa}")
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = "تغییر وضعیت",
                                        tint = if (isDone) EmeraldAccent else InkSecondary
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(feat.title, style = MaterialTheme.typography.titleSmall, color = PineGreen)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(
                                            text = if (feat.isEssential) "ضروری" else "فرعی",
                                            backgroundColor = if (feat.isEssential) SoftSageStrong else AmberBg,
                                            contentColor = if (feat.isEssential) ForestDeep else AmberText
                                        )
                                        Text("${formatMinutesFa(feat.estimatedMinutes)} • ${st.labelFa}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                    }
                                }
                                IconButton(onClick = { onDeferFeature(feat) }) {
                                    Icon(Icons.Rounded.MoveDown, contentDescription = "انتقال به نسخه بعد", tint = EmeraldAccent)
                                }
                                IconButton(onClick = { featureToDelete = feat }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف قابلیت", tint = CoralText)
                                }
                            }
                        }
                    }
                    item {
                        Spacer(Modifier.height(6.dp))
                        SectionHeaderRow(
                            title = "امکانات نسخه بعد (ذخیره‌شده: ${v2.size.toFa()})",
                            subtitle = "هیچ قابلیتی که به نسخه بعد منتقل می‌شود از بین نمی‌رود."
                        )
                    }
                    items(v2, key = { it.id }) { feat ->
                        AramKarCard(containerColor = WarmWhite.copy(alpha = 0.85f), contentPadding = PaddingValues(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(feat.title, style = MaterialTheme.typography.titleSmall, color = ForestDeep)
                                    if (feat.note.isNotBlank()) {
                                        Text(feat.note, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                    }
                                }
                                TextButton(onClick = {
                                    onUpdateFeature(
                                        feat.copy(targetVersion = "v1", status = FeatureStatus.REGISTERED.name),
                                        "بازگردانی قابلیت به نسخه اول"
                                    )
                                }) {
                                    Text("بازگشت به v1", color = EmeraldAccent)
                                }
                            }
                        }
                    }
                }

                // 12 STAGES
                2 -> {
                    item {
                        SectionHeaderRow(
                            title = "مراحل ساخت پروژه",
                            subtitle = "الگوی ۱۲ مرحله پیش‌فرض قابل تغییر",
                            trailing = {
                                TextButton(onClick = { showAddStageDialog = true }) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text("مرحله جدید")
                                }
                            }
                        )
                    }
                    items(stages, key = { it.id }) { stage ->
                        val st = runCatching { StageStatus.valueOf(stage.status) }.getOrDefault(StageStatus.PENDING)
                        val isDone = st == StageStatus.COMPLETED
                        AramKarCard(contentPadding = PaddingValues(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        val next = when (st) {
                                            StageStatus.PENDING -> StageStatus.IN_PROGRESS
                                            StageStatus.IN_PROGRESS -> StageStatus.COMPLETED
                                            StageStatus.COMPLETED -> StageStatus.PENDING
                                            StageStatus.PAUSED -> StageStatus.IN_PROGRESS
                                        }
                                        val now = System.currentTimeMillis()
                                        onUpdateStage(
                                            stage.copy(
                                                status = next.name,
                                                startedAt = stage.startedAt ?: if (next == StageStatus.IN_PROGRESS) now else null,
                                                endedAt = if (next == StageStatus.COMPLETED) now else null
                                            )
                                        )
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = "تغییر وضعیت مرحله",
                                        tint = if (isDone) EmeraldAccent else PineGreen.copy(alpha = 0.55f)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${stage.orderIndex.toFa()}. ${stage.title}", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                                    if (stage.description.isNotBlank()) {
                                        Text(stage.description, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                    }
                                }
                                StatusPill(
                                    text = st.labelFa,
                                    backgroundColor = when (st) {
                                        StageStatus.COMPLETED -> MintSuccessBg
                                        StageStatus.IN_PROGRESS -> SoftSageStrong
                                        else -> WarmCream
                                    },
                                    contentColor = if (st == StageStatus.COMPLETED) MintSuccessText else ForestDeep
                                )
                            }
                        }
                    }
                }

                // DOCUMENTS & PROMPTS
                3 -> {
                    item {
                        SectionHeaderRow(
                            title = "مستندات و پرامپت‌های هوش مصنوعی",
                            trailing = {
                                Button(
                                    onClick = { showAddDocDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("سند جدید")
                                }
                            }
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = docSearch,
                            onValueChange = { docSearch = it },
                            label = { Text("جست‌وجو در مستندات و پرامپت‌ها") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                    val filteredDocs = if (docSearch.isBlank()) documents else documents.filter {
                        it.title.contains(docSearch, ignoreCase = true) || it.content.contains(docSearch, ignoreCase = true)
                    }
                    items(filteredDocs, key = { it.id }) { doc ->
                        val dt = runCatching { DocumentType.valueOf(doc.docType) }.getOrDefault(DocumentType.PROJECT_DOC)
                        AramKarCard(modifier = Modifier.clickable { editingDoc = doc }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(text = dt.labelFa)
                                Row {
                                    IconButton(onClick = { copyTextToClipboard(context, doc.title, doc.content) }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "کپی متن", tint = PineGreen)
                                    }
                                    IconButton(onClick = { onDeleteDocument(doc) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "حذف مستند", tint = CoralText)
                                    }
                                }
                            }
                            Text(doc.title, style = MaterialTheme.typography.titleSmall, color = PineGreen)
                            Spacer(Modifier.height(4.dp))
                            Text(doc.content, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 4)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "آخرین ویرایش: ${JalaliCalendar.formatEpochDateTimeFa(doc.updatedAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                    }
                }

                // HISTORY LOGBOOK
                4 -> {
                    item {
                        SectionHeaderRow(
                            title = "دفترچه تاریخچه و تصمیم‌ها",
                            trailing = {
                                TextButton(onClick = { showAddHistoryDialog = true }) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text("ثبت یادداشت")
                                }
                            }
                        )
                    }
                    items(historyLogs, key = { it.id }) { entry ->
                        val type = runCatching { HistoryEntryType.valueOf(entry.entryType) }
                            .getOrDefault(HistoryEntryType.ACTIVITY)
                        AramKarCard(contentPadding = PaddingValues(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.History, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    StatusPill(text = type.labelFa)
                                }
                                Text(
                                    JalaliCalendar.formatEpochDateTimeFa(entry.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(entry.title, style = MaterialTheme.typography.titleSmall, color = PineGreen)
                            if (entry.details.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(entry.details, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            }
                            if (entry.oldValue != null && entry.newValue != null) {
                                Spacer(Modifier.height(4.dp))
                                Text("تغییر: ${entry.oldValue.toFa()} ← ${entry.newValue.toFa()}", style = MaterialTheme.typography.labelSmall, color = EmeraldAccent)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBudgetDialog) {
        BudgetApprovalDialog(
            project = project,
            features = features.filter { it.targetVersion == "v1" && !it.isEssential },
            onDismiss = { showBudgetDialog = false },
            onConfirm = { extraHours, reason, toDefer ->
                onApproveBudgetIncrease(project.id, extraHours, reason, toDefer)
                showBudgetDialog = false
            }
        )
    }

    if (showEditNextActionDialog) {
        var nextText by remember { mutableStateOf(project.currentNextAction) }
        var issueText by remember { mutableStateOf(project.openIssuesSummary) }
        AlertDialog(
            onDismissRequest = { showEditNextActionDialog = false },
            containerColor = WarmWhite,
            title = { Text("به‌روزرسانی وضعیت «از اینجا ادامه بده»", color = PineGreen) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nextText, onValueChange = { nextText = it }, label = { Text("اقدام بعدی") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = issueText, onValueChange = { issueText = it }, label = { Text("مشکل یا خطای حل‌نشده (اختیاری)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProject(
                            project.copy(currentNextAction = nextText.trim(), openIssuesSummary = issueText.trim()),
                            HistoryEntryType.NEXT_ACTION to "به‌روزرسانی اقدام بعدی: ${nextText.trim()}"
                        )
                        showEditNextActionDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
                ) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { showEditNextActionDialog = false }) { Text("انصراف") } }
        )
    }

    if (showStatusDialog) {
        AlertDialog(
            onDismissRequest = { showStatusDialog = false },
            containerColor = WarmWhite,
            title = { Text("تغییر وضعیت پروژه", color = PineGreen) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ProjectStatus.entries.forEach { st ->
                        TextButton(
                            onClick = {
                                onUpdateProject(
                                    project.copy(status = st.name),
                                    HistoryEntryType.STATUS_CHANGE to "تغییر وضعیت به: ${st.labelFa}"
                                )
                                showStatusDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = st.labelFa,
                                color = if (st == status) PineGreen else ForestDeep,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showStatusDialog = false }) { Text("بستن") } }
        )
    }

    if (showAddFeatureDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var isEssential by remember { mutableStateOf(true) }
        var targetV1 by remember { mutableStateOf(true) }
        var estMin by remember { mutableStateOf("60") }
        AlertDialog(
            onDismissRequest = { showAddFeatureDialog = false },
            containerColor = WarmWhite,
            title = { Text("افزودن قابلیت جدید", color = PineGreen) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان قابلیت *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("توضیحات") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = estMin, onValueChange = { estMin = it.filter(Char::isDigit) }, label = { Text("زمان تخمینی (دقیقه)") }, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isEssential, onCheckedChange = { isEssential = it })
                        Text("قابلیت ضروری نسخه اول")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = targetV1, onClick = { targetV1 = true }, label = { Text("نسخه اول (MVP)") })
                        FilterChip(selected = !targetV1, onClick = { targetV1 = false }, label = { Text("نسخه بعد") })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddFeature(project.id, title, desc, isEssential, if (targetV1) "v1" else "v2_later", estMin.toIntOrNull() ?: 60, "")
                        showAddFeatureDialog = false
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
                ) { Text("ثبت قابلیت") }
            },
            dismissButton = { TextButton(onClick = { showAddFeatureDialog = false }) { Text("انصراف") } }
        )
    }

    if (showAddStageDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddStageDialog = false },
            containerColor = WarmWhite,
            title = { Text("افزودن مرحله اختصاصی", color = PineGreen) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان مرحله") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("توضیحات") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddCustomStage(project.id, title, desc, stages.size + 1)
                        showAddStageDialog = false
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
                ) { Text("افزودن") }
            },
            dismissButton = { TextButton(onClick = { showAddStageDialog = false }) { Text("انصراف") } }
        )
    }

    if (showAddDocDialog || editingDoc != null) {
        DocumentEditorDialog(
            existing = editingDoc,
            defaultType = DocumentType.PROJECT_DOC,
            onDismiss = {
                showAddDocDialog = false
                editingDoc = null
            },
            onSave = { title, content, type ->
                val ed = editingDoc
                if (ed == null) {
                    onAddDocument(title, content, type, project.id)
                } else {
                    onUpdateDocument(ed.copy(title = title, content = content, docType = type.name))
                }
                showAddDocDialog = false
                editingDoc = null
            }
        )
    }

    if (showAddHistoryDialog) {
        var title by remember { mutableStateOf("") }
        var details by remember { mutableStateOf("") }
        var type by remember { mutableStateOf(HistoryEntryType.DECISION) }
        AlertDialog(
            onDismissRequest = { showAddHistoryDialog = false },
            containerColor = WarmWhite,
            title = { Text("ثبت در دفترچه تاریخچه", color = PineGreen) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            HistoryEntryType.DECISION,
                            HistoryEntryType.BUG,
                            HistoryEntryType.TRIED_SOLUTION,
                            HistoryEntryType.PROMPT_USED,
                            HistoryEntryType.APK_STATUS
                        ).forEach { ht ->
                            FilterChip(selected = type == ht, onClick = { type = ht }, label = { Text(ht.labelFa) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("شرح کامل") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddHistory(project.id, type, title, details)
                        showAddHistoryDialog = false
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
                ) { Text("ثبت") }
            },
            dismissButton = { TextButton(onClick = { showAddHistoryDialog = false }) { Text("انصراف") } }
        )
    }

    featureToDelete?.let { feat ->
        AlertDialog(
            onDismissRequest = { featureToDelete = null },
            containerColor = WarmWhite,
            title = { Text("تأیید حذف قابلیت", color = CoralText) },
            text = {
                Text(
                    if (feat.isEssential) "این قابلیت ضروری است! پیشنهاد می‌شود به‌جای حذف، آن را به نسخه بعد منتقل کنی. مطمئنی می‌خواهی حذف شود؟"
                    else "آیا از حذف «${feat.title}» مطمئن هستی؟"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteFeatureApproved(feat)
                        featureToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralText)
                ) { Text("حذف با تأیید") }
            },
            dismissButton = {
                TextButton(onClick = {
                    onDeferFeature(feat)
                    featureToDelete = null
                }) { Text("انتقال به نسخه بعد", color = PineGreen) }
            }
        )
    }
}

@Composable
private fun BudgetApprovalDialog(
    project: ProjectEntity,
    features: List<ProjectFeatureEntity>,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, List<ProjectFeatureEntity>) -> Unit
) {
    var extraHours by remember { mutableStateOf("5") }
    var reason by remember { mutableStateOf("") }
    val selectedToDefer = remember { mutableStateListOf<ProjectFeatureEntity>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmWhite,
        title = { Text("بررسی بودجه زمانی پروژه", color = PineGreen) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "بودجه اولیه: ${formatMinutesFa(project.baseBudgetMinutes)}\nتأییدشده فعلی: ${formatMinutesFa(project.approvedBudgetMinutes)}\nزمان مصرف‌شده: ${formatMinutesFa(project.loggedMinutes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForestDeep
                )
                Text(
                    "قانون قطعی: برنامه هرگز به‌صورت خودکار زمان را افزایش نمی‌دهد. فقط با تأیید صریح تو و ثبت دلیل این تغییر اعمال می‌شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AmberText
                )
                if (features.isNotEmpty()) {
                    Text("پیشنهاد انتقال قابلیت‌های فرعی به نسخه بعد:", style = MaterialTheme.typography.labelLarge, color = PineGreen)
                    features.forEach { f ->
                        val checked = selectedToDefer.contains(f)
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                if (checked) selectedToDefer.remove(f) else selectedToDefer.add(f)
                            },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = checked, onCheckedChange = {
                                if (it) selectedToDefer.add(f) else selectedToDefer.remove(f)
                            })
                            Text("${f.title} (${formatMinutesFa(f.estimatedMinutes)})", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                OutlinedTextField(
                    value = extraHours,
                    onValueChange = { extraHours = it.filter(Char::isDigit) },
                    label = { Text("زمان اضافه موردنیاز (ساعت)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("دلیل تغییر بودجه (در تاریخچه ثبت می‌شود)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(extraHours.toIntOrNull() ?: 0, reason, selectedToDefer.toList()) },
                colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
            ) { Text("تأیید و ثبت") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
fun DocumentEditorDialog(
    existing: DocumentEntity?,
    defaultType: DocumentType,
    onDismiss: () -> Unit,
    onSave: (String, String, DocumentType) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var content by remember { mutableStateOf(existing?.content ?: "") }
    var docType by remember {
        mutableStateOf(
            existing?.docType?.let { runCatching { DocumentType.valueOf(it) }.getOrNull() } ?: defaultType
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmWhite,
        title = { Text(if (existing == null) "افزودن مستند یا پرامپت" else "ویرایش مستند", color = PineGreen) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DocumentType.entries.forEach { dt ->
                        FilterChip(
                            selected = docType == dt,
                            onClick = { docType = dt },
                            label = { Text(dt.labelFa, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SoftSageStrong)
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان سند") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        val pasted = readClipboardText(context)
                        if (pasted.isNotBlank()) {
                            content = if (content.isBlank()) pasted else "$content\n\n$pasted"
                        }
                    }) {
                        Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("جای‌گذاری", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(onClick = { copyTextToClipboard(context, title, content) }) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("کپی متن", style = MaterialTheme.typography.labelSmall)
                    }
                }
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("متن بلند (خروجی هوش مصنوعی، طراحی یا یادداشت)") },
                    minLines = 6,
                    maxLines = 14,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title.ifBlank { "مستند بدون عنوان" }, content, docType) },
                colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
            ) { Text("ذخیره امن") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

fun copyTextToClipboard(context: Context, label: String, text: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cb.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun readClipboardText(context: Context): String {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return ""
    return cb.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
}

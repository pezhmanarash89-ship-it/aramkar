package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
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
import com.example.core.util.toFa
import com.example.data.local.DocumentEntity
import com.example.data.local.IdeaEntity
import com.example.data.model.DocumentType
import com.example.data.model.IdeaStage
import com.example.data.model.ProjectDifficulty
import com.example.data.model.ProjectPurpose
import com.example.ui.IdeaDetailUiState
import com.example.ui.MainUiState
import com.example.ui.components.AramKarCard
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.StatusPill
import com.example.ui.theme.CoralText
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MintSuccessBg
import com.example.ui.theme.MintSuccessText
import com.example.ui.theme.PineGreen
import com.example.ui.theme.SoftSage
import com.example.ui.theme.SoftSageStrong
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmWhite

@Composable
fun IdeasBankScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onOpenIdea: (Long) -> Unit,
    onQuickAddIdea: (String, String, String, String) -> Unit
) {
    BackHandler(onBack = onBack)

    var showQuickAdd by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedStage by remember { mutableStateOf<IdeaStage?>(null) }

    val filteredIdeas = remember(state.ideas, state.documents, searchQuery, selectedStage) {
        state.ideas.filter { idea ->
            val stageOk = selectedStage == null || idea.stage == selectedStage?.name
            val q = searchQuery.trim()
            val textOk = q.isBlank() ||
                idea.title.contains(q, ignoreCase = true) ||
                idea.summary.contains(q, ignoreCase = true) ||
                state.documents.any { it.ideaId == idea.id && (it.title.contains(q, ignoreCase = true) || it.content.contains(q, ignoreCase = true)) }
            stageOk && textOk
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
            Text(
                text = "ایده‌های من",
                style = MaterialTheme.typography.headlineMedium,
                color = PineGreen,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { showSearch = !showSearch }) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = "جست‌وجو در ایده‌ها", tint = PineGreen)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Prominent dark green pill CTA matching Mind Map
            item {
                Button(
                    onClick = { showQuickAdd = true },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("ideas_quick_save")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("ثبت ایده", style = MaterialTheme.typography.titleSmall)
                }
            }

            if (showSearch) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("جست‌وجو در ایده‌ها و مستندات...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("ideas_quick_input")
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedStage == null,
                        onClick = { selectedStage = null },
                        label = { Text("همه (${state.ideas.size.toFa()})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PineGreen,
                            selectedLabelColor = WarmWhite
                        )
                    )
                    IdeaStage.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStage == st,
                            onClick = { selectedStage = st },
                            label = { Text(st.labelFa, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoftSageStrong,
                                selectedLabelColor = ForestDeep
                            )
                        )
                    }
                }
            }

            if (filteredIdeas.isEmpty()) {
                item {
                    CalmEmptyState(
                        title = "ایده‌ای پیدا نشد",
                        description = "هر ایده تازه‌ای به ذهنت رسید با دکمه «ثبت ایده» ذخیره کن تا هیچ‌وقت گم نشود.",
                        icon = { Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = PineGreen) }
                    )
                }
            } else {
                items(filteredIdeas, key = { it.id }) { idea ->
                    val st = runCatching { IdeaStage.valueOf(idea.stage) }.getOrDefault(IdeaStage.RAW)
                    val docCount = state.documents.count { it.ideaId == idea.id }
                    val badgeBg = when (st) {
                        IdeaStage.READY_FOR_PROJECT, IdeaStage.CONVERTED -> MintSuccessBg
                        IdeaStage.REVIEWING, IdeaStage.REFINING -> SoftSage
                        else -> WarmCream
                    }
                    val badgeText = when (st) {
                        IdeaStage.READY_FOR_PROJECT, IdeaStage.CONVERTED -> MintSuccessText
                        else -> ForestDeep
                    }
                    AramKarCard(
                        modifier = Modifier.clickable { onOpenIdea(idea.id) },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (st == IdeaStage.READY_FOR_PROJECT) MintSuccessBg.copy(alpha = 0.7f) else SoftSage
                            ) {
                                Box(
                                    modifier = Modifier.size(46.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        tint = PineGreen,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    idea.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PineGreen,
                                    maxLines = 1
                                )
                                if (idea.summary.isNotBlank()) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        idea.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary,
                                        maxLines = 1
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    StatusPill(
                                        text = st.labelFa,
                                        backgroundColor = badgeBg,
                                        contentColor = badgeText
                                    )
                                    Text(
                                        "${docCount.toFa()} سند • ${JalaliCalendar.formatEpochDateFa(idea.updatedAt)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuickAdd) {
        QuickIdeaDialog(
            onDismiss = { showQuickAdd = false },
            onSave = { t, s, c, n -> onQuickAddIdea(t, s, c, n) }
        )
    }
}

@Composable
fun IdeaDetailScreen(
    uiState: IdeaDetailUiState,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onUpdateIdea: (IdeaEntity) -> Unit,
    onDeleteIdea: (IdeaEntity) -> Unit,
    onAddDocument: (String, String, DocumentType, Long) -> Unit,
    onUpdateDocument: (DocumentEntity) -> Unit,
    onDeleteDocument: (DocumentEntity) -> Unit,
    onConvertToProject: (Long, ProjectDifficulty, ProjectPurpose, String, String, Boolean) -> Unit,
    onOpenConvertedProject: (Long) -> Unit
) {
    BackHandler(onBack = onBack)

    when (uiState) {
        IdeaDetailUiState.Loading -> {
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
                    Text("پرونده ایده", style = MaterialTheme.typography.titleMedium, color = PineGreen)
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("idea_detail_loading"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = PineGreen,
                            trackColor = SoftSageStrong,
                            strokeWidth = 3.dp
                        )
                        Spacer(Modifier.height(14.dp))
                        Text("در حال بارگذاری پرونده ایده...", color = InkSecondary)
                    }
                }
            }
            return
        }

        is IdeaDetailUiState.Error -> {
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
                    Text("پرونده ایده", style = MaterialTheme.typography.titleMedium, color = PineGreen)
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .testTag("idea_detail_error"),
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
                                text = "امکان نمایش پرونده ایده وجود ندارد",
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
                                    modifier = Modifier.testTag("idea_detail_retry_button")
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

        is IdeaDetailUiState.Success -> Unit
    }

    val idea = uiState.idea
    val documents = uiState.documents

    val context = LocalContext.current
    var showAddDoc by remember(idea.id) { mutableStateOf(false) }
    var editingDoc by remember(idea.id) { mutableStateOf<DocumentEntity?>(null) }
    var showConvertDialog by remember(idea.id) { mutableStateOf(false) }
    var showDeleteDialog by remember(idea.id) { mutableStateOf(false) }
    var docSearch by remember(idea.id) { mutableStateOf("") }
    var summary by remember(idea.id) { mutableStateOf(idea.summary) }
    var category by remember(idea.id) { mutableStateOf(idea.category) }
    var note by remember(idea.id) { mutableStateOf(idea.note) }
    val currentStage = runCatching { IdeaStage.valueOf(idea.stage) }.getOrDefault(IdeaStage.RAW)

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
            Column(modifier = Modifier.weight(1f)) {
                Text(idea.title, style = MaterialTheme.typography.titleLarge, color = PineGreen, maxLines = 1)
                Text("ثبت شده در ${JalaliCalendar.formatEpochDateFa(idea.createdAt)}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(Icons.Rounded.Delete, contentDescription = "حذف ایده", tint = CoralText)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AramKarCard(containerColor = SoftSage, borderColor = SoftSageStrong) {
                    Text("مرحله ایده:", style = MaterialTheme.typography.labelLarge, color = PineGreen)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IdeaStage.entries.forEach { st ->
                            FilterChip(
                                selected = currentStage == st,
                                onClick = { onUpdateIdea(idea.copy(stage = st.name)) },
                                label = { Text(st.labelFa, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PineGreen, selectedLabelColor = WarmWhite)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (idea.convertedProjectId != null) {
                        Button(
                            onClick = { onOpenConvertedProject(idea.convertedProjectId) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("این ایده به پروژه تبدیل شده • مشاهده پروژه")
                        }
                    } else {
                        Button(
                            onClick = { showConvertDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("convert_idea_to_project_button")
                        ) {
                            Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تبدیل به پروژه (با حفظ کامل اسناد)")
                        }
                    }
                }
            }

            item {
                AramKarCard {
                    Text("مشخصات کوتاه ایده", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("توضیح کوتاه") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("دسته‌بندی") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("یادداشت") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { onUpdateIdea(idea.copy(summary = summary, category = category, note = note)) },
                        modifier = Modifier.align(Alignment.End)
                    ) { Text("ذخیره تغییرات") }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("مستندات ایده (${documents.size.toFa()})", style = MaterialTheme.typography.titleMedium, color = PineGreen)
                    Button(
                        onClick = { showAddDoc = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("سند جدید")
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = docSearch,
                    onValueChange = { docSearch = it },
                    label = { Text("جست‌وجو در متن مستندات") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            val filteredDocs = if (docSearch.isBlank()) documents else documents.filter {
                it.title.contains(docSearch, ignoreCase = true) || it.content.contains(docSearch, ignoreCase = true)
            }
            items(filteredDocs, key = { it.id }) { doc ->
                val dt = runCatching { DocumentType.valueOf(doc.docType) }.getOrDefault(DocumentType.IDEA_DOC)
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
                    Text(doc.content, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 5)
                    Spacer(Modifier.height(4.dp))
                    Text("آخرین ویرایش: ${JalaliCalendar.formatEpochDateTimeFa(doc.updatedAt)}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                }
            }
        }
    }

    if (showAddDoc || editingDoc != null) {
        DocumentEditorDialog(
            existing = editingDoc,
            defaultType = DocumentType.IDEA_DOC,
            onDismiss = {
                showAddDoc = false
                editingDoc = null
            },
            onSave = { title, content, type ->
                val ed = editingDoc
                if (ed == null) {
                    onAddDocument(title, content, type, idea.id)
                } else {
                    onUpdateDocument(ed.copy(title = title, content = content, docType = type.name))
                }
                showAddDoc = false
                editingDoc = null
            }
        )
    }

    if (showConvertDialog) {
        var difficulty by remember { mutableStateOf(ProjectDifficulty.EASY) }
        var purpose by remember { mutableStateOf(ProjectPurpose.PERSONAL) }
        var goal by remember { mutableStateOf(idea.summary) }
        var quarter by remember { mutableStateOf(JalaliCalendar.defaultAnnualQuarters.first()) }
        var makeActive by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showConvertDialog = false },
            containerColor = WarmWhite,
            title = { Text("تبدیل «${idea.title}» به پروژه", color = PineGreen) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "تمام ${documents.size.toFa()} مستند، یادداشت و تاریخچه این ایده بدون حذف یا کپی ناقص به پروژه جدید منتقل می‌شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldAccent
                    )
                    DifficultySelectorSection(selected = difficulty, onSelect = { difficulty = it })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProjectPurpose.entries.forEach { p ->
                            FilterChip(selected = purpose == p, onClick = { purpose = p }, label = { Text(p.labelFa) })
                        }
                    }
                    OutlinedTextField(value = goal, onValueChange = { goal = it }, label = { Text("هدف ساخت") }, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { makeActive = !makeActive }) {
                        Checkbox(checked = makeActive, onCheckedChange = { makeActive = it })
                        Text("همین حالا پروژه فعال شود", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onConvertToProject(idea.id, difficulty, purpose, goal, quarter, makeActive)
                        showConvertDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
                ) { Text("تبدیل امن به پروژه") }
            },
            dismissButton = { TextButton(onClick = { showConvertDialog = false }) { Text("انصراف") } }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = WarmWhite,
            title = { Text("حذف ایده", color = CoralText) },
            text = { Text("آیا از حذف ایده «${idea.title}» مطمئن هستی؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteIdea(idea)
                        showDeleteDialog = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralText)
                ) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("انصراف") } }
        )
    }
}

@Composable
fun QuickIdeaDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmWhite,
        title = { Text("ثبت ایده جدید", color = PineGreen) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("می‌توانی فعلاً فقط نام ایده را ثبت کنی و بعداً مستنداتش را کامل کنی.", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("نام ایده *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("توضیح کوتاه (اختیاری)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("دسته‌بندی (اختیاری)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(title, summary, category, "")
                    onDismiss()
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
            ) { Text("ذخیره ایده") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

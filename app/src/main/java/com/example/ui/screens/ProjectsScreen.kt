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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.util.JalaliCalendar
import com.example.core.util.formatMinutesFa
import com.example.core.util.toFa
import com.example.data.local.ProjectEntity
import com.example.data.model.ProjectDifficulty
import com.example.data.model.ProjectPurpose
import com.example.data.model.ProjectStatus
import com.example.ui.MainUiState
import com.example.ui.components.AramKarCard
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.CalmLinearProgress
import com.example.ui.components.ForestHillsBackdrop
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusPill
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
fun ProjectsScreen(
    state: MainUiState,
    onOpenProject: (Long) -> Unit,
    onSwitchActiveProject: (Long) -> Unit,
    onCreateProject: (
        name: String,
        desc: String,
        goal: String,
        purpose: ProjectPurpose,
        difficulty: ProjectDifficulty,
        quarterTag: String,
        makeActive: Boolean,
        nextAction: String
    ) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var showNewDialog by remember { mutableStateOf(false) }
    var confirmSwitchTarget by remember { mutableStateOf<ProjectEntity?>(null) }

    val filteredProjects = remember(state.projects, searchQuery) {
        if (searchQuery.isBlank()) state.projects
        else state.projects.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true) ||
                it.currentNextAction.contains(searchQuery, ignoreCase = true)
        }
    }
    val activeProject = filteredProjects.firstOrNull { it.isActive }
    val queuedProjects = filteredProjects.filter { !it.isActive }
    val completedCount = state.projects.count {
        it.status == ProjectStatus.COMPLETED.name || it.status == ProjectStatus.PUBLISHED.name
    }
    val weeklyHours = state.settings.weeklyProjectMinutes.sum() / 60

    Box(modifier = Modifier.fillMaxSize().background(WarmCream)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth().height(126.dp)) {
                    ForestHillsBackdrop(modifier = Modifier.fillMaxSize(), topCanopy = false)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "پروژه‌ها",
                                style = MaterialTheme.typography.headlineMedium,
                                color = PineGreen
                            )
                            IconButton(
                                onClick = { showSearch = !showSearch },
                                modifier = Modifier.testTag("projects_search_toggle")
                            ) {
                                Icon(
                                    imageVector = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                                    contentDescription = "جست‌وجو در پروژه‌ها",
                                    tint = PineGreen
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = WarmWhite.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, WarmBorder)
                        ) {
                            Text(
                                text = "هدف سالانه: ${completedCount.toFa()} از ۲۰ اپلیکیشن  •  برنامه هفتگی: ${weeklyHours.toFa()} ساعت",
                                style = MaterialTheme.typography.labelMedium,
                                color = ForestDeep,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            if (showSearch) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("جست‌وجو بر اساس نام یا اقدام بعدی") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            if (activeProject != null) {
                item {
                    val diff = runCatching { ProjectDifficulty.valueOf(activeProject.difficulty) }
                        .getOrDefault(ProjectDifficulty.MEDIUM)
                    val progress = if (activeProject.approvedBudgetMinutes > 0) {
                        activeProject.loggedMinutes.toFloat() / activeProject.approvedBudgetMinutes
                    } else 0f

                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        AramKarCard(
                            modifier = Modifier
                                .clickable { onOpenProject(activeProject.id) }
                                .testTag("active_project_card"),
                            containerColor = SoftSage,
                            borderColor = PineGreen.copy(alpha = 0.25f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(
                                    text = "پروژه فعال",
                                    backgroundColor = PineGreen,
                                    contentColor = WarmWhite
                                )
                                StatusPill(
                                    text = "${diff.labelFa} • ${formatMinutesFa(activeProject.approvedBudgetMinutes)}",
                                    backgroundColor = WarmWhite,
                                    contentColor = ForestDeep
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = activeProject.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = PineGreen
                            )
                            if (activeProject.description.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = activeProject.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary,
                                    maxLines = 2
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "مصرف‌شده: ${formatMinutesFa(activeProject.loggedMinutes)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestDeep
                                )
                                Text(
                                    text = "باقی‌مانده: ${formatMinutesFa((activeProject.approvedBudgetMinutes - activeProject.loggedMinutes).coerceAtLeast(0))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldAccent
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            CalmLinearProgress(progress = progress)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "قدم بعدی: ${activeProject.currentNextAction}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ForestDeep
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { onOpenProject(activeProject.id) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("باز کردن پرونده و ادامه پروژه")
                            }
                        }
                    }
                }
            }

            item {
                SectionHeaderRow(
                    title = "پروژه‌های در صف (${queuedProjects.size.toFa()})",
                    subtitle = "در هر زمان فقط یک پروژه اصلی فعال است تا آرامش حفظ شود.",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            if (queuedProjects.isEmpty()) {
                item {
                    CalmEmptyState(
                        title = "پروژه دیگری در صف نیست",
                        description = "هر وقت آماده بودی می‌توانی پروژه جدید بسازی یا یک ایده را به پروژه تبدیل کنی.",
                        icon = { Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = PineGreen) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                items(queuedProjects, key = { it.id }) { project ->
                    val diff = runCatching { ProjectDifficulty.valueOf(project.difficulty) }
                        .getOrDefault(ProjectDifficulty.MEDIUM)
                    val st = runCatching { ProjectStatus.valueOf(project.status) }
                        .getOrDefault(ProjectStatus.READY)
                    val progress = if (project.approvedBudgetMinutes > 0) {
                        project.loggedMinutes.toFloat() / project.approvedBudgetMinutes
                    } else 0f

                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                        AramKarCard(
                            modifier = Modifier.clickable { onOpenProject(project.id) },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = project.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PineGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill(
                                    text = st.labelFa,
                                    backgroundColor = if (st == ProjectStatus.COMPLETED || st == ProjectStatus.PUBLISHED) MintSuccessBg else SoftSage,
                                    contentColor = if (st == ProjectStatus.COMPLETED || st == ProjectStatus.PUBLISHED) MintSuccessText else ForestDeep
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${diff.labelFa} • ${formatMinutesFa(project.approvedBudgetMinutes)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                                Text(
                                    text = JalaliCalendar.quarterLabelFa(project.quarterTag),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            CalmLinearProgress(progress = progress, height = 6.dp)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "قدم بعدی: ${project.currentNextAction.ifBlank { "مشخص نشده" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { confirmSwitchTarget = project }) {
                                    Text("فعال‌سازی", color = EmeraldAccent, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showNewDialog = true },
            containerColor = PineGreen,
            contentColor = WarmWhite,
            shape = RoundedCornerShape(18.dp),
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = { Text("پروژه جدید") },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .testTag("new_project_fab")
        )
    }

    if (showNewDialog) {
        NewProjectDialog(
            onDismiss = { showNewDialog = false },
            onConfirm = { name, desc, goal, purpose, difficulty, quarter, makeActive, nextAction ->
                onCreateProject(name, desc, goal, purpose, difficulty, quarter, makeActive, nextAction)
                showNewDialog = false
            }
        )
    }

    confirmSwitchTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmSwitchTarget = null },
            containerColor = WarmWhite,
            title = { Text("تغییر پروژه فعال", color = PineGreen) },
            text = {
                Text(
                    "آیا می‌خواهی «${target.name}» پروژه فعال شود؟ پروژه فعلی متوقف می‌شود، اما تمام اسناد، امکانات، تاریخچه و اقدام بعدی آن کاملاً حفظ خواهد شد."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSwitchActiveProject(target.id)
                        confirmSwitchTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
                ) { Text("تأیید و فعال‌سازی") }
            },
            dismissButton = {
                TextButton(onClick = { confirmSwitchTarget = null }) { Text("انصراف") }
            }
        )
    }
}

@Composable
fun DifficultySelectorSection(
    selected: ProjectDifficulty,
    onSelect: (ProjectDifficulty) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "سطح دشواری و بودجه پایه (قانون ثابت):",
            style = MaterialTheme.typography.titleSmall,
            color = PineGreen
        )
        ProjectDifficulty.entries.forEach { diff ->
            val isSelected = selected == diff
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(diff) },
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) SoftSage else WarmWhite,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) PineGreen else WarmBorder
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${diff.labelFa} — ${diff.baseHours.toFa()} ساعت",
                                style = MaterialTheme.typography.titleSmall,
                                color = PineGreen
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = diff.scopeHintFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    if (isSelected) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "انتخاب‌شده", tint = PineGreen)
                    }
                }
            }
        }
    }
}

@Composable
private fun NewProjectDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, ProjectPurpose, ProjectDifficulty, String, Boolean, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("") }
    var nextAction by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf(ProjectPurpose.PERSONAL) }
    var difficulty by remember { mutableStateOf(ProjectDifficulty.EASY) }
    var quarter by remember { mutableStateOf(JalaliCalendar.defaultAnnualQuarters.first()) }
    var makeActive by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmWhite,
        title = { Text("ثبت پروژه جدید", color = PineGreen) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام پروژه *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("توضیح کوتاه") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = goal,
                    onValueChange = { goal = it },
                    label = { Text("هدف ساخت") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProjectPurpose.entries.forEach { p ->
                        FilterChip(
                            selected = purpose == p,
                            onClick = { purpose = p },
                            label = { Text(p.labelFa) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SoftSageStrong)
                        )
                    }
                }
                DifficultySelectorSection(selected = difficulty, onSelect = { difficulty = it })
                Text("فصل هدف:", style = MaterialTheme.typography.labelLarge, color = PineGreen)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    JalaliCalendar.defaultAnnualQuarters.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { q ->
                                FilterChip(
                                    selected = quarter == q,
                                    onClick = { quarter = q },
                                    label = { Text(JalaliCalendar.quarterLabelFa(q), style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SoftSageStrong),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = nextAction,
                    onValueChange = { nextAction = it },
                    label = { Text("اقدام بعدی اولیه") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { makeActive = !makeActive }
                ) {
                    Checkbox(checked = makeActive, onCheckedChange = { makeActive = it })
                    Text("به‌عنوان پروژه فعال انتخاب شود", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name, desc, goal, purpose, difficulty, quarter, makeActive, nextAction)
                    }
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PineGreen)
            ) { Text("ساخت پرونده پروژه") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}

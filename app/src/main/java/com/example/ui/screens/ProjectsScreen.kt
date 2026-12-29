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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.util.JalaliCalendar
import com.example.core.util.formatMinutesFa
import com.example.core.util.toFa
import com.example.data.local.ProjectEntity
import com.example.data.model.ProjectDifficulty
import com.example.data.model.ProjectStatus
import com.example.ui.MainUiState
import com.example.ui.components.AramKarCard
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.CalmLinearProgress
import com.example.ui.components.StatusPill
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MintSuccessBg
import com.example.ui.theme.MintSuccessText
import com.example.ui.theme.PineGreen
import com.example.ui.theme.SkyBg
import com.example.ui.theme.SkyText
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
    onOpenNewProject: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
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
    val activeCount = state.projects.count { it.isActive }
    val completedCount = state.projects.count {
        it.status == ProjectStatus.COMPLETED.name || it.status == ProjectStatus.PUBLISHED.name
    }
    val queuedCount = (state.projects.size - activeCount - completedCount).coerceAtLeast(0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header matching Mind Map: «پروژه‌های من» + search icon
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "پروژه‌های من",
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
        }

        // Top prominent pill CTA «+ افزودن پروژه»
        item {
            Button(
                onClick = onOpenNewProject,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier.fillMaxWidth().testTag("new_project_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("افزودن پروژه", style = MaterialTheme.typography.titleSmall)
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
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 3 compact KPI stat cards matching Mind Map
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProjectKpiCard(
                    value = activeCount.toFa(),
                    label = "پروژه فعال",
                    modifier = Modifier.weight(1f)
                )
                ProjectKpiCard(
                    value = queuedCount.toFa(),
                    label = "در صف • ۵۹۵س",
                    modifier = Modifier.weight(1f)
                )
                ProjectKpiCard(
                    value = completedCount.toFa(),
                    label = "تکمیل‌شده",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Highlighted Active Project Card matching Mind Map
        if (activeProject != null) {
            item {
                val diff = runCatching { ProjectDifficulty.valueOf(activeProject.difficulty) }
                    .getOrDefault(ProjectDifficulty.MEDIUM)
                val status = runCatching { ProjectStatus.valueOf(activeProject.status) }
                    .getOrDefault(ProjectStatus.IN_PROGRESS)
                val progress = if (activeProject.approvedBudgetMinutes > 0) {
                    (activeProject.loggedMinutes.toFloat() / activeProject.approvedBudgetMinutes).coerceIn(0f, 1f)
                } else 0f

                AramKarCard(
                    modifier = Modifier
                        .clickable { onOpenProject(activeProject.id) }
                        .testTag("active_project_card"),
                    containerColor = SoftSage,
                    borderColor = PineGreen.copy(alpha = 0.25f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(WarmWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Eco,
                                contentDescription = null,
                                tint = PineGreen,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = activeProject.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PineGreen
                                )
                                StatusPill(
                                    text = "پروژه فعال",
                                    backgroundColor = PineGreen,
                                    contentColor = WarmWhite
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${status.labelFa} • ${diff.labelFa}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ForestDeep
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    CalmLinearProgress(progress = progress, height = 8.dp)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${formatMinutesFa(activeProject.loggedMinutes)} از ${formatMinutesFa(activeProject.approvedBudgetMinutes)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ForestDeep
                        )
                        Text(
                            text = "${(progress * 100).toInt().toFa()}٪",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = PineGreen
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "قدم بعدی: ${activeProject.currentNextAction}",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldAccent
                    )
                }
            }
        }

        if (queuedProjects.isEmpty()) {
            item {
                CalmEmptyState(
                    title = "پروژه دیگری در صف نیست",
                    description = "با دکمه «افزودن پروژه» یا تبدیل یک ایده می‌توانی پروژه‌های بعدی‌ات را آماده کنی.",
                    icon = { Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = PineGreen) }
                )
            }
        } else {
            items(queuedProjects, key = { it.id }) { project ->
                val diff = runCatching { ProjectDifficulty.valueOf(project.difficulty) }
                    .getOrDefault(ProjectDifficulty.MEDIUM)
                val st = runCatching { ProjectStatus.valueOf(project.status) }
                    .getOrDefault(ProjectStatus.READY)
                val icon = when {
                    project.name.contains("مالی") || project.name.contains("هزینه") -> Icons.Rounded.BarChart
                    project.name.contains("شطرنج") -> Icons.Rounded.Extension
                    else -> Icons.Rounded.FolderOpen
                }
                val iconBg = when {
                    project.name.contains("مالی") || project.name.contains("هزینه") -> SkyBg
                    else -> WarmCream
                }
                val iconTint = when {
                    project.name.contains("مالی") || project.name.contains("هزینه") -> SkyText
                    else -> PineGreen
                }

                AramKarCard(
                    modifier = Modifier.clickable { onOpenProject(project.id) },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(iconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = project.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = PineGreen,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${st.labelFa} • ${diff.labelFa} (${diff.baseHours.toFa()}س) • ${JalaliCalendar.quarterLabelFa(project.quarterTag)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                maxLines = 1
                            )
                        }
                        if (st == ProjectStatus.COMPLETED || st == ProjectStatus.PUBLISHED) {
                            StatusPill(text = "تکمیل", backgroundColor = MintSuccessBg, contentColor = MintSuccessText)
                        } else {
                            TextButton(onClick = { confirmSwitchTarget = project }) {
                                Text("فعال‌سازی", color = EmeraldAccent, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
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
private fun ProjectKpiCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = WarmWhite,
        border = BorderStroke(1.dp, WarmBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = PineGreen
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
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
                        Text(
                            text = "${diff.labelFa} — ${diff.baseHours.toFa()} ساعت",
                            style = MaterialTheme.typography.titleSmall,
                            color = PineGreen
                        )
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

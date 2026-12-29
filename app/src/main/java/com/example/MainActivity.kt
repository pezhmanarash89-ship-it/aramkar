package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.HabitLogStatus
import com.example.data.model.TaskStatus
import com.example.ui.AramKarViewModel
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.FocusModeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IdeaDetailScreen
import com.example.ui.screens.IdeasBankScreen
import com.example.ui.screens.MindInboxScreen
import com.example.ui.screens.NewProjectScreen
import com.example.ui.screens.ProjectDetailScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.QuickIdeaDialog
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.RoutinesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AramKarTheme
import com.example.ui.theme.PineGreen
import com.example.ui.theme.PineGreenLight
import com.example.ui.theme.SoftSage
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmWhite

private object Routes {
    const val HOME = "home"
    const val PROJECTS = "projects"
    const val NEW_PROJECT = "new_project"
    const val PROJECT_DETAIL = "project/{id}"
    const val CALENDAR = "calendar"
    const val ROUTINES = "routines"
    const val IDEAS = "ideas"
    const val IDEA_DETAIL = "idea/{id}"
    const val MIND_INBOX = "mind_inbox"
    const val FOCUS = "focus"
    const val REPORTS = "reports"
    const val SETTINGS = "settings"

    fun projectDetail(id: Long) = "project/$id"
    fun ideaDetail(id: Long) = "idea/$id"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AramKarTheme {
                AramKarApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AramKarApp(vm: AramKarViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showMoreSheet by remember { mutableStateOf(false) }
    var showQuickIdeaDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route
    val showBottomBar = currentRoute in listOf(
        Routes.HOME, Routes.PROJECTS, Routes.CALENDAR, Routes.ROUTINES
    )

    Scaffold(
        modifier = Modifier.fillMaxSize().background(WarmCream),
        containerColor = WarmCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                AramKarBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Routes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenMore = { showMoreSheet = true }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        state = uiState,
                        tickerEpochMsFlow = vm.tickerEpochMs,
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onOpenIdeas = { navController.navigate(Routes.IDEAS) },
                        onOpenQuickIdeaDialog = { showQuickIdeaDialog = true },
                        onOpenMindInbox = { navController.navigate(Routes.MIND_INBOX) },
                        onOpenProject = { id ->
                            navController.navigate(Routes.projectDetail(id)) {
                                launchSingleTop = true
                            }
                        },
                        onOpenFocus = {
                            navController.navigate(Routes.FOCUS) {
                                launchSingleTop = true
                            }
                        },
                        onStartPriorityWork = { title, plannedMin, projId, taskId ->
                            vm.startFocusSession(title, plannedMin, projId, null, taskId) {
                                navController.navigate(Routes.FOCUS) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onPauseSession = { vm.pauseSession(it) },
                        onResumeSession = { vm.resumeSession(it) },
                        onFinishSession = { vm.finishSession(it) },
                        onToggleTaskDone = { task ->
                            val next = if (task.status == TaskStatus.DONE.name) TaskStatus.PENDING else TaskStatus.DONE
                            vm.updateTask(task.copy(status = next.name))
                        },
                        onToggleHabitToday = { habitId, markDone ->
                            val habit = uiState.habits.firstOrNull { it.id == habitId } ?: return@HomeScreen
                            vm.setHabitStatus(
                                habit,
                                uiState.todayDayKey,
                                if (markDone) HabitLogStatus.DONE else HabitLogStatus.SKIPPED
                            )
                        },
                        onOpenRoutines = { navController.navigate(Routes.ROUTINES) }
                    )
                }

                composable(Routes.PROJECTS) {
                    ProjectsScreen(
                        state = uiState,
                        onOpenProject = { id ->
                            navController.navigate(Routes.projectDetail(id)) {
                                launchSingleTop = true
                            }
                        },
                        onSwitchActiveProject = { vm.switchActiveProject(it) },
                        onOpenNewProject = {
                            navController.navigate(Routes.NEW_PROJECT) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(Routes.NEW_PROJECT) {
                    NewProjectScreen(
                        onBack = { navController.popBackStack() },
                        onCreateProject = { name, desc, goal, purpose, diff, q, makeActive, nextAct ->
                            vm.createProject(name, desc, goal, purpose, diff, q, makeActive, nextAct) { pid ->
                                navController.navigate(Routes.projectDetail(pid)) {
                                    popUpTo(Routes.NEW_PROJECT) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }

                composable(
                    route = Routes.PROJECT_DETAIL,
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { backStack ->
                    val projectId = backStack.arguments?.getLong("id") ?: 0L
                    val detailFlow = remember(projectId) { vm.observeProjectDetail(projectId) }
                    val detailState by detailFlow.collectAsStateWithLifecycle()

                    ProjectDetailScreen(
                        uiState = detailState,
                        onRetry = { vm.retryProjectDetail(projectId) },
                        onBack = { navController.popBackStack() },
                        onStartFocus = { title, plannedMin, pid ->
                            vm.startFocusSession(title, plannedMin, pid) {
                                navController.navigate(Routes.FOCUS) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onSwitchActive = { vm.switchActiveProject(it) },
                        onUpdateProject = { p, log -> vm.updateProject(p, log) },
                        onAddFeature = { pid, t, d, ess, ver, est, note -> vm.addFeature(pid, t, d, ess, ver, est, note) },
                        onUpdateFeature = { f, log -> vm.updateFeature(f, log) },
                        onDeferFeature = { vm.deferFeatureToV2(it) },
                        onDeleteFeatureApproved = { vm.deleteFeatureApproved(it) },
                        onUpdateStage = { vm.updateStage(it) },
                        onAddCustomStage = { pid, t, d, order -> vm.addCustomStage(pid, t, d, order) },
                        onAddDocument = { t, c, type, pid -> vm.addDocument(t, c, type, null, pid) },
                        onUpdateDocument = { vm.updateDocument(it) },
                        onDeleteDocument = { vm.deleteDocument(it) },
                        onAddHistory = { pid, type, t, det -> vm.addHistoryEntry(pid, type, t, det) },
                        onApproveBudgetIncrease = { pid, extra, reason, toDefer ->
                            vm.approveBudgetIncrease(pid, extra, reason, toDefer)
                        }
                    )
                }

                composable(Routes.CALENDAR) {
                    CalendarScreen(
                        state = uiState,
                        onSetDayMode = { vm.setDayMode(it) },
                        onAddTask = { t, dk, prio, min, type, pid, isProt ->
                            vm.addTask(t, dk, prio, min, type, pid, isProt)
                        },
                        onUpdateTask = { vm.updateTask(it) },
                        onDeleteTask = { vm.deleteTask(it) },
                        onSplitTask = { task, p1, p2 -> vm.splitTask(task, p1, p2) },
                        onSmartReschedule = { vm.smartRescheduleTask(it) }
                    )
                }

                composable(Routes.ROUTINES) {
                    RoutinesScreen(
                        state = uiState,
                        onAddHabit = { n, d, target, shortM, mask, cat ->
                            vm.addHabit(n, d, target, shortM, mask, cat)
                        },
                        onUpdateHabit = { vm.updateHabit(it) },
                        onSetHabitStatus = { h, dk, st -> vm.setHabitStatus(h, dk, st) }
                    )
                }

                composable(Routes.IDEAS) {
                    IdeasBankScreen(
                        state = uiState,
                        onBack = { navController.popBackStack() },
                        onOpenIdea = { id ->
                            navController.navigate(Routes.ideaDetail(id)) {
                                launchSingleTop = true
                            }
                        },
                        onQuickAddIdea = { t, s, c, n -> vm.quickAddIdea(t, s, c, n) }
                    )
                }

                composable(
                    route = Routes.IDEA_DETAIL,
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { backStack ->
                    val ideaId = backStack.arguments?.getLong("id") ?: 0L
                    val detailFlow = remember(ideaId) { vm.observeIdeaDetail(ideaId) }
                    val detailState by detailFlow.collectAsStateWithLifecycle()

                    IdeaDetailScreen(
                        uiState = detailState,
                        onRetry = { vm.retryIdeaDetail(ideaId) },
                        onBack = { navController.popBackStack() },
                        onUpdateIdea = { vm.updateIdea(it) },
                        onDeleteIdea = { vm.deleteIdea(it) },
                        onAddDocument = { t, c, type, iid -> vm.addDocument(t, c, type, iid, null) },
                        onUpdateDocument = { vm.updateDocument(it) },
                        onDeleteDocument = { vm.deleteDocument(it) },
                        onConvertToProject = { iid, diff, purp, goal, q, active ->
                            vm.convertIdeaToProject(iid, diff, purp, goal, q, active) { pid ->
                                navController.navigate(Routes.projectDetail(pid)) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onOpenConvertedProject = { pid ->
                            navController.navigate(Routes.projectDetail(pid)) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(Routes.MIND_INBOX) {
                    MindInboxScreen(
                        state = uiState,
                        onBack = { navController.popBackStack() },
                        onCapture = { txt, tag -> vm.captureMindItem(txt, tag) },
                        onConvert = { item, target -> vm.convertMindItem(item, target) },
                        onDelete = { vm.deleteMindItem(it) }
                    )
                }

                composable(Routes.FOCUS) {
                    FocusModeScreen(
                        state = uiState,
                        tickerEpochMsFlow = vm.tickerEpochMs,
                        onBack = { navController.popBackStack() },
                        onStartDefault = { title, min, pid -> vm.startFocusSession(title, min, pid) },
                        onPause = { vm.pauseSession(it) },
                        onResume = { vm.resumeSession(it) },
                        onFinish = { s, manual, note -> vm.finishSession(s, manual, note) },
                        onSaveNote = { s, note -> vm.updateSessionNote(s, note) }
                    )
                }

                composable(Routes.REPORTS) {
                    ReportsScreen(
                        state = uiState,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        state = uiState,
                        onBack = { navController.popBackStack() },
                        onOpenRoutines = {
                            navController.navigate(Routes.ROUTINES) {
                                popUpTo(Routes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onUpdateSettings = { vm.updateSettings(it) },
                        onExportJson = { vm.exportBackupJson() },
                        onRestoreJson = { json, cb -> vm.restoreBackupJson(json, cb) }
                    )
                }
            }
        }
    }

    if (showQuickIdeaDialog) {
        QuickIdeaDialog(
            onDismiss = { showQuickIdeaDialog = false },
            onSave = { t, s, c, n -> vm.quickAddIdea(t, s, c, n) }
        )
    }

    if (showMoreSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMoreSheet = false },
            containerColor = WarmWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("سایر بخش‌های آرام‌کار", style = MaterialTheme.typography.titleMedium, color = PineGreen)
                Spacer(Modifier.height(4.dp))
                MoreMenuRow("بانک ایده‌ها", "ثبت سریع ایده، نگهداری مستندات و تبدیل به پروژه", Icons.Rounded.Lightbulb) {
                    showMoreSheet = false
                    navController.navigate(Routes.IDEAS)
                }
                MoreMenuRow("دفتر ذهن", "تخلیه سریع افکار و تبدیل به وظیفه یا ایده", Icons.Rounded.EditNote) {
                    showMoreSheet = false
                    navController.navigate(Routes.MIND_INBOX)
                }
                MoreMenuRow("گزارش عملکرد", "تحلیل هفتگی، ماهانه و سالانه هدف ۲۰ اپلیکیشن", Icons.Rounded.Assessment) {
                    showMoreSheet = false
                    navController.navigate(Routes.REPORTS)
                }
                MoreMenuRow("تنظیمات و پشتیبان‌گیری", "برنامه هفتگی ۱۲ ساعته و فایل پشتیبان JSON", Icons.Rounded.Settings) {
                    showMoreSheet = false
                    navController.navigate(Routes.SETTINGS)
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun MoreMenuRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = SoftSage.copy(alpha = 0.6f)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, tint = PineGreen, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = PineGreen)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AramKarBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    onOpenMore: () -> Unit
) {
    Surface(
        color = PineGreen,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem("خانه", Icons.Rounded.Home, currentRoute == Routes.HOME, "nav_home") {
                onNavigate(Routes.HOME)
            }
            BottomNavItem("پروژه‌ها", Icons.Rounded.Folder, currentRoute == Routes.PROJECTS, "nav_projects") {
                onNavigate(Routes.PROJECTS)
            }
            BottomNavItem("تقویم", Icons.Rounded.CalendarMonth, currentRoute == Routes.CALENDAR, "nav_calendar") {
                onNavigate(Routes.CALENDAR)
            }
            BottomNavItem("روتین‌ها", Icons.Rounded.Repeat, currentRoute == Routes.ROUTINES, "nav_routines") {
                onNavigate(Routes.ROUTINES)
            }
            BottomNavItem("بیشتر", Icons.Rounded.MoreHoriz, false, "nav_more", onClick = onOpenMore)
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 52.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) PineGreenLight else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) WarmWhite else WarmWhite.copy(alpha = 0.72f),
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) WarmWhite else WarmWhite.copy(alpha = 0.78f),
                maxLines = 1
            )
        }
    }
}

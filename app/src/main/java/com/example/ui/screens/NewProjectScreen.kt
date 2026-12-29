package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.core.util.JalaliCalendar
import com.example.core.util.toFa
import com.example.data.model.ProjectDifficulty
import com.example.data.model.ProjectPurpose
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PineGreen
import com.example.ui.theme.SoftSage
import com.example.ui.theme.SoftSageStrong
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmWhite

/**
 * صفحه اختصاصی ثبت پروژه جدید مطابق مایند مپ آرام‌کار
 */
@Composable
fun NewProjectScreen(
    onBack: () -> Unit,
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
    BackHandler(onBack = onBack)

    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("") }
    var nextAction by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf(ProjectPurpose.PERSONAL) }
    var difficulty by remember { mutableStateOf(ProjectDifficulty.EASY) }
    var quarter by remember { mutableStateOf(JalaliCalendar.defaultAnnualQuarters.first()) }
    var makeActive by remember { mutableStateOf(false) }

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
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = PineGreen)
            }
            Text(
                text = "پروژه جدید",
                style = MaterialTheme.typography.headlineMedium,
                color = PineGreen,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.width(48.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("نام پروژه", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("مثال: اپلیکیشن فروشگاه ساده") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = WarmWhite,
                        unfocusedContainerColor = WarmWhite,
                        unfocusedBorderColor = WarmBorder,
                        focusedBorderColor = PineGreen
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("new_project_name_input")
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("توضیحات کوتاه (اختیاری)", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    placeholder = { Text("توضیحات پروژه...") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = WarmWhite,
                        unfocusedContainerColor = WarmWhite,
                        unfocusedBorderColor = WarmBorder,
                        focusedBorderColor = PineGreen
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Purpose: 2 side-by-side cards (شخصی / درآمدزا)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("نوع پروژه:", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProjectPurpose.entries.forEach { p ->
                        val selected = purpose == p
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clickable { purpose = p },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) SoftSage else WarmWhite,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) PineGreen else WarmBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (p == ProjectPurpose.PERSONAL) Icons.Rounded.Person else Icons.Rounded.BusinessCenter,
                                    contentDescription = null,
                                    tint = if (selected) PineGreen else InkSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = p.labelFa,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) PineGreen else ForestDeep
                                )
                            }
                        }
                    }
                }
            }

            // Difficulty: 3 side-by-side square cards matching mind map!
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("سطح دشواری (قانون ثابت):", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProjectDifficulty.entries.forEach { diff ->
                        val selected = difficulty == diff
                        val icon = when (diff) {
                            ProjectDifficulty.EASY -> Icons.Rounded.LocalFlorist
                            ProjectDifficulty.MEDIUM -> Icons.Rounded.Speed
                            ProjectDifficulty.HARD -> Icons.Rounded.Terrain
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { difficulty = diff }
                                .testTag("difficulty_${diff.name.lowercase()}"),
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) SoftSage else WarmWhite,
                            border = BorderStroke(
                                width = if (selected) 1.8.dp else 1.dp,
                                color = if (selected) PineGreen else WarmBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) PineGreen else EmeraldAccent.copy(alpha = 0.7f),
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = diff.labelFa,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) PineGreen else ForestDeep
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${diff.baseHours.toFa()} ساعت",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) EmeraldAccent else InkSecondary
                                )
                            }
                        }
                    }
                }
                Text(
                    text = difficulty.scopeHintFa,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }

            // Optional quarter & goal
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("فصل هدف:", style = MaterialTheme.typography.titleSmall, color = PineGreen)
                JalaliCalendar.defaultAnnualQuarters.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                value = goal,
                onValueChange = { goal = it },
                label = { Text("هدف ساخت (اختیاری)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = WarmWhite,
                    unfocusedContainerColor = WarmWhite,
                    unfocusedBorderColor = WarmBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = nextAction,
                onValueChange = { nextAction = it },
                label = { Text("اقدام بعدی اولیه (اختیاری)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = WarmWhite,
                    unfocusedContainerColor = WarmWhite,
                    unfocusedBorderColor = WarmBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                modifier = Modifier.fillMaxWidth().clickable { makeActive = !makeActive },
                shape = RoundedCornerShape(14.dp),
                color = WarmWhite,
                border = BorderStroke(1.dp, WarmBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = makeActive, onCheckedChange = { makeActive = it })
                    Text("همین حالا به‌عنوان پروژه فعال انتخاب شود", style = MaterialTheme.typography.bodyMedium, color = ForestDeep)
                }
            }

            Spacer(Modifier.height(8.dp))
        }

        // Fixed Bottom Primary Action
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(WarmCream)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onCreateProject(name, desc, goal, purpose, difficulty, quarter, makeActive, nextAction)
                    }
                },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                contentPadding = PaddingValues(vertical = 15.dp),
                modifier = Modifier.fillMaxWidth().testTag("create_project_submit")
            ) {
                Text("ایجاد پروژه", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

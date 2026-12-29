package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.example.core.util.toFa
import com.example.data.local.MindInboxItemEntity
import com.example.data.model.MindConvertTarget
import com.example.ui.MainUiState
import com.example.ui.components.AramKarCard
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.StatusPill
import com.example.ui.theme.CoralText
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MintSuccessBg
import com.example.ui.theme.MintSuccessText
import com.example.ui.theme.PineGreen
import com.example.ui.theme.SoftSage
import com.example.ui.theme.SoftSageStrong
import com.example.ui.theme.WarmCream

@Composable
fun MindInboxScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onCapture: (String, String) -> Unit,
    onConvert: (MindInboxItemEntity, MindConvertTarget) -> Unit,
    onDelete: (MindInboxItemEntity) -> Unit
) {
    BackHandler(onBack = onBack)

    var rawText by remember { mutableStateOf("") }
    val pendingItems = state.mindItems.filter { !it.isProcessed }
    val processedItems = state.mindItems.filter { it.isProcessed }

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
            Column {
                Text("دفتر ذهن", style = MaterialTheme.typography.headlineMedium, color = PineGreen)
                Text("تخلیه سریع بدون نیاز به دسته‌بندی اجباری", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AramKarCard(contentPadding = PaddingValues(14.dp)) {
                    OutlinedTextField(
                        value = rawText,
                        onValueChange = { rawText = it },
                        placeholder = { Text("هر چیزی که در ذهنت هست اینجا بنویس...") },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("mind_inbox_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (rawText.isNotBlank()) {
                                onCapture(rawText, "")
                                rawText = ""
                            }
                        },
                        enabled = rawText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = PineGreen),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("mind_inbox_save")
                    ) { Text("ذخیره", style = MaterialTheme.typography.titleSmall) }
                }
            }

            item {
                Text("یادداشت‌های اخیر (${pendingItems.size.toFa()})", style = MaterialTheme.typography.titleMedium, color = PineGreen)
            }

            if (pendingItems.isEmpty()) {
                item {
                    CalmEmptyState(
                        title = "ذهنت خلوت و سبک است",
                        description = "هر زمان نکته‌ای به ذهنت رسید، سریع همین‌جا رهایش کن و بعداً به وظیفه یا ایده تبدیل کن.",
                        icon = { Icon(Icons.Rounded.EditNote, contentDescription = null, tint = PineGreen) }
                    )
                }
            } else {
                items(pendingItems, key = { it.id }) { item ->
                    AramKarCard(containerColor = SoftSage.copy(alpha = 0.55f), borderColor = SoftSageStrong) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(item.rawText, style = MaterialTheme.typography.bodyLarge, color = PineGreen, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onDelete(item) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = CoralText)
                            }
                        }
                        Text(
                            JalaliCalendar.formatEpochDateTimeFa(item.createdAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("تبدیل سریع با حفظ پیوند:", style = MaterialTheme.typography.labelSmall, color = EmeraldAccent)
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MindConvertTarget.entries.forEach { target ->
                                OutlinedButton(
                                    onClick = { onConvert(item, target) },
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(target.labelFa, style = MaterialTheme.typography.labelSmall, color = PineGreen)
                                }
                            }
                        }
                    }
                }
            }

            if (processedItems.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("موارد تبدیل‌شده (${processedItems.size.toFa()})", style = MaterialTheme.typography.titleSmall, color = InkSecondary)
                }
                items(processedItems, key = { it.id }) { item ->
                    val tgt = item.convertedTargetType?.let { runCatching { MindConvertTarget.valueOf(it) }.getOrNull() }
                    AramKarCard(contentPadding = PaddingValues(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item.rawText, style = MaterialTheme.typography.bodyMedium, color = InkSecondary, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            StatusPill(
                                text = "تبدیل به ${tgt?.labelFa ?: "مورد"}",
                                backgroundColor = MintSuccessBg,
                                contentColor = MintSuccessText
                            )
                        }
                    }
                }
            }
        }
    }
}

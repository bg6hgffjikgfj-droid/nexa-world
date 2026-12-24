package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.example.model.FontSizeOption
import com.example.model.UserPreferences
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.NexaTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LocalPreferencesScreen(
    preferences: UserPreferences,
    onToggleDarkMode: () -> Unit,
    onSelectFontSize: (FontSizeOption) -> Unit,
    onToggleAutoExplanation: (Boolean) -> Unit,
    onResetLocalData: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("إعادة ضبط التفضيلات المحلية؟", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "سيؤدي هذا إلى مسح أفضل النتائج المحلية والحقائق المحفوظة وتفضيل الخط والوضع الليلي من هذا الجهاز فقط.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetLocalData()
                        showResetDialog = false
                    },
                    modifier = Modifier.testTag("confirm_reset_local_data_button")
                ) {
                    Text("مسح وإعادة الضبط", color = NexaTheme.colors.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(title = "التفضيلات المحلية", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NexaTheme.colors.cyanContainer
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = NexaTheme.colors.cyan
                    )
                    Text(
                        text = "جميع هذه الإعدادات والنتائج تُحفظ محلياً على جهازك فقط — لا تسجيل دخول ولا بيانات شخصية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NexaTheme.colors.onCyanContainer
                    )
                }
            }

            // Appearance
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DarkMode,
                                contentDescription = null,
                                tint = NexaTheme.colors.gold
                            )
                            Column {
                                Text("الوضع الليلي", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "تبديل مريح للقراءة ليلاً ونهاراً",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = preferences.isDarkMode,
                            onCheckedChange = { onToggleDarkMode() },
                            modifier = Modifier.testTag("settings_dark_mode_switch")
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FormatSize,
                            contentDescription = null,
                            tint = NexaTheme.colors.cyan
                        )
                        Column {
                            Text("حجم خط القراءة", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "ينطبق فوراً على المقالات والاختبارات والحقائق",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FontSizeOption.entries.forEach { option ->
                            FilterChip(
                                selected = preferences.fontSizeOption == option,
                                onClick = { onSelectFontSize(option) },
                                label = { Text(option.label, style = MaterialTheme.typography.labelLarge) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NexaTheme.colors.cyanContainer,
                                    selectedLabelColor = NexaTheme.colors.onCyanContainer
                                ),
                                modifier = Modifier.testTag("settings_font_${option.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Learning behavior
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = NexaTheme.colors.gold
                        )
                        Column {
                            Text("إظهار الشرح تلقائياً", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "عرض التوضيح مباشرة بعد اختيار الإجابة في الاختبارات",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = preferences.showExplanationAutomatically,
                        onCheckedChange = onToggleAutoExplanation,
                        modifier = Modifier.testTag("settings_auto_explain_switch")
                    )
                }
            }

            // Local Achievements Summary
            SectionHeader(
                title = "ملخص إنجازاتك على هذا الجهاز",
                subtitle = "بيانات محلية بالكامل لا تُرسل لأي خادم"
            )
            AdaptiveChunkedGrid(
                items = listOf(
                    preferences.completedQuizzesCount.toString() to "اختبارات مكتملة",
                    "${preferences.bestDailyScore}/5" to "أفضل تحدٍّ يومي",
                    preferences.bookmarkedFactIds.size.toString() to "حقائق محفوظة",
                    (if (preferences.bestMemoryMoves > 0) "${preferences.bestMemoryMoves} محاولة" else "—") to "أفضل ذاكرة",
                    (if (preferences.bestStroopScore > 0) "${preferences.bestStroopScore} نقطة" else "—") to "أفضل ألوان",
                    (if (preferences.bestMathScore > 0) "${preferences.bestMathScore} نقطة" else "—") to "أفضل حساب"
                ),
                columns = 3,
                horizontalSpacing = 10.dp,
                verticalSpacing = 10.dp
            ) { (valText, label) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = valText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NexaTheme.colors.cyan
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = { showResetDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = NexaTheme.colors.danger),
                border = BorderStroke(1.dp, NexaTheme.colors.danger.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_reset_local_button")
            ) {
                Icon(imageVector = Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("مسح التفضيلات والمحفوظات المحلية", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

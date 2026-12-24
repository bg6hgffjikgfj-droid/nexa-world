package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.GameDifficulty
import com.example.ui.components.TagPill
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NexaTheme

@Composable
fun GameStartIntroPanel(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    instructions: String,
    levelSummary: String,
    timerLabel: String,
    savedBestScore: Int,
    selectedDifficulty: GameDifficulty,
    onSelectDifficulty: (GameDifficulty) -> Unit,
    onStart: () -> Unit,
    onBackToList: () -> Unit,
    startTestTag: String = "game_start_button",
    bestScoreUnit: String = "نقطة"
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, NexaTheme.colors.cardBorder)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = if (NexaTheme.colors.isDark) 0.25f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = instructions,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TagPill(
                        text = timerLabel,
                        bgColor = NexaTheme.colors.cyanContainer,
                        textColor = NexaTheme.colors.onCyanContainer
                    )
                    if (savedBestScore > 0) {
                        TagPill(
                            text = "أعلى نتيجة: $savedBestScore $bestScoreUnit",
                            bgColor = NexaTheme.colors.goldContainer,
                            textColor = NexaTheme.colors.onGoldContainer
                        )
                    }
                }
            }
        }

        // Difficulty selection card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = NexaTheme.colors.cyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "اختر مستوى الصعوبة",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    GameDifficulty.entries.forEach { diff ->
                        FilterChip(
                            selected = selectedDifficulty == diff,
                            onClick = { onSelectDifficulty(diff) },
                            label = {
                                Text(
                                    text = diff.label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NexaTheme.colors.cyanContainer,
                                selectedLabelColor = NexaTheme.colors.onCyanContainer
                            ),
                            modifier = Modifier.testTag("game_level_${diff.name.lowercase()}")
                        )
                    }
                }

                Text(
                    text = levelSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        Button(
            onClick = onStart,
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldBright,
                contentColor = NavyDeep
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag(startTestTag)
        ) {
            Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("ابدأ اللعبة الآن", style = MaterialTheme.typography.labelLarge)
        }

        OutlinedButton(
            onClick = onBackToList,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("game_back_to_list_button")
        ) {
            Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("العودة إلى قائمة الألعاب", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun GameResultPanel(
    title: String,
    score: Int,
    bestScore: Int,
    isNewRecord: Boolean,
    difficulty: GameDifficulty,
    stats: List<Pair<String, String>>,
    scoreUnit: String = "نقطة",
    subtitle: String = "تم حفظ أعلى نتيجة محلياً على جهازك.",
    rewardReceipt: com.example.model.RewardReceipt? = null,
    onReplay: () -> Unit,
    onBackToList: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                1.5.dp,
                if (isNewRecord) NexaTheme.colors.gold else NexaTheme.colors.cardBorder
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(
                            if (isNewRecord) NexaTheme.colors.goldContainer else NexaTheme.colors.successContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isNewRecord) Icons.Rounded.EmojiEvents else Icons.Rounded.CheckCircle,
                        contentDescription = title,
                        tint = if (isNewRecord) NexaTheme.colors.gold else NexaTheme.colors.success,
                        modifier = Modifier.size(38.dp)
                    )
                }

                if (isNewRecord) {
                    TagPill(
                        text = "رقم قياسي جديد!",
                        bgColor = NexaTheme.colors.goldContainer,
                        textColor = NexaTheme.colors.onGoldContainer
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "$score $scoreUnit",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = NexaTheme.colors.cyan
                )

                TagPill(
                    text = "المستوى: ${difficulty.label} • الأفضل: $bestScore $scoreUnit",
                    bgColor = NexaTheme.colors.cyanContainer,
                    textColor = NexaTheme.colors.onCyanContainer
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (rewardReceipt != null) {
            RewardEarnedBanner(receipt = rewardReceipt)
        }

        if (stats.isNotEmpty()) {
            AdaptiveChunkedGrid(
                items = stats,
                columns = stats.size.coerceAtMost(3),
                horizontalSpacing = 10.dp,
                verticalSpacing = 10.dp
            ) { (value, label) ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = value,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Button(
            onClick = onReplay,
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldBright,
                contentColor = NavyDeep
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("game_replay_button")
        ) {
            Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("إعادة اللعب", style = MaterialTheme.typography.labelLarge)
        }

        OutlinedButton(
            onClick = onBackToList,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("game_result_back_button")
        ) {
            Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("العودة إلى قائمة الألعاب", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun GameHudChip(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.7f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
        )
    }
}

fun gameBestScoreLabel(
    gameType: com.example.model.GameType,
    preferences: com.example.model.UserPreferences
): String? {
    val savedPts = preferences.gameBestScores[gameType.name] ?: 0
    return when (gameType) {
        com.example.model.GameType.MEMORY_MATCH -> when {
            savedPts > 0 -> "الأفضل: $savedPts"
            preferences.bestMemoryMoves > 0 -> "الأفضل: ${preferences.bestMemoryMoves} محاولة"
            else -> null
        }
        com.example.model.GameType.COLOR_FOCUS -> {
            val best = maxOf(savedPts, preferences.bestStroopScore)
            if (best > 0) "الأفضل: $best" else null
        }
        com.example.model.GameType.MENTAL_MATH -> {
            val best = maxOf(savedPts, preferences.bestMathScore)
            if (best > 0) "الأفضل: $best" else null
        }
        else -> if (savedPts > 0) "الأفضل: $savedPts" else null
    }
}

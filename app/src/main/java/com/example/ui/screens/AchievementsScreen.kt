package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.EducationalContentData
import com.example.data.QuizData
import com.example.model.BadgeId
import com.example.model.GameType
import com.example.model.ProgressSystem
import com.example.model.RewardReceipt
import com.example.model.UserPreferences
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.TagPill
import com.example.ui.theme.CyanBright
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NexaTheme
import com.example.ui.theme.PureWhite

@Composable
fun AchievementsScreen(
    preferences: UserPreferences,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val todayIso = ProgressSystem.todayIsoDate()
    val levelInfo = ProgressSystem.computeLevelInfo(preferences.totalXp)
    val activeStreak = ProgressSystem.effectiveStreak(
        storedStreak = preferences.currentStreak,
        lastActivityDate = preferences.lastActivityDate,
        todayDate = todayIso
    )
    val dailyBonusClaimedToday = preferences.lastActivityDate == todayIso
    val unlockedCount = preferences.unlockedBadgeIds.size
    val totalBadges = BadgeId.entries.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(title = "إنجازاتي", onBack = onBack)

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val badgeColumns = if (maxWidth >= 700.dp) 3 else 2

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. Level, Total XP & Progress Bar Hero Card
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("achievements_level_card"),
                        shape = RoundedCornerShape(22.dp),
                        color = NavyPrimary,
                        border = BorderStroke(1.5.dp, GoldBright.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.verticalGradient(listOf(NavyDeep, NavyPrimary)))
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(GoldBright.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${levelInfo.level}",
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = GoldBright
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "المستوى ${levelInfo.level}",
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = PureWhite
                                        )
                                        Text(
                                            text = "${levelInfo.totalXp} XP إجمالي",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CyanBright
                                        )
                                    }
                                }

                                TagPill(
                                    text = "$unlockedCount / $totalBadges شارة",
                                    bgColor = GoldBright.copy(alpha = 0.22f),
                                    textColor = GoldBright
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "التقدم نحو المستوى ${levelInfo.level + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PureWhite.copy(alpha = 0.9f)
                                    )
                                    Text(
                                        text = "${levelInfo.xpIntoCurrentLevel} / ${levelInfo.xpRequiredForNextLevel} XP",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoldBright
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { levelInfo.progressFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50))
                                        .testTag("achievements_xp_progress"),
                                    color = GoldBright,
                                    trackColor = PureWhite.copy(alpha = 0.2f)
                                )
                                Text(
                                    text = "متبقٍ ${levelInfo.xpRemainingToNextLevel} XP للانتقال إلى المستوى التالي (كل مستوى يزيد 100 XP عن سابقه).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                }

                // 2. Daily Activity Streak & +20 XP Bonus Card
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.2.dp,
                            if (activeStreak > 0) NexaTheme.colors.gold else NexaTheme.colors.cardBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(NexaTheme.colors.goldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "سلسلة الأيام المتتالية",
                                    tint = NexaTheme.colors.gold,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (activeStreak > 0) "سلسلة النشاط: $activeStreak يوم متتالٍ" else "ابدأ سلسلتك اليوم!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (dailyBonusClaimedToday) {
                                        "تم احتساب مكافأة اليوم (+20 XP) عند أول نشاط مكتمل."
                                    } else {
                                        "أكمل اختباراً أو لعبة اليوم للحصول على مكافأة +20 XP مرة واحدة."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TagPill(
                                text = "الأفضل: ${preferences.bestStreak}",
                                bgColor = NexaTheme.colors.cyanContainer,
                                textColor = NexaTheme.colors.onCyanContainer
                            )
                        }
                    }
                }

                // 3. Statistics Dashboard
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = "لوحة الإحصائيات",
                            subtitle = "أرقامك الحقيقية المحفوظة محلياً على جهازك فقط"
                        )
                        val stats = listOf(
                            preferences.completedQuizzesCount.toString() to "الاختبارات المكتملة",
                            preferences.completedGamesCount.toString() to "الألعاب المكتملة",
                            "${preferences.totalXp}" to "مجموع نقاط XP",
                            "$unlockedCount/$totalBadges" to "عدد الإنجازات",
                            "${preferences.perfectQuizCount}" to "نتائج كاملة 100%",
                            "${preferences.bestStreak}" to "أعلى سلسلة أيام"
                        )
                        AdaptiveChunkedGrid(
                            items = stats,
                            columns = 3,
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
                                    modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = NexaTheme.colors.cyan
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. All 9 Achievement Badges
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = "الإنجازات والشارات",
                            subtitle = "افتح الشارات التسع بإكمال الاختبارات والألعاب والاستمرار اليومي"
                        )
                        AdaptiveChunkedGrid(
                            items = BadgeId.entries,
                            columns = badgeColumns,
                            horizontalSpacing = 10.dp,
                            verticalSpacing = 10.dp
                        ) { badge ->
                            val unlocked = preferences.unlockedBadgeIds.contains(badge.id)
                            val progressValue = ProgressSystem.badgeProgressValue(badge, preferences)
                            BadgeCard(
                                badge = badge,
                                unlocked = unlocked,
                                currentProgress = progressValue
                            )
                        }
                    }
                }

                // 5. Real Best Scores Breakdown (quizzes + games)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = "أفضل النتائج المحفوظة",
                            subtitle = "تظهر هنا أعلى نتيجة حققتها فعلياً في كل قسم ولعبة"
                        )
                        BestScoresCard(preferences = preferences)
                    }
                }

                // 6. Transparent XP Rules Card
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "كيف تُحتسب النقاط؟",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "• إكمال اختبار: 10 XP + نقطة واحدة لكل إجابة صحيحة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "• إكمال لعبة: 10 XP + نقطة واحدة لكل 10 نقاط لعب.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "• مكافأة يومية: +20 XP مرة واحدة فقط عند إكمال أول نشاط في اليوم.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "• لا تُحتسب أي نقاط عند مجرد فتح الصفحة أو الخروج قبل الإكمال.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun badgeIcon(badge: BadgeId): ImageVector = when (badge) {
    BadgeId.FIRST_QUIZ -> Icons.Rounded.Quiz
    BadgeId.TEN_QUIZZES -> Icons.Rounded.MilitaryTech
    BadgeId.FIRST_GAME -> Icons.Rounded.Extension
    BadgeId.TEN_GAMES -> Icons.Rounded.WorkspacePremium
    BadgeId.PERFECT_SCORE -> Icons.Rounded.Star
    BadgeId.XP_500 -> Icons.Rounded.AutoAwesome
    BadgeId.XP_1000 -> Icons.Rounded.EmojiEvents
    BadgeId.STREAK_3 -> Icons.Rounded.LocalFireDepartment
    BadgeId.STREAK_7 -> Icons.Rounded.LocalFireDepartment
}

@Composable
private fun BadgeCard(
    badge: BadgeId,
    unlocked: Boolean,
    currentProgress: Int
) {
    val shownProgress = currentProgress.coerceAtMost(badge.target)
    val fraction = (shownProgress.toFloat() / badge.target.coerceAtLeast(1)).coerceIn(0f, 1f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("badge_${badge.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        border = BorderStroke(
            width = if (unlocked) 1.5.dp else 1.dp,
            color = if (unlocked) NexaTheme.colors.gold else NexaTheme.colors.cardBorder.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (unlocked) NexaTheme.colors.goldContainer else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (unlocked) badgeIcon(badge) else Icons.Rounded.Lock,
                        contentDescription = badge.title,
                        tint = if (unlocked) NexaTheme.colors.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (unlocked) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "مفتوحة",
                        tint = NexaTheme.colors.success,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = badge.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = badge.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { if (unlocked) 1f else fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (unlocked) NexaTheme.colors.success else NexaTheme.colors.cyan,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    text = if (unlocked) "مكتملة ✓" else "$shownProgress / ${badge.target}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (unlocked) NexaTheme.colors.success else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun BestScoresCard(preferences: UserPreferences) {
    val rows = buildList {
        if (preferences.bestDailyScore > 0) {
            add("تحدي اليوم" to "${preferences.bestDailyScore} / 5")
        }
        preferences.quizBestScores.forEach { (id, best) ->
            if (id != "daily" && best > 0) {
                val title = QuizData.getQuizById(id)?.title ?: id
                val total = QuizData.getQuizById(id)?.questions?.size ?: 0
                val scoreLabel = if (total > 0) "$best / $total" else "$best"
                add(title to scoreLabel)
            }
        }
        GameType.entries.forEach { gameType ->
            val label = gameBestScoreLabel(gameType, preferences)
            if (label != null) {
                val title = EducationalContentData.games.firstOrNull { it.type == gameType }?.title ?: gameType.name
                add(title to label.removePrefix("الأفضل: "))
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.7f))
    ) {
        if (rows.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = "لا توجد نتائج محفوظة بعد",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "أكمل أي اختبار أو لعبة لتظهر أفضل نتائجك الحقيقية هنا فوراً.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rows.forEach { (title, bestValue) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TagPill(
                            text = bestValue,
                            bgColor = NexaTheme.colors.goldContainer,
                            textColor = NexaTheme.colors.onGoldContainer
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact live XP & Level progress summary card for Home and Challenges screens.
 */
@Composable
fun ProgressSummaryCard(
    preferences: UserPreferences,
    onOpenAchievements: () -> Unit,
    modifier: Modifier = Modifier
) {
    val levelInfo = ProgressSystem.computeLevelInfo(preferences.totalXp)
    val streak = ProgressSystem.effectiveStreak(
        storedStreak = preferences.currentStreak,
        lastActivityDate = preferences.lastActivityDate,
        todayDate = ProgressSystem.todayIsoDate()
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenAchievements)
            .testTag("progress_summary_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, NexaTheme.colors.gold.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(NexaTheme.colors.goldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${levelInfo.level}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = NexaTheme.colors.onGoldContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "المستوى ${levelInfo.level} • إنجازاتي",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${levelInfo.totalXp} XP • ${preferences.unlockedBadgeIds.size}/${BadgeId.entries.size} شارة",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (streak > 0) {
                    TagPill(
                        text = "$streak يوم 🔥",
                        bgColor = NexaTheme.colors.goldContainer,
                        textColor = NexaTheme.colors.onGoldContainer
                    )
                } else {
                    TagPill(
                        text = "عرض",
                        bgColor = NexaTheme.colors.cyanContainer,
                        textColor = NexaTheme.colors.onCyanContainer
                    )
                }
            }

            LinearProgressIndicator(
                progress = { levelInfo.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50)),
                color = NexaTheme.colors.gold,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Text(
                text = "${levelInfo.xpIntoCurrentLevel} / ${levelInfo.xpRequiredForNextLevel} XP نحو المستوى ${levelInfo.level + 1}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Displays exact XP breakdown, daily bonus, level-up, and newly unlocked badges right after finishing an activity.
 */
@Composable
fun RewardEarnedBanner(
    receipt: RewardReceipt,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("reward_earned_banner"),
        shape = RoundedCornerShape(16.dp),
        color = NexaTheme.colors.goldContainer,
        border = BorderStroke(1.2.dp, NexaTheme.colors.gold)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "نقاط XP المكتسبة",
                    tint = NexaTheme.colors.gold,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "+${receipt.totalEarnedXp} XP مكتسبة!",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = NexaTheme.colors.onGoldContainer
                )
            }

            val breakdown = buildString {
                append("${receipt.baseXp} أساسية + ${receipt.bonusXp} أداء")
                if (receipt.dailyBonusXp > 0) {
                    append(" + ${receipt.dailyBonusXp} مكافأة اليوم")
                }
            }
            Text(
                text = breakdown,
                style = MaterialTheme.typography.bodySmall,
                color = NexaTheme.colors.onGoldContainer
            )

            if (receipt.leveledUp) {
                TagPill(
                    text = "ترقية! وصلت إلى المستوى ${receipt.newLevel}",
                    bgColor = NexaTheme.colors.cyanContainer,
                    textColor = NexaTheme.colors.onCyanContainer
                )
            }

            if (receipt.newlyUnlockedBadges.isNotEmpty()) {
                val names = receipt.newlyUnlockedBadges.joinToString(" • ") { it.title }
                Text(
                    text = "شارات جديدة: $names",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = NexaTheme.colors.onGoldContainer,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

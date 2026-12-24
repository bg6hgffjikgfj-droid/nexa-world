package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.EducationalContentData
import com.example.data.QuizData
import com.example.data.StandaloneQuizCategory
import com.example.data.StandaloneQuizData
import com.example.model.AdPlacement
import com.example.model.GameType
import com.example.model.InfoPageType
import com.example.model.UserPreferences
import com.example.ui.components.AdBannerSlot
import com.example.ui.components.ArticlePreviewCard
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.GamePreviewCard
import com.example.ui.components.NexaFooter
import com.example.ui.components.QuizPreviewCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TagPill
import com.example.ui.components.standaloneCategoryIcon
import com.example.ui.theme.CyanBright
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NexaTheme
import com.example.ui.theme.PureWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizzesTabScreen(
    preferences: UserPreferences,
    onOpenQuiz: (String) -> Unit,
    onStartDaily: () -> Unit,
    onOpenInfo: (InfoPageType) -> Unit,
    modifier: Modifier = Modifier
) {
    val filters = listOf("الكل", "سهل", "متوسط", "متقدم")
    var selectedFilter by remember { mutableStateOf("الكل") }
    var comingSoonCategory by remember { mutableStateOf<StandaloneQuizCategory?>(null) }

    val filtered = remember(selectedFilter) {
        if (selectedFilter == "الكل") QuizData.quizSets
        else QuizData.quizSets.filter { it.difficulty == selectedFilter }
    }

    comingSoonCategory?.let { category ->
        AlertDialog(
            onDismissRequest = { comingSoonCategory = null },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = NexaTheme.colors.gold
                )
            },
            title = {
                Text(
                    text = "قسم «${category.title}» — قريباً",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "هذا التصنيف قيد الإعداد بأسئلة أصلية ومراجعة دقيقة، ولن نعرض أسئلة وهمية. يمكنك الآن خوض اختبارات: معلومات عامة، ثقافة إسلامية، تاريخ، جغرافيا، علوم، ورياضة (20 سؤالاً لكل منها).",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { comingSoonCategory = null }) {
                    Text("حسناً")
                }
            }
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val catColumns = if (maxWidth >= 900.dp) 5 else if (maxWidth >= 680.dp) 3 else 2

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Dedicated 10-Category Standalone Quizzes Page Section
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        title = "تصنيفات الاختبارات",
                        subtitle = "متاح الآن 6 تصنيفات (20 سؤالاً أصلياً لكل منها): معلومات عامة، ثقافة إسلامية، تاريخ، جغرافيا، علوم، رياضة"
                    )
                    AdaptiveChunkedGrid(
                        items = StandaloneQuizData.categories,
                        columns = catColumns,
                        horizontalSpacing = 12.dp,
                        verticalSpacing = 12.dp
                    ) { category ->
                        val quizId = category.quizSet?.id
                        val best = quizId?.let { preferences.quizBestScores[it] }
                        StandaloneCategoryCard(
                            category = category,
                            bestScore = best,
                            onClick = {
                                if (category.isActive && quizId != null) {
                                    onOpenQuiz(quizId)
                                } else {
                                    comingSoonCategory = category
                                }
                            }
                        )
                    }
                }
            }

            item {
                AdBannerSlot(
                    placement = AdPlacement.QUIZZES_LIST,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Preserved Existing Quick Quizzes Section
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        title = "اختبارات سريعة إضافية",
                        subtitle = "اختبارات متنوعة قصيرة محفوظة كما هي لسهولة المراجعة"
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filters.forEach { label ->
                            FilterChip(
                                selected = selectedFilter == label,
                                onClick = { selectedFilter = label },
                                label = {
                                    Text(text = label, style = MaterialTheme.typography.labelMedium)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NexaTheme.colors.cyanContainer,
                                    selectedLabelColor = NexaTheme.colors.onCyanContainer
                                ),
                                modifier = Modifier.testTag("quiz_filter_$label")
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateBox(
                        icon = Icons.Rounded.Quiz,
                        title = "لا توجد اختبارات بهذا التصنيف",
                        description = "اختر تصنيف «الكل» لعرض جميع الاختبارات المتاحة."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { quiz ->
                    QuizPreviewCard(
                        quiz = quiz,
                        bestScore = preferences.quizBestScores[quiz.id],
                        onClick = { onOpenQuiz(quiz.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            item {
                Surface(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onStartDaily),
                    shape = RoundedCornerShape(18.dp),
                    color = NavyPrimary
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "هل تريد مزيجاً متنوعاً؟",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                            Text(
                                text = "جرّب تحدي اليوم المكوّن من 5 أسئلة مختارة من مختلف الأقسام.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyanBright
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = onStartDaily,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldBright,
                                contentColor = NavyDeep
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("ابدأ", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            item { NexaFooter(onOpenInfo = onOpenInfo) }
        }
    }
}

@Composable
private fun StandaloneCategoryCard(
    category: StandaloneQuizCategory,
    bestScore: Int?,
    onClick: () -> Unit
) {
    val active = category.isActive
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("standalone_cat_${category.id}"),
        shape = MaterialTheme.shapes.medium,
        color = if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        border = BorderStroke(
            width = if (active) 1.5.dp else 1.dp,
            color = if (active) category.accentColor.copy(alpha = 0.85f) else NexaTheme.colors.cardBorder.copy(alpha = 0.55f)
        ),
        tonalElevation = if (active) 2.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            category.accentColor.copy(
                                alpha = if (active) (if (NexaTheme.colors.isDark) 0.24f else 0.14f) else 0.08f
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = standaloneCategoryIcon(category.id),
                        contentDescription = category.title,
                        tint = if (active) category.accentColor else category.accentColor.copy(alpha = 0.55f),
                        modifier = Modifier.size(23.dp)
                    )
                }

                TagPill(
                    text = if (active) "متاح الآن" else "قريباً",
                    bgColor = if (active) NexaTheme.colors.successContainer else MaterialTheme.colorScheme.surfaceVariant,
                    textColor = if (active) NexaTheme.colors.success else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = category.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = category.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (active) {
                    TagPill(
                        text = category.questionCountLabel,
                        bgColor = NexaTheme.colors.cyanContainer,
                        textColor = NexaTheme.colors.onCyanContainer
                    )
                    if (bestScore != null && bestScore > 0) {
                        TagPill(
                            text = "الأفضل: $bestScore/20",
                            bgColor = NexaTheme.colors.goldContainer,
                            textColor = NexaTheme.colors.onGoldContainer
                        )
                    }
                } else {
                    Text(
                        text = "قيد الإعداد",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GamesTabScreen(
    preferences: UserPreferences,
    selectedFilter: String,
    onFilterChange: (String) -> Unit,
    onOpenGame: (GameType) -> Unit,
    onOpenInfo: (InfoPageType) -> Unit,
    modifier: Modifier = Modifier
) {
    val filters = listOf("الكل", "ألعاب الذكاء والتركيز", "ألعاب الكلمات والألغاز")
    val filteredGames = remember(selectedFilter) {
        if (selectedFilter == "الكل") EducationalContentData.games
        else EducationalContentData.games.filter { it.category == selectedFilter }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 700.dp) 2 else 1

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        title = "الألعاب التعليمية والذهنية",
                        subtitle = "8 ألعاب كاملة بمستويات سهل ومتوسط وصعب ومؤقت مع حفظ أعلى نتيجة محلياً"
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filters.forEach { label ->
                            FilterChip(
                                selected = selectedFilter == label,
                                onClick = { onFilterChange(label) },
                                label = {
                                    Text(text = label, style = MaterialTheme.typography.labelMedium)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NexaTheme.colors.goldContainer,
                                    selectedLabelColor = NexaTheme.colors.onGoldContainer
                                ),
                                modifier = Modifier.testTag("game_filter_$label")
                            )
                        }
                    }
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    AdaptiveChunkedGrid(
                        items = filteredGames,
                        columns = columns,
                        horizontalSpacing = 12.dp,
                        verticalSpacing = 12.dp
                    ) { game ->
                        GamePreviewCard(
                            game = game,
                            bestLabel = gameBestScoreLabel(game.type, preferences),
                            onClick = { onOpenGame(game.type) }
                        )
                    }
                }
            }

            item {
                AdBannerSlot(
                    placement = AdPlacement.GAMES_LIST,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item { NexaFooter(onOpenInfo = onOpenInfo) }
        }
    }
}

@Composable
fun ChallengesTabScreen(
    preferences: UserPreferences,
    onStartDaily: () -> Unit,
    onOpenQuiz: (String) -> Unit,
    onOpenGame: (GameType) -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenInfo: (InfoPageType) -> Unit,
    modifier: Modifier = Modifier
) {
    val todayKey = QuizData.todayKey()
    val doneToday = preferences.lastDailyDate == todayKey
    val randomQuiz = remember { QuizData.quizSets.random() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = "مركز التحديات",
                    subtitle = "تحديات يومية ومتنوعة لتنشيط ذهنك يومياً"
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = NavyPrimary,
                    border = BorderStroke(1.5.dp, GoldBright.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(NavyDeep, NavyPrimary)))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (doneToday) Icons.Rounded.CheckCircle else Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "تحدي اليوم",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = if (doneToday) "أكملته اليوم بنجاح!" else "متاح الآن — 5 أسئلة مختلطة",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyanBright
                                )
                            }
                        }
                        Text(
                            text = "أسئلة التحدي اليومي تتغير تلقائياً حسب تاريخ اليوم وتُحفظ نتيجتك محلياً على جهازك فقط.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                        Button(
                            onClick = onStartDaily,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldBright,
                                contentColor = NavyDeep
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("challenges_start_daily_button")
                        ) {
                            Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (doneToday) "إعادة تحدي اليوم" else "ابدأ تحدي اليوم الآن",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Live XP, Level & Achievements Progress Card
        item {
            ProgressSummaryCard(
                preferences = preferences,
                onOpenAchievements = onOpenAchievements,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Local Progress Summary (NO login, NO cloud, local prefs only)
        item {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LocalStatTile(
                    value = "${preferences.bestDailyScore}/5",
                    label = "أفضل نتيجة يومية محلية",
                    modifier = Modifier.weight(1f)
                )
                LocalStatTile(
                    value = preferences.completedQuizzesCount.toString(),
                    label = "اختبارات مكتملة على جهازك",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(title = "تحديات سريعة إضافية")
                QuickChallengeRow(
                    icon = Icons.Rounded.Shuffle,
                    title = "اختبار عشوائي سريع",
                    subtitle = "جرّب قسم «${randomQuiz.title}» الآن",
                    buttonLabel = "ابدأ",
                    onClick = { onOpenQuiz(randomQuiz.id) }
                )
                QuickChallengeRow(
                    icon = Icons.Rounded.Extension,
                    title = "تحدي الألغاز الذكية",
                    subtitle = "${EducationalContentData.riddles.size} ألغاز عربية شيّقة مع تلميحات",
                    buttonLabel = "العب",
                    onClick = { onOpenGame(GameType.RIDDLES) }
                )
                QuickChallengeRow(
                    icon = Icons.Rounded.Translate,
                    title = "تحدي ترتيب الحروف",
                    subtitle = "${EducationalContentData.wordScrambles.size} كلمات عربية لإعادة تركيبها",
                    buttonLabel = "العب",
                    onClick = { onOpenGame(GameType.WORD_SCRAMBLE) }
                )
            }
        }

        item { NexaFooter(onOpenInfo = onOpenInfo) }
    }
}

@Composable
private fun LocalStatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = NexaTheme.colors.cyan
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickChallengeRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    buttonLabel: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NexaTheme.colors.cyanContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = NexaTheme.colors.cyan,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TagPill(
                text = buttonLabel,
                bgColor = NexaTheme.colors.goldContainer,
                textColor = NexaTheme.colors.onGoldContainer
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArticlesTabScreen(
    onOpenArticle: (String) -> Unit,
    onOpenFacts: () -> Unit,
    onOpenInfo: (InfoPageType) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("الكل") }

    val categories = com.example.data.ArticlesCatalogData.categories
    val filterChips = remember(categories) {
        buildList {
            add("الكل")
            categories.forEach { add(it.title) }
            add("مقالات عامة إضافية")
        }
    }

    val allArticles = remember { com.example.data.ArticlesCatalogData.allReadableArticles }
    val filtered = remember(selectedFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        allArticles.filter { article ->
            val matchedCategory = categories.firstOrNull { it.title == selectedFilter }
            val matchesFilter = when {
                selectedFilter == "الكل" -> true
                matchedCategory != null -> article.categoryId == matchedCategory.id
                selectedFilter == "مقالات عامة إضافية" -> article.categoryId.isBlank()
                else -> article.category == selectedFilter
            }
            val matchesQuery = q.isEmpty() ||
                article.title.lowercase().contains(q) ||
                article.summary.lowercase().contains(q) ||
                article.category.lowercase().contains(q) ||
                article.sections.any {
                    it.heading.lowercase().contains(q) || it.body.lowercase().contains(q)
                }
            matchesFilter && matchesQuery
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val catColumns = if (maxWidth >= 900.dp) 4 else if (maxWidth >= 680.dp) 3 else 2

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header + Search Input
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        title = "المقالات والمعرفة",
                        subtitle = "مكتبة عربية منظمة ببحث فوري وتصنيفات واضحة للقراءة المريحة"
                    )

                    androidx.compose.material3.OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("ابحث في عناوين ومحتوى المقالات...") },
                        leadingIcon = {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Rounded.Search,
                                contentDescription = "بحث"
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                androidx.compose.material3.IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = androidx.compose.material.icons.Icons.Rounded.Clear,
                                        contentDescription = "مسح البحث"
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("articles_search_input")
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenFacts),
                        shape = RoundedCornerShape(16.dp),
                        color = NexaTheme.colors.cyanContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = "الحقائق التعليمية",
                                tint = NexaTheme.colors.gold,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "مكتبة الحقائق التعليمية",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NexaTheme.colors.onCyanContainer
                                )
                                Text(
                                    text = "تصفح ${EducationalContentData.facts.size} حقيقة واحفظ المفضل منها محلياً",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexaTheme.colors.onCyanContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // 7 Structured Article Categories Grid
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        title = "تصنيفات المقالات",
                        subtitle = "جميع التصنيفات السبعة متاحة الآن — 35 مقالاً معمّقاً بالإضافة إلى 8 مقالات تعليمية"
                    )
                    AdaptiveChunkedGrid(
                        items = categories,
                        columns = catColumns,
                        horizontalSpacing = 10.dp,
                        verticalSpacing = 10.dp
                    ) { category ->
                        ArticleCategoryCard(
                            category = category,
                            isSelected = selectedFilter == category.title,
                            onClick = {
                                selectedFilter = if (selectedFilter == category.title) "الكل" else category.title
                            }
                        )
                    }
                }
            }

            // Filter Chips
            item {
                FlowRow(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filterChips.forEach { chipLabel ->
                        FilterChip(
                            selected = selectedFilter == chipLabel,
                            onClick = { selectedFilter = chipLabel },
                            label = { Text(text = chipLabel, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NexaTheme.colors.cyanContainer,
                                selectedLabelColor = NexaTheme.colors.onCyanContainer
                            ),
                            modifier = Modifier.testTag("article_filter_$chipLabel")
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateBox(
                        icon = androidx.compose.material.icons.Icons.Rounded.SearchOff,
                        title = "لا توجد مقالات مطابقة",
                        description = "جرّب كلمات بحث أخرى أو اختر تصنيف «الكل» لعرض جميع المقالات."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { article ->
                    ArticlePreviewCard(
                        article = article,
                        onClick = { onOpenArticle(article.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            item {
                AdBannerSlot(
                    placement = AdPlacement.ARTICLES_LIST,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item { NexaFooter(onOpenInfo = onOpenInfo) }
        }
    }
}

@Composable
private fun ArticleCategoryCard(
    category: com.example.data.ArticleCategoryInfo,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val active = category.isActive
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("article_cat_${category.id}"),
        shape = MaterialTheme.shapes.medium,
        color = when {
            isSelected -> NexaTheme.colors.cyanContainer
            active -> MaterialTheme.colorScheme.surface
            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
        },
        border = BorderStroke(
            width = if (isSelected || active) 1.4.dp else 1.dp,
            color = if (isSelected) NexaTheme.colors.cyan else if (active) category.accentColor.copy(alpha = 0.8f) else NexaTheme.colors.cardBorder.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            category.accentColor.copy(
                                alpha = if (active) (if (NexaTheme.colors.isDark) 0.24f else 0.14f) else 0.08f
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = com.example.ui.components.articleCategoryIcon(category.id),
                        contentDescription = category.title,
                        tint = if (active) category.accentColor else category.accentColor.copy(alpha = 0.55f),
                        modifier = Modifier.size(21.dp)
                    )
                }
                TagPill(
                    text = "${category.articles.size} مقالات",
                    bgColor = NexaTheme.colors.successContainer,
                    textColor = NexaTheme.colors.success
                )
            }
            Text(
                text = category.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = category.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

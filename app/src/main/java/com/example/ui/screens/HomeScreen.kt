package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EducationalContentData
import com.example.data.QuizData
import com.example.model.AdPlacement
import com.example.model.GameType
import com.example.model.InfoPageType
import com.example.model.MainTab
import com.example.model.SectionCardItem
import com.example.model.UserPreferences
import com.example.ui.components.AdBannerSlot
import com.example.ui.components.ArticlePreviewCard
import com.example.ui.components.CategorySectionCard
import com.example.ui.components.GamePreviewCard
import com.example.ui.components.NexaFooter
import com.example.ui.components.QuizPreviewCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TagPill
import com.example.ui.theme.CyanBright
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NexaTheme
import com.example.ui.theme.PureWhite

@Composable
fun HomeScreen(
    preferences: UserPreferences,
    onStartDailyChallenge: () -> Unit,
    onSelectTab: (MainTab) -> Unit,
    onSectionClick: (SectionCardItem) -> Unit,
    onOpenQuiz: (String) -> Unit,
    onOpenGame: (GameType) -> Unit,
    onOpenArticle: (String) -> Unit,
    onOpenFacts: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenInfo: (InfoPageType) -> Unit,
    modifier: Modifier = Modifier
) {
    val todayKey = QuizData.todayKey()
    val dailyDoneToday = preferences.lastDailyDate == todayKey
    val popularQuizzes = QuizData.quizSets.filter { it.isPopular }
    val latestArticles = com.example.data.ArticlesCatalogData.allReadableArticles.take(3)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp
        val sectionColumns = if (maxWidth >= 900.dp) 5 else if (isWide) 3 else 2
        val gameColumns = if (isWide) 2 else 1

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 0.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Hero Banner
            item {
                HeroBannerCard(
                    onStartChallenge = onStartDailyChallenge,
                    onExploreQuizzes = { onSelectTab(MainTab.QUIZZES) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 1b. Live Progress & Achievements Summary Card
            item {
                ProgressSummaryCard(
                    preferences = preferences,
                    onOpenAchievements = onOpenAchievements,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 2. All 10 Clickable Section Cards
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        title = "استكشف الأقسام التعليمية",
                        subtitle = "10 أقسام معرفية وتفاعلية جاهزة للتعلم الفوري"
                    )
                    AdaptiveChunkedGrid(
                        items = EducationalContentData.sections,
                        columns = sectionColumns,
                        horizontalSpacing = 12.dp,
                        verticalSpacing = 12.dp
                    ) { section ->
                        CategorySectionCard(
                            item = section,
                            onClick = { onSectionClick(section) }
                        )
                    }
                }
            }

            // 3. Controlled Banner Ad Slot 1 (inactive while AdConfig.adsEnabled = false)
            item {
                AdBannerSlot(
                    placement = AdPlacement.HOME_TOP,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 4. Popular Quizzes
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        title = "الاختبارات الأكثر شعبية",
                        subtitle = "اختبر معرفتك مع شرح فوري لكل إجابة",
                        actionText = "عرض الكل",
                        onActionClick = { onSelectTab(MainTab.QUIZZES) }
                    )
                    popularQuizzes.forEach { quiz ->
                        QuizPreviewCard(
                            quiz = quiz,
                            bestScore = preferences.quizBestScores[quiz.id],
                            onClick = { onOpenQuiz(quiz.id) }
                        )
                    }
                }
            }

            // 5. Daily Challenge Highlight
            item {
                DailyChallengeBanner(
                    doneToday = dailyDoneToday,
                    lastScore = preferences.lastDailyScore,
                    bestScore = preferences.bestDailyScore,
                    onStartDaily = onStartDailyChallenge,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 6. Featured Interactive Games
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        title = "الألعاب المميزة",
                        subtitle = "ألعاب ذكاء وذاكرة وكلمات تفاعلية بالكامل",
                        actionText = "جميع الألعاب",
                        onActionClick = { onSelectTab(MainTab.GAMES) }
                    )
                    AdaptiveChunkedGrid(
                        items = EducationalContentData.games,
                        columns = gameColumns,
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

            // 7. Latest Articles
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        title = "أحدث المقالات",
                        subtitle = "قراءات عربية مركزة لتنمية مهارات التعلم والتفكير",
                        actionText = "المقالات",
                        onActionClick = { onSelectTab(MainTab.ARTICLES) }
                    )
                    ArticleEditorialSpotlight(onOpenFacts = onOpenFacts)
                    latestArticles.forEach { article ->
                        ArticlePreviewCard(
                            article = article,
                            onClick = { onOpenArticle(article.id) }
                        )
                    }
                }
            }

            // 8. Why Nexa World
            item {
                WhyNexaWorldSection(modifier = Modifier.padding(horizontal = 16.dp))
            }

            // 9. Honest Real Content Stats (NO fake user/visit numbers)
            item {
                RealContentStatsSection(
                    isWide = isWide,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 10. Controlled Banner Ad Slot 2 (inactive while AdConfig.adsEnabled = false)
            item {
                AdBannerSlot(
                    placement = AdPlacement.HOME_BOTTOM,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 11. Footer
            item {
                NexaFooter(onOpenInfo = onOpenInfo)
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    onStartChallenge: () -> Unit,
    onExploreQuizzes: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(NavyDeep)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_banner_1798048060624),
            contentDescription = "خلفية تعليمية لمنصة Nexa World",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            NavyDeep.copy(alpha = 0.72f),
                            NavyPrimary.copy(alpha = 0.88f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(CyanBright.copy(alpha = 0.2f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.brand_slogan),
                    style = MaterialTheme.typography.labelMedium,
                    color = PureWhite
                )
            }

            Text(
                text = "Nexa World",
                style = MaterialTheme.typography.displayLarge,
                color = PureWhite
            )

            Text(
                text = stringResource(R.string.hero_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = PureWhite.copy(alpha = 0.92f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onStartChallenge,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldBright,
                        contentColor = NavyDeep
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("hero_start_challenge_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_start_challenge),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onExploreQuizzes,
                    border = BorderStroke(1.2.dp, CyanBright.copy(alpha = 0.8f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("hero_explore_quizzes_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_explore_quizzes),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyChallengeBanner(
    doneToday: Boolean,
    lastScore: Int,
    bestScore: Int,
    onStartDaily: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onStartDaily)
            .testTag("home_daily_challenge_card"),
        shape = RoundedCornerShape(22.dp),
        color = NavyPrimary,
        border = BorderStroke(1.5.dp, GoldBright.copy(alpha = 0.65f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(NavyDeep, Color(0xFF12366B))
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GoldBright.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (doneToday) Icons.Rounded.CheckCircle else Icons.Rounded.CalendarToday,
                                contentDescription = "تحدي اليوم",
                                tint = GoldBright,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "تحدي اليوم",
                                style = MaterialTheme.typography.headlineSmall,
                                color = PureWhite
                            )
                            Text(
                                text = "5 أسئلة متنوعة تتجدد تلقائياً كل يوم",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyanBright
                            )
                        }
                    }
                    if (bestScore > 0) {
                        TagPill(
                            text = "الأفضل: $bestScore/5",
                            bgColor = GoldBright.copy(alpha = 0.22f),
                            textColor = GoldBright
                        )
                    }
                }

                Text(
                    text = if (doneToday) {
                        "أكملت تحدي اليوم بنتيجة $lastScore من 5! يمكنك إعادة المحاولة لتثبيت معلوماتك."
                    } else {
                        "اختبر تركيزك ومعلوماتك في تحدي اليوم السريع — بدون تسجيل دخول ونتيجتك تُحفظ محلياً."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = PureWhite.copy(alpha = 0.88f)
                )

                Button(
                    onClick = onStartDaily,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanBright,
                        contentColor = NavyDeep
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = if (doneToday) "أعد تحدي اليوم" else "ابدأ تحدي اليوم",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun ArticleEditorialSpotlight(
    onOpenFacts: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(156.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenFacts)
            .testTag("home_facts_spotlight_card")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_knowledge_art_1798048060954),
            contentDescription = "بطاقة الحقائق التعليمية",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            NavyDeep.copy(alpha = 0.88f),
                            NavyPrimary.copy(alpha = 0.45f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TagPill(
                text = "حقيقة سريعة كل يوم",
                bgColor = GoldBright,
                textColor = NavyDeep
            )
            Text(
                text = "مكتبة المعلومات والحقائق",
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite
            )
            Text(
                text = "تصفح ${EducationalContentData.facts.size} حقيقة تعليمية واحفظ ما يهمك محلياً",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun WhyNexaWorldSection(modifier: Modifier = Modifier) {
    val pillars = listOf(
        Triple(Icons.Rounded.Verified, "محتوى عربي منظم", "أسئلة ومقالات مصاغة بعناية مع شرح واضح لكل إجابة."),
        Triple(Icons.Rounded.OfflineBolt, "يعمل محلياً وبسرعة", "لا يحتاج قواعد بيانات أو اتصالات خارجية لبدء التعلم."),
        Triple(Icons.Rounded.LockOpen, "بدون تسجيل دخول", "خصوصية كاملة دون جمع بيانات شخصية أو حسابات."),
        Triple(Icons.Rounded.Bolt, "تصميم مريح وسلس", "متجاوب للهاتف والحاسوب مع وضع ليلي ونهاري محفوظ.")
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            title = "لماذا Nexa World؟",
            subtitle = "منصة معرفية هادئة تضع التعلم في المقدمة"
        )
        AdaptiveChunkedGrid(
            items = pillars,
            columns = 2,
            horizontalSpacing = 12.dp,
            verticalSpacing = 12.dp
        ) { (icon, title, desc) ->
            WhyPillarCard(icon = icon, title = title, description = desc)
        }
    }
}

@Composable
private fun WhyPillarCard(
    icon: ImageVector,
    title: String,
    description: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(NexaTheme.colors.cyanContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = NexaTheme.colors.cyan,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RealContentStatsSection(
    isWide: Boolean,
    modifier: Modifier = Modifier
) {
    // Strictly genuine counts derived directly from bundled app content — zero fake visits or users!
    val stats = listOf(
        Pair(EducationalContentData.sections.size.toString(), "قسم تعليمي"),
        Pair(QuizData.allQuestions.size.toString(), "سؤال تفاعلي"),
        Pair(EducationalContentData.games.size.toString(), "ألعاب ذكاء"),
        Pair(com.example.data.ArticlesCatalogData.allReadableArticles.size.toString(), "مقال تعليمي"),
        Pair(EducationalContentData.facts.size.toString(), "حقيقة معرفية"),
        Pair((EducationalContentData.riddles.size + EducationalContentData.wordScrambles.size).toString(), "لغز وكلمة")
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            title = "محتوى المنصة بالأرقام الحقيقية",
            subtitle = "إحصائيات فعلية للمحتوى المتاح حالياً داخل Nexa World دون أرقام زيارات أو مستخدمين وهمية"
        )
        AdaptiveChunkedGrid(
            items = stats,
            columns = if (isWide) 6 else 3,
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
                        style = MaterialTheme.typography.headlineMedium,
                        color = NexaTheme.colors.cyan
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                contentDescription = null,
                tint = NexaTheme.colors.gold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "تُحتسب هذه الأرقام تلقائياً من المحتوى المضمن في التطبيق.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun <T> AdaptiveChunkedGrid(
    items: List<T>,
    columns: Int,
    horizontalSpacing: androidx.compose.ui.unit.Dp,
    verticalSpacing: androidx.compose.ui.unit.Dp,
    content: @Composable (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(verticalSpacing)) {
        items.chunked(columns).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(horizontalSpacing)
            ) {
                rowItems.forEach { item ->
                    Box(modifier = Modifier.weight(1f)) {
                        content(item)
                    }
                }
                repeat(columns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

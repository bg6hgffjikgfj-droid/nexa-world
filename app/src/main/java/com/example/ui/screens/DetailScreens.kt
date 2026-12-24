package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.example.model.SeoMetadata
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ArticlesCatalogData
import com.example.data.EducationalContentData
import com.example.data.QuizData
import com.example.data.StandaloneQuizData
import com.example.ui.components.articleCategoryIcon
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.model.AdPlacement
import com.example.model.GameType
import com.example.model.InfoPageType
import com.example.model.SectionCardItem
import com.example.ui.components.AdBannerSlot
import com.example.ui.components.ArticlePreviewCard
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.GamePreviewCard
import com.example.ui.components.QuizPreviewCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.TagPill
import com.example.ui.theme.NexaTheme

@Composable
fun ArticleReaderScreen(
    articleId: String,
    onBack: () -> Unit,
    onOpenArticle: (String) -> Unit = {},
    onOpenQuiz: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val article = remember(articleId) {
        ArticlesCatalogData.findArticleById(articleId)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(title = "قراءة المقال", onBack = onBack)

        if (article == null) {
            EmptyStateBox(
                title = "المقال غير موجود",
                description = "عذراً، تعذر العثور على هذا المقال حالياً."
            )
            return
        }

        val wordCount = remember(article.id) { ArticlesCatalogData.countWords(article) }
        val relatedArticles = remember(article.id) { ArticlesCatalogData.getRelatedArticles(article, limit = 3) }
        val relatedQuizzes = remember(article.id) {
            article.relatedQuizIds.mapNotNull { id -> QuizData.getQuizById(id) }
        }
        val coverResId = when (article.imageKey) {
            "science" -> R.drawable.img_articles_science_1798057198467
            "tech_ai" -> R.drawable.img_articles_ai_tech_1798057200070
            else -> null
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cover banner (local drawable if available, otherwise rich gradient + category icon)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(NavyDeep, NavyPrimary)
                        )
                    )
            ) {
                if (coverResId != null) {
                    val articleMeta = remember(article.id) { SeoMetadata.metaForArticle(article) }
                    Image(
                        painter = painterResource(id = coverResId),
                        contentDescription = articleMeta.imageAlt,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        NavyDeep.copy(alpha = 0.18f),
                                        NavyDeep.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                } else {
                    Icon(
                        imageVector = articleCategoryIcon(article.categoryId),
                        contentDescription = article.category,
                        tint = PureWhite.copy(alpha = 0.22f),
                        modifier = Modifier
                            .size(96.dp)
                            .align(Alignment.Center)
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TagPill(
                        text = article.category,
                        bgColor = GoldBright,
                        textColor = NavyDeep
                    )
                    TagPill(
                        text = "$wordCount كلمة",
                        bgColor = NavyDeep.copy(alpha = 0.75f),
                        textColor = PureWhite
                    )
                }
            }

            // Meta row + share button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${article.readMinutes} دقائق قراءة • ${article.publishDate}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = {
                        val shareText = SeoMetadata.shareFormattedText(article)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, article.title)
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(intent, "مشاركة المقال"))
                        }
                    },
                    modifier = Modifier.testTag("article_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "مشاركة المقال",
                        tint = NexaTheme.colors.cyan
                    )
                }
            }

            // Title (H1) & short description
            Text(
                text = article.title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )

            Text(
                text = article.summary,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Main article body with intro paragraphs & structured subheadings
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    article.paragraphs.forEach { para ->
                        Text(
                            text = para,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    article.sections.forEach { section ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(20.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(NexaTheme.colors.cyan)
                                )
                                Text(
                                    text = section.heading,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.semantics { heading() }
                                )
                            }
                            Text(
                                text = section.body,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Key Takeaway
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NexaTheme.colors.goldContainer,
                border = BorderStroke(1.dp, NexaTheme.colors.gold.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = NexaTheme.colors.onGoldContainer
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "الخلاصة التعليمية",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = NexaTheme.colors.onGoldContainer,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = article.keyTakeaway,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NexaTheme.colors.onGoldContainer
                        )
                    }
                }
            }

            // Primary Share CTA
            Button(
                onClick = {
                    val shareText = SeoMetadata.shareFormattedText(article)
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, article.title)
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(intent, "مشاركة المقال"))
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldBright,
                    contentColor = NavyDeep
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("article_share_cta_button")
            ) {
                Icon(imageVector = Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("مشاركة المقال", style = MaterialTheme.typography.labelLarge)
            }

            // Related Quizzes
            if (relatedQuizzes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "اختبارات ذات صلة",
                        subtitle = "ثبّت ما قرأته باختبار تفاعلي سريع واكسب نقاط XP"
                    )
                    relatedQuizzes.forEach { quiz ->
                        QuizPreviewCard(
                            quiz = quiz,
                            onClick = { onOpenQuiz(quiz.id) }
                        )
                    }
                }
            }

            // Suggested Related Articles
            if (relatedArticles.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "مقالات مقترحة ذات صلة",
                        subtitle = "تابع القراءة في موضوعات قريبة"
                    )
                    relatedArticles.forEach { related ->
                        ArticlePreviewCard(
                            article = related,
                            onClick = { onOpenArticle(related.id) }
                        )
                    }
                }
            }

            AdBannerSlot(placement = AdPlacement.ARTICLE_FOOTER)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FactsLibraryScreen(
    bookmarkedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val topics = remember {
        listOf("الكل", "المحفوظات") + EducationalContentData.facts.map { it.topic }.distinct()
    }
    var selectedTopic by remember { mutableStateOf("الكل") }

    val filteredFacts = remember(selectedTopic, bookmarkedIds) {
        when (selectedTopic) {
            "الكل" -> EducationalContentData.facts
            "المحفوظات" -> EducationalContentData.facts.filter { bookmarkedIds.contains(it.id) }
            else -> EducationalContentData.facts.filter { it.topic == selectedTopic }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(title = "المعلومات والحقائق التعليمية", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    topics.forEach { topic ->
                        FilterChip(
                            selected = selectedTopic == topic,
                            onClick = { selectedTopic = topic },
                            label = {
                                Text(
                                    text = if (topic == "المحفوظات") "المحفوظات (${bookmarkedIds.size})" else topic,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NexaTheme.colors.cyanContainer,
                                selectedLabelColor = NexaTheme.colors.onCyanContainer
                            )
                        )
                    }
                }
            }

            if (filteredFacts.isEmpty()) {
                item {
                    EmptyStateBox(
                        icon = Icons.Rounded.Bookmark,
                        title = stringResource(R.string.empty_bookmarks_title),
                        description = stringResource(R.string.empty_bookmarks_desc)
                    )
                }
            } else {
                items(filteredFacts, key = { it.id }) { fact ->
                    val isSaved = bookmarkedIds.contains(fact.id)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, top = 12.dp, bottom = 14.dp, end = 6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TagPill(
                                    text = fact.topic,
                                    bgColor = NexaTheme.colors.goldContainer,
                                    textColor = NexaTheme.colors.onGoldContainer
                                )
                                Text(
                                    text = fact.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = fact.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            BookmarkIconButton(
                                isBookmarked = isSaved,
                                onClick = { onToggleBookmark(fact.id) },
                                modifier = Modifier.testTag("bookmark_fact_${fact.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onSectionClick: (SectionCardItem) -> Unit,
    onOpenQuiz: (String) -> Unit,
    onOpenGame: (GameType) -> Unit,
    onOpenArticle: (String) -> Unit,
    onOpenFacts: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var query by remember { mutableStateOf("") }
    val normalized = query.trim()
    val suggestions = listOf("العلوم", "التاريخ", "الذاكرة", "الحساب", "اللغة العربية", "الإنجليزية", "الفضاء")

    val matchingQuizzes = remember(normalized) {
        if (normalized.isEmpty()) emptyList()
        else (StandaloneQuizData.categories.mapNotNull { it.quizSet } + QuizData.quizSets).filter { quiz ->
            quiz.title.contains(normalized, true) ||
                quiz.category.contains(normalized, true) ||
                quiz.description.contains(normalized, true) ||
                quiz.questions.any { it.question.contains(normalized, true) }
        }
    }
    val matchingGames = remember(normalized) {
        if (normalized.isEmpty()) emptyList()
        else EducationalContentData.games.filter {
            it.title.contains(normalized, true) ||
                it.category.contains(normalized, true) ||
                it.description.contains(normalized, true) ||
                it.skillTag.contains(normalized, true)
        }
    }
    val matchingArticles = remember(normalized) {
        if (normalized.isEmpty()) emptyList()
        else ArticlesCatalogData.allReadableArticles.filter {
            it.title.contains(normalized, true) ||
                it.category.contains(normalized, true) ||
                it.summary.contains(normalized, true)
        }
    }
    val matchingFacts = remember(normalized) {
        if (normalized.isEmpty()) emptyList()
        else EducationalContentData.facts.filter {
            it.title.contains(normalized, true) ||
                it.topic.contains(normalized, true) ||
                it.body.contains(normalized, true)
        }
    }
    val matchingRiddles = remember(normalized) {
        if (normalized.isEmpty()) emptyList()
        else EducationalContentData.riddles.filter {
            it.question.contains(normalized, true) ||
                it.answer.contains(normalized, true)
        }
    }
    val matchingSections = remember(normalized) {
        if (normalized.isEmpty()) EducationalContentData.sections
        else emptyList()
    }

    val hasResults = matchingQuizzes.isNotEmpty() ||
        matchingGames.isNotEmpty() ||
        matchingArticles.isNotEmpty() ||
        matchingFacts.isNotEmpty() ||
        matchingRiddles.isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(title = "البحث في Nexa World", onBack = onBack)

        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث عن اختبار، سؤال، لعبة، مقال أو لغز...") },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(imageVector = Icons.Rounded.Clear, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NexaTheme.colors.cyan,
                    unfocusedBorderColor = NexaTheme.colors.cardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input_field")
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                suggestions.forEach { term ->
                    FilterChip(
                        selected = normalized == term,
                        onClick = { query = term },
                        label = { Text(term, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NexaTheme.colors.cyanContainer,
                            selectedLabelColor = NexaTheme.colors.onCyanContainer
                        )
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (normalized.isEmpty()) {
                item {
                    SectionHeader(
                        title = "تصفح سريع للأقسام",
                        subtitle = "اكتب كلمة أو اختر اقتراحاً للبحث الفوري"
                    )
                }
                items(matchingSections, key = { it.id }) { section ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSectionClick(section) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = com.example.ui.components.sectionIcon(section.id),
                                contentDescription = section.title,
                                tint = section.accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(section.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(section.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            } else if (!hasResults) {
                item {
                    EmptyStateBox(
                        icon = Icons.Rounded.SearchOff,
                        title = stringResource(R.string.empty_search_title),
                        description = stringResource(R.string.empty_search_desc)
                    )
                }
            } else {
                if (matchingQuizzes.isNotEmpty()) {
                    item { SectionHeader(title = "الاختبارات (${matchingQuizzes.size})") }
                    items(matchingQuizzes, key = { "q_${it.id}" }) { quiz ->
                        QuizPreviewCard(quiz = quiz, onClick = { onOpenQuiz(quiz.id) })
                    }
                }
                if (matchingGames.isNotEmpty()) {
                    item { SectionHeader(title = "الألعاب (${matchingGames.size})") }
                    items(matchingGames, key = { "g_${it.id}" }) { game ->
                        GamePreviewCard(game = game, onClick = { onOpenGame(game.type) })
                    }
                }
                if (matchingRiddles.isNotEmpty()) {
                    item { SectionHeader(title = "الألغاز (${matchingRiddles.size})") }
                    items(matchingRiddles, key = { "r_${it.id}" }) { riddle ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenGame(GameType.RIDDLES) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.7f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                TagPill(
                                    text = "لغز ذكي",
                                    bgColor = NexaTheme.colors.goldContainer,
                                    textColor = NexaTheme.colors.onGoldContainer
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(riddle.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                if (matchingArticles.isNotEmpty()) {
                    item { SectionHeader(title = "المقالات (${matchingArticles.size})") }
                    items(matchingArticles, key = { "a_${it.id}" }) { article ->
                        ArticlePreviewCard(article = article, onClick = { onOpenArticle(article.id) })
                    }
                }
                if (matchingFacts.isNotEmpty()) {
                    item { SectionHeader(title = "الحقائق (${matchingFacts.size})") }
                    items(matchingFacts, key = { "f_${it.id}" }) { fact ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenFacts),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.7f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                TagPill(
                                    text = fact.topic,
                                    bgColor = NexaTheme.colors.goldContainer,
                                    textColor = NexaTheme.colors.onGoldContainer
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(fact.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(fact.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoPageScreen(
    pageType: InfoPageType,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val (icon, sections) = remember(pageType) {
        when (pageType) {
            InfoPageType.ABOUT -> Icons.Rounded.Verified to listOf(
                "عن Nexa World" to "Nexa World تطبيق تعليمي وثقافي باللغة العربية يعمل بواجهة RTL مريحة، صُمم ليجمع التعلم اليومي والتحديات الذهنية في مكان واحد دون تسجيل دخول أو تعقيد.",
                "المحتوى الفعلي المتاح الآن" to "يضم التطبيق 7 تصنيفات مقالات مكتملة بمجموع 43 مقالاً قابلاً للقراءة، و6 اختبارات سريعة وتحدي يومي و6 تصنيفات اختبارات مستقلة مفعلة، بالإضافة إلى 8 ألعاب ذهنية كاملة، ومكتبة حقائق تعليمية، ونظام نقاط XP والمستويات و9 شارات إنجاز.",
                "العمل المحلي والاستقلالية" to "يعمل التطبيق محلياً بالكامل دون Firebase أو خوادم خارجية أو قواعد بيانات سحابية أو مفاتيح سرية، مع حفظ التقدم والتفضيلات على جهازك فقط."
            )
            InfoPageType.PRIVACY -> Icons.Rounded.Lock to listOf(
                "عدم جمع البيانات الشخصية" to "لا يطلب Nexa World إنشاء حساب أو تسجيل دخول، ولا يجمع الاسم أو البريد الإلكتروني أو رقم الهاتف أو الموقع الجغرافي أو أي بيانات تعريفية شخصية.",
                "البيانات المحفوظة محلياً فقط" to "تُحفظ تفضيلات المظهر والمؤقت، والحقائق المفضلة، وأفضل نتائج الاختبارات والألعاب، ونقاط XP والمستوى والشارات وسلسلة الأيام محلياً داخل جهازك باستخدام Android DataStore دون إرسالها لأي جهة خارجية.",
                "حالة الإعلانات والخدمات الخارجية" to "الإعداد المركزي للإعلانات (adsEnabled) مضبوط حالياً على الإيقاف، ولا توجد أي إعلانات أو متتبعات خارجية أو معرفات ناشر نشطة داخل التطبيق. لن تُفعل أي شبكة إعلانية مستقبلاً قبل موافقة المستخدم وتوفير تهيئة رسمية حقيقية.",
                "التحكم في بياناتك" to "يمكنك تصفية أو إعادة ضبط بياناتك المحلية وتقدمك التعليمي مباشرة من شاشة «تفضيلات التطبيق» أو عبر مسح بيانات التطبيق من إعدادات الجهاز."
            )
            InfoPageType.TERMS -> Icons.Rounded.OfflineBolt to listOf(
                "الاستخدام التعليمي الشخصي" to "جميع المقالات والاختبارات والألعاب والحقائق داخل Nexa World متاحة للاستخدام التعليمي والثقافي الشخصي بصورة مجانية حالياً.",
                "دقة المحتوى وحدود المسؤولية" to "نحرص على مراجعة المعلومات وتوضيح شروحات الاختبارات بأسلوب تعليمي مبسط. لا يُعد المحتوى بديلاً عن الاستشارات الطبية أو القانونية أو المهنية المتخصصة.",
                "الإعلانات وعدم وجود نوافذ مزعجة" to "لا يتضمن التطبيق نوافذ منبثقة مزعجة أو تحويلات تلقائية أو إعلانات تغطي أزرار الاختبارات أو الألعاب. أي مواضع Banner محجوزة برمجياً تبقى مخفية تماماً ما لم تُفعل بموافقة وإعداد رسمي.",
                "الاشتراكات والمدفوعات المستقبلية" to "لا يوجد نظام دفع أو اشتراك فعال في هذا الإصدار؛ البنود الهيكلية المخصصة لروابط الإحالة أو المحتوى المميز أو الاشتراكات الاختيارية معطلة بالكامل حالياً.",
                "تحديثات التطبيق" to "قد تتوسع الأقسام وتُضاف موضوعات أو مزايا جديدة في الإصدارات القادمة مع الحفاظ على وضوح هذه الشروط واحترام خصوصية المستخدم."
            )
            InfoPageType.COOKIES -> Icons.Rounded.Storage to listOf(
                "هل يستخدم Nexa World ملفات تعريف الارتباط (Cookies)؟" to "Nexa World تطبيق Android أصلي يعمل محلياً، وليس موقع متصفح يستخدم ملفات HTTP Cookies أو أدوات تتبع إعلانية عبر المواقع. لذلك لا تُنشأ أي ملفات تعريف ارتباط تسويقية أو خاصة بأطراف ثالثة.",
                "التخزين المحلي البديل المستخدم فعلياً" to "يستخدم التطبيق تخزيناً محلياً آمناً على الجهاز (Android DataStore Preferences) لحفظ إعداداتك الأساسية فقط: الوضع الليلي/النهاري، إعداد المؤقت، الحقائق المحفوظة، أعلى النتائج، نقاط XP والمستوى، وسلسلة أيام النشاط والشارات.",
                "حالة أدوات التتبع والإعلانات" to "لا توجد حالياً أي حزم تحليلات خارجية أو متتبعات إعلانية نشطة (adsEnabled = false). وفي حال إضافة أي شبكة إعلانية أو نسخة ويب مستقبلاً تحتاج إلى ملفات ارتباط أو معرفات إعلانية، فلن تُفعل إلا بعد موافقة صريحة وتحديث هذه السياسة.",
                "كيف تتحكم في التخزين المحلي؟" to "تبقى جميع البيانات المخزنة داخل جهازك فقط، ويمكنك حذفها أو إعادة ضبطها في أي وقت من شاشة «تفضيلات التطبيق» أو عبر إعدادات التخزين في نظام Android."
            )
            InfoPageType.CONTACT -> Icons.Rounded.MailOutline to listOf(
                "شفافية كاملة بدون وسائل اتصال وهمية" to "لأن Nexa World يعمل حالياً دون خوادم خارجية أو بريد استقبال مرتبط بالتطبيق، لم نضف نموذج إرسال شكلياً أو بريداً إلكترونياً مخترعاً لا يصل إليك فعلياً.",
                "كيف تشارك اقتراحاتك أو بلاغات الأخطاء؟" to "يمكنك التواصل مع ناشر التطبيق عبر قناة الدعم الرسمية المعتمدة في صفحة التطبيق على متجر النشر أو المنصة التي يستضيفها الناشر عند الإطلاق الرسمي.",
                "ما الذي يُفضل ذكره عند المراسلة مستقبلاً؟" to "لتسريع المساعدة، اذكر اسم القسم أو المقال أو الاختبار، ونوع الجهاز، ووصفاً مختصراً للملاحظة أو الخطأ دون إرسال أي بيانات شخصية حساسة."
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(title = pageType.title, onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = NexaTheme.colors.cyanContainer
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = pageType.title,
                        tint = NexaTheme.colors.cyan,
                        modifier = Modifier.size(32.dp)
                    )
                    Column {
                        Text(
                            text = pageType.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = NexaTheme.colors.onCyanContainer,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = stringResource(R.string.brand_slogan),
                            style = MaterialTheme.typography.bodySmall,
                            color = NexaTheme.colors.onCyanContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            sections.forEach { (heading, body) ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, NexaTheme.colors.cardBorder.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = heading,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

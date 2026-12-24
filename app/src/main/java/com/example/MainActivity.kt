package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppScreen
import com.example.model.InfoPageType
import com.example.model.MainTab
import com.example.ui.NexaViewModel
import com.example.ui.components.NexaLogoMark
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.ArticleReaderScreen
import com.example.ui.screens.ArticlesTabScreen
import com.example.ui.screens.ChallengesTabScreen
import com.example.ui.screens.FactsLibraryScreen
import com.example.ui.screens.GamePlayerScreen
import com.example.ui.screens.GamesTabScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InfoPageScreen
import com.example.ui.screens.LocalPreferencesScreen
import com.example.ui.screens.QuizRunnerScreen
import com.example.ui.screens.QuizzesTabScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.NexaTheme
import com.example.ui.theme.NexaWorldTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: NexaViewModel = viewModel()
            val prefs by viewModel.userPreferences.collectAsStateWithLifecycle()
            val currentDensity = LocalDensity.current

            NexaWorldTheme(darkTheme = prefs.isDarkMode) {
                CompositionLocalProvider(
                    LocalDensity provides Density(
                        density = currentDensity.density,
                        fontScale = currentDensity.fontScale * prefs.fontSizeOption.scale
                    )
                ) {
                    NexaAppRoot(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun NexaAppRoot(viewModel: NexaViewModel) {
    val prefs by viewModel.userPreferences.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val gamesFilter by viewModel.gamesFilter.collectAsStateWithLifecycle()
    val lastReward by viewModel.lastReward.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val isMainScreen = currentScreen is AppScreen.Main
    val activeTab = (currentScreen as? AppScreen.Main)?.tab

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isExpanded = maxWidth >= 840.dp

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = isMainScreen,
            drawerContent = {
                NexaDrawerContent(
                    activeTab = activeTab,
                    onSelectTab = { tab ->
                        scope.launch { drawerState.close() }
                        viewModel.selectTab(tab)
                    },
                    onOpenInfo = { page ->
                        scope.launch { drawerState.close() }
                        viewModel.openInfoPage(page)
                    },
                    onOpenSearch = {
                        scope.launch { drawerState.close() }
                        viewModel.openSearch()
                    },
                    onOpenSettings = {
                        scope.launch { drawerState.close() }
                        viewModel.openSettings()
                    },
                    onOpenAchievements = {
                        scope.launch { drawerState.close() }
                        viewModel.openAchievements()
                    },
                    isDarkMode = prefs.isDarkMode,
                    onToggleDarkMode = viewModel::toggleDarkMode
                )
            }
        ) {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    if (isMainScreen) {
                        NexaHeaderBar(
                            isExpanded = isExpanded,
                            activeTab = activeTab ?: MainTab.HOME,
                            isDarkMode = prefs.isDarkMode,
                            onMenuClick = { scope.launch { drawerState.open() } },
                            onLogoClick = { viewModel.selectTab(MainTab.HOME) },
                            onSelectTab = viewModel::selectTab,
                            onOpenAbout = { viewModel.openInfoPage(InfoPageType.ABOUT) },
                            onOpenAchievements = viewModel::openAchievements,
                            onSearchClick = viewModel::openSearch,
                            onToggleDarkMode = viewModel::toggleDarkMode
                        )
                    }
                },
                bottomBar = {
                    if (isMainScreen && !isExpanded) {
                        NexaBottomNavBar(
                            activeTab = activeTab ?: MainTab.HOME,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isMainScreen && isExpanded) {
                        NexaSideRail(
                            activeTab = activeTab ?: MainTab.HOME,
                            onSelectTab = viewModel::selectTab
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "screenTransition"
                        ) { screen ->
                            when (screen) {
                                is AppScreen.Main -> {
                                    when (screen.tab) {
                                        MainTab.HOME -> HomeScreen(
                                            preferences = prefs,
                                            onStartDailyChallenge = viewModel::openDailyChallenge,
                                            onSelectTab = viewModel::selectTab,
                                            onSectionClick = viewModel::handleSectionClick,
                                            onOpenQuiz = { id -> viewModel.openQuiz(id) },
                                            onOpenGame = viewModel::openGame,
                                            onOpenArticle = viewModel::openArticle,
                                            onOpenFacts = viewModel::openFactsLibrary,
                                            onOpenAchievements = viewModel::openAchievements,
                                            onOpenInfo = viewModel::openInfoPage
                                        )
                                        MainTab.QUIZZES -> QuizzesTabScreen(
                                            preferences = prefs,
                                            onOpenQuiz = { id -> viewModel.openQuiz(id) },
                                            onStartDaily = viewModel::openDailyChallenge,
                                            onOpenInfo = viewModel::openInfoPage
                                        )
                                        MainTab.GAMES -> GamesTabScreen(
                                            preferences = prefs,
                                            selectedFilter = gamesFilter,
                                            onFilterChange = viewModel::setGamesFilter,
                                            onOpenGame = viewModel::openGame,
                                            onOpenInfo = viewModel::openInfoPage
                                        )
                                        MainTab.CHALLENGES -> ChallengesTabScreen(
                                            preferences = prefs,
                                            onStartDaily = viewModel::openDailyChallenge,
                                            onOpenQuiz = { id -> viewModel.openQuiz(id) },
                                            onOpenGame = viewModel::openGame,
                                            onOpenAchievements = viewModel::openAchievements,
                                            onOpenInfo = viewModel::openInfoPage
                                        )
                                        MainTab.ARTICLES -> ArticlesTabScreen(
                                            onOpenArticle = viewModel::openArticle,
                                            onOpenFacts = viewModel::openFactsLibrary,
                                            onOpenInfo = viewModel::openInfoPage
                                        )
                                    }
                                }
                                is AppScreen.QuizRunner -> QuizRunnerScreen(
                                    quizId = screen.quizId,
                                    isDaily = screen.isDaily,
                                    autoShowExplanation = prefs.showExplanationAutomatically,
                                    savedBestScore = if (screen.isDaily) prefs.bestDailyScore else (prefs.quizBestScores[screen.quizId] ?: 0),
                                    lastReward = lastReward,
                                    onClearReward = viewModel::clearLastReward,
                                    onBack = viewModel::navigateBack,
                                    onQuizCompleted = viewModel::onQuizCompleted
                                )
                                is AppScreen.GamePlayer -> GamePlayerScreen(
                                    gameType = screen.gameType,
                                    preferences = prefs,
                                    lastReward = lastReward,
                                    onClearReward = viewModel::clearLastReward,
                                    onMemoryWon = viewModel::onMemoryWon,
                                    onStroopFinished = viewModel::onStroopFinished,
                                    onMathFinished = viewModel::onMathFinished,
                                    onGameCompleted = viewModel::onGameCompleted,
                                    onBack = viewModel::navigateBack
                                )
                                is AppScreen.ArticleReader -> ArticleReaderScreen(
                                    articleId = screen.articleId,
                                    onBack = viewModel::navigateBack,
                                    onOpenArticle = viewModel::openArticle,
                                    onOpenQuiz = { id -> viewModel.openQuiz(id) }
                                )
                                AppScreen.FactsLibrary -> FactsLibraryScreen(
                                    bookmarkedIds = prefs.bookmarkedFactIds,
                                    onToggleBookmark = viewModel::toggleFactBookmark,
                                    onBack = viewModel::navigateBack
                                )
                                AppScreen.Search -> SearchScreen(
                                    onBack = viewModel::navigateBack,
                                    onSectionClick = viewModel::handleSectionClick,
                                    onOpenQuiz = { id -> viewModel.openQuiz(id) },
                                    onOpenGame = viewModel::openGame,
                                    onOpenArticle = viewModel::openArticle,
                                    onOpenFacts = viewModel::openFactsLibrary
                                )
                                AppScreen.Settings -> LocalPreferencesScreen(
                                    preferences = prefs,
                                    onToggleDarkMode = viewModel::toggleDarkMode,
                                    onSelectFontSize = viewModel::setFontSizeOption,
                                    onToggleAutoExplanation = viewModel::setAutoExplanation,
                                    onResetLocalData = viewModel::resetLocalData,
                                    onBack = viewModel::navigateBack
                                )
                                AppScreen.Achievements -> AchievementsScreen(
                                    preferences = prefs,
                                    onBack = viewModel::navigateBack
                                )
                                is AppScreen.InfoPage -> InfoPageScreen(
                                    pageType = screen.pageType,
                                    onBack = viewModel::navigateBack
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NexaHeaderBar(
    isExpanded: Boolean,
    activeTab: MainTab,
    isDarkMode: Boolean,
    onMenuClick: () -> Unit,
    onLogoClick: () -> Unit,
    onSelectTab: (MainTab) -> Unit,
    onOpenAbout: () -> Unit,
    onOpenAchievements: () -> Unit,
    onSearchClick: () -> Unit,
    onToggleDarkMode: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = NexaTheme.colors.headerBackground,
        tonalElevation = 2.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier.testTag("header_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "فتح القائمة",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onLogoClick)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NexaLogoMark(sizeDp = 32)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Nexa World",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isExpanded) {
                            Text(
                                text = stringResource(R.string.brand_slogan),
                                style = MaterialTheme.typography.labelSmall,
                                color = NexaTheme.colors.cyan
                            )
                        }
                    }
                }

                if (isExpanded) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            TextButton(onClick = { onSelectTab(tab) }) {
                                Text(
                                    text = tab.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) NexaTheme.colors.cyan else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        TextButton(onClick = onOpenAbout) {
                            Text(
                                text = stringResource(R.string.nav_about),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                IconButton(
                    onClick = onOpenAchievements,
                    modifier = Modifier.testTag("header_achievements_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "إنجازاتي",
                        tint = NexaTheme.colors.gold
                    )
                }

                IconButton(
                    onClick = onSearchClick,
                    modifier = Modifier.testTag("header_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(R.string.nav_search),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = onToggleDarkMode,
                    modifier = Modifier.testTag("header_theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = if (isDarkMode) "تفعيل الوضع النهاري" else "تفعيل الوضع الليلي",
                        tint = if (isDarkMode) NexaTheme.colors.gold else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            HorizontalDivider(color = NexaTheme.colors.cardBorder.copy(alpha = 0.55f))
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean): ImageVector = when (tab) {
    MainTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    MainTab.QUIZZES -> if (selected) Icons.Rounded.Quiz else Icons.Outlined.Quiz
    MainTab.GAMES -> if (selected) Icons.Rounded.Extension else Icons.Outlined.Extension
    MainTab.CHALLENGES -> if (selected) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents
    MainTab.ARTICLES -> if (selected) Icons.AutoMirrored.Rounded.Article else Icons.AutoMirrored.Outlined.Article
}

@Composable
private fun NexaBottomNavBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = NexaTheme.colors.headerBackground,
        tonalElevation = 4.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        MainTab.entries.forEach { tab ->
            val selected = tab == activeTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tab.title
                    )
                },
                label = {
                    Text(
                        text = tab.title,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NexaTheme.colors.cyan,
                    selectedTextColor = NexaTheme.colors.cyan,
                    indicatorColor = NexaTheme.colors.cyanContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("bottom_tab_${tab.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun NexaSideRail(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationRail(
        containerColor = NexaTheme.colors.headerBackground
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        MainTab.entries.forEach { tab ->
            val selected = tab == activeTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tab.title
                    )
                },
                label = { Text(tab.title, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = NexaTheme.colors.cyan,
                    selectedTextColor = NexaTheme.colors.cyan,
                    indicatorColor = NexaTheme.colors.cyanContainer
                )
            )
        }
    }
}

@Composable
private fun NexaDrawerContent(
    activeTab: MainTab?,
    onSelectTab: (MainTab) -> Unit,
    onOpenInfo: (InfoPageType) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAchievements: () -> Unit,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .width(300.dp)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NexaLogoMark(sizeDp = 42)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Nexa World",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.brand_slogan),
                        style = MaterialTheme.typography.bodySmall,
                        color = NexaTheme.colors.cyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = NexaTheme.colors.cardBorder.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(6.dp))

            MainTab.entries.forEach { tab ->
                val selected = tab == activeTab
                NavigationDrawerItem(
                    label = { Text(tab.title, style = MaterialTheme.typography.titleSmall) },
                    icon = { Icon(tabIcon(tab, selected), contentDescription = null) },
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = NexaTheme.colors.cyanContainer,
                        selectedTextColor = NexaTheme.colors.onCyanContainer,
                        selectedIconColor = NexaTheme.colors.cyan
                    )
                )
            }

            NavigationDrawerItem(
                label = { Text(stringResource(R.string.nav_search), style = MaterialTheme.typography.titleSmall) },
                icon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                selected = false,
                onClick = onOpenSearch
            )

            NavigationDrawerItem(
                label = { Text("إنجازاتي والإحصائيات", style = MaterialTheme.typography.titleSmall) },
                icon = { Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = NexaTheme.colors.gold) },
                selected = false,
                onClick = onOpenAchievements,
                modifier = Modifier.testTag("drawer_achievements_item")
            )

            NavigationDrawerItem(
                label = { Text("التفضيلات المحلية", style = MaterialTheme.typography.titleSmall) },
                icon = { Icon(Icons.Rounded.Tune, contentDescription = null, tint = NexaTheme.colors.cyan) },
                selected = false,
                onClick = onOpenSettings,
                modifier = Modifier.testTag("drawer_settings_item")
            )

            NavigationDrawerItem(
                label = {
                    Text(
                        text = if (isDarkMode) "التبديل إلى الوضع النهاري" else "التبديل إلى الوضع الليلي",
                        style = MaterialTheme.typography.titleSmall
                    )
                },
                icon = {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = null,
                        tint = NexaTheme.colors.gold
                    )
                },
                selected = false,
                onClick = onToggleDarkMode
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = NexaTheme.colors.cardBorder.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(8.dp))

            InfoPageType.entries.forEach { page ->
                NavigationDrawerItem(
                    label = { Text(page.title, style = MaterialTheme.typography.bodyMedium) },
                    icon = { Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(20.dp)) },
                    selected = false,
                    onClick = { onOpenInfo(page) }
                )
            }
        }
    }
}

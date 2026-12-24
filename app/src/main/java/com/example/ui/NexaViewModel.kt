package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.NexaPreferences
import com.example.data.QuizData
import com.example.model.AppScreen
import com.example.model.FontSizeOption
import com.example.model.GameType
import com.example.model.InfoPageType
import com.example.model.MainTab
import com.example.model.SectionActionType
import com.example.model.SectionCardItem
import com.example.model.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NexaViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = NexaPreferences(application.applicationContext)

    val userPreferences: StateFlow<UserPreferences> = prefs.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    private val _backStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.Main(MainTab.HOME)))
    val currentScreen: StateFlow<AppScreen> = MutableStateFlow<AppScreen>(AppScreen.Main(MainTab.HOME)).also { flow ->
        viewModelScope.launch {
            _backStack.collect { stack ->
                flow.value = stack.lastOrNull() ?: AppScreen.Main(MainTab.HOME)
            }
        }
    }

    private val _gamesFilter = MutableStateFlow("الكل")
    val gamesFilter: StateFlow<String> = _gamesFilter.asStateFlow()

    val canNavigateBack: StateFlow<Boolean> = MutableStateFlow(false).also { flow ->
        viewModelScope.launch {
            _backStack.collect { stack ->
                flow.value = stack.size > 1
            }
        }
    }

    fun selectTab(tab: MainTab) {
        if (tab == MainTab.GAMES) {
            _gamesFilter.value = "الكل"
        }
        _backStack.value = listOf(AppScreen.Main(tab))
    }

    fun setGamesFilter(filter: String) {
        _gamesFilter.value = filter
    }

    fun openQuiz(quizId: String, isDaily: Boolean = false) {
        pushScreen(AppScreen.QuizRunner(quizId = quizId, isDaily = isDaily))
    }

    fun openDailyChallenge() {
        pushScreen(AppScreen.QuizRunner(quizId = "daily", isDaily = true))
    }

    fun openGame(gameType: GameType) {
        pushScreen(AppScreen.GamePlayer(gameType = gameType))
    }

    fun openArticle(articleId: String) {
        pushScreen(AppScreen.ArticleReader(articleId = articleId))
    }

    fun openFactsLibrary() {
        pushScreen(AppScreen.FactsLibrary)
    }

    fun openSearch() {
        if (_backStack.value.lastOrNull() !is AppScreen.Search) {
            pushScreen(AppScreen.Search)
        }
    }

    fun openSettings() {
        if (_backStack.value.lastOrNull() !is AppScreen.Settings) {
            pushScreen(AppScreen.Settings)
        }
    }

    fun openInfoPage(pageType: InfoPageType) {
        pushScreen(AppScreen.InfoPage(pageType))
    }

    fun handleSectionClick(section: SectionCardItem) {
        when (section.actionType) {
            SectionActionType.OPEN_QUIZ -> {
                section.targetQuizId?.let { openQuiz(it, isDaily = false) }
            }
            SectionActionType.OPEN_GAMES_BRAIN -> {
                _gamesFilter.value = "ألعاب الذكاء والتركيز"
                _backStack.value = listOf(AppScreen.Main(MainTab.GAMES))
            }
            SectionActionType.OPEN_GAMES_WORDS -> {
                _gamesFilter.value = "ألعاب الكلمات والألغاز"
                _backStack.value = listOf(AppScreen.Main(MainTab.GAMES))
            }
            SectionActionType.OPEN_DAILY -> openDailyChallenge()
            SectionActionType.OPEN_FACTS -> openFactsLibrary()
        }
    }

    fun navigateBack() {
        val current = _backStack.value
        if (current.size > 1) {
            _backStack.value = current.dropLast(1)
        }
    }

    private fun pushScreen(screen: AppScreen) {
        if (_backStack.value.lastOrNull() != screen) {
            _backStack.value = _backStack.value + screen
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            prefs.setDarkMode(!userPreferences.value.isDarkMode)
        }
    }

    fun setFontSizeOption(option: FontSizeOption) {
        viewModelScope.launch {
            prefs.setFontSizeOption(option)
        }
    }

    fun setAutoExplanation(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setAutoExplanation(enabled)
        }
    }

    fun toggleFactBookmark(factId: String) {
        viewModelScope.launch {
            prefs.toggleFactBookmark(factId)
        }
    }

    private val _lastReward = MutableStateFlow<com.example.model.RewardReceipt?>(null)
    val lastReward: StateFlow<com.example.model.RewardReceipt?> = _lastReward.asStateFlow()

    fun openAchievements() {
        if (_backStack.value.lastOrNull() !is AppScreen.Achievements) {
            pushScreen(AppScreen.Achievements)
        }
    }

    fun clearLastReward() {
        _lastReward.value = null
    }

    fun onQuizCompleted(quizId: String, isDaily: Boolean, score: Int, totalQuestions: Int) {
        viewModelScope.launch {
            val receipt = prefs.recordQuizCompleted(
                quizId = quizId,
                isDaily = isDaily,
                score = score,
                totalQuestions = totalQuestions
            )
            _lastReward.value = receipt
        }
    }

    fun onGameCompleted(gameKey: String, score: Int) {
        viewModelScope.launch {
            val receipt = prefs.recordGameCompleted(
                gameKey = gameKey,
                gameScore = score
            )
            _lastReward.value = receipt
        }
    }

    fun onMemoryWon(moves: Int) {
        viewModelScope.launch { prefs.recordMemoryMoves(moves) }
    }

    fun onStroopFinished(score: Int) {
        viewModelScope.launch { prefs.recordStroopScore(score) }
    }

    fun onMathFinished(score: Int) {
        viewModelScope.launch { prefs.recordMathScore(score) }
    }

    fun onGameBestScore(gameKey: String, score: Int) {
        viewModelScope.launch { prefs.recordGameBestScore(gameKey, score) }
    }

    fun resetLocalData() {
        viewModelScope.launch {
            prefs.resetAllPreferences()
            _lastReward.value = null
        }
    }
}

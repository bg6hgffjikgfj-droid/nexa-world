package com.example.model

import androidx.compose.ui.graphics.Color

enum class MainTab(val title: String) {
    HOME("الرئيسية"),
    QUIZZES("الاختبارات"),
    GAMES("الألعاب"),
    CHALLENGES("التحديات"),
    ARTICLES("المقالات")
}

sealed interface AppScreen {
    data class Main(val tab: MainTab = MainTab.HOME) : AppScreen
    data class QuizRunner(val quizId: String, val isDaily: Boolean = false) : AppScreen
    data class GamePlayer(val gameType: GameType) : AppScreen
    data class ArticleReader(val articleId: String) : AppScreen
    data object FactsLibrary : AppScreen
    data object Search : AppScreen
    data object Settings : AppScreen
    data object Achievements : AppScreen
    data class InfoPage(val pageType: InfoPageType) : AppScreen
}

enum class FontSizeOption(val label: String, val scale: Float) {
    NORMAL("عادي", 1.0f),
    COMFORTABLE("مريح", 1.12f),
    LARGE("كبير", 1.24f)
}

enum class InfoPageType(val title: String) {
    ABOUT("من نحن"),
    PRIVACY("سياسة الخصوصية"),
    TERMS("شروط الاستخدام"),
    COOKIES("سياسة ملفات الارتباط"),
    CONTACT("اتصل بنا")
}

enum class GameType {
    MEMORY_MATCH,
    WORD_SCRAMBLE,
    RIDDLES,
    COLOR_FOCUS,
    MENTAL_MATH,
    ODD_ONE_OUT,
    SEQUENCE_MEMORY,
    QUICK_WIT
}

enum class GameDifficulty(val label: String) {
    EASY("سهل"),
    MEDIUM("متوسط"),
    HARD("صعب")
}

enum class SectionActionType {
    OPEN_QUIZ,
    OPEN_GAMES_BRAIN,
    OPEN_GAMES_WORDS,
    OPEN_DAILY,
    OPEN_FACTS
}

data class SectionCardItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    val actionType: SectionActionType,
    val targetQuizId: String? = null
)

data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val categoryTitle: String
)

data class QuizSet(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val difficulty: String,
    val accentColor: Color,
    val isPopular: Boolean,
    val questions: List<QuizQuestion>
)

data class GameItem(
    val id: String,
    val type: GameType,
    val title: String,
    val category: String,
    val description: String,
    val skillTag: String,
    val accentColor: Color
)

data class ArticleSection(
    val heading: String,
    val body: String
)

data class ArticleItem(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val readMinutes: Int,
    val publishDate: String,
    val paragraphs: List<String>,
    val keyTakeaway: String,
    val categoryId: String = "",
    val sections: List<ArticleSection> = emptyList(),
    val relatedQuizIds: List<String> = emptyList(),
    val imageKey: String? = null
)

data class EducationalFact(
    val id: String,
    val topic: String,
    val title: String,
    val body: String
)

data class RiddleItem(
    val id: String,
    val question: String,
    val hint: String,
    val answer: String,
    val explanation: String
)

data class WordScrambleItem(
    val id: String,
    val word: String,
    val clue: String,
    val topic: String
)

data class UserPreferences(
    val isDarkMode: Boolean = false,
    val fontSizeOption: FontSizeOption = FontSizeOption.NORMAL,
    val showExplanationAutomatically: Boolean = true,
    val bookmarkedFactIds: Set<String> = emptySet(),
    val bestDailyScore: Int = 0,
    val lastDailyDate: String = "",
    val lastDailyScore: Int = 0,
    val completedQuizzesCount: Int = 0,
    val completedGamesCount: Int = 0,
    val perfectQuizCount: Int = 0,
    val totalXp: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastActivityDate: String = "",
    val unlockedBadgeIds: Set<String> = emptySet(),
    val quizBestScores: Map<String, Int> = emptyMap(),
    val gameBestScores: Map<String, Int> = emptyMap(),
    val bestStroopScore: Int = 0,
    val bestMathScore: Int = 0,
    val bestMemoryMoves: Int = 0
)

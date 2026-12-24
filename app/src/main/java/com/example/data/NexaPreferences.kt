package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BadgeId
import com.example.model.FontSizeOption
import com.example.model.ProgressSystem
import com.example.model.RewardReceipt
import com.example.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nexaDataStore: DataStore<Preferences> by preferencesDataStore(name = "nexa_world_prefs")

class NexaPreferences(private val context: Context) {

    private object Keys {
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val FONT_SIZE_OPTION = stringPreferencesKey("font_size_option")
        val AUTO_EXPLANATION = booleanPreferencesKey("auto_explanation")
        val BOOKMARKED_FACTS = stringSetPreferencesKey("bookmarked_facts")
        val BEST_DAILY_SCORE = intPreferencesKey("best_daily_score")
        val LAST_DAILY_DATE = stringPreferencesKey("last_daily_date")
        val LAST_DAILY_SCORE = intPreferencesKey("last_daily_score")
        val COMPLETED_QUIZZES = intPreferencesKey("completed_quizzes_count")
        val COMPLETED_GAMES = intPreferencesKey("completed_games_count")
        val PERFECT_QUIZZES = intPreferencesKey("perfect_quizzes_count")
        val TOTAL_XP = intPreferencesKey("total_xp")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val LAST_ACTIVITY_DATE = stringPreferencesKey("last_activity_date")
        val UNLOCKED_BADGES = stringSetPreferencesKey("unlocked_badges")
        val QUIZ_BEST_SCORES = stringPreferencesKey("quiz_best_scores")
        val GAME_BEST_SCORES = stringPreferencesKey("game_best_scores")
        val BEST_STROOP_SCORE = intPreferencesKey("best_stroop_score")
        val BEST_MATH_SCORE = intPreferencesKey("best_math_score")
        val BEST_MEMORY_MOVES = intPreferencesKey("best_memory_moves")
    }

    private fun decodeScores(raw: String): Map<String, Int> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(",")
            .mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) {
                    val value = parts[1].toIntOrNull()
                    if (value != null) parts[0] to value else null
                } else null
            }
            .toMap()
    }

    private fun encodeScores(scores: Map<String, Int>): String =
        scores.entries.joinToString(",") { "${it.key}:${it.value}" }

    val preferencesFlow: Flow<UserPreferences> = context.nexaDataStore.data.map { prefs ->
        val fontSizeName = prefs[Keys.FONT_SIZE_OPTION]
        val fontOption = FontSizeOption.entries.find { it.name == fontSizeName } ?: FontSizeOption.NORMAL
        UserPreferences(
            isDarkMode = prefs[Keys.IS_DARK_MODE] ?: false,
            fontSizeOption = fontOption,
            showExplanationAutomatically = prefs[Keys.AUTO_EXPLANATION] ?: true,
            bookmarkedFactIds = prefs[Keys.BOOKMARKED_FACTS] ?: emptySet(),
            bestDailyScore = prefs[Keys.BEST_DAILY_SCORE] ?: 0,
            lastDailyDate = prefs[Keys.LAST_DAILY_DATE] ?: "",
            lastDailyScore = prefs[Keys.LAST_DAILY_SCORE] ?: 0,
            completedQuizzesCount = prefs[Keys.COMPLETED_QUIZZES] ?: 0,
            completedGamesCount = prefs[Keys.COMPLETED_GAMES] ?: 0,
            perfectQuizCount = prefs[Keys.PERFECT_QUIZZES] ?: 0,
            totalXp = prefs[Keys.TOTAL_XP] ?: 0,
            currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0,
            bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
            lastActivityDate = prefs[Keys.LAST_ACTIVITY_DATE] ?: "",
            unlockedBadgeIds = prefs[Keys.UNLOCKED_BADGES] ?: emptySet(),
            quizBestScores = decodeScores(prefs[Keys.QUIZ_BEST_SCORES].orEmpty()),
            gameBestScores = decodeScores(prefs[Keys.GAME_BEST_SCORES].orEmpty()),
            bestStroopScore = prefs[Keys.BEST_STROOP_SCORE] ?: 0,
            bestMathScore = prefs[Keys.BEST_MATH_SCORE] ?: 0,
            bestMemoryMoves = prefs[Keys.BEST_MEMORY_MOVES] ?: 0
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.nexaDataStore.edit { it[Keys.IS_DARK_MODE] = enabled }
    }

    suspend fun setFontSizeOption(option: FontSizeOption) {
        context.nexaDataStore.edit { it[Keys.FONT_SIZE_OPTION] = option.name }
    }

    suspend fun setAutoExplanation(enabled: Boolean) {
        context.nexaDataStore.edit { it[Keys.AUTO_EXPLANATION] = enabled }
    }

    suspend fun toggleFactBookmark(factId: String) {
        context.nexaDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_FACTS] ?: emptySet()
            prefs[Keys.BOOKMARKED_FACTS] = if (current.contains(factId)) current - factId else current + factId
        }
    }

    /**
     * Atomically records a completed quiz, updates best score, awards XP (10 + correct + 20 daily bonus once/day),
     * updates daily activity streak, and unlocks any newly earned achievement badges.
     */
    suspend fun recordQuizCompleted(
        quizId: String,
        isDaily: Boolean,
        score: Int,
        totalQuestions: Int,
        todayIso: String = ProgressSystem.todayIsoDate()
    ): RewardReceipt {
        var receipt: RewardReceipt? = null
        context.nexaDataStore.edit { prefs ->
            val prevQuizzes = prefs[Keys.COMPLETED_QUIZZES] ?: 0
            val newQuizzes = prevQuizzes + 1
            prefs[Keys.COMPLETED_QUIZZES] = newQuizzes

            val isPerfect = totalQuestions > 0 && score >= totalQuestions
            val prevPerfect = prefs[Keys.PERFECT_QUIZZES] ?: 0
            val newPerfect = if (isPerfect) prevPerfect + 1 else prevPerfect
            prefs[Keys.PERFECT_QUIZZES] = newPerfect

            val existingMap = decodeScores(prefs[Keys.QUIZ_BEST_SCORES].orEmpty()).toMutableMap()
            val previousBest = existingMap[quizId] ?: 0
            if (score > previousBest) {
                existingMap[quizId] = score
                prefs[Keys.QUIZ_BEST_SCORES] = encodeScores(existingMap)
            }

            if (isDaily) {
                val dailyBest = prefs[Keys.BEST_DAILY_SCORE] ?: 0
                prefs[Keys.LAST_DAILY_DATE] = todayIso
                prefs[Keys.LAST_DAILY_SCORE] = score
                if (score > dailyBest) {
                    prefs[Keys.BEST_DAILY_SCORE] = score
                }
            }

            val prevXp = prefs[Keys.TOTAL_XP] ?: 0
            val prevLevel = ProgressSystem.computeLevelInfo(prevXp).level
            val streakUpdate = ProgressSystem.updateStreakOnActivity(
                currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0,
                bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
                lastActivityDate = prefs[Keys.LAST_ACTIVITY_DATE] ?: "",
                todayDate = todayIso
            )

            val bonusXp = score.coerceAtLeast(0)
            val totalEarned = ProgressSystem.QUIZ_BASE_XP + bonusXp + streakUpdate.dailyBonusAwarded
            val newXp = prevXp + totalEarned
            val newLevel = ProgressSystem.computeLevelInfo(newXp).level

            prefs[Keys.TOTAL_XP] = newXp
            prefs[Keys.CURRENT_STREAK] = streakUpdate.newCurrentStreak
            prefs[Keys.BEST_STREAK] = streakUpdate.newBestStreak
            prefs[Keys.LAST_ACTIVITY_DATE] = streakUpdate.newLastActivityDate

            val prevBadges = prefs[Keys.UNLOCKED_BADGES] ?: emptySet()
            val completedGames = prefs[Keys.COMPLETED_GAMES] ?: 0
            val updatedBadges = ProgressSystem.evaluateUnlockedBadges(
                existingUnlocked = prevBadges,
                completedQuizzes = newQuizzes,
                completedGames = completedGames,
                perfectQuizCount = newPerfect,
                totalXp = newXp,
                bestStreak = streakUpdate.newBestStreak
            )
            prefs[Keys.UNLOCKED_BADGES] = updatedBadges

            val newlyUnlockedIds = updatedBadges - prevBadges
            val newlyUnlocked = BadgeId.entries.filter { newlyUnlockedIds.contains(it.id) }

            receipt = RewardReceipt(
                sourceLabel = if (isDaily) "تحدي اليوم" else "إكمال اختبار",
                baseXp = ProgressSystem.QUIZ_BASE_XP,
                bonusXp = bonusXp,
                dailyBonusXp = streakUpdate.dailyBonusAwarded,
                totalEarnedXp = totalEarned,
                previousLevel = prevLevel,
                newLevel = newLevel,
                newStreak = streakUpdate.newCurrentStreak,
                newlyUnlockedBadges = newlyUnlocked
            )
        }
        return receipt!!
    }

    /**
     * Atomically records a completed game round, updates best score, awards XP (10 + score/10 + 20 daily bonus once/day),
     * updates daily activity streak, and unlocks any newly earned achievement badges.
     */
    suspend fun recordGameCompleted(
        gameKey: String,
        gameScore: Int,
        todayIso: String = ProgressSystem.todayIsoDate()
    ): RewardReceipt {
        var receipt: RewardReceipt? = null
        context.nexaDataStore.edit { prefs ->
            val prevGames = prefs[Keys.COMPLETED_GAMES] ?: 0
            val newGames = prevGames + 1
            prefs[Keys.COMPLETED_GAMES] = newGames

            val map = decodeScores(prefs[Keys.GAME_BEST_SCORES].orEmpty()).toMutableMap()
            val prevBest = map[gameKey] ?: 0
            if (gameScore > prevBest) {
                map[gameKey] = gameScore
                prefs[Keys.GAME_BEST_SCORES] = encodeScores(map)
            }

            val prevXp = prefs[Keys.TOTAL_XP] ?: 0
            val prevLevel = ProgressSystem.computeLevelInfo(prevXp).level
            val streakUpdate = ProgressSystem.updateStreakOnActivity(
                currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0,
                bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
                lastActivityDate = prefs[Keys.LAST_ACTIVITY_DATE] ?: "",
                todayDate = todayIso
            )

            val bonusXp = gameScore.coerceAtLeast(0) / 10
            val totalEarned = ProgressSystem.GAME_BASE_XP + bonusXp + streakUpdate.dailyBonusAwarded
            val newXp = prevXp + totalEarned
            val newLevel = ProgressSystem.computeLevelInfo(newXp).level

            prefs[Keys.TOTAL_XP] = newXp
            prefs[Keys.CURRENT_STREAK] = streakUpdate.newCurrentStreak
            prefs[Keys.BEST_STREAK] = streakUpdate.newBestStreak
            prefs[Keys.LAST_ACTIVITY_DATE] = streakUpdate.newLastActivityDate

            val prevBadges = prefs[Keys.UNLOCKED_BADGES] ?: emptySet()
            val completedQuizzes = prefs[Keys.COMPLETED_QUIZZES] ?: 0
            val perfectQuizzes = prefs[Keys.PERFECT_QUIZZES] ?: 0
            val updatedBadges = ProgressSystem.evaluateUnlockedBadges(
                existingUnlocked = prevBadges,
                completedQuizzes = completedQuizzes,
                completedGames = newGames,
                perfectQuizCount = perfectQuizzes,
                totalXp = newXp,
                bestStreak = streakUpdate.newBestStreak
            )
            prefs[Keys.UNLOCKED_BADGES] = updatedBadges

            val newlyUnlockedIds = updatedBadges - prevBadges
            val newlyUnlocked = BadgeId.entries.filter { newlyUnlockedIds.contains(it.id) }

            receipt = RewardReceipt(
                sourceLabel = "إكمال لعبة",
                baseXp = ProgressSystem.GAME_BASE_XP,
                bonusXp = bonusXp,
                dailyBonusXp = streakUpdate.dailyBonusAwarded,
                totalEarnedXp = totalEarned,
                previousLevel = prevLevel,
                newLevel = newLevel,
                newStreak = streakUpdate.newCurrentStreak,
                newlyUnlockedBadges = newlyUnlocked
            )
        }
        return receipt!!
    }

    suspend fun recordStroopScore(score: Int) {
        context.nexaDataStore.edit { prefs ->
            val best = prefs[Keys.BEST_STROOP_SCORE] ?: 0
            if (score > best) prefs[Keys.BEST_STROOP_SCORE] = score
        }
    }

    suspend fun recordMathScore(score: Int) {
        context.nexaDataStore.edit { prefs ->
            val best = prefs[Keys.BEST_MATH_SCORE] ?: 0
            if (score > best) prefs[Keys.BEST_MATH_SCORE] = score
        }
    }

    suspend fun recordMemoryMoves(moves: Int) {
        if (moves <= 0) return
        context.nexaDataStore.edit { prefs ->
            val best = prefs[Keys.BEST_MEMORY_MOVES] ?: 0
            if (best == 0 || moves < best) prefs[Keys.BEST_MEMORY_MOVES] = moves
        }
    }

    suspend fun recordGameBestScore(gameKey: String, score: Int) {
        context.nexaDataStore.edit { prefs ->
            val map = decodeScores(prefs[Keys.GAME_BEST_SCORES].orEmpty()).toMutableMap()
            val prev = map[gameKey] ?: 0
            if (score > prev) {
                map[gameKey] = score
                prefs[Keys.GAME_BEST_SCORES] = encodeScores(map)
            }
        }
    }

    suspend fun resetAllPreferences() {
        context.nexaDataStore.edit { it.clear() }
    }
}

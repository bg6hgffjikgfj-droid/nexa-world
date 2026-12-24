package com.example.model

import java.util.Calendar
import java.util.TimeZone

/**
 * Pure Kotlin gamification & progression engine for Nexa World.
 * Fully local, deterministic, zero Firebase, compatible with Android API 24+.
 */
data class LevelInfo(
    val level: Int,
    val totalXp: Int,
    val xpIntoCurrentLevel: Int,
    val xpRequiredForNextLevel: Int,
    val xpRemainingToNextLevel: Int,
    val progressFraction: Float
)

enum class BadgeId(
    val id: String,
    val title: String,
    val description: String,
    val target: Int
) {
    FIRST_QUIZ("first_quiz", "أول اختبار", "أكمل اختباراً واحداً بنجاح", 1),
    TEN_QUIZZES("ten_quizzes", "10 اختبارات", "أكمل 10 اختبارات كاملة", 10),
    FIRST_GAME("first_game", "أول لعبة", "أنهِ جولة كاملة في أي لعبة", 1),
    TEN_GAMES("ten_games", "10 ألعاب", "أنهِ 10 جولات ألعاب مكتملة", 10),
    PERFECT_SCORE("perfect_score", "نتيجة كاملة", "حقق 100% في أي اختبار", 1),
    XP_500("xp_500", "500 XP", "اجمع 500 نقطة خبرة", 500),
    XP_1000("xp_1000", "1000 XP", "اجمع 1000 نقطة خبرة", 1000),
    STREAK_3("streak_3", "3 أيام متتالية", "حافظ على نشاطك 3 أيام متواصلة", 3),
    STREAK_7("streak_7", "7 أيام متتالية", "حافظ على نشاطك 7 أيام متواصلة", 7)
}

data class RewardReceipt(
    val sourceLabel: String,
    val baseXp: Int,
    val bonusXp: Int,
    val dailyBonusXp: Int,
    val totalEarnedXp: Int,
    val previousLevel: Int,
    val newLevel: Int,
    val newStreak: Int,
    val newlyUnlockedBadges: List<BadgeId>
) {
    val leveledUp: Boolean get() = newLevel > previousLevel
}

data class StreakUpdateResult(
    val newCurrentStreak: Int,
    val newBestStreak: Int,
    val newLastActivityDate: String,
    val dailyBonusAwarded: Int
)

object ProgressSystem {

    const val QUIZ_BASE_XP = 10
    const val GAME_BASE_XP = 10
    const val DAILY_FIRST_ACTIVITY_BONUS_XP = 20

    /**
     * Exact XP for completing a quiz: 10 base XP + 1 XP per correct answer.
     */
    fun calculateQuizXp(correctAnswers: Int): Int {
        return QUIZ_BASE_XP + correctAnswers.coerceAtLeast(0)
    }

    /**
     * Exact XP for completing a game round: 10 base XP + 1 XP per 10 game points.
     */
    fun calculateGameXp(gameScore: Int): Int {
        return GAME_BASE_XP + (gameScore.coerceAtLeast(0) / 10)
    }

    /**
     * Levels start at 1. Each subsequent level requires 100 XP more than the previous:
     * L1 -> L2: 100 XP, L2 -> L3: 200 XP, L3 -> L4: 300 XP, etc.
     */
    fun computeLevelInfo(totalXp: Int): LevelInfo {
        val safeXp = totalXp.coerceAtLeast(0)
        var level = 1
        var remaining = safeXp
        var required = 100
        while (remaining >= required) {
            remaining -= required
            level += 1
            required = level * 100
        }
        return LevelInfo(
            level = level,
            totalXp = safeXp,
            xpIntoCurrentLevel = remaining,
            xpRequiredForNextLevel = required,
            xpRemainingToNextLevel = required - remaining,
            progressFraction = (remaining.toFloat() / required.toFloat()).coerceIn(0f, 1f)
        )
    }

    /**
     * Current local calendar date formatted as ISO YYYY-MM-DD (API 24+ safe).
     */
    fun todayIsoDate(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return formatIsoDate(year, month, day)
    }

    fun formatIsoDate(year: Int, month: Int, day: Int): String {
        val m = month.toString().padStart(2, '0')
        val d = day.toString().padStart(2, '0')
        return "$year-$m-$d"
    }

    /**
     * Converts YYYY-MM-DD into a linear integer day number using Howard Hinnant's
     * Gregorian civil-from-days formula (exact across leap years, centuries, and API 24+).
     * Returns null for invalid/empty date strings.
     */
    fun parseIsoToEpochDay(dateStr: String): Long? {
        val parts = dateStr.trim().split("-")
        if (parts.size != 3) return null
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        if (month !in 1..12 || day !in 1..31) return null

        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            isLenient = false
            clear()
            set(year, month - 1, day, 12, 0, 0)
        }
        return try {
            val checkYear = cal.get(Calendar.YEAR)
            val checkMonth = cal.get(Calendar.MONTH) + 1
            val checkDay = cal.get(Calendar.DAY_OF_MONTH)
            if (checkYear != year || checkMonth != month || checkDay != day) return null
            gregorianToEpochDay(year, month, day)
        } catch (_: Exception) {
            null
        }
    }

    private fun gregorianToEpochDay(y: Int, m: Int, d: Int): Long {
        val adjY = if (m <= 2) y - 1 else y
        val era = (if (adjY >= 0) adjY else adjY - 399) / 400
        val yoe = adjY - era * 400
        val doy = (153 * (if (m > 2) m - 3 else m + 9) + 2) / 5 + d - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097L + doe - 719468L
    }

    /**
     * Effective streak to show on screen today:
     * - Today or yesterday active -> keep stored streak
     * - Missed >= 1 full day (or clock jumped forward/uninitialized) -> 0
     */
    fun effectiveStreak(
        storedStreak: Int,
        lastActivityDate: String,
        todayDate: String
    ): Int {
        if (storedStreak <= 0 || lastActivityDate.isBlank()) return 0
        val lastDay = parseIsoToEpochDay(lastActivityDate) ?: return 0
        val todayDay = parseIsoToEpochDay(todayDate) ?: return 0
        val diff = todayDay - lastDay
        return if (diff in 0L..1L) storedStreak else 0
    }

    /**
     * Updates streak & decides whether to grant the +20 XP daily first-activity bonus.
     * Prevents double-counting on the same date and handles clock changes safely.
     */
    fun updateStreakOnActivity(
        currentStreak: Int,
        bestStreak: Int,
        lastActivityDate: String,
        todayDate: String
    ): StreakUpdateResult {
        val todayDay = parseIsoToEpochDay(todayDate)
        val lastDay = parseIsoToEpochDay(lastActivityDate)

        if (todayDay == null) {
            return StreakUpdateResult(
                newCurrentStreak = currentStreak.coerceAtLeast(1),
                newBestStreak = maxOf(bestStreak, currentStreak.coerceAtLeast(1)),
                newLastActivityDate = lastActivityDate.ifBlank { todayDate },
                dailyBonusAwarded = 0
            )
        }

        if (lastDay == null) {
            // Very first completed activity ever
            return StreakUpdateResult(
                newCurrentStreak = 1,
                newBestStreak = maxOf(bestStreak, 1),
                newLastActivityDate = todayDate,
                dailyBonusAwarded = DAILY_FIRST_ACTIVITY_BONUS_XP
            )
        }

        val diff = todayDay - lastDay
        return when {
            diff == 0L -> {
                // Already completed at least one activity today: no duplicate daily bonus
                StreakUpdateResult(
                    newCurrentStreak = currentStreak.coerceAtLeast(1),
                    newBestStreak = maxOf(bestStreak, currentStreak.coerceAtLeast(1)),
                    newLastActivityDate = lastActivityDate,
                    dailyBonusAwarded = 0
                )
            }
            diff == 1L -> {
                // Consecutive calendar day!
                val updated = currentStreak.coerceAtLeast(0) + 1
                StreakUpdateResult(
                    newCurrentStreak = updated,
                    newBestStreak = maxOf(bestStreak, updated),
                    newLastActivityDate = todayDate,
                    dailyBonusAwarded = DAILY_FIRST_ACTIVITY_BONUS_XP
                )
            }
            diff > 1L -> {
                // One or more days missed -> restart streak at 1, grant today's bonus
                StreakUpdateResult(
                    newCurrentStreak = 1,
                    newBestStreak = maxOf(bestStreak, 1),
                    newLastActivityDate = todayDate,
                    dailyBonusAwarded = DAILY_FIRST_ACTIVITY_BONUS_XP
                )
            }
            else -> {
                // Clock moved backwards (today < lastActivityDate):
                // Do NOT crash, do NOT lose best streak, and do NOT grant duplicate bonus.
                StreakUpdateResult(
                    newCurrentStreak = currentStreak,
                    newBestStreak = bestStreak,
                    newLastActivityDate = lastActivityDate,
                    dailyBonusAwarded = 0
                )
            }
        }
    }

    /**
     * Evaluates which badges should now be unlocked. Existing unlocked IDs remain permanently unlocked.
     */
    fun evaluateUnlockedBadges(
        existingUnlocked: Set<String>,
        completedQuizzes: Int,
        completedGames: Int,
        perfectQuizCount: Int,
        totalXp: Int,
        bestStreak: Int
    ): Set<String> {
        val result = existingUnlocked.toMutableSet()
        if (completedQuizzes >= 1) result.add(BadgeId.FIRST_QUIZ.id)
        if (completedQuizzes >= 10) result.add(BadgeId.TEN_QUIZZES.id)
        if (completedGames >= 1) result.add(BadgeId.FIRST_GAME.id)
        if (completedGames >= 10) result.add(BadgeId.TEN_GAMES.id)
        if (perfectQuizCount >= 1) result.add(BadgeId.PERFECT_SCORE.id)
        if (totalXp >= 500) result.add(BadgeId.XP_500.id)
        if (totalXp >= 1000) result.add(BadgeId.XP_1000.id)
        if (bestStreak >= 3) result.add(BadgeId.STREAK_3.id)
        if (bestStreak >= 7) result.add(BadgeId.STREAK_7.id)
        return result
    }

    fun badgeProgressValue(badge: BadgeId, prefs: UserPreferences): Int = when (badge) {
        BadgeId.FIRST_QUIZ, BadgeId.TEN_QUIZZES -> prefs.completedQuizzesCount
        BadgeId.FIRST_GAME, BadgeId.TEN_GAMES -> prefs.completedGamesCount
        BadgeId.PERFECT_SCORE -> prefs.perfectQuizCount
        BadgeId.XP_500, BadgeId.XP_1000 -> prefs.totalXp
        BadgeId.STREAK_3, BadgeId.STREAK_7 -> prefs.bestStreak
    }
}

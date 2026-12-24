package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.NexaPreferences
import com.example.model.BadgeId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NexaPreferencesPersistenceTest {

    @Test
    fun xpBadgesAndStreakPersistAcrossFreshPreferencesInstance() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val session1 = NexaPreferences(context)
        session1.resetAllPreferences()

        // Complete a perfect 5/5 daily quiz on day 1 -> 10 + 5 + 20 daily bonus = 35 XP
        val r1 = session1.recordQuizCompleted(
            quizId = "daily",
            isDaily = true,
            score = 5,
            totalQuestions = 5,
            todayIso = "2026-12-23"
        )
        assertEquals(35, r1.totalEarnedXp)
        assertEquals(20, r1.dailyBonusXp)
        assertEquals(1, r1.newStreak)
        assertTrue(r1.newlyUnlockedBadges.contains(BadgeId.FIRST_QUIZ))
        assertTrue(r1.newlyUnlockedBadges.contains(BadgeId.PERFECT_SCORE))

        // Complete a game on the SAME day (score 85 -> 10 + 8 + 0 daily bonus = 18 XP)
        val r2 = session1.recordGameCompleted(
            gameKey = "QUICK_WIT",
            gameScore = 85,
            todayIso = "2026-12-23"
        )
        assertEquals(18, r2.totalEarnedXp)
        assertEquals(0, r2.dailyBonusXp) // prevented double daily bonus!
        assertEquals(1, r2.newStreak)
        assertTrue(r2.newlyUnlockedBadges.contains(BadgeId.FIRST_GAME))

        // Simulate reopening app with a brand-new NexaPreferences instance
        val session2 = NexaPreferences(context)
        val loaded = session2.preferencesFlow.first()

        assertEquals(53, loaded.totalXp)
        assertEquals(1, loaded.completedQuizzesCount)
        assertEquals(1, loaded.completedGamesCount)
        assertEquals(1, loaded.perfectQuizCount)
        assertEquals(1, loaded.currentStreak)
        assertEquals(1, loaded.bestStreak)
        assertEquals("2026-12-23", loaded.lastActivityDate)
        assertEquals(5, loaded.bestDailyScore)
        assertEquals(85, loaded.gameBestScores["QUICK_WIT"])
        assertTrue(loaded.unlockedBadgeIds.contains(BadgeId.FIRST_QUIZ.id))
        assertTrue(loaded.unlockedBadgeIds.contains(BadgeId.FIRST_GAME.id))
        assertTrue(loaded.unlockedBadgeIds.contains(BadgeId.PERFECT_SCORE.id))
    }
}

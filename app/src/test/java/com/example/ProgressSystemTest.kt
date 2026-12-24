package com.example

import com.example.model.BadgeId
import com.example.model.ProgressSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressSystemTest {

    @Test
    fun quizAndGameXpFormulasAreExact() {
        assertEquals(10, ProgressSystem.calculateQuizXp(0))
        assertEquals(20, ProgressSystem.calculateQuizXp(10))
        assertEquals(30, ProgressSystem.calculateQuizXp(20))
        assertEquals(10, ProgressSystem.calculateQuizXp(-5))

        assertEquals(10, ProgressSystem.calculateGameXp(0))
        assertEquals(10, ProgressSystem.calculateGameXp(9))
        assertEquals(11, ProgressSystem.calculateGameXp(10))
        assertEquals(22, ProgressSystem.calculateGameXp(125))
        assertEquals(10, ProgressSystem.calculateGameXp(-10))
    }

    @Test
    fun levelCurveStartsAtOneAndIncreasesBy100EachLevel() {
        val lvl1Start = ProgressSystem.computeLevelInfo(0)
        assertEquals(1, lvl1Start.level)
        assertEquals(0, lvl1Start.xpIntoCurrentLevel)
        assertEquals(100, lvl1Start.xpRequiredForNextLevel)
        assertEquals(100, lvl1Start.xpRemainingToNextLevel)

        val lvl1Mid = ProgressSystem.computeLevelInfo(50)
        assertEquals(1, lvl1Mid.level)
        assertEquals(50, lvl1Mid.xpIntoCurrentLevel)
        assertEquals(0.5f, lvl1Mid.progressFraction, 0.001f)

        val lvl2Start = ProgressSystem.computeLevelInfo(100)
        assertEquals(2, lvl2Start.level)
        assertEquals(0, lvl2Start.xpIntoCurrentLevel)
        assertEquals(200, lvl2Start.xpRequiredForNextLevel)

        // Level 1 (100) + Level 2 (200) = 300 => Level 3 (requires 300)
        val lvl3Start = ProgressSystem.computeLevelInfo(300)
        assertEquals(3, lvl3Start.level)
        assertEquals(0, lvl3Start.xpIntoCurrentLevel)
        assertEquals(300, lvl3Start.xpRequiredForNextLevel)

        // Level 1 (100) + Level 2 (200) + Level 3 (300) + 150 = 750 => Level 4 (150/400)
        val lvl4Mid = ProgressSystem.computeLevelInfo(750)
        assertEquals(4, lvl4Mid.level)
        assertEquals(150, lvl4Mid.xpIntoCurrentLevel)
        assertEquals(400, lvl4Mid.xpRequiredForNextLevel)
        assertEquals(250, lvl4Mid.xpRemainingToNextLevel)
    }

    @Test
    fun dailyBonusGrantedOncePerDayAndStreakHandlesDateChanges() {
        // First ever activity
        val day1 = ProgressSystem.updateStreakOnActivity(
            currentStreak = 0,
            bestStreak = 0,
            lastActivityDate = "",
            todayDate = "2026-12-23"
        )
        assertEquals(1, day1.newCurrentStreak)
        assertEquals(1, day1.newBestStreak)
        assertEquals(20, day1.dailyBonusAwarded)

        // Second activity SAME day -> NO duplicate bonus, streak unchanged
        val day1Again = ProgressSystem.updateStreakOnActivity(
            currentStreak = day1.newCurrentStreak,
            bestStreak = day1.newBestStreak,
            lastActivityDate = day1.newLastActivityDate,
            todayDate = "2026-12-23"
        )
        assertEquals(1, day1Again.newCurrentStreak)
        assertEquals(0, day1Again.dailyBonusAwarded)

        // Next consecutive day -> streak 2, bonus granted
        val day2 = ProgressSystem.updateStreakOnActivity(
            currentStreak = day1Again.newCurrentStreak,
            bestStreak = day1Again.newBestStreak,
            lastActivityDate = day1Again.newLastActivityDate,
            todayDate = "2026-12-24"
        )
        assertEquals(2, day2.newCurrentStreak)
        assertEquals(2, day2.newBestStreak)
        assertEquals(20, day2.dailyBonusAwarded)

        // Year boundary rollover 2026-12-31 -> 2027-01-01
        val newYear = ProgressSystem.updateStreakOnActivity(
            currentStreak = 5,
            bestStreak = 5,
            lastActivityDate = "2026-12-31",
            todayDate = "2027-01-01"
        )
        assertEquals(6, newYear.newCurrentStreak)
        assertEquals(6, newYear.newBestStreak)
        assertEquals(20, newYear.dailyBonusAwarded)

        // Leap year Feb 28 -> Feb 29 -> Mar 1 (2028)
        val leap = ProgressSystem.updateStreakOnActivity(
            currentStreak = 2,
            bestStreak = 2,
            lastActivityDate = "2028-02-28",
            todayDate = "2028-02-29"
        )
        assertEquals(3, leap.newCurrentStreak)
        val afterLeap = ProgressSystem.updateStreakOnActivity(
            currentStreak = leap.newCurrentStreak,
            bestStreak = leap.newBestStreak,
            lastActivityDate = leap.newLastActivityDate,
            todayDate = "2028-03-01"
        )
        assertEquals(4, afterLeap.newCurrentStreak)

        // Missed a day -> streak resets to 1, best stays preserved, daily bonus granted
        val gap = ProgressSystem.updateStreakOnActivity(
            currentStreak = 6,
            bestStreak = 6,
            lastActivityDate = "2027-01-01",
            todayDate = "2027-01-03"
        )
        assertEquals(1, gap.newCurrentStreak)
        assertEquals(6, gap.newBestStreak)
        assertEquals(20, gap.dailyBonusAwarded)

        // Clock moved backwards -> NO duplicate bonus, NO lost streak
        val backwards = ProgressSystem.updateStreakOnActivity(
            currentStreak = 4,
            bestStreak = 6,
            lastActivityDate = "2027-01-10",
            todayDate = "2027-01-08"
        )
        assertEquals(4, backwards.newCurrentStreak)
        assertEquals(6, backwards.newBestStreak)
        assertEquals(0, backwards.dailyBonusAwarded)
        assertEquals("2027-01-10", backwards.newLastActivityDate)
    }

    @Test
    fun effectiveStreakExpiresAfterMissedDay() {
        assertEquals(4, ProgressSystem.effectiveStreak(4, "2026-12-23", "2026-12-23"))
        assertEquals(4, ProgressSystem.effectiveStreak(4, "2026-12-22", "2026-12-23"))
        assertEquals(0, ProgressSystem.effectiveStreak(4, "2026-12-21", "2026-12-23"))
        assertEquals(0, ProgressSystem.effectiveStreak(0, "2026-12-23", "2026-12-23"))
        assertEquals(0, ProgressSystem.effectiveStreak(3, "", "2026-12-23"))
    }

    @Test
    fun allNineBadgesUnlockAccuratelyAndPersist() {
        assertEquals(9, BadgeId.entries.size)

        val initial = ProgressSystem.evaluateUnlockedBadges(
            existingUnlocked = emptySet(),
            completedQuizzes = 0,
            completedGames = 0,
            perfectQuizCount = 0,
            totalXp = 0,
            bestStreak = 0
        )
        assertTrue(initial.isEmpty())

        val partial = ProgressSystem.evaluateUnlockedBadges(
            existingUnlocked = emptySet(),
            completedQuizzes = 1,
            completedGames = 1,
            perfectQuizCount = 1,
            totalXp = 520,
            bestStreak = 3
        )
        assertTrue(partial.contains(BadgeId.FIRST_QUIZ.id))
        assertTrue(partial.contains(BadgeId.FIRST_GAME.id))
        assertTrue(partial.contains(BadgeId.PERFECT_SCORE.id))
        assertTrue(partial.contains(BadgeId.XP_500.id))
        assertTrue(partial.contains(BadgeId.STREAK_3.id))
        assertFalse(partial.contains(BadgeId.TEN_QUIZZES.id))
        assertFalse(partial.contains(BadgeId.TEN_GAMES.id))
        assertFalse(partial.contains(BadgeId.XP_1000.id))
        assertFalse(partial.contains(BadgeId.STREAK_7.id))

        val full = ProgressSystem.evaluateUnlockedBadges(
            existingUnlocked = partial,
            completedQuizzes = 10,
            completedGames = 10,
            perfectQuizCount = 0, // already unlocked in partial, must remain!
            totalXp = 1000,
            bestStreak = 7
        )
        assertEquals(9, full.size)
        assertTrue(full.contains(BadgeId.PERFECT_SCORE.id))
    }
}

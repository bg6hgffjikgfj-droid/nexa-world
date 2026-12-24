package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ArticlesCatalogData
import com.example.data.EducationalContentData
import com.example.data.NexaPreferences
import com.example.data.QuizData
import com.example.data.StandaloneQuizData
import com.example.model.BadgeId
import com.example.model.FontSizeOption
import com.example.model.GameType
import com.example.model.InfoPageType
import com.example.model.SectionActionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FullAppAuditTest {

    @Test
    fun allHomeSectionsResolveToValidTargets() {
        assertEquals(10, EducationalContentData.sections.size)
        EducationalContentData.sections.forEach { section ->
            when (section.actionType) {
                SectionActionType.OPEN_QUIZ -> {
                    val targetId = section.targetQuizId
                    assertNotNull("Section ${section.id} must specify targetQuizId", targetId)
                    val quiz = QuizData.getQuizById(targetId!!) ?: StandaloneQuizData.getQuizById(targetId)
                    assertNotNull("Section ${section.id} points to missing quiz $targetId", quiz)
                }
                SectionActionType.OPEN_GAMES_BRAIN,
                SectionActionType.OPEN_GAMES_WORDS,
                SectionActionType.OPEN_DAILY,
                SectionActionType.OPEN_FACTS -> Unit
            }
        }
    }

    @Test
    fun themeFontExplanationBookmarksMemoryGuardAndResetPersist() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs1 = NexaPreferences(context)
        prefs1.resetAllPreferences()

        prefs1.setDarkMode(true)
        prefs1.setFontSizeOption(FontSizeOption.LARGE)
        prefs1.setAutoExplanation(false)
        prefs1.toggleFactBookmark("f1")
        prefs1.toggleFactBookmark("f2")
        prefs1.toggleFactBookmark("f1") // removes f1, leaves f2
        prefs1.recordMemoryMoves(0) // invalid, must be ignored
        prefs1.recordMemoryMoves(-5) // invalid, must be ignored
        prefs1.recordMemoryMoves(14)
        prefs1.recordMemoryMoves(18) // worse, must NOT overwrite 14
        prefs1.recordMemoryMoves(10) // better, updates to 10
        prefs1.recordStroopScore(7)
        prefs1.recordMathScore(12)

        val prefs2 = NexaPreferences(context)
        val loaded = prefs2.preferencesFlow.first()
        assertTrue(loaded.isDarkMode)
        assertEquals(FontSizeOption.LARGE, loaded.fontSizeOption)
        assertFalse(loaded.showExplanationAutomatically)
        assertEquals(setOf("f2"), loaded.bookmarkedFactIds)
        assertEquals(10, loaded.bestMemoryMoves)
        assertEquals(7, loaded.bestStroopScore)
        assertEquals(12, loaded.bestMathScore)

        prefs2.resetAllPreferences()
        val afterReset = prefs2.preferencesFlow.first()
        assertFalse(afterReset.isDarkMode)
        assertEquals(FontSizeOption.NORMAL, afterReset.fontSizeOption)
        assertTrue(afterReset.showExplanationAutomatically)
        assertTrue(afterReset.bookmarkedFactIds.isEmpty())
        assertEquals(0, afterReset.bestMemoryMoves)
        assertEquals(0, afterReset.totalXp)
        assertEquals(0, afterReset.completedQuizzesCount)
        assertEquals(0, afterReset.completedGamesCount)
    }

    @Test
    fun streakProgressionHandlesConsecutiveDaysGapsAndClockRollback() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = NexaPreferences(context)
        prefs.resetAllPreferences()

        val d1 = prefs.recordQuizCompleted("general", false, 4, 8, todayIso = "2026-12-01")
        assertEquals(1, d1.newStreak)
        assertEquals(20, d1.dailyBonusXp)

        // Backward clock should NOT award daily bonus twice or corrupt streak
        val back = prefs.recordGameCompleted("RIDDLES", 40, todayIso = "2026-11-30")
        assertEquals(0, back.dailyBonusXp)
        assertEquals(1, back.newStreak)

        val d2 = prefs.recordGameCompleted("RIDDLES", 50, todayIso = "2026-12-02")
        assertEquals(2, d2.newStreak)
        assertEquals(20, d2.dailyBonusXp)

        val d3 = prefs.recordQuizCompleted("science", false, 5, 8, todayIso = "2026-12-03")
        assertEquals(3, d3.newStreak)
        assertTrue(d3.newlyUnlockedBadges.contains(BadgeId.STREAK_3))

        // Gap resets current streak to 1 while preserving bestStreak = 3
        val d6 = prefs.recordGameCompleted("MENTAL_MATH", 30, todayIso = "2026-12-06")
        assertEquals(1, d6.newStreak)

        val loaded = prefs.preferencesFlow.first()
        assertEquals(1, loaded.currentStreak)
        assertEquals(3, loaded.bestStreak)
        assertTrue(loaded.unlockedBadgeIds.contains(BadgeId.STREAK_3.id))
    }

    @Test
    fun securityAndNoActiveFirebaseCheck() {
        val buildGradle = File("build.gradle.kts").readText()
        val uncommentedLines = buildGradle.lines()
            .filterNot { it.trimStart().startsWith("//") }
            .joinToString("\n")

        assertFalse("Firebase BOM must stay commented out", uncommentedLines.contains("libs.firebase.bom"))
        assertFalse("Firebase Auth must stay commented out", uncommentedLines.contains("libs.firebase.auth"))
        assertFalse("Firestore must stay commented out", uncommentedLines.contains("libs.firebase.firestore"))
        assertFalse("Firebase AI must stay commented out", uncommentedLines.contains("libs.firebase.ai"))
        assertFalse("google-services.json must not exist", File("google-services.json").exists())

        val srcDir = File("src/main/java")
        val forbiddenSecretPatterns = listOf("AIza", "sk-", "ghp_", "ca-app-pub-")
        srcDir.walkTopDown().filter { it.extension == "kt" }.forEach { file ->
            val content = file.readText()
            forbiddenSecretPatterns.forEach { pattern ->
                assertFalse("Potential secret pattern '$pattern' found in ${file.path}", content.contains(pattern))
            }
        }

        val manifest = File("src/main/AndroidManifest.xml").readText()
        assertFalse("No INTERNET permission allowed in local-only build", manifest.contains("android.permission.INTERNET"))
        assertTrue("RTL must remain enabled", manifest.contains("android:supportsRtl=\"true\""))
    }

    @Test
    fun allCoreContentCountsAreIntact() {
        assertEquals(8, GameType.entries.size)
        assertEquals(8, EducationalContentData.games.size)
        assertEquals(5, InfoPageType.entries.size)
        assertEquals(7, ArticlesCatalogData.categories.size)
        assertTrue(ArticlesCatalogData.allReadableArticles.size >= 43)
        assertEquals(6, QuizData.quizSets.size)
        assertEquals(6, StandaloneQuizData.categories.count { it.isActive })
        assertTrue(QuizData.getDailyChallengeSet().questions.isNotEmpty())
        assertTrue(EducationalContentData.facts.isNotEmpty())
    }
}

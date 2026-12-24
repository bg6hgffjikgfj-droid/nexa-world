package com.example

import com.example.data.QuizData
import com.example.data.StandaloneQuizData
import com.example.model.QuizLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StandaloneQuizValidationTest {

    @Test
    fun hasAllTenRequiredCategories_sixActiveFourComingSoon() {
        val categories = StandaloneQuizData.categories
        val expectedTitles = listOf(
            "معلومات عامة",
            "ثقافة إسلامية",
            "تاريخ",
            "جغرافيا",
            "علوم",
            "رياضة",
            "لغة عربية",
            "لغة إنجليزية",
            "تكنولوجيا",
            "ذكاء ومنطق"
        )
        assertEquals(expectedTitles, categories.map { it.title })

        val active = categories.filter { it.isActive }
        assertEquals(6, active.size)
        assertEquals(
            listOf("معلومات عامة", "ثقافة إسلامية", "تاريخ", "جغرافيا", "علوم", "رياضة"),
            active.map { it.title }
        )

        val comingSoon = categories.filter { !it.isActive }
        assertEquals(4, comingSoon.size)
        assertEquals(
            listOf("لغة عربية", "لغة إنجليزية", "تكنولوجيا", "ذكاء ومنطق"),
            comingSoon.map { it.title }
        )
        comingSoon.forEach {
            assertEquals("قريباً", it.questionCountLabel)
            assertFalse(it.isActive)
        }
    }

    @Test
    fun allSixActiveQuizzes_haveTwentyUniqueValidQuestionsEach_withNoOverlap() {
        val activeQuizSets = StandaloneQuizData.categories.filter { it.isActive }.mapNotNull { it.quizSet }
        assertEquals(6, activeQuizSets.size)

        val allExistingTexts = QuizData.quizSets.flatMap { it.questions }.map { it.question.trim() }.toSet()
        val seenIds = mutableSetOf<String>()
        val seenTexts = mutableSetOf<String>()

        activeQuizSets.forEach { quiz ->
            assertEquals("Expected 20 questions for ${quiz.title}", 20, quiz.questions.size)
            quiz.questions.forEach { q ->
                assertTrue("Duplicate id found: ${q.id}", seenIds.add(q.id))
                assertTrue("Duplicate question across standalone quizzes: ${q.question}", seenTexts.add(q.question.trim()))
                assertFalse("Duplicate question overlaps existing QuizData: ${q.question}", allExistingTexts.contains(q.question.trim()))
                assertEquals("Expected exactly 4 options for ${q.id}", 4, q.options.size)
                assertEquals("Options must be distinct for ${q.id}", 4, q.options.map { it.trim() }.toSet().size)
                assertTrue("correctIndex out of bounds for ${q.id}", q.correctIndex in 0..3)
                assertTrue("Explanation blank for ${q.id}", q.explanation.isNotBlank())
            }
        }
        assertEquals(120, seenIds.size)
        assertEquals(120, seenTexts.size)
    }

    @Test
    fun quizDataLookup_resolvesAllSixStandaloneAndExistingQuizzes() {
        listOf(
            "standalone_general",
            "standalone_islamic",
            "standalone_history",
            "standalone_geography",
            "standalone_science",
            "standalone_sports",
            "culture"
        ).forEach { id ->
            assertNotNull("Missing quiz for id=$id", QuizData.getQuizById(id))
        }
    }

    @Test
    fun quizLogic_computesStatsRemainingAndBestScoreCorrectly() {
        val stats = QuizLogic.computeStats(total = 20, correct = 16)
        assertEquals(20, stats.total)
        assertEquals(16, stats.correct)
        assertEquals(4, stats.wrong)
        assertEquals(80, stats.percentage)

        assertEquals(19, QuizLogic.remainingAfterCurrent(currentIndexZeroBased = 0, total = 20))
        assertEquals(0, QuizLogic.remainingAfterCurrent(currentIndexZeroBased = 19, total = 20))

        assertEquals(18, QuizLogic.updateBestScore(previousBest = 15, newScore = 18))
        assertEquals(18, QuizLogic.updateBestScore(previousBest = 18, newScore = 12))
    }
}

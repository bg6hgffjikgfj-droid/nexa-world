package com.example

import com.example.data.EducationalContentData
import com.example.data.GamesContentData
import com.example.model.GameDifficulty
import com.example.model.GameType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GamesContentValidationTest {

    @Test
    fun allEightGamesActiveWithNoComingSoonLabels() {
        val games = EducationalContentData.games
        assertEquals("Expected exactly 8 games", 8, games.size)

        val types = games.map { it.type }.toSet()
        assertEquals("All 8 GameType entries must be listed", GameType.entries.toSet(), types)

        games.forEach { game ->
            assertFalse("Game title must not say قريباً: ${game.title}", game.title.contains("قريباً"))
            assertFalse("Game category must not say قريباً: ${game.category}", game.category.contains("قريباً"))
            assertFalse("Game description must not say قريباً: ${game.description}", game.description.contains("قريباً"))
            assertFalse("Game skillTag must not say قريباً: ${game.skillTag}", game.skillTag.contains("قريباً"))
            assertTrue("Game title must not be blank", game.title.isNotBlank())
            assertTrue("Game description must not be blank", game.description.isNotBlank())
        }
    }

    @Test
    fun wordScrambleHas30UniqueWordsAcrossAllDifficulties() {
        val words = GamesContentData.wordScrambles
        assertEquals("Expected 30 words", 30, words.size)
        assertEquals("Word IDs must be unique", 30, words.map { it.id }.toSet().size)
        assertEquals("Words must be unique", 30, words.map { it.word.trim() }.toSet().size)
        assertEquals("EducationalContentData should expose 30 words", 30, EducationalContentData.wordScrambles.size)

        GameDifficulty.entries.forEach { diff ->
            val count = words.count { it.difficulty == diff }
            assertEquals("Expected 10 words for difficulty $diff", 10, count)
        }

        words.forEach { entry ->
            assertTrue("Word must have at least 3 chars: ${entry.word}", entry.word.length >= 3)
            assertFalse("Word must not contain spaces: ${entry.word}", entry.word.contains(" "))
            assertTrue("Clue must not be blank for ${entry.id}", entry.clue.isNotBlank())
            assertTrue("Topic must not be blank for ${entry.id}", entry.topic.isNotBlank())
        }
    }

    @Test
    fun riddlesHas20UniqueRiddlesAcrossAllDifficulties() {
        val riddles = GamesContentData.riddles
        assertEquals("Expected 20 riddles", 20, riddles.size)
        assertEquals("Riddle IDs must be unique", 20, riddles.map { it.id }.toSet().size)
        assertEquals("Riddle questions must be unique", 20, riddles.map { it.question.trim() }.toSet().size)
        assertEquals("EducationalContentData should expose 20 riddles", 20, EducationalContentData.riddles.size)

        GameDifficulty.entries.forEach { diff ->
            assertTrue("Each difficulty must have riddles", riddles.any { it.difficulty == diff })
        }

        riddles.forEach { entry ->
            assertTrue("Hint must not be blank for ${entry.id}", entry.hint.isNotBlank())
            assertTrue("Answer must not be blank for ${entry.id}", entry.answer.isNotBlank())
            assertTrue("Explanation must not be blank for ${entry.id}", entry.explanation.isNotBlank())
        }
    }

    @Test
    fun quickWitAndOddOneOutQuestionsAreValid() {
        val quickWit = GamesContentData.quickWitQuestions
        assertEquals(18, quickWit.size)
        assertEquals(18, quickWit.map { it.id }.toSet().size)
        quickWit.forEach { q ->
            assertEquals("Quick Wit must have 4 options: ${q.id}", 4, q.options.size)
            assertEquals("Options must be distinct: ${q.id}", 4, q.options.map { it.trim() }.toSet().size)
            assertTrue("correctIndex out of bounds for ${q.id}", q.correctIndex in 0..3)
            assertTrue("Explanation must not be blank: ${q.id}", q.explanation.isNotBlank())
        }

        val oddOneOut = GamesContentData.oddOneOutPuzzles
        assertEquals(18, oddOneOut.size)
        assertEquals(18, oddOneOut.map { it.id }.toSet().size)
        oddOneOut.forEach { p ->
            assertEquals("OddOneOut must have 4 items: ${p.id}", 4, p.items.size)
            assertEquals("Items must be distinct: ${p.id}", 4, p.items.map { it.trim() }.toSet().size)
            assertTrue("oddIndex out of bounds for ${p.id}", p.oddIndex in 0..3)
            assertTrue("Explanation must not be blank: ${p.id}", p.explanation.isNotBlank())
        }
    }
}

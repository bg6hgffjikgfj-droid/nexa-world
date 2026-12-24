package com.example

import com.example.data.ArticlesCatalogData
import com.example.data.EducationalContentData
import com.example.data.EnglishArticlesData
import com.example.data.GeographyArticlesData
import com.example.data.HistoryArticlesData
import com.example.data.IslamicArticlesData
import com.example.data.LearningSkillsArticlesData
import com.example.data.QuizData
import com.example.data.ScienceArticlesData
import com.example.data.StandaloneQuizData
import com.example.data.TechAiArticlesData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArticlesCatalogValidationTest {

    @Test
    fun allSevenCategoriesAreActiveWithFiveArticlesEachAndNoComingSoon() {
        val categories = ArticlesCatalogData.categories
        assertEquals("Expected exactly 7 article categories", 7, categories.size)
        assertEquals("Category IDs must be unique", 7, categories.map { it.id }.toSet().size)

        val expectedIds = setOf(
            ScienceArticlesData.CATEGORY_ID,
            TechAiArticlesData.CATEGORY_ID,
            HistoryArticlesData.CATEGORY_ID,
            GeographyArticlesData.CATEGORY_ID,
            IslamicArticlesData.CATEGORY_ID,
            EnglishArticlesData.CATEGORY_ID,
            LearningSkillsArticlesData.CATEGORY_ID
        )
        assertEquals(expectedIds, categories.map { it.id }.toSet())

        categories.forEach { category ->
            assertTrue("Category ${category.id} must be active", category.isActive)
            assertFalse("Category title must not say قريباً: ${category.title}", category.title.contains("قريباً"))
            assertFalse("Category subtitle must not say قريباً: ${category.subtitle}", category.subtitle.contains("قريباً"))
            assertEquals("Category ${category.id} must have exactly 5 articles", 5, category.articles.size)
            assertTrue("Category title must not be blank", category.title.isNotBlank())
            assertTrue("Category subtitle must not be blank", category.subtitle.isNotBlank())
        }
    }

    @Test
    fun allThirtyFiveStructuredArticlesMeet400WordMinimumAndHaveValidStructure() {
        val featured = ArticlesCatalogData.featuredLongFormArticles
        assertEquals("Expected 35 featured long-form articles (7 x 5)", 35, featured.size)

        // Ensure no duplicate titles across all structured articles
        assertEquals(
            "Article titles must be unique",
            featured.size,
            featured.map { it.title.trim() }.toSet().size
        )

        val shortArticles = mutableListOf<String>()
        featured.forEach { article ->
            assertTrue("Title must not be blank: ${article.id}", article.title.isNotBlank())
            assertTrue("Summary must not be blank: ${article.id}", article.summary.isNotBlank())
            assertTrue("Publish date must not be blank: ${article.id}", article.publishDate.isNotBlank())
            assertTrue("Key takeaway must not be blank: ${article.id}", article.keyTakeaway.isNotBlank())
            assertTrue("Category ID must not be blank: ${article.id}", article.categoryId.isNotBlank())
            assertTrue("Article ${article.id} should have at least 3 subheadings", article.sections.size >= 3)
            article.sections.forEach { section ->
                assertTrue("Section heading blank in ${article.id}", section.heading.isNotBlank())
                assertTrue("Section body blank in ${article.id}", section.body.isNotBlank())
            }

            val wordCount = ArticlesCatalogData.countWords(article)
            println("ARTICLE_WORDS ${article.id} = $wordCount")
            if (wordCount < 400) {
                shortArticles.add("${article.id} ($wordCount words)")
            }

            assertTrue("Article ${article.id} must link at least one related quiz", article.relatedQuizIds.isNotEmpty())
            article.relatedQuizIds.forEach { quizId ->
                val resolved = QuizData.getQuizById(quizId) ?: StandaloneQuizData.getQuizById(quizId)
                assertNotNull("Related quiz '$quizId' in article ${article.id} does not exist", resolved)
            }
        }

        assertTrue(
            "The following articles have fewer than 400 words: ${shortArticles.joinToString(", ")}",
            shortArticles.isEmpty()
        )
    }

    @Test
    fun originalEightArticlesArePreservedAndAllFortyThreeIdsAreUnique() {
        assertEquals("Original 8 articles must remain preserved", 8, EducationalContentData.articles.size)

        val allArticles = ArticlesCatalogData.allReadableArticles
        assertEquals("Total readable articles should be 43 (35 new + 8 original)", 43, allArticles.size)
        assertEquals(
            "All article IDs must be unique",
            allArticles.size,
            allArticles.map { it.id }.toSet().size
        )
        assertEquals(
            "All article titles must be unique",
            allArticles.size,
            allArticles.map { it.title.trim() }.toSet().size
        )

        allArticles.forEach { article ->
            val found = ArticlesCatalogData.findArticleById(article.id)
            assertNotNull("findArticleById failed for ${article.id}", found)

            val related = ArticlesCatalogData.getRelatedArticles(article)
            assertTrue("Related articles should not be empty for ${article.id}", related.isNotEmpty())
            assertFalse("Related articles must not include self (${article.id})", related.any { it.id == article.id })
        }
    }
}

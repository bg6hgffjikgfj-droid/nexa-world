package com.example

import com.example.data.ArticlesCatalogData
import com.example.data.QuizData
import com.example.data.StandaloneQuizData
import com.example.model.SeoMetadata
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SeoAndAppQualityTest {

    @Test
    fun allPagesHaveUniqueNonEmptyMetaTitleDescriptionAndCleanRoutes() {
        val allMetas = SeoMetadata.allContentMetas()
        assertTrue("Expected metadata for main pages + 43 articles + quizzes + games", allMetas.size >= 60)

        assertEquals("Routes must be unique", allMetas.size, allMetas.map { it.route }.toSet().size)
        assertEquals("Titles must be unique", allMetas.size, allMetas.map { it.title }.toSet().size)

        val slugRegex = Regex("^[a-z0-9/_-]+$")
        allMetas.forEach { meta ->
            assertTrue("Route must be clean lowercase slug: ${meta.route}", slugRegex.matches(meta.route))
            assertTrue("Title must not be blank: ${meta.route}", meta.title.isNotBlank())
            assertTrue("Title must include brand or meaningful text: ${meta.route}", meta.title.length >= 12)
            assertTrue("Description must be descriptive (not weak): ${meta.route}", meta.description.length >= 30)
            assertTrue("H1 heading must not be blank: ${meta.route}", meta.headingH1.isNotBlank())
            assertTrue("Image alt text must not be blank: ${meta.route}", meta.imageAlt.isNotBlank())

            val og = SeoMetadata.openGraphTags(meta)
            assertEquals(meta.title, og["og:title"])
            assertEquals(meta.description, og["og:description"])
            assertEquals(meta.ogType, og["og:type"])
            assertEquals("ar_AR", og["og:locale"])
            assertEquals("Nexa World", og["og:site_name"])
            assertFalse("Must not emit canonical before domain is published", og.containsKey("og:url"))
        }
    }

    @Test
    fun schemaOrgJsonLdIsValidForAllArticlesAndQuizzes() {
        ArticlesCatalogData.allReadableArticles.forEach { article ->
            val json = SeoMetadata.schemaOrgArticleJson(article)
            assertTrue("Must declare schema.org context: ${article.id}", json.contains("\"@context\":\"https://schema.org\""))
            assertTrue("Must declare Article type: ${article.id}", json.contains("\"@type\":\"Article\""))
            assertTrue("Must include inLanguage ar: ${article.id}", json.contains("\"inLanguage\":\"ar\""))
            assertTrue("Must include wordCount: ${article.id}", json.contains("\"wordCount\":"))
            assertFalse("Must not contain canonical URL before domain known", json.contains("canonical"))
        }

        val allQuizzes = (QuizData.quizSets + StandaloneQuizData.categories.mapNotNull { it.quizSet } + QuizData.getDailyChallengeSet())
            .distinctBy { it.id }
        allQuizzes.forEach { quiz ->
            val json = SeoMetadata.schemaOrgQuizJson(quiz)
            assertTrue("Must declare schema.org context: ${quiz.id}", json.contains("\"@context\":\"https://schema.org\""))
            assertTrue("Must declare Quiz type: ${quiz.id}", json.contains("\"@type\":\"Quiz\""))
            assertTrue("Must include numberOfQuestions: ${quiz.id}", json.contains("\"numberOfQuestions\":${quiz.questions.size}"))
        }
    }

    @Test
    fun allInternalArticleQuizLinksResolveToExistingQuizzes() {
        ArticlesCatalogData.allReadableArticles.forEach { article ->
            article.relatedQuizIds.forEach { quizId ->
                val resolved = QuizData.getQuizById(quizId) ?: StandaloneQuizData.getQuizById(quizId)
                assertNotNull("Broken internal quiz link '$quizId' in article '${article.id}'", resolved)
            }
        }
    }

    @Test
    fun noSitemapRobotsOrCanonicalFilesExistAndIconsAreComplete() {
        val projectRoot = File(".")
        assertFalse("sitemap.xml must NOT be created yet", File(projectRoot, "src/main/assets/sitemap.xml").exists())
        assertFalse("robots.txt must NOT be created yet", File(projectRoot, "src/main/assets/robots.txt").exists())

        val resDir = File(projectRoot, "src/main/res")
        listOf("mipmap-mdpi", "mipmap-hdpi", "mipmap-xhdpi", "mipmap-xxhdpi", "mipmap-xxxhdpi", "mipmap-anydpi-v26")
            .forEach { folder ->
                assertTrue("Icon density folder missing: $folder", File(resDir, folder).exists())
            }

        assertFalse(
            "Unused img_nexa_icon asset should remain removed",
            File(resDir, "drawable/img_nexa_icon_1798048062317.jpg").exists()
        )
    }

    @Test
    fun manifestKeepsNoInternetPermissionAndSupportsRtl() {
        val manifest = File("src/main/AndroidManifest.xml").readText()
        assertTrue("Manifest must support RTL", manifest.contains("android:supportsRtl=\"true\""))
        assertTrue("Manifest should include ACCESS_NETWORK_STATE for live offline indicator", manifest.contains("ACCESS_NETWORK_STATE"))
        assertFalse("Manifest must NOT request INTERNET permission for local-only mode", manifest.contains("android.permission.INTERNET"))
    }
}

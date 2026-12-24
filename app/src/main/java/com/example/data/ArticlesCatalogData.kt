package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.ArticleItem
import com.example.ui.theme.CatCulture
import com.example.ui.theme.CatEnglish
import com.example.ui.theme.CatFacts
import com.example.ui.theme.CatGeneral
import com.example.ui.theme.CatHistory
import com.example.ui.theme.CatScience
import com.example.ui.theme.CatWords

data class ArticleCategoryInfo(
    val id: String,
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    val isActive: Boolean,
    val imageKey: String? = null,
    val articles: List<ArticleItem> = emptyList()
)

/**
 * Structured modular catalog for all 7 article categories.
 * To activate a coming-soon category later, simply add a new *ArticlesData object
 * and pass its list here with isActive = true.
 */
object ArticlesCatalogData {

    val categories: List<ArticleCategoryInfo> = listOf(
        ArticleCategoryInfo(
            id = ScienceArticlesData.CATEGORY_ID,
            title = ScienceArticlesData.CATEGORY_TITLE,
            subtitle = "مقالات علمية موثوقة ومبسطة عن الدماغ والكون والطبيعة",
            accentColor = CatScience,
            isActive = true,
            imageKey = "science",
            articles = ScienceArticlesData.articles
        ),
        ArticleCategoryInfo(
            id = TechAiArticlesData.CATEGORY_ID,
            title = TechAiArticlesData.CATEGORY_TITLE,
            subtitle = "دليلك لفهم الذكاء الاصطناعي والخوارزميات والأمن الرقمي",
            accentColor = CatGeneral,
            isActive = true,
            imageKey = "tech_ai",
            articles = TechAiArticlesData.articles
        ),
        ArticleCategoryInfo(
            id = HistoryArticlesData.CATEGORY_ID,
            title = HistoryArticlesData.CATEGORY_TITLE,
            subtitle = "رحلات موثقة في الحضارات الإنسانية ومحطات التاريخ الكبرى",
            accentColor = CatHistory,
            isActive = true,
            articles = HistoryArticlesData.articles
        ),
        ArticleCategoryInfo(
            id = GeographyArticlesData.CATEGORY_ID,
            title = GeographyArticlesData.CATEGORY_TITLE,
            subtitle = "استكشاف القارات والمحيطات وتنوع الثقافات والبيئات",
            accentColor = CatFacts,
            isActive = true,
            articles = GeographyArticlesData.articles
        ),
        ArticleCategoryInfo(
            id = IslamicArticlesData.CATEGORY_ID,
            title = IslamicArticlesData.CATEGORY_TITLE,
            subtitle = "موضوعات معرفية وتاريخية وحضارية موثقة بعناية",
            accentColor = CatCulture,
            isActive = true,
            articles = IslamicArticlesData.articles
        ),
        ArticleCategoryInfo(
            id = EnglishArticlesData.CATEGORY_ID,
            title = EnglishArticlesData.CATEGORY_TITLE,
            subtitle = "أساليب عملية لتطوير المفردات والفهم والاستماع اليومي",
            accentColor = CatEnglish,
            isActive = true,
            articles = EnglishArticlesData.articles
        ),
        ArticleCategoryInfo(
            id = LearningSkillsArticlesData.CATEGORY_ID,
            title = LearningSkillsArticlesData.CATEGORY_TITLE,
            subtitle = "استراتيجيات التركيز والذاكرة وإدارة الوقت والتفكير النقدي",
            accentColor = CatWords,
            isActive = true,
            articles = LearningSkillsArticlesData.articles
        )
    )

    /**
     * Featured deep articles belonging to all 7 active structured categories (35 articles).
     */
    val featuredLongFormArticles: List<ArticleItem> = categories.flatMap { it.articles }

    /**
     * All readable articles across the entire app: preserves the 8 original articles from
     * EducationalContentData alongside the 35 structured long-form articles (43 total).
     */
    val allReadableArticles: List<ArticleItem>
        get() = featuredLongFormArticles + EducationalContentData.articles

    fun findArticleById(articleId: String): ArticleItem? {
        return allReadableArticles.firstOrNull { it.id == articleId }
    }

    fun getRelatedArticles(article: ArticleItem, limit: Int = 3): List<ArticleItem> {
        val sameCategory = allReadableArticles.filter {
            it.id != article.id && (
                (article.categoryId.isNotBlank() && it.categoryId == article.categoryId) ||
                    it.category == article.category
                )
        }
        val fallback = if (sameCategory.size < limit) {
            allReadableArticles.filter { it.id != article.id && sameCategory.none { s -> s.id == it.id } }
        } else emptyList()
        return (sameCategory + fallback).take(limit)
    }

    fun countWords(article: ArticleItem): Int {
        val parts = buildList {
            addAll(article.paragraphs)
            article.sections.forEach { section ->
                add(section.heading)
                add(section.body)
            }
            if (article.keyTakeaway.isNotBlank()) add(article.keyTakeaway)
        }
        return parts
            .joinToString(" ")
            .trim()
            .split(Regex("\\s+"))
            .count { it.isNotBlank() }
    }
}

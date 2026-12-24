package com.example.model

import com.example.data.ArticlesCatalogData
import com.example.data.EducationalContentData
import com.example.data.QuizData
import com.example.data.StandaloneQuizData

/**
 * Structured SEO / Open Graph / Schema.org metadata descriptors for every screen,
 * article, quiz, and game in Nexa World.
 *
 * Intentionally omits sitemap.xml, robots.txt, and canonical URLs until a final
 * production web domain is published.
 */
data class PageMeta(
    val route: String,
    val title: String,
    val description: String,
    val ogType: String,
    val imageAlt: String,
    val headingH1: String
)

object SeoMetadata {

    const val SITE_NAME = "Nexa World"
    const val SITE_SLOGAN = "عالم المعرفة والتحديات التعليمية"
    const val DEFAULT_LOCALE = "ar_AR"

    val mainPages: List<PageMeta> = listOf(
        PageMeta(
            route = "home",
            title = "Nexa World | عالم المعرفة والتحديات التعليمية",
            description = "منصة عربية تعليمية شاملة تضم مقالات علمية وتقنية وثقافية، اختبارات تفاعلية، ألعاب ذكاء وذاكرة، وحقائق يومية تعمل محلياً.",
            ogType = "website",
            imageAlt = "شعار وبانر Nexa World للتعلم التفاعلي العربي",
            headingH1 = "عالم المعرفة والتحديات التعليمية"
        ),
        PageMeta(
            route = "challenges",
            title = "التحديات والاختبارات | Nexa World",
            description = "اختبر معرفتك عبر تصنيفات التاريخ والجغرافيا والعلوم والرياضة والثقافة الإسلامية واللغة الإنجليزية مع شروحات فورية.",
            ogType = "website",
            imageAlt = "قسم الاختبارات والتحديات التعليمية في Nexa World",
            headingH1 = "التحديات والاختبارات"
        ),
        PageMeta(
            route = "games",
            title = "الألعاب الذهنية والتعليمية | Nexa World",
            description = "ثماني ألعاب ذهنية عربية كاملة: مطابقة الذاكرة، ترتيب الحروف، الألغاز، سرعة البديهة، الحساب السريع، واكتشف المختلف.",
            ogType = "website",
            imageAlt = "ألعاب الذكاء والتركيز والكلمات في Nexa World",
            headingH1 = "الألعاب الذهنية"
        ),
        PageMeta(
            route = "articles",
            title = "مكتبة المقالات المعرفية | Nexa World",
            description = "تصفح 7 تصنيفات عربية كاملة تضم مقالات أصلية معمّقة تتجاوز 400 كلمة لكل مقال مع بحث فوري وتصفية ومشاركة.",
            ogType = "website",
            imageAlt = "مكتبة المقالات العربية في Nexa World",
            headingH1 = "المقالات والمعرفة"
        ),
        PageMeta(
            route = "facts",
            title = "مكتبة الحقائق التعليمية | Nexa World",
            description = "مجموعة حقائق علمية وجغرافية وتاريخية سريعة مع إمكانية حفظ المفضلة محلياً على جهازك دون تسجيل دخول.",
            ogType = "website",
            imageAlt = "بطاقات الحقائق التعليمية السريعة في Nexa World",
            headingH1 = "الحقائق التعليمية"
        ),
        PageMeta(
            route = "achievements",
            title = "إنجازاتي وإحصائياتي | Nexa World",
            description = "تابع نقاط الخبرة XP، مستواك التعليمي، الشارات التسع، وسلسلة أيام النشاط المتتالية المحفوظة محلياً.",
            ogType = "website",
            imageAlt = "لوحة الإنجازات ونقاط الخبرة والشارات",
            headingH1 = "إنجازاتي"
        ),
        PageMeta(
            route = "search",
            title = "البحث في المعرفة | Nexa World",
            description = "ابحث بسرعة داخل جميع المقالات والاختبارات والألعاب والحقائق التعليمية في مكان واحد.",
            ogType = "website",
            imageAlt = "البحث الفوري داخل محتوى Nexa World",
            headingH1 = "البحث الشامل"
        ),
        PageMeta(
            route = "preferences",
            title = "تفضيلات التطبيق المحلية | Nexa World",
            description = "إعدادات المظهر، المؤقت، البيانات المحفوظة محلياً، وإعادة ضبط التقدم بخصوصية تامة دون حساب.",
            ogType = "website",
            imageAlt = "إعدادات وتفضيلات Nexa World المحلية",
            headingH1 = "التفضيلات المحلية"
        ),
        PageMeta(
            route = "info/about",
            title = "من نحن | Nexa World",
            description = "تعرف على رسالة Nexa World في تقديم محتوى تعليمي عربي موثوق وتجربة تفاعلية خفيفة وآمنة.",
            ogType = "website",
            imageAlt = "تعريف بمنصة Nexa World التعليمية",
            headingH1 = "من نحن"
        ),
        PageMeta(
            route = "info/privacy",
            title = "سياسة الخصوصية | Nexa World",
            description = "نحترم خصوصيتك بالكامل: لا حسابات، لا تسجيل دخول، لا خوادم خارجية، وجميع التفضيلات والنتائج محفوظة على جهازك فقط.",
            ogType = "website",
            imageAlt = "سياسة الخصوصية المحلية في Nexa World",
            headingH1 = "سياسة الخصوصية"
        ),
        PageMeta(
            route = "info/terms",
            title = "شروط الاستخدام | Nexa World",
            description = "القواعد الإرشادية لاستخدام المحتوى التعليمي والاختبارات والألعاب داخل Nexa World.",
            ogType = "website",
            imageAlt = "شروط استخدام Nexa World",
            headingH1 = "شروط الاستخدام"
        ),
        PageMeta(
            route = "info/cookies",
            title = "سياسة ملفات الارتباط والتخزين المحلي | Nexa World",
            description = "توضيح صادق بأن التطبيق لا يستخدم ملفات تعريف ارتباط التتبع، بل تخزيناً محلياً بسيطاً للإعدادات والنتائج على جهازك فقط.",
            ogType = "website",
            imageAlt = "سياسة ملفات الارتباط والتخزين المحلي في Nexa World",
            headingH1 = "سياسة ملفات الارتباط"
        ),
        PageMeta(
            route = "info/contact",
            title = "تواصل معنا | Nexa World",
            description = "معلومات التواصل العامة وإرشادات تقديم الملاحظات التعليمية لتحسين Nexa World.",
            ogType = "website",
            imageAlt = "صفحة التواصل الخاصة بـ Nexa World",
            headingH1 = "تواصل معنا"
        )
    )

    fun articleRoute(article: ArticleItem): String {
        val categorySlug = article.categoryId.ifBlank { "general" }
            .removePrefix("cat_art_")
            .replace('_', '-')
            .lowercase()
        val idSlug = article.id.replace('_', '-').lowercase()
        return "articles/$categorySlug/$idSlug"
    }

    fun quizRoute(quiz: QuizSet): String {
        return "quizzes/${quiz.id.replace('_', '-').lowercase()}"
    }

    fun gameRoute(game: GameItem): String {
        return "games/${game.type.name.replace('_', '-').lowercase()}"
    }

    fun metaForArticle(article: ArticleItem): PageMeta = PageMeta(
        route = articleRoute(article),
        title = "${article.title} | $SITE_NAME",
        description = article.summary,
        ogType = "article",
        imageAlt = "غلاف مقال: ${article.title}",
        headingH1 = article.title
    )

    fun metaForQuiz(quiz: QuizSet): PageMeta = PageMeta(
        route = quizRoute(quiz),
        title = "${quiz.title} — اختبار تفاعلي | $SITE_NAME",
        description = quiz.description,
        ogType = "website",
        imageAlt = "أيقونة اختبار ${quiz.title}",
        headingH1 = quiz.title
    )

    fun metaForGame(game: GameItem): PageMeta = PageMeta(
        route = gameRoute(game),
        title = "${game.title} — لعبة تعليمية | $SITE_NAME",
        description = game.description,
        ogType = "website",
        imageAlt = "أيقونة لعبة ${game.title}",
        headingH1 = game.title
    )

    fun openGraphTags(meta: PageMeta): Map<String, String> = mapOf(
        "og:title" to meta.title,
        "og:description" to meta.description,
        "og:type" to meta.ogType,
        "og:locale" to DEFAULT_LOCALE,
        "og:site_name" to SITE_NAME,
        "og:image:alt" to meta.imageAlt
    )

    fun schemaOrgArticleJson(article: ArticleItem): String {
        val wordCount = ArticlesCatalogData.countWords(article)
        val escapedHeadline = jsonEscape(article.title)
        val escapedDesc = jsonEscape(article.summary)
        val escapedSection = jsonEscape(article.category)
        val escapedDate = jsonEscape(article.publishDate)
        return """{"@context":"https://schema.org","@type":"Article","headline":"$escapedHeadline","description":"$escapedDesc","inLanguage":"ar","articleSection":"$escapedSection","datePublished":"$escapedDate","wordCount":$wordCount,"publisher":{"@type":"Organization","name":"$SITE_NAME"}}"""
    }

    fun schemaOrgQuizJson(quiz: QuizSet): String {
        val escapedName = jsonEscape(quiz.title)
        val escapedDesc = jsonEscape(quiz.description)
        val escapedLevel = jsonEscape(quiz.difficulty)
        return """{"@context":"https://schema.org","@type":"Quiz","name":"$escapedName","description":"$escapedDesc","inLanguage":"ar","educationalLevel":"$escapedLevel","numberOfQuestions":${quiz.questions.size},"publisher":{"@type":"Organization","name":"$SITE_NAME"}}"""
    }

    fun shareFormattedText(article: ArticleItem): String = buildString {
        append(article.title)
        append("\n\n")
        append(article.summary)
        if (article.keyTakeaway.isNotBlank()) {
            append("\n\nالخلاصة: ")
            append(article.keyTakeaway)
        }
        append("\n\n— ")
        append(SITE_NAME)
        append(" | ")
        append(SITE_SLOGAN)
    }

    fun allContentMetas(): List<PageMeta> {
        val allQuizzes = (QuizData.quizSets + StandaloneQuizData.categories.mapNotNull { it.quizSet } + QuizData.getDailyChallengeSet())
            .distinctBy { it.id }
        return buildList {
            addAll(mainPages)
            ArticlesCatalogData.allReadableArticles.forEach { add(metaForArticle(it)) }
            allQuizzes.forEach { add(metaForQuiz(it)) }
            EducationalContentData.games.forEach { add(metaForGame(it)) }
        }
    }

    private fun jsonEscape(raw: String): String = buildString(raw.length + 16) {
        for (ch in raw) {
            when (ch) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
    }
}

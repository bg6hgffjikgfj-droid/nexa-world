package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.QuizQuestion
import com.example.model.QuizSet
import com.example.ui.theme.CatArabic
import com.example.ui.theme.CatCulture
import com.example.ui.theme.CatDaily
import com.example.ui.theme.CatEnglish
import com.example.ui.theme.CatFacts
import com.example.ui.theme.CatGeneral
import com.example.ui.theme.CatHistory
import com.example.ui.theme.CatScience
import com.example.ui.theme.CatWords

data class StandaloneQuizCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    val isActive: Boolean,
    val questionCountLabel: String,
    val quizSet: QuizSet? = null
)

object StandaloneQuizData {

    val generalKnowledgeQuiz: QuizSet = QuizSet(
        id = "standalone_general",
        title = "معلومات عامة",
        category = "اختبار مستقل • 20 سؤالاً",
        description = "اختبار شامل من 20 سؤالاً أصلياً في المعارف العالمية والعلوم الأساسية والجغرافيا والحياة اليومية.",
        difficulty = "متنوع",
        accentColor = CatGeneral,
        isPopular = false,
        questions = listOf(
            QuizQuestion(
                id = "sg1",
                question = "ما هي عاصمة دولة كندا؟",
                options = listOf("تورونتو", "مونتريال", "أوتاوا", "فانكوفر"),
                correctIndex = 2,
                explanation = "أوتاوا هي العاصمة الرسمية لكندا، رغم أن تورونتو أكبر منها سكاناً.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg2",
                question = "ما هي أصلب مادة طبيعية معروفة على سطح الأرض؟",
                options = listOf("الكوارتز", "الألماس", "الحديد", "الياقوت"),
                correctIndex = 1,
                explanation = "يتصدر الألماس مقياس موس للصلابة بدرجة 10 من 10 بفضل بنيته البلورية الكربونية المترابطة.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg3",
                question = "ما هو أكبر كوكب في المجموعة الشمسية؟",
                options = listOf("زحل", "المشتري", "نبتون", "الأرض"),
                correctIndex = 1,
                explanation = "المشتري هو أضخم كواكب المجموعة الشمسية وتفوق كتلته مجموع كتل بقية الكواكب معاً.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg4",
                question = "كم عدد أضلاع الشكل الهندسي السداسي؟",
                options = listOf("5 أضلاع", "6 أضلاع", "7 أضلاع", "8 أضلاع"),
                correctIndex = 1,
                explanation = "سُمّي السداسي بهذا الاسم لأنه يتكون من 6 أضلاع و6 زوايا.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg5",
                question = "ما هو الرمز الكيميائي لجزيء الماء؟",
                options = listOf("CO₂", "H₂O", "O₂", "NaCl"),
                correctIndex = 1,
                explanation = "يتكون جزيء الماء من ذرتي هيدروجين وذرة أكسجين واحدة.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg6",
                question = "ما اسم الأداة المستخدمة لقياس درجة حرارة الجسم؟",
                options = listOf("البارومتر", "مقياس الحرارة", "البوصلة", "الأنيمومتر"),
                correctIndex = 1,
                explanation = "مقياس الحرارة (الترمومتر) يُستخدم لقياس درجة الحرارة، بينما البارومتر يقيس الضغط الجوي.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg7",
                question = "كم عدد الأسنان الدائمة لدى الإنسان البالغ في الحالة الطبيعية؟",
                options = listOf("28 سناً", "30 سناً", "32 سناً", "36 سناً"),
                correctIndex = 2,
                explanation = "يكتمل عدد الأسنان الدائمة لدى البالغين إلى 32 سناً بما فيها أضراس العقل الأربعة.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg8",
                question = "في أي دولة يقع معلم «تاج محل» التاريخي الشهير؟",
                options = listOf("باكستان", "الهند", "بنغلاديش", "إيران"),
                correctIndex = 1,
                explanation = "يقع تاج محل في مدينة أغرا شمال الهند ويُعد من أشهر روائع العمارة في العالم.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg9",
                question = "ما هو الغاز الذي تمتصه النباتات للقيام بعملية البناء الضوئي؟",
                options = listOf("الأكسجين", "النيتروجين", "ثاني أكسيد الكربون", "الهيليوم"),
                correctIndex = 2,
                explanation = "تستخدم النباتات ثاني أكسيد الكربون والماء وضوء الشمس لإنتاج الغذاء وإطلاق الأكسجين.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg10",
                question = "كم عدد أيام السنة الكبيسة؟",
                options = listOf("364 يوماً", "365 يوماً", "366 يوماً", "367 يوماً"),
                correctIndex = 2,
                explanation = "تُضاف يوم واحد إلى شهر فبراير كل 4 سنوات تقريباً ليصبح مجموع أيام السنة الكبيسة 366 يوماً.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg11",
                question = "ما هي أكبر دولة في العالم من حيث المساحة الجغرافية؟",
                options = listOf("الصين", "كندا", "روسيا", "الولايات المتحدة"),
                correctIndex = 2,
                explanation = "تبلغ مساحة روسيا أكثر من 17 مليون كيلومتر مربع وتمتد عبر قارتي آسيا وأوروبا.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg12",
                question = "أي عنصر كيميائي يُرمز له في الجدول الدوري بالرمز Fe؟",
                options = listOf("الفلور", "الفضة", "الحديد", "النحاس"),
                correctIndex = 2,
                explanation = "يُشتق الرمز Fe من الكلمة اللاتينية Ferrum التي تعني الحديد.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg13",
                question = "أي عضو في جسم الإنسان مسؤول عن إنتاج هرمون الأنسولين؟",
                options = listOf("الكبد", "البنكرياس", "المعدة", "الطحال"),
                correctIndex = 1,
                explanation = "ينتج البنكرياس الأنسولين الذي يساعد على تنظيم مستوى السكر في الدم.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg14",
                question = "ما هي أكبر جزيرة في العالم من حيث المساحة؟",
                options = listOf("مدغشقر", "غرينلاند", "بورنيو", "آيسلندا"),
                correctIndex = 1,
                explanation = "تقع غرينلاند بين المحيط الأطلسي والمحيط المتجمد الشمالي وهي أكبر جزيرة على الأرض.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg15",
                question = "في أي قارة تمتد سلسلة جبال الأنديز الشاهقة؟",
                options = listOf("آسيا", "إفريقيا", "أمريكا الجنوبية", "أوروبا"),
                correctIndex = 2,
                explanation = "تمتد جبال الأنديز على طول الساحل الغربي لقارة أمريكا الجنوبية.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg16",
                question = "ماذا يُطلق في اللغة العربية على صوت النحل؟",
                options = listOf("هديل", "طنين", "صليل", "خرير"),
                correctIndex = 1,
                explanation = "الطنين هو صوت النحل، بينما الهديل للحمام والخرير لصوت الماء الجاري.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg17",
                question = "كم يبلغ عدد العظام في جسم الإنسان البالغ تقريباً؟",
                options = listOf("186 عظمة", "206 عظمات", "226 عظمة", "246 عظمة"),
                correctIndex = 1,
                explanation = "يتكون الهيكل العظمي للإنسان البالغ من 206 عظمات بعد التحام عدد من عظام الطفولة.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg18",
                question = "أي معدن يُعد الأفضل في توصيل الكهرباء بين المعادن الشائعة؟",
                options = listOf("الألمنيوم", "الحديد", "الفضة", "الرصاص"),
                correctIndex = 2,
                explanation = "تمتلك الفضة أعلى موصلية كهربائية بين جميع المعادن، ويُستخدم النحاس بكثرة لكلفته الأقل.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg19",
                question = "ما اسم البحر الذي يفصل بين قارة آسيا وقارة إفريقيا؟",
                options = listOf("البحر الأسود", "البحر الأحمر", "بحر قزوين", "بحر الشمال"),
                correctIndex = 1,
                explanation = "يمتد البحر الأحمر بين شبه الجزيرة العربية في آسيا وشرق إفريقيا.",
                categoryTitle = "معلومات عامة"
            ),
            QuizQuestion(
                id = "sg20",
                question = "كم عدد الثواني في الساعة الواحدة؟",
                options = listOf("1800 ثانية", "2400 ثانية", "3600 ثانية", "4200 ثانية"),
                correctIndex = 2,
                explanation = "تحتوي الساعة على 60 دقيقة، وفي كل دقيقة 60 ثانية: 60 × 60 = 3600 ثانية.",
                categoryTitle = "معلومات عامة"
            )
        )
    )

    val islamicCultureQuiz: QuizSet = QuizSet(
        id = "standalone_islamic",
        title = "ثقافة إسلامية",
        category = "اختبار مستقل • 20 سؤالاً",
        description = "20 سؤالاً أصلياً في القرآن الكريم والسيرة النبوية والعبادات والتاريخ الإسلامي.",
        difficulty = "متوسط",
        accentColor = CatArabic,
        isPopular = false,
        questions = listOf(
            QuizQuestion(
                id = "si1",
                question = "كم عدد أركان الإسلام؟",
                options = listOf("4 أركان", "5 أركان", "6 أركان", "7 أركان"),
                correctIndex = 1,
                explanation = "أركان الإسلام خمسة: الشهادتان، وإقام الصلاة، وإيتاء الزكاة، وصوم رمضان، وحج البيت لمن استطاع إليه سبيلاً.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si2",
                question = "كم عدد أركان الإيمان؟",
                options = listOf("5 أركان", "6 أركان", "7 أركان", "4 أركان"),
                correctIndex = 1,
                explanation = "أركان الإيمان ستة: الإيمان بالله، وملائكته، وكتبه، ورسله، واليوم الآخر، والقدر خيره وشره.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si3",
                question = "ما هي أول سورة في ترتيب المصحف الشريف؟",
                options = listOf("سورة العلق", "سورة البقرة", "سورة الفاتحة", "سورة الإخلاص"),
                correctIndex = 2,
                explanation = "سورة الفاتحة هي أول سورة في ترتيب المصحف وتُسمى أم الكتاب والسبع المثاني.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si4",
                question = "ما هي أطول سورة في القرآن الكريم؟",
                options = listOf("سورة آل عمران", "سورة البقرة", "سورة النساء", "سورة المائدة"),
                correctIndex = 1,
                explanation = "سورة البقرة هي أطول سورة في القرآن الكريم ويبلغ عدد آياتها 286 آية.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si5",
                question = "ما هي أقصر سورة في القرآن الكريم؟",
                options = listOf("سورة الإخلاص", "سورة الناس", "سورة الكوثر", "سورة العصر"),
                correctIndex = 2,
                explanation = "سورة الكوثر هي أقصر سور القرآن الكريم وتتكون من 3 آيات قصار.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si6",
                question = "كم عدد سور القرآن الكريم كاملةً؟",
                options = listOf("110 سور", "112 سورة", "114 سورة", "120 سورة"),
                correctIndex = 2,
                explanation = "يتألف القرآن الكريم من 114 سورة موزعة على 30 جزءاً.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si7",
                question = "في أي شهر هجري فُرض الصيام على المسلمين؟",
                options = listOf("شعبان", "رمضان", "محرم", "ذو الحجة"),
                correctIndex = 1,
                explanation = "شهر رمضان هو الشهر التاسع في التقويم الهجري وفيه فُرض الصيام على المسلمين.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si8",
                question = "ما هي أول قبلة اتجه إليها المسلمون في الصلاة قبل الكعبة المشرفة؟",
                options = listOf("المسجد النبوي", "المسجد الأقصى", "مسجد قباء", "المسجد الأموي"),
                correctIndex = 1,
                explanation = "صلى المسلمون أولاً نحو المسجد الأقصى قبل أن تُحوّل القبلة إلى الكعبة المشرفة بمكة.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si9",
                question = "من هو أول خليفة للمسلمين بعد وفاة النبي محمد ﷺ؟",
                options = listOf("عمر بن الخطاب", "عثمان بن عفان", "أبو بكر الصديق", "علي بن أبي طالب"),
                correctIndex = 2,
                explanation = "أبو بكر الصديق رضي الله عنه هو أول الخلفاء الراشدين وأقرب صحابة النبي ﷺ.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si10",
                question = "من هو النبي الذي يُلقّب بـ «كليم الله»؟",
                options = listOf("إبراهيم عليه السلام", "موسى عليه السلام", "عيسى عليه السلام", "نوح عليه السلام"),
                correctIndex = 1,
                explanation = "لُقّب نبي الله موسى عليه السلام بكليم الله لأن الله تعالى كلّمه تكليماً.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si11",
                question = "في أي مدينة وُلد النبي محمد ﷺ؟",
                options = listOf("المدينة المنورة", "مكة المكرمة", "الطائف", "القدس"),
                correctIndex = 1,
                explanation = "وُلد النبي محمد ﷺ في مكة المكرمة في عام الفيل.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si12",
                question = "ما اسم الغار الذي كان يتعبد فيه النبي ﷺ ونزل فيه الوحي لأول مرة؟",
                options = listOf("غار ثور", "غار حراء", "جبل أحد", "جبل عرفة"),
                correctIndex = 1,
                explanation = "نزل الوحي بأول آيات سورة العلق على النبي ﷺ في غار حراء بجبل النور.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si13",
                question = "كم عدد الصلوات المفروضة على المسلم في اليوم والليلة؟",
                options = listOf("3 صلوات", "4 صلوات", "5 صلوات", "6 صلوات"),
                correctIndex = 2,
                explanation = "الصلوات المفروضة خمس هي: الفجر، والظهر، والعصر، والمغرب، والعشاء.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si14",
                question = "ما هي السورة الوحيدة في القرآن الكريم التي لا تبدأ بـ «بسم الله الرحمن الرحيم»؟",
                options = listOf("سورة الأنفال", "سورة التوبة", "سورة محمد", "سورة النصر"),
                correctIndex = 1,
                explanation = "تُعد سورة التوبة (براءة) السورة الوحيدة في المصحف التي لا تُستفتح بالبسملة.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si15",
                question = "كم عدد أجزاء القرآن الكريم؟",
                options = listOf("20 جزءاً", "25 جزءاً", "30 جزءاً", "40 جزءاً"),
                correctIndex = 2,
                explanation = "قُسّم القرآن الكريم إلى 30 جزءاً لتيسير تلاوته ومراجعته.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si16",
                question = "من هو الصحابي الجليل المعروف بمؤذن الرسول ﷺ؟",
                options = listOf("بلال بن رباح", "سلمان الفارسي", "أبو هريرة", "خالد بن الوليد"),
                correctIndex = 0,
                explanation = "بلال بن رباح رضي الله عنه هو أول من رفع الأذان في الإسلام ومؤذن الرسول ﷺ.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si17",
                question = "ماذا تُسمى الرحلة الليلية التي انتقل فيها النبي ﷺ من المسجد الحرام إلى المسجد الأقصى؟",
                options = listOf("الهجرة", "الإسراء", "بيعة العقبة", "غزوة بدر"),
                correctIndex = 1,
                explanation = "الإسراء هو السير ليلاً من المسجد الحرام بمكة إلى المسجد الأقصى، ثم تلاه المعراج.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si18",
                question = "ما اسم الليلة المباركة التي أُنزل فيها القرآن الكريم وهي خيرٌ من ألف شهر؟",
                options = listOf("ليلة عرفة", "ليلة القدر", "ليلة النصف من شعبان", "ليلة عاشوراء"),
                correctIndex = 1,
                explanation = "تقع ليلة القدر في العشر الأواخر من رمضان، وقد خصّها الله تعالى بسورة كاملة.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si19",
                question = "ما اسم أول مسجد بُني في الإسلام عند وصول النبي ﷺ إلى المدينة المنورة؟",
                options = listOf("مسجد قباء", "المسجد النبوي", "مسجد القبلتين", "مسجد الغمامة"),
                correctIndex = 0,
                explanation = "مسجد قباء هو أول مسجد أُسس على التقوى في الإسلام على مشارف المدينة المنورة.",
                categoryTitle = "ثقافة إسلامية"
            ),
            QuizQuestion(
                id = "si20",
                question = "من هو الصحابي الذي كُلّف بجمع القرآن الكريم في عهد أبي بكر الصديق رضي الله عنه؟",
                options = listOf("زيد بن ثابت", "معاذ بن جبل", "أبيّ بن كعب", "عبد الله بن مسعود"),
                correctIndex = 0,
                explanation = "اختار أبو بكر وعمر رضي الله عنهما الصحابي زيد بن ثابت رضي الله عنه لجمع المصحف لدقته وحفظه.",
                categoryTitle = "ثقافة إسلامية"
            )
        )
    )

    val categories: List<StandaloneQuizCategory> = listOf(
        StandaloneQuizCategory(
            id = "cat_general",
            title = "معلومات عامة",
            subtitle = "معارف شاملة في الحياة والعالم",
            accentColor = CatGeneral,
            isActive = true,
            questionCountLabel = "20 سؤالاً",
            quizSet = generalKnowledgeQuiz
        ),
        StandaloneQuizCategory(
            id = "cat_islamic",
            title = "ثقافة إسلامية",
            subtitle = "القرآن والسيرة والعبادات",
            accentColor = CatArabic,
            isActive = true,
            questionCountLabel = "20 سؤالاً",
            quizSet = islamicCultureQuiz
        ),
        StandaloneQuizCategory(
            id = "cat_history",
            title = "تاريخ",
            subtitle = "حضارات وأحداث عبر العصور",
            accentColor = CatHistory,
            isActive = true,
            questionCountLabel = "20 سؤالاً",
            quizSet = HistoryGeographyQuizData.historyQuiz
        ),
        StandaloneQuizCategory(
            id = "cat_geography",
            title = "جغرافيا",
            subtitle = "دول وعواصم وتضاريس وخرائط",
            accentColor = CatCulture,
            isActive = true,
            questionCountLabel = "20 سؤالاً",
            quizSet = HistoryGeographyQuizData.geographyQuiz
        ),
        StandaloneQuizCategory(
            id = "cat_science",
            title = "علوم",
            subtitle = "فيزياء وكيمياء وأحياء وفلك",
            accentColor = CatScience,
            isActive = true,
            questionCountLabel = "20 سؤالاً",
            quizSet = ScienceSportsQuizData.scienceQuiz
        ),
        StandaloneQuizCategory(
            id = "cat_sports",
            title = "رياضة",
            subtitle = "بطولات وأرقام وقوانين رياضية",
            accentColor = CatDaily,
            isActive = true,
            questionCountLabel = "20 سؤالاً",
            quizSet = ScienceSportsQuizData.sportsQuiz
        ),
        StandaloneQuizCategory(
            id = "cat_arabic",
            title = "لغة عربية",
            subtitle = "نحو وبلاغة وأدب ومفردات",
            accentColor = CatFacts,
            isActive = false,
            questionCountLabel = "قريباً"
        ),
        StandaloneQuizCategory(
            id = "cat_english",
            title = "لغة إنجليزية",
            subtitle = "قواعد ومفردات ومحادثة مبسطة",
            accentColor = CatEnglish,
            isActive = false,
            questionCountLabel = "قريباً"
        ),
        StandaloneQuizCategory(
            id = "cat_tech",
            title = "تكنولوجيا",
            subtitle = "برمجة وحاسوب وذكاء رقمي",
            accentColor = Color(0xFF0284C7),
            isActive = false,
            questionCountLabel = "قريباً"
        ),
        StandaloneQuizCategory(
            id = "cat_logic",
            title = "ذكاء ومنطق",
            subtitle = "ألغاز وتحليل وسرعة بديهة",
            accentColor = CatWords,
            isActive = false,
            questionCountLabel = "قريباً"
        )
    )

    fun getQuizById(id: String): QuizSet? =
        categories.firstOrNull { it.quizSet?.id == id }?.quizSet
}

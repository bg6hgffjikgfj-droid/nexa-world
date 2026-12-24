package com.example.data

import com.example.model.ArticleItem
import com.example.model.EducationalFact
import com.example.model.GameItem
import com.example.model.GameType
import com.example.model.RiddleItem
import com.example.model.SectionActionType
import com.example.model.SectionCardItem
import com.example.model.WordScrambleItem
import com.example.ui.theme.CatArabic
import com.example.ui.theme.CatBrain
import com.example.ui.theme.CatCulture
import com.example.ui.theme.CatDaily
import com.example.ui.theme.CatEnglish
import com.example.ui.theme.CatFacts
import com.example.ui.theme.CatGeneral
import com.example.ui.theme.CatHistory
import com.example.ui.theme.CatScience
import com.example.ui.theme.CatWords

object EducationalContentData {

    val sections: List<SectionCardItem> = listOf(
        SectionCardItem(
            id = "sec_culture",
            title = "الاختبارات الثقافية",
            subtitle = "فنون وآداب وتراث إنساني",
            accentColor = CatCulture,
            actionType = SectionActionType.OPEN_QUIZ,
            targetQuizId = "culture"
        ),
        SectionCardItem(
            id = "sec_general",
            title = "المعلومات العامة",
            subtitle = "أسئلة شاملة ومتنوعة",
            accentColor = CatGeneral,
            actionType = SectionActionType.OPEN_QUIZ,
            targetQuizId = "general"
        ),
        SectionCardItem(
            id = "sec_science",
            title = "العلوم",
            subtitle = "فضاء وفيزياء وأحياء",
            accentColor = CatScience,
            actionType = SectionActionType.OPEN_QUIZ,
            targetQuizId = "science"
        ),
        SectionCardItem(
            id = "sec_history",
            title = "التاريخ والجغرافيا",
            subtitle = "حضارات وعواصم وخرائط",
            accentColor = CatHistory,
            actionType = SectionActionType.OPEN_QUIZ,
            targetQuizId = "history"
        ),
        SectionCardItem(
            id = "sec_arabic",
            title = "اللغة العربية",
            subtitle = "مفردات ونحو وبلاغة",
            accentColor = CatArabic,
            actionType = SectionActionType.OPEN_QUIZ,
            targetQuizId = "arabic"
        ),
        SectionCardItem(
            id = "sec_english",
            title = "اللغة الإنجليزية",
            subtitle = "كلمات وقواعد مبسطة",
            accentColor = CatEnglish,
            actionType = SectionActionType.OPEN_QUIZ,
            targetQuizId = "english"
        ),
        SectionCardItem(
            id = "sec_brain_games",
            title = "ألعاب الذكاء والتركيز",
            subtitle = "ذاكرة وانتباه وسرعة بديهة",
            accentColor = CatBrain,
            actionType = SectionActionType.OPEN_GAMES_BRAIN
        ),
        SectionCardItem(
            id = "sec_word_games",
            title = "ألعاب الكلمات والألغاز",
            subtitle = "ترتيب حروف وألغاز ذكية",
            accentColor = CatWords,
            actionType = SectionActionType.OPEN_GAMES_WORDS
        ),
        SectionCardItem(
            id = "sec_daily",
            title = "التحدي اليومي",
            subtitle = "5 أسئلة تتجدد كل يوم",
            accentColor = CatDaily,
            actionType = SectionActionType.OPEN_DAILY
        ),
        SectionCardItem(
            id = "sec_facts",
            title = "المعلومات والحقائق التعليمية",
            subtitle = "بطاقات معرفة قابلة للحفظ",
            accentColor = CatFacts,
            actionType = SectionActionType.OPEN_FACTS
        )
    )

    val games: List<GameItem> = listOf(
        GameItem(
            id = "game_color_focus",
            type = GameType.COLOR_FOCUS,
            title = "سرعة الانتباه والألوان",
            category = "ألعاب الذكاء والتركيز",
            description = "اختر لون الخط المكتوب وليس الكلمة نفسها بسرعة قبل انتهاء المؤقت!",
            skillTag = "تركيز فائق",
            accentColor = CatScience
        ),
        GameItem(
            id = "game_mental_math",
            type = GameType.MENTAL_MATH,
            title = "تحدي الحساب السريع",
            category = "ألعاب الذكاء والتركيز",
            description = "حلّ أكبر عدد من عمليات الجمع والطرح والضرب الذهني في 3 مستويات.",
            skillTag = "حساب ذهني",
            accentColor = CatGeneral
        ),
        GameItem(
            id = "game_odd_one_out",
            type = GameType.ODD_ONE_OUT,
            title = "اكتشف المختلف",
            category = "ألعاب الذكاء والتركيز",
            description = "حدد العنصر الذي لا ينتمي للمجموعة من بين 4 خيارات مع تفسير منطقي.",
            skillTag = "ملاحظة دقيقة",
            accentColor = CatCulture
        ),
        GameItem(
            id = "game_sequence_memory",
            type = GameType.SEQUENCE_MEMORY,
            title = "ذاكرة التسلسل",
            category = "ألعاب الذكاء والتركيز",
            description = "تابع تسلسل المربعات المضيئة وأعد الضغط عليها بالترتيب الصحيح!",
            skillTag = "ذاكرة عاملة",
            accentColor = CatEnglish
        ),
        GameItem(
            id = "game_word_scramble",
            type = GameType.WORD_SCRAMBLE,
            title = "ترتيب الحروف",
            category = "ألعاب الكلمات والألغاز",
            description = "كوّن 30 كلمة عربية من حروف مبعثرة مع تلميح ومؤقت ومستويات متدرجة.",
            skillTag = "ثروة لغوية",
            accentColor = CatWords
        ),
        GameItem(
            id = "game_memory",
            type = GameType.MEMORY_MATCH,
            title = "مطابقة الذاكرة",
            category = "ألعاب الذكاء والتركيز",
            description = "طابق البطاقات المتشابهة ويزيد عددها حسب المستوى (سهل، متوسط، صعب).",
            skillTag = "ذاكرة بصرية",
            accentColor = CatBrain
        ),
        GameItem(
            id = "game_riddles",
            type = GameType.RIDDLES,
            title = "تحدي الألغاز الذكية",
            category = "ألعاب الكلمات والألغاز",
            description = "20 لغزاً منطقياً وثقافياً مع تلميحات اختيارية ومستويات ونقاط.",
            skillTag = "تفكير منطقي",
            accentColor = CatHistory
        ),
        GameItem(
            id = "game_quick_wit",
            type = GameType.QUICK_WIT,
            title = "سرعة البديهة",
            category = "ألعاب الذكاء والتركيز",
            description = "أسئلة قصيرة سريعة خلال وقت محدد ونقاط مضاعفة للإجابة الأسرع!",
            skillTag = "سرعة رد فعل",
            accentColor = CatDaily
        )
    )

    val articles: List<ArticleItem> = listOf(
        ArticleItem(
            id = "art_memory",
            title = "كيف تقوّي ذاكرتك وتحتفظ بالمعلومات لفترة أطول؟",
            category = "تطوير الذات والتعلم",
            summary = "تعرف على أساليب عملية مثبتة علمياً مثل الاستدعاء النشط والتكرار المتباعد لرفع كفاءة التذكر.",
            readMinutes = 4,
            publishDate = "دليل تعليمي",
            paragraphs = listOf(
                "الكثير من المتعلمين يكتفون بإعادة قراءة النصوص عدة مرات، إلا أن الدراسات التربوية توضح أن هذه الطريقة تعطي إحساساً خادعاً بالفهم دون ترسيخ فعلي في الذاكرة طويلة المدى.",
                "يُعد «الاستدعاء النشط» واحداً من أقوى أساليب التعلم: بدلاً من النظر مباشرة إلى المعلومة، أغلق الصفحة وحاول شرحها بأسلوبك أو اختبر نفسك عبر سؤال قصير.",
                "كما يساعد «التكرار المتباعد» في محاربة منحنى النسيان؛ إذ تكفي مراجعة المعلومة بعد يوم، ثم بعد ثلاثة أيام، ثم بعد أسبوع لتبقى ثابتة بجهد أقل بكثير.",
                "لا تنسَ أن النوم الجيد والتركيز على مهمة واحدة دون تشتت هما الحجر الأساس لنقل المعلومات من الذاكرة المؤقتة إلى الذاكرة الدائمة."
            ),
            keyTakeaway = "الاختبار الذاتي المنتظم أكثر فاعلية من إعادة القراءة السلبية."
        ),
        ArticleItem(
            id = "art_golden_age",
            title = "إشراقة العلوم في العصر الذهبي: كيف صُنعت نهضة المعرفة؟",
            category = "التاريخ والحضارة",
            summary = "نظرة مركزة على دور بيت الحكمة والمكتبات العربية في حفظ العلوم وتطوير المنهج التجريبي.",
            readMinutes = 5,
            publishDate = "مقال معرفي",
            paragraphs = listOf(
                "في القرن التاسع الميلادي، تحولت بغداد ومدن أخرى مثل قرطبة ودمشق والقاهرة إلى حواضر علمية جمعت العلماء من ثقافات متعددة لتبادل الأفكار والترجمة.",
                "لم يقتصر الدور على الترجمة فحسب، بل أضاف العلماء اكتشافات جوهرية في الجبر مع الخوارزمي، والبصريات مع ابن الهيثم، والطب مع ابن سينا والرازي.",
                "اعتمد ابن الهيثم على التجربة والملاحظة الدقيقة لاختبار الفرضيات حول طبيعة الضوء، مما وضع ركيزة مبكرة للمنهج العلمي الحديث.",
                "هذا التراث يذكرنا بأن التقدم المعرفي يزدهر حين تتكامل القراءة المفتوحة مع التساؤل والتجريب المستمر."
            ),
            keyTakeaway = "المعرفة تتضاعف حين تلتقي الترجمة الدقيقة بالتجربة والابتكار."
        ),
        ArticleItem(
            id = "art_deep_focus",
            title = "قوة التركيز العميق في عالم مليء بالمشتتات",
            category = "مهارات العقل",
            summary = "خطوات بسيطة لبناء بيئة تعلم هادئة وتدريب ذهنك على الانتباه المتواصل.",
            readMinutes = 3,
            publishDate = "نصائح يومية",
            paragraphs = listOf(
                "الانتقال السريع بين الإشعارات والمقاطع القصيرة يرهق الدماغ ويقلل من قدرته على الغوص في الأفكار المركبة أو القراءة الممتعة.",
                "جرّب قاعدة الجلسة المركزة: خصص 25 دقيقة كاملة للتعلم أو القراءة دون مقاطعة، تليها 5 دقائق من الاستراحة الحقيقية بعيداً عن الشاشة.",
                "الألعاب الذهنية البسيطة مثل مطابقة الذاكرة وتحدي الألوان تساعد بدورها على تدريب الانتباه الانتقائي وزيادة المرونة المعرفية."
            ),
            keyTakeaway = "جلسة قصيرة عالية التركيز تتفوق على ساعات من التشتت."
        ),
        ArticleItem(
            id = "art_arabic_beauty",
            title = "جماليات اللغة العربية: كيف تضاعف ثروتك اللغوية؟",
            category = "اللغة العربية",
            summary = "استراتيجيات ممتعة لاكتساب مفردات عربية فصيحة واستخدامها بسلاسة في التعبير والكتابة.",
            readMinutes = 4,
            publishDate = "مقال لغوي",
            paragraphs = listOf(
                "تتميز العربية بنظام الجذر والاشتقاق؛ فمن جذر ثلاثي واحد مثل (ع-ل-م) تتفرع كلمات كثيرة مثل: علم، عالم، متعلم، تعليم، معلم، ومعلومات.",
                "لفهم الكلمات الجديدة بسرعة، اربطها بجذرها وبسياق الجملة بدلاً من حفظها منعزلة.",
                "القراءة اليومية لمقال قصير وحل ألغاز الكلمات والحروف تمنحك مرونة كبيرة في استحضار اللفظ الدقيق وقت الحاجة."
            ),
            keyTakeaway = "فهم الجذور اللغوية يفتح لك أبواب مئات الكلمات دفعة واحدة."
        ),
        ArticleItem(
            id = "art_space_wonders",
            title = "حقائق مدهشة عن المجموعة الشمسية قد تسمعها لأول مرة",
            category = "العلوم والفلك",
            summary = "رحلة سريعة بين كواكب الشمس، من حرارة الزهرة اللافتة إلى يوم المريخ الشبيه بالأرض.",
            readMinutes = 4,
            publishDate = "علوم مبسطة",
            paragraphs = listOf(
                "رغم أن كوكب عطارد هو الأقرب إلى الشمس، فإن كوكب الزهرة هو الأشد حرارة بسبب غلافه الجوي الكثيف الغني بثاني أكسيد الكربون الذي يحبس الحرارة.",
                "أما كوكب المريخ، فيبلغ طول يومه نحو 24 ساعة و37 دقيقة، وهو قريب جداً من طول يومنا على الأرض، لكن سنته أطول لأن مداره أبعد.",
                "وعلى كوكب المشتري العملاق، توجد عاصفة «البقعة الحمراء الكبرى» التي تفوق الأرض حجماً وتستمر منذ مئات السنين."
            ),
            keyTakeaway = "الظواهر الكونية تكشف لنا كيف يصنع الغلاف الجوي فرقاً هائلاً في طبيعة الكوكب."
        ),
        ArticleItem(
            id = "art_english_habits",
            title = "5 عادات يومية سهلة لتطوير لغتك الإنجليزية",
            category = "اللغة الإنجليزية",
            summary = "خطة خفيفة لا تتطلب سوى دقائق يومية لتثبيت المفردات الشائعة وفهم التراكيب الأساسية.",
            readMinutes = 3,
            publishDate = "تعلم اللغات",
            paragraphs = listOf(
                "تعلّم اللغة يشبه الرياضة؛ التدرج اليومي القليل أفضل بكثير من المذاكرة المكثفة مرة واحدة في الأسبوع.",
                "احرص على تعلم 3 كلمات جديدة داخل جملة كاملة وليس ككلمات منفردة، حتى يسهل على ذهنك استدعاؤها في المواقف الحقيقية.",
                "اختبر نفسك أسبوعياً في الاختبار التفاعلي للغة الإنجليزية، وراقب تطور فهمك للمرادفات والأزمنة."
            ),
            keyTakeaway = "السياق اليومي هو أسرع طريق لتثبيت مفردات أي لغة جديدة."
        ),
        ArticleItem(
            id = "art_critical_thinking",
            title = "كيف تنمّي التفكير النقدي وتميّز المعلومة الدقيقة؟",
            category = "مهارات العقل",
            summary = "مهارات عملية بسيطة للتحقق من المعلومات وبناء رأي متوازن مبني على الدليل.",
            readMinutes = 4,
            publishDate = "دليل تفكير",
            paragraphs = listOf(
                "في عصر تتدفق فيه المعلومات بسرعة هائلة، يصبح التفكير النقدي مهارة ضرورية لفصل الحقائق الموثقة عن الانطباعات أو الشائعات.",
                "ابدأ دائماً بطرح ثلاثة أسئلة هادئة: من مصدر المعلومة؟ وما الدليل الذي يدعمها؟ وهل هناك تفسير آخر محتمل؟",
                "تساعدك قراءة وجهات نظر متنوعة وممارسة الألغاز المنطقية على ملاحظة الترابطات والافتراضات المخفية في النصوص.",
                "تذكر أن التريث قبل الحكم علامة وعي ومعرفة حقيقية وليس تردداً."
            ),
            keyTakeaway = "السؤال الجيد يقيك من التسرع ويفتح أمامك فهماً أعمق للحقائق."
        ),
        ArticleItem(
            id = "art_mental_math",
            title = "أسرار الحساب الذهني السريع في حياتك اليومية",
            category = "العلوم والرياضيات",
            summary = "حيل حسابية ذكية تساعدك على إجراء العمليات الذهنية بسرعة وثقة دون حاسبة.",
            readMinutes = 3,
            publishDate = "مهارات عملية",
            paragraphs = listOf(
                "لتبسيط عمليات الجمع الكبيرة، قسّم الأرقام إلى عشرات وآحاد؛ فبدلاً من جمع 47 + 38 مباشرة، اجمع 40 + 30 = 70 ثم 7 + 8 = 15 ليكون الناتج 85.",
                "وعند الضرب في 9، اضرب العدد في 10 ثم اطرح منه العدد نفسه؛ فمثلاً 9 × 7 = 70 − 7 = 63.",
                "المواظبة على تحدي الحساب السريع لدقيقتين يومياً تُبقي ذهنك متيقظاً وتقوي ذاكرتك العاملة بمتعة."
            ),
            keyTakeaway = "تقسيم الأرقام الذكية يجعل الحساب الذهني أسهل وأسرع بكثير."
        )
    )

    val facts: List<EducationalFact> = listOf(
        EducationalFact("f1", "العلوم", "قوة الدماغ البشري", "رغم أن وزن الدماغ يمثل نحو 2% فقط من وزن الجسم، فإنه يستهلك ما يقارب 20% من طاقة الجسم اليومية."),
        EducationalFact("f2", "الفضاء", "سرعة الضوء", "ينتقل الضوء في الفراغ بسرعة تقارب 300 ألف كيلومتر في الثانية، أي يمكنه الدوران حول الأرض أكثر من 7 مرات في الثانية الواحدة."),
        EducationalFact("f3", "الطبيعة", "ذاكرة الأخطبوط", "يمتلك الأخطبوط ثلاثة قلوب ودمه أزرق اللون بسبب احتوائه على عنصر النحاس بدلاً من الحديد."),
        EducationalFact("f4", "الجغرافيا", "دولة الألف جزيرة وأكثر", "تُعد السويد من أكثر دول العالم احتواءً على الجزر، إذ يُقدّر عدد جزرها بأكثر من 200 ألف جزيرة صغيرة وكبيرة."),
        EducationalFact("f5", "اللغة العربية", "ثراء المفردات", "تضم المعاجم العربية التاريخية عدداً ضخماً من الجذور والمشتقات، مما يمنح المتحدث دقة عالية في وصف المعاني الدقيقة."),
        EducationalFact("f6", "التاريخ", "اختراع الورق", "ظهر الورق بشكله المبكر في الصين قبل نحو ألفي عام، ثم انتشر عبر طرق التجارة والحضارة الإسلامية إلى أوروبا."),
        EducationalFact("f7", "العلوم", "عسل لا يفسد", "يُعد العسل الطبيعي من الأغذية النادرة التي تدوم لفترات طويلة جداً دون تلف إذا حُفظ مغلقاً بعيداً عن الرطوبة."),
        EducationalFact("f8", "الفضاء", "صمت الفضاء", "لا تنتقل الموجات الصوتية في الفضاء الخارجي لعدم وجود هواء أو وسط مادي ينقل الاهتزازات الصوتية."),
        EducationalFact("f9", "الصحة والمعرفة", "تأثير النوم على التعلم", "أثناء النوم العميق يعيد الدماغ ترتيب المعلومات والمهارات التي تعلمتها خلال النهار ويثبّتها في الذاكرة."),
        EducationalFact("f10", "الطبيعة", "رقصة النحل", "تستخدم النحلة «رقصة» خاصة لإخبار زميلاتها في الخلية بموقع الزهور واتجاهها والمسافة إليها بدقة لافتة."),
        EducationalFact("f11", "الجغرافيا", "البحر الميت", "يُعد شاطئ البحر الميت أخفض نقطة على اليابسة فوق سطح الأرض، وترتفع ملوحته كثيراً لدرجة تمنع الغرق بسهولة."),
        EducationalFact("f12", "التقنية", "أصل كلمة خوارزمية", "اشتُق مصطلح Algorithm في علوم الحاسوب والرياضيات من اسم العالم محمد بن موسى الخوارزمي."),
        EducationalFact("f13", "اللغة الإنجليزية", "كلمات عربية في الإنجليزية", "دخلت عشرات الكلمات العربية إلى الإنجليزية مثل: Algebra (الجبر)، Coffee (قهوة)، Sugar (سكر)، وCotton (قطن)."),
        EducationalFact("f14", "العلوم", "بصمة الإصبع الفريدة", "حتى التوائم المتماثلة تماماً لا يشتركون في بصمات الأصابع نفسها؛ لأنها تتشكل تحت تأثير عوامل دقيقة داخل الرحم."),
        EducationalFact("f15", "الرياضيات", "الصفر في التاريخ", "لعب العلماء العرب دوراً محورياً في نشر مفهوم الصفر والنظام العشري، مما أحدث ثورة في الحساب والهندسة والعلوم."),
        EducationalFact("f16", "الطبيعة", "عمر أشجار السيكويا", "تستطيع بعض أشجار السيكويا العملاقة أن تعيش أكثر من 2000 عام، وتعد من أطول الكائنات الحية على سطح الأرض."),
        EducationalFact("f17", "الجغرافيا", "عدد اللغات في العالم", "يُقدّر عدد اللغات الحية المحكية في العالم اليوم بنحو 7000 لغة تقريباً، لكن معظم السكان يتحدثون عدداً محدوداً من اللغات الكبرى."),
        EducationalFact("f18", "الفضاء", "يوم الزهرة الأطول من سنته", "يدور كوكب الزهرة حول محوره ببطء شديد، لدرجة أن دورته الواحدة حول نفسه أطول من دورته حول الشمس."),
        EducationalFact("f19", "العلوم", "سر زرقة السماء", "تبدو السماء زرقاء نهاراً لأن الغلاف الجوي يشتت الموجات الضوئية الزرقاء القصيرة من ضوء الشمس أكثر من الألوان الأخرى."),
        EducationalFact("f20", "التاريخ", "أول بوصلة ملاحية", "استخدم الملاحون الصينيون والعرب البوصلة لتحديد الاتجاهات في البحر، ما فتح عصراً جديداً في الاستكشاف الجغرافي.")
    )

    val riddles: List<RiddleItem> = GamesContentData.riddleItems

    val wordScrambles: List<WordScrambleItem> = GamesContentData.wordScrambleItems
}

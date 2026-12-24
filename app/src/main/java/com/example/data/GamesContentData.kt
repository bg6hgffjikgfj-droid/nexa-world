package com.example.data

import com.example.model.GameDifficulty
import com.example.model.RiddleItem
import com.example.model.WordScrambleItem

data class WordScrambleEntry(
    val id: String,
    val word: String,
    val clue: String,
    val topic: String,
    val difficulty: GameDifficulty
)

data class RiddleEntry(
    val id: String,
    val question: String,
    val hint: String,
    val answer: String,
    val explanation: String,
    val difficulty: GameDifficulty
)

data class QuickWitQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val difficulty: GameDifficulty
)

data class OddOneOutPuzzle(
    val id: String,
    val prompt: String,
    val items: List<String>,
    val oddIndex: Int,
    val explanation: String,
    val difficulty: GameDifficulty
)

object GamesContentData {

    /**
     * 30 unique original Arabic words for Word Scramble (10 Easy, 10 Medium, 10 Hard).
     */
    val wordScrambles: List<WordScrambleEntry> = listOf(
        // EASY (10 words: 4–5 letters, familiar concepts)
        WordScrambleEntry("w1", "قلم", "أداة نكتب بها الحروف والأفكار على الورق", "مدرسة", GameDifficulty.EASY),
        WordScrambleEntry("w2", "كتاب", "رفيق القارئ الذي يضم الصفحات والمعارف", "ثقافة", GameDifficulty.EASY),
        WordScrambleEntry("w3", "محيط", "مسطح مائي مالح ضخم يضم قارات العالم", "جغرافيا", GameDifficulty.EASY),
        WordScrambleEntry("w4", "مجرة", "تجمع هائل من النجوم والكواكب والغازات", "فضاء", GameDifficulty.EASY),
        WordScrambleEntry("w5", "قمر", "جرم سماوي يدور حول الأرض ويضيء ليلاً", "فضاء", GameDifficulty.EASY),
        WordScrambleEntry("w6", "نهر", "مجرى مائي عذب يجري بين الضفاف نحو البحر", "جغرافيا", GameDifficulty.EASY),
        WordScrambleEntry("w7", "ذكاء", "القدرة على التحليل وحل المشكلات بمرونة", "مهارات", GameDifficulty.EASY),
        WordScrambleEntry("w8", "منطق", "أسلوب التفكير السليم والاستدلال المنظم", "عقل", GameDifficulty.EASY),
        WordScrambleEntry("w9", "علوم", "معارف منظمة تدرس الطبيعة والكون والتجارب", "تعلم", GameDifficulty.EASY),
        WordScrambleEntry("w10", "شمس", "النجم المركزي الذي يمد الأرض بالضوء والحرارة", "فضاء", GameDifficulty.EASY),

        // MEDIUM (10 words: 5 letters, rich cultural & scientific vocabulary)
        WordScrambleEntry("w11", "معرفة", "ما يكتسبه الإنسان بالقراءة والتجربة والبحث", "ثقافة", GameDifficulty.MEDIUM),
        WordScrambleEntry("w12", "تاريخ", "علم دراسة أحداث الماضي والحضارات الإنسانية", "حضارة", GameDifficulty.MEDIUM),
        WordScrambleEntry("w13", "ذاكرة", "قدرة الدماغ على تخزين المعلومات واستدعائها", "عقل", GameDifficulty.MEDIUM),
        WordScrambleEntry("w14", "بلاغة", "فن التعبير الجميل والدقيق في اللغة العربية", "لغة", GameDifficulty.MEDIUM),
        WordScrambleEntry("w15", "تجربة", "خطوة أساسية في المنهج العلمي لاختبار الفرضية", "علوم", GameDifficulty.MEDIUM),
        WordScrambleEntry("w16", "قراءة", "أفضل عادة يومية لتوسيع آفاق التفكير", "تعلم", GameDifficulty.MEDIUM),
        WordScrambleEntry("w17", "بوصلة", "أداة ملاحية لتحديد الاتجاهات الجغرافية الأربعة", "استكشاف", GameDifficulty.MEDIUM),
        WordScrambleEntry("w18", "مكتبة", "مكان يجمع الكتب والمراجع للمطالعة والبحث", "ثقافة", GameDifficulty.MEDIUM),
        WordScrambleEntry("w19", "خريطة", "رسم توضيحي لمعالم الأرض والدول والبحار", "جغرافيا", GameDifficulty.MEDIUM),
        WordScrambleEntry("w20", "إبداع", "القدرة على ابتكار أفكار وحلول جديدة ومميزة", "مهارات", GameDifficulty.MEDIUM),

        // HARD (10 words: 5–7 letters, deeper academic & knowledge terms)
        WordScrambleEntry("w21", "فلسفة", "حب الحكمة وطرح الأسئلة العميقة حول الوجود", "فكر", GameDifficulty.HARD),
        WordScrambleEntry("w22", "حضارة", "منجزات الإنسان الثقافية والعمرانية عبر العصور", "تاريخ", GameDifficulty.HARD),
        WordScrambleEntry("w23", "خوارزمية", "خطوات منطقية متسلسلة لحل مسألة أو برمجتها", "تقنية", GameDifficulty.HARD),
        WordScrambleEntry("w24", "موسوعة", "مرجع ضخم يضم معارف شاملة في شتى العلوم", "ثقافة", GameDifficulty.HARD),
        WordScrambleEntry("w25", "استنتاج", "الوصول إلى نتيجة عقلية من خلال المقدمات والأدلة", "منطق", GameDifficulty.HARD),
        WordScrambleEntry("w26", "ابتكار", "تحويل فكرة جديدة إلى حل عملي ذي قيمة", "مهارات", GameDifficulty.HARD),
        WordScrambleEntry("w27", "مختبر", "مكان مجهز لإجراء التجارب العلمية والقياسات", "علوم", GameDifficulty.HARD),
        WordScrambleEntry("w28", "جاذبية", "قوة طبيعية تشد الأجسام نحو مركز الكوكب", "فيزياء", GameDifficulty.HARD),
        WordScrambleEntry("w29", "قارات", "الكتل الأرضية الكبرى السبع التي تشكّل اليابسة", "جغرافيا", GameDifficulty.HARD),
        WordScrambleEntry("w30", "معاجم", "كتب مرجعية تشرح معاني الكلمات وأصولها اللغوية", "لغة", GameDifficulty.HARD)
    )

    val wordScrambleItems: List<WordScrambleItem> = wordScrambles.map {
        WordScrambleItem(id = it.id, word = it.word, clue = it.clue, topic = it.topic)
    }

    /**
     * 20 unique original Arabic logic & cultural riddles (7 Easy, 7 Medium, 6 Hard).
     */
    val riddles: List<RiddleEntry> = listOf(
        // EASY (7)
        RiddleEntry(
            id = "r1",
            question = "ما هو الشيء الذي يملك أسناناً كثيرة لكنه لا يعض أبداً؟",
            hint = "تستخدمه يومياً لترتيب مظهرك أمام المرآة.",
            answer = "المشط",
            explanation = "المشط له أسنان لتمشيط الشعر فقط ولا يعض.",
            difficulty = GameDifficulty.EASY
        ),
        RiddleEntry(
            id = "r2",
            question = "ما هو الشيء الذي يكتب ولا يقرأ، ويمشي دون أقدام؟",
            hint = "رفيقك الأول في المدرسة والدفتر.",
            answer = "القلم",
            explanation = "القلم يخط الحروف ولا يقرؤها بنفسه.",
            difficulty = GameDifficulty.EASY
        ),
        RiddleEntry(
            id = "r3",
            question = "ما هو الشيء الذي يجري ولا يمشي، وله فم ولا يتكلم؟",
            hint = "مرتبط بالماء والجغرافيا.",
            answer = "النهر",
            explanation = "للنهر مجرى ومصب ويُقال «يجري النهر» مجازاً.",
            difficulty = GameDifficulty.EASY
        ),
        RiddleEntry(
            id = "r4",
            question = "ما هو الشيء الذي إذا كسرته فقط تستطيع الاستفادة منه؟",
            hint = "تتناوله في وجبة الإفطار غالباً.",
            answer = "البيضة",
            explanation = "لا يُستخدم محتوى البيضة قبل كسر قشرتها.",
            difficulty = GameDifficulty.EASY
        ),
        RiddleEntry(
            id = "r5",
            question = "ما هو الشيء الذي يحمل مئات القصص والمعارف دون أن ينطق بحرف واحد؟",
            hint = "ستجده على رفوف المكتبة.",
            answer = "الكتاب",
            explanation = "الكتاب يضم أفكاراً وحكايات دون صوت.",
            difficulty = GameDifficulty.EASY
        ),
        RiddleEntry(
            id = "r6",
            question = "ما هو الشيء الذي له عقارب لكنه لا يلسع؟",
            hint = "تستعين به لتنظيم وقتك يومياً.",
            answer = "الساعة",
            explanation = "عقارب الساعة تشير إلى الساعات والدقائق فقط.",
            difficulty = GameDifficulty.EASY
        ),
        RiddleEntry(
            id = "r7",
            question = "ما هو الشيء الذي لا يبتل مهما نزل تحت الماء؟",
            hint = "يتبعك حين تمشي في الشمس.",
            answer = "الظل",
            explanation = "الظل انعكاس بصري لغياب الضوء وليس جسماً مادياً.",
            difficulty = GameDifficulty.EASY
        ),

        // MEDIUM (7)
        RiddleEntry(
            id = "r8",
            question = "ما هو الشيء الذي كلما أخذت منه كَبُر، وكلما وضعت فيه صَغُر؟",
            hint = "تراها في الأرض أو في الرمل عند البناء.",
            answer = "الحفرة",
            explanation = "كلما أزلنا التراب من الحفرة اتسعت وكبرت.",
            difficulty = GameDifficulty.MEDIUM
        ),
        RiddleEntry(
            id = "r9",
            question = "ما الذي يوجد في وسط «مكة» ويوجد في أول «كتاب»؟",
            hint = "فكّر في الحروف وليس في المعنى.",
            answer = "حرف الكاف",
            explanation = "حرف الكاف يقع في وسط كلمة «مـكـة» وفي أول كلمة «كـتاب».",
            difficulty = GameDifficulty.MEDIUM
        ),
        RiddleEntry(
            id = "r10",
            question = "ما هو الشيء الذي كلما زاد نقص؟",
            hint = "يمر على الجميع عاماً بعد عام.",
            answer = "العمر",
            explanation = "كلما زادت سنواتنا المنقضية نقص ما تبقى من الوقت.",
            difficulty = GameDifficulty.MEDIUM
        ),
        RiddleEntry(
            id = "r11",
            question = "ما هو البيت الذي لا يسكنه أحد ولا أبواب فيه؟",
            hint = "تقرؤه في القصائد العربية.",
            answer = "بيت الشعر",
            explanation = "بيت الشعر وحدة شعرية أدبية وليس منزلاً حقيقياً.",
            difficulty = GameDifficulty.MEDIUM
        ),
        RiddleEntry(
            id = "r12",
            question = "ما هي الكلمة العربية التي تُقرأ من اليمين ومن اليسار بالطريقة نفسها وهي اسم ثمرة؟",
            hint = "ثلاثة أحرف تبدأ وتنتهي بحرف التاء.",
            answer = "توت",
            explanation = "كلمة «توت» متناظرة لفظاً وكتابة من الجهتين.",
            difficulty = GameDifficulty.MEDIUM
        ),
        RiddleEntry(
            id = "r13",
            question = "ما هو الشيء الذي يُكسر بمجرد أن تنطق باسمه؟",
            hint = "يسود المكان عندما يتوقف الجميع عن الكلام.",
            answer = "الصمت",
            explanation = "نطق أي كلمة — ومنها اسمه — ينهي حالة الصمت فوراً.",
            difficulty = GameDifficulty.MEDIUM
        ),
        RiddleEntry(
            id = "r14",
            question = "ما هو الشيء الذي له رقبة لكنه بلا رأس؟",
            hint = "تحفظ فيها الماء أو العصير.",
            answer = "الزجاجة",
            explanation = "تُسمى الفتحة العلوية الضيقة للزجاجة «عنق الزجاجة».",
            difficulty = GameDifficulty.MEDIUM
        ),

        // HARD (6)
        RiddleEntry(
            id = "r15",
            question = "أمامك 3 غرف: الأولى مليئة بالنار، الثانية بالأسود الجائعة منذ 3 سنوات، الثالثة بأرض زلقة. أيها أكثر أماناً؟",
            hint = "انتبه للمدة الزمنية المذكورة في الغرفة الثانية!",
            answer = "الغرفة الثانية",
            explanation = "الأسود التي لم تأكل منذ 3 سنوات لا يمكن أن تبقى حية.",
            difficulty = GameDifficulty.HARD
        ),
        RiddleEntry(
            id = "r16",
            question = "ما هو الشيء الذي تشتريه لتستخدمه لكنك لا تراه وقت استخدامه؟",
            hint = "مرتبط بعالم الأحلام والراحة ليلاً.",
            answer = "الوسادة وقت النوم",
            explanation = "عندما تنام وتغمض عينيك لا ترى الوسادة أو السرير رغم استخدامهما.",
            difficulty = GameDifficulty.HARD
        ),
        RiddleEntry(
            id = "r17",
            question = "رجل يمشي في المطر الغزير دون مظلة أو قبعة، ومع ذلك لم يبتل شعر رأسه أبداً. كيف؟",
            hint = "فكّر في صفة شخصية للرجل لا تتعلق بالملابس.",
            answer = "لأنه أصلع",
            explanation = "ليس على رأسه شعر حتى يبتل من ماء المطر.",
            difficulty = GameDifficulty.HARD
        ),
        RiddleEntry(
            id = "r18",
            question = "ما هو الشيء الذي تملكه أنت وحدك، لكن الآخرين يستخدمونه أكثر منك بكثير؟",
            hint = "تُنادى به في المدرسة والمنزل كل يوم.",
            answer = "اسمك",
            explanation = "أنت تملك اسمك، لكن المحيطين بك ينطقون به أكثر مما تنطقه أنت.",
            difficulty = GameDifficulty.HARD
        ),
        RiddleEntry(
            id = "r19",
            question = "يسير بسرعة أمامك كل يوم، يخبرك بالحاضر ولا ينطق بصوت، وتحتاج إلى النظر إليه لتخطط لمستقبلك. ما هو؟",
            hint = "يعرض الأيام والأسابيع والشهور.",
            answer = "التقويم",
            explanation = "التقويم يتابع تقدم الأيام وينظم المواعيد والمستقبل.",
            difficulty = GameDifficulty.HARD
        ),
        RiddleEntry(
            id = "r20",
            question = "في سباق جري، تجاوزتُ الشخص الذي كان في المركز الثاني. ففي أي مركز أصبحتُ الآن؟",
            hint = "انتبه: أنت حللت محل من تجاوزته لا محل من يسبقه!",
            answer = "المركز الثاني",
            explanation = "بتجاوزك صاحب المركز الثاني تصبح أنت الثاني ويصبح هو الثالث.",
            difficulty = GameDifficulty.HARD
        )
    )

    val riddleItems: List<RiddleItem> = riddles.map {
        RiddleItem(
            id = it.id,
            question = it.question,
            hint = it.hint,
            answer = it.answer,
            explanation = it.explanation
        )
    }

    /**
     * 18 rapid-fire Quick Wit questions (6 Easy, 6 Medium, 6 Hard).
     */
    val quickWitQuestions: List<QuickWitQuestion> = listOf(
        // EASY (6)
        QuickWitQuestion("qw1", "كم يوماً في الأسبوع الواحد؟", listOf("5 أيام", "6 أيام", "7 أيام", "8 أيام"), 2, "يتكوّن الأسبوع من 7 أيام.", GameDifficulty.EASY),
        QuickWitQuestion("qw2", "ما ناتج 9 × 3؟", listOf("24", "27", "21", "30"), 1, "9 × 3 يساوي 27.", GameDifficulty.EASY),
        QuickWitQuestion("qw3", "أي كوكب يُعرف بالكوكب الأحمر؟", listOf("المريخ", "الزهرة", "زحل", "عطارد"), 0, "سطح المريخ غني بأكسيد الحديد المائل للحمرة.", GameDifficulty.EASY),
        QuickWitQuestion("qw4", "كم عدد أضلاع المربع؟", listOf("3", "4", "5", "6"), 1, "المربع شكل رباعي متساوي الأضلاع.", GameDifficulty.EASY),
        QuickWitQuestion("qw5", "ما عكس كلمة «نور»؟", listOf("صباح", "شعاع", "ظلام", "بريق"), 2, "الضد المباشر للنور هو الظلام.", GameDifficulty.EASY),
        QuickWitQuestion("qw6", "كم دقيقة في نصف ساعة؟", listOf("15 دقيقة", "20 دقيقة", "30 دقيقة", "45 دقيقة"), 2, "الساعة 60 دقيقة ونصفها 30 دقيقة.", GameDifficulty.EASY),

        // MEDIUM (6)
        QuickWitQuestion("qw7", "إذا كان لديك 3 تفاحات وأخذت منها 2، فكم تفاحة معك؟", listOf("واحدة", "اثنتان", "ثلاث", "صفر"), 1, "التفاحتان اللتان أخذتهما أصبحتا معك!", GameDifficulty.MEDIUM),
        QuickWitQuestion("qw8", "أي شهر ميلادي يمكن أن يكون 28 يوماً؟", listOf("فبراير فقط", "كل الشهور", "أبريل فقط", "ديسمبر فقط"), 1, "كل الشهور تحتوي على الأقل على 28 يوماً.", GameDifficulty.MEDIUM),
        QuickWitQuestion("qw9", "ما العدد التالي في النمط: 2، 4، 8، 16، ...؟", listOf("20", "24", "30", "32"), 3, "كل عدد يُضرب في 2 ليظهر التالي.", GameDifficulty.MEDIUM),
        QuickWitQuestion("qw10", "كم يساوي نصف الـ 90؟", listOf("35", "40", "45", "50"), 2, "90 ÷ 2 = 45.", GameDifficulty.MEDIUM),
        QuickWitQuestion("qw11", "أي من الكلمات التالية تدل على أداة تحديد اتجاهات؟", listOf("منظار", "بوصلة", "ميزان", "ساعة"), 1, "البوصلة تحدد الشمال والاتجاهات الأربعة.", GameDifficulty.MEDIUM),
        QuickWitQuestion("qw12", "ما هو الغاز الأكثر وفرة في الهواء الذي نتنفسه؟", listOf("الأكسجين", "النيتروجين", "الهيليوم", "الكلور"), 1, "يشكّل النيتروجين نحو 78% من الغلاف الجوي.", GameDifficulty.MEDIUM),

        // HARD (6)
        QuickWitQuestion("qw13", "إذا كانت الساعة الآن 3:15، فكم تصبح بعد 45 دقيقة؟", listOf("3:55", "4:00", "4:15", "4:05"), 1, "15 + 45 = 60 دقيقة، أي تصبح الرابعة تماماً.", GameDifficulty.HARD),
        QuickWitQuestion("qw14", "ناتج: (8 + 4) ÷ 3 × 2 = ؟", listOf("6", "8", "10", "12"), 1, "12 ÷ 3 = 4، ثم 4 × 2 = 8.", GameDifficulty.HARD),
        QuickWitQuestion("qw15", "ما الرقم المفقود في السلسلة: 3، 6، 11، 18، ...؟", listOf("25", "27", "29", "24"), 1, "الفروقات تزيد بمقدار +2: (+3، +5، +7، +9) => 18 + 9 = 27.", GameDifficulty.HARD),
        QuickWitQuestion("qw16", "أيهما أثقل: كيلوغرام من الحديد أم كيلوغرام من الريش؟", listOf("الحديد أثقل", "الريش أثقل", "متساويان", "حسب الحرارة"), 2, "كلاهما يزن كيلوغراماً واحداً بالضبط.", GameDifficulty.HARD),
        QuickWitQuestion("qw17", "مجموع زاويتين في مثلث 110°، فما قياس الزاوية الثالثة؟", listOf("60°", "70°", "80°", "90°"), 1, "مجموع زوايا المثلث 180°، لذا 180 − 110 = 70°.", GameDifficulty.HARD),
        QuickWitQuestion("qw18", "إذا كتبت الأرقام من 1 إلى 10، فكم عدد الأرقام الفردية؟", listOf("4", "5", "6", "3"), 1, "الأرقام الفردية هي: 1، 3، 5، 7، 9 (عددها 5).", GameDifficulty.HARD)
    )

    /**
     * 18 Odd-One-Out puzzles (6 Easy, 6 Medium, 6 Hard).
     */
    val oddOneOutPuzzles: List<OddOneOutPuzzle> = listOf(
        // EASY (6)
        OddOneOutPuzzle("ooo1", "اختر الكلمة المختلفة عن المجموعة:", listOf("تفاحة", "موزة", "برتقالة", "كرسي"), 3, "الكرسي قطعة أثاث والباقي فواكه.", GameDifficulty.EASY),
        OddOneOutPuzzle("ooo2", "أي عنصر لا ينتمي لبقية المجموعة؟", listOf("الرياض", "القاهرة", "عمّان", "النيل"), 3, "النيل نهر والباقي عواصم عربية.", GameDifficulty.EASY),
        OddOneOutPuzzle("ooo3", "حدد الكلمة الشاذة بين الأربعة:", listOf("مثلث", "مربع", "دائرة", "ساعة"), 3, "الساعة أداة قياس وقت والباقي أشكال هندسية.", GameDifficulty.EASY),
        OddOneOutPuzzle("ooo4", "أي من هذه الكلمات ليست لوناً؟", listOf("أزرق", "ذهبي", "أخضر", "خشب"), 3, "الخشب مادة طبيعية والباقي ألوان.", GameDifficulty.EASY),
        OddOneOutPuzzle("ooo5", "اكتشف المختلف في عالم الحيوان:", listOf("أسد", "نمر", "فهد", "صقر"), 3, "الصقر طائر والباقي من السنوريات الثديية.", GameDifficulty.EASY),
        OddOneOutPuzzle("ooo6", "أي أداة مختلفة عن البقية؟", listOf("قلم", "دفتر", "ممحاة", "وسادة"), 3, "الوسادة للنوم والباقي أدوات مدرسية.", GameDifficulty.EASY),

        // MEDIUM (6)
        OddOneOutPuzzle("ooo7", "أي جرم سماوي مختلف عن البقية؟", listOf("المريخ", "الزهرة", "زحل", "الشمس"), 3, "الشمس نجم مضيء بذاته والباقي كواكب.", GameDifficulty.MEDIUM),
        OddOneOutPuzzle("ooo8", "اختر الكلمة المختلفة لغوياً أو دلالياً:", listOf("فعل", "اسم", "حرف", "فاصلة"), 3, "الفاصلة علامة ترقيم والباقي أقسام الكلمة في العربية.", GameDifficulty.MEDIUM),
        OddOneOutPuzzle("ooo9", "أي عنصر لا ينتمي لقارات العالم؟", listOf("آسيا", "إفريقيا", "أوروبا", "الهند"), 3, "الهند دولة في آسيا وليست قارة.", GameDifficulty.MEDIUM),
        OddOneOutPuzzle("ooo10", "أي عملية حسابية أو مفهوم مختلف؟", listOf("جمع", "طرح", "ضرب", "مسطرة"), 3, "المسطرة أداة قياس والباقي عمليات حسابية.", GameDifficulty.MEDIUM),
        OddOneOutPuzzle("ooo11", "حدد العالم المختلف في تخصصه الأساسي:", listOf("الخوارزمي", "ابن الهيثم", "ابن سينا", "إقليدس"), 2, "ابن سينا اشتهر أساساً بالطب، بينما ارتبط الآخرون بالرياضيات والبصريات والهندسة.", GameDifficulty.MEDIUM),
        OddOneOutPuzzle("ooo12", "أي مسطح مائي مختلف عن البقية؟", listOf("المحيط الهادئ", "المحيط الأطلسي", "المحيط الهندي", "البحر الأحمر"), 3, "البحر الأحمر بحر وليس محيطاً.", GameDifficulty.MEDIUM),

        // HARD (6)
        OddOneOutPuzzle("ooo13", "أي رقم لا يتبع النمط؟", listOf("4", "9", "16", "20"), 3, "الأعداد 4، 9، 16 مربعات كاملة بينما 20 ليس مربعاً كاملاً.", GameDifficulty.HARD),
        OddOneOutPuzzle("ooo14", "أي كلمة مختلفة من حيث الترتيب الهجائي أو العدد؟", listOf("الأحد", "الإثنين", "الثلاثاء", "فبراير"), 3, "فبراير شهر ميلادي والباقي أيام أسبوع.", GameDifficulty.HARD),
        OddOneOutPuzzle("ooo15", "اكتشف المختلف في علوم الفيزياء والطبيعة:", listOf("الأكسجين", "النيتروجين", "الهيليوم", "الزئبق"), 3, "الزئبق فلز سائل والباقي غازات في الظروف العادية.", GameDifficulty.HARD),
        OddOneOutPuzzle("ooo16", "أي عنصر لا ينتمي لمصادر الطاقة المتجددة؟", listOf("الطاقة الشمسية", "طاقة الرياح", "الطاقة المائية", "الفحم الحجري"), 3, "الفحم وقود أحفوري غير متجدد.", GameDifficulty.HARD),
        OddOneOutPuzzle("ooo17", "أي عدد أولي مختلف هنا؟", listOf("7", "11", "13", "15"), 3, "العدد 15 يقبل القسمة على 3 و5، والباقي أعداد أولية.", GameDifficulty.HARD),
        OddOneOutPuzzle("ooo18", "أي مصطلح ليس من عناصر الحاسوب المادية؟", listOf("المعالج", "الذاكرة العشوائية", "القرص الصلب", "الخوارزمية"), 3, "الخوارزمية مفهوم برمجي منطقي وليست قطعة مادية.", GameDifficulty.HARD)
    )
}

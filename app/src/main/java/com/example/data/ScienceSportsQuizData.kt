package com.example.data

import com.example.model.QuizQuestion
import com.example.model.QuizSet
import com.example.ui.theme.CatDaily
import com.example.ui.theme.CatScience

object ScienceSportsQuizData {

    val scienceQuiz: QuizSet = QuizSet(
        id = "standalone_science",
        title = "علوم",
        category = "اختبار مستقل • 20 سؤالاً",
        description = "20 سؤالاً أصلياً في الفيزياء والكيمياء والأحياء والفلك وعلوم الأرض.",
        difficulty = "متقدم",
        accentColor = CatScience,
        isPopular = false,
        questions = listOf(
            QuizQuestion(
                id = "ssci1",
                question = "ما هو أصغر عنصر كيميائي وأخفّها وزناً في الجدول الدوري؟",
                options = listOf("الهيليوم", "الهيدروجين", "الليثيوم", "الأكسجين"),
                correctIndex = 1,
                explanation = "يتكون الهيدروجين (H) في صورته الأشهر من بروتون واحد وإلكترون واحد فقط.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci2",
                question = "ما هي وحدة قياس القوة في النظام الدولي للوحدات (SI)؟",
                options = listOf("الجول", "الواط", "النيوتن", "الباسكال"),
                correctIndex = 2,
                explanation = "سُمّيت وحدة القوة «نيوتن» تكريماً للعالم إسحاق نيوتن.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci3",
                question = "أي طبقة من الغلاف الجوي تحمي الأرض من معظم الأشعة فوق البنفسجية الضارة؟",
                options = listOf("التروبوسفير", "طبقة الأوزون في الستراتوسفير", "الأيونوسفير", "الإكسوسفير"),
                correctIndex = 1,
                explanation = "يمتص غاز الأوزون (O₃) معظم الأشعة فوق البنفسجية الصادرة عن الشمس.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci4",
                question = "ما هي الصبغة المسؤولة عن اللون الأخضر في أوراق النباتات؟",
                options = listOf("الهيموغلوبين", "الكلوروفيل (اليخضور)", "الميلانين", "الكولاجين"),
                correctIndex = 1,
                explanation = "يمتص الكلوروفيل طاقة ضوء الشمس اللازمة لعملية البناء الضوئي.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci5",
                question = "عند أي درجة مئوية يغلي الماء النقي عند مستوى سطح البحر؟",
                options = listOf("90°م", "95°م", "100°م", "110°م"),
                correctIndex = 2,
                explanation = "يغلي الماء النقي عند 100 درجة مئوية تحت الضغط الجوي القياسي.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci6",
                question = "ما اسم العضو الحسي الذي يحتوي على «الشبكية» لتحويل الضوء إلى إشارات عصبية؟",
                options = listOf("الأذن", "العين", "الأنف", "اللسان"),
                correctIndex = 1,
                explanation = "تقع الشبكية في مؤخرة العين وتحوّل الضوء إلى نبضات عصبية يفهمها الدماغ.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci7",
                question = "ما اسم المقياس العلمي المستخدم لقياس قوة الزلازل؟",
                options = listOf("مقياس فهرنهايت", "مقياس ريختر", "مقياس ديسيبل", "مقياس كيلفن"),
                correctIndex = 1,
                explanation = "طوّر تشارلز ريختر مقياساً لوغاريتمياً لقياس مقدار الطاقة المنبعثة من الزلازل.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci8",
                question = "أي كوكب يشتهر بحلقاته الجليدية والصخرية الواسعة والواضحة؟",
                options = listOf("المشتري", "زحل", "أورانوس", "المريخ"),
                correctIndex = 1,
                explanation = "تمتد حلقات زحل لآلاف الكيلومترات وتتكون أساساً من جزيئات الجليد والصخور.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci9",
                question = "ما هو الجهاز الذي يستخدمه العلماء لفصل مكونات الدم أو المحاليل بالدوران السريع؟",
                options = listOf("المجهر الضوئي", "جهاز الطرد المركزي", "المطياف", "التلسكوب"),
                correctIndex = 1,
                explanation = "يعتمد جهاز الطرد المركزي على القوة الطاردة لفصل المواد حسب كثافتها.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci10",
                question = "ما اسم الجزء السائل في الدم الذي تسبح فيه خلايا الدم الحمراء والبيضاء؟",
                options = listOf("البلازما", "اللمف", "الصفائح", "العصارة"),
                correctIndex = 0,
                explanation = "تشكل البلازما نحو 55% من حجم الدم وتحمل العناصر الغذائية والهرمونات.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci11",
                question = "أي نوع من الشحنات الكهربائية يحمله الإلكترون داخل الذرة؟",
                options = listOf("شحنة موجبة", "شحنة سالبة", "متعادل الشحنة", "شحنة متغيرة"),
                correctIndex = 1,
                explanation = "تحمل الإلكترونات شحنة سالبة بينما البروتونات موجبة والنيوترونات متعادلة.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci12",
                question = "ما اسم عملية تحوّل المادة من الحالة الصلبة مباشرة إلى الحالة الغازية دون المرور بالسائلة؟",
                options = listOf("التكثف", "التسامي", "التجمد", "الانصهار"),
                correctIndex = 1,
                explanation = "يحدث التسامي مثلاً في الثلج الجاف (ثاني أكسيد الكربون الصلب) عند درجة حرارة الغرفة.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci13",
                question = "كم عدد حجرات قلب الإنسان؟",
                options = listOf("حجرتان", "3 حجرات", "4 حجرات", "5 حجرات"),
                correctIndex = 2,
                explanation = "يتكون قلب الإنسان من أربع حجرات: أذينين علويين وبطينين سفليين.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci14",
                question = "أي فيتامين يصنعه جلد الإنسان عند التعرض المعتدل لأشعة الشمس؟",
                options = listOf("فيتامين A", "فيتامين C", "فيتامين D", "فيتامين K"),
                correctIndex = 2,
                explanation = "يساعد فيتامين D على امتصاص الكالسيوم والحفاظ على صحة العظام.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci15",
                question = "ما هي الظاهرة الفيزيائية التي تجعل الملعقة تبدو منكسرة عند وضعها في كوب ماء؟",
                options = listOf("الانعكاس", "الانكسار الضوئي", "الحيود", "الاستقطاب"),
                correctIndex = 1,
                explanation = "ينكسر الضوء عند انتقاله بين وسطين مختلفين في الكثافة مثل الهواء والماء.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci16",
                question = "أي من الكائنات التالية يُصنّف من الثدييات وليس من الأسماك؟",
                options = listOf("سمك القرش", "الدلفين", "سمك السلمون", "التونة"),
                correctIndex = 1,
                explanation = "يتنفس الدلفين الهواء بالرئتين ويلد ويرضع صغاره لذا فهو من الثدييات البحرية.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci17",
                question = "ما هو الرمز الكيميائي لعنصر الصوديوم؟",
                options = listOf("So", "Sd", "Na", "Sn"),
                correctIndex = 2,
                explanation = "يُشتق الرمز Na من الكلمة اللاتينية Natrium التي تعني الصوديوم.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci18",
                question = "ما اسم المجرة التي تقع فيها مجموعتنا الشمسية؟",
                options = listOf("المرأة المسلسلة", "درب التبانة", "المثلث", "السومبريرو"),
                correctIndex = 1,
                explanation = "تُعد درب التبانة مجرة حلزونية ضخمة تضم مئات المليارات من النجوم.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci19",
                question = "ما هي وحدة قياس المقاومة الكهربائية؟",
                options = listOf("الأمبير", "الفولت", "الأوم", "الكولوم"),
                correctIndex = 2,
                explanation = "تُقاس المقاومة الكهربائية بالأوم نسبة إلى الفيزيائي الألماني جورج سيمون أوم.",
                categoryTitle = "علوم"
            ),
            QuizQuestion(
                id = "ssci20",
                question = "أي جزء من النبات ينقل الماء والأملاح المعدنية من الجذور إلى الأوراق؟",
                options = listOf("اللحاء", "الخشب", "الثغور", "البتلات"),
                correctIndex = 1,
                explanation = "تقوم أوعية الخشب برفع الماء والأملاح للأعلى، بينما ينقل اللحاء الغذاء المصنوع.",
                categoryTitle = "علوم"
            )
        )
    )

    val sportsQuiz: QuizSet = QuizSet(
        id = "standalone_sports",
        title = "رياضة",
        category = "اختبار مستقل • 20 سؤالاً",
        description = "20 سؤالاً أصلياً في كرة القدم، الألعاب الأولمبية، قوانين الرياضة، والألعاب العالمية.",
        difficulty = "سهل",
        accentColor = CatDaily,
        isPopular = false,
        questions = listOf(
            QuizQuestion(
                id = "sspt1",
                question = "كم عدد اللاعبين الأساسيين لكل فريق داخل الملعب في مباراة كرة القدم؟",
                options = listOf("9 لاعبين", "10 لاعبين", "11 لاعباً", "12 لاعباً"),
                correctIndex = 2,
                explanation = "يدخل كل فريق بـ 11 لاعباً أساسياً بينهم حارس مرمى واحد.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt2",
                question = "كل كم عام تُقام دورة الألعاب الأولمبية الصيفية بانتظام؟",
                options = listOf("كل عامين", "كل 3 أعوام", "كل 4 أعوام", "كل 5 أعوام"),
                correctIndex = 2,
                explanation = "تُقام الألعاب الأولمبية الصيفية مرة كل أربع سنوات في مدن مستضيفة مختلفة.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt3",
                question = "ما هي الدولة التي استضافت أول بطولة كأس عالم لكرة القدم عام 1930م؟",
                options = listOf("البرازيل", "إيطاليا", "الأوروغواي", "فرنسا"),
                correctIndex = 2,
                explanation = "استضافت الأوروغواي أول نسخة من كأس العالم عام 1930م وفازت بلقبها أيضاً.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt4",
                question = "كم يبلغ طول سباق الماراثون الرسمي بالكيلومترات تقريباً؟",
                options = listOf("21.1 كم", "35.5 كم", "42.195 كم", "50 كم"),
                correctIndex = 2,
                explanation = "يُعتمد رسمياً مسافة 42.195 كم لسباق الماراثون في البطولات الأولمبية والعالمية.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt5",
                question = "كم عدد الحلقات المتشابكة في شعار الألعاب الأولمبية؟",
                options = listOf("4 حلقات", "5 حلقات", "6 حلقات", "7 حلقات"),
                correctIndex = 1,
                explanation = "تمثل الحلقات الخمس القارات المأهولة المشاركة في الروح الأولمبية العالمية.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt6",
                question = "كم عدد اللاعبين الأساسيين لكل فريق داخل الملعب في كرة السلة؟",
                options = listOf("5 لاعبين", "6 لاعبين", "7 لاعبين", "8 لاعبين"),
                correctIndex = 0,
                explanation = "يتنافس في كرة السلة 5 لاعبين من كل فريق على أرضية الملعب في الوقت نفسه.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt7",
                question = "أي دولة عربية استضافت بطولة كأس العالم لكرة القدم عام 2022م؟",
                options = listOf("الإمارات", "المغرب", "قطر", "مصر"),
                correctIndex = 2,
                explanation = "أصبحت قطر عام 2022م أول دولة عربية تستضيف نهائيات كأس العالم لكرة القدم.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt8",
                question = "كم مدة الوقت الأصلي لمباراة كرة القدم (دون الوقت بدل الضائع)؟",
                options = listOf("60 دقيقة", "80 دقيقة", "90 دقيقة", "100 دقيقة"),
                correctIndex = 2,
                explanation = "تُقام المباراة على شوطين، مدة كل شوط 45 دقيقة بإجمالي 90 دقيقة.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt9",
                question = "في أي رياضة يُستخدم المصطلح «إيس» (Ace) عند تسجيل نقطة من ضربة إرسال لا تُلمس؟",
                options = listOf("كرة الطائرة", "كرة المضرب (التنس)", "كرة اليد", "الغولف"),
                correctIndex = 1,
                explanation = "الإرسال الساحق (Ace) في التنس يمنح اللاعب نقطة مباشرة دون أن يتمكن المنافس من رد الكرة.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt10",
                question = "كم عدد لاعبي كل فريق داخل الملعب في لعبة الكرة الطائرة؟",
                options = listOf("5 لاعبين", "6 لاعبين", "7 لاعبين", "8 لاعبين"),
                correctIndex = 1,
                explanation = "يضم كل فريق في الكرة الطائرة داخل الصالات 6 لاعبين أساسيين في الملعب.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt11",
                question = "ما اسم البطولة الإنجليزية الشهيرة في رياضة التنس التي تُقام على الملاعب العشبية؟",
                options = listOf("رولان غاروس", "ويمبلدون", "أمريكا المفتوحة", "أستراليا المفتوحة"),
                correctIndex = 1,
                explanation = "بطولة ويمبلدون في لندن هي أقدم بطولات التنس الكبرى وتلعب على العشب.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt12",
                question = "ماذا تعني البطاقة الصفراء في كرة القدم؟",
                options = listOf("طرد مباشر", "إنذار للاعب", "هدف ملغي", "احتساب ركلة جزاء"),
                correctIndex = 1,
                explanation = "يُشهر الحكم البطاقة الصفراء كإنذار، والإنذار الثاني يعني الطرد ببطاقة حمراء.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt13",
                question = "أي دولة فازت بأكبر عدد من ألقاب كأس العالم لكرة القدم للرجال حتى الآن؟",
                options = listOf("ألمانيا", "إيطاليا", "الأرجنتين", "البرازيل"),
                correctIndex = 3,
                explanation = "تُعد البرازيل الأكثر تتويجاً بلقب كأس العالم برصيد 5 ألقاب.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt14",
                question = "في لعبة الشطرنج، كم عدد القطع الإجمالية لكلا اللاعبين عند بداية المباراة؟",
                options = listOf("24 قطعة", "28 قطعة", "32 قطعة", "36 قطعة"),
                correctIndex = 2,
                explanation = "يبدأ كل لاعب بـ 16 قطعة (8 بيادق و8 قطع رئيسية)، ليكون المجموع 32 قطعة.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt15",
                question = "كم عدد اللاعبين الأساسيين لكل فريق في مباراة كرة اليد؟",
                options = listOf("5 لاعبين", "6 لاعبين", "7 لاعبين", "8 لاعبين"),
                correctIndex = 2,
                explanation = "يلعب كل فريق في كرة اليد بـ 7 لاعبين: 6 لاعبي ميدان وحارس مرمى واحد.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt16",
                question = "ما اسم السباق الأولمبي الذي يجمع بين السباحة وركوب الدراجات والجري؟",
                options = listOf("العشاري", "الترياثلون (الثلاثي)", "البياثلون", "المبارزة"),
                correctIndex = 1,
                explanation = "الترياثلون رياضة تحمل ثلاثية تتوالى فيها السباحة فالدراجات ثم الجري.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt17",
                question = "أي مدينة أوروبية استضافت دورة الألعاب الأولمبية الصيفية لعام 2024م؟",
                options = listOf("مدريد", "باريس", "برلين", "روما"),
                correctIndex = 1,
                explanation = "استضافت باريس أولمبياد 2024م لتكون ثالث مرة تنظم فيها الألعاب الصيفية.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt18",
                question = "في أي دولة نشأت لعبة كرة الريشة (البادمنتون) بصورتها الحديثة؟",
                options = listOf("إنجلترا والهند", "اليابان", "الصين", "السويد"),
                correctIndex = 0,
                explanation = "طُوّرت اللعبة في الهند البريطانية ثم نُظمت قواعدها الحديثة في إنجلترا في القرن التاسع عشر.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt19",
                question = "كم نقطة تُحتسب للرمية الناجحة من خارج القوس في لعبة كرة السلة؟",
                options = listOf("نقطة واحدة", "نقطتان", "3 نقاط", "4 نقاط"),
                correctIndex = 2,
                explanation = "تُحتسب الرمية الحرة بنقطة، ومن داخل القوس بنقطتين، ومن خارجه بـ 3 نقاط.",
                categoryTitle = "رياضة"
            ),
            QuizQuestion(
                id = "sspt20",
                question = "ما اسم الدولة التي حققت منتخبها إنجاز بلوغ نصف نهائي كأس العالم 2022م كأول منتخب عربي وإفريقي؟",
                options = listOf("السنغال", "تونس", "المغرب", "الجزائر"),
                correctIndex = 2,
                explanation = "حقق المنتخب المغربي إنجازاً تاريخياً ببلوغ المربع الذهبي في مونديال قطر 2022م.",
                categoryTitle = "رياضة"
            )
        )
    )
}

package com.example.data

import com.example.model.QuizQuestion
import com.example.model.QuizSet
import com.example.ui.theme.CatArabic
import com.example.ui.theme.CatCulture
import com.example.ui.theme.CatEnglish
import com.example.ui.theme.CatGeneral
import com.example.ui.theme.CatHistory
import com.example.ui.theme.CatScience
import java.util.Calendar
import java.util.Random

object QuizData {

    val quizSets: List<QuizSet> = listOf(
        QuizSet(
            id = "culture",
            title = "الاختبارات الثقافية",
            category = "ثقافة وفنون",
            description = "أسئلة منتقاة في الآداب والفنون والعمارة والتراث الإنساني.",
            difficulty = "متوسط",
            accentColor = CatCulture,
            isPopular = true,
            questions = listOf(
                QuizQuestion(
                    id = "c1",
                    question = "من هو العالم المسلم الملقب بـ «شيخ الأطباء» ومؤلف كتاب «القانون في الطب»؟",
                    options = listOf("ابن الهيثم", "ابن سينا", "الرازي", "جابر بن حيان"),
                    correctIndex = 1,
                    explanation = "ابن سينا ألّف موسوعة القانون في الطب التي ظلت مرجعاً أساسياً في أوروبا لقرون.",
                    categoryTitle = "الاختبارات الثقافية"
                ),
                QuizQuestion(
                    id = "c2",
                    question = "في أي دولة عربية تقع مدينة البتراء الأثرية الوردية؟",
                    options = listOf("الأردن", "سوريا", "مصر", "تونس"),
                    correctIndex = 0,
                    explanation = "البتراء تقع جنوب الأردن وكانت عاصمة مملكة الأنباط القديمة.",
                    categoryTitle = "الاختبارات الثقافية"
                ),
                QuizQuestion(
                    id = "c3",
                    question = "ما اسم أول مكتبة عامة كبرى أُسست في بغداد خلال العصر العباسي؟",
                    options = listOf("مكتبة الإسكندرية", "بيت الحكمة", "دار العلوم", "القرويين"),
                    correctIndex = 1,
                    explanation = "بيت الحكمة في بغداد كان مركزاً عالمياً للترجمة والبحث العلمي في العصر العباسي.",
                    categoryTitle = "الاختبارات الثقافية"
                ),
                QuizQuestion(
                    id = "c4",
                    question = "من هو مؤلف «مقدمة ابن خلدون» الشهيرة في علم الاجتماع والتاريخ؟",
                    options = listOf("ابن بطوطة", "الطبري", "عبد الرحمن بن خلدون", "المسعودي"),
                    correctIndex = 2,
                    explanation = "عبد الرحمن بن خلدون وضع أسس علم العمران البشري في مقدمته المعروفة.",
                    categoryTitle = "الاختبارات الثقافية"
                ),
                QuizQuestion(
                    id = "c5",
                    question = "أي آلة موسيقية تقليدية تُعرف بـ «سلطانة الآلات» في الموسيقى العربية؟",
                    options = listOf("القانون", "العود", "الناي", "الكمان"),
                    correctIndex = 1,
                    explanation = "العود هو أحد أعرق الآلات الوترية العربية وقد أثر في آلة اللوت الأوروبية.",
                    categoryTitle = "الاختبارات الثقافية"
                ),
                QuizQuestion(
                    id = "c6",
                    question = "أين أُسست أقدم جامعة لا تزال تمنح درجات علمية في العالم بحسب اليونسكو؟",
                    options = listOf("فاس — المغرب", "بغداد — العراق", "القاهرة — مصر", "قرطبة — إسبانيا"),
                    correctIndex = 0,
                    explanation = "جامعة القرويين في مدينة فاس المغربية أسستها فاطمة الفهرية عام 859م.",
                    categoryTitle = "الاختبارات الثقافية"
                ),
                QuizQuestion(
                    id = "c7",
                    question = "ما هي عاصمة إيطاليا الشهيرة بفنون عصر النهضة؟",
                    options = listOf("ميلانو", "البندقية", "روما", "نابولي"),
                    correctIndex = 2,
                    explanation = "روما هي العاصمة الإيطالية وتحتضن إرثاً فنياً وتاريخياً استثنائياً.",
                    categoryTitle = "الاختبارات الثقافية"
                ),
                QuizQuestion(
                    id = "c8",
                    question = "من الذي رسم لوحة «ليلة النجوم» الشهيرة؟",
                    options = listOf("ليوناردو دافنشي", "فنسنت فان جوخ", "بابلو بيكاسو", "كلود مونيه"),
                    correctIndex = 1,
                    explanation = "رسم الهولندي فنسنت فان جوخ لوحة ليلة النجوم عام 1889م.",
                    categoryTitle = "الاختبارات الثقافية"
                )
            )
        ),
        QuizSet(
            id = "general",
            title = "المعلومات العامة",
            category = "معرفة شاملة",
            description = "اختبر سرعة بديهتك ومعرفتك في الحياة اليومية والعالم من حولنا.",
            difficulty = "سهل",
            accentColor = CatGeneral,
            isPopular = true,
            questions = listOf(
                QuizQuestion(
                    id = "g1",
                    question = "كم عدد القارات في كوكب الأرض؟",
                    options = listOf("5 قارات", "6 قارات", "7 قارات", "8 قارات"),
                    correctIndex = 2,
                    explanation = "القارات السبع هي: آسيا، إفريقيا، أمريكا الشمالية، أمريكا الجنوبية، القارة القطبية الجنوبية، أوروبا، وأوقيانوسيا.",
                    categoryTitle = "المعلومات العامة"
                ),
                QuizQuestion(
                    id = "g2",
                    question = "ما هو أكبر محيط على سطح الأرض من حيث المساحة؟",
                    options = listOf("المحيط الأطلسي", "المحيط الهندي", "المحيط الهادئ", "المحيط المتجمد الشمالي"),
                    correctIndex = 2,
                    explanation = "يغطي المحيط الهادئ نحو ثلث مساحة سطح الأرض تقريباً.",
                    categoryTitle = "المعلومات العامة"
                ),
                QuizQuestion(
                    id = "g3",
                    question = "كم عدد الدقائق في اليوم الكامل (24 ساعة)؟",
                    options = listOf("1240 دقيقة", "1440 دقيقة", "1560 دقيقة", "1680 دقيقة"),
                    correctIndex = 1,
                    explanation = "24 ساعة × 60 دقيقة = 1440 دقيقة.",
                    categoryTitle = "المعلومات العامة"
                ),
                QuizQuestion(
                    id = "g4",
                    question = "ما هو المعدن الذي يبقى في الحالة السائلة في درجة حرارة الغرفة؟",
                    options = listOf("النحاس", "الزئبق", "الألمنيوم", "الرصاص"),
                    correctIndex = 1,
                    explanation = "الزئبق هو الفلز الوحيد السائل في درجة حرارة الغرفة الاعتيادية.",
                    categoryTitle = "المعلومات العامة"
                ),
                QuizQuestion(
                    id = "g5",
                    question = "أي طائر يمتلك أكبر بيضة بين جميع الطيور الحية؟",
                    options = listOf("البطريق الإمبراطوري", "النسر الذهبي", "النعامة", "البجع"),
                    correctIndex = 2,
                    explanation = "بيضة النعامة هي الأكبر بين الطيور وقد يصل وزنها إلى قرابة 1.4 كجم.",
                    categoryTitle = "المعلومات العامة"
                ),
                QuizQuestion(
                    id = "g6",
                    question = "كم عدد ألوان قوس قزح الأساسية المرئية؟",
                    options = listOf("5 ألوان", "6 ألوان", "7 ألوان", "9 ألوان"),
                    correctIndex = 2,
                    explanation = "ألوان الطيف السبعة هي: الأحمر، البرتقالي، الأصفر، الأخضر، الأزرق، النيلي، والبنفسجي.",
                    categoryTitle = "المعلومات العامة"
                ),
                QuizQuestion(
                    id = "g7",
                    question = "ما هو الحيوان البري الأسرع على وجه الأرض؟",
                    options = listOf("الأسد", "الفهد الصياد", "الظبي", "الذئب"),
                    correctIndex = 1,
                    explanation = "يمكن للفهد الصياد أن يبلغ سرعة تفوق 100 كم/ساعة لمسافات قصيرة.",
                    categoryTitle = "المعلومات العامة"
                ),
                QuizQuestion(
                    id = "g8",
                    question = "ما هي العملة الرسمية لدولة اليابان؟",
                    options = listOf("الوون", "اليوان", "الين", "الروبية"),
                    correctIndex = 2,
                    explanation = "الين الياباني هو العملة الرسمية المستخدمة في اليابان.",
                    categoryTitle = "المعلومات العامة"
                )
            )
        ),
        QuizSet(
            id = "science",
            title = "العلوم",
            category = "فيزياء وفلك وأحياء",
            description = "رحلة مشوقة في عالم الذرة والفضاء وجسم الإنسان والطبيعة.",
            difficulty = "متقدم",
            accentColor = CatScience,
            isPopular = true,
            questions = listOf(
                QuizQuestion(
                    id = "s1",
                    question = "أي كوكب يُلقب بـ «الكوكب الأحمر»؟",
                    options = listOf("الزهرة", "المريخ", "المشتري", "عطارد"),
                    correctIndex = 1,
                    explanation = "يعود اللون الأحمر للمريخ إلى وفرة أكسيد الحديد (الصدأ) على سطحه.",
                    categoryTitle = "العلوم"
                ),
                QuizQuestion(
                    id = "s2",
                    question = "ما هو الغاز الذي يشكل النسبة الأكبر من الغلاف الجوي للأرض؟",
                    options = listOf("الأكسجين", "النيتروجين", "ثاني أكسيد الكربون", "الأرجون"),
                    correctIndex = 1,
                    explanation = "يشكل النيتروجين نحو 78% من الغلاف الجوي بينما يشكل الأكسجين نحو 21%.",
                    categoryTitle = "العلوم"
                ),
                QuizQuestion(
                    id = "s3",
                    question = "ما هو العضو المسؤول عن ضخ الدم إلى جميع أنحاء جسم الإنسان؟",
                    options = listOf("الرئتان", "القلب", "الكبد", "الكلى"),
                    correctIndex = 1,
                    explanation = "يعمل القلب كمضخة عضلية قوية تدفع الدم في الدورة الدموية باستمرار.",
                    categoryTitle = "العلوم"
                ),
                QuizQuestion(
                    id = "s4",
                    question = "ما الرمز الكيميائي لعنصر الذهب في الجدول الدوري؟",
                    options = listOf("Ag", "Gd", "Au", "Go"),
                    correctIndex = 2,
                    explanation = "يُشتق الرمز Au من الكلمة اللاتينية Aurum التي تعني الفجر المشرق.",
                    categoryTitle = "العلوم"
                ),
                QuizQuestion(
                    id = "s5",
                    question = "أي جزء من الخلية يُعرف بأنه «مصنع الطاقة»؟",
                    options = listOf("النواة", "الميتوكوندريا", "الجدار الخلوي", "الريبوسوم"),
                    correctIndex = 1,
                    explanation = "تنتج الميتوكوندريا جزيئات ATP المسؤولة عن تزويد الخلية بالطاقة.",
                    categoryTitle = "العلوم"
                ),
                QuizQuestion(
                    id = "s6",
                    question = "كم يستغرق ضوء الشمس تقريباً للوصول إلى كوكب الأرض؟",
                    options = listOf("8 ثوانٍ", "8 دقائق", "ساعة واحدة", "نصف يوم"),
                    correctIndex = 1,
                    explanation = "تقطع أشعة الشمس مسافة 150 مليون كم بسرعة الضوء في قرابة 8 دقائق و20 ثانية.",
                    categoryTitle = "العلوم"
                ),
                QuizQuestion(
                    id = "s7",
                    question = "ما هي العملية التي تصنع بها النباتات غذاءها باستخدام ضوء الشمس؟",
                    options = listOf("التنفس الخلوي", "البناء الضوئي", "النتح", "التخمر"),
                    correctIndex = 1,
                    explanation = "تحوّل النباتات الماء وثاني أكسيد الكربون بمساعدة الكلوروفيل والضوء إلى غذاء وأكسجين.",
                    categoryTitle = "العلوم"
                ),
                QuizQuestion(
                    id = "s8",
                    question = "ما هو أقرب كوكب إلى الشمس في نظامنا الشمسي؟",
                    options = listOf("الزهرة", "الأرض", "عطارد", "المريخ"),
                    correctIndex = 2,
                    explanation = "عطارد هو أصغر كواكب المجموعة الشمسية وأقربها إلى الشمس.",
                    categoryTitle = "العلوم"
                )
            )
        ),
        QuizSet(
            id = "history",
            title = "التاريخ والجغرافيا",
            category = "حضارات وخرائط",
            description = "اكتشف العواصم والأنهار والحضارات الكبرى عبر العصور.",
            difficulty = "متوسط",
            accentColor = CatHistory,
            isPopular = true,
            questions = listOf(
                QuizQuestion(
                    id = "h1",
                    question = "ما هو أطول نهر في قارة إفريقيا ويعد من أطول أنهار العالم؟",
                    options = listOf("نهر الكونغو", "نهر النيل", "نهر النيجر", "نهر زمبيزي"),
                    correctIndex = 1,
                    explanation = "يمتد نهر النيل لأكثر من 6650 كم عابراً عدة دول إفريقية نحو البحر المتوسط.",
                    categoryTitle = "التاريخ والجغرافيا"
                ),
                QuizQuestion(
                    id = "h2",
                    question = "ما هي أعلى قمة جبلية فوق مستوى سطح البحر في العالم؟",
                    options = listOf("قمة كليمنجارو", "قمة إيفرست", "جبل أرارات", "قمة مونت بلانك"),
                    correctIndex = 1,
                    explanation = "تقع قمة إيفرست في جبال الهيمالايا بارتفاع يبلغ نحو 8848 متراً.",
                    categoryTitle = "التاريخ والجغرافيا"
                ),
                QuizQuestion(
                    id = "h3",
                    question = "ما هي الدولة التي تقع في قارتين هما آسيا وأوروبا؟",
                    options = listOf("إسبانيا", "تركيا", "اليونان", "بولندا"),
                    correctIndex = 1,
                    explanation = "تمتد تركيا عبر مضيق البوسفور الذي يفصل بين شطريها الآسيوي والأوروبي.",
                    categoryTitle = "التاريخ والجغرافيا"
                ),
                QuizQuestion(
                    id = "h4",
                    question = "أي مضيق مائي يفصل بين قارتي إفريقيا وأوروبا؟",
                    options = listOf("مضيق هرمز", "مضيق جبل طارق", "مضيق باب المندب", "مضيق البوسفور"),
                    correctIndex = 1,
                    explanation = "يفصل مضيق جبل طارق بين المغرب وإسبانيا ويربط الأطلسي بالبحر المتوسط.",
                    categoryTitle = "التاريخ والجغرافيا"
                ),
                QuizQuestion(
                    id = "h5",
                    question = "ما اسم المدينة التاريخية التي شُيّدت فيها الأهرامات الثلاثة الكبرى؟",
                    options = listOf("الأقصر", "الجيزة", "الإسكندرية", "أسوان"),
                    correctIndex = 1,
                    explanation = "تقع أهرامات خوفو وخفرع ومنقرع في هضبة الجيزة بمصر.",
                    categoryTitle = "التاريخ والجغرافيا"
                ),
                QuizQuestion(
                    id = "h6",
                    question = "ما هي عاصمة سلطنة عُمان؟",
                    options = listOf("مسقط", "صلالة", "نزوى", "صحار"),
                    correctIndex = 0,
                    explanation = "مسقط هي عاصمة سلطنة عُمان وتقع على ساحل خليج عُمان.",
                    categoryTitle = "التاريخ والجغرافيا"
                ),
                QuizQuestion(
                    id = "h7",
                    question = "ما اسم الحضارة القديمة التي نشأت بين نهري دجلة والفرات؟",
                    options = listOf("الحضارة الإغريقية", "حضارة بلاد الرافدين", "حضارة المايا", "الحضارة الرومانية"),
                    correctIndex = 1,
                    explanation = "بلاد الرافدين في العراق القديم كانت مهداً للكتابة المسمارية وأولى القوانين المكتوبة.",
                    categoryTitle = "التاريخ والجغرافيا"
                ),
                QuizQuestion(
                    id = "h8",
                    question = "ما هي أكبر صحراء حارة في العالم؟",
                    options = listOf("الربع الخالي", "الصحراء الكبرى", "صحراء غوبي", "صحراء كالهاري"),
                    correctIndex = 1,
                    explanation = "تمتد الصحراء الكبرى عبر شمال إفريقيا بمساحة تتجاوز 9 ملايين كيلومتر مربع.",
                    categoryTitle = "التاريخ والجغرافيا"
                )
            )
        ),
        QuizSet(
            id = "arabic",
            title = "اللغة العربية",
            category = "نحو وبلاغة ومفردات",
            description = "صُقل ذوقك اللغوي مع أسئلة في معاني الكلمات والقواعد والبلاغة.",
            difficulty = "متوسط",
            accentColor = CatArabic,
            isPopular = false,
            questions = listOf(
                QuizQuestion(
                    id = "a1",
                    question = "بماذا تُلقب اللغة العربية لكثرة تفردها بحرف معين؟",
                    options = listOf("لغة الصاد", "لغة الضاد", "لغة القاف", "لغة العين"),
                    correctIndex = 1,
                    explanation = "سُميت لغة الضاد لأن حرف الضاد يُعد من أبرز الحروف تميزاً في نطقها.",
                    categoryTitle = "اللغة العربية"
                ),
                QuizQuestion(
                    id = "a2",
                    question = "كم عدد حروف اللغة العربية الفصحى؟",
                    options = listOf("26 حرفاً", "27 حرفاً", "28 حرفاً", "30 حرفاً"),
                    correctIndex = 2,
                    explanation = "تتكون الأبجدية العربية من 28 حرفاً هجائياً أساسياً.",
                    categoryTitle = "اللغة العربية"
                ),
                QuizQuestion(
                    id = "a3",
                    question = "ما جمع كلمة «عندليب»؟",
                    options = listOf("عندليبات", "عنادل", "عندلة", "عناديل"),
                    correctIndex = 1,
                    explanation = "تُجمع كلمة عندليب جمع تكسير على «عنادل».",
                    categoryTitle = "اللغة العربية"
                ),
                QuizQuestion(
                    id = "a4",
                    question = "ما هو ضد (عكس) كلمة «الوفاء»؟",
                    options = listOf("الصدق", "الغدر", "الأمانة", "الرضا"),
                    correctIndex = 1,
                    explanation = "الغدر ونقض العهد هما نقيض الوفاء في اللغة العربية.",
                    categoryTitle = "اللغة العربية"
                ),
                QuizQuestion(
                    id = "a5",
                    question = "في جملة «كتب الطالبُ الدرسَ»، ما إعراب كلمة «الدرسَ»؟",
                    options = listOf("فاعل مرفوع", "مفعول به منصوب", "مبتدأ مرفوع", "خبر منصوب"),
                    correctIndex = 1,
                    explanation = "الدرسَ هو الذي وقع عليه فعل الكتابة، لذلك يُعرب مفعولاً به منصوباً بالفتحة.",
                    categoryTitle = "اللغة العربية"
                ),
                QuizQuestion(
                    id = "a6",
                    question = "ما معنى كلمة «اليَمّ» في اللغة العربية؟",
                    options = listOf("الجبل", "البحر", "الصحراء", "الوادي"),
                    correctIndex = 1,
                    explanation = "اليَمّ في العربية يعني البحر أو الماء الغزير.",
                    categoryTitle = "اللغة العربية"
                ),
                QuizQuestion(
                    id = "a7",
                    question = "ما هو مفرد كلمة «مآذن»؟",
                    options = listOf("أذان", "مئذنة", "مؤذن", "أذن"),
                    correctIndex = 1,
                    explanation = "مآذن هي جمع تكسير لمفردها «مئذنة».",
                    categoryTitle = "اللغة العربية"
                ),
                QuizQuestion(
                    id = "a8",
                    question = "من هو الشاعر الملقب بـ «أمير الشعراء»؟",
                    options = listOf("المتنبي", "أحمد شوقي", "حافظ إبراهيم", "عنترة بن شداد"),
                    correctIndex = 1,
                    explanation = "بويع الشاعر المصري أحمد شوقي بلقب أمير الشعراء عام 1927م.",
                    categoryTitle = "اللغة العربية"
                )
            )
        ),
        QuizSet(
            id = "english",
            title = "اللغة الإنجليزية",
            category = "مفردات وقواعد",
            description = "طوّر حصيلتك في اللغة الإنجليزية بطريقة بسيطة وممتعة بالعربية.",
            difficulty = "سهل",
            accentColor = CatEnglish,
            isPopular = false,
            questions = listOf(
                QuizQuestion(
                    id = "e1",
                    question = "ما معنى كلمة «Knowledge» باللغة العربية؟",
                    options = listOf("القوة", "المعرفة", "السرعة", "الشجاعة"),
                    correctIndex = 1,
                    explanation = "Knowledge تعني المعرفة أو العلم.",
                    categoryTitle = "اللغة الإنجليزية"
                ),
                QuizQuestion(
                    id = "e2",
                    question = "اختر الصيغة الصحيحة: «She ___ to school every day».",
                    options = listOf("go", "goes", "going", "gone"),
                    correctIndex = 1,
                    explanation = "مع الضمير She في المضارع البسيط نضيف s/es للفعل: goes.",
                    categoryTitle = "اللغة الإنجليزية"
                ),
                QuizQuestion(
                    id = "e3",
                    question = "ما هو عكس كلمة «Ancient» (قديم جداً)؟",
                    options = listOf("Modern", "Heavy", "Quiet", "Simple"),
                    correctIndex = 0,
                    explanation = "Modern تعني حديث أو عصري وهي عكس Ancient.",
                    categoryTitle = "اللغة الإنجليزية"
                ),
                QuizQuestion(
                    id = "e4",
                    question = "ما معنى الفعل «Discover»؟",
                    options = listOf("يخفي", "يكتشف", "يغلق", "يكتب"),
                    correctIndex = 1,
                    explanation = "Discover تعني يكتشف، واسمها Discovery يعني اكتشاف.",
                    categoryTitle = "اللغة الإنجليزية"
                ),
                QuizQuestion(
                    id = "e5",
                    question = "ما جمع كلمة «Child» في اللغة الإنجليزية؟",
                    options = listOf("Childs", "Childes", "Children", "Childrens"),
                    correctIndex = 2,
                    explanation = "Children هو الجمع غير المنتظم الصحيح لكلمة Child.",
                    categoryTitle = "اللغة الإنجليزية"
                ),
                QuizQuestion(
                    id = "e6",
                    question = "ما معنى كلمة «Curiosity»؟",
                    options = listOf("الفضول وحب الاستطلاع", "التعب", "الخوف", "الغضب"),
                    correctIndex = 0,
                    explanation = "Curiosity تعني الفضول أو الرغبة في التعلم والاستكشاف.",
                    categoryTitle = "اللغة الإنجليزية"
                ),
                QuizQuestion(
                    id = "e7",
                    question = "أي جملة تعبّر عن الماضي البسيط بشكل صحيح؟",
                    options = listOf("I read a book yesterday", "I am read a book yesterday", "I reads a book yesterday", "I will read yesterday"),
                    correctIndex = 0,
                    explanation = "الفعل read له نفس الهجاء في الماضي (ويُلفظ red) مع كلمة yesterday.",
                    categoryTitle = "اللغة الإنجليزية"
                ),
                QuizQuestion(
                    id = "e8",
                    question = "ما معنى كلمة «Challenge»؟",
                    options = listOf("مكافأة", "تحدٍّ", "رسالة", "مفتاح"),
                    correctIndex = 1,
                    explanation = "Challenge تعني تحدٍّ أو اختبار يتطلب جهداً وتركيزاً.",
                    categoryTitle = "اللغة الإنجليزية"
                )
            )
        )
    )

    val allQuestions: List<QuizQuestion> = quizSets.flatMap { it.questions }

    fun getQuizById(id: String): QuizSet? =
        StandaloneQuizData.getQuizById(id) ?: quizSets.find { it.id == id }

    fun todayKey(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return "$year-$month-$day"
    }

    fun getDailyChallengeSet(): QuizSet {
        val cal = Calendar.getInstance()
        val seed = cal.get(Calendar.YEAR) * 1000L + cal.get(Calendar.DAY_OF_YEAR)
        val rng = Random(seed)
        val picked = allQuestions.shuffled(rng).take(5)
        return QuizSet(
            id = "daily",
            title = "تحدي اليوم",
            category = "مختارات يومية",
            description = "5 أسئلة متنوعة تتجدد يومياً لاختبار ثقافتك وسرعة تفكيرك.",
            difficulty = "متنوع",
            accentColor = CatHistory,
            isPopular = false,
            questions = picked
        )
    }
}

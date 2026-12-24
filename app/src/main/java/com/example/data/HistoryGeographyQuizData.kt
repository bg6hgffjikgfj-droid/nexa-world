package com.example.data

import com.example.model.QuizQuestion
import com.example.model.QuizSet
import com.example.ui.theme.CatCulture
import com.example.ui.theme.CatHistory

object HistoryGeographyQuizData {

    val historyQuiz: QuizSet = QuizSet(
        id = "standalone_history",
        title = "تاريخ",
        category = "اختبار مستقل • 20 سؤالاً",
        description = "20 سؤالاً أصلياً في الحضارات القديمة، العصور الوسطى، والتاريخ الحديث والاكتشافات.",
        difficulty = "متوسط",
        accentColor = CatHistory,
        isPopular = false,
        questions = listOf(
            QuizQuestion(
                id = "sh1",
                question = "ما اسم الكتابة القديمة التي اخترعها السومريون على الألواح الطينية؟",
                options = listOf("الهيروغليفية", "المسمارية", "الأبجدية الفينيقية", "اللاتينية"),
                correctIndex = 1,
                explanation = "استخدم السومريون قلماً ذا طرف إسفيني للنقش على الطين الطري فسميت بالكتابة المسمارية.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh2",
                question = "في أي عام ميلادي افتُتحت قناة السويس للملاحة البحرية العالمية؟",
                options = listOf("1849م", "1869م", "1889م", "1901م"),
                correctIndex = 1,
                explanation = "افتُتحت قناة السويس عام 1869م لتربط بين البحر الأبيض المتوسط والبحر الأحمر.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh3",
                question = "من هو المخترع الألماني الذي طوّر المطبعة ذات الحروف المعدنية المتحركة؟",
                options = listOf("توماس إديسون", "يوهان غوتنبرغ", "نيكولا تسلا", "غاليليو غاليلي"),
                correctIndex = 1,
                explanation = "أحدثت مطبعة غوتنبرغ في منتصف القرن الخامس عشر ثورة في نشر الكتب والمعرفة.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh4",
                question = "ما اسم الحجر الأثري الذي ساعد على فك رموز الكتابة المصرية القديمة؟",
                options = listOf("حجر الكرنك", "حجر رشيد", "مسلة حمورابي", "لوح أور"),
                correctIndex = 1,
                explanation = "اكتُشف حجر رشيد عام 1799م واحتوى على النص نفسه بثلاث خطوط، فمكّن شامبليون من فك الهيروغليفية.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh5",
                question = "من هو القائد والملك البابلي صاحب إحدى أقدم مدونات القوانين المكتوبة؟",
                options = listOf("نبوخذ نصر", "حمورابي", "سرجون الأكادي", "آشوربانيبال"),
                correctIndex = 1,
                explanation = "تُعد شريعة حمورابي من أقدم المجموعات القانونية المحفوظة في تاريخ الإنسانية.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh6",
                question = "ما اسم المدينة الفينيقية القديمة التي أُسست في شمال إفريقيا (تونس الحالية)؟",
                options = listOf("تيمقاد", "قرطاج", "لبدة الكبرى", "قورينا"),
                correctIndex = 1,
                explanation = "أسس الفينيقيون قرطاج عام 814 ق.م تقريباً وأصبحت قوة بحرية وتجارية كبرى.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh7",
                question = "أي حضارة قديمة شيدت مدينة «ماتشو بيتشو» الجبلية الشهيرة؟",
                options = listOf("الأزتيك", "المايا", "الإنكا", "الأولمك"),
                correctIndex = 2,
                explanation = "تقع ماتشو بيتشو في بيرو وقد بنتها حضارة الإنكا في القرن الخامس عشر.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh8",
                question = "من هو الرحالة المسلم المغربي الذي اشتهر برحلاته الواسعة وكتاب «تحفة النظار»؟",
                options = listOf("الإدريسي", "ابن بطوطة", "ابن جبير", "المقدسي"),
                correctIndex = 1,
                explanation = "جاب ابن بطوطة العالم الإسلامي وآسيا وإفريقيا في رحلة استغرقت قرابة ثلاثين عاماً.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh9",
                question = "ما اسم القصر الأندلسي الشهير الواقع في مدينة غرناطة الإسبانية؟",
                options = listOf("قصر الزهراء", "قصر الحمراء", "قصر المورق", "قصر الجعفرية"),
                correctIndex = 1,
                explanation = "يُعد قصر الحمراء في غرناطة من أبرز روائع العمارة الإسلامية الأندلسية.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh10",
                question = "في أي عام تأسست منظمة الأمم المتحدة؟",
                options = listOf("1919م", "1939م", "1945م", "1955م"),
                correctIndex = 2,
                explanation = "أُسست الأمم المتحدة عام 1945م عقب نهاية الحرب العالمية الثانية لتعزيز السلام والتعاون الدولي.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh11",
                question = "ما اسم الدولة التي أنشأت طريق الحرير البحري والبري تاريخياً لتصدير الحرير؟",
                options = listOf("الهند", "الصين", "اليابان", "كوريا"),
                correctIndex = 1,
                explanation = "ربط طريق الحرير الصين بآسيا الوسطى والشرق الأوسط وأوروبا تجارياً وثقافياً.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh12",
                question = "من هو القائد الذي فتح الأندلس عام 92 هـ / 711 م؟",
                options = listOf("عقبة بن نافع", "طارق بن زياد", "عمرو بن العاص", "قتيبة بن مسلم"),
                correctIndex = 1,
                explanation = "قاد طارق بن زياد الحملة التي عبرت المضيق الذي حمل اسمه (جبل طارق) إلى الأندلس.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh13",
                question = "أي إمبراطورية قديمة كانت عاصمتها مدينة «روما»؟",
                options = listOf("الإمبراطورية البيزنطية", "الإمبراطورية الرومانية", "الإمبراطورية الفارسية", "الإمبراطورية الآشورية"),
                correctIndex = 1,
                explanation = "امتدت الإمبراطورية الرومانية حول حوض البحر الأبيض المتوسط وكانت روما مركزها الرئيسي.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh14",
                question = "في أي دولة عربية تقع مدينة «تدمر» الأثرية العريقة؟",
                options = listOf("الأردن", "سوريا", "العراق", "لبنان"),
                correctIndex = 1,
                explanation = "تقع تدمر وسط البادية السورية وكانت محطة تجارية مزدهرة على طرق القوافل القديمة.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh15",
                question = "من هو العالم الأندلسي الذي حاول الطيران باستخدام أجنحة صناعية في قرطبة؟",
                options = listOf("عباس بن فرناس", "الزرقالي", "ابن طفيل", "ابن رشد"),
                correctIndex = 0,
                explanation = "اشتهر عباس بن فرناس في القرن التاسع الميلادي بتجربته الريادية في الطيران بقرطبة.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh16",
                question = "ما اسم الثورة التي انطلقت في بريطانيا خلال القرن الثامن عشر وغيرت الصناعة والنقل؟",
                options = listOf("الثورة الزراعية", "الثورة الصناعية", "الثورة الرقمية", "ثورة الطباعة"),
                correctIndex = 1,
                explanation = "شهدت الثورة الصناعية انتشار الآلات البخارية والمصانع والسكك الحديدية.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh17",
                question = "في أي عام هبط أول إنسان (نيل أرمسترونغ) على سطح القمر ضمن رحلة أبولو 11؟",
                options = listOf("1961م", "1965م", "1969م", "1974م"),
                correctIndex = 2,
                explanation = "نجحت مهمة أبولو 11 في الهبوط على القمر في يوليو 1969م.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh18",
                question = "من هو الخليفة العباسي الذي ازدهرت في عهده الحركة العلمية والترجمة في بغداد؟",
                options = listOf("المأمون", "معاوية بن أبي سفيان", "عمر بن عبد العزيز", "الوليد بن عبد الملك"),
                correctIndex = 0,
                explanation = "أولى الخليفة العباسي المأمون رعاية كبيرة لبيت الحكمة وترجمة الكتب العلمية والفلسفية.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh19",
                question = "ما اسم السور الدفاعي الضخم الذي شُيّد تاريخياً لحماية الحدود الشمالية للصين؟",
                options = listOf("سور بابل", "سور الصين العظيم", "سور هادريان", "سور القسطنطينية"),
                correctIndex = 1,
                explanation = "بُني سور الصين العظيم على مراحل متعاقبة عبر قرون لحماية البلاد من الغارات.",
                categoryTitle = "تاريخ"
            ),
            QuizQuestion(
                id = "sh20",
                question = "ما اسم المؤتمر الدولي الذي أسفر عن تأسيس جامعة الدول العربية عام 1945م؟",
                options = listOf("مؤتمر فاس", "مؤتمر القاهرة", "مؤتمر بغداد", "مؤتمر الإسكندرية"),
                correctIndex = 3,
                explanation = "مهّد بروتوكول الإسكندرية عام 1944م لتوقيع ميثاق جامعة الدول العربية في مارس 1945م.",
                categoryTitle = "تاريخ"
            )
        )
    )

    val geographyQuiz: QuizSet = QuizSet(
        id = "standalone_geography",
        title = "جغرافيا",
        category = "اختبار مستقل • 20 سؤالاً",
        description = "20 سؤالاً أصلياً في العواصم، الأنهار، البحار، الجبال، والمضايق العالمية.",
        difficulty = "متوسط",
        accentColor = CatCulture,
        isPopular = false,
        questions = listOf(
            QuizQuestion(
                id = "sgeo1",
                question = "ما هي عاصمة المملكة المغربية؟",
                options = listOf("الدار البيضاء", "مراكش", "الرباط", "طنجة"),
                correctIndex = 2,
                explanation = "الرباط هي العاصمة الإدارية للمغرب، بينما الدار البيضاء هي أكبر مدنها اقتصادياً وسكانياً.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo2",
                question = "ما هو أطول نهر في قارة أمريكا الجنوبية؟",
                options = listOf("نهر الأورينوكو", "نهر الأمازون", "نهر بارانا", "نهر ساو فرانسيسكو"),
                correctIndex = 1,
                explanation = "نهر الأمازون هو الأكبر من حيث حجم تدفق المياه في العالم ويجري في شمال أمريكا الجنوبية.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo3",
                question = "ما هي أصغر قارة في العالم من حيث المساحة؟",
                options = listOf("أوروبا", "أوقيانوسيا (أستراليا)", "أمريكا الجنوبية", "القارة القطبية الجنوبية"),
                correctIndex = 1,
                explanation = "تُعد أوقيانوسيا (أستراليا والجزر المحيطة بها) أصغر قارات العالم مساحةً.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo4",
                question = "ما هي عاصمة جمهورية السودان؟",
                options = listOf("بورتسودان", "أم درمان", "الخرطوم", "كسلا"),
                correctIndex = 2,
                explanation = "تقع العاصمة الخرطوم عند التقاء النيل الأبيض بالنيل الأزرق.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo5",
                question = "أي خط عرض رئيسي يقسم الكرة الأرضية إلى نصفين: شمالي وجنوبي؟",
                options = listOf("خط غرينتش", "خط الاستواء", "مدار السرطان", "مدار الجدي"),
                correctIndex = 1,
                explanation = "خط الاستواء درجته صفر ويقسم الأرض إلى نصف كرة شمالي ونصف كرة جنوبي.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo6",
                question = "ما هو المضيق الذي يربط بين الخليج العربي وخليج عُمان؟",
                options = listOf("مضيق باب المندب", "مضيق هرمز", "مضيق مالقا", "مضيق ماجلان"),
                correctIndex = 1,
                explanation = "يُعد مضيق هرمز من أهم الممرات المائية البحرية في العالم للطاقة والتجارة.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo7",
                question = "ما هي عاصمة البرازيل الحالية؟",
                options = listOf("ريو دي جانيرو", "ساو باولو", "برازيليا", "سلفادور"),
                correctIndex = 2,
                explanation = "أصبحت برازيليا العاصمة الرسمية للبرازيل عام 1960م بدلاً من ريو دي جانيرو.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo8",
                question = "في أي قارة تقع صحراء غوبي الشهيرة؟",
                options = listOf("إفريقيا", "آسيا", "أستراليا", "أمريكا الشمالية"),
                correctIndex = 1,
                explanation = "تمتد صحراء غوبي الباردة بين شمال الصين وجنوب منغوليا في قارة آسيا.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo9",
                question = "ما هي أعمق بحيرة للمياه العذبة في العالم؟",
                options = listOf("بحيرة فيكتوريا", "بحيرة بايكال", "بحيرة سوبيريور", "بحيرة تنجانيقا"),
                correctIndex = 1,
                explanation = "تقع بحيرة بايكال في سيبيريا بروسيا ويصل عمقها إلى نحو 1642 متراً.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo10",
                question = "ما هو أعلى جبل في قارة إفريقيا؟",
                options = listOf("جبل توبقال", "جبل كينيا", "جبل كليمنجارو", "جبال أطلس"),
                correctIndex = 2,
                explanation = "يقع جبل كليمنجارو في تنزانيا بارتفاع يقارب 5895 متراً فوق سطح البحر.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo11",
                question = "أي دولة عربية تشتهر بتسمية «بلاد الأرز»؟",
                options = listOf("لبنان", "الأردن", "الجزائر", "ليبيا"),
                correctIndex = 0,
                explanation = "تتوسط شجرة الأرز علم لبنان وتُعد رمزاً وطنياً وتاريخياً للبلاد.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo12",
                question = "ما هي عاصمة إسبانيا؟",
                options = listOf("برشلونة", "مدريد", "إشبيلية", "فالنسيا"),
                correctIndex = 1,
                explanation = "مدريد تقع وسط شبه الجزيرة الإيبيرية وهي العاصمة الرسمية لإسبانيا.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo13",
                question = "ما اسم أكبر دولة في قارة إفريقيا من حيث المساحة؟",
                options = listOf("الكونغو الديمقراطية", "السودان", "الجزائر", "ليبيا"),
                correctIndex = 2,
                explanation = "تُعد الجزائر أكبر دول إفريقيا والعالم العربي مساحةً بنحو 2.38 مليون كم².",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo14",
                question = "أي نهر يمر بعواصم أوروبية عديدة مثل فيينا وبودابست وبلغراد؟",
                options = listOf("نهر الراين", "نهر الدانوب", "نهر السين", "نهر التايمز"),
                correctIndex = 1,
                explanation = "يعبر نهر الدانوب عشر دول أوروبية ويُعد ثاني أطول أنهار أوروبا بعد الفولغا.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo15",
                question = "ما اسم خط الطول الرئيسي الذي يُعتمد كمرجع للتوقيت العالمي (UTC)؟",
                options = listOf("خط التاريخ الدولي", "خط غرينتش", "خط الاستواء", "مدار السرطان"),
                correctIndex = 1,
                explanation = "يمر خط غرينتش (درجة 0°) بمرصد غرينتش في لندن ويُضبط به التوقيت العالمي.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo16",
                question = "ما هي عاصمة أستراليا؟",
                options = listOf("سيدني", "ملبورن", "كانبيرا", "بيرث"),
                correctIndex = 2,
                explanation = "اختيرت كانبيرا عاصمةً لأستراليا عام 1913م كحل توافقي بين سيدني وملبورن.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo17",
                question = "ما اسم البحيرة المالحة الكبرى التي تُعد أكبر مسطح مائي مغلق في العالم؟",
                options = listOf("بحر قزوين", "بحر آرال", "البحر الميت", "بحيرة تيتيكاكا"),
                correctIndex = 0,
                explanation = "يُصنّف بحر قزوين جغرافياً كأكبر بحيرة داخلية مغلقة في العالم رغم تسميته بالبحر.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo18",
                question = "ما اسم القناة المائية التي تربط بين المحيط الأطلسي والمحيط الهادئ؟",
                options = listOf("قناة السويس", "قناة بنما", "قناة كورنث", "قناة كييل"),
                correctIndex = 1,
                explanation = "تقطع قناة بنما برزخ بنما في أمريكا الوسطى لتختصر آلاف الكيلومترات البحرية.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo19",
                question = "أي دولة تُعرف بأنها «أرض الألف بحيرة» لكثرة بحيراتها الطبيعية؟",
                options = listOf("النمسا", "فنلندا", "البرتغال", "اليونان"),
                correctIndex = 1,
                explanation = "تضم فنلندا أكثر من 180 ألف بحيرة موزعة في مختلف أرجائها.",
                categoryTitle = "جغرافيا"
            ),
            QuizQuestion(
                id = "sgeo20",
                question = "في أي دولة تقع شلالات أنجل، وهي أعلى شلالات متواصلة في العالم؟",
                options = listOf("الأرجنتين", "فنزويلا", "كولومبيا", "الإكوادور"),
                correctIndex = 1,
                explanation = "تقع شلالات أنجل في جنوب شرق فنزويلا بارتفاع يقارب 979 متراً.",
                categoryTitle = "جغرافيا"
            )
        )
    )
}

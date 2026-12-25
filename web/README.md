# Nexa World — نسخة الويب (React + Vite)

نسخة الويب الكاملة من **Nexa World** مبنية بـ **React + Vite** باللغة العربية واتجاه **RTL**، متوافقة مع الهواتف والكمبيوتر، جاهزة للنشر على **Cloudflare Pages**، وتدعم الفتح كـ **Telegram Mini App** والتثبيت كـ **PWA**، مع أماكن مجهزة لتركيب إعلانات **HilltopAds**.

---

## بنية المجلدات

```text
web/
├── index.html                  # SEO + Open Graph + Telegram Mini App + تعليقات HilltopAds
├── package.json
├── vite.config.js              # مخرج البناء: dist
├── .env.example                # أسماء المتغيرات فقط بدون قيم سرية
├── .gitignore
├── public/
│   ├── _redirects              # قاعدة Cloudflare Pages للروابط الداخلية
│   ├── manifest.json           # إعدادات PWA القابلة للتثبيت
│   ├── sw.js                   # Service Worker للعمل دون اتصال
│   ├── offline.html            # صفحة عدم الاتصال
│   ├── favicon.png
│   ├── icons/                  # أيقونات 180 / 192 / 512
│   └── images/                 # الصور الخفيفة المحلية
├── schema.sql                  # مخطط قاعدة بيانات Cloudflare D1 (articles, games, game_items)
├── functions/
│   └── api/
│       ├── _utils.js           # التحقق من الجلسة (HMAC)، التحقق من الصور، وربط التصنيفات
│       ├── _gameUtils.js       # قوالب الألعاب الـ 6، التحقق من المحتوى، ومحولات صفوف D1
│       ├── admin/login.js      # تسجيل دخول المدير (ADMIN_PASSWORD)
│       ├── admin/articles.js   # جلب جميع المقالات (منشورة ومسودات) للمدير
│       ├── admin/games/        # إضافة/تعديل/حذف الألعاب المخصصة
│       ├── admin/game-items/   # إضافة/تعديل/حذف محتوى الألعاب الحالية والجديدة
│       ├── articles/index.js   # جلب المنشور للزوار + إضافة مقال للمدير
│       ├── articles/[id].js    # جلب/تعديل/حذف مقال محدد
│       └── games/index.js      # جلب الألعاب المخصصة ومحتوى الألعاب المنشور للزوار
└── src/
    ├── main.jsx                # نقطة الدخول وتهيئة تلغرام وService Worker
    ├── App.jsx                 # التوجيه (/admin وغيرها) والقائمة والشريط السفلي
    ├── styles/theme.css        # الهوية البصرية (كحلي، سماوي، ذهبي، أبيض) + الوضع الليلي
    ├── components/             # AdSlot، Footer، Icons، RewardBanner، ومكوّنات admin/
    ├── data/                   # جميع الاختبارات والألعاب والمقالات الـ 43 المدمجة
    ├── games/                  # الألعاب الثماني + قوالب الألعاب الـ 6 الجاهزة
    ├── pages/                  # الشاشات، السياسات، ولوحة التحكم AdminPage
    └── utils/                  # progress، storage، telegram، dataHelpers، api، gamesApi، nonRepeating
```

---

## أوامر البناء والتشغيل المحلي

```bash
cd web
npm install
npm run dev      # للتطوير المحلي
npm run build    # يبني الموقع النهائي داخل مجلد dist
npm run preview  # معاينة نسخة الإنتاج محلياً
```

- **أمر البناء:** `npm run build`
- **مجلد الناتج:** `dist`

---

## خطوات الرفع على GitHub والنشر على Cloudflare Pages

1. ارفع المشروع إلى مستودع GitHub (أو ارفع محتويات مجلد `web/` كمستودع مستقل).
2. افتح **Cloudflare Dashboard → Workers & Pages → Create → Pages → Connect to Git**.
3. اختر مستودعك ثم اضبط إعدادات البناء:
   - **Root directory:** `web` (أو اتركه فارغاً إذا رفعت محتويات `web/` مباشرةً كجذر للمستودع).
   - **Framework preset:** `Vite`
   - **Build command:** `npm run build`
   - **Build output directory:** `dist`
4. اضغط **Save and Deploy**.
5. يعمل ملف `public/_redirects` تلقائياً بقاعدة `/* /index.html 200` لضمان عمل جميع الروابط الداخلية (بما فيها `/admin`) عند التحديث المباشر.

---

## إعداد لوحة تحكم المقالات والألعاب (`/admin`) مع Cloudflare D1

تتيح لك صفحة `/admin` إضافة وتعديل وحذف المقالات والألعاب من الهاتف مع إدخال **رابط الصورة مباشرةً (URL)** دون الحاجة لـ Cloudflare R2 أو أي حاوية تخزين. تبقى **المقالات الـ 43 المدمجة** ظاهرة تلقائياً للزوار وتندمج معها المقالات المنشورة من **D1**.

### 1) إنشاء قاعدة بيانات Cloudflare D1 وتشغيل `schema.sql`
1. من **Cloudflare Dashboard → Storage & Databases → D1 SQL Database → Create**.
2. أنشئ قاعدة بيانات (مثلاً: `nexa-world-db`).
3. افتح تبويب **Console** داخل القاعدة الجديدة، ثم انسخ محتوى الملف `web/schema.sql` والصقه واضغط **Execute** لإنشاء الجداول (`articles`, `games`, `game_items`) والفهارس.

### 2) ربط D1 بالمشروع
1. افتح مشروعك في **Workers & Pages → Settings → Bindings** (أو **Functions → Bindings**).
2. أضف ربط **D1 database**:
   - **Variable name:** `DB` *(إلزامي بهذا الاسم تماماً)*
   - **D1 database:** اختر القاعدة التي أنشأتها (`nexa-world-db`).

### 3) إضافة متغير كلمة سر المدير `ADMIN_PASSWORD`
1. افتح **Workers & Pages → مشروعك → Settings → Variables and Secrets**.
2. أضف متغيراً من نوع **Secret** (مشفّر):
   - **Name:** `ADMIN_PASSWORD`
   - **Value:** كلمة سر قوية خاصة بك (لا تُكتب في الكود أبداً).
3. *(اختياري)* يمكنك إضافة `ADMIN_SESSION_SECRET` (قيمة عشوائية طويلة لتوقيع الجلسات بشكل منفصل عن كلمة السر).
4. **أعد نشر المشروع (Retry deployment / Redeploy)** من تبويب **Deployments** حتى تتفعّل الربوط والمتغيرات.

### 4) استخدام لوحة التحكم يومياً من الهاتف
- افتح `https://your-domain.com/admin` (أو من القائمة الجانبية داخل الموقع ← **لوحة تحكم المقالات**).
- سجّل الدخول بكلمة السر المضبوطة في `ADMIN_PASSWORD` (لا تُحفظ الجلسة في `localStorage` لمزيد من الأمان).
- اضغط **+ إضافة مقال جديد** أو **+ إضافة لعبة جديدة**، املأ البيانات وأدخل رابط صورة مباشر اختياري (`https://...` أو `http://...` أو `/images/...`) مع معاينة فورية، ثم اختر **منشور** أو **مسودة**.

### واجهات API (`web/functions/api/`)
| المسار | الطريقة | الصلاحية | الوظيفة |
| --- | --- | --- | --- |
| `/api/admin/login` | `POST` | عام (يتطلب `ADMIN_PASSWORD`) | التحقق وإصدار رمز جلسة مؤقت لمدة 24 ساعة |
| `/api/admin/articles` | `GET` | المدير فقط | جلب كل المقالات (المنشورة والمسودات) |
| `/api/articles` | `GET` | عام | جلب المقالات المنشورة فقط للزوار |
| `/api/articles` | `POST` | المدير فقط | إضافة مقال جديد إلى D1 |
| `/api/articles/:id` | `GET` | عام للمنشور / المدير للمسودة | جلب مقال واحد |
| `/api/articles/:id` | `PUT` | المدير فقط | تعديل مقال في D1 |
| `/api/articles/:id` | `DELETE` | المدير فقط | حذف مقال من D1 |
| `/api/games` | `GET` | عام | جلب الألعاب المخصصة المنشورة وعناصر الألعاب المنشورة |
| `/api/admin/games` | `GET` | المدير فقط | جلب كل الألعاب المخصصة وكل عناصر الألعاب (منشور ومسودات) |
| `/api/admin/games` | `POST` | المدير فقط | إنشاء لعبة جديدة من أحد القوالب الـ 6 الجاهزة |
| `/api/admin/games/:id` | `PUT` / `DELETE` | المدير فقط | تعديل لعبة مخصصة أو حذفها مع جميع عناصرها |
| `/api/admin/game-items` | `POST` | المدير فقط | إضافة سؤال/لغز/كلمة/بطاقة ذاكرة للعبة حالية أو جديدة |
| `/api/admin/game-items/:id` | `PUT` / `DELETE` | المدير فقط | تعديل أو حذف عنصر محتوى من لعبة |

> ملاحظة: إذا كنت قد شغّلت نسخة قديمة من `schema.sql` سابقاً وأردت حفظ روابط صور الألعاب المخصصة الجديدة، نفّذ هذا الأمر مرة واحدة في **D1 Console**:
> ```sql
> ALTER TABLE games ADD COLUMN image_url TEXT DEFAULT '';
> ```
> (إذا لم تنفّذه، سيبقى الموقع ولوحة التحكم يعملان بدون أخطاء ولن يظهر خطأ في السجل).

---

## أين تلصق كود إعلانات HilltopAds ووسم التحقق؟

1. **وسم التحقق (Verification Meta):** في ملف `web/index.html` داخل `<head>` استبدل التعليق:
   ```html
   <!-- HilltopAds verification meta here -->
   ```
2. **كود الإعلان العام (Script/Pop/Tag):** في ملف `web/index.html` قبل `</body>` مباشرةً استبدل التعليق:
   ```html
   <!-- HilltopAds ad code here -->
   ```
3. **أماكن إعلانات البانر الثابتة (`AdSlot`):**
   - تم وضع نسخة أسفل الشاشة الرئيسية (`id="ad-slot-home-bottom"`).
   - وتم وضع نسخة في صفحة نتائج الاختبار (`id="ad-slot-quiz-results"`).
   - يمكنك وضع كود البانر داخل المكوّن `web/src/components/AdSlot.jsx` مع بقاء الارتفاع الثابت لمنع اهتزاز الصفحة.

---

## Telegram Mini App

- تم تضمين مكتبة `<script src="https://telegram.org/js/telegram-web-app.js"></script>` في `web/index.html`.
- ينفّذ `web/src/utils/telegram.js` دالتي `ready()` و`expand()` تلقائياً داخل تلغرام، ويعمل الموقع بشكل طبيعي بدون أي أخطاء في المتصفحات العادية.
- بعد نشر الموقع على Cloudflare Pages، أضف رابط HTTPS النهائي في **@BotFather** كـ Mini App URL.

